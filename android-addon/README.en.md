# Turbo IO Android · TVP2-only add-on (host 1.0.6 / 1.0.7)

> *English translation of [README.md](README.md). If the two differ, the Chinese original wins.*

**2026-10-23: the Android add-on now only supports TVP2 firmware.** Supported hosts are RayNeo AI 1.0.6 (216) and 1.0.7 (230). The 1.0.5 host, the TAP1 / TMIG1 candidates and the old self-sent flashing flow are no longer supported. This is unofficial, non-commercial research source code. It is not a stable release, and not a standalone Android Bluetooth SDK.

**Experimental source; full-feature testing on real devices isn't finished.** A PR #48 contributor reported verifying the basics, menus / remote photo / TDC1 and TDG1 diagnostics on 1.0.7 + TVP2. Every other new feature still needs to be verified on a real device, one by one. The maintainer's offline checks don't replace device testing and don't mean it works on every phone model.

## Progress toward parity with iOS 1.0.7

The goal is to match [iOS 1.0.7 APP107](../official-addon/ios107-edition/README.md), except for the AirPlay receiver. Work proceeds in stages; see the [parity roadmap](../docs/superpowers/plans/2026-10-23-android-ios-parity.md).

| Stage | Contents | Status |
| --- | --- | --- |
| 1 Basics | Host 1.0.6/1.0.7, TVP2 upgrade candidate, TVP2 dashboard compatibility | Implemented; contributor reports it passing on a real device with 1.0.7 |
| 2 Native glasses features | 2- or 3-row menus, remote photo, vector road-map navigation, contextual English, TDC1 test card | Implemented; menus / photo / TDC1 have contributor feedback from a real device; navigation and English still need verifying |
| 3 Diagnostics | Glasses runtime state, glasses logs, caption navigation, A2UI / to-do protocol acceptance | Implemented; TDG1 has contributor feedback from a real device; the rest still needs verifying |
| 4 Phone-side features | Notification history, enhanced memo, DiDi sandbox, knowledge base and Agent, saving all-day memo audio, recording cleanup | Implemented and tested offline; still needs real-device verification |
| 5 Display | TDP1 flexible display, TIMG v2 single-image transfer, TVP2 sharp screen casting | Implemented and tested offline; still needs real-device verification. Local video / test patterns only; no phone screen mirroring |
| Deferred | Dots (also unfinished on iOS), local translation, Watch remote (Apple only) | — |

## What's included and what isn't

| Module | Public scope |
| --- | --- |
| Model / Tools / TTS | Custom AI model, search tools, on-device or configurable cloud voice. No personal service keys |
| Navigation / Music / Pomodoro | Native communication, playback / lyrics / covers, navigation and timer control. Needs TVP2 and your own service setup |
| WeChat Reading | Bookshelf, stats, cover processing, TXT and a built-in original test book. **No web content and no cookie entry** |
| Dashboard / App gallery | Cards, four-slot mini-apps, 20 offline templates and a developer entry point. **Custom cards only work on TVP2.** On stock / TMIG1 / TMG2 1.0.5.5 the install command was removed, so the add-on stops before sending and tells you to flash TVP2 |
| News / Cloud captions / Background | Settings and implementation are public. Server availability, long-term background behavior and different phone models need separate verification. No offline translation |
| Firmware upgrade | The only candidate is **TVP2** (based on Strix OS 1.0.5.5): fixed ZIP / AP / 16 members, download only, one-time authorization (type `TVP2`), official upgrade path, 2-minute pre-check, release protection after you check the lens manually |

Key items still to verify for the new features: the 64 KiB TIMG file channel, the glasses-log receive directory and taskId, official to-do receipts and the send-queue hook, and `parallel_tool_calls` support in the model service. Sharp screen casting only runs in the foreground, and the target frame rate isn't the actual frame rate. Video extracts normal frames at the target timing, and a short press to pause freezes the playback position. No AirPlay receiver or Android screen-recording foreground service was added.

The reference project for the WeChat Reading web adapter is **AGPL-3.0 open source, not closed source**. The current combination hasn't resolved license compatibility, so that part was removed from the source. Developers must adapt it themselves while respecting the license and service permissions; see the [boundary notes](docs/INSTALL_AND_FLASH.en.md#why-wechat-reading-has-no-web-content). Local private config, cookies, signing keys and accounts are not published.

**You handle WeChat Reading / NetEase Cloud Music logins, memberships and service permissions yourself.** No accounts, login-on-your-behalf, cookie retrieval or bypassing of risk controls are provided. Ordinary users should keep using the official app and stock firmware, and shouldn't flash blindly for these features.

## Fixed inputs

| Input | SHA-256 |
| --- | --- |
| RayNeo AI 1.0.6 (216) APK (China channel) | `4c1c57ae811cb959478efb5ec510000f7f51ddcb427afff369b1582c66b60206` |
| RayNeo AI 1.0.7 (230) APK (international channel) | `30239f65d910cf7008cfdf6cfacd5c068c5877068b4a637027786377a9ce4f91` |
| [TVP2 ZIP](https://github.com/Turbo1123/Turbo-IO/releases/tag/tvp2-tar2-20261023) `StrixOS-1.0.5.5-TurboIO-TVP2-CANDIDATE-NOT-APPROVED.zip` | `154f0f8e68a69b8fb93f869e423081ee43969bf09c5174e8dbeac192c1047c11` |

Official source: [RayNeo AI Android official download page](https://rayneo.cn/commonPage/venus/appDownload/index_m.html). If a checksum doesn't match, stop. You can't support a new version just by editing the allowlist.

## Building from source

Requires a JDK, Node, Python 3, apktool (2.12.1), Android SDK `platforms;android-36` and `build-tools;36.0.0`, and a C compiler (clang, matching upstream; Debian GCC 14 rejects the research source because of `-Werror=misleading-indentation`). Install the Python SDK dependencies as described in `dashboard-service/README.md`.

```sh
# Test inputs (do not unzip): TVP2 is the only candidate; TMIG1 / stock 1.0.5.5 / TAP1 are used to verify they get rejected.
# official-addon/build/strix-1.0.5.5-tvp2/StrixOS-1.0.5.5-TurboIO-TVP2-CANDIDATE-NOT-APPROVED.zip
# official-addon/build/strix-1.0.5.5-tmig1/StrixOS-1.0.5.5-TurboIO-TMIG1-CANDIDATE-NOT-APPROVED.zip
# official-addon/build/strix-1.0.5.5-tmig1/Strix-OS-1.0.5.5-original.zip
# official-addon/build/app-ap-20260927-test-01/StrixOS-1.0.4.12-TAP1-TEST-01-CANDIDATE-NOT-APPROVED.zip

export ANDROID_SDK_ROOT=/path/to/Android/sdk
export TURBO_SDK_PYTHON=/path/to/python-with-dashboard-sdk-dependencies
apktool d --no-res -o android-addon/build/host-107 /path/to/RayNeo_AI_1.0.7.apk   # or host-106 + 1.0.6
bash android-addon/build.sh
node android-addon/package.mjs /path/to/RayNeo_AI_1.0.7.apk
node android-addon/official-ota-source.mjs android-addon/build/host-107/lib/arm64-v8a/libapp.so android-addon/build/ota-route-107
python3 android-addon/package-official-ota-preparation.py --guarded \
 /path/to/RayNeo_AI_1.0.7.apk \
 android-addon/build/TurboIO-RayNeo-1.0.7-unsigned.apk \
 android-addon/build/ota-route-107/libapp.so \
 android-addon/build/TurboIO-GUARD-107-unsigned.apk
```

Then sign it with the Android SDK's `zipalign` and `apksigner`, using **your own signing key**. You must keep using the same key to install over versions you signed before. Don't commit the key to the repository. A preparation package built without `--guarded` does not allow upgrades; don't confuse it with the real experimental gate.

You can run `python3 android-addon/tests/PrivateArtifactAudit.py /path/to/signed.apk` to check the extension DEX and allowed resources, credential patterns and test doubles. It doesn't replace a manual review. Private data lives in the phone's app sandbox; don't export the sandbox from your phone and repackage it.

[TVP2 firmware and flashing notes](../docs/TVP2_TAR2.en.md) · [TVP2 firmware source](../firmware-research/strix-1.0.5.5-tvp2/README.en.md) · [Developer SDK](../docs/DEVELOPER_ECOSYSTEM.en.md) · [1.0.5 / TAP1 historical install guide (not the current flow)](docs/INSTALL_AND_FLASH.en.md) · [1.0.4 history](docs/ANDROID_104_HISTORY.md)
