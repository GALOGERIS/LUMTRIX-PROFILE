#!/usr/bin/env python3
"""Apply the LUMTRIX native profile layer to the pinned Telegram Android checkout."""
from __future__ import annotations

import re
import shutil
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
UPSTREAM = ROOT / "upstream" / "Telegram"
PINNED_UPSTREAM = "378037ad3c81fe838d8e16fbf3af0b4b58e9f0df"


def check_replaceable(path: Path, old: str, new: str, description: str) -> None:
    """Validate an insertion/replacement anchor without changing the checkout."""
    if not path.is_file():
        raise SystemExit(f"ERROR: missing expected upstream file: {path}")
    data = path.read_text(encoding="utf-8")
    if new in data:
        return
    if old not in data:
        raise SystemExit(f"ERROR: upstream layout changed; cannot safely apply: {description}")


def replace_once(path: Path, old: str, new: str, description: str) -> None:
    check_replaceable(path, old, new, description)
    data = path.read_text(encoding="utf-8")
    if new in data:
        print(f"Already applied: {description}")
        return
    path.write_text(data.replace(old, new, 1), encoding="utf-8")
    print(f"Applied: {description}")


def main() -> int:
    if not (UPSTREAM / ".git").exists():
        print("ERROR: Telegram source is missing. Run: bash scripts/get-upstream.sh", file=sys.stderr)
        return 2

    import subprocess
    actual = subprocess.check_output(
        ["git", "-C", str(UPSTREAM), "rev-parse", "HEAD"], text=True
    ).strip()
    if actual != PINNED_UPSTREAM:
        print(
            "ERROR: upstream commit does not match the reviewed pin.\n"
            f"Expected: {PINNED_UPSTREAM}\nActual:   {actual}\n"
            "Do not apply blind text patches to a different Telegram revision.",
            file=sys.stderr,
        )
        return 3

    # Preflight every upstream edit before copying or changing any file. This avoids
    # leaving a half-patched checkout when Telegram changes an insertion point.
    manifest = UPSTREAM / "TMessagesProj/src/main/AndroidManifest.xml"
    settings = UPSTREAM / "TMessagesProj/src/main/java/org/telegram/ui/SettingsActivity.java"
    props = UPSTREAM / "gradle.properties"
    build_vars = UPSTREAM / "TMessagesProj/src/main/java/org/telegram/messenger/BuildVars.java"

    activity = '''        <activity
            android:name="org.lumtrix.profile.ui.LumtrixProfileStudioActivity"
            android:exported="false"
            android:label="LUMTRIX PROFILE Studio"
            android:theme="@style/Theme.LumtrixProfile" />
'''
    gallery_activity = '''        <activity
            android:name="org.lumtrix.profile.ui.LumtrixGiftGalleryActivity"
            android:exported="false"
            android:label="LUMTRIX Gift Gallery"
            android:theme="@style/Theme.LumtrixProfile" />
'''
    click_old = '''                } else if (id == 2) {
                    presentSettingFragment(new LogoutActivity());
                }'''
    click_new = '''                } else if (id == 2) {
                    presentSettingFragment(new LogoutActivity());
                } else if (id == 3) {
                    Activity activity = getParentActivity();
                    if (activity != null) {
                        activity.startActivity(new Intent(activity, org.lumtrix.profile.ui.LumtrixProfileStudioActivity.class));
                    }
                }'''
    menu_old = '        otherItem.addSubItem(2, R.drawable.msg_leave, getString(R.string.LogOut));'
    menu_new = menu_old + '\n        otherItem.addSubItem(3, R.drawable.ic_ab_other, "LUMTRIX PROFILE");'

    check_replaceable(manifest, "    </application>", activity + "    </application>", "Profile Studio Activity registration")
    check_replaceable(manifest, "    </application>", gallery_activity + "    </application>", "NFT Gift Gallery Activity registration")
    check_replaceable(settings, click_old, click_new, "Settings overflow action opens Profile Studio")
    settings_imports = settings.read_text(encoding="utf-8")
    for required_import in ("import android.app.Activity;", "import android.content.Intent;"):
        if required_import not in settings_imports:
            raise SystemExit(
                "ERROR: required Android import is missing from SettingsActivity: "
                + required_import
            )
    check_replaceable(settings, menu_old, menu_new, "LUMTRIX PROFILE entry in Settings overflow menu")
    check_replaceable(props, "APP_PACKAGE=org.telegram.messenger", "APP_PACKAGE=com.lumtrix.profile", "Unique LUMTRIX application ID")

    for relative, expected_label in (
        ("TMessagesProj/config/debug/AndroidManifest.xml", '@string/AppNameBeta'),
        ("TMessagesProj/config/release/AndroidManifest.xml", '@string/AppName'),
    ):
        overlay = UPSTREAM / relative
        if not overlay.is_file():
            raise SystemExit(f"ERROR: missing expected upstream file: {overlay}")
        data = overlay.read_text(encoding="utf-8")
        label_ok = f'android:label="LUMTRIX PROFILE"' in data or f'android:label="{expected_label}"' in data
        icon_ok = 'android:icon="@drawable/lumtrix_launcher"' in data or 'android:icon="@mipmap/ic_launcher"' in data
        round_icon_ok = 'android:roundIcon="@drawable/lumtrix_launcher"' in data or 'android:roundIcon="@mipmap/ic_launcher_round"' in data
        if not (label_ok and icon_ok and round_icon_ok):
            raise SystemExit(f"ERROR: unexpected app label/icon fields in {relative}")

    build_data = build_vars.read_text(encoding="utf-8") if build_vars.is_file() else ""
    if not build_data or not (
        "public static int APP_ID = 4;" in build_data
        or "public static int APP_ID = 0;" in build_data
    ):
        raise SystemExit("ERROR: unexpected BuildVars APP_ID field; refusing partial integration.")
    if not re.search(r'public static String APP_HASH = "[^"]*";', build_data):
        raise SystemExit("ERROR: expected BuildVars APP_HASH field was not found.")

    module_java = UPSTREAM / "TMessagesProj" / "src" / "main" / "java"
    module_res = UPSTREAM / "TMessagesProj" / "src" / "main" / "res"
    copies = [
        (
            ROOT / "integration/android/src/main/java/org/lumtrix/profile/theme/LumtrixPalette.java",
            module_java / "org/lumtrix/profile/theme/LumtrixPalette.java",
        ),
        (
            ROOT / "integration/android/src/main/java/org/lumtrix/profile/theme/LumtrixSystemBars.java",
            module_java / "org/lumtrix/profile/theme/LumtrixSystemBars.java",
        ),
        (
            ROOT / "integration/android/src/main/java/org/lumtrix/profile/ui/LumtrixProfilePreviewView.java",
            module_java / "org/lumtrix/profile/ui/LumtrixProfilePreviewView.java",
        ),
        (
            ROOT / "integration/android/src/main/java/org/lumtrix/profile/ui/LumtrixProfileStudioActivity.java",
            module_java / "org/lumtrix/profile/ui/LumtrixProfileStudioActivity.java",
        ),
        (
            ROOT / "integration/android/src/main/java/org/lumtrix/profile/ui/LumtrixGiftGalleryActivity.java",
            module_java / "org/lumtrix/profile/ui/LumtrixGiftGalleryActivity.java",
        ),
        (
            ROOT / "integration/android/src/main/java/org/lumtrix/profile/data/LumtrixTelegramGiftSource.java",
            module_java / "org/lumtrix/profile/data/LumtrixTelegramGiftSource.java",
        ),
        (
            ROOT / "integration/android/res/values/lumtrix_colors.xml",
            module_res / "values/lumtrix_colors.xml",
        ),
        (
            ROOT / "integration/android/res/values/lumtrix_styles.xml",
            module_res / "values/lumtrix_styles.xml",
        ),
        (
            ROOT / "integration/android/res/drawable/lumtrix_launcher.xml",
            module_res / "drawable/lumtrix_launcher.xml",
        ),
    ]
    # Validate all source assets and destination collisions before the first copy.
    for source, target in copies:
        if not source.is_file():
            raise SystemExit(f"ERROR: integration asset is missing: {source}")
        if target.exists() and target.read_bytes() != source.read_bytes():
            raise SystemExit(f"ERROR: refusing to overwrite an existing upstream file: {target}")

    for source, target in copies:
        target.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(source, target)
        print(f"Copied: {target.relative_to(UPSTREAM)}")

    replace_once(manifest, "    </application>", activity + "    </application>", "Profile Studio Activity registration")
    replace_once(manifest, "    </application>", gallery_activity + "    </application>", "NFT Gift Gallery Activity registration")
    replace_once(settings, click_old, click_new, "Settings overflow action opens Profile Studio")
    replace_once(settings, menu_old, menu_new, "LUMTRIX PROFILE entry in Settings overflow menu")
    replace_once(props, "APP_PACKAGE=org.telegram.messenger", "APP_PACKAGE=com.lumtrix.profile", "Unique LUMTRIX application ID")

    for relative in (
        "TMessagesProj/config/debug/AndroidManifest.xml",
        "TMessagesProj/config/release/AndroidManifest.xml",
    ):
        overlay = UPSTREAM / relative
        data = overlay.read_text(encoding="utf-8")
        updated = data.replace('android:label="@string/AppNameBeta"', 'android:label="LUMTRIX PROFILE"')
        updated = updated.replace('android:label="@string/AppName"', 'android:label="LUMTRIX PROFILE"')
        updated = updated.replace('android:icon="@mipmap/ic_launcher"', 'android:icon="@drawable/lumtrix_launcher"')
        updated = updated.replace('android:roundIcon="@mipmap/ic_launcher_round"', 'android:roundIcon="@drawable/lumtrix_launcher"')
        if updated != data:
            overlay.write_text(updated, encoding="utf-8")
            print(f"Applied: app label and icon in {relative}")
        else:
            print(f"Already applied: app label and icon in {relative}")

    replace_once(build_vars, "public static int APP_ID = 4;", "public static int APP_ID = 0;", "Require app-owned Telegram API ID")
    current = build_vars.read_text(encoding="utf-8")
    updated, count = re.subn(
        r'public static String APP_HASH = "[^"]*";',
        'public static String APP_HASH = "";',
        current,
        count=1,
    )
    if count == 1 and updated != current:
        build_vars.write_text(updated, encoding="utf-8")
        print("Applied: require app-owned Telegram API hash")
    elif 'public static String APP_HASH = "";' in current:
        print("Already applied: require app-owned Telegram API hash")
    else:
        raise SystemExit("ERROR: could not safely clear the upstream API hash.")

    print("\nLUMTRIX native integration applied.")
    print("Next: add your own API ID/hash locally, configure Firebase for com.lumtrix.profile,")
    print("then build and test. No APK has been built by this script.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
