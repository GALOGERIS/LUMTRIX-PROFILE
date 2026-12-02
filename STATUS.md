# Development status

Updated: 2026-12-02

## Completed
- Public LUMTRIX PROFILE repository initialized.
- Product specification, roadmap and neon theme tokens added.
- Telegram upstream bootstrap script added.
- Build requirements and app-owned configuration documented.
- Local build-environment validator added.
- Release and real-device regression checklist added.

## Not completed — release blockers
- Telegram upstream source is not vendored in this repository.
- LUMTRIX changes are not yet integrated into Telegram Android core.
- No APK has been built, installed or tested.
- No app-owned Telegram API, Firebase or release-signing configuration has been supplied.
- This execution environment has Java 21 but no Android SDK, NDK, Gradle installation or Android device; outbound GitHub cloning also failed because DNS resolution is unavailable here.

## What is needed to finish the actual client
1. Download the upstream Telegram Android source with recursive submodules using `bash scripts/get-upstream.sh` in an environment with GitHub access.
2. Open it in the Android Studio / SDK / NDK versions specified by the current upstream README.
3. Apply and review the LUMTRIX integration patch, including the unique app identity and native UI.
4. Configure app-owned API credentials, Firebase and signing locally; do not send secrets in chat or commit them to Git.
5. Build the APK and complete the release checklist on a real Android device.

## Release gate
This repository is a project scaffold, not an installable Telegram client. Do not call it ready until the upstream code is integrated, app-specific configuration is complete, the APK is built, and login, messaging, media, notifications and LUMTRIX features pass device testing.
