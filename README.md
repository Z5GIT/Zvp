# ZoomJo VPN 1.0 — Android source bootstrap

This package contains the ZoomJo Compose UI overlay and reproducible bootstrap/build scripts. It is not a prebuilt APK and does not bundle upstream Aether source or third-party native binaries.

Run `bash tools/build.sh` from the extracted directory. The script checks out the pinned Aether revision, applies the overlay, creates a new private ZoomJo release keystore on first run, builds all required native components (including Lantern and Tor pluggable transports), runs upstream unit tests and assembles Release APKs. Missing native components cause a hard failure.

See [README_FA.md](README_FA.md) for the full Persian build guide, exact feature scope, dependencies and licensing notes.
