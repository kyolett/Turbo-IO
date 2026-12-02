"""Build a RayNeo iO OTA ZIP whose "Polski" interface language shows Vietnamese.

Offline only: reads a stock OTA ZIP, writes a new ZIP. It never talks to a phone or the glasses.

How it works
------------
The glasses firmware (nuttx_ap.bin) holds one table of (key, text) pointer pairs per interface
language, all with the same keys in the same order (375 keys in Strix OS 1.0.7.15). This script:

  1. finds that table and the Polish section of it (no hard-coded offsets, so it can follow
     other firmware versions);
  2. appends the Vietnamese strings after the stock image, keeping the image's final 8-byte
     trailer at the very end (the same layout Turbo IO uses for its add-on code);
  3. points each Polish entry's text pointer at the matching Vietnamese string;
  4. updates Size/Md5 for nuttx_ap.bin in OtaFileInfo.json; every other file is byte-identical;
  5. re-reads the result and checks every change.

Selecting "Polski" in the RayNeo app then shows Vietnamese on the glasses.
"""

import argparse
import hashlib
import json
import re
import struct
import zipfile
from pathlib import Path

AP = 'nuttx_ap.bin'
MANIFEST = 'OtaFileInfo.json'
FLASH = 0x10190000          # address where nuttx_ap.bin is mapped (from Turbo IO's research)
AP_LIMIT = 9_600_000        # largest AP Turbo IO has shipped within
TRAILER = 8                 # bytes at the end of the AP that must stay last
STARTUP_RECORDS = (0x408, 0x414, 0x574, 0x580, 0x58c, 0x5a0, 0x674)
FIRST_KEY = b'recall.loading'
POLISH = re.compile('[ąćęłńśźżĄĆĘŁŃŚŹŻ]')
FMT = re.compile(r'%(?:%|[-+ #0]*\d*(?:\.\d+)?(?:ll|l|h)?[diouxXfFeEgGcsp])')


def md5(b): return hashlib.md5(b).hexdigest()
def sha256(b): return hashlib.sha256(b).hexdigest()


def cstr_at(d, off):
    end = d.find(b'\x00', off)
    return d[off:end]


def find_table(ap):
    """Return (data_base, table_offset, entries, sections) for the language table."""
    keys = [b'recall.loading', b'recall.hint.rotate_page', b'recall.hint.click_exit']
    offs = [ap.find(b'\x00' + k + b'\x00') + 1 for k in keys]
    assert all(o > 0 for o in offs), 'expected keys not found; unsupported firmware'
    d1, d2 = offs[1] - offs[0], offs[2] - offs[0]
    n = len(ap) // 4
    w = struct.unpack_from('<%dI' % n, ap, 0)
    # Entries are 8-byte (key, text) pointer pairs; keys 0, 1, 2 come first in every section.
    hits = [4 * i for i in range(n - 6) if w[i + 2] - w[i] == d1 and w[i + 4] - w[i] == d2]
    assert hits, 'language table not found'
    bases = {(w[h // 4] - offs[0]) & 0xFFFFFFFF for h in hits}
    assert len(bases) == 1, 'ambiguous data base'
    base = bases.pop()

    def entry(p):
        if p < 0 or p + 8 > len(ap):
            return None
        k, v = struct.unpack_from('<II', ap, p)
        in_data = lambda x: 0 <= x - base < len(ap)
        if not (in_data(k) and (in_data(v) or FLASH <= v < FLASH + len(ap))):
            return None
        key = cstr_at(ap, k - base)
        if not re.fullmatch(rb'[A-Za-z0-9_.]+', key or b'-'):
            return None
        return key.decode(), v
    p = min(hits)
    while entry(p - 8):
        p -= 8
    table = p
    entries = []
    while (e := entry(p)) is not None:
        entries.append((p,) + e)
        p += 8
    sections = [i for i, (_, k, _) in enumerate(entries) if k == keys[0].decode()]
    assert len(sections) == len(hits), 'table walk disagrees with section scan'
    return base, table, entries, sections


def text(ap, base, ptr):
    if FLASH <= ptr < FLASH + len(ap):
        return cstr_at(ap, ptr - FLASH).decode('utf-8')
    return cstr_at(ap, ptr - base).decode('utf-8')


def locate_polish(ap):
    base, table, entries, sections = find_table(ap)
    bounds = sections + [len(entries)]
    sizes = [b - a for a, b in zip(bounds, bounds[1:])]
    count = min(sizes)
    polish = []
    for a in sections:
        sample = ''.join(text(ap, base, v) for _, _, v in entries[a:a + count])
        if len(POLISH.findall(sample)) > 50:
            polish.append(a)
    assert len(polish) == 1, f'expected one Polish section, found {len(polish)}'
    a = polish[0]
    return base, entries[a:a + count], len(sections), count


def build(stock_zip, vi_path, out_zip):
    vi = json.loads(Path(vi_path).read_text(encoding='utf-8'))
    with zipfile.ZipFile(stock_zip) as z:
        names = [i.filename for i in z.infolist()]
        files = {n: z.read(n) for n in names}
    rows = json.loads(files[MANIFEST])
    for row in rows:
        assert len(files[row['Name']]) == row['Size'] and md5(files[row['Name']]) == row['Md5'], row['Name']
    stock = files[AP]

    base, polish, nlang, count = locate_polish(stock)
    keys = [k for _, k, _ in polish]
    missing = [k for k in keys if k not in vi]
    assert not missing, f'missing Vietnamese strings: {missing[:5]}'
    for k in keys:  # placeholders must match the Polish/stock text exactly, in order
        assert FMT.findall(text(stock, base, dict((kk, v) for _, kk, v in polish)[k])) == FMT.findall(vi[k]) or \
            k.startswith('aisubtitle.ready.'), f'placeholder mismatch: {k}'

    # Append strings (deduplicated) after the stock image, then put the trailer back at the end.
    ap = bytearray(stock[:-TRAILER])
    ap += bytes(-len(ap) % 64)
    blob_start = len(ap)
    where = {}
    for k in keys:
        s = vi[k].encode('utf-8')
        if s not in where:
            where[s] = len(ap)
            ap += s + b'\x00'
    ap += bytes(-len(ap) % 4)
    blob_end = len(ap)
    for pos, k, _ in polish:
        struct.pack_into('<I', ap, pos + 4, FLASH + where[vi[k].encode('utf-8')])
    ap += stock[-TRAILER:]
    ap = bytes(ap)
    assert len(ap) <= AP_LIMIT, 'AP too large'

    verify(stock, ap, polish, vi, blob_start, blob_end)

    for row in rows:
        if row['Name'] == AP:
            row.update(Size=len(ap), Md5=md5(ap))
    files[AP] = ap
    files[MANIFEST] = (json.dumps(rows, indent=2) + '\n').encode()
    with zipfile.ZipFile(out_zip, 'x', zipfile.ZIP_DEFLATED, compresslevel=9) as z:
        for n in names:
            info = zipfile.ZipInfo(n, (2026, 12, 2, 0, 0, 0))
            info.compress_type = zipfile.ZIP_DEFLATED
            z.writestr(info, files[n], compresslevel=9)

    # Re-open the written ZIP and check it from scratch.
    with zipfile.ZipFile(out_zip) as z:
        out = {n: z.read(n) for n in z.namelist()}
    out_rows = json.loads(out[MANIFEST])
    assert [r['Name'] for r in out_rows] == [r['Name'] for r in json.loads(files[MANIFEST])]
    for r in out_rows:
        assert len(out[r['Name']]) == r['Size'] and md5(out[r['Name']]) == r['Md5'], r['Name']
        if r['Name'] != AP:
            assert out[r['Name']] == files[r['Name']]
    return {
        'languages': nlang, 'keysPerLanguage': count, 'replaced': len(polish),
        'stockAPBytes': len(stock), 'newAPBytes': len(ap), 'apLimit': AP_LIMIT,
        'vietnameseBytes': blob_end - blob_start, 'stockAPMd5': md5(stock), 'newAPMd5': md5(ap),
        'zipSHA256': sha256(Path(out_zip).read_bytes()), 'unchangedFiles': len(out) - 2,
    }


def verify(stock, ap, polish, vi, blob_start, blob_end):
    trailer_at = len(ap) - TRAILER
    patched = {pos + 4 + i for pos, _, _ in polish for i in range(4)}
    # 1) Everything before the appended area is stock, except the Polish text pointers.
    for i in range(len(stock) - TRAILER):
        if i not in patched:
            assert ap[i] == stock[i], f'unexpected change at {i:#x}'
    # 2) Startup records untouched, trailer moved intact.
    assert all(ap[s:s + 12] == stock[s:s + 12] for s in STARTUP_RECORDS)
    assert ap[trailer_at:] == stock[-TRAILER:]
    assert all(b == 0 for b in ap[len(stock) - TRAILER:blob_start])
    # 3) Every Polish entry now resolves to the right Vietnamese string inside the new area.
    for pos, k, _ in polish:
        ptr = struct.unpack_from('<I', ap, pos + 4)[0]
        assert blob_start <= ptr - FLASH < blob_end
        assert cstr_at(ap, ptr - FLASH).decode('utf-8') == vi[k], k


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument('--stock', required=True, type=Path, help='stock OTA ZIP (Strix OS)')
    ap.add_argument('--vi', default=Path(__file__).with_name('vi.json'), type=Path)
    ap.add_argument('--out', required=True, type=Path, help='output ZIP (must not exist)')
    a = ap.parse_args()
    if not __debug__:
        ap.error('run without -O so the safety checks stay on')
    print(json.dumps(build(a.stock, a.vi, a.out), indent=2))


if __name__ == '__main__':
    main()
