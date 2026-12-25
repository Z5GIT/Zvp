# Build status — ZoomJo VPN 1.0

**Status: source overlay and reproducible build bootstrap prepared. APK not built in this environment.**

Completed:
- Native Compose Home/Servers/Settings replacement UI.
- Floating icon-only iOS-style capsule navigation.
- Real Aether backend selection via the upstream `TransportBackend` enum.
- Real Connect/Disconnect/Cancel callback wiring.
- Existing connection preset callbacks retained.
- Existing config import/subscription, diagnostics, settings and VPN service retained from upstream.
- App ID/version/branding patching and ZoomJo-specific launcher icon.
- Independent private release-key generator; upstream public CI signing key is not used.
- Fail-closed build script requiring Aether, Psiphon, Xray, Lantern and Tor pluggable-transport native artifacts for all three ABIs.

Checks completed:
- Python syntax compilation for the patcher.
- Bash syntax checks for all build scripts.
- Patcher fixture test, Android XML parsing and resource-ID check.

Not yet completed:
- Gradle/Compose compilation against the full Aether checkout.
- Native compilation with Android NDK, Rust and Go.
- APK signing, emulator/device installation and live network tests.

The full build requires a configured desktop Android toolchain. The build script intentionally fails if a required native core is absent rather than packaging a nonfunctional button or a misleading partial build.
