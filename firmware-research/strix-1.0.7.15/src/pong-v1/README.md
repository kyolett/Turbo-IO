# pong-v1 · crown-controlled Pong for Strix OS 1.0.7.15

A single-player Pong vs. a CPU opponent, built as a native AP page for the glasses:
the ball and paddles render on the lens, the **crown** moves your paddle, the
confirm key serves, back exits. This is the only way the crown can drive a game —
the dial is read on the glasses (`rayneo_wheel_read`), never forwarded to the phone,
and the phone→glasses lanes can't animate (card handshake is multi-second; the
subtitle overlay is ~1 fps). So the game has to live in the firmware, next to the
menu8 runtime.

## What's here, and what's proven

| File | Role | Status |
|---|---|---|
| `pong_core.{h,c}` | Pure game logic (physics, CPU AI, scoring, serve) | **Host-tested, passes** |
| `pong_native.c` | Render binding to stock LVGL object wrappers | **Compiles under firmware ABI; all symbols resolve via link.ld** |
| `pong_page.c` | Timer loop + crown/keypad input + open/close | **Compiles under firmware ABI** |
| `gameplay-trace.txt` | ASCII dump of a live match | — |
| `test-results.txt` | Host test output | — |

- **Core is deterministic and self-contained** — references zero external symbols,
  holds all state in `PongState` (no writable globals: the linker asserts
  `.data`/`.bss` are empty). Tests cover determinism, bounds invariants, serve
  mechanics, restart, exit, an idle player losing 0–7, and a tracking player
  winning 7–0 over a 686-bounce match (real rallies, guaranteed to terminate).
- **Bindings are ABI-correct** — compiled with the project's exact flags
  (`--target=arm-none-eabi -mcpu=cortex-m33 -mthumb … -Werror`). Every external
  Pong uses is already in `../../link.ld` (LVGL object/label wrappers, the stream
  timer, `stream_memalign`/`free`, `stream_invalidate`, `tap_random`).
- Footprint: ~1.8 KB text, 0 data/bss — trivial against the ~202 KB module headroom.

## What is NOT done here, and why

A **flashable image cannot be produced in this environment**, and one built here
should not be flashed:

1. **Toolchain.** The firmware is byte-pinned to **LLVM 15.0.4**; `build.py` is a
   reproducer that asserts the module SHA and every trampoline. Only LLVM 18 is
   available here — a different compiler changes the module bytes and invalidates
   all 27 hand-computed detour edits.
2. **Trampoline regeneration.** Adding these units enlarges the module, moving the
   `m8_*` hook entry addresses, so the detour edits must be recomputed. The repo
   pins the *outputs* (before/after hex), not the generator.
3. **On-device bring-up.** Points marked `ABI?` in the source — the allocator and
   timer argument order, the `LV_ALIGN` values, and the wheel/keypad hook codes —
   can only be confirmed on hardware. A wrong guess bricks the glasses.

## Finishing it (fork maintainer, with the device in hand)

1. Build the full module (88 existing units **+** these 3) with **LLVM 15.0.4**,
   adding the 3 files to `build-inputs.json → sources`.
2. Add the launch tile + route "open selected" → `pong_page_open`, and forward the
   live wheel/keypad hooks to `pong_page_wheel` / `pong_page_key` (see the design
   block at the end of `pong_page.c`).
3. Regenerate the detour edits for the enlarged module; repackage the OTA (AP
   MD5/length, `OtaFileInfo.json`, ZIP SHA).
4. Bring up on-device with the **stock-restore ZIP ready** (`stock/`): confirm the
   `ABI?` items one at a time, screen-off/overlay guards, then crown feel.

Keep stock firmware as the daily driver until crown feel and exit are verified.
