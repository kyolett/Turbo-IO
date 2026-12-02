# Vietnamese interface for RayNeo iO (experimental, untested on glasses)

This folder builds an OTA package in which the glasses' **"Polski"** interface language shows **Vietnamese**. Choose *Polski* in the RayNeo app and the glasses' menus, status messages and prompts appear in Vietnamese.

> **Status: built and verified offline only. It has never been installed on real glasses, and there is currently no tested way to install it on Android.** Read "Installing" below before doing anything with the ZIP.

## How it works

The glasses firmware (`nuttx_ap.bin`) contains one table of `(key, text)` pointer pairs per interface language: 11 languages, 375 keys in Strix OS 1.0.7.15 (Polish, Korean, Traditional Chinese ×2, Japanese, Italian, Spanish, German, French, Simplified Chinese, English). The glasses already include fonts that can draw Vietnamese.

`build_vi.py`:

1. finds the language table and its Polish section automatically (no hard-coded offsets);
2. appends the 375 Vietnamese strings from `vi.json` after the stock image, keeping the image's last 8 bytes (trailer) at the very end, the same layout Turbo IO uses for its add-on code (firmware mapped at `0x10190000`);
3. points each Polish entry at its Vietnamese string, leaving the keys unchanged;
4. updates `Size`/`Md5` of `nuttx_ap.bin` in `OtaFileInfo.json`; the other 18 files stay byte-identical;
5. re-reads the result and checks that nothing else changed: the other 10 languages, startup records, trailer and other files. It refuses to patch an already-patched file.

Result for 1.0.7.15: AP grows from 9,193,116 to 9,206,244 bytes (limit used by Turbo IO: 9,600,000).

**Why the appended location should be readable:** for 1.0.7.15 the Vietnamese strings start at `0x10a546c0`, exactly where Turbo IO's CROWN2 build for the same firmware places its 204,672-byte add-on module (code plus its own on-screen text), which users have run on real glasses. Writing Vietnamese over the Polish text in place was checked and rejected: Polish-only text is 11,450 bytes in 172 scattered pieces, 19 of them partly shared, while Vietnamese needs 13,082 bytes.

**Your glasses' version matters:** this build is for **Strix OS 1.0.7.15** only.

## Build

```sh
python3 vietnamese-ui/build_vi.py \
  --stock firmware-research/strix-1.0.7.15/stock/Strix-OS-1.0.7.15-original.zip \
  --out StrixOS-1.0.7.15-Vietnamese-UI-TEST.zip
```

No dependencies beyond Python 3.8+. The output must not already exist.

## Improving the translation

All text lives in `vi.json` (key → Vietnamese). Rules:

- Keep every placeholder (`%s`, `%d`, `%ld`, `%.1f`, `%u`, `%%`) **in the same order**; the build refuses mismatches.
- Keep menu labels (`launcher.applist_*`) short; the display is small.
- `aisubtitle.ready.src_lang` / `target_lang` are placeholders ("EN"/"ZH") and are left as-is.
- Brand and feature names RayNeo keeps in English in other languages (Life Log, WorkPal, RayNeo AI) are kept.

## Installing (not solved yet)

Installing a modified package needs a phone app that can push it through the official update path. On Android, the only known route is Turbo IO's add-on, and today it:

- only accepts one exact package, Turbo IO's **TVP2** (Strix OS **1.0.5.5** base), pinned by hash in `android-addon/src/com/turboio/addon/OtaPackage.java`;
- only supports RayNeo AI Android **1.0.6 (216)** or **1.0.7 (230)**, pinned by hash;
- has never been used on Android to flash a 1.0.7.x-based package.

So this package would need a new pin set in that add-on (matching the 1.0.7.15 file list), a rebuild of the add-on APK from the matching official APK, and a first-ever test on real glasses. The package must also be built from **the same stock version your glasses run**; if your glasses are newer than 1.0.7.15, that stock OTA ZIP is needed first.

## Risks

Same as any custom firmware: a failed or interrupted install can leave the glasses unable to boot or unable to receive updates, and returning to stock is not guaranteed. Official RayNeo updates will replace this firmware. Non-commercial research only (PolyForm Noncommercial 1.0.0, see the repository LICENSE); RayNeo's firmware remains RayNeo's.
