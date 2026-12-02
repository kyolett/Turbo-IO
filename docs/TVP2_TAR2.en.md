# TVP2 / TAR2 · Sharp screen casting: installation and acceptance

> *English translation of [TVP2_TAR2.md](TVP2_TAR2.md). If the two differ, the Chinese original wins.*

## Version and public scope

| Part | Status in this release |
| --- | --- |
| iOS receiver | TAR2. A user tested it on an iPhone 17 Pro Max / 1.0.7 (230) private integrated build and reported it passing. A standalone GPLv3 receiver SDK is public; no private merged / signed IPA is provided |
| Glasses firmware | Stock 1.0.5.5 baseline + TVP2. The exact ZIP / AP, checksums and reproducible extension source are published |
| Android | The AirPlay receiver was not ported this round. "The repo already has an Android add-on" does not mean this feature works on Android |
| Older stock firmware / TMG2 / TVP1 | Can't run the new 540×220 chunk protocol. The handshake refuses, and you can't get sharp casting just by updating the phone |

Visible source doesn't mean any old phone add-on can use it. Beginners should keep using the official app and firmware. Developers must integrate, build and sign the GPL receiver SDK themselves; combining it with a closed-source host app and redistributing binaries also needs a license review. You still have to sort out WeChat Reading and NetEase accounts yourself; no logged-in state is included.

## Phone side

The full private integrated build contains personal material and signatures and is **not publicly downloadable**. Public developers build the receiver with the [TAR2 SDK](../official-addon/tar2-airplay/README.md) and connect it to an iOS host they legally use, following the integration contract. For the stock 1.0.7 input and the existing SDK reference, see [ios107-edition](../official-addon/ios107-edition/README.md). The older APP107/TMG2 packager is still pinned to the old candidate; don't mistake it for TVP2 support.

If you port an existing OTA component yourself, you must keep the original protection and update the candidate ZIP, AP, the 15 unpacked files, and the size / hash of every chunk as a complete set for TVP2. You can't just change the name or swap the download URL. Hard-coding "verification passed" is not a substitute for a real read-back.

## Installing the firmware (on a phone build with the TVP2 gate wired up)

1. Export or back up the data you need from the phone app. Make sure the glasses have at least 50% battery, go back to the home screen, and end any recording, memo, navigation, music, reading, camera, Mentra or other task.
2. Download the complete TVP2 ZIP for this release and compare it with the [pinned SHA](../firmware-research/strix-1.0.5.5-tvp2/README.en.md) using `shasum -a 256 <ZIP>`. The AP on its own is not a flashing input.
3. On the phone: TurboIO → Settings → Diagnostics & experimental firmware → TVP2. The built-in candidate or the imported ZIP must genuinely pass verification.
4. Turn on "15-minute download-only acceptance", go back to the stock firmware page, check, download, and wait for "Software ready". This step does not authorize installation.
5. Read back the official unpacked directory and check all 15 payloads and the manifest one by one. If there's an old TVP1 cache, an incomplete package or a hash mismatch, stop. Don't keep forcing the flash.
6. Manually confirm the exact candidate is **TVP2**, the battery level and that the glasses are idle on the home screen, grant the permission for this upgrade, then start installing through the official flow. If the authorization expires, redo the pre-check on the page. Old authorizations are never replayed.
7. During the upgrade, don't power off, cut the connection or start other tasks. If the state is unclear, don't tap repeatedly, restart or release the protection.
8. Once the glasses return to the home screen on their own and you've checked the display looks normal, complete these on the protection page: "Returned home naturally: allow read-only check" and "Display checked: release result protection" (titles may vary by client version). Only go back to daily official features once you've confirmed authorization is 0, nothing is transferring and result protection has ended. Otherwise the phone may keep blocking official features.

## Testing screen casting

The receiving iPhone and the sending device must be on the same Wi-Fi, with local network access allowed. Keep the receiver page in the foreground. Tap Start, then on **another** iPhone / iPad / Mac open Control Center, choose "Screen Mirroring → Turbo IO" and enter the PIN shown. No extra Mac or server is needed, but you can't skip the receiving phone itself.

Start with a landscape home screen, photos or a large-text web page, not protected streaming content. Full picture keeps the aspect ratio, so portrait content may be very narrow. For small text, use zoomed-in area and drag to position it. 8 gray levels / 10 target fps are the defaults; you can compare 4/8/16 gray levels. Higher quality increases the data sent, and the target frame rate isn't the actual frame rate.

Check each stage separately: Bonjour service published → connected → video received → phone decodes → glasses confirm complete frames → image is clear on the lens. A short press pauses or resumes; a long press exits. Afterwards, check it closed normally, then test the stock heads-up view, recording / memo and the older apps. Receiving with the screen locked or in the background isn't supported in this release.

## Test results and limits

On 2026-10-23 a user reported the sharp version tested without problems. Local metadata read-back: 1280×720 source, 540×220 output, 16 gray levels, 3,470 decoded frames with zero decode errors, 186 frames fully confirmed by the glasses, closed normally. Only these summaries are published, not raw logs, content, device identity or PIN. This doesn't mean every sending device, long-term stability, every stock feature or every model has passed.

This release doesn't claim a classic-Bluetooth hardware limit, a fixed 30 fps, 4K or permanent background receiving, and doesn't count Bluetooth submissions as frames actually shown. Preferring MFi alone also doesn't prove what link type is actually in use.
