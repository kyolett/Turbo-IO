# Ebook reader on the glasses — how Turbo IO does it, and the port

## How the home-menu apps work (what you asked me to find out)

The glasses home menu is the **stock** RayNeo launcher. Turbo IO hooks it
(`m8_hook_ctor/show/wheel/confirm/vm_event` in the AP) and **injects extra app
tiles** into the list (`menu_catalog.c`: 9 custom "TurboIO" items, ids 8–16,
alongside the stock apps). When the crown lands on a custom tile and you confirm,
`tio107_menu_confirm` routes it to a `custom(owner,item)` dispatch instead of the
stock handler — that's how Reading, Music, Nav, etc. appear and launch.

## The reader is already (mostly) what you want

`weread-v1` on the glasses is a **generic streaming text reader**, not a
WeRead-specific thing:

- Glasses side shows a **bookshelf** (covers + title + author, 4 per page), lets you
  **pick with the crown**, then shows **pages of text** with crown page-turns, a
  **progress** footer, and optional **teleprompter auto-scroll**.
- The **phone** holds the book and streams it over a tiny protocol (`TWR1`,
  `reader.c` / `ReaderCodec.java`): the glasses ask for a shelf window or a line
  window; the phone replies with `BEGIN/CHUNK/COMMIT`.
- The Android companion (`ReaderLibrary.java`) **already imports your own local
  files, lists up to 1000 on the shelf, and streams them to the glasses** — today
  for UTF-8 **TXT** (`importText`, `read`, `ReaderCodec.wrap/shelf/window`).

So "import files, pick from multiple, display on the glasses" already exists. The
only missing formats are **EPUB and PDF**, and the only missing piece on your
current firmware is the **menu itself** (you reverted it to the stock launcher).

## What this port adds

- **`ReaderImport.java`** — turns an imported file into plain UTF-8 text for
  `ReaderCodec.wrap`:
  - **TXT** — passthrough + UTF-8 validation + BOM strip.
  - **EPUB** — pure JDK (no library): unzip, read the OPF spine, extract each
    chapter's text in reading order, strip tags/scripts/styles, decode entities.
    **Tested on host** (`ReaderImportTest`): spine order, entity decoding, and
    exclusions all pass.
  - **PDF** — routed to `PdfText` (placeholder). See below.
- Wiring: `ReaderLibrary.importText` currently takes TXT bytes. Point the import
  button at `ReaderImport.extract(name, bytes)` first; everything downstream
  (shelf, streaming, crown reading) is unchanged.

## The honest gaps to a running build

1. **PDF.** Unlike TXT/EPUB, PDF text can't be pulled with the JDK/Android alone
   (positioned glyphs, per-font encodings, Flate compression). Either bundle a slim
   PDF text extractor into the reader **plugin** (mind the 6 MiB plugin cap — full
   PDFBox won't fit; a trimmed content-stream + Flate + encoding decoder can), or
   build the reader into the **host add-on** (no size cap, but that's the ~500 MB
   app reinstall you want to avoid). TXT + EPUB work regardless.
2. **Where the companion runs.** `ReaderLibrary`/`ReaderCodec`/`ReaderBridge` live
   in the full Turbo IO `android-addon`, not your lean installer app. To get them on
   your phone without a reinstall, they ship as an **imported plugin (.dex)** — which
   has to be built by **CI** (there's no Android SDK in the build session here).
3. **The home menu is firmware.** Re-enabling the TurboIO menu + reader tile on your
   glasses is a **firmware flash** — same toolchain/bring-up wall as before, but this
   is re-enabling existing, device-tested code (lower risk than net-new). Ideally
   re-done with **English** labels so you keep the stock-menu feel you preferred.
