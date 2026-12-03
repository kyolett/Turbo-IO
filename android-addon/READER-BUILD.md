# Reader: PDF / EPUB / TXT on the glasses — build & install

Your own files on the glasses home-menu reader (bookshelf → pick with the crown → pages →
progress → auto-scroll). The on-glasses reader and the home-menu tile already exist in the
Turbo IO firmware; this change makes the **phone companion** import **PDF, EPUB and TXT** (it
was TXT-only) and gives the reader screen an **English** UI.

## What changed (all in `src/com/turboio/addon/`)
- **`ReaderImport.java`** (new) — file → UTF-8 text. EPUB (unzip + OPF spine + tag/entity strip,
  pure JDK) and TXT (validate/BOM) here; PDF via `PdfText`. Unknown/extension-less → TXT.
- **`PdfText.java`** (new) — pure-JDK PDF text extractor: raw + FlateDecode streams, Tj/TJ/'/"
  operators, literal/hex strings, escapes, WinAnsi punctuation, positioning → line breaks.
  Best-effort: scanned or CID-font PDFs yield little text and fail cleanly (no OCR).
- **`ReaderLibrary.java`** — `importText` → **`importFile(name,bytes,book)`**: runs
  `ReaderImport.extract`, stores the extracted text, titles from the file name or first line;
  English notes; added `removeLocal`.
- **`ReaderUI.java`** — rewritten in English for local files: Import (PDF/EPUB/TXT), shelf list,
  Open on glasses / Replace / Remove, Send shelf, auto-scroll, speed, stop/resume.

Nothing downstream changed: `ReaderCodec`/`ReaderBridge` stream exactly as before, so the
glasses reader, crown paging and progress are untouched.

## Tested (host, no device)
`ReaderImportTest` and `PdfTextTest` (in this zip) pass: EPUB spine order + entities + script
exclusion; TXT/BOM; PDF raw/Flate/Tj/TJ/hex/escapes/WinAnsi; clean failures. Run:
```
javac -d out com/turboio/addon/PdfText.java com/turboio/addon/ReaderImport.java \
      ReaderImportTest.java PdfTextTest.java
java -cp out ReaderImportTest && java -cp out PdfTextTest
```

## Build the installable (needs the Android SDK — not available in the chat session)
```
export ANDROID_SDK_ROOT=/path/to/android-sdk     # build-tools;36.0.0, platforms;android-36
android-addon/build.sh                            # runs tests + d8 -> build/dex/classes.dex
```
Then package `classes.dex` into the RayNeo AI 1.0.30 APK the same way as before (apktool +
uber-apk-signer with your keystore) and install. The clean RayNeo APK stays local — never
committed to the fork.

## Firmware (home-menu reader tile)
Flash the **with-menu** build `StrixOS-1.0.7.15-Crown2-Vietnamese.zip` (the reader tile lives on
that menu). Because the installer pins the firmware hash, the APK above must be re-pinned to this
ZIP (one rebuild), then it flashes like the earlier firmwares — stock-restore kept ready.
