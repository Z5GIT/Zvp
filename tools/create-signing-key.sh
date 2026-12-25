#!/usr/bin/env bash
set -euo pipefail

PROJECT="${1:-}"
if [ -z "$PROJECT" ] || [ ! -f "$PROJECT/app/build.gradle.kts" ]; then
  echo "Usage: create-signing-key.sh /path/to/patched/Aether-checkout" >&2
  exit 2
fi
cd "$PROJECT"
command -v keytool >/dev/null 2>&1 || { echo "JDK keytool is required." >&2; exit 1; }

KS="zoomjo-release.keystore"
ALIAS="zoomjo-release"
if [ -e "$KS" ]; then
  echo "Refusing to overwrite existing signing key: $KS" >&2
  exit 1
fi
read -r -s -p "Choose a private keystore password (minimum 6 characters): " STOREPASS; echo
read -r -s -p "Repeat password: " STOREPASS2; echo
[ "$STOREPASS" = "$STOREPASS2" ] || { echo "Passwords do not match." >&2; exit 1; }
[[ "$STOREPASS" =~ ^[A-Za-z0-9._-]{12,}$ ]] || {
  echo "Use at least 12 characters from letters, numbers, dot, underscore or hyphen." >&2
  exit 1
}
export ZOOMJO_STOREPASS="$STOREPASS"

keytool -genkeypair -v \
  -keystore "$KS" \
  -alias "$ALIAS" \
  -keyalg RSA -keysize 4096 \
  -validity 10950 \
  -storepass:env ZOOMJO_STOREPASS \
  -keypass:env ZOOMJO_STOREPASS \
  -dname "CN=ZoomJo VPN, O=ZoomJo, OU=Android Release"

FINGERPRINT="$(LC_ALL=C keytool -list -v -keystore "$KS" -alias "$ALIAS" -storepass:env ZOOMJO_STOREPASS \
  | awk -F'SHA256: ' '/SHA256:/{gsub(":", "", $2); print tolower($2); exit}')"
if ! [[ "$FINGERPRINT" =~ ^[0-9a-f]{64}$ ]]; then
  echo "Could not read the generated signing certificate fingerprint." >&2
  exit 1
fi
cat > keystore.properties <<PROPS
storeFile=$KS
storePassword=$STOREPASS
keyAlias=$ALIAS
keyPassword=$STOREPASS
PROPS
printf '%s\n' "$FINGERPRINT" > .github/expected-signer.txt
rm -f .github/expected-signer-ci.txt
chmod 600 "$KS" keystore.properties .github/expected-signer.txt
unset ZOOMJO_STOREPASS STOREPASS STOREPASS2

echo "Private release signing key created. SHA-256 certificate fingerprint: $FINGERPRINT"
echo "Back up $KS securely. Never upload the keystore or keystore.properties to GitHub."
