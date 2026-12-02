#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
DEST="${ROOT}/upstream/Telegram"
URL="https://github.com/DrKLO/Telegram.git"

if ! command -v git >/dev/null 2>&1; then
  echo "ERROR: git is required." >&2
  exit 1
fi

mkdir -p "${ROOT}/upstream"

if [ -d "${DEST}/.git" ]; then
  echo "Updating Telegram Android upstream source..."
  git -C "${DEST}" fetch --depth=1 origin
  git -C "${DEST}" checkout FETCH_HEAD
  git -C "${DEST}" submodule update --init --recursive --depth=1
else
  echo "Cloning Telegram Android source with submodules..."
  git clone --recursive --shallow-submodules --depth=1 "${URL}" "${DEST}"
fi

echo
echo "Upstream source is at: ${DEST}"
echo "Next: follow docs/BUILD.md and apply the LUMTRIX integration patch."
