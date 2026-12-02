#!/usr/bin/env python3
"""Validate the LUMTRIX PROFILE project scaffold without claiming an APK build."""
from __future__ import annotations

import json
import pathlib
import sys

ROOT = pathlib.Path(__file__).resolve().parents[1]
errors: list[str] = []

def require_file(relative: str) -> None:
    if not (ROOT / relative).is_file():
        errors.append(f"Missing required file: {relative}")

for path in (
    "README.md",
    "STATUS.md",
    "docs/ROADMAP.md",
    "docs/BUILD.md",
    "docs/RELEASE_CHECKLIST.md",
    "scripts/get-upstream.sh",
    "scripts/check-build-environment.sh",
    "config/lumtrix-theme.json",
):
    require_file(path)

theme_path = ROOT / "config/lumtrix-theme.json"
if theme_path.exists():
    try:
        document = json.loads(theme_path.read_text(encoding="utf-8"))
        theme = document.get("theme", {})
        aliases = {
            "background": "background",
            "surface": "surface",
            "elevated": "surfaceElevated",
            "violet": "primary",
            "blue": "secondary",
            "text": "text",
            "muted": "muted",
            "border": "border",
        }
        missing = [token for token, key in aliases.items() if not theme.get(key)]
        if missing:
            errors.append("Theme is missing color tokens: " + ", ".join(missing))
        serialized = json.dumps(document).lower()
        for label in ("verified ownership", "local showcase", "demo item"):
            if label not in serialized:
                errors.append(f"Theme is missing ownership state: {label}")
    except (OSError, json.JSONDecodeError) as exc:
        errors.append(f"Invalid theme JSON: {exc}")

if errors:
    print("LUMTRIX PROFILE validation failed:")
    for error in errors:
        print(f" - {error}")
    sys.exit(1)

print("LUMTRIX PROFILE scaffold validation passed.")
print("This checks project files and theme metadata only; it does NOT build or test an Android APK.")
