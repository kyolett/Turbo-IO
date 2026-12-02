# TVP2 · 540×220 native sharp screen casting (experimental)

> *English translation of [README.md](README.md). If the two differ, the Chinese original wins.*

On 2026-10-23, a user tested this on an iPhone 17 Pro Max / RayNeo iOS 1.0.7 (230) / TAR2 private integrated build and reported "no problems". This release publishes the exact firmware, the original extension source and a reproducible build. One user's acceptance is not the same as verifying every phone model, every feature or background stability.

**[Download firmware / AP / SHA256SUMS / source package](https://github.com/Turbo1123/Turbo-IO/releases/tag/tvp2-tar2-20261023) · [Receiver module and integration](../../official-addon/tar2-airplay/README.md) · [Flashing steps](../../docs/TVP2_TAR2.en.md)**

## What's new

- Goes from 270×110 scaled up to 540×220 pixel-for-pixel, keeping more small text and edge detail.
- Four 55-row chunks, with a CRC per chunk and one for the whole image. A frame only switches once everything has arrived, so bad packets, missing chunks or out-of-order chunks never show half a picture.
- Still uses the existing 239,424-byte double buffer, with no third full-screen buffer. A single message is at most 14,999 bytes.
- Compatible with older TVP1 playback and the inherited menu / remote / navigation features. The phone can choose full picture, zoomed-in area, dragging and grayscale levels.
- AP is **7,435,336 bytes**, 1,024 bytes larger than TVP1 and below the 9,600,000-byte limit. Only the AP is modified; the other 14 newer stock payloads are unchanged, with the same 40 existing patch points.

This firmware **does not include the AirPlay receiver core**. Receiving, H.264 decoding and image processing happen on the iPhone; the glasses only process bounded grayscale chunks. Copyright in stock code and resources is unchanged. This project can only license the original extensions it has the right to license; the stock binary can't be treated as original source.

## Checksums

| File | SHA-256 |
| --- | --- |
| `StrixOS-1.0.5.5-TurboIO-TVP2-CANDIDATE-NOT-APPROVED.zip` | `154f0f8e68a69b8fb93f869e423081ee43969bf09c5174e8dbeac192c1047c11` |
| `nuttx_ap-TVP2.bin` | `66a2d04faa751c87f830ff324c1d9f9eb96a969ba2c65b37170cc82585970586` |

The file name keeps the original test-candidate name so it can be verified. It is published as an experimental pre-release, not a stable production build. Flash only with the complete ZIP. **Never flash the AP file on its own.** The AP is provided separately for research and comparison.

## Rebuilding

Use the [stock 1.0.5.5 ZIP of the same version](../strix-1.0.5.5/README.md). Its SHA-256 must be `2927917f976ef3c9b183253e2342a7a0c85a3e454e973876100f3158da5ec367`.

```sh
python3 build.py --stock /path/to/original.zip \
  --llvm-bin /path/to/pinned/llvm/bin --out build/reproduced
```

Before release, the exported source was rebuilt and the AP, modules and ZIP matched byte for byte. The LLVM used comes from the DevEco toolchain and serves only as an ARM compiler; it doesn't mean the firmware runs HarmonyOS. If a different toolchain produces a different hash, the script refuses to pass. `build-inputs.json` pins every compilation unit, the order and the allowlist of stock patches. Building never connects to a phone, downloads private material or flashes anything.

```sh
python3 build.py --stock /path/to/original.zip --audit /path/to/TVP2.zip
```

The 11 inherited regression groups pass, as do offline tests for the TVP1/TVP2 ARM entry points, pixels, memory sentinels, CRC / out-of-order / missing chunks, pause and exit, and timeouts. See [verification.json](verification.json) for a summary. These are not proof that every feature works on real glasses.

## Safety limits

Unofficial, high-risk experimental firmware. A full OTA may still write other stock partitions even if only the AP changed. The glasses may fail to boot, lose OTA updates or become unrecoverable. Beginners should use the official firmware and not try this. You handle installation, signing, accounts and flashing troubleshooting yourself, at your own risk, with no brick-recovery guarantee. Disclaimers apply to the extent the law allows; they don't exclude liability that can't legally be excluded.

For restoring stock, see the [stock firmware and recovery notes](../strix-1.0.5.5/README.md). Restoring is not a hardware brick-recovery guarantee. Never skip the candidate verification, the "software ready" check, the one-time authorization or releasing the post-flash protection.
