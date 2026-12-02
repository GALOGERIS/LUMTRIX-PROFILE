#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
UPSTREAM="${ROOT}/upstream/Telegram"
BUILD_VARS="${UPSTREAM}/TMessagesProj/src/main/java/org/telegram/messenger/BuildVars.java"
# Google Services plugin runs in the app module, so its config must live here.
FIREBASE="${UPSTREAM}/TMessagesProj_App/google-services.json"

if [ ! -x "${UPSTREAM}/gradlew" ] || [ ! -f "${BUILD_VARS}" ]; then
  echo "ERROR: bootstrap and patch the pinned Telegram source first." >&2
  exit 1
fi

# These values are deliberately invalid and are only for compiling/installing
# a UI preview. This APK cannot authenticate to Telegram or receive FCM pushes.
python3 - "${BUILD_VARS}" "${FIREBASE}" <<'PY'
import json
import re
import sys
from pathlib import Path

build_vars = Path(sys.argv[1])
source = build_vars.read_text(encoding="utf-8")
source, id_count = re.subn(r"public static int APP_ID = [0-9]+;", "public static int APP_ID = 1;", source, count=1)
source, hash_count = re.subn(r'public static String APP_HASH = "[^"]*";', 'public static String APP_HASH = "00000000000000000000000000000000";', source, count=1)
if id_count != 1 or hash_count != 1:
    raise SystemExit("ERROR: unexpected BuildVars layout.")
build_vars.write_text(source, encoding="utf-8")

firebase = {
    "project_info": {
        "project_number": "000000000000",
        "project_id": "lumtrix-preview-build",
        "storage_bucket": "lumtrix-preview-build.appspot.com"
    },
    "client": [
        {
            "client_info": {
                "mobilesdk_app_id": "1:000000000000:android:0000000000000000000000",
                "android_client_info": {"package_name": package}
            },
            "api_key": [{"current_key": "AIzaSyDUMMY_LUMTRIX_PREVIEW_KEY_000000000000"}],
            "services": {}
        }
        for package in ("com.lumtrix.profile", "com.lumtrix.profile.beta")
    ],
    "configuration_version": "1"
}
firebase_path = Path(sys.argv[2])
firebase_path.parent.mkdir(parents=True, exist_ok=True)
firebase_path.write_text(json.dumps(firebase, indent=2), encoding="utf-8")
PY

cd "${UPSTREAM}"
# The pinned Telegram source carries a legacy AGP flag removed by Android Gradle Plugin 9.
# It is not needed for this preview build; remove it from the fetched upstream settings.
sed -i '/^android\.defaults\.buildfeatures\.buildconfig=/d' gradle.properties
echo "Building LUMTRIX PROFILE preview APK (invalid placeholder API/Firebase credentials)..."
# Maven Central can temporarily rate-limit clean CI runners (HTTP 429).
# Retry the full dependency resolution with a pause before failing.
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
  echo "ERROR: preview APK build failed after 3 attempts." >&2
  exit 1
fi
find "${UPSTREAM}/TMessagesProj_App/build/outputs/apk" -type f -name '*.apk' -print
