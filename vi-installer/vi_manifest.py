"""Narrow additive binary-manifest (AXML) patch: declare com.turboio.addon.OtaService as a
non-exported connectedDevice foreground service. Derived from Turbo IO background_manifest.py.
No original XML nodes, resource IDs or string indices are rewritten; only one service is added.
"""
import struct

NS = 'http://schemas.android.com/apk/res/android'
U = 0xffffffff
OTA_SERVICE = 'com.turboio.addon.OtaService'


def patch(data):
    u16 = lambda b, p: struct.unpack_from('<H', b, p)[0]
    u32 = lambda b, p: struct.unpack_from('<I', b, p)[0]
    chunks = []; at = 8
    while at < len(data):
        n = u32(data, at + 4)
        if n < 8 or at + n > len(data):
            raise ValueError('chunk')
        chunks.append(data[at:at + n]); at += n
    pi = next(i for i, c in enumerate(chunks) if u16(c, 0) == 1); p = chunks[pi]
    count, styles, flags, start, style_start = struct.unpack_from('<IIIII', p, 8)
    if styles or style_start:
        raise ValueError('style')
    utf = bool(flags & 256)

    def length(pos):
        n = p[pos] if utf else u16(p, pos); pos += 1 if utf else 2
        high = 128 if utf else 32768
        if n & high:
            n = ((n & (high - 1)) << (8 if utf else 16)) | (p[pos] if utf else u16(p, pos)); pos += 1 if utf else 2
        return n, pos
    ss = []
    for i in range(count):
        pos = start + u32(p, 28 + i * 4); n, pos = length(pos)
        if utf:
            n, pos = length(pos)
        ss.append(p[pos:pos + n * (1 if utf else 2)].decode('utf-8' if utf else 'utf-16le'))
    if OTA_SERVICE in ss:
        raise ValueError('already patched; start from the original APK')
    required = ['manifest', 'application', 'service', 'name', 'exported', 'foregroundServiceType', NS]
    missing = [x for x in required if x not in ss]
    if missing:
        raise ValueError(f'missing host vocabulary: {missing}')
    idx = {s: ss.index(s) for s in required}; raw = p[start:]; offsets = []
    for s in [OTA_SERVICE]:
        idx[s] = len(ss); ss.append(s); offsets.append(len(raw))
        raw += (bytes([len(s), len(s)]) + s.encode() + b'\0') if utf else struct.pack('<H', len(s)) + s.encode('utf-16le') + b'\0\0'
    raw += b'\0' * (-len(raw) % 4); new_start = start + 4 * len(offsets)
    chunks[pi] = struct.pack('<HHIIIIII', 1, 28, new_start + len(raw), count + len(offsets), 0, flags & ~1, new_start, 0) \
        + p[28:start] + struct.pack('<' + 'I' * len(offsets), *offsets) + raw
    rm = next(c for c in chunks if u16(c, 0) == 0x180)

    def rid(n):
        at = 8 + 4 * idx[n]
        if at + 4 > len(rm):
            raise ValueError('attribute resource mapping')
        return u32(rm, at)
    if rid('name') != 0x01010003 or rid('exported') != 0x01010010:
        raise ValueError('attribute mapping')

    def begin(name, attrs):
        a = b''
        for n, t, v in sorted(attrs, key=lambda x: rid(x[0])):
            a += struct.pack('<IIIHBBI', idx[NS], idx[n], v if t == 3 else U, 8, 0, t, v)
        return struct.pack('<HHIII', 0x102, 16, 36 + len(a), 0, U) + struct.pack('<IIHHHHHH', U, idx[name], 20, 20, len(attrs), 0, 0, 0) + a

    def end(name):
        return struct.pack('<HHIIIII', 0x103, 16, 24, 0, U, U, idx[name])
    out = []; added = False
    for c in chunks:
        if u16(c, 0) == 0x103 and u32(c, 20) == idx['application']:
            if added:
                raise ValueError('multiple application')
            # foregroundServiceType 16 = connectedDevice (permission already declared by the host).
            out += [begin('service', [('name', 3, idx[OTA_SERVICE]), ('exported', 18, 0), ('foregroundServiceType', 17, 16)]), end('service')]
            added = True
        out.append(c)
    if not added:
        raise ValueError('missing application')
    b = b''.join(out)
    return struct.pack('<HHI', 3, 8, len(b) + 8) + b


def services(data):
    """List declared service names (for verification)."""
    u16 = lambda b, p: struct.unpack_from('<H', b, p)[0]
    u32 = lambda b, p: struct.unpack_from('<I', b, p)[0]
    chunks = []; at = 8
    while at < len(data):
        n = u32(data, at + 4); chunks.append(data[at:at + n]); at += n
    p = next(c for c in chunks if u16(c, 0) == 1)
    count, styles, flags, start, _ = struct.unpack_from('<IIIII', p, 8); utf = bool(flags & 256)
    def s_at(i):
        pos = start + u32(p, 28 + i * 4)
        def length(pos):
            n = p[pos] if utf else u16(p, pos); pos += 1 if utf else 2
            high = 128 if utf else 32768
            if n & high:
                n = ((n & (high - 1)) << (8 if utf else 16)) | (p[pos] if utf else u16(p, pos)); pos += 1 if utf else 2
            return n, pos
        n, pos = length(pos)
        if utf: n, pos = length(pos)
        return p[pos:pos + n * (1 if utf else 2)].decode('utf-8' if utf else 'utf-16le')
    names = []
    for c in chunks:
        if u16(c, 0) == 0x102 and s_at(u32(c, 20)) == 'service':
            n_attr = u16(c, 28)
            for k in range(n_attr):
                ns, name, raw, size, _, typ, val = struct.unpack_from('<IIIHBBI', c, 36 + 20 * k)
                if s_at(name) == 'name' and raw != U:
                    names.append(s_at(raw))
    return names
