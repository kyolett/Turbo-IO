# Turbo IO · Unofficial SDK for RayNeo iO (雷鸟 iO)

> **English translation** of [README.md](README.md) (Chinese). If the two differ, the Chinese original wins. Translated docs end in `.en.md`; links point to English versions where they exist, otherwise to the Chinese original.
>
> This is a non-commercial fork. Original project: [Turbo1123/Turbo-IO](https://github.com/Turbo1123/Turbo-IO). License: [PolyForm Noncommercial 1.0.0](LICENSE). Required Notice: Copyright (c) 2026 Turbo IO contributors.

![Turbo IO · Android and iOS source is public: dashboard, native apps and developer SDK](docs/screenshots/android-ios-release-hero-20260927.png)

**Android and iOS source code is public.** A research project for developers: an SDK for RayNeo iO smart glasses, phone app extensions and apps that run on the glasses. It covers your own AI, music, reading, navigation, a Pomodoro timer, and SDKs for custom dashboards and mini-apps. **It is not a finished product for beginners to flash and use. Native HarmonyOS is no longer updated; its historical source is kept for reference.**

*The header image is an AI-generated promotional illustration, not a real-device screenshot, and doesn't imply official endorsement. "Public / open source" here means the listed original extension source is available; actual rights follow the non-commercial license and each third-party license, and this is not an unrestricted commercial license.*

Original code is for learning, research and non-commercial use only, under [PolyForm Noncommercial 1.0.0](LICENSE). It may not be used commercially or distributed for a fee without permission. Besides the source and explicitly listed dependencies, the Releases provide decrypted stock IPAs as input for the iOS extension, plus the **unofficial Android 1.0.5 full add-on APK / high-risk experimental firmware** described below. Copyright in the stock parts stays with their owners and is not relicensed by distributing a modified package. **No personal keys, cookies, accounts or signing keys are provided, and no merged IPA / HAP.** You configure third-party services yourself.

**Docs updated: 2026-11-28** · Dates mark when docs were organized or when the noted test was recorded, not a full regression on that day.

**2026-11-28 · Strix OS 1.0.7.15 / iOS 1.0.30 (523) · T10715-CROWN2** · [Firmware, stock IPA and SHA-256](https://github.com/Turbo1123/Turbo-IO/releases/tag/strix-10715-crown2). Migrates the custom menu and dashboard cards, switches to the new stock crown step handling, and keeps official navigation. Stock firmware, rebuildable custom firmware and the stock unsigned IPA are public. [Flashing and acceptance](firmware-research/strix-1.0.7.15/README.md) · [Restore stock](firmware-research/strix-1.0.7.15/stock/README.md) · [IPA audit](official-apps/ios/1.0.30/README.md)

**2026-11-10 · RayNeo AI iOS 1.0.21 (build 1) and Strix OS 1.0.6.11** · [Download custom firmware, stock firmware, decrypted stock IPA and SHA-256](https://github.com/Turbo1123/Turbo-IO/releases/tag/strix-10611-tmig2-video-r1). TMIG2-VIDEO-R1 fixes the full-screen video handshake timeout on the glasses and adds diagnostics for head-up wake failures. The published source rebuilds the identical ZIP. All 17 unpacked files of R1 were checked on a 17 Pro Max; the video fix passed ARM offline replay, and playback on real glasses still needs verifying. The TBV3 standalone Bluetooth speed test still has known problems. [Flashing, verification and firmware source](firmware-research/strix-1.0.6.11/README.md) · [Restore stock](firmware-research/strix-1.0.6.11/stock/README.md) · [Stock IPA notes](official-apps/ios/1.0.21/README.md)

**Previous experimental update: [TVP2 / TAR2 · 540×220 native sharp screen casting](#tvp2-tar2-update)** · [Firmware and checksum downloads](https://github.com/Turbo1123/Turbo-IO/releases/tag/tvp2-tar2-20261023) · [Install and test guide](docs/TVP2_TAR2.en.md). Another device casts to an iPhone, which forwards to the glasses; full picture / zoomed-in area and adjustable grayscale; a user's real-device test passed. **The AirPlay receiver module alone uses GPLv3; see the [local license notes](official-addon/tar2-airplay/README.md). Licenses of other directories are unchanged.** This round only supports iOS, needs TVP2, provides no personal merged IPA, and doesn't support receiving with the screen locked or in the background.

**1.0.7 phone support: [iOS 1.0.7 (230) · APP107](#ios107-update)** · [Source / build](official-addon/ios107-edition/README.md). A user on an iPhone 17 Pro Max reported it working normally. **TMG2 was flashed successfully through the official 1.0.7 upgrade flow, and the OTA channel is now open.** Keeps the exact TMG2; no need to re-flash because the phone app was upgraded; checksums and one-time authorization are kept. [Flashing steps and post-flash wrap-up](official-addon/ios107-edition/OTA.md). No merged or personally signed IPA is provided.

**Navigation experimental build: [NAVS3 vector navigation + TMG2 configurable-row menu](#navs3-update)** · [iOS 1.0.6 matching source](official-addon/navs3-edition/README.md) · [Exact firmware / checksum download](https://github.com/Turbo1123/Turbo-IO/releases/tag/navs3-tmg2-20261019). Choose a start and destination to simulate the new mini-map; fixes the road-network cache clearing too early and road-name anchors. **Navigation freezing when the phone is locked is still unsolved; this is not a stable release.** If you already have TMG2, only update the phone add-on; no re-flash needed. No merged IPA.

**New-version support pre-release: [TMIG1 · Strix OS 1.0.5.5](firmware-research/strix-1.0.5.5/README.md) · [RayNeo AI iOS 1.0.6 (218) add-on](official-addon/tmig1-edition/README.md) · [Original newer stock firmware](firmware-research/strix-1.0.5.5/stock/README.md)**. **A user flashed, entered and verified this latest compatible combination on an iPhone 17 Pro Max (2026-10-14).** Keeps contextual English; Dots is in development and not finished. Not a stable release, not verified on all models, and not a new Android APK.

**[Android APK / firmware download](https://github.com/Turbo1123/Turbo-IO/releases/tag/android-105-guard07-tap1-test01) · [Android install and flashing](android-addon/docs/INSTALL_AND_FLASH.en.md) · [iOS source and build](official-addon/README.md) · [☕ Voluntary support](#support)**

> **Fork note:** The Android APK linked above is the historical 1.0.5 / TAP1 release. The current Android add-on is TVP2-only and source-only; see the [Android add-on README](android-addon/README.en.md).

## Read before using

- **Beginners: don't flash. Keep the official firmware for daily use.** The native glasses apps, custom graphical dashboards and mini-app runtime added in this round all need the matching experimental firmware. Installing only the phone add-on doesn't add these features to stock firmware. Phone-side features such as connecting your own model and some captions don't require flashing. Once you have a matching runtime, importing compatible cards / app packages doesn't require re-flashing each time.
- **You assess and bear the risk of flashing yourself.** This project is provided as-is, with no guarantee of stability, rollback, brick recovery or after-sales support. Power loss, interruptions, wrong packages and defects can cause data loss or device damage. To the extent permitted by applicable law, the authors aren't liable for resulting losses. One successful test doesn't mean your device is safe, and it's not a promise that "it won't brick".
- **HarmonyOS is no longer updated.** Existing research source and historical acceptance records are kept, but no new features will be ported, no new firmware supported and no fixes promised. New features follow the iOS / Android notes respectively; the two platforms aren't guaranteed to be identical.
- **Sort out WeChat Reading and NetEase Cloud Music logins and service permissions yourself.** No accounts, cookies, keys, memberships, logging in on your behalf or bypassing risk controls are provided. The public WeChat Reading build doesn't include the web-content adapter, and logging in doesn't mean this project can read every book's text.
- **If you find it useful, tip voluntarily.** Don't message the author asking for a feature before tipping, and don't treat a tip as a condition for custom features or delivery. Suggestions can be discussed in Issues, with no promise of adoption, scheduling or one-on-one support; tipping doesn't create these obligations either. [WeChat QR code at the end](#support).

**New Android release: [Full add-on APK + TAP1-TEST-01 firmware](https://github.com/Turbo1123/Turbo-IO/releases/tag/android-105-guard07-tap1-test01) · [Step-by-step guide from install to flashing](android-addon/docs/INSTALL_AND_FLASH.en.md)**. Flashing via the official upgrade path succeeded on a Fold3 / Android 15. The public APK removes the WeChat Reading web-content adapter and keeps the bookshelf and TXT reading. **After flashing you must do the read-only check and release result protection, or official Android features stay blocked.** Experimental; non-developers shouldn't flash; no guarantee the device won't be damaged.

**Stock firmware backup: [Strix OS 1.0.4.12 stock payload archive](https://github.com/Turbo1123/Turbo-IO/releases/tag/stock-strix-1.0.4.12-archive) · [How to restore stock / when you can't](firmware-research/strix-1.0.4.12/stock/README.md)**. Stock payloads and manifest are unmodified and re-zipped; this is not the server's original ZIP, a full-device backup or a brick-recovery guarantee. Prefer a compatible official update. **The current public APK can't import this archive directly for a same-version restore.** Don't bypass the candidate verification.

**New developer entry: [Full dashboard and mini-app SDK tutorial](docs/DEVELOPER_ECOSYSTEM.en.md) · [20 MCP app templates / ZIPs](app-gallery/README.md) · [Self-hosted API](dashboard-service/README.md) · [Agent development Skill](skills/turboio-developer/SKILL.md)**

MCP runs on **your own server**; the glasses don't run MCP, a browser or arbitrary JS. Backend fetches data → SDK builds a card or bounded native app → phone confirms → glasses display. Public templates are offline examples with no accounts, keys or authorized online services. Real devices need the matching TCE1/TAP1 runtime; the older FOCUS-04 isn't automatically compatible.

**BIG STEP · from features to an ecosystem.** Don't just use the features we built: turn your own data sources into dashboards and native mini-apps on your glasses. [What's in this update](#developer-ecosystem) · [Start from the first template](docs/DEVELOPER_ECOSYSTEM.en.md)

[Choose a platform](#choose-your-route) · [Recent updates](#updates) · [Feature comparison](#feature-comparison) · [Let AI help you integrate](#let-claude-code--codex-help-you-integrate) · [V1 quick start](#quick-start) · [Web preview](#web-display-preview-and-observer) · [Roadmap](#roadmap) · [License and privacy](#privacy-and-license)

<a id="choose-your-route"></a>

## Choose your route

**Choose by your goal; you don't need to start from the V1 source.** Using the packaged Android research features, building the iOS add-on yourself, and developing cards / mini-apps are three different entry points. Ordinary daily users should use the official app and stock firmware, and not treat experimental packages as official updates.

| Your goal | What's available now | Start here |
| --- | --- | --- |
| **Use the add-on on Android** | Full experimental APK with Turbo IO merged into the official 1.0.5 (201) host; no merging needed; fill in service settings yourself | [Download APK / matching firmware](https://github.com/Turbo1123/Turbo-IO/releases/tag/android-105-guard07-tap1-test01) → [Install and flashing guide](android-addon/docs/INSTALL_AND_FLASH.en.md) |
| **Research the latest iOS and firmware** | Decrypted, unsigned stock iOS 1.0.30 (523) IPA, stock Strix OS 1.0.7.15 ZIP, CROWN2 custom ZIP and reproducible firmware source. CROWN2 needs the matching phone add-on | [Versions and instructions](firmware-research/strix-1.0.7.15/README.md) |
| **Use the add-on on iPhone (V2)** | Merge, sign and install yourself; **no merged IPA provided**. 1.0.7 (230) APP107 inherits NAVS3; **TMG2 OTA has been flashed for real and is open**. If you already have TMG2, no re-flash needed; other versions' gates can't be reused | [1.0.7 support](official-addon/ios107-edition/README.md) · [Flashing guide](official-addon/ios107-edition/OTA.md) · [1.0.6 NAVS3](official-addon/navs3-edition/README.md) |
| **Build your own dashboard / mini-apps** | Self-hosted API, Python / MCP, 20 templates, Agent Skill. Generate and preview cards or ZIPs on your computer first, then connect a matching phone and runtime | [Developer SDK tutorial](docs/DEVELOPER_ECOSYSTEM.en.md) · [Templates](app-gallery/README.md) · [Skill](skills/turboio-developer/SKILL.md) |
| **Just see how it looks / learn offline** | Web UI, templates, SVG previews and local tests. No device, service key or flashing needed; not the same as real-device acceptance | [Web preview](#web-display-preview-and-observer) · [Offline template quick start](docs/DEVELOPER_ECOSYSTEM.en.md#1-ten-minute-offline-quick-start) |
| **Research the standalone connection (iOS V1)** | Standalone SDK and sample client for researching pairing, the protocol and your own ASR; not a full replacement for the current V2 add-on | [V1 quick start](#quick-start) |
| **Research HarmonyOS** | **No longer updated.** Only historical HarmonyOS 6.1 source and acceptance records are kept; no new features or firmware | [Historical install and limits](harmony-sdk/README.md) |

**Do you need to flash firmware?** Phone-side extensions such as connecting a model, TTS and some captions can use the stock display features. The new native glasses apps, graphical dashboards and four-slot mini-apps need the matching experimental runtime. Once you have a compatible runtime, importing compatible cards / ZIPs doesn't require re-flashing each time. **Installing the APK ≠ installing glasses firmware, and iOS / Android OTA gates and candidates can't be mixed.** [See platform and firmware differences](#feature-comparison).

> **Fork note (Android):** Since 2026-10-23 the Android add-on [only supports TVP2 firmware](android-addon/README.en.md), so on Android the add-on is effectively flash-only.

**Connecting and installing:** The iOS / Android extensions use the host app's pairing; you don't need to repeatedly unbind for the add-on. A re-signed Android APK can't install over an old app with a different signature; export your data first, then follow the guide. Only when switching to the V1 / HarmonyOS standalone clients do you unbind the old host following that flow and forget the device in the phone's Bluetooth settings, so multiple clients don't fight over the connection. After flashing on Android you must also complete the read-only check and release result protection.

<a id="updates"></a>

## Recent updates and apps on the glasses

Newest first; each item notes its public scope and acceptance limits.

| Date | Update | Public scope |
| --- | --- | --- |
| 2026-11-28 | [1.0.7.15 · T10715-CROWN2](firmware-research/strix-1.0.7.15/README.md) · [iOS 1.0.30 (523)](official-apps/ios/1.0.30/README.md) | Migrates to the new stock base, custom menu and cards; fixes crown skipping; keeps stock navigation. Stock firmware, unsigned IPA and rebuildable custom firmware are public. |
| 2026-11-10 | [1.0.6.11 · TMIG2-VIDEO-R1](firmware-research/strix-1.0.6.11/README.md) · [iOS 1.0.21 (1)](official-apps/ios/1.0.21/README.md) | Migrates to the newer stock base and OTA; fixes the full-screen video handshake; stock and custom firmware, reproducible source and unsigned stock IPA are public. Known: the TBV3 speed test still times out. |
| 2026-10-23 | [TVP2 / TAR2 native sharp screen casting](#tvp2-tar2-update) | 540×220 pixel-for-pixel, full picture / zoomed-in area / grayscale; user's test on iPhone 17 Pro Max passed; exact firmware, reproducible build, high-res transfer code and standalone GPLv3 receiver SDK public; no personal merged IPA / accounts / videos |
| 2026-10-19 | [Stock iOS 1.0.7 (230) decrypted · unsigned input](official-apps/ios/1.0.7/README.md) | Turbo IO not merged; 95 code signatures and store entitlement metadata removed; SHA-256 and audit included; supports the latest APP107 packager; merge and sign yourself |
| 2026-10-19 | [iOS 1.0.7 (230) APP107 support and OTA opened](#ios107-update) | Features reported normal on iPhone 17 Pro Max; TMG2 flashed for real through the official 1.0.7 upgrade flow; sanitized source, dedicated query adapter and packaging tools public; full verification and one-time authorization kept; inherits NAVS3; firmware reused as-is |
| 2026-10-19 | [NAVS3 vector navigation and TMG2 configurable-row menu](#navs3-update) | Start-to-destination simulated / real navigation, road and road-name stability fixes, 2- or 3-row menus; iOS source, offline tests, exact TMG2 firmware and reproducible build; lock-screen issue still open |
| 2026-10-19 | [Remote photo: glasses viewfinder, crown shutter and zoom](#remote-camera) | iOS phone side and native glasses source public, included in TMG2 firmware; countdown, compressed viewfinder and review after shooting; originals saved to the phone's photos; phone must stay in the foreground and unlocked |
| 2026-10-15 | [Stock iOS 1.0.6 (218) decrypted · unsigned input](official-apps/ios/1.0.6/README.md) | Turbo IO not merged; 95 code signatures and store entitlement metadata removed; stock feature code kept; merge and sign yourself; copyright remains with RayNeo |
| 2026-10-14 | [New version support: App 1.0.6 / Strix 1.0.5.5 / TMIG1](#tmig1-update) | Tested compatible on iPhone 17 Pro Max; exact firmware, reproducible AP build, phone adapter source, contextual English, newer stock ZIP; Dots in development, not finished |
| 2026-09-30 | [TLC1: all-day memo coexisting with extension apps](#lifelog-coexist) | Coexistence checks for six extension apps, reproducible build and tests, exact flashed firmware and iOS OTA reference; AP-only change; must end the phone's upgrade protection after flashing |
| 2026-09-29 | [Apple Watch remote source and TGR1 firmware](#apple-watch-remote) | Watch crown / screen / gestures, iOS bridge, TGR1 AP input adapter and exact experimental OTA; known page-turn issue still open; no signed package |
| 2026-09-27 | [Android 1.0.5 full add-on and official-flow OTA](#android-release-update) | Full APK without the web-content adapter, extension source, exact flashed TAP1-TEST-01 firmware, checksums and step-by-step guide; high-risk experimental |
| 2026-09-26 | [Developer ecosystem: app gallery, dashboard and App SDK](#developer-ecosystem) | Self-hosted API / Python / MCP, 20 offline template ZIPs, Agent Skill, protocol reference source; matching full firmware not part of this release |
| 2026-09-25 | [Big update: new UI, four-item menu, native Pomodoro timer](#focus-update) | FOCUS-04 original source, matching iOS add-on and exact flashed experimental firmware; no private config or web-content adapter |
| 2026-09-24 | [Local translation and offline English captions](#local-translation) | Apple / Hy-MT2 / Parakeet source, model downloads and optional iOS build; no weights or keys |
| 2026-09-24 | [WeChat Reading: four-book shelf and reading page](#weread-research) | TWR1 original module, build tools and flashed experimental firmware; no web-content adapter |
| 2026-09-23 | [NetEase Cloud Music: tenth menu item](#music-app) | TMU1 source, matching phone code and tested experimental firmware |
| 2026-09-22 | [Turbo Display and native navigation](#native-apps) | TDP1/TNV1 source, matching phone code and matching firmware |
| 2026-09-22 | [ANIM60 local animations](#animation-test) | Animation experiment source and standalone firmware candidate; not general animation upload |

> **Custom firmware is experimental; non-developers shouldn't flash.** AP changes can still leave the glasses unable to boot or lose OTA. Don't mix firmware, phone gates or authorizations from different candidates. Rolling back to stock is not a brick-recovery guarantee. Success on a real device isn't the same as a stable production build.

<a id="tvp2-tar2-update"></a>

### 2026-10-23 · Sharp screen casting: from "can send a picture" to native 540×220

**No more scaling a 270×110 image up 2×.** TVP2 encodes at 540×220 and displays pixel for pixel, 4× the pixels. The phone supports full picture, zoomed-in area, dragging the selection and 2/4/8/16 gray levels. A frame only switches after all four chunks arrive and pass per-chunk and whole-image CRC checks, avoiding half pictures and queued stale frames. More detail also means the real frame rate is limited by bandwidth; 30 fps isn't guaranteed.

**Another iPhone/iPad/Mac → an iPhone receiver on the same Wi-Fi → the glasses, with no extra Mac or server.** The phone requests a 1280×720 source, decodes and scales it locally, and the glasses only receive bounded grayscale data. It runs in the foreground, muted, turned on manually, with PIN pairing, and doesn't save the picture. The receiving phone is still a required relay. Lock-screen / background, protected video and arbitrary senders weren't verified this round and aren't supported.

A user tested **iPhone 17 Pro Max / RayNeo app 1.0.7 (230) / TAR2 + TVP2** and reported "no problems". Only local statistics were read back: 1280×720 source, 540×220 output, 16 grays, 3,470 frames decoded with zero errors, 186 frames fully confirmed by the glasses, closed normally; raw logs aren't published. The standalone public SDK was compiled / linked and verified separately; acceptance of the private integrated build isn't presented as the public host binding being implemented.

**No extra double-buffer memory: 239,424 bytes; the AP is 7,435,336 bytes, only 1,024 bytes larger.** Old TVP1 video compatibility is kept and the other 14 newer stock payloads are unchanged; the AP and ZIP rebuilt from public source match the tested candidate byte for byte. The new high-res mode needs TVP2 flashed; installing only the phone add-on isn't enough. Full OTA and recovery risks remain; non-developers should keep stock firmware.

**[Exact firmware / AP / SHA256 / source package](https://github.com/Turbo1123/Turbo-IO/releases/tag/tvp2-tar2-20261023) · [Full guide and version differences](docs/TVP2_TAR2.en.md) · [Firmware source and rebuild](firmware-research/strix-1.0.5.5-tvp2/README.en.md) · [Original high-res module](official-addon/tar2-display/README.md) · [GPLv3 AirPlay receiver SDK](official-addon/tar2-airplay/README.md)**

No personally signed / merged IPA, video material, pairing keys, cookies or accounts are published. `tar2-airplay` is a GPLv3 local license exception confirmed by the maintainer; the non-commercial license of other directories is unchanged. No Android AirPlay receiver was released this time. Full compatibility with Mentra OS store apps is still being worked on and isn't covered by this casting test.

<a id="ios107-update"></a>

### 2026-10-19 · iOS 1.0.7 supported; TMG2 flashing verified

**A user installed 1.0.7 (230) APP107 on an iPhone 17 Pro Max and reported "no real problems".** After installing, the new add-on's load marker, version/UUID thresholds and key callbacks were read back. The public version is organized from the sanitized NAVS3 baseline, compiled separately and regression-tested offline. User feedback isn't full acceptance of every feature, model and background scenario.

This round keeps the vector mini-map, 2/3-row menu settings and the existing extension modules, and **only updates the phone, not the glasses firmware**. The installed TMG2 is reused; no need to flash again because of the phone upgrade. The 110 existing method signatures of 8 key native classes and the Flutter bridge passed checks; old-version addresses weren't blindly reused for the new version.

**OTA is open: on 2026-10-19 the exact TMG2 was flashed successfully on iPhone 17 Pro Max / 1.0.7 (230).** Official logs confirm 100% transfer, successful install and a matching version on reconnect; after flashing the phone app was restarted and authorization returned to 0. The public code adds a 1.0.7-specific query route and host checks, not reusing 1.0.6 offsets. Packaging includes the upgrade channel but never authorizes or flashes automatically; follow the [new guide](official-addon/ios107-edition/OTA.md) and finish the wrap-up after flashing. This round reused a verified official cache and doesn't claim a fresh network download or acceptance on all models. The phone lock-screen navigation issue remains; Dots is still unfinished.

Source, builds and tests are public; personally signed IPAs, cookies, keys, private service addresses, device backups and the WeChat Reading web-content adapter aren't. The [stock 1.0.7 decrypted / unsigned input](official-apps/ios/1.0.7/README.md) is archived separately, without Turbo IO merged; use and sign it lawfully yourself. The historical stock 1.0.6 input can't be used for 1.0.7 packaging.

**[1.0.7 source / build and version comparison](official-addon/ios107-edition/README.md) · [APP107 OTA pre-release](https://github.com/Turbo1123/Turbo-IO/releases/tag/ios107-app107-ota-20261019) · [Existing TMG2 firmware](firmware-research/strix-1.0.5.5-tmg2/README.md)**

<a id="remote-camera"></a>

### 2026-10-19 · Remote photo: set the phone down and use the glasses to frame and shoot

The phone takes the photo and the glasses act as viewfinder and controller: **short press the crown to shoot, scroll to zoom, long press to cancel / exit**. The phone can use no countdown or a 3 / 5 / 10-second countdown, and adjust viewfinder clarity and orientation. The glasses show a compressed preview and a review after shooting; the original is saved to the phone's photos. Previews are processed locally, not uploaded.

In the phone's TurboIO, open "Remote photo", grant camera and photo-saving permissions, tap "Start camera and glasses viewfinder", then operate from the glasses. **The phone must keep that page in the foreground and not lock.** The glasses viewfinder is at most 256×144, and the high-quality setting transfers more slowly; it's a low-frame-rate preview to help framing, not high-definition live video.

The phone-side capture, compression, transfer and test code, and the native glasses page and control protocol are all public. **The released TMG2 firmware includes this feature; if you have TMG2 you don't need to flash TCM1 separately.** This adds a standalone feature description and doesn't generate or replace firmware. The listed phone implementation is iOS; this doesn't mean Android has been adapted.

**[iOS 1.0.7 phone source](official-addon/ios107-edition/camera-v1) · [iOS 1.0.6 phone source](official-addon/navs3-edition/camera-v1) · [Native glasses source](firmware-research/strix-1.0.5.5-tmg2/src/camera-v1) · [TMG2 firmware download](https://github.com/Turbo1123/Turbo-IO/releases/tag/navs3-tmg2-20261019) · [1.0.7 flashing guide](official-addon/ios107-edition/OTA.md)**

<a id="navs3-update"></a>

### 2026-10-19 · Vector mini-map: from choosing start and destination to native drawing on the glasses

![Turbo IO NAVS3 vector navigation and TMG2 two/three-row menu design mockup](docs/screenshots/navs3-tmg2-hero-20261019.png)

*Design mockup generated with imagegen, not a real-device screenshot. Map and place names are illustrative and don't represent real routes or display accuracy. Experimental pre-release; the lock-screen navigation issue is still unresolved. [Image generation notes](docs/screenshots/navs3-tmg2-hero-20261019.md).*

**Choose a start and destination and start simulated or real navigation directly.** The phone uses Amap (Gaode) for routing and location, fetches authorized OSM roads nearby and converts coordinates. The glasses draw roads, route, vehicle icon, road names and scale bar as a bounded vector scene, instead of continuously sending full-screen screenshots. The time bar stays steady and no longer alternates with "navigation always-on".

NAVS3 fixes the old road network being cleared too early: it keeps up to two areas, requests ahead and hands over atomically. Road names pick visible anchors along real roads that suit the current heading. First load, losing network or exceeding the map-source request budget can still leave only the route; surrounding roads are never faked. **Navigation stopping / freezing after the phone locks is still a known issue; don't use it for driving or anything safety-critical.**

The matching **TMG2** defaults to a 3×3 menu, and the phone can switch to 2 rows × 3 columns and save it. It keeps remote photo, music, reading, Pomodoro, contextual English, dashboard, mini-apps, Watch input and more. The customization only modifies the AP (7,408,584 bytes); the other 14 stock payloads are unchanged. A full OTA isn't the same as writing only the AP.

- TMG2 users reported flashing successfully; the release stays as-is, and the public source rebuilds a byte-identical AP / ZIP.
- The private NAVS3 phone package was installed on an iPhone 17 Pro Max and its loading checked; the sanitized public derivative was compiled and regression-tested offline separately. **It doesn't claim continuous real-device navigation or full feature acceptance.**
- Only for RayNeo AI iOS 1.0.6 (218) + Strix OS 1.0.5.5; not a new Android APK. Existing TMG2 doesn't need re-flashing for NAVS3.
- No cookies, keys, signing material, private IPA, real routes / notifications / memo records or web reading adapter; Dots is still unfinished.

**[Source and build](official-addon/navs3-edition/README.md) · [Firmware and flashing steps](firmware-research/strix-1.0.5.5-tmg2/README.md) · [Download / SHA-256](https://github.com/Turbo1123/Turbo-IO/releases/tag/navs3-tmg2-20261019)**

<a id="tmig1-update"></a>

### 2026-10-14 · New-version support pre-release: migrating the foundations, keeping the experience

![Turbo IO TMIG1 new-version pre-release: tested on iPhone 17 Pro Max, keeps contextual English](docs/screenshots/tmig1-prerelease-hero-20261014.png)

*Landscape promotional design made with imagegen, not a real-device screenshot. Version numbers are the fixed targets for this round and don't mean future versions are automatically compatible.*

**A user tested on an iPhone 17 Pro Max: RayNeo AI iOS 1.0.6 (218) + Strix OS 1.0.5.5 / TMIG1 was flashed, entered and verified compatible.** The exact flashed firmware is uploaded, with no other binary changes passed off as tested. The public phone source, with private config and the WeChat Reading web-content adapter removed, was recompiled successfully, but the full public derivative wasn't reinstalled for a full regression.

**This is a low-level migration, not a version-number bump.** The old patches' preceding bytes matched **0/36** at the same positions in the new version. 134 native bindings were relocated; the new sizes and member offsets of the C++ menu / head-control objects, callbacks and input lifecycle were checked; then the 1.0.6 official query, download, unpacking and OTA verification of 15 payloads were adapted. The public build rebuilds an AP and full ZIP identical to the tested ones. Porting wasn't easy, and future official upgrades still need a fresh audit; old addresses can't be copied over.

- Continues the four-item menu, dashboard and mini-app SDK, navigation, music, native reading, Pomodoro, Watch input, diagnostics and memo coexistence. No promise that every feature has passed long-term full acceptance.
- **Contextual English is now in the public research scope:** builds a bounded question bank from memo clips already on the phone; the phone authorizes, verifies and sends; the glasses provide lightweight study and review. Configure the model and service credentials yourself; automatic features are off by default.
- **Dots keeps an in-development entry and isn't finished.** It's not a delivered conversation product in this release; no private bridge, sessions, subscriptions, tunnels or auth config are published.
- The customization only changes the new AP; the other **14 payloads are byte-identical to the new stock version**, though a full OTA still installs them. The AP is **7,373,064 bytes**, under the conservative 9.6 MB budget; size isn't a RAM or safety guarantee.
- **Archives the original official 1.0.5.5 ZIP:** not re-zipped, no custom changes, with its source and checksums. Not a brick-recovery guarantee, and TMIG1's fixed gate can't flash it as a custom package.

**[Download TMIG1 / checksums](https://github.com/Turbo1123/Turbo-IO/releases/tag/firmware-strix-1.0.5.5-tmig1) · [Migration, reproduction and flashing guide](firmware-research/strix-1.0.5.5/README.md) · [1.0.6 add-on build](official-addon/tmig1-edition/README.md) · [Original 1.0.5.5](firmware-research/strix-1.0.5.5/stock/README.md)**

**Unofficial experimental pre-release; beginners don't flash.** Power loss, interruptions, wrong packages and code defects can leave the glasses unable to boot or damage the device; stability, rollback and brick recovery aren't guaranteed. Old Android APK / iOS candidates can't be mixed in, and no new Android 1.0.6 APK has been released. No personal keys, cookies, Apple developer accounts, signing material or merged IPA are included.

<a id="lifelog-coexist"></a>

### 2026-09-30 · TLC1: enter extension apps with all-day memo on

Fixes navigation, music, reading, Pomodoro, DiDi and mini-apps sometimes not opening from the glasses menu when the official "all-day memo" is on. **Doesn't turn off the memo or rewrite stock recording; only adjusts the coexistence checks for six extensions. The AP is 192 bytes larger than TGR1.** Stock foreground-occupancy and assistant-activity checks are kept; the TBL1 brightness experiment patch isn't included.

**[Source, reproduction and flashing notes](firmware-research/strix-1.0.4.12/lifelog-coexist/README.md) · [Download TLC1 firmware / SHA-256 / audit](https://github.com/Turbo1123/Turbo-IO/releases/tag/firmware-strix-1.0.4.12-tlc1)**

A user confirmed other apps can be entered with the memo on, and after the upgrade-protection wrap-up notes, confirmed music displays normally this round. Continuous capture, audio coexistence, repeated head-up and long-term stability still need testing. **Once you've confirmed the glasses upgrade finished and they returned home naturally, you must fully quit and reopen the RayNeo phone app to end this in-process upgrade protection, or music and other content may not sync. Don't force-stop while the upgrade is unfinished or the state is unclear.**

Experimental firmware; non-developers shouldn't flash; rollback isn't a brick-recovery guarantee. Only the AP content changes, but it's still a full OTA; the other 13 payloads are unchanged. Targeted source and an iOS OTA reference are provided; no private IPA, credentials or new TLC1 Android APK. The old GUARD-07 APK can't flash this package directly. TGR1's known Watch global page-turn issue isn't fixed by this.

<a id="apple-watch-remote"></a>

### 2026-09-29 · Apple Watch remote: crown, gestures and screen

![Turbo IO Apple Watch remote: crown, gestures and screen, experimental source public](docs/screenshots/apple-watch-update-wide-20260929.png)

*Landscape concept image made with imagegen, not a real-device screenshot; the illustrated UI doesn't mean global input has passed acceptance.*

Uses the Watch as an input device for the glasses, relayed through the RayNeo add-on on the paired iPhone. Supports crown previous / next item, screen confirm / back, two gesture mappings, and phone authorization for 10 minutes or always on. [Source, build and integration](watch-remote/README.md) · [TGR1 protocol and acceptance limits](watch-remote/GLOBAL_REMOTE.md)

**[Download TGR1 experimental OTA / SHA-256 / audit report](https://github.com/Turbo1123/Turbo-IO/releases/tag/firmware-strix-1.0.4.12-tgr1) · [Compatibility, checksums and risks](watch-remote/FIRMWARE_RELEASE.md)**

**Experimental source and firmware, not a stable remote.** Although a user reported finishing a TGR1 flash, "page turning doesn't work" is still unresolved. This upload is the exact archived package, not recompiled or newly tested on a real device. Global input needs the matching TGR1; stock firmware and the released TAP1/FOCUS-04 don't support it automatically, and the old public APK's fixed candidate gate can't import this package. No private IPA, signing material or personal config is published; "always on" doesn't guarantee the Watch / phone stay reachable in the background. Non-developers shouldn't flash; rollback isn't a brick-recovery guarantee.

<a id="android-release-update"></a>

### 2026-09-27 · Android 1.0.5 full add-on and experimental OTA

![Turbo IO Android 1.0.5 update: six feature groups, matching experimental firmware and post-flash protection release](docs/screenshots/android-release-update-wide-20260927.png)

**[Download full APK / TAP1-TEST-01 / checksum files](https://github.com/Turbo1123/Turbo-IO/releases/tag/android-105-guard07-tap1-test01) · [Full install and flashing guide](android-addon/docs/INSTALL_AND_FLASH.en.md) · [Public scope and building from source](android-addon/README.en.md)**

*The landscape update image was generated with imagegen; it's not a real-device screenshot and can't replace the full guide. The public APK doesn't include the WeChat Reading web-content adapter or private config, and the public derivative hasn't been flashed on a real device again. After the glasses restart naturally, you must do the read-only check and release result protection following the guide; don't release while the update is unfinished or the state is unclear.*

<a id="developer-ecosystem"></a>

### 2026-09-26 · BIG STEP: from built-in features to a developer ecosystem

![Turbo IO Big Step: from features to ecosystem, dashboard SDK, native mini-app SDK and 20 inspiration templates](docs/screenshots/developer-ecosystem-big-step-20260926.png)

*AI-generated illustration of the developer ecosystem, not a photo through the lens; data and UI shown are examples, and the music template doesn't play audio. What's opened up is development interfaces and bounded components, not unlimited system permissions. The matching TAP1 experimental firmware was released separately on 09-27; see the download links at the top.*

**The value here is moving from "we build features for you" to "you can build features for the glasses too".** Within the components the matching runtime supports, new info cards or mini-apps can be made from data and ZIPs, without changing the AP for every page. New system capabilities, low-level protocols or components outside the runtime still need firmware development; not just any web page or JS can go on the glasses.

| What's opened up | What you can do with it |
| --- | --- |
| Dashboard components, JSON constraints and backend API | Lay out your own data (quotas, weather, schedule, device status…) as info cards, reusing icons, progress bars and charts |
| Mini-app descriptions, package validation and native runtime reference source | Generate ZIPs with constrained pages and interactions; import on a matching runtime, check the four slots and launch mini-apps |
| Self-hosted HTTP / Python / MCP | You control the data sources and credentials, without depending on the author's private server |
| 20 offline templates, copyable prompts and an Agent Skill | Start from existing examples and let an agent generate, check and package within size, component and memory limits, instead of guessing the protocol from scratch |

**Changelog:** the app gallery is organized into three entries; entering "My apps" automatically queries the four slots (limited by connection, busy state and upgrade protection); 20 downloadable ZIPs with source notes added; dashboard / mini-app backend tutorials, 12 MCP tools and an Agent Skill completed. The matching phone research build also adds a dashboard draft preview list; this PR's public dashboard scope is the model and backend interface reference, without that full editor UI.

The app gallery has three parts: **My apps / App gallery / Developer guide**. The four basic examples remain, plus **20 editable offline templates** for weather, rain, commute, remaining tickets, flights, schedule, to-dos, knowledge notes, reading notes, code and service status and more. Each has an icon, content, integration requirements, a ZIP and a copyable agent prompt. The glasses can install at most four mini-apps and run one at a time; gallery entries are never all installed automatically.

```sh
npx skills add Turbo1123/Turbo-IO --skill turboio-developer -g
```

Give your requirements and the chosen template prompt to an agent and have it connect **your own server / MCP**, keep the minimum display fields, and generate and validate the small package; keys always stay on the server. Development and packaging details for the phone, dashboard and app packages are in the [developer tutorial](docs/DEVELOPER_ECOSYSTEM.en.md), to keep commands out of the main README.

- **Dashboard SDK**: 256×194 cards with text / icons / images / progress bars / bar charts / line charts; backend drafts, revisions, publishing, phone approval and receipts.
- **App SDK**: 540×180, up to four pages; JS is only used to build on your development computer; ZIP unpacked budget 20 KiB. The glasses use bounded native components and don't run code from the ZIP.
- **Standalone backend**: HTTP API, Python SDK, 12 MCP tools, no dependency on the author's private services.

**Limits:** in this release, mini-apps use versioned snapshots and manual import on the phone; automatic background refresh, button events flowing back to the server and queue recovery aren't connected yet. The 20 templates aren't 20 finished online products. The public API / packaging tools run standalone; the phone modules are integration source, not a signed install package. Basic installation on the private matching runtime has user test feedback, but no new flashable firmware is released here, and simulator tests aren't treated as lens acceptance.

**Opening up development doesn't remove safety limits:** at most four installed apps, one foreground instance, at most four pages per package and 12 components per page; total unpacked budget 20 KiB, ZIP limit 24 KiB. Phone confirmation and protocol checks remain; the glasses don't run MCP or arbitrary scripts; API keys, cookies, signing certificates and private install packages aren't released with the source. Run the templates and backend tests on your computer first, then deal with the matching phone and firmware integration. See [public scope and compatibility requirements](docs/DEVELOPER_ECOSYSTEM.en.md).

[20 templates and sources](app-gallery/README.md) · [API and install steps](docs/DEVELOPER_ECOSYSTEM.en.md) · [Phone integration limits](official-addon/research/app-runtime-v1/README.md)

<details>
<summary>See the app gallery UI</summary>

<img src="docs/screenshots/app-gallery-20260926.png" width="320" alt="App gallery: My apps, App gallery, Developer guide, real code UI in the simulator" />

Screenshot from an isolated simulator, not a photo through the lens, and doesn't mean an upstream MCP is connected.
</details>

<a id="focus-update"></a>

### 2026-09-25 · Mid-Autumn big update: new UI and FOCUS-04

1. **Menu redesign**: four items on screen at once on the glasses menu, a clear selection box, and time and battery in the top left; detail pages no longer leave a stray menu scroll indicator.
2. **Fixes for leftover firmware issues**: improves accidental track skipping from light crown taps in music, text margins, WeChat Reading long-press back / exit, and Pomodoro page overlap.
3. **New native Pomodoro timer app**: the twelfth menu item on the glasses, with two-way phone control; short press pauses / resumes, long press stops; keeps timing with the screen off and gives an idle reminder when time's up, avoiding a constantly lit screen.
4. **Refreshed Turbo IO add-on UI**: glasses animation on the home page; music / WeChat Reading / navigation / Pomodoro cards; tidied inner pages and settings. Only the add-on itself changed; the official app wasn't redone.

**[FOCUS-04 firmware and build verification](firmware-research/strix-1.0.4.12/native-navigation/focus/README.md)** · **[Matching phone build and usage](official-addon/focus-edition/README.md)** · **[Download experimental firmware](https://github.com/Turbo1123/Turbo-IO/releases/tag/firmware-strix-1.0.4.12-tfp1-focus04)**

Based on Strix OS 1.0.4.12; only the AP content changes and the other 13 firmware payloads are unchanged. AP is **9,558,216 bytes**, under the 9,600,000-byte limit. A user flashed and confirmed this version working on 2026-09-25. It's still experimental and doesn't mean it's stable in every scenario, won't brick, or that brick recovery is guaranteed. The matching host is RayNeo AI **iOS 1.0.5 (201)**; it can't be mixed with old packages / gates.

![Turbo IO Mid-Autumn refresh: new UI, four-item menu, WeChat Reading, NetEase Cloud Music, native Pomodoro timer](docs/screenshots/midautumn-update-wide-20260925.png)

[Full long update poster](docs/screenshots/midautumn-update-20260925.png). UI illustrations, not photos through the lens; in the public build, WeChat Reading text must be imported lawfully by you.

<details>
<summary>See the home page, Pomodoro timer and music mockups</summary>

<img src="docs/screenshots/focus-home-ui-20260925.png" width="300" alt="Turbo IO new home page in the simulator" />

![Pomodoro timer design mockup](docs/screenshots/focus-design-20260925.png)
![NetEase Cloud Music UI design mockup](docs/screenshots/music-design-20260925.png)

The home page is from a simulated environment; Pomodoro and music are design mockups, not evidence of pixel-accurate real-device output or full acceptance.
</details>

<a id="local-translation"></a>

### 2026-09-24 · Local translation and offline English captions

Publishes **Apple on-device translation, Hy-MT2 text translation and Parakeet offline English ASR**, supporting Bluetooth microphones available to the phone / system, fast pre-translation, and the original and translated text synced to the glasses. Runs on iPhone, **with no service key and no glasses firmware flash**. It's a standalone caption entry, not a full replacement for all of the official translation features. Optional build for iOS 26+; the first time, you prepare the models and system language packs yourself. No signed IPA or weight packages are provided.

[Download, build, signing and usage guide](official-addon/local-translation/README.md) · [Models and third-party licenses](official-addon/local-translation/THIRD_PARTY.md) · [Verification and limits](official-addon/local-translation/VALIDATION.md). The speech recognition is English-only, not multilingual. The glasses' own front / surround directional mic capture isn't connected yet; capture runs in the foreground with 20-minute protection and no automatic cloud fallback. The public source has been compiled and tested offline; users still need to verify the full public package on the lens.

<a id="weread-research"></a>

### 2026-09-24 · WeChat Reading research: four-book shelf and native reading page

**Adds an eleventh "WeChat Reading" research menu item: a four-cover bookshelf, a native text window and manual / automatic scrolling.** Published: [original AP / phone module, build and protocol notes](firmware-research/strix-1.0.4.12/native-navigation/weread/README.md), plus the [TWR1 flashed experimental firmware](https://github.com/Turbo1123/Turbo-IO/releases/tag/firmware-strix-1.0.4.12-twr1). The AP rebuilt from source matches the flashed version; only the AP changed and the other 13 payloads are unchanged. **The old TWR1 long-press back issue was fixed in the 09-25 FOCUS-04; the old Release is unchanged. Non-developers shouldn't flash; rollback and brick recovery aren't guaranteed.**

The phone module publishes the bookshelf / stats, cover processing, TXT/EPUB import and reading transfer, **but not the web-content adapter, cookies, keys or a private IPA, and it isn't yet wired into the main repo's default build or the TWR1 OTA packaging entry**. Don't flash until you have your own matching phone integration. This isn't a claim that "downloading the source lets you read all WeChat Reading text". The bookshelf / stats reference [Tencent/WeChatReading](https://github.com/Tencent/WeChatReading); for web reading you can research the AGPL project [finlater/weread.koplugin](https://github.com/finlater/weread.koplugin) yourself. [Architecture and license scope](docs/WEREAD_RESEARCH.md)

![WeChat Reading UI mockup: menu entry, sync prompt, four-book shelf and reading page](docs/screenshots/weread-ui-concept.jpg)

The integration limits above apply to the historical TWR1; the [FOCUS-04 optional integration build](official-addon/focus-edition/README.md) added on 09-25 provides a matching build and TFP1 packaging entry. The web-content adapter is still not public, and local TXT/EPUB import is unchanged.

*UI mockup (user-provided) showing the menu, sync prompt, four-book shelf and reading layout; not real-device acceptance evidence. Books, text, page numbers and speed shown are examples only; actual interaction follows the research notes.*

<a id="music-app"></a>

### 2026-09-23 · NetEase Cloud Music: tenth menu item on the glasses

**Passed testing on the research device on 2026-09-23:** the matching iOS player has sound, covers and lyrics; the glasses show a rotating album cover and **five lines of lyrics with the current line always highlighted in the middle**, and pause / resume, track switching and seeking sync correctly. Both phone-started playback and reverse requests from the glasses are supported in code; there's no guarantee the app relaunches automatically after the system kills it.

- **Adds a tenth menu item for music**, keeping the original seven items, the eighth (Turbo Display / ANIM60) and the ninth (native navigation).
- The phone gets playable songs, covers and lyrics and plays the audio; the glasses AP draws natively instead of continuously sending full-screen screenshots. Display can be always-on / 30 seconds / 60 seconds.
- **Known issue in the old TMU1: lightly touching the crown can skip tracks by accident. The 09-25 FOCUS-04 added input filtering and debouncing; the old Release is unchanged.** QR-code login may report "abnormal environment"; this round was accepted using songs playable without login. Risk controls, memberships and copyright restrictions aren't bypassed.
- Targets **RayNeo AI iOS 1.0.5 (201) + Strix OS 1.0.4.12**; Android / HarmonyOS don't have this music player yet.

**[Full guide: build, signing, trial flash, playback and protocol](firmware-research/strix-1.0.4.12/native-navigation/music/README.md)** · **[Download the tested TMU1 firmware pre-release](https://github.com/Turbo1123/Turbo-IO/releases/tag/firmware-strix-1.0.4.12-tmu1)**. Source, exact tested firmware and verification tools are published; no merged IPA, personal signature, keys, accounts or cookies.

> **Experimental, for developers' non-commercial learning and research only. Non-developers, do not flash!** Only the AP content changes and the other 13 items keep stock bytes, with the manifest updating AP size / MD5. This doesn't mean the OTA only writes the AP, and it's no guarantee against bricking. Power loss, interruptions or the wrong firmware can leave the glasses unable to boot or lose OTA; rolling back to stock isn't a brick-recovery guarantee. Passing a real test isn't a stable production build. Ordinary SDK/app development doesn't need flashing.

<a id="native-apps"></a>

### 2026-09-22 · Turbo Display and the native navigation app

**This isn't just "sending navigation test text to the glasses"; it adds a standalone navigation app page on the glasses.** **Turbo Display stays a developer tool for testing image transfer / display, not an everyday display app.** The new navigation is an app page with its own menu entry, layout and running state. The two serve different purposes.

| Feature | Turbo Display · display test | Native navigation · TNV1 |
| --- | --- | --- |
| What it's for | Verifying image transfer, pixel rendering, partial updates and the display protocol | Phone plans the route, glasses natively draw the navigation UI |
| Entry on the glasses | Eighth item **Turbo Display** | New ninth item **Navigation**; the original seven items and Turbo Display remain |
| How it updates | Phone processes images and sends full images or partial pixel updates | Phone sends turns, distance, road names and route points; glasses draw with LVGL |
| What it shows | Current 512×128 grayscale canvas; the lens shows a green monochrome image | 540×180 layout: direction arrow, distance, road name, remaining info, route sketch |
| Good for | Development debugging, test images and protocol acceptance; not an everyday app or video casting | Constantly changing navigation guidance, without sending a whole navigation image each time |

#### Navigation app: its own entry and native drawing

- **Own entry and lifecycle**: "Navigation" is in the glasses menu; once the phone starts navigating it can open it directly, without going through the official captions or teleprompter each time.
- **Native drawing on the glasses**: built-in turn icons, text and route sketch. The phone only sends navigation data; a full snapshot is at most **328 B**, reducing the bandwidth load of the old image-transfer approach. This isn't a zero-latency guarantee.
- **Amap provides the route, the glasses show the guidance**: the phone supports planning / navigation for walking, cycling and driving. The route sketch isn't a full Amap base map or a real junction view.
- **Display and exit management**: implements stop / physical back wrap-up, screen off after about 60 seconds without valid updates, wake on button press and optional always-on. Each branch still needs wider testing; no promise it will never turn off.
- **Background navigation no longer exits immediately**: the matching iPhone Air build received normal user feedback; real navigation uses background location as authorized, and simulated background is only a short test. See [background behavior and limits](official-addon/docs/NAVIGATION_BACKGROUND.md).

"App-level" here means **a native app page integrated into the firmware application, with its own menu and interaction**, no longer borrowing an old test screen. It doesn't mean Android-style APK installation, loading arbitrary third-party apps or replacing the whole system UI is now open.

**Real-device progress (2026-09-22):** Turbo Display full images and partial updates have feedback from the lens; TNV1 was flashed and entered its standalone navigation page, and phone-started navigation and the background fix got initial normal user feedback. New apps aren't a stable production build; long-term running, all modes, low battery and error recovery still need dedicated verification.

**Matching TNV1 version is public:** [Download the high-risk firmware pre-release](https://github.com/Turbo1123/Turbo-IO/releases/tag/firmware-strix-1.0.4.12-tnv1) · [Full source, build and phone merge](firmware-research/strix-1.0.4.12/native-navigation/BUILD.md) · [Upgrade, navigation and image-transfer test notes](firmware-research/strix-1.0.4.12/native-navigation/USAGE.md). This package keeps the **Turbo Display test tool** and adds the **standalone native navigation app**, with matching iOS 1.0.5 (201) source and the background fix; only the AP content changes, the other 13 items are unchanged. Use your own config and signature; no merged IPA is provided. The old R3 Release doesn't include these two and can't be mixed. **Non-developers shouldn't flash; success on a real device doesn't mean it won't brick or that brick recovery is guaranteed.**

<a id="animation-test"></a>

### 2026-09-22 · ANIM60: local animation experiment on the glasses

ANIM60 is **a separate experimental AP** based on the same Strix OS 1.0.4.12: it reuses the eighth item, Turbo Display, with 12 built-in frames drawn on a timer on the glasses, so the phone doesn't send frame by frame. Flashed on the research device on 2026-09-22; the user confirmed the animation plays, with 1,799 submissions counted over 30 seconds. That's a **submission count** of about 60 per second, not a measurement of 60 FPS on the physical panel, and it doesn't prove long-term thermal stability or no dropped frames in every situation. It's not a GIF uploader or an animation app for ordinary users.

[See frame previews, test limits, AP checksums and offline rebuild](firmware-research/strix-1.0.4.12/native-navigation/animation/README.md) · [ANIM60 high-risk experimental firmware pre-release](https://github.com/Turbo1123/Turbo-IO/releases/tag/firmware-strix-1.0.4.12-anim60). ANIM60 and TNV1 are different firmware candidates and can't share upgrade authorizations or phone gates; the public source currently has no ANIM60-specific phone OTA entry. **Ordinary SDK/app development doesn't need flashing.**

> **For developers' non-commercial learning and research only; risky; not an everyday navigation product.** Don't operate or test while driving, cycling or crossing the road; disconnects, delays, stale guidance or the screen turning off may happen. Custom firmware may also fail to boot or lose OTA; rolling back to stock isn't a brick-recovery guarantee. Ordinary SDK/app development doesn't need flashing.

<details>
<summary>Early R3 firmware verification: why only modify the application?</summary>

> **Experimental, not everyday firmware; non-developers don't try it, and never flash casually.** This round verified whether a modified AP can run through the official OTA and whether glasses pages that display PNGs can be developed. It's not making firmware for its own sake, nor a recommendation to replace the official system.

On 2026-09-21, Turbo Photo R3, based on **Strix OS 1.0.4.12**, was confirmed on a user's real device: after updating it showed a custom image, and the image page could be exited and entered again. Only the AP payload changed, the other 13 were unchanged; that doesn't mean a full OTA only writes the AP. **Rollback and brick recovery aren't guaranteed:** power loss, unexpected interruptions, version mismatches and wrong code / resources can all leave the glasses unable to boot or lose OTA. Don't advertise it as "almost unbrickable".

**Why only change the application (`nuttx_ap.bin`)?** The target code for menus, pages and PNG display lives in the AP. Limiting changes there first keeps the other stock components, reduces variables and extra risk, and verifies the ability to extend glasses apps / UI rather than rewriting the system. The AP isn't an isolated sandbox; mistakes can still stop the whole device from booting. "Only changing the AP" isn't a guarantee against bricking. [Design trade-offs](firmware-research/strix-1.0.4.12/docs/PROCESS.md)

**[Research process, source, known issues and offline tests](firmware-research/strix-1.0.4.12/README.md)** · **[Experimental firmware pre-release and checksums](https://github.com/Turbo1123/Turbo-IO/releases/tag/firmware-strix-1.0.4.12-turbophoto-r3)**. Ordinary SDK/app development doesn't need this firmware. R3 only verifies the embedded image page, without the later TDP1 image transfer and TNV1 navigation; it isn't a general glasses app install system, and long-term stability and failure recovery weren't verified.

</details>

## iOS stock decrypted IPA downloads

**Latest: [1.0.30 (523) stock decrypted, unsigned IPA](official-apps/ios/1.0.30/README.md)**; the matching stock firmware is Strix OS 1.0.7.15.

**[1.0.6 (218) stock decrypted · unsigned](https://github.com/Turbo1123/Turbo-IO/releases/tag/rayneo-ios-1.0.6-218) · [1.0.5 (201) historical input](https://github.com/Turbo1123/Turbo-IO/releases/tag/rayneo-ios-1.0.5-201) · [Version index and checksums](official-apps/ios/README.md)**.

These are **decrypted versions of the stock app, without the Turbo IO extension merged, not modified-feature versions**. The new 1.0.6 has had the code signatures, signature directories and store entitlement metadata removed from all 95 Mach-O files, and contains no personal Apple signing information. Decrypting, unsigning and re-archiving means it isn't a byte-for-byte copy of the original encrypted App Store package. Downloading it doesn't give you Turbo IO features; for 1.0.6, merge, configure and install with your own signature following the [TMIG1 guide](official-addon/tmig1-edition/README.md); use historical inputs with the matching old guides.

<details>
<summary>Versions, checksums and copyright</summary>

**Copyright belongs to RayNeo and the relevant rights holders.** The IPA is a binary copy of the app, not the official app source; this repository's source license doesn't apply to it. The attachment contains no maintainer Apple developer signature, provisioning profile, service keys or account data, and isn't pre-signed for your device.

- File: `RayNeo_AI_1.0.5_201_decrypted_original.ipa`
- Version / Build: `1.0.5 / 201`; Bundle ID: `com.rayneo.venus.pub`
- SHA-256: `39d12aff8f2b312dc3b40ce784a444e52c536e61378434005255177548df966a`
- **New 1.0.6 (218):** `RayNeo_AI_1.0.6_218_decrypted_unsigned_original.ipa`, 353,545,727 bytes; SHA-256: `f20d23c2e90c9f6effb73463491725d2a359af14b1afa1bc06cf68f61bf2a852`. The new version is a completely unsigned input; the old attachment stays as originally published and isn't claimed to be unsigned the same way.
- Ordinary encrypted App Store IPAs still can't be merged directly; unknown versions must pass the compatibility check. The project doesn't offer decryption or signing as a service.

</details>

<a id="feature-comparison"></a>

## Feature comparison across platforms

### Which phone version to choose (2026-10-14)

**New fixed combination: official iOS 1.0.6 (218) + TMIG1 / Strix OS 1.0.5.5**; see the [new adaptation guide](official-addon/tmig1-edition/README.md). Its iPhone 17 Pro Max test doesn't automatically extend to the old Android APK, old iOS gates or other models. The historical versions below keep their own compatibility limits.

The table below compares **what's currently public and how you integrate it**, without mixing up "has source", "is packaged" and "fully passed on real devices". V1/V2 are architecture routes and 1.0.5 is an official host version; GUARD-07, FOCUS-04 and TAP1 are different extension / firmware markers, not one set of version numbers.

| Difference | Android 1.0.5 · GUARD-07 | iOS official extension · V2 | iOS standalone SDK · V1 | HarmonyOS |
| --- | --- | --- | --- | --- |
| Delivered as | **Full experimental APK + source** | **Source**; merge and sign yourself, no merged IPA | SDK + sample client source | Historical source, no HAP; **no longer updated** |
| Connection / ASR | Reuses the official host's connection and ASR | Reuses the official host's connection and ASR | Standalone connection, own ASR | Standalone connection, own ASR; historical acceptance |
| Own model / search / TTS | Settings and implementation integrated; bring your own credentials | Model, TinyFish, on-device / cloud TTS; enable per build notes | Own model / voice route; doesn't mean V2 modules are all there | Keeps the existing own voice; no new modules |
| Music / reading / native navigation / Pomodoro | Matching phone modules integrated; need matching experimental firmware | Matching public modules; FOCUS-04 provides an optional integrated build; historical candidates can't be mixed | Not a full integrated feature on this route | No port of the current native apps |
| WeChat Reading text | **Local TXT**, original sample; no web content / cookie entry | FOCUS-04 supports local **TXT / EPUB**; no web-content adapter | Can't be treated as the same WeChat Reading client | Current reading app not ported |
| Local translation / offline ASR | **Not ported**; cloud captions configured separately | **Optional iOS 26+** Apple / Hy-MT2 / Parakeet module; bring your own models and language packs | That standalone module isn't connected | Not connected |
| Dashboard / four-slot app gallery | Current APK integrates the entry and 20 offline templates; needs TCE1/TAP1 | Protocol and phone reference module public, **integrate yourself**; old FOCUS-04 doesn't include them automatically | Not provided by default | Not followed |
| How to flash | Current Release is fixed to TAP1-TEST-01, via official OTA, **manual check and protection release after flashing** | Match the fixed firmware / gate to the chosen iOS integrated build; build and sign yourself | No current Android OTA workflow | No current flashing flow |
| Acceptance limits | Private predecessor flashed successfully on Fold3 / Android 15; public trimmed APK passed build / audit, not flashed again | Each module has its own research acceptance; the public rebuilt package, signing and chosen combination still need verifying | Only V1's recorded results apply | Historical results on Mate X5 / HarmonyOS 6.1; new firmware not guaranteed |

> **Fork note:** This table predates the 2026-10-23 change; the current Android add-on is TVP2-only and source-only. See the [Android add-on README](android-addon/README.en.md).

**Common limits:** bring your own model / map configuration; handle WeChat Reading and NetEase logins and service permissions yourself; no private credentials, logging in on your behalf or bypassing risk controls. Cloud services, system permissions, long background running and other models aren't guaranteed to behave the same; success on one platform doesn't prove another is verified.

### How the glasses firmware versions differ

| Firmware / runtime | Main capabilities and use | Requirements |
| --- | --- | --- |
| **Stock Strix OS** | Official menus and features. Phone extensions can use the existing text / caption channels, but there's no new native menu, TCE1 graphics editor runtime or TAP1 four-slot apps | First choice for ordinary users. Keep the official app / firmware; the stock limited cards aren't the new dashboard SDK |
| **T10715-CROWN2** (iOS experimental pre-release) | Based on Strix OS 1.0.7.15; migrates the custom dashboard and 2/3-row menu, fixes crown skipping, keeps official navigation | [iOS 1.0.30 (523) notes](firmware-research/strix-1.0.7.15/README.md); check OTA and unpack results item by item |
| **FOCUS-04 / TFP1** (historical experimental) | Four-item menu, native Pomodoro; includes fixes to music / reading interaction. **Doesn't include the later TCE1/TAP1 runtime** | [FOCUS-04 iOS integrated build](official-addon/focus-edition/README.md) and that Release's fixed firmware; not an upgrade candidate for Android GUARD-07 |
| **TAP1-TEST-01** (Android experimental release at the time) | The earlier TAP1 bounded four-slot mini-app runtime and dashboard; compared with spacefix-c, only the menu marker changed to "显示TEST", not a rewrite | [GUARD-07 APK + the exact ZIP from the same Release](android-addon/docs/INSTALL_AND_FLASH.en.md); TCE1/TAP1 phone bridge must match. Can't be flashed with the FOCUS-04 iOS gate |
| **R3 / TDP1 / TNV1 / ANIM60 / TMU1 / TWR1** (historical research packages) | Research into images, image transfer, navigation, animation, music and reading respectively, each tied to the source and acceptance of its time | [Firmware research index](firmware-research/strix-1.0.4.12/README.md). Not "patches" to install in order; don't flash them one by one to chase versions |

**Newer firmware doesn't mean you can upgrade freely.** FOCUS-04 and TAP1-TEST-01 are both based on Strix OS 1.0.4.12, and the system version number may not change; you must check the Release name, SHA-256, host and gate, not just "1.0.4.12". All custom firmware is high-risk and experimental, with no rollback or brick-recovery guarantee.

### Historical item-by-item acceptance record

This is the **historical 2026-09-24 comparison**, kept for reference and not for judging whether the current Android version has been ported. Current scope follows the table above and each module's docs; HarmonyOS is no longer updated.

**Tested** = real-device / lens feedback on that route; **Partial** = only part of the flow passed or known issues remain; **Pending** = code exists but the real-device loop isn't done; **Not connected** = not integrated on this route; **Official** = uses the host's capability, not a rewrite or new acceptance. Feedback from the historical private predecessor doesn't guarantee your own compiled package, other firmware or other models will work.

<details>
<summary>Expand the 09-24 historical feature and acceptance comparison across four platforms</summary>

| Feature | iOS standalone SDK · V1 | iOS official extension · V2 | Android official extension | HarmonyOS |
| --- | --- | --- | --- | --- |
| App form / connection | **Tested**: standalone pairing, reuses the vendor communication library | **Official**: keeps login, pairing and connection | **Official**: keeps login, pairing and connection | **Tested**: native standalone pairing, authentication, initialization |
| No jailbreak / no root | Verified on non-jailbroken iPhone | Verified on non-jailbroken iPhone; needs a compatible unencrypted input | Verified on non-rooted devices; needs a compatible APK | No root needed; verified on Mate X5; no official package needed |
| Speech recognition (ASR) | Own Alibaba streaming ASR / cloud VAD | Uses official ASR | Uses official ASR | Own Alibaba streaming ASR / cloud VAD |
| Local translation / offline English captions | **Not connected** | **Optional iOS 26+**: Apple / Hy-MT2 translation, Parakeet English recognition; public build and tests passed, full real-device chain pending re-check | **Not connected** | **Not connected** |
| Own model → answers on the lens | **Tested**: streaming display | **Tested**: streaming display | **Tested**: streaming display | **Tested**: currently non-SSE, shown in segments after fetching |
| Read answers aloud (TTS) | **Not connected** | **Tested in private cloud build**: official / own answers each read in full once; **local default mode pending listening test on the glasses** | **Not connected** | **Not connected** |
| Music covers / five-line lyrics · TMU1 | **Not connected** | **Tested**: optional music build + TMU1 firmware; crown accidental skip is a known issue | **Not connected** | **Not connected** |
| Interrupt / auto-close after answer | **Tested** | **Partial**: research test passed; depends on official session events | **Tested**: passed on research device | **Partial**: exit verified; WB14 interrupt change pending re-check |
| TinyFish web search | No dedicated tool | **Tested**: needs your own key | **Tested**: needs your own key | **Pending**: tool code connected, off by default |
| Codex / knowledge base | **Tested**: send tasks, check results, completion notices | **Pending**: read-only service / tools exist; public full chain not fully verified | **Pending**: query / status adapter code exists | **Not connected** |
| Recording and text export | **Partial**: short recording receive and manual ASR passed; long recordings / full sharing pending | **Partial**: local audio sharing, transcription cleanup; full official history not guaranteed | **Partial**: local recording selection / sharing verified; full memo not rebuilt | **Partial**: recording started from glasses works; phone-started and full export pending |
| All-day memo | **Partial**: time-limited protocol experiment, not a full all-day product | **Partial**: export of clips after enabling saving; no historical audio backfill | **Not fully ported** | **Full chain not finished** |
| To-do sending / two-way sync | **Partial**: add / send works; completion sync back from glasses still has issues | **Partial**: natural-voice creation verified; full web two-way not fully verified | **Official** to-dos; extension two-way not fully ported | **Partial**: sending to lens verified; reverse completion pending |
| Teleprompter / AI news | **Partial**: send scripts, TXT/EPUB manuscripts; news generation not connected | **Partial**: long news script scrolling verified; restart prep / speed not fully verified | **Official** teleprompter; AI news not fully ported | **Known issue**: unknown error in glasses menu, list handshake incomplete |
| Weather → glasses home | **Partial**: own weather connected, partial lens acceptance | **Official**; not counted as a standalone weather port | **Official**; not counted as a standalone weather port | **Partial**: simulated weather verified on lens; live service needs config / re-check |
| Map search / routing | **This repo's navigation module not connected** | **Partial**: map search, entries for three modes; not every mode verified | **Tested**: map / search; three modes return planned routes | **Partial**: POI / walking routes verified; phone base map shows blank |
| Navigation → continuous guidance on glasses | **Not connected** | **Partial**: simulated on lens verified; 4-minute protection | **Partial**: real route text verified; new simulated mode pending; 4-minute protection | **Partial**: walking simulation verified on lens; cycling / driving pending |
| Real outdoor / long-term background navigation | **Not connected** | **Not fully accepted**; not counted as a finished feature | **Not fully accepted**; foreground research guidance | **Not fully accepted**; navigation stops when leaving the page / in background |
| Proactive custom text notifications | **Tested**: manual and Codex completion notices; not APNs | Extension proactive push unfinished; APNs not connected | Extension proactive notices not fully ported | **Pending**: manual command and master switch connected |
| Forwarding other apps' system notifications | iOS shares system notifications; needs user authorization | Uses official / system permissions; official push after re-signing not guaranteed | Uses official notification features and permissions | **Not implemented**: needs restricted subscription permission, extension and user authorization |
| Web display observer | **Tested**: USB state observation + style preview; not pixel casting | V1 observer not applied directly | V1 observer interface not migrated | V1 observer interface not migrated |

</details>

**Default stock firmware and custom firmware are two separate routes:** the limited card / notification templates on stock firmware don't mean you can freely replace the system UI. The custom AP route has grown to Turbo Display and a standalone navigation app, but needs matching firmware and phone implementation and can't simply be applied to all four platforms. Claude Code, Hermes, WorkBuddy and OpenClaw also can't be considered connected just because they appear in a dropdown.

Detailed evidence and usage limits: [iOS V1](#capabilities-and-limits) · [iOS V2](official-addon/docs/VALIDATION.md) · [Android current release](android-addon/README.en.md) · [HarmonyOS historical acceptance](harmony-sdk/VALIDATION.md). Android provides a full experimental APK with a standalone research signature; iOS still needs you to merge, build and sign, with no merged IPA; HarmonyOS provides no HAP. Every platform's service configuration is prepared by the user.

### Notifications and permissions: read this first

- **Custom test notifications:** the app proactively sends a piece of text to the glasses. That's not the same as reading notifications from WeChat or other apps. The glasses must be connected and the in-app notification master switch on.
- **iOS system notifications:** you need to allow "Share System Notifications" for the Bluetooth device, and the source app must itself be allowed to notify. The exact behavior follows system settings and the client in question.
- **HarmonyOS system notification forwarding isn't implemented yet:** it needs `ohos.permission.SUBSCRIBE_NOTIFICATION`, qualifying signature / certificate authorization, a notification subscription extension and user authorization. An ordinary app notification switch, Bluetooth permission or one permission line in the manifest doesn't grant the ability to read other apps' notifications. **Don't blindly change the signing level or root for this.** [HarmonyOS permissions and known limits](harmony-sdk/README.md#通知与权限)

<a id="let-claude-code--codex-help-you-integrate"></a>

## Let Claude Code / Codex help you integrate

**Android: [RayNeo AI Android official download page](https://rayneo.cn/commonPage/venus/appDownload/index_m.html)** · **[Full AI setup notes](docs/AI_SETUP.md)**

**iOS: you can use the stock 1.0.6 (218) unsigned input or 1.0.5 (201) historical input from the Releases above, or prepare your own compatible unencrypted copy that you have the right to use. 1.0.6 goes with TMIG1; older inputs can't be mixed. The provided IPAs don't include the Turbo IO extension; merge and sign them yourself. Ordinary encrypted App Store IPAs can't be merged directly.**

Android users give **the official download page + this repository + the prompt below** to Claude Code or Codex on their computer. iOS official-extension users can also provide the stock decrypted IPA Release link above, or a lawful compatible unencrypted copy they prepared. Native HarmonyOS users only need this repository and the prompt, no official package. Then have the assistant check the environment, build and guide the configuration for the chosen route; only the official extensions need the host merged. You don't need to understand every script first, but you still need to provide your own signature and service configuration and complete phone authorization and lens acceptance. A chat-only environment that can't access local files and a terminal can't do the real-device install for you.

<details>
<summary>Expand the integration prompt to copy into Codex / Claude Code</summary>

Copy the whole block and pick the target in brackets:

```text
Please help me integrate Turbo IO on this computer, for personal non-commercial learning and research only.
Source: https://github.com/Turbo1123/Turbo-IO
Android official app download page: https://rayneo.cn/commonPage/venus/appDownload/index_m.html
iOS official-extension stock decrypted IPA version index: https://github.com/Turbo1123/Turbo-IO/tree/main/official-apps/ios
That IPA doesn't include Turbo IO; verify SHA-256, version and UUID, then merge, configure and sign it myself. I may also use a lawful compatible copy I prepared myself.
Target: [Native HarmonyOS client / Android official extension / iOS official extension / iOS standalone SDK / Web preview only]

First read the README, docs/AI_SETUP.md and the target platform's docs, and check the computer environment, existing project changes and device state.
If there's no source, clone into a new directory; use the repository's existing build, test and merge scripts, don't just give me a tutorial.
The official download page is for the Android host; the current download isn't guaranteed compatible, so check the version and SHA-256. On iOS, check the version, UUID and unencrypted thin arm64 requirement for copies I prepare. Native HarmonyOS doesn't need the official APK/IPA; build with my own DevEco signature per harmony-sdk/README.md.
If a download or input is incompatible, stop merging and tell me what's missing; don't modify the checks, don't bypass encryption, and don't ask for third-party cracked packages.
First finish builds or previews that can be verified on their own, then guide me to use my own signature; confirm the target and a data backup before installing, uninstalling, restarting or changing bindings.
I'll enter keys securely on this machine myself; don't ask for them in plain text in chat, don't reuse the maintainer's config, and don't commit private keys, install packages, recordings or logs to GitHub.
The official extension uses the official connection; only when switching to the V1 or HarmonyOS standalone client, unbind and forget Bluetooth per the docs.
When done, report the actual results for source / build / install / login / glasses / model separately; clearly label anything not verified, and don't treat a successful build as everything working.
```

*(The upstream prompt is in Chinese; this is a translation. Either works with Claude Code or Codex.)*

</details>

- **Native HarmonyOS:** the standalone client has verified connection, own voice and walking simulated navigation on the lens on a Mate X5 (HarmonyOS 6.1), **with no root and no official APK / IPA**. Build and install yourself with DevEco Studio, your own developer account and signature; configure service keys yourself. No HAP or signed package. System notification forwarding isn't implemented yet; other limits in the [HarmonyOS install, permissions and acceptance notes](harmony-sdk/README.md).
- **Android:** a user verified it working on a non-rooted device. The official download page provides the Android host; the input still has to pass the repository's checks, and you use your own signature and service configuration. See the [Android guide](android-addon/README.en.md).
- **iOS:** extract the unencrypted `Runner.app` from the stock decrypted IPA above or a lawful compatible copy you prepared; you still need to verify, merge and sign it personally. Downloading officially / installing from the store doesn't give you a mergeable input. V1/Web alone don't need the official package. See the [iOS extension guide](official-addon/README.md).

The existing `turbo-io` skill can also be used; see [skill installation and updates](docs/AGENT_SKILL.md). When choosing HarmonyOS, also provide the [HarmonyOS install guide](harmony-sdk/README.md); don't apply the iOS/Android host merge flow.

## Versions and history

Recent features are listed by date in the [updates section](#updates). Historical adaptation records for each platform are kept below; they don't mean re-acceptance this time.

<details>
<summary>Expand the iOS / Android / HarmonyOS version history</summary>

- **iOS 1.0.5 (201) + Strix OS 1.0.4.12:** adds exact version / build / UUID adaptation for the new host, keeping 1.0.4 and 1.0.2. A private research build was installed on a non-jailbroken iPhone Air and the extension loading confirmed; after completing the official firmware upgrade the user reported "everything's normal", with no feature issues reported from the upgrade so far. That feedback isn't a full regression of all features, long-term background or other platforms. [Compatibility, upgrade steps and acceptance limits](official-addon/docs/COMPATIBILITY_105.md)

- **Native HarmonyOS source first published · WORKBENCH 14:** standalone BLE connection / initialization and own voice model verified on a Mate X5; simulated weather, to-dos and custom card sending passed. Amap native POI search, walking routes, simulated navigation callbacks and glasses display passed this round. 243 local tests passed; **the phone's base map currently shows blank, and cycling / driving on real devices and real outdoor navigation haven't been accepted**. Recording / teleprompter still have unfixed issues; system notification forwarding isn't implemented. [Install and usage](harmony-sdk/README.md) · [Item-by-item acceptance status](harmony-sdk/VALIDATION.md)

- **Android source newly published:** compatible with official Android 1.0.4 (195); **a user verified it working on a non-rooted device**. Model / search / recording export and route text have research-device user confirmation. Simulated navigation supports pause and 1/2/4/8× speed; automated tests passed; the new simulated lens effect awaits acceptance. Still source only; compile and sign yourself; not a prepackaged product.
- **iOS 1.0.4 + Strix OS 1.0.4.8:** keeps iOS 1.0.2 support; voice, own model and navigation regressed normally on a personally signed research build on a non-jailbroken iPhone. Adds an adaptive frosted-glass TurboIO tab bar. [Compatibility and preview](official-addon/docs/COMPATIBILITY_104.md)
- **Navigation:** three travel modes, map search and text guidance on the glasses; not map casting. iOS fixed phone navigation stopping immediately when leaving the foreground; real routes enable background location as authorized, and simulation only does short background tests. A private iPhone Air build from the same source got initial normal feedback; long-term background and each public display channel still need dedicated acceptance; the old caption 4-minute / 80-frame and foreground protections remain. **Experimental features risk disconnects, delays, stale guidance and the screen turning off; not a replacement for real navigation; don't test while driving.** [iOS background fix and limits](official-addon/docs/NAVIGATION_BACKGROUND.md) · [iOS navigation](official-addon/docs/NAVIGATION.md) · [Android navigation](android-addon/README.md#5-导航怎么用)

</details>

Model keys, search keys, cloud TTS keys, personal prompts and private knowledge bases are configured by the user; on-device TTS needs no service key. The only binary exceptions are the stock decrypted IPAs above and the R3, TNV1, ANIM60, TMU1, TWR1 experimental firmware / stock content baseline Releases, each labeled with warnings; no merged finished phone package or personal signing material is provided. Copyright in stock code / resources in the firmware is unchanged, and experimental attachments aren't a recommended official upgrade; unknown binary versions must not skip the compatibility check. iOS version / UUID details in the [V2 docs](official-addon/README.md#1-兼容性门槛); Android input checks in the [Android docs](android-addon/README.md#2-兼容与安装边界).

### Read as needed

[iOS V1 configuration](docs/CONFIGURATION.md) · [Web observer and preview](#web-display-preview-and-observer) · [Agent integration](#agent-integration-implemented-and-extensible) · [Roadmap](#roadmap) · [License and privacy](#privacy-and-license)

The following mainly covers the **iOS V1 standalone SDK**; its notification, Codex, recording and other acceptance can't be applied to other platforms. Android and HarmonyOS users should read their own guides above first. **HarmonyOS doesn't have the Codex tool connected yet; don't assume it works because iOS does.**

## V1: standalone SDK and sample client

V1 is the iOS sample client and research tool for the unofficial SDK, used for standalone connection, voice, recording, notifications and agent integration. You compile, sign and configure services yourself; it's not a consumer app you install directly. Its features are accepted separately from other platforms and follow the non-commercial license and privacy limits at the top of this page.

An unofficial RayNeo iO smart glasses SDK for developers, with a sample iOS client—not a ready-to-install consumer app. Build, sign and configure your own services to explore voice AI, recordings, custom notifications, Codex integration and a read-only web display observer.

**Before connecting the V1 standalone client, first unbind the glasses in the official RayNeo app, then choose "Forget This Device" in the phone's Bluetooth settings, then put the glasses back into pairing mode and connect to Turbo IO.** See "Read before connecting" below. A user has accepted it on a non-jailbroken iPhone. For the Android official extension see the route table above; an Android standalone client is still to be developed.

> This project is only for technical users who understand iOS development, signing, API configuration and basic debugging, for interoperability research. If you want something that works out of the box or aren't familiar with these, use the official app. Some features are still being verified; you're welcome to research and add test results together. It doesn't promise to replace every feature of the official app.

### Screenshots

These are real screenshots of the project running: the phone uses an isolated simulator page with no account or keys; the web uses clearly labeled style demo data. They aren't pixel screenshots from the glasses, and don't mean glasses were connected when taken.

<p>
  <img src="docs/screenshots/app-home.png" width="290" alt="Turbo IO unofficial RayNeo iO client, iOS simulator device home" />
  <img src="docs/screenshots/app-tools.png" width="290" alt="Turbo IO RayNeo iO toolbox, showing observer and agent tool entries" />
</p>

<a id="web-display-preview-and-observer"></a>

### Web display preview and observer

The source includes a browser-based display observer to help research RayNeo iO page states and two-way events:

- **Live follow:** reads real page / state reports through the phone's temporary observer interface and USB forwarding, distinguishing what the glasses report from what the app has submitted.
- **Style preview:** home, conversation, single-page app menu and notification templates; the menu lets you view the seven app icons page by page.
- **Clear limits:** this redraws protocol state; it's not a screen recording or screenshot of the lens and doesn't change the glasses UI. Switching preview styles doesn't send control commands to the glasses.
- **Privacy:** local, read-only observation; no message text by default; text observation needs separate consent; temporary interfaces expire. Old snapshots from before a disconnect aren't passed off as live.

The images below show the conversation and menu styles; "observer interface disconnected" means no phone was connected when captured and doesn't affect viewing the demo layout. Startup and USB configuration in the [configuration docs](docs/CONFIGURATION.md).

Style preview alone needs no phone, iproxy or service keys:

```sh
node display-observer/server.mjs --no-proxy
```

Open `http://127.0.0.1:8790/` and choose "Home style / Conversation style / Menu style / Notification style". Only live follow needs the phone's temporary observer interface and USB forwarding.

![RayNeo iO web conversation preview: green lens template, demo text, not a live picture](docs/screenshots/web-chat.png)

![RayNeo iO web menu preview: one app icon per page, currently Recording](docs/screenshots/web-menu.png)

### What it can do

**This capability list is for the V1 iOS research version; for the Android official extension's scope and acceptance see the [Android docs](android-addon/README.en.md).**

- Use your own services for speech recognition on the glasses, streaming AI answers and interrupting within a session; save the chat text timeline.
- Receive recordings from the glasses, save them locally, manually trigger cloud transcription, and export audio and text.
- Send to-dos, teleprompter content and weather; import TXT / EPUB as local manuscripts.
- Send custom notifications, pushing results of computer tasks to the glasses.
- Use the glasses as an agent's voice input and result display. Currently only **Codex** is actually connected; other agents need adapters; see the table below.
- Observe protocol-reported pages / states via USB + Web to help research two-way interaction; this isn't a glasses screenshot.

<a id="agent-integration-implemented-and-extensible"></a>

### Agent integration: implemented and extensible

| Agent | Current status | Integration idea |
| --- | --- | --- |
| Codex | Implemented, with test records of starting tasks from the glasses, checking results and completion notices | Phone tool call → this project's HTTP bridge → Codex app-server → task events → glasses |
| Claude Code | Adapter not implemented, not tested | Could research a computer-side adapter via the Claude Agent SDK or a CLI subprocess |
| Hermes Agent | Adapter not implemented, not tested | Could research its programmatic entry / message gateway, converting to the phone's unified task and event interface |
| OpenClaw | Adapter not implemented, not tested | Could research a Gateway protocol adapter, including auth, tasks, events and permissions |
| WorkBuddy | Theoretically researchable, not tested | Need to confirm its available API / extension or automation entry first; no guarantee a usable interface exists now |

These directions are based on each project's public entry points and **don't mean this repository has built in or verified these adapters**. References: [Claude Agent SDK](https://code.claude.com/docs/en/agent-sdk/overview), [Hermes Agent](https://github.com/NousResearch/hermes-agent), [OpenClaw Gateway](https://docs.openclaw.ai/gateway/protocol). Accounts, permissions, costs and terms for each service are configured and confirmed by the user; you can't just swap the name for another agent and run it.

### What it can't do

#### Why can't it be customized freely like Android glasses?

The RayNeo iO studied here uses the **BES2800** platform, a low-power, lightweight embedded firmware approach, not a full Android app system. Think of it as a "wearable input and display terminal": the glasses handle wake, audio and built-in UI, while the phone / cloud / computer handle the heavier recognition, models and agent tasks. It's not a mini phone that can install APKs, replace the launcher or run arbitrary Android UI.

On the **stock firmware route**, the protocol is mainly used to fill content into the glasses' built-in templates and send control commands. The **custom AP route** has added Turbo Display and native navigation, proving that drawing and app pages on the glasses can be extended; the two routes have different requirements and risks. **The limits come from the current firmware and available communication interfaces; it can't simply be put down to the BES2800 having no graphics capability.** Bestechnic positions the BES2800 series as an ultra-low-power wearable computing platform; optional specs of different models in the series don't mean these glasses have all of them. Chip background: [Bestechnic official introduction](https://www.bestechnic.com/en/content/2.html).

#### Current limits

- **Everyday SDK/apps can't replace the glasses' built-in firmware UI arbitrarily through the normal protocol, and this isn't a flashing / custom launcher tool.** Besides custom notifications, research has verified limited A2UI dashboard text / layout cards; HarmonyOS currently verifies short text cards. The separate [custom AP app route](docs/TURBO_DISPLAY_NAVIGATION.md) implements image transfer and native navigation, but that's not an HTML/Canvas runtime or general third-party app installation.
- On stock firmware, conversation, to-dos, teleprompter, weather and so on mainly send content through existing templates. That doesn't negate the new drawn pages in custom firmware, but it also doesn't mean every stock template can be changed freely. Web preview styles don't become lens firmware UI.
- **A standalone client can't fight the official app for a connection to the same glasses.** The V2 official extension uses the host's connection; don't repeatedly unbind just to add navigation.
- No guarantee of complete offline recording, lossless re-transfer of any length, never disconnecting in long-term background, reliable push after force-quit, or compatibility with all firmware.
- No migration of official history, pixel-level lens screenshots, or voice auto-approval of high-risk computer actions; automatic NAS / Obsidian archiving isn't finished.

Unfinished or problematic features will keep being labeled, and success receipts aren't treated as lens acceptance. Sanitized logs, reproduction steps and PRs are welcome; please don't upload your own keys, recordings, chats, device identifiers or other people's private data.

<a id="quick-start"></a>

### Quick start

#### Guided install with a Codex / Claude Code skill

If you've installed Node.js and the relevant coding assistant, you can install the `turbo-io` skill with one command (user-level, for both Codex and Claude Code):

```sh
DISABLE_TELEMETRY=1 npx --yes skills@1.5.24 add Turbo1123/Turbo-IO --skill turbo-io -g -a codex claude-code --copy
```

Confirm the target in the installer, open a new assistant session and ask it: **"Use the turbo-io skill to install and launch Turbo IO for non-commercial learning, starting with the web preview that doesn't need glasses."** In Claude Code you can type `/turbo-io`; in Codex select it in the skill picker or mention it explicitly.

The skill checks the environment, gets the source, starts the preview, then guides iOS compilation, service configuration and the Codex bridge as needed. **The one-line install is a skill, not a signed iPhone app:** real devices still need your own Xcode signing, pairing and service keys. Supporting skills in Claude Code doesn't mean a Claude Code backend adapter for the glasses has been implemented. [Full notes and manual install](docs/AGENT_SKILL.md).

#### Read before connecting: unbind first, then forget the Bluetooth device

**Only for the first pairing when switching from the official app to the V1 standalone client; the official app extension doesn't need unbinding. Before using V1, complete these steps before trying to connect:**

1. In the official RayNeo app, "Unbind" these glasses and confirm it completed; just closing the official app isn't unbinding.
2. Open the phone's "Settings → Bluetooth", find the RayNeo glasses, open the device details and choose "Forget This Device" to clear the old pairing record.
3. Put the glasses back into pairing mode (hold the button for about 5 seconds and confirm the blue light flashes), then pair and connect inside Turbo IO.

Don't let the official app and Turbo IO connect to, or fight over, the same glasses at the same time. Once bound to Turbo IO, daily reconnection doesn't need repeated unbinding, forgetting or resetting. Users only using the simulator preview don't need to touch the glasses.

#### Build and run

Prepare macOS, Xcode, XcodeGen, Node.js and an available simulator, then in the source root run:

```sh
node scripts/start.mjs --local
```

Choose `RayNeoCompanion` + a simulator and click Run in Xcode. This path needs no vendor library / glasses / cloud keys, and you can use local pages, files, to-dos and the library. ZIPFoundation 0.9.20 is bundled as a local source dependency; Xcode / runtimes are installed by the user.

To actually connect the glasses:

```sh
node scripts/start.mjs --device
```

The existing vendor framework, Opus static library / headers and WebRTC VAD build source needed for the device build ship with the project; the version list is in `DEPENDENCIES.json`. The script pre-checks dependencies and regenerates the recovery interface declaration module; missing files are listed clearly. In Xcode choose `RayNeoCompanionDevice`, set your own Team, connect your own iPhone and build and run. Detailed steps and API configuration in [Configuration and startup](docs/CONFIGURATION.md).

### How to use it after configuring

1. When switching from the official app, first complete the unbind, forget the Bluetooth device and re-pair above; glasses already bound to Turbo IO just reconnect / authenticate on the device page; don't keep resetting.
2. On the voice service page, enter your own ASR host / key and DeepSeek key, then enable standby.
3. After waking, the recognized text and model answers stream onto the display; a valid new sentence within a session can interrupt.
4. Recordings are saved locally first; only tapping transcribe uploads them to your own ASR. Chat text is under "Sessions → Conversation timeline".
5. Configure Codex, weather and USB observation separately as needed; don't use one feature's key as a universal token.

The source has no default developer tenant or credentials; the services you provide must support the currently implemented protocol / model, with no promise that swapping in another API name will be compatible. The iPhone target is currently iOS 16+; the standalone public transport package needs the Swift 6.2+ toolchain.

<a id="capabilities-and-limits"></a>

### Capabilities and limits

| Capability | Status |
| --- | --- |
| Standalone app bind / authenticate / restore connection | Vendor-library reuse route has real-device records; accepted by a user on a non-jailbroken device |
| Cloud ASR/VAD, DeepSeek streaming, continuous interrupting | Passed on real device; the new configuration entry needs acceptance on your own service. The V2 official extension also has TTS: private cloud build tested, local default mode awaiting a listening test |
| Ordinary recording → WAV, manual ASR → Markdown | Short recordings passed on real device; wireless lossless, long recordings and fully offline recording aren't guaranteed |
| Chat timeline, local to-dos, TXT/EPUB | Implemented; doesn't import official history; system Reminders copied one-way |
| Reverse to-do sync from glasses | Currently completion status doesn't come back to the app |
| Teleprompter, weather, notifications | Connected, partially accepted on the lens; not every icon / crown / layout case is covered yet |
| Codex start tasks / check results / proactive reminders | Real-device records; no APNs; voice auto-approval not opened |
| All-day memo | Time-limited experiment, comparing raw packets / computer decoding / ASR; not a formal all-day product |
| Display observer | Real page state → USB → Web; not a lens screenshot |
| NAS/Obsidian automatic archiving | Not finished; local export foundation exists |

## Roadmap

- TWR1 reading: improve long-press back, wire the phone module without the web adapter into the public build and a dedicated OTA gate, then widen lens acceptance. What's public now is a reproducible AP and phone source modules, not an out-of-the-box app.
- TMU1 music: reduce accidental crown track skips, add distance thresholds / configurable controls; widen background, disconnect recovery and long-running acceptance. This release keeps the currently tested behavior and doesn't claim these improvements are done.

These are future research directions, not implemented features or delivery-date promises; the order will change with test results and community contributions.

- [x] **Progress on apps on the glasses:** the Turbo Display display test tool and a standalone native navigation page are implemented on the research device with initial feedback; see the features section at the top.
- [x] **Released TDP1 / TNV1 matching research version:** fixed tested firmware, reproducible AP source, phone protocol / background fixes, an OTA gate locked by default and build / operation docs; still a high-risk pre-release, not a stable production build.
- [x] **ANIM60 animation experiment source and test samples:** built-in frames on the glasses with timed drawing targeting 60 submissions per second got 30-second research-device feedback; doesn't claim 60 FPS on the panel or provide general animation upload / a dedicated phone OTA gate.
- [x] **iOS V2 read answers aloud:** optional TTS when official and own-model answers display; local by default with no key, cloud configured by the user; the private cloud build's listening test passed, the local version still awaits separate listening and long-conversation acceptance.
- [ ] **Improve existing chains first:** connection recovery and background stability, to-do completion sync back, long recording receive and export, and real tests on more devices and firmware.
- [x] **Android official extension source:** own model, search, audio sharing, map planning, lens text and simulated playback; see the acceptance layers in its own guide.
- [x] **Native HarmonyOS research source:** standalone connection, own voice, weather / cards / to-dos, native Amap navigation entry; compile and sign yourself, no HAP. [HarmonyOS notes](harmony-sdk/README.md)
- **HarmonyOS updates stopped (2026-09-27):** existing source is kept; remaining limits such as the blank map, system notifications, background, recording and teleprompter won't be maintained, and new firmware won't be followed.
- [ ] **Android next:** wider coverage of non-rooted models and signing / map configuration, simulated navigation lens regression, outdoor following and stability; keep porting to-dos, teleprompter and all-day memo. A standalone pairing SDK is still to be developed.
- [ ] **More agent adapters:** keep improving Codex; research Claude Code, Hermes Agent, OpenClaw; WorkBuddy still needs its integration method confirmed first. None of these new adapters are tested.
- [ ] **Records and knowledge base:** improve recording / conversation archiving; research export and sync with NAS, Obsidian and self-hosted services.
- [ ] **A richer phone app:** later consider improving the library / teleprompter, to-dos, weather, device settings and configuration experience. The stock firmware route keeps using existing templates; the custom firmware route develops display and navigation apps separately, without mixing up their risks.
- [ ] **Developer docs and acceptance:** add protocol notes, adaptation examples, sanitized test data and feature acceptance records. You're welcome to research together, file Issues or send PRs.

The project still recommends that developers compile, modify and research it for their own needs; an out-of-the-box product for ordinary users isn't the current goal. Users not familiar with development and debugging should keep using the official app.

## How it was built

First analyze the official app's structure and real interactions, separating connection / authentication from business messages; reuse the communication core to quickly get a standalone client working, then split the deterministic logic into Swift packages such as protocol, session, transport, display and archive. The glasses do input / display, the phone does connection / audio / state, the cloud does recognition and models, and the computer runs Codex.

The on-glasses app route only modifies the AP: Turbo Display receives pixels, TNV1 receives navigation data and draws on the glasses, and ANIM60 embeds frames in the AP and draws them on a local timer, extending display capabilities in different ways. The other 13 firmware payloads aren't modified, but the official full OTA may still write the unchanged payloads.

Full explanation and lessons learned: [Implementation approach](docs/ARCHITECTURE.md) · [Turbo Display and native navigation](docs/TURBO_DISPLAY_NAVIGATION.md). They explain how the evidence was built, why a successful packet send can't be treated as a successful display on the lens, and why the communication layer isn't being rushed into a full rewrite.

## Source layout

| Path | Contents |
| --- | --- |
| android-addon | Android official app extension, pure Java tests and local merge tools |
| official-addon | iOS official app extension, navigation and local build / merge notes |
| harmony-sdk | Native HarmonyOS SDK, ArkUI client, navigation and self-signed install guide |
| apps/RayNeoCompanion | SwiftUI client and tests; the technical name is kept for compatibility |
| core-probe/Sources | Research communication / voice adapter source reused by the current device build |
| rayneo-* | Pure Swift protocol, session, transport, display, archive and container inspection modules |
| codex-bridge | Restricted computer-side HTTP bridge and tests |
| display-observer | USB read-only observer service and web preview |
| scripts/start.mjs | Dev tool checks, dependency pre-check, opens Xcode |
| scripts/check-source.mjs | Release-candidate scan that doesn't print sensitive values |
| docs | Startup, architecture, release limits |

## Testing

```sh
node --test codex-bridge/bridge.test.mjs display-observer/*.test.mjs
xcrun swift test --package-path rayneo-protocol
xcrun swift test --package-path rayneo-session
```

More steps in the [configuration docs](docs/CONFIGURATION.md). Local passes, normal signing, real-lens and non-jailbroken acceptance are recorded separately; fixtures containing the developer's recordings or accounts aren't used.

Build and test records for source already delivered are in [Delivery verification](docs/VALIDATION.md); this README reorganization didn't re-run each platform's builds and real-device tests.

<a id="privacy-and-license"></a>

## Privacy and license

Your own keys are stored in your own iOS Keychain; cloud conversations upload audio / recognized text, and recording transcription is triggered manually by the user. Audio / Markdown stay in your own app container, don't overwrite originals and aren't automatically uploaded to a NAS. Hash/CRC isn't encryption and isn't a promise of end-to-end encryption.

Original content that the project currently has the right to license uses [PolyForm Noncommercial 1.0.0](LICENSE), for non-commercial learning and research; it may not be used commercially or distributed for a fee without permission. Historical MIT rights aren't revoked retroactively; see the [licensing notes](docs/LICENSING.md). Third-party components and the vendor communication library don't change license by being used in the project; ownership details in the [third-party notices](THIRD_PARTY_NOTICES.md). This project has no official affiliation with the device manufacturer.

Releases don't include personal recordings, chats, credentials, binding databases, raw logs, private temporary tunnel configuration or personal signing keys. The full modified APK in the Android Release uses a standalone research distribution signature; the separately listed stock decrypted IPAs don't include the Turbo IO extension, and the stock parts aren't covered by this repository's original source license. See the [source release notes](docs/SOURCE_RELEASE.md); blanket statements in older docs that "no install packages are provided" are superseded by the release exceptions explicitly listed on this page. Merged IPAs / HAPs still aren't provided; other privacy limits are unchanged.

<a id="support"></a>

## Buy me a coffee ☕

If Turbo IO helps your research and development and you find it useful, voluntary tips are welcome. Thanks for your support! Please don't message the author asking for features before tipping, and don't offer "I'll tip once you build this feature" as an exchange; feature suggestions are welcome in Issues, with no promise of adoption or scheduling.

Tipping is completely voluntary and isn't buying the software, custom features, technical support, after-sales service or a commercial license; it creates no delivery obligation and doesn't change this project's non-commercial license.

<p align="center">
  <img src="https://github.com/Turbo1123/turbometa-rayban-ai/raw/main/screenshots/%E8%AF%B7%E6%88%91%E5%96%9D%E5%92%96%E5%95%A1.png" alt="Buy me a coffee · voluntary donation to support Turbo IO" width="360" />
</p>
