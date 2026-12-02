"""Fill the GENERATED block of OtaPackage.java from the stock and Vietnamese OTA ZIPs.

usage: python3 pins.py STOCK.zip CANDIDATE.zip
Requires javac/java (computes the manifest fingerprint with the add-on's own BoundedJson).
"""
import hashlib, json, pathlib, subprocess, sys, tempfile, zipfile

here = pathlib.Path(__file__).resolve().parent
src = here.parent / 'src' / 'com' / 'turboio' / 'addon'
stock_zip, cand_zip = map(pathlib.Path, sys.argv[1:3])
sha = lambda b: hashlib.sha256(b).hexdigest()
md5 = lambda b: hashlib.md5(b).hexdigest()

with zipfile.ZipFile(stock_zip) as z:
    stock = {n: z.read(n) for n in z.namelist()}
with zipfile.ZipFile(cand_zip) as z:
    names = z.namelist()
    cand = {n: z.read(n) for n in names}
zip_bytes = cand_zip.read_bytes()
assert set(stock) == set(cand), 'member sets differ'
for n in cand:
    if n not in ('nuttx_ap.bin', 'OtaFileInfo.json'):
        assert cand[n] == stock[n], f'{n} changed'

# Stock manifest fingerprint, computed by the add-on's own Java code.
with tempfile.TemporaryDirectory() as t:
    out = pathlib.Path(t)
    srcs = [src / f for f in ('BoundedJson.java', 'OtaPackage.java')] + [here / 'CanonicalManifest.java']
    # OtaPackage needs constants to compile; compile against a stub block first.
    stub = (src / 'OtaPackage.java').read_text(encoding='utf-8')
    start, end = stub.index('// GENERATED-BEGIN'), stub.index('// GENERATED-END')
    stub = stub[:start] + '''// GENERATED-BEGIN
 static final int ZIP_SIZE=0, AP_SIZE=0; static final String ZIP_SHA="", AP_SHA="";
 private static final int STOCK_AP_SIZE=0; private static final String STOCK_AP_MD5="", STOCK_MANIFEST="";
 private static final String[] PINS={};
 ''' + stub[end:]
    (out / 'OtaPackage.java').write_text(stub, encoding='utf-8')
    (out / 'stock.json').write_bytes(stock['OtaFileInfo.json'])
    subprocess.run(['javac', '-encoding', 'UTF-8', '-d', str(out / 'cls'), str(src / 'BoundedJson.java'),
                    str(out / 'OtaPackage.java'), str(here / 'CanonicalManifest.java')], check=True)
    stock_manifest = subprocess.check_output(['java', '-cp', str(out / 'cls'), 'com.turboio.addon.CanonicalManifest',
                                              str(out / 'stock.json')], text=True).strip().splitlines()[-1]
assert len(stock_manifest) == 64

rows = json.loads(cand['OtaFileInfo.json'])
assert len(rows) == len(cand) - 1
ap = cand['nuttx_ap.bin']
pins = [f'{n} {len(cand[n])} {sha(cand[n])}' for n in sorted(cand)]
block = ['// GENERATED-BEGIN',
         f' static final int ZIP_SIZE={len(zip_bytes)}, AP_SIZE={len(ap)};',
         f' static final String ZIP_SHA="{sha(zip_bytes)}";',
         f' static final String AP_SHA="{sha(ap)}";',
         ' // Restoring the AP row to the stock values must reproduce the stock 1.0.7.15 manifest exactly.',
         f' private static final int STOCK_AP_SIZE={len(stock["nuttx_ap.bin"])};',
         f' private static final String STOCK_AP_MD5="{md5(stock["nuttx_ap.bin"])}";',
         f' private static final String STOCK_MANIFEST="{stock_manifest}";',
         ' // Every member except nuttx_ap.bin and OtaFileInfo.json is byte-identical to stock 1.0.7.15.',
         ' private static final String[] PINS={'] + \
        [f'  "{p}"' + (',' if i < len(pins) - 1 else '};') for i, p in enumerate(pins)] + [' // GENERATED-END']
text = (src / 'OtaPackage.java').read_text(encoding='utf-8')
start, end = text.index('// GENERATED-BEGIN'), text.index('// GENERATED-END') + len('// GENERATED-END')
(src / 'OtaPackage.java').write_text(text[:start] + '\n'.join(block) + text[end:], encoding='utf-8')
print(json.dumps({'zipSize': len(zip_bytes), 'zipSHA256': sha(zip_bytes), 'apSize': len(ap), 'members': len(pins),
                  'stockManifest': stock_manifest}, indent=2))
