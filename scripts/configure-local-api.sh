#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
BUILD_VARS="${ROOT}/upstream/Telegram/TMessagesProj/src/main/java/org/telegram/messenger/BuildVars.java"

if [ ! -f "${BUILD_VARS}" ]; then
  echo "ERROR: upstream source is missing. Run the upstream and integration scripts first." >&2
  exit 1
fi

if [ -z "${LUMTRIX_API_ID:-}" ]; then
  read -r -p "Your LUMTRIX Telegram API ID: " LUMTRIX_API_ID
fi
if [ -z "${LUMTRIX_API_HASH:-}" ]; then
  read -r -s -p "Your LUMTRIX Telegram API hash: " LUMTRIX_API_HASH
  echo
fi

if ! [[ "${LUMTRIX_API_ID}" =~ ^[1-9][0-9]*$ ]]; then
  echo "ERROR: API ID must be a positive integer." >&2
  exit 1
fi
if ! [[ "${LUMTRIX_API_HASH}" =~ ^[0-9a-fA-F]{32}$ ]]; then
  echo "ERROR: API hash must be 32 hexadecimal characters." >&2
  exit 1
fi

export LUMTRIX_API_ID LUMTRIX_API_HASH
python3 - "${BUILD_VARS}" <<'PY'
import os
import re
import sys
from pathlib import Path

path = Path(sys.argv[1])
source = path.read_text(encoding="utf-8")
source, id_count = re.subn(
    r"public static int APP_ID = [0-9]+;",
    f"public static int APP_ID = {os.environ['LUMTRIX_API_ID']};",
    source,
    count=1,
)
source, hash_count = re.subn(
    r'public static String APP_HASH = "[^"]*";',
    f'public static String APP_HASH = "{os.environ["LUMTRIX_API_HASH"]}";',
    source,
    count=1,
)
if id_count != 1 or hash_count != 1:
    raise SystemExit("ERROR: BuildVars layout did not match; credentials were not written.")
path.write_text(source, encoding="utf-8")
print("Local Telegram API credentials configured in upstream BuildVars.java.")
print("The values were not printed. Keep this upstream checkout private and never commit the file.")
PY
