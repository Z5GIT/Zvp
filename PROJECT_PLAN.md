# ZoomJo VPN 1.0.1 — build plan and implementation record

## Architecture decision

Use the pinned Aether Android application as the transport implementation rather than recreating multiple complex protocol engines. Keep its Android `VpnService`, TUN bridge, connection supervisor, parser, config store, native launchers and diagnostics. Replace the presentation layer and application identity only where required.

This reduces integration risk and avoids advertising an engine that is not actually packaged.

## Product scope

| Area | v1.0.1 implementation |
|---|---|
| Platform | Native Android, Kotlin, Jetpack Compose |
| Application ID | `ir.zoomjo.vpn` |
| Version | `1.0.1` / versionCode `2` |
| Upstream source | Aether commit `01c5c93669977f81b589082f3c48169f2d15662d` |
| Aether core | `2.5.0` in the pinned checkout |
| UI | Minimal dark iOS-inspired layout, electric-blue accent |
| Navigation | Floating 3-icon capsule: Home / Servers / Settings |
| Connection action | Calls the original VPN connection callback |
| Connection state | Reads the original `ConnectionState`; no fake connected flag |
| Connection methods | Aether, Aether→Psiphon, Tor, Aether→Tor, Tor→Psiphon, Tor→Aether, Lantern, Lantern→Psiphon |
| Custom config | Xray-based imports and subscriptions from upstream ConfigImporter |
| Presets | Existing save/select/rename/delete/import/export controls preserved |
| Settings | Existing connection, transport, routing, security, diagnostics, about and config pages preserved |
| OpenVPN | Not included: no OpenVPN engine exists in the pinned Aether app source |

## Implementation sequence

1. Pin upstream source at an exact commit.
2. Apply the Compose Home/Servers/Settings overlay.
3. Change app ID, version, launcher mark and visible app branding while retaining upstream engine attribution.
4. Generate an independent private ZoomJo signing key and bind the app's signer fingerprint to that key. Never use the upstream repository's public CI key.
5. Fetch/build native components for each supported ABI.
6. Require Lantern and Tor pluggable-transport binaries; fail the build if they cannot be produced.
7. Run upstream JVM/Compose regression tests.
8. Assemble release APKs and inspect the output directory.

## Verification performed in this workspace

- `patch_project.py` compiled with Python's bytecode compiler.
- All shell scripts passed `bash -n` syntax checks.
- The patcher was run against a temporary fixture with matching upstream Gradle/resource structure.
- Both patched Android XML resource files parsed successfully.
- Assertions confirmed applicationId, versionCode, versionName, PATCHLEVEL and signer reset.
- Kotlin source was reviewed against the pinned source signatures for `HomeScreen`, `SettingsHost`, `ConnectionState`, `ConnectionProfile`, `TransportBackend`, `Protocol`, `IpEndpoint` and `PresetSelector`.

## Not verified here

No Android APK was built in this workspace. The environment does not contain the Android SDK/NDK and Rust/Go Android native toolchain. Therefore there is no claim of successful Gradle compilation, native engine build, emulator run, or live VPN connection test. The delivered build script is fail-closed and must be run on a configured build machine.
