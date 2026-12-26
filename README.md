# ZoomJo VPN

**A clean Android VPN interface, built on the Aether project.**

[![Build and publish APKs](https://github.com/Z5GIT/Zvp/actions/workflows/build-apk.yml/badge.svg)](https://github.com/Z5GIT/Zvp/actions/workflows/build-apk.yml)
[![Latest release](https://img.shields.io/github/v/release/Z5GIT/Zvp?label=download)](https://github.com/Z5GIT/Zvp/releases/latest)

> [!IMPORTANT]
> **Want to install the app?** Download an APK from [Releases](https://github.com/Z5GIT/Zvp/releases/latest). This repository is the source and build setup, not a ready-to-install APK.
>
> For most modern Android phones, choose **`arm64-v8a`**. If you are unsure which version your device needs, use **`universal`**.

## What is ZoomJo?

ZoomJo gives the Aether Android app a refreshed interface while keeping its underlying connection flows and settings. The home screen uses the connection state reported by the app; it does not invent connection status, speed, or location data.

The app supports the connection backends available in the pinned Aether source, custom Xray configuration imports, saved connection profiles, and the upstream settings and diagnostics screens. Lantern is marked experimental by the upstream project.

> [!WARNING]
> A VPN app cannot promise that every provider or connection method will work on every network. Availability depends on the selected service, its infrastructure, and local network conditions. OpenVPN is not included in this release.

## Installing

1. Open [the latest release](https://github.com/Z5GIT/Zvp/releases/latest).
2. Download the APK that matches your phone. Most phones use `arm64-v8a`; `universal` is the simplest fallback.
3. Open the downloaded file and, if Android asks, allow your browser or file manager to install apps from that source.

The minimum supported Android version is **Android 8.0 (API 26)**.

### If Android says it cannot install the package

- Make sure the download completed. APKs are large; download directly from GitHub Releases rather than opening a preview or an incomplete copy from a messenger.
- Try the `universal` APK if you are unsure which CPU architecture your phone uses.
- Check that the phone runs Android 8.0 or later.
- If an earlier ZoomJo build is already installed and Android reports a signature conflict, uninstall that copy and then install the new APK. **Uninstalling removes that app's local data.**

If it still fails, share the exact Android error text and your phone model/Android version. Those details help distinguish an incomplete download, an unsupported device, and a signing conflict.

## Building from source

The build scripts fetch a pinned Aether revision, apply the ZoomJo overlay, build the required native components, run the app's unit tests, and assemble signed release APKs. A missing required native library stops the build rather than producing an incomplete app.

### Requirements

- JDK 17
- Android SDK Platform 35 and Android NDK 26.3
- Go 1.22 or newer
- Rust with the Android targets `aarch64-linux-android`, `armv7-linux-androideabi`, and `x86_64-linux-android`
- `cargo-ndk`, Git, Python 3, `curl`, and `unzip`

Linux or macOS is recommended. On Windows, use a compatible Bash environment such as WSL.

### Build steps

From the extracted source directory, run:

```bash
bash tools/build.sh
```

On the first build, the script creates a private signing key and asks you to choose a password. Keep the keystore and `keystore.properties` backed up somewhere secure; never commit or upload them.

When the build succeeds, APKs are written to:

```text
work/Aether/app/build/outputs/apk/release/
```

## Project details

- **Application ID:** `ir.zoomjo.vpn`
- **Current source version:** 1.0.1
- **Minimum Android:** 8.0 (API 26)
- **Pinned upstream source:** [Aether](https://github.com/QW-AI-Code/Aether), commit `01c5c93669977f81b589082f3c48169f2d15662d`

## Licensing and attribution

ZoomJo is an independent project and is not an official release of Aether, Psiphon, Lantern, or Tor. The upstream Aether project is licensed under AGPL-3.0-or-later; bundled components may have their own licenses. When redistributing a modified build, retain required notices and follow the source-distribution terms that apply to each component.

See [THIRD_PARTY_AND_LICENSES.md](THIRD_PARTY_AND_LICENSES.md) and the upstream project for license details.

## More information

The Persian guide is in [README_FA.md](README_FA.md). For design and implementation scope, see [PROJECT_PLAN.md](PROJECT_PLAN.md) and [BUILD_STATUS.md](BUILD_STATUS.md).
