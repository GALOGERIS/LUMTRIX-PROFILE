# LUMTRIX PROFILE — release gate

A release is **not ready** until every required item below is checked on a real Android device.

## Source and identity
- [ ] Record the exact Telegram upstream commit and all submodule commits.
- [ ] Apply and review the LUMTRIX patch on a dedicated branch.
- [ ] Use a distinct application ID, app label and original launcher artwork.
- [ ] Preserve upstream copyright and GPL-2.0-or-later notices.
- [ ] Publish the complete corresponding modified source for every distributed binary.

## App-owned configuration
- [ ] Set the app's own Telegram API ID and API hash locally.
- [ ] Configure the app's own Firebase project and matching Android application ID.
- [ ] Configure a unique release signing key.
- [ ] Keep API credentials, Firebase secrets, signing credentials and user sessions out of Git.
- [ ] Verify notification configuration without logging private tokens or message contents.

## LUMTRIX features
- [ ] Dark graphite theme with violet/blue accents is applied consistently.
- [ ] Profile Studio settings persist after app restart.
- [ ] Profile preview is clearly marked as local presentation.
- [ ] Gift Gallery supports loading, empty, error and offline states.
- [ ] Demo and manually added collectibles are never shown as verified ownership.
- [ ] Verified ownership is shown only after a real authoritative check.
- [ ] Collectible usernames and +888 numbers are displayed only when returned by supported account data.

## Core Telegram regression tests
- [ ] Fresh install and first launch.
- [ ] Login by phone and login-code flow.
- [ ] Two-step verification.
- [ ] Existing account session restore and logout.
- [ ] One-to-one chats and groups.
- [ ] Channels and message search.
- [ ] Photo, video, document and voice-message send/receive.
- [ ] Calls and permission prompts.
- [ ] Push notifications while app is backgrounded and force-stopped.
- [ ] Network loss/recovery and airplane mode.
- [ ] Android 10+ compatibility and current target Android version.
- [ ] Upgrade install over a previous LUMTRIX build.

## Build artifacts
- [ ] Debug APK installs and launches.
- [ ] Release APK is signed with the project's own key.
- [ ] APK signature and package ID are checked.
- [ ] APK SHA-256 is recorded.
- [ ] No test/demo credentials or placeholder ownership data remain.

## Honest release status
A successful Gradle task alone is not a functional test. Do not label the client "ready" until login, messaging, media, notifications and the LUMTRIX screens have been exercised on-device.
