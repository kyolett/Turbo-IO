#!/bin/bash
# Compile the install-only add-on into a DEX and run its offline tests. Needs JDK 17+ and an Android SDK
# (platforms;android-35, build-tools;35.0.0). Uses no RayNeo files.
set -euo pipefail
cd "$(dirname "$0")"
sdk="${ANDROID_SDK_ROOT:?Set ANDROID_SDK_ROOT}"
android_jar="$sdk/platforms/android-35/android.jar"
d8="$sdk/build-tools/35.0.0/d8"
stock=../firmware-research/strix-1.0.7.15/stock/Strix-OS-1.0.7.15-original.zip
# Candidate = Turbo IO CROWN2 (music runtime + dashboard card) with the Vietnamese strings merged in,
# built offline by vietnamese-ui/build_vi.py and committed here so the pinned bytes are reproducible.
candidate=dist/firmware/StrixOS-1.0.7.15-Crown2-Vietnamese-StockMenu.zip
(cd dist/firmware && sha256sum -c SHA256SUMS)
rm -rf build && mkdir -p build/test build/classes build/dex
# 1. Offline logic tests (pure Java, no Android).
pure=(BoundedJson HostAbi OtaFrame OtaPackage OtaRecoveryGuard OfficialOtaFeed OfficialOtaGate OfficialOtaPreflightPoll HostBusiness NavReflect MiniTransfer)
javac -encoding UTF-8 -source 8 -target 8 -d build/test $(printf 'src/com/turboio/addon/%s.java ' "${pure[@]}") tests/*.java
java -cp build/test com.turboio.addon.VietnameseCandidateTest "$candidate" "$stock"
java -cp build/test com.turboio.addon.OfficialOtaGateTest "$candidate"
java -cp build/test com.turboio.addon.OfficialOtaFeedTest "$candidate"
java -cp build/test com.turboio.addon.OfficialOtaDirectoryTest "$candidate"
java -cp build/test com.turboio.addon.OtaRecoveryGuardTest
java -cp build/test com.turboio.addon.OfficialOtaPreflightPollTest
# 2. Compile everything against android.jar and convert to DEX.
javac -encoding UTF-8 -source 8 -target 8 -Xlint:-options -cp "$android_jar" -d build/classes src/com/turboio/addon/*.java
(cd build/classes && jar cf ../addon-classes.jar .)
"$d8" --release --min-api 29 --lib "$android_jar" --output build/dex build/addon-classes.jar
ls -la build/dex
sha256sum build/dex/classes.dex
