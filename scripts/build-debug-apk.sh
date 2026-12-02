#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
UPSTREAM="${ROOT}/upstream/Telegram"
BUILD_VARS="${UPSTREAM}/TMessagesProj/src/main/java/org/telegram/messenger/BuildVars.java"
FIREBASE="${UPSTREAM}/TMessagesProj/google-services.json"

if [ ! -x "${UPSTREAM}/gradlew" ]; then
  echo "ERROR: Telegram upstream is missing. Run scripts/get-upstream.sh first." >&2
  exit 1
fi
if [ ! -f "${BUILD_VARS}" ]; then
  echo "ERROR: LUMTRIX integration is missing. Run scripts/apply-lumtrix-integration.py first." >&2
  exit 1
fi
if [ ! -f "${FIREBASE}" ]; then
  echo "ERROR: add your own Firebase google-services.json to upstream/Telegram/TMessagesProj/." >&2
  exit 1
fi

python3 - "${BUILD_VARS}" "${FIREBASE}" <<'PY'
import json
import re
import sys
from pathlib import Path

build_vars = Path(sys.argv[1]).read_text(encoding="utf-8")
api_id = re.search(r"public static int APP_ID = ([0-9]+);", build_vars)
api_hash = re.search(r'public static String APP_HASH = "([^"]*)";', build_vars)
if not api_id or int(api_id.group(1)) <= 0 or not api_hash or not api_hash.group(1):
    raise SystemExit("ERROR: configure your own Telegram API credentials with scripts/configure-local-api.sh")

config = json.loads(Path(sys.argv[2]).read_text(encoding="utf-8"))
packages = {
    client.get("client_info", {}).get("android_client_info", {}).get("package_name")
    for client in config.get("client", [])
}
required = {"com.lumtrix.profile", "com.lumtrix.profile.beta"}
missing = sorted(required - packages)
if missing:
    raise SystemExit("ERROR: Firebase config is missing Android package(s): " + ", ".join(missing))
PY

cd "${UPSTREAM}"
echo "Building LUMTRIX PROFILE debug APK (afatDebug)..."
./gradlew --no-daemon :TMessagesProj_App:assembleAfatDebug

echo
find "${UPSTREAM}/TMessagesProj_App/build/outputs/apk" -type f -name '*.apk' -print
echo "Build command finished. Install the generated APK and run the Stage 1 device checklist."
