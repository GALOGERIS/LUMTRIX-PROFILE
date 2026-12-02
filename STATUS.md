# Development status

Updated: 2026-12-02

## Current stage
**Stage 1 — Native Telegram client foundation.**

## Completed in the repository
- Public LUMTRIX PROFILE repository and three-stage delivery plan.
- Stage 1 execution checklist, build guide, release checklist and project validators.
- Official Telegram Android upstream repository identified and pinned to commit `378037ad3c81fe838d8e16fbf3af0b4b58e9f0df`.
- Upstream bootstrap script fetches that exact commit and recursive submodules.
- Native Android theme palette, system-bar helper, color/style resources and original LUMTRIX launcher vector.
- Native Profile Studio Activity and profile preview component. Preview values persist only in app-private preferences; no Telegram account data is modified.
- Native NFT Gift Gallery is now wired to the signed-in Telegram account’s saved Star Gifts list through `LumtrixTelegramGiftSource` / `StarsController`. It supports live search, two-column cards, pagination, Telegram document thumbnails, unique collectible numbers and model attribute names when those fields are returned by Telegram.
- Added `LumtrixTelegramGiftSource`, a read-only adapter to the pinned Telegram `StarsController` saved Star Gifts list. It exposes Telegram-returned titles, unique collectible numbers (`TL_starGiftUnique.num`), model attribute names, pagination state and gift-list update notifications; refunded/unsaved records are filtered.
- Patcher copies the Telegram gift data adapter into the Telegram app module, and the offline validator checks the read-only Telegram saved-gift integration, document rendering path and metadata mapping.
- Automated integration patcher copies native assets, registers the Activity, adds a LUMTRIX PROFILE action to Telegram Settings, changes app label/package ID and clears sample API credentials.
- Patcher now performs a full preflight of every upstream insertion point and all destination-file collisions before its first copy/write, reducing the risk of a partially modified Telegram checkout.
- Patcher preflights the Android `Activity` and `Intent` imports used by the Settings launch action, so it fails early if the upstream import block is incompatible.
- Offline validator now checks that this import preflight remains in place.
- Offline integration validator checks preflight ordering, Settings-to-Profile-Studio launch wiring, and Profile-Studio-to-Gift-Gallery wiring.
- Local-only API configuration helper prompts for the user's own API ID/hash without echoing the hash or sending it to chat.
- Debug APK build helper checks API credentials and Firebase package registrations before invoking the Telegram app Gradle task.
- Offline integration asset validation and CI shell-syntax checks.

## Not completed — Stage 1 blockers
- The pinned upstream source and recursive submodules have not yet been downloaded into this execution environment.
- The integration patch has not yet been executed against a local Telegram checkout.
- No Gradle build or APK build has run.
- No APK has been installed or tested on a real Android device.
- App-owned Telegram API ID/hash, Firebase configuration and release signing setup are still required.
- The current execution environment cannot resolve github.com, so the upstream clone cannot be performed here.

- The visible Gift Gallery is connected to Telegram’s native media loading pipeline; animation playback and visual polish still need real-device verification.
- No verified on-chain ownership integration is implemented.

## Stage 1 next actions
1. Run `bash scripts/get-upstream.sh` in an environment with GitHub access.
2. Run `python3 scripts/apply-lumtrix-integration.py` and inspect the resulting diff.
3. Run `bash scripts/configure-local-api.sh` and add Firebase configuration locally.
4. Run `bash scripts/build-debug-apk.sh` with Android SDK/NDK installed.
5. Install the APK and verify Settings → LUMTRIX PROFILE, local preference persistence, and Telegram core flows on a real device.

## Release gate
The native screen, Settings entry patch, local credential helper and build helper are committed, but the client is not yet a tested installable APK. Stage 1 remains open until the pinned upstream code is patched, the app builds, and core Telegram functionality passes device testing.
