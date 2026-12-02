#!/usr/bin/env python3
"""Apply the LUMTRIX native profile layer to the pinned Telegram Android checkout."""
from __future__ import annotations

import shutil
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
UPSTREAM = ROOT / "upstream" / "Telegram"
PINNED_UPSTREAM = "378037ad3c81fe838d8e16fbf3af0b4b58e9f0df"


def replace_once(path: Path, old: str, new: str, description: str) -> None:
    if not path.is_file():
        raise SystemExit(f"ERROR: missing expected upstream file: {path}")
    data = path.read_text(encoding="utf-8")
    if new in data:
        print(f"Already applied: {description}")
        return
    if old not in data:
        raise SystemExit(f"ERROR: upstream layout changed; cannot safely apply: {description}")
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
    for source, target in copies:
        if not source.is_file():
            raise SystemExit(f"ERROR: integration asset is missing: {source}")
        target.parent.mkdir(parents=True, exist_ok=True)
        if target.exists() and target.read_bytes() != source.read_bytes():
            raise SystemExit(f"ERROR: refusing to overwrite an existing upstream file: {target}")
        shutil.copy2(source, target)
        print(f"Copied: {target.relative_to(UPSTREAM)}")

    manifest = UPSTREAM / "TMessagesProj/src/main/AndroidManifest.xml"
    activity = '''        <activity
            android:name="org.lumtrix.profile.ui.LumtrixProfileStudioActivity"
            android:exported="false"
            android:label="LUMTRIX PROFILE Studio"
            android:theme="@style/Theme.LumtrixProfile" />
'''
    replace_once(manifest, "    </application>", activity + "    </application>", "Profile Studio Activity registration")

    settings = UPSTREAM / "TMessagesProj/src/main/java/org/telegram/ui/SettingsActivity.java"
    replace_once(
        settings,
        '                } else if (id == 2) {\n                    presentSettingFragment(new LogoutActivity());\n                }',
        '                } else if (id == 2) {\n                    presentSettingFragment(new LogoutActivity());\n                } else if (id == 3) {\n                    Activity activity = getParentActivity();\n                    if (activity != null) {\n                        activity.startActivity(new Intent(activity, org.lumtrix.profile.ui.LumtrixProfileStudioActivity.class));\n                    }\n                }',
        "Settings overflow action opens Profile Studio",
    )
    replace_once(
        settings,
        '        otherItem.addSubItem(2, R.drawable.msg_leave, getString(R.string.LogOut));',
        '        otherItem.addSubItem(2, R.drawable.msg_leave, getString(R.string.LogOut));\n        otherItem.addSubItem(3, R.drawable.ic_ab_other, "LUMTRIX PROFILE");',
        "LUMTRIX PROFILE entry in Settings overflow menu",
    )

    props = UPSTREAM / "gradle.properties"
    replace_once(
        props,
        "APP_PACKAGE=org.telegram.messenger",
        "APP_PACKAGE=com.lumtrix.profile",
        "Unique LUMTRIX application ID",
    )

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
        if updated == data and 'android:label="LUMTRIX PROFILE"' in data and 'android:icon="@drawable/lumtrix_launcher"' in data:
            print(f"Already applied: app label and icon in {relative}")
        elif updated != data:
            overlay.write_text(updated, encoding="utf-8")
            print(f"Applied: app label and original icon in {relative}")
        else:
            raise SystemExit(f"ERROR: expected label/icon fields not found in {relative}")

    build_vars = UPSTREAM / "TMessagesProj/src/main/java/org/telegram/messenger/BuildVars.java"
    replace_once(build_vars, "public static int APP_ID = 4;", "public static int APP_ID = 0;", "Require app-owned Telegram API ID")
    import re
    current = build_vars.read_text(encoding="utf-8")
    updated, count = re.subn(
        r'public static String APP_HASH = "[^"]*";',
        'public static String APP_HASH = "";',
        current,
        count=1,
    )
    if count != 1:
        if 'public static String APP_HASH = "";' not in current:
            raise SystemExit("ERROR: could not safely clear the upstream API hash.")
    elif updated != current:
        build_vars.write_text(updated, encoding="utf-8")
        print("Applied: require app-owned Telegram API hash")

    print("\nLUMTRIX native integration applied.")
    print("Next: add your own API ID/hash locally, configure Firebase for com.lumtrix.profile,")
    print("then build and test. No APK has been built by this script.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
