# Porting notes: RayNeo AI Android 1.0.30 (base APK)

Input analysed: `RayNeo_AI.apk` (base split only), SHA-256
`034f61ecbf33efbb579c28ad4159390052e60026f49e495ae826bb1e918cb6a8`, 7 DEX files, ~62,800 classes.
The APK itself is RayNeo's software and is not stored in this repository.

In 1.0.30 the glasses-connection package is no longer renamed: it is
`com/ffalconxr/mercury/coreconnect/` (class names inside are still short and obfuscated).

| Role (add-on name) | 1.0.7 (230) | 1.0.30 |
|---|---|---|
| transport package `T` | `Y3` | `com/ffalconxr/mercury/coreconnect` |
| sdk package `S` | `j4` | `lc` |
| core package `C` | `k4` | `mc` |
| message `M` | `LY3/S;` | `Lcom/ffalconxr/mercury/coreconnect/v0;` |
| message ctor | `([B String String S/h S/Q T/b Z Z C/p Function2)V` | `([B String String lc/h lc/r0 coreconnect/b Z Z mc/p Function2)V` |
| message fields b, c, e, k | `String, S/h, [B, Function2` | same names and types |
| send queue (static) | `LY3/V;->o(M)V` | `coreconnect/y0;->s(v0)V` |
| sender class | `LY3/u;` | `coreconnect/w;` |
| sender singleton | `h:LY3/u;` | `h:coreconnect/w;` (unchanged name) |
| sender list | `g()List` | `i()List` |
| send method | `t(M, Function2)V` | `v(v0, Function2)V` |
| file method | `u(File, String, C/q, String)String` | `w(File, String, mc/q, String)String` |
| enum with `MARS_FOTA`, `AI_SUBTITLE`… | `S/h` | `lc/h` |
| error enum | `S/A`, constant obfuscated as `r` | `lc/a0`, constant keeps its name `MESSAGE_SEND_FAILED` |
| `SmallCore` enum | `C/q` | `mc/q` |
| `NORMAL` enum | `T/b` | `coreconnect/b` |
| voice listener | `Lq8/c$c;` | `Lmm0/d$c;` |
| voice stop entry | `s(String,Z,Z)V` with `"stop_assistant"` | `Lmm0/d;->v(String,Z,Z)V` |
| always-on controller | separate class `f(ZZZZ)V` + `k()` | changed; `rayneo_venus_sdk_plugin/o.e(ZZZZ)` (needs review) |
| `MainActivity.onPostResume` | present | present |
| `NotificationsHandlerService` | present | present |

## Flutter code (`libapp.so`, arm64 split)

`config.arm64_v8a.apk` SHA-256 `e27f9bd0b48e2563e50fd20402b5ddbfb8a0a7c1b910e8a2a011679d8c87790d`,
`lib/arm64-v8a/libapp.so` SHA-256 `c447206b17af1aeebc198fd7c683dcea0b51e879183267faa86cb712747535ec`.

| Route string | Offset | Length marker |
|---|---|---|
| `/xrlauncherapi/v1/signApi/gray/upgrade` | `0x8eb0ef` | `0xcc` (matches) |
| `/xrlauncherhwapi/v1/signApi/gray/upgrade` | `0x1066bf` | `0xd0` (matches) |

Each occurs once. Turbo IO's `makeRoute` (official-addon/research/patch-ios105-ota-source.mjs)
produces same-length, same-hash replacements for both (78 bytes changed in total), so the
existing source-routing approach applies to 1.0.30 unchanged; only the offsets and SHA pins are new.

The install is a split APK (base, airuntime_resources, config.arm64_v8a, config.en, config.mdpi).
A re-signed build must sign every split with the same key and install them together
(e.g. `adb install-multiple` or SAI).

Plan: an OTA-only build of the add-on (only the firmware-install hooks), with the firmware pin
set changed from TVP2 to the Vietnamese 1.0.7.15 package built by `build_vi.py`.

## Blocker: Google Play license check (PairIP) in the Play build

The Play-distributed 1.0.30 (523) build contains PairIP's license check (`com.pairip.licensecheck`, 46
classes) and uses `com.pairip.application.Application` as the app's startup class. On every launch it:

1. checks `InstallSourceInfo.getInstallingPackageName()` and fails with "wrong installer" unless the app
   was installed by Google Play (`com.android.vending`);
2. asks Play's licensing service (`ILicensingService` / `IBackgroundLicensingService`).

A re-signed copy installed with SAI or adb would therefore show PairIP's "Get this app from Play" screen.
This project does not remove or work around licensing (same policy as Turbo IO), so the Play build is not
a usable input. Turbo IO's Android inputs were RayNeo's direct-download APKs (domestic 1.0.6, overseas
1.0.7 from the official download page), which is the input to use here too.

`vi-installer/package_130.py` is otherwise complete and was verified end to end against the Play build
(hooks inserted, hooked classes moved to classes8.dex, add-on in classes9.dex, manifest service added,
libapp.so routes patched, all splits zipaligned and signed with one key, `apksigner verify` passing).
For a direct-download APK only the input pins (and possibly the single-APK layout) need updating.
