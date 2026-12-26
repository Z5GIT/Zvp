<div align="center">
  <img src="assets/zoomjo-logo.svg" width="128" height="128" alt="ZoomJo VPN" />
  <h1>ZoomJo VPN</h1>
  <p><strong>A clean Android VPN interface built on the Aether project.</strong></p>
  <p>
    <a href="https://github.com/Z5GIT/Zvp/releases/latest"><img src="https://img.shields.io/github/v/release/Z5GIT/Zvp?style=for-the-badge&color=176BFF" alt="Latest release"></a>
    <a href="https://img.shields.io/github/actions/workflow/status/Z5GIT/Zvp/build-apk.yml?branch=main&style=for-the-badge&label=Build"><img src="https://img.shields.io/github/actions/workflow/status/Z5GIT/Zvp/build-apk.yml?branch=main&style=for-the-badge&label=Build" alt="Build status"></a>
  </p>
  <p>
    <a href="README_FA.md">فارسی</a> ·
    <a href="https://github.com/Z5GIT/Zvp/releases">Releases</a> ·
    <a href="https://github.com/Z5GIT/Zvp/issues">Report an issue</a>
  </p>
</div>

---

<div align="center">

### Project statistics

<a href="https://hits.sh/github.com/Z5GIT/Zvp/"><img src="https://hits.sh/github.com/Z5GIT/Zvp.svg?label=README%20views&color=176BFF&style=for-the-badge" alt="README views"></a>
<a href="https://github.com/Z5GIT/Zvp/releases"><img src="https://img.shields.io/github/downloads/Z5GIT/Zvp/total?label=APK%20downloads&style=for-the-badge&color=176BFF" alt="APK downloads"></a>
<img src="https://YOUR-WORKER-DOMAIN/badge/clicks.svg" alt="All tracked link clicks">

</div>

> [!NOTE]
> README views are counted by Hits and APK downloads come from GitHub Releases. The click badge becomes active after deploying the included Cloudflare Worker and replacing `YOUR-WORKER-DOMAIN` with its address. Route the README links through that Worker to count their clicks. GitHub Markdown cannot run client-side tracking scripts.

## Download

[![Download latest APK](https://img.shields.io/badge/Download-Latest%20APK-176BFF?style=for-the-badge&logo=android&logoColor=white)](https://github.com/Z5GIT/Zvp/releases/latest)

Download the APK that matches your device from [GitHub Releases](https://github.com/Z5GIT/Zvp/releases/latest). Most modern Android phones use **`arm64-v8a`**. If you are unsure, choose **`universal`**.

> [!IMPORTANT]
> This repository contains source code and build scripts, not a ready-to-install APK. Installable builds are published in Releases.

## About

ZoomJo refreshes the Android Aether app interface while retaining the connection flows and settings provided by its upstream source. Connection state and other live values should come from the app itself, not hard-coded demo values.

The supported connection methods are limited to those present in the pinned upstream source and successfully built in the current release. Check the release notes and build status before relying on a particular backend.

> [!WARNING]
> VPN availability depends on the selected service, its infrastructure, and network conditions. No connection method is guaranteed to work on every network.

## Installation

1. Open [the latest release](https://github.com/Z5GIT/Zvp/releases/latest).
2. Download the APK matching your device. Use `arm64-v8a` for most modern phones, or `universal` if you are unsure.
3. Open the downloaded file and follow Android's installation prompts.

The project's existing documentation identifies **Android 8.0 (API 26)** as the minimum supported version. Check the release notes for changes.

## Building from source

Use the repository's build instructions and scripts:

```bash
bash tools/build.sh
```

Keep signing keys and `keystore.properties` private. Never commit them to the repository.

## Project information

- **Repository:** [Z5GIT/Zvp](https://github.com/Z5GIT/Zvp)
- **Application ID:** `ir.zoomjo.vpn`
- **Upstream project:** [Aether](https://github.com/QW-AI-Code/Aether)

## Licensing

ZoomJo is an independent project, not an official release of Aether or any other upstream service. Review `THIRD_PARTY_AND_LICENSES.md` and the upstream repository for applicable licenses and redistribution requirements.
