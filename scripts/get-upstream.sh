#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
DEST="${ROOT}/upstream/Telegram"
URL="https://github.com/TelegramMessenger/Telegram-Android.git"
UPSTREAM_COMMIT="378037ad3c81fe838d8e16fbf3af0b4b58e9f0df"

if ! command -v git >/dev/null 2>&1; then
  echo "ERROR: git is required." >&2
  exit 1
fi

mkdir -p "${ROOT}/upstream"

if [ ! -d "${DEST}/.git" ]; then
  echo "Cloning official Telegram Android source repository (shallow)..."
  git clone --depth=1 --filter=blob:none --no-checkout "${URL}" "${DEST}"
fi

echo "Fetching reviewed upstream revision ${UPSTREAM_COMMIT}..."
git -C "${DEST}" fetch --depth=1 origin "${UPSTREAM_COMMIT}"
git -C "${DEST}" checkout --detach "${UPSTREAM_COMMIT}"

echo "Fetching recursive source submodules..."
git -C "${DEST}" submodule sync --recursive
git -C "${DEST}" submodule update --init --recursive --depth=1

ACTUAL="$(git -C "${DEST}" rev-parse HEAD)"
if [ "${ACTUAL}" != "${UPSTREAM_COMMIT}" ]; then
  echo "ERROR: upstream revision mismatch: ${ACTUAL}" >&2
  exit 1
fi

echo
echo "Official upstream source: ${DEST}"
echo "Pinned commit: ${ACTUAL}"
echo "Next: python3 scripts/apply-lumtrix-integration.py"
