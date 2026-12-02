# Android source setup and build

## What is in this repository

The repository contains LUMTRIX's native Android theme resources, reusable Java UI components, a Profile Studio Activity and a patcher for the reviewed Telegram Android source revision. It does not contain a compiled APK or a tested login flow.

## 1. Get and patch the pinned Telegram Android source

From a Linux/macOS shell with Git and working network access:

```bash
git clone https://github.com/GALOGERIS/LUMTRIX-PROFILE.git
cd LUMTRIX-PROFILE
bash scripts/get-upstream.sh
python3 scripts/apply-lumtrix-integration.py
```

The bootstrap downloads official Telegram Android source and recursive submodules into `upstream/Telegram`, pinned to:

```text
378037ad3c81fe838d8e16fbf3af0b4b58e9f0df
```

The integration patcher verifies that exact commit before editing anything. It copies LUMTRIX Java/resources, registers Profile Studio, adds a **LUMTRIX PROFILE** action to Telegram Settings, changes the app label/launcher icon and assigns package ID `com.lumtrix.profile`. It also clears the upstream sample API ID/hash.

## 2. Configure your own Telegram API credentials

Obtain your own API ID and hash at https://my.telegram.org, then run:

```bash
bash scripts/configure-local-api.sh
```

Enter the values into the local prompts. The hash is entered without echoing to the terminal. The script writes the credentials only into your local upstream checkout's `BuildVars.java`; it does not print them or commit them to the LUMTRIX repository.

## 3. Build prerequisites

The pinned upstream README specifies Android Studio 2025.1.4, Android SDK 36 and Android NDK 27.2.12479018. Check the upstream README for any changes before building:

https://github.com/TelegramMessenger/Telegram-Android

Open `upstream/Telegram` as a project in Android Studio (open the project; do not use Import). Allow Gradle and native dependencies to sync.

## 4. Required app-owned configuration

Before running or distributing LUMTRIX, configure all of the following locally:

- Your own Telegram `api_id` and `api_hash` for this app.
- Your own Firebase Android app configuration for package `com.lumtrix.profile` (and `com.lumtrix.profile.beta` for the debug variant), placed where the upstream Gradle setup expects it.
- Your own release signing key and protected signing credentials.
- Any app-specific Google Maps, OAuth, or other service configuration for features you enable.

Do not commit API secrets, Firebase private credentials, signing keys, passwords, Telegram login codes, or session data to GitHub. Keep them in local untracked files or protected CI secrets. Never paste them into this chat.

## 5. Build and verify

1. Sync the project in Android Studio.
2. Build the debug variant for device testing.
3. Install on a real Android device.
4. Open Telegram Settings → LUMTRIX PROFILE.
5. Edit the local display name, username label, bio and badge; verify values persist after closing/reopening Profile Studio.
6. Confirm the local-only disclaimer remains visible and no Telegram account profile data is changed.
7. Test login, 2FA, chats, channels, notifications, media, calls and background operation using the checklist in `docs/STAGE_1.md`.

## 6. Important limitations

- Profile styling is local to the LUMTRIX client. It cannot change how the profile appears in official Telegram or other clients.
- Local showcase items must be labelled `Local showcase — not verified ownership`.
- Never display a collectible as verified unless ownership is confirmed against an authoritative Telegram/TON source.
- Telegram source is GPL-2.0-or-later. Preserve notices and publish the corresponding modified source when distributing binaries.

## Current build status

The patcher and native screen code are committed, but this repository has not yet run the upstream clone, Gradle build, APK installation or real-device tests. Do not treat the APK as ready until those steps pass.
