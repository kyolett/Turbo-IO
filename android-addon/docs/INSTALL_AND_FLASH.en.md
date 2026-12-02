# Android Full Add-on APK and TAP1-TEST-01 Firmware Installation

> *English translation of [INSTALL_AND_FLASH.md](INSTALL_AND_FLASH.md). If the two differ, the Chinese original wins.*
>
> **Translator's note:** According to the [Android add-on README](../README.en.md), this is the **historical 1.0.5 / TAP1 flow, not the current one**. Since 2026-10-23, the add-on only supports TVP2 firmware with RayNeo AI host 1.0.6 / 1.0.7. Read this guide to understand how flashing works, but don't follow it for the current release.

> **High-risk experimental release. This is not an official update or a stable daily build.** If you're not familiar with installing APKs, verifying versions and handling Bluetooth problems, do not flash. A wrong version, a power loss, a dropped connection or a code defect can leave the glasses unable to boot, unable to receive OTA updates, or needing to go back to the factory. Rolling back to stock is not a guaranteed brick fix. This guide aims to reduce mistakes; following it exactly does not guarantee success.

> **After flashing there is one last step: release the update protection!** The glasses restarting normally does not mean the phone has finished. GUARD-07 requires you to complete "read-only check → release result protection" in Section 4. Otherwise the Android app may keep blocking official voice, recording, captions, to-dos and other features. **Do not re-flash, unbind or clear app data because of this.**

## Want to go back to stock instead of installing experimental firmware?

First read the [stock firmware archive and recovery notes](../../firmware-research/strix-1.0.4.12/stock/README.md). This APK is locked to TAP1-TEST-01, so **you cannot use the import steps below to flash the stock archive**. There is currently no publicly verified way to restore the same stock version. If RayNeo provides a compatible official update, prefer the official app. If there's no update, the glasses can't connect, or the update state is unclear, do not bypass the protection.

## Get the right files first

From the same [Android GUARD-07 / TAP1-TEST-01 Release](https://github.com/Turbo1123/Turbo-IO/releases/tag/android-105-guard07-tap1-test01), download:

1. `TurboIO-RayNeo-1.0.5-GUARD07-PUBLIC.apk`: the full **unofficial modified build** with the add-on merged in. It is not the untouched official APK.
2. `TurboIO-TAP1-TEST-01.zip`: the complete OTA package for the glasses. **Do not unzip it, re-zip it, change files inside it, or mix it with other candidates.**
3. `SHA256SUMS.txt`: checksums to verify the downloads.

The phone needs at least Android 10 and arm64. The tested combination was a Samsung Fold3 on Android 15, RayNeo AI **1.0.5 (201)**, RayNeo iO glasses and Strix OS **1.0.4.12**. Other glasses models, host app versions and stock firmware versions have not been verified. If yours doesn't match, stop. Don't modify the safety checks to force it.

This firmware is derived from the recently used TAP1 experimental runtime. You can recognize it by the **"显示TEST" ("Show TEST")** marker in the glasses menu. The APK only accepts this one firmware file, with a fixed size and SHA-256. Any other package is rejected.

## 1. Install the APK and connect the glasses

- Download the APK from the Release, allow your download or file manager app to install apps in Android settings, then install it.
- The APK keeps the official package name `com.rayneo.venus.pub` but is not officially signed. **It cannot install over the official version, which has a different signature.** If Android reports a signature conflict, first export any local recordings, scripts and settings you want to keep from the original app, then decide whether to uninstall it. Uninstalling deletes the app's data, and recovery is not guaranteed. Don't uninstall first and look for a backup afterwards.
- The APK uses a research distribution signature, not the author's personal developer identity. The signing key is not public. Android's security warning shouldn't be ignored blindly. Check the download source and the checksums.
- Log in as normal, grant the permissions the official app needs (nearby devices, Bluetooth and so on) and connect the glasses. The add-on uses the official connection. Don't repeatedly unbind, reset, or connect two host apps for the sake of flashing.
- Open **Turbo IO** (top right) → **Experimental firmware upgrade · Locked by default**, and confirm the description shows **GUARD-07 · pre-check valid for 2 minutes**.
- The public build does not include the author's keys for AI models, search, maps or caption services, nor cookies, accounts or private servers. You fill in service settings yourself. **Flashing itself does not need any of these third-party keys.**

## 2. Download and verify only; don't flash yet

Before you start, return the glasses to the home screen and end any recording, voice, teleprompter, navigation, music or reading. The glasses need at least **50%** battery. Keep the phone well charged, in the foreground with the screen on, and with a stable Bluetooth connection.

1. On the add-on's upgrade page, tap **"1 · Enable 15-minute official download-only"** and select the downloaded `TurboIO-TAP1-TEST-01.zip`.
2. Tap "Back to official app", close the add-on page, and go to **Glasses → Settings → About → Strix OS / glasses software version**.
3. Check for updates and confirm the update notes include **TAP1-TEST-01**. The version number may still show **1.0.4.12**. Don't assume the download failed because "the number didn't change".
4. Tap the official "Software update" to download, verify and unpack on the phone. If a valid cached copy already exists, the official app may go straight to **"New software version is ready"**.
5. When you see "Start installation", **don't tap it yet**. You still need a one-time authorization.

At this point the local source is only open for 15 minutes. It is not a public firmware server. Any unauthorized upgrade transfer is blocked.

## 3. Pre-check → authorize → start the official installation

1. Go back to Turbo IO's upgrade page and tap **"2 · Read-only pre-check (no authorization, no writing)"**.
2. Wait for **official directory 15/15 verified**, and confirm version, battery and idle all show `true`. Storage space may temporarily show `false`; the official app checks it just before starting. Skipping this is not allowed.
3. Tap **"3 · Verify directory and allow one trial flash"**, read the risk notice, type **`TAP1-TEST-01`** and confirm.
4. Wait until it shows **Authorization: 1 / Stage: ARMED**, go back to the official "ready" dialog, and tap **"Start installation" once**.

The one-time authorization lasts up to 15 minutes. The pre-check evidence is valid for 2 minutes and the read-only status refreshes automatically while you wait. Sending the app to the background revokes an unused authorization. A disconnect, a busy state or a failed check still prevents starting. This is not a limit of "flashing must finish within two minutes".

**After this, don't tap repeatedly, force-close the app, switch host apps, turn off Bluetooth, cut power or restart the glasses yourself.** Keep the phone in the foreground and wait for the official transfer and the installation on the glasses to finish. The upload percentage only shows transfer progress, not a successful install on the glasses.

## 4. Required: natural restart → read-only check → release protection

1. Wait for the glasses to return to the home screen on their own, and confirm the menu contains **"显示TEST"**.
2. Check the menu, dashboard, connection and the features you use often. An unchanged version number doesn't mean failure, and it can't replace checking for the marker.
3. Go back to **Turbo IO → Experimental firmware upgrade · Locked by default** and scroll to the bottom of the page. If it shows `INSTALLING / Result protection: pending check`, the phone is still in protection mode. **Do not tap install again.**
4. Only after you've seen for yourself that the update has finished, the glasses returned to the home screen naturally and the menu on the lens looks normal, tap **"Returned home naturally: allow read-only check" → "Confirm"**. Wait for the minimum protection period and a stable connection to the same glasses, then wait for the page to show new **version=true, idle=true** results. Without a receipt, you can't continue.
5. After confirming the "显示TEST" marker and the menu look normal on the lens, promptly tap **"Checked 显示TEST: release result protection" → "Confirm"**, once only. The current read-back result is valid for about 60 seconds. If it expires, redo the previous read-only check step. Don't re-flash.
6. Confirm the status changes to **`Stage: LOCKED`, `Authorization: 0`, `Result protection: not started`**, with a note that manual acceptance was recorded. Here `LOCKED` means "flashing again is locked by default", **not that daily features are locked**. Official features should be allowed again. Finally, test official voice, recording, captions or other features you use often.

**Steps 4 and 5 are not optional diagnostics. They are how GUARD-07 finishes a flash.** Until protection is released, the phone keeps blocking official features. In this round, a user reported that "none of the official Android features worked while iOS was fine". After completing the release, it was confirmed fixed. This means Android's update protection wasn't finished, not that you should flash the firmware again.

If the release is refused, keep the current state and check for a connection to the same glasses and a new receipt. Don't try to get around it by restarting, uninstalling, clearing data or deleting the protection record. If the glasses are still updating, the screen is black, or you can't tell whether the update finished, **never tap these two confirm buttons**.

## If something goes wrong, where to stop

| What you see | What to do |
| --- | --- |
| APK signature conflict | Stop. Export your old app data first. You can't install over the officially signed app. |
| TAP1-TEST-01 doesn't appear | Check it's GUARD-07, that you chose the specified ZIP, and that the 15-minute source hasn't expired. You can prepare again before authorizing. Don't tap upgrade blindly. |
| Verification fails, not 15/15 | Stop. Download the specified file again and check its SHA-256. Don't modify files or the allowlist. |
| Battery / idle / version check fails | End running tasks and restore the connection first, then redo the read-only pre-check. Don't loosen the safety checks. |
| Start is blocked with 0 chunks sent | Keep the current state. Nothing was flashed, so don't tap repeatedly. Look up the first error. |
| Transfer or update started but is stuck, disconnected or the screen is black | Don't re-flash, clear data, force-close or restart. Keep the glasses powered, note the time and stage, and contact the maintainer. |
| Back at the home screen but still "pending check" | Do the manual acceptance and read-only check in Section 4. Don't treat the protection lock as a reason to flash again. |
| After flashing, official Android voice / recording / captions don't respond | First check whether it still shows "Result protection: pending check". Once you've confirmed the glasses returned home naturally, do the check and release in Section 4. Don't re-flash. |

For advanced troubleshooting you can export `Android/data/com.rayneo.venus.pub/files/official-ota-guard-status.txt`. Before sharing it, check whether it contains account details, device IDs or other private logs. Don't upload cookies, keys or the full app data folder.

## What this release verified

On 2026-09-27, on a Fold3 / Android 15, TAP1-TEST-01 was installed through the official 1.0.5 upgrade flow. The user confirmed the flash succeeded and the glasses worked normally. Log: Mode2 allowed once, 279 chunks passed content verification, AP written **9,590,856 / 9,590,856 bytes**, zero blocks.

The public APK is derived from that tested code, **with the WeChat Reading web-content adapter and cookie entry removed, and the default address of the author's caption service cleared**. The OTA implementation is unchanged. Rebuilding and auditing the public APK is not the same as re-testing the flash, and one successful run doesn't mean every device or every failure recovery has been verified.

## Why WeChat Reading has no web content

The reference project [finlater/weread.koplugin](https://github.com/finlater/weread.koplugin) **is open source under AGPL-3.0, not closed source**, and it isn't a RayNeo add-on. The current release hasn't resolved license compatibility for its web-content adapter, so that part isn't in the public source or APK, and there's no hidden switch to turn it back on. The bookshelf and stats, cover processing, TXT files you have the right to import, and original test books remain. Developers may research their own adapter while respecting the relevant licenses and service permissions. "Adapting it yourself for personal use" doesn't remove license obligations.

Original extension code follows the repository LICENSE. Copyright in the stock host app and firmware stays with their respective owners. Providing a modified package does not relicense them as original open-source code of this repository. Experimental distribution is not an official product or a promise of after-sales support.
