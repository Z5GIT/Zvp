#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
PROJECT="${1:-${ROOT}/work/Aether}"

if [ ! -f "$PROJECT/app/build.gradle.kts" ]; then
  bash "$ROOT/tools/bootstrap.sh" "$PROJECT"
elif ! grep -q 'applicationId = "ir.zoomjo.vpn"' "$PROJECT/app/build.gradle.kts"; then
  echo "Applying the ZoomJo overlay to the existing Aether checkout..."
  python3 "$ROOT/tools/patch_project.py" "$PROJECT"
fi

for tool in git python3 java go cargo rustup curl unzip sha256sum keytool; do
  command -v "$tool" >/dev/null 2>&1 || { echo "Missing required tool: $tool" >&2; exit 1; }
done
command -v cargo-ndk >/dev/null 2>&1 || { echo "Install cargo-ndk for Rust Android builds." >&2; exit 1; }

JAVA_VERSION="$(java -version 2>&1 | awk -F'"' '/version/ {print $2; exit}')"
JAVA_MAJOR="${JAVA_VERSION%%.*}"
if [ "$JAVA_MAJOR" -lt 17 ]; then
  echo "JDK 17 or newer is required (found ${JAVA_VERSION:-unknown})." >&2
  exit 1
fi
GO_VERSION="$(go version | awk '{print $3}' | sed 's/^go//')"
GO_MAJOR="${GO_VERSION%%.*}"
GO_MINOR="${GO_VERSION#*.}"; GO_MINOR="${GO_MINOR%%.*}"
if [ "$GO_MAJOR" -lt 1 ] || { [ "$GO_MAJOR" -eq 1 ] && [ "$GO_MINOR" -lt 22 ]; }; then
  echo "Go 1.22 or newer is required (found ${GO_VERSION:-unknown})." >&2
  exit 1
fi

SDK_ROOT="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}"
[ -n "$SDK_ROOT" ] && [ -f "$SDK_ROOT/platforms/android-35/android.jar" ] || {
  echo "Android SDK Platform 35 is required; set ANDROID_SDK_ROOT or ANDROID_HOME." >&2; exit 1;
}
[ -n "${ANDROID_NDK_HOME:-}" ] && [ -f "$ANDROID_NDK_HOME/source.properties" ] || {
  echo "ANDROID_NDK_HOME must point to an installed Android NDK 26.3." >&2; exit 1;
}
grep -Eq 'Pkg\.Revision = 26\.3\.' "$ANDROID_NDK_HOME/source.properties" || {
  echo "Android NDK 26.3 is required at ANDROID_NDK_HOME." >&2; exit 1;
}

cd "$PROJECT"
echo "[1/6] Fetching pinned native dependency sources..."
bash scripts/fetch-natives.sh

echo "[2/6] Building Aether, Psiphon, Xray, TUN and Tor transport natives..."
LANTERN_REQUIRED=1 bash scripts/build-natives.sh all

echo "[3/6] Building the Lantern client core (required, no silent skip)..."
LANTERN_REQUIRED=1 bash scripts/build-lantern.sh

# Fail closed: never produce a UI that offers an engine absent from the APK.
for abi in arm64-v8a armeabi-v7a x86_64; do
  for lib in libhev-socks5-tunnel.so libaether.so libpsiphon.so libxray.so liblantern.so libpt-lyrebird.so; do
    file="app/src/main/jniLibs/$abi/$lib"
    if [ ! -s "$file" ]; then
      echo "ERROR: required native component missing for $abi: $file" >&2
      exit 1
    fi
  done
done

echo "[4/6] Checking Rust Android targets..."
for target in aarch64-linux-android armv7-linux-androideabi x86_64-linux-android; do
  rustup target list --installed | grep -Fxq "$target" || {
    echo "Missing Rust target: $target. Install it with: rustup target add $target" >&2; exit 1;
  }
done

echo "[5/6] Running upstream JVM/Compose regression tests..."
AETHER_SIGNING_MODE=release ./gradlew :app:testReleaseUnitTest

if [ ! -f "keystore.properties" ]; then
  bash "$ROOT/tools/create-signing-key.sh" "$PROJECT"
fi

echo "[6/6] Building signed ZoomJo VPN 1.0 APKs..."
AETHER_SIGNING_MODE=release ./gradlew :app:assembleRelease

echo "Build outputs:"
find app/build/outputs/apk/release -maxdepth 2 -type f -name '*.apk' -print
