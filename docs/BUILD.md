# Android source setup and build

## What is in this repository now

This repository contains the LUMTRIX product specification, theme tokens and a bootstrap script. It does **not** yet contain the Telegram messaging engine, a compiled APK, or a tested login flow.

## 1. Get the real Telegram Android source

From a Linux/macOS shell with Git:

```bash
git clone https://github.com/GALOGERIS/LUMTRIX-PROFILE.git
cd LUMTRIX-PROFILE
bash scripts/get-upstream.sh
```

The script downloads the upstream Android client and its submodules into `upstream/Telegram`. It does not overwrite your LUMTRIX docs.

## 2. Build prerequisites

The current upstream README specifies Android Studio 2025.1.4, Android SDK 36 and Android NDK 27.2.12479018. It requires cloning with submodules. Verify versions against the upstream README before building:
https://github.com/DrKLO/Telegram

Open the downloaded project in Android Studio (open the project; do not use Import).

## 3. Required app-owned configuration

Before producing a distributable LUMTRIX APK, configure:
- A unique Telegram `api_id` and `api_hash` for this app from https://my.telegram.org
- A distinct Android application ID and app name; do not impersonate the official Telegram app or use its standard logo
- Your own Firebase Android app configuration for push notifications
- Your own release signing key and protected signing credentials
- The correct app-specific BuildVars and package references

Do not commit API secrets, Firebase private credentials, signing keys, passwords, Telegram login codes, or session data to GitHub. Use local untracked files or CI secrets.

## 4. LUMTRIX implementation order

1. Create a maintained upstream fork/branch and record the exact upstream commit.
2. Change application identity, package IDs, display name and launcher assets consistently.
3. Add LUMTRIX theme resources and a native settings entry.
4. Implement Profile Studio with local-only presentation preferences.
5. Implement Gift Gallery with metadata and animation rendering.
6. Add authoritative ownership checks before showing a Verified state.
7. Test login, 2FA, chats, channels, notifications, media and calls on supported Android versions.
8. Build debug APK for device testing, then a signed release APK.

## 5. Important limitations

- Profile styling is local to the LUMTRIX client. It cannot change how the profile appears in official Telegram or other clients.
- Local showcase items must be labelled `Local showcase — not verified ownership`.
- Never display a collectible as verified unless ownership is confirmed against an authoritative Telegram/TON source.
- Telegram source is GPL-2.0. Preserve notices and publish the corresponding modified source when distributing binaries.
