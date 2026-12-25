# Source research used for ZoomJo VPN 1.0

The implementation is pinned to the official Aether 1.9.0 release tag rather than tracking a moving branch:

- Repository: https://github.com/QW-AI-Code/Aether
- Release tag: `v1.9.0-build.28`, published 2026-12-21T05:04:15Z
- Pinned source commit: `01c5c93669977f81b589082f3c48169f2d15662d` (GitHub tag resolves directly to this commit)
- `app/build.gradle.kts`: application version 1.9.0 at the pinned revision
- `native/aether/CORE_VERSION`: 2.5.0 at the pinned revision
- `release-notes.md`: documents the 1.9.0 / core 2.5.0 change

Implementation facts checked in the source:

- Aether Android uses Android `VpnService`, a TUN-to-SOCKS bridge and its Aether engine.
- The actual backend enum includes Aether, Aether+Psiphon, Tor, Aether+Tor, Tor+Psiphon, Tor+Aether, Lantern and Lantern+Psiphon.
- Lantern is explicitly described by upstream as experimental. Its native build script can skip it unless `LANTERN_REQUIRED=1` is set; this package sets that flag and verifies the resulting binaries.
- The current `ConfigImporter` treats HTTP(S) input as hosted configuration/subscription input. The parser supports share links and subscription bodies for Xray-compatible configurations.
- Custom configuration support includes Xray-based formats. No OpenVPN backend or OpenVPN core appears in the pinned Android source; OpenVPN is therefore not presented as a working option in this version.
- Aether source declares AGPL-3.0-or-later. `THIRD_PARTY_NOTICES.md` attributes the relevant Psiphon, Lantern, Xray, Tor/Arti and tunnel components.
- The Aether Gradle build contains an explicit warning about a public CI release-signing key in the upstream repository. The ZoomJo build creates a new private key and writes its own expected signer fingerprint instead.

Official supporting references:

- Aether source: https://github.com/QW-AI-Code/Aether
- Aether release notes: https://github.com/QW-AI-Code/Aether/blob/main/release-notes.md
- Aether native build script: https://github.com/QW-AI-Code/Aether/blob/main/scripts/build-natives.sh
- Aether Lantern build script: https://github.com/QW-AI-Code/Aether/blob/main/scripts/build-lantern.sh
- Lantern Android SDK project: https://github.com/getlantern/lanternsdk-android
- Lantern open-source core: https://github.com/getlantern/radiance
- Psiphon Android integration: https://github.com/Psiphon-Inc/psiphon-tunnel-core
- WireGuard Android tunnel library: https://git.zx2c4.com/wireguard-android/
- OpenVPN 3 core: https://github.com/OpenVPN/openvpn3
