#!/usr/bin/env python3
"""Fast, offline validation for the committed LUMTRIX Android integration assets."""
from __future__ import annotations

import ast
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
REQUIRED = [
    "integration/android/src/main/java/org/lumtrix/profile/theme/LumtrixPalette.java",
    "integration/android/src/main/java/org/lumtrix/profile/theme/LumtrixSystemBars.java",
    "integration/android/src/main/java/org/lumtrix/profile/ui/LumtrixProfilePreviewView.java",
    "integration/android/src/main/java/org/lumtrix/profile/ui/LumtrixProfileStudioActivity.java",
    "integration/android/src/main/java/org/lumtrix/profile/ui/LumtrixGiftGalleryActivity.java",
    "integration/android/src/main/java/org/lumtrix/profile/data/LumtrixTelegramGiftSource.java",
    "integration/android/res/values/lumtrix_colors.xml",
    "integration/android/res/values/lumtrix_styles.xml",
    "integration/android/res/drawable/lumtrix_launcher.xml",
    "scripts/apply-lumtrix-integration.py",
    "scripts/configure-local-api.sh",
    "scripts/build-debug-apk.sh",
    "scripts/get-upstream.sh",
]


def main() -> int:
    missing = [item for item in REQUIRED if not (ROOT / item).is_file()]
    if missing:
        print("Missing integration assets:", *missing, sep="\n- ", file=sys.stderr)
        return 1

    patcher_path = ROOT / "scripts/apply-lumtrix-integration.py"
    ast.parse(patcher_path.read_text(encoding="utf-8"), filename=str(patcher_path))

    xml_files = [
        ROOT / "integration/android/res/values/lumtrix_colors.xml",
        ROOT / "integration/android/res/values/lumtrix_styles.xml",
        ROOT / "integration/android/res/drawable/lumtrix_launcher.xml",
    ]
    for path in xml_files:
        ET.parse(path)

    activity = (ROOT / REQUIRED[3]).read_text(encoding="utf-8")
    gallery = (ROOT / REQUIRED[4]).read_text(encoding="utf-8")
    gift_source = (ROOT / REQUIRED[5]).read_text(encoding="utf-8")
    preview = (ROOT / REQUIRED[2]).read_text(encoding="utf-8")
    upstream = (ROOT / "scripts/get-upstream.sh").read_text(encoding="utf-8")
    patcher = patcher_path.read_text(encoding="utf-8")
    local_api = (ROOT / "scripts/configure-local-api.sh").read_text(encoding="utf-8")
    build = (ROOT / "scripts/build-debug-apk.sh").read_text(encoding="utf-8")

    checks = {
        "Profile Studio is local-only": "does not update Telegram profile fields" in activity,
        "Profile preview component exists": "setProfile" in preview,
        "Telegram saved gifts load through StarsController": "getProfileGiftsList(dialogId)" in gift_source and "giftsList.load()" in gift_source,
        "Gift source exposes Telegram unique serials and model attributes": "gift.num" in gift_source and "starGiftAttributeModel" in gift_source,
        "Gift source filters refunded and unsaved entries": "!saved.refunded && !saved.unsaved" in gift_source,
        "Gift source listens for Telegram gift-list updates": "NotificationCenter.starUserGiftsLoaded" in gift_source,
        "Gift Gallery uses the signed-in Telegram account source": "new LumtrixTelegramGiftSource(this)" in gallery,
        "Gift Gallery supports live text filtering": "addTextChangedListener" in gallery and "visibleGifts" in gallery,
        "Gift Gallery renders responsive two-column rows": "i += 2" in gallery and "new LinearLayout.LayoutParams(0," in gallery,
        "Gift Gallery renders Telegram gift documents": "BackupImageView" in gallery and "record.gift.getDocument()" in gallery,
        "Gift Gallery displays only Telegram-returned serials and models": "record.collectibleNumber" in gallery and "record.modelName" in gallery,
        "Gift Gallery is registered and copied by patcher": "LumtrixGiftGalleryActivity" in patcher and "NFT Gift Gallery Activity registration" in patcher,
        "Telegram gift data bridge is copied by patcher": "LumtrixTelegramGiftSource.java" in patcher,
        "Profile Studio opens Gift Gallery": "LumtrixGiftGalleryActivity.class" in activity,
        "Upstream is pinned": "378037ad3c81fe838d8e16fbf3af0b4b58e9f0df" in upstream,
        "Unique app package is configured": "com.lumtrix.profile" in patcher,
        "Settings menu integration is included": "otherItem.addSubItem(3" in patcher,
        "Settings entry launches the native Studio": "LumtrixProfileStudioActivity.class" in patcher and "startActivity" in patcher,
        "Settings patch preflights Activity and Intent imports": all(token in patcher for token in ("import android.app.Activity;", "import android.content.Intent;", "required Android import is missing")),
        "Patch anchors are checked before changes": "Preflight every upstream edit" in patcher and patcher.index("Preflight every upstream edit") < patcher.index("for source, target in copies"),
        "All asset destinations are checked before copying": "Validate all source assets and destination collisions" in patcher,
        "API credentials are read locally": "read -r -s" in local_api,
        "API hash is not printed": "print(os.environ" not in local_api,
        "Debug build validates Firebase package IDs": "com.lumtrix.profile.beta" in build,
        "Debug build invokes the Telegram app module": ":TMessagesProj_App:assembleAfatDebug" in build,
    }
    failed = [name for name, passed in checks.items() if not passed]
    for name, passed in checks.items():
        print(f"{'PASS' if passed else 'FAIL'} {name}")
    if failed:
        return 1

    print("All LUMTRIX integration asset checks passed.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
