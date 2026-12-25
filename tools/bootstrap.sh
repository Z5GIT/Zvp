#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
PIN="01c5c93669977f81b589082f3c48169f2d15662d"
PROJECT="${1:-${ROOT}/work/Aether}"

if [ -e "$PROJECT" ] && [ -n "$(find "$PROJECT" -mindepth 1 -maxdepth 1 -print -quit 2>/dev/null || true)" ]; then
  echo "ERROR: target directory is not empty: $PROJECT" >&2
  echo "Choose a new directory or back up and remove the existing checkout first." >&2
  exit 1
fi
mkdir -p "$(dirname "$PROJECT")"

echo "[1/3] Cloning the pinned Aether source revision..."
git clone --filter=blob:none https://github.com/QW-AI-Code/Aether.git "$PROJECT"
git -C "$PROJECT" checkout --detach "$PIN"
ACTUAL="$(git -C "$PROJECT" rev-parse HEAD)"
if [ "$ACTUAL" != "$PIN" ]; then
  echo "ERROR: upstream revision mismatch: $ACTUAL" >&2
  exit 1
fi

echo "[2/3] Applying ZoomJo UI, package and branding overlay..."
python3 "$ROOT/tools/patch_project.py" "$PROJECT"

echo "[3/3] Bootstrap complete. Upstream commit: $PIN"
echo "Project directory: $PROJECT"
echo "Native engine binaries have NOT been built yet. Use tools/build.sh for a full build."
