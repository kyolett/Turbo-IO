"""Build the Vietnamese-UI installer from a locally supplied RayNeo AI Android 1.0.30 (523) split install.

Mechanical transformation of the user's own copy; nothing here is published. It does not remove login,
signature checks, certificate pinning or app licensing. RayNeo's files never leave the machine running this.

usage:
  python3 package_130.py --mode dryrun|install --apks DIR_WITH_THE_5_SPLITS --addon dist/addon.dex
                         --apktool apktool.jar --zipalign ZIPALIGN --apksigner apksigner.jar
                         --keystore KS --ks-pass PASS --out OUTDIR

DIR must contain: com_rayneo_venus_pub.apk (base), config_arm64_v8a.apk, airuntime_resources.apk,
config.en.apk, config.mdpi.apk (names as exported by an XAPK; see SPLITS below).
"""
import argparse, hashlib, json, os, pathlib, re, shutil, struct, subprocess, sys, zipfile

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import vi_manifest  # noqa: E402

SPLITS = {  # file name -> pinned SHA-256 (RayNeo AI 1.0.30 build 523, Play split install)
    'com_rayneo_venus_pub.apk': '034f61ecbf33efbb579c28ad4159390052e60026f49e495ae826bb1e918cb6a8',
    'config_arm64_v8a.apk': 'e27f9bd0b48e2563e50fd20402b5ddbfb8a0a7c1b910e8a2a011679d8c87790d',
    'airuntime_resources.apk': 'e185b69c7c26351de97155dfd3e2663a3af6077e63c364d239c73ec7b9490b25',
    'config.en.apk': 'f2259d3dee48b2916491b80b0c837c3eeeb8587d1f28452890410387cce65681',
    'config.mdpi.apk': '6d4ced300035bb1505c50cbb252d7a0baeecc4ddd61e595809551ee4d2182c94',
}
LIBAPP = 'lib/arm64-v8a/libapp.so'
LIBAPP_SHA = 'c447206b17af1aeebc198fd7c683dcea0b51e879183267faa86cb712747535ec'
# RayNeo direct-download (non-Play) RayNeo_AI_1.0.30.apk: single arm64 APK, no PairIP license check.
SINGLE_SHA = '95b31719b7f4e0229a20cb29f3885dcc5a192b9f681b35ee0892accb2100e6d9'
SINGLE_LIBAPP_SHA = '5d196b14c5759cb6f763e5f36f3d7cf72ca52386c25dd8af49f3347c52217632'
ROUTES = {  # original Dart string -> same-length, same-hash local route (Turbo IO makeRoute)
    '/xrlauncherapi/v1/signApi/gray/upgrade': 'http://127.0.0.1:18794/g/xxxxxxxA78p2M',
    '/xrlauncherhwapi/v1/signApi/gray/upgrade': 'http://127.0.0.1:18794/g/xxxxxxxxxxCCXhB',
}
MODE_ASSET = {'dryrun': 'official-ota-preparation.txt', 'install': 'official-ota-guarded.txt'}
HOOK_DIR = 'smali_classes8'
ADDON_DEX = 'classes9.dex'
CC = 'Lcom/ffalconxr/mercury/coreconnect/'
HOOKS = [  # (class descriptor, original method header, wrapper body)
    (CC + 'y0;', '.method public static s(' + CC + 'v0;)V', f'''    .locals 1
    :vi_try
    invoke-static {{p0}}, Lcom/turboio/addon/MiniAddon;->allowQueue(Ljava/lang/Object;)Z
    move-result v0
    :vi_try_end
    .catch Ljava/lang/Throwable; {{:vi_try .. :vi_try_end}} :vi_error
    if-eqz v0, :vi_blocked
    invoke-static {{p0}}, {CC}y0;->turboioOriginal_s({CC}v0;)V
    return-void
    :vi_error
    move-exception v0
    :vi_blocked
    :vi_b_try
    invoke-static {{p0}}, Lcom/turboio/addon/MiniAddon;->blocked(Ljava/lang/Object;)V
    :vi_b_end
    .catch Ljava/lang/Throwable; {{:vi_b_try .. :vi_b_end}} :vi_b_error
    return-void
    :vi_b_error
    move-exception v0
    return-void'''),
    (CC + 'w;', '.method public final w(Ljava/io/File;Ljava/lang/String;Lmc/q;Ljava/lang/String;)Ljava/lang/String;', f'''    .locals 1
    invoke-static {{}}, Lcom/turboio/addon/MiniAddon;->allowFile()Z
    move-result v0
    if-eqz v0, :vi_blocked
    invoke-virtual/range {{p0 .. p4}}, {CC}w;->turboioOriginal_w(Ljava/io/File;Ljava/lang/String;Lmc/q;Ljava/lang/String;)Ljava/lang/String;
    move-result-object v0
    return-object v0
    :vi_blocked
    new-instance v0, Ljava/lang/IllegalStateException;
    invoke-direct {{v0}}, Ljava/lang/IllegalStateException;-><init>()V
    throw v0'''),
    ('Lcom/rayneo/rayneo_venus_sdk_plugin/r4;', '.method public final E(Ljava/lang/String;Ljava/util/Map;)V', '''    .locals 1
    :vi_try
    invoke-static {p1, p2}, Lcom/turboio/addon/MiniAddon;->event(Ljava/lang/String;Ljava/util/Map;)V
    :vi_try_end
    .catch Ljava/lang/Throwable; {:vi_try .. :vi_try_end} :vi_error
    :vi_pass
    invoke-virtual {p0, p1, p2}, Lcom/rayneo/rayneo_venus_sdk_plugin/r4;->turboioOriginal_E(Ljava/lang/String;Ljava/util/Map;)V
    return-void
    :vi_error
    move-exception v0
    goto :vi_pass'''),
    ('Lcom/rayneo/venus/MainActivity;', '.method public final onPostResume()V', '''    .locals 1
    invoke-virtual {p0}, Lcom/rayneo/venus/MainActivity;->turboioOriginal_onPostResume()V
    :vi_try
    invoke-static {p0}, Lcom/turboio/addon/MiniAddon;->install(Landroid/app/Activity;)V
    :vi_try_end
    .catch Ljava/lang/Throwable; {:vi_try .. :vi_try_end} :vi_error
    return-void
    :vi_error
    move-exception v0
    return-void'''),
]
SIG = re.compile(r'META-INF/(?:MANIFEST\.MF|[^/]+\.(?:SF|RSA|DSA|EC))', re.I)
sha = lambda b: hashlib.sha256(b).hexdigest()


def die(msg):
    raise SystemExit('REFUSED: ' + msg)


def class_file(root, descriptor):
    rel = descriptor[1:-1] + '.smali'
    hits = [p for d in sorted(root.glob('smali*')) for p in [d / rel] if p.is_file()]
    hits = [p for p in hits if f' {descriptor}' in p.read_text(encoding='utf-8').split('\n', 1)[0]]
    if len(hits) != 1:
        die(f'expected one class file for {descriptor}, found {len(hits)}')
    return hits[0]


def hook(path, header, body):
    text = path.read_text(encoding='utf-8')
    if 'turboioOriginal_' in text:
        die(f'{path.name} already hooked; start from the original APK')
    lines = text.split('\n')
    if lines.count(header) != 1:
        die(f'method header not unique/found in {path.name}: {header}')
    name = re.match(r'\.method [a-z ]*?([A-Za-z_][A-Za-z0-9_$]*)\(', header).group(1)
    renamed = header.replace(f' {name}(', f' turboioOriginal_{name}(', 1)
    lines[lines.index(header)] = renamed
    path.write_text('\n'.join(lines) + f'\n{header}\n{body}\n.end method\n', encoding='utf-8')


def dex_classes(data):
    """Class descriptors defined in a DEX (header-level parse)."""
    if not data.startswith(b'dex\n'):
        die('not a DEX')
    sid_size, sid_off, tid_size, tid_off = struct.unpack_from('<IIII', data, 56)
    cdef_size, cdef_off = struct.unpack_from('<II', data, 96)

    def string(i):
        off = struct.unpack_from('<I', data, sid_off + 4 * i)[0]
        while data[off] & 0x80: off += 1
        off += 1; end = data.index(b'\0', off)
        return data[off:end].decode('utf-8', 'replace')
    out = set()
    for i in range(cdef_size):
        t = struct.unpack_from('<I', data, cdef_off + 32 * i)[0]
        out.add(string(struct.unpack_from('<I', data, tid_off + 4 * t)[0]))
    return out


def copy_zip(src, dst, replace=None, add=None):
    """Copy every non-signature entry with its original compression; replace/add selected members."""
    replace, add = replace or {}, add or {}
    with zipfile.ZipFile(src) as zin, zipfile.ZipFile(dst, 'x', allowZip64=True) as zout:
        names = zin.namelist()
        if len(names) != len(set(names)):
            die(f'duplicate members in {src.name}')
        if set(add) & set(names):
            die(f'added member collides in {src.name}: {set(add) & set(names)}')
        for info in zin.infolist():
            if SIG.fullmatch(info.filename):
                continue
            data = replace.pop(info.filename) if info.filename in replace else zin.read(info)
            zout.writestr(info, data)
        if replace:
            die(f'members to replace not found in {src.name}: {list(replace)}')
        for name, data in add.items():
            info = zipfile.ZipInfo(name, (2026, 12, 2, 0, 0, 0)); info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = 0o100644 << 16
            zout.writestr(info, data)


def patch_libapp(lib, pin):
    if sha(lib) != pin:
        die('libapp.so is not the pinned build')
    patched = bytearray(lib)
    for orig, route in ROUTES.items():
        o = lib.find(orig.encode())
        if o < 0 or lib.find(orig.encode(), o + 1) != -1 or len(route) != len(orig) or lib[o - 1] != 0x80 + (len(orig) << 1):
            die(f'route string {orig} not unique / not in the expected format')
        patched[o:o + len(orig)] = route.encode()
    diff = sum(1 for x, y in zip(lib, patched) if x != y)
    if diff > sum(len(r) for r in ROUTES.values()):
        die('unexpected libapp.so change size')
    return bytes(patched), diff


ASR_LANGUAGE = 'vi-VN'  # the stock recognizer already supports this for live captions


def force_asr_language(host, code=ASR_LANGUAGE):
    """Make the built-in AI assistant recognise `code`: force the language the
    voice_assistant_set_language_code handler applies to the recognizer. One line, in the assistant
    branch only (not the live-caption branch), so the stock Vietnamese recognition is reused."""
    f = class_file(host, 'Lcom/rayneo/rayneo_venus_sdk_plugin/p3;')
    text = f.read_text(encoding='utf-8')
    if f'const-string v15, "{code}"' in text:
        die('assistant ASR language already forced; start from the original APK')
    anchor = '    :goto_38\n'
    if text.count(anchor) != 1:
        die(f'assistant ASR language anchor not unique in p3 (found {text.count(anchor)})')
    f.write_text(text.replace(anchor, anchor + f'\n    const-string v15, "{code}"\n', 1), encoding='utf-8')


def single(a):
    """Direct-download single APK: hooks, add-on, manifest and libapp.so routes in one file, one signature."""
    src, out = pathlib.Path(a.apk), pathlib.Path(a.out)
    if out.exists():
        die(f'{out} exists')
    work = out / 'work'; work.mkdir(parents=True)
    report = {'mode': a.mode, 'input': {}, 'changes': []}
    if sha(src.read_bytes()) != SINGLE_SHA:
        die('APK is not the pinned RayNeo AI 1.0.30 direct-download file')
    if any(n.startswith('com/pairip') for n in []) or b'com.pairip' in zipfile.ZipFile(src).read('AndroidManifest.xml').replace(b'\0', b''):
        die('this APK contains the Play license check')
    report['input']['apk'] = SINGLE_SHA
    addon = pathlib.Path(a.addon).read_bytes()
    if sha(addon) != (pathlib.Path(a.addon).parent / 'addon.dex.sha256').read_text().split()[0]:
        die('addon.dex does not match addon.dex.sha256')
    host = work / 'host'
    subprocess.run(['java', '-jar', a.apktool, 'd', '--no-res', '-o', str(host), str(src)], check=True)
    moved = []
    for desc, header, body in HOOKS:
        f = class_file(host, desc); hook(f, header, body)
        rel = f.relative_to(host); dest = host / HOOK_DIR / pathlib.Path(*rel.parts[1:])
        dest.parent.mkdir(parents=True, exist_ok=True); shutil.move(str(f), str(dest)); moved.append((desc, rel.parts[0]))
        report['changes'].append(f'hook {desc} (moved from {rel.parts[0]})')
    force_asr_language(host)  # p3 stays in smali_classes4, which r4's hook already rebuilds
    report['changes'].append(f'assistant ASR language forced to {ASR_LANGUAGE} (p3)')
    rebuilt = work / 'rebuilt.apk'
    subprocess.run(['java', '-jar', a.apktool, 'b', str(host), '-o', str(rebuilt)], check=True)
    with zipfile.ZipFile(rebuilt) as z:
        new = {n: z.read(n) for n in z.namelist() if re.fullmatch(r'classes\d*\.dex', n)}
    hook_dex = 'classes8.dex'
    if hook_dex not in new or dex_classes(new[hook_dex]) != {d for d, _ in moved}:
        die('hook DEX does not contain exactly the hooked classes')
    changed = sorted({('classes.dex' if s == 'smali' else s.replace('smali_', '') + '.dex') for _, s in moved})
    for name in changed:
        if {d for d, _ in moved} & dex_classes(new[name]):
            die(f'{name} still defines a hooked class')
    z = zipfile.ZipFile(src)
    manifest = vi_manifest.patch(z.read('AndroidManifest.xml'))
    lib, diff = patch_libapp(z.read(LIBAPP), SINGLE_LIBAPP_SHA)
    marker = f'Vietnamese UI installer profile: {a.mode}\n'.encode()
    unsigned = work / 'unsigned.apk'
    copy_zip(src, unsigned, replace={**{n: new[n] for n in changed}, 'AndroidManifest.xml': manifest, LIBAPP: lib},
             add={hook_dex: new[hook_dex], ADDON_DEX: addon, 'assets/turboio/' + MODE_ASSET[a.mode]: marker})
    report['changes'] += [f'rebuilt {", ".join(changed)}', f'{hook_dex}: hooked classes', f'{ADDON_DEX}: add-on',
                          'manifest: + OtaService', f'libapp.so: {diff} bytes (update routes -> 127.0.0.1:18794)',
                          f'asset turboio/{MODE_ASSET[a.mode]}']
    env = dict(os.environ, LD_LIBRARY_PATH=str(pathlib.Path(a.zipalign).parent / 'binary-lib/linux-lib64-33_0_2'))
    aligned = work / 'aligned.apk'
    subprocess.run([a.zipalign, '-p', '-f', '4', str(unsigned), str(aligned)], check=True, env=env)
    dst = out / f'RayNeo_AI_1.0.30_VI-{a.mode}.apk'
    subprocess.run(['java', '-jar', a.apksigner, 'sign', '--ks', a.keystore, '--ks-pass', 'pass:' + a.ks_pass,
                    '--out', str(dst), str(aligned)], check=True)
    subprocess.run(['java', '-jar', a.apksigner, 'verify', str(dst)], check=True)
    subprocess.run([a.zipalign, '-c', '-p', '4', str(dst)], check=True, env=env)
    report['output'] = {'file': dst.name, 'sha256': sha(dst.read_bytes()), 'bytes': dst.stat().st_size}
    (out / 'report.json').write_text(json.dumps(report, indent=2) + '\n')
    shutil.rmtree(work)
    print(json.dumps(report, indent=2))


def main():
    ap = argparse.ArgumentParser()
    for k in ('mode', 'addon', 'apktool', 'zipalign', 'apksigner', 'keystore', 'ks-pass', 'out'):
        ap.add_argument('--' + k, required=True)
    ap.add_argument('--apks', help='folder with the 5 Play splits (blocked by PairIP; kept for reference)')
    ap.add_argument('--apk', help='RayNeo direct-download single APK (preferred)')
    a = ap.parse_args()
    if bool(a.apks) == bool(a.apk):
        die('give exactly one of --apk or --apks')
    if a.apk:
        return single(a)
    if a.mode not in MODE_ASSET:
        die('mode must be dryrun or install')
    apks, out = pathlib.Path(a.apks), pathlib.Path(a.out)
    if out.exists():
        die(f'{out} exists')
    work = out / 'work'; work.mkdir(parents=True)
    report = {'mode': a.mode, 'inputs': {}, 'changes': []}

    # 1. Pinned inputs.
    for name, pin in SPLITS.items():
        p = apks / name
        if not p.is_file():
            die(f'missing split {name}')
        digest = sha(p.read_bytes())
        if pin and digest != pin:
            die(f'{name} SHA-256 {digest} is not the pinned 1.0.30 (523) file')
        report['inputs'][name] = digest
    addon = pathlib.Path(a.addon).read_bytes()
    pinned_addon = (pathlib.Path(a.addon).parent / 'addon.dex.sha256').read_text().split()[0]
    if sha(addon) != pinned_addon:
        die('addon.dex does not match addon.dex.sha256')
    if 'Lcom/turboio/addon/MiniAddon;' not in dex_classes(addon) or 'Lcom/turboio/addon/OtaService;' not in dex_classes(addon):
        die('addon.dex is missing MiniAddon/OtaService')
    report['inputs']['addon.dex'] = pinned_addon

    # 2. Decode base, insert hooks, move hooked classes to their own DEX.
    base = apks / 'com_rayneo_venus_pub.apk'; host = work / 'host'
    subprocess.run(['java', '-jar', a.apktool, 'd', '--no-res', '-o', str(host), str(base)], check=True)
    moved = []
    for desc, header, body in HOOKS:
        f = class_file(host, desc)
        hook(f, header, body)
        rel = f.relative_to(host); dest = host / HOOK_DIR / pathlib.Path(*rel.parts[1:])
        dest.parent.mkdir(parents=True, exist_ok=True); shutil.move(str(f), str(dest))
        moved.append((desc, rel.parts[0]))
        report['changes'].append(f'hook {desc} {header.split("(")[0].split()[-1]} (moved from {rel.parts[0]})')
    rebuilt = work / 'rebuilt.apk'
    subprocess.run(['java', '-jar', a.apktool, 'b', str(host), '-o', str(rebuilt)], check=True)
    with zipfile.ZipFile(rebuilt) as z:
        new = {n: z.read(n) for n in z.namelist() if re.fullmatch(r'classes\d*\.dex', n)}
    hook_dex = 'classes8.dex'
    if hook_dex not in new:
        die('apktool did not emit classes8.dex')
    got = dex_classes(new[hook_dex])
    if got != {d for d, _ in moved}:
        die(f'hook DEX contains {sorted(got)}')
    changed = sorted({src.replace('smali_', '').replace('smali', 'classes') + '.dex' if src != 'smali' else 'classes.dex' for _, src in moved})
    for name in changed:
        if {d for d, _ in moved} & dex_classes(new[name]):
            die(f'{name} still defines a hooked class')
    manifest = vi_manifest.patch(zipfile.ZipFile(base).read('AndroidManifest.xml'))
    marker = f'Vietnamese UI installer profile: {a.mode}\n'.encode()
    base_out = work / 'base-unsigned.apk'
    copy_zip(base, base_out, replace={**{n: new[n] for n in changed}, 'AndroidManifest.xml': manifest},
             add={hook_dex: new[hook_dex], ADDON_DEX: addon, 'assets/turboio/' + MODE_ASSET[a.mode]: marker})
    report['changes'] += [f'rebuilt {", ".join(changed)} without hooked classes', f'{hook_dex}: hooked classes',
                          f'{ADDON_DEX}: install-only add-on', 'manifest: + com.turboio.addon.OtaService (connectedDevice)',
                          f'asset turboio/{MODE_ASSET[a.mode]}']

    # 3. arm64 split: route the two update-check strings to the local source.
    arm = apks / 'config_arm64_v8a.apk'
    lib = zipfile.ZipFile(arm).read(LIBAPP)
    if sha(lib) != LIBAPP_SHA:
        die('libapp.so is not the pinned 1.0.30 build')
    patched = bytearray(lib)
    for orig, route in ROUTES.items():
        o = lib.find(orig.encode())
        if o < 0 or lib.find(orig.encode(), o + 1) != -1 or len(route) != len(orig) or lib[o - 1] != 0x80 + (len(orig) << 1):
            die(f'route string {orig} not unique / not in the expected format')
        patched[o:o + len(orig)] = route.encode()
    diff = sum(1 for x, y in zip(lib, patched) if x != y)
    if diff > sum(len(r) for r in ROUTES.values()):
        die('unexpected libapp.so change size')
    arm_out = work / 'arm64-unsigned.apk'
    copy_zip(arm, arm_out, replace={LIBAPP: bytes(patched)})
    report['changes'].append(f'libapp.so: {diff} bytes, two update-check routes -> 127.0.0.1:18794')

    # 4. Other splits: unchanged content, re-signed with the same key.
    unsigned = {'com_rayneo_venus_pub.apk': base_out, 'config_arm64_v8a.apk': arm_out}
    for name in ('airuntime_resources.apk', 'config.en.apk', 'config.mdpi.apk'):
        dst = work / (name + '.unsigned'); copy_zip(apks / name, dst); unsigned[name] = dst

    # 5. zipalign (-p: page-align .so) and sign everything with one key.
    final = out / f'RayNeo_AI_1.0.30_VI-{a.mode}'; final.mkdir()
    env = dict(os.environ, LD_LIBRARY_PATH=str(pathlib.Path(a.zipalign).parent / 'binary-lib/linux-lib64-33_0_2'))
    for name, src in unsigned.items():
        aligned = work / (name + '.aligned')
        subprocess.run([a.zipalign, '-p', '-f', '4', str(src), str(aligned)], check=True, env=env)
        dst = final / name
        subprocess.run(['java', '-jar', a.apksigner, 'sign', '--ks', a.keystore, '--ks-pass', 'pass:' + a.ks_pass,
                        '--out', str(dst), str(aligned)], check=True)
        subprocess.run(['java', '-jar', a.apksigner, 'verify', str(dst)], check=True)
        subprocess.run([a.zipalign, '-c', '-p', '4', str(dst)], check=True, env=env)
        report.setdefault('outputs', {})[name] = sha(dst.read_bytes())
    bundle = out / f'RayNeo_AI_1.0.30_VI-{a.mode}.apks'
    with zipfile.ZipFile(bundle, 'x', zipfile.ZIP_STORED) as z:
        for name in unsigned:
            z.write(final / name, name)
    report['bundle'] = {'file': bundle.name, 'sha256': sha(bundle.read_bytes())}
    (out / 'report.json').write_text(json.dumps(report, indent=2) + '\n')
    shutil.rmtree(work)
    print(json.dumps(report, indent=2))


if __name__ == '__main__':
    main()
