#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
UPSTREAM="${ROOT}/upstream/Telegram"
BUILD_VARS="${UPSTREAM}/TMessagesProj/src/main/java/org/telegram/messenger/BuildVars.java"
FIREBASE="${UPSTREAM}/TMessagesProj_App/google-services.json"

if [ ! -x "${UPSTREAM}/gradlew" ] || [ ! -f "${BUILD_VARS}" ]; then
  echo "ERROR: bootstrap and patch the pinned Telegram source first." >&2
  exit 1
fi

: "${LUMTRIX_API_ID:?Missing GitHub secret LUMTRIX_API_ID}"
: "${LUMTRIX_API_HASH:?Missing GitHub secret LUMTRIX_API_HASH}"
: "${FIREBASE_JSON:?Missing GitHub secret FIREBASE_JSON}"
: "${FIREBASE_JSON_BETA:?Missing GitHub secret FIREBASE_JSON_BETA}"

python3 - "${BUILD_VARS}" "${FIREBASE}" <<'PY'
import json
import os
import re
import sys
from pathlib import Path

api_id = os.environ["LUMTRIX_API_ID"].strip()
api_hash = os.environ["LUMTRIX_API_HASH"].strip()
if not api_id.isdigit() or int(api_id) <= 0:
    raise SystemExit("ERROR: LUMTRIX_API_ID must be a positive integer.")
if not api_hash:
    raise SystemExit("ERROR: LUMTRIX_API_HASH is empty.")

build_vars = Path(sys.argv[1])
source = build_vars.read_text(encoding="utf-8")
source, id_count = re.subn(r"public static int APP_ID = [0-9]+;", f"public static int APP_ID = {int(api_id)};", source, count=1)
source, hash_count = re.subn(r'public static String APP_HASH = "[^"]*";', 'public static String APP_HASH = "' + api_hash + '";', source, count=1)
if id_count != 1 or hash_count != 1:
    raise SystemExit("ERROR: unexpected BuildVars layout; credentials were not applied.")
build_vars.write_text(source, encoding="utf-8")

def load_json(name):
    try:
        return json.loads(os.environ[name])
    except json.JSONDecodeError as exc:
        raise SystemExit(f"ERROR: {name} is not valid JSON: {exc}")

config = load_json("FIREBASE_JSON")
beta = load_json("FIREBASE_JSON_BETA")
if config.get("project_info", {}).get("project_id") != beta.get("project_info", {}).get("project_id"):
    raise SystemExit("ERROR: both Firebase JSON files must belong to the same Firebase project.")

clients = config.setdefault("client", [])
existing = {
    c.get("client_info", {}).get("android_client_info", {}).get("package_name")
    for c in clients
}
for client in beta.get("client", []):
    package = client.get("client_info", {}).get("android_client_info", {}).get("package_name")
    if package and package not in existing:
        clients.append(client)
        existing.add(package)

required = {"com.lumtrix.profile", "com.lumtrix.profile.beta"}
missing = sorted(required - existing)
if missing:
    raise SystemExit("ERROR: Firebase JSON files are missing package(s): " + ", ".join(missing))

firebase_path = Path(sys.argv[2])
firebase_path.parent.mkdir(parents=True, exist_ok=True)
firebase_path.write_text(json.dumps(config, indent=2), encoding="utf-8")
PY

cd "${UPSTREAM}"
sed -i '/^android\.defaults\.buildfeatures\.buildconfig=/d' gradle.properties
echo "Building LUMTRIX PROFILE debug APK with repository secrets..."
build_ok=0
for attempt in 1 2 3; do
  echo "Gradle build attempt ${attempt}/3..."
  if ./gradlew --no-daemon --stacktrace --refresh-dependencies :TMessagesProj_App:assembleAfatDebug; then
    build_ok=1
    break
  fi
  if [ "${attempt}" -lt 3 ]; then
    echo "Build failed; waiting 60 seconds before retrying dependency downloads..."
    sleep 60
  fi
done
if [ "${build_ok}" -ne 1 ]; then
  echo "ERROR: debug APK build failed after 3 attempts." >&2
  exit 1
fi
find "${UPSTREAM}/TMessagesProj_App/build/outputs/apk" -type f -name '*.apk' -print
