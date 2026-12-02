# LUMTRIX PROFILE — 3-stage development plan

The project is delivered in exactly three major stages. Each stage has a concrete acceptance gate; later stages build on the same Android client and repository.

## Stage 1 — Native Telegram client foundation

Goal: establish a separately branded, reproducibly buildable Android client while preserving Telegram's core behavior.

Work packages:
1. Import the complete Telegram Android upstream source, including recursive submodules; record the upstream commit and license notices.
2. Create the LUMTRIX application identity: unique package ID, app label, launcher artwork, deep-link scheme and build variants. Do not impersonate the official Telegram app.
3. Configure app-owned Telegram API values, Firebase configuration and signing outside version control.
4. Integrate the graphite / violet / blue LUMTRIX design tokens and shared native UI components.
5. Add a native LUMTRIX settings destination and baseline profile screen.
6. Build a debug APK and verify install, login, 2FA, chats, groups, channels, notifications, media and calls on a real Android device.

Acceptance gate:
- Source and submodules are present and upstream commit is recorded.
- Debug APK builds successfully and installs under the distinct package ID.
- Login and core Telegram flows pass device tests.
- No secrets or session data are committed.
- GPL notices and source obligations are documented.

Detailed execution checklist: [STAGE_1.md](STAGE_1.md).

## Stage 2 — Profile Studio and collectible gifts

Goal: deliver the LUMTRIX profile customization experience inside the native client.

Work packages:
1. Profile Studio: local profile preview, background, accent, badges and layout controls.
2. Gift Gallery: responsive collection grid/list with real artwork and optional animation/video previews.
3. Gift metadata: collection, model, number, backdrop, symbol, source and verification state.
4. Include collectible identities such as collectible usernames and +888 numbers only when supported by reliable Telegram account/API data.
5. Implement explicit states: Verified ownership, Local showcase — not verified ownership, and Demo item.
6. Add persistence, accessibility, reduced-motion handling and empty/error/loading states.

Acceptance gate:
- Profile settings persist and preview correctly.
- Gift cards render images/animations and metadata without blocking chat navigation.
- No demo/manual entry is shown as verified.
- Local styling is clearly identified as local to LUMTRIX and does not claim to alter other Telegram clients.

## Stage 3 — Hardening, release and maintenance

Goal: make the client reliable, secure and distributable.

Work packages:
1. Regression testing for login, 2FA, chats, groups, channels, notifications, media upload/download, voice/video calls and background behavior.
2. Test supported Android versions, install/upgrade paths, battery use, performance, accessibility and offline/error states.
3. Review permissions, exported components, deep links, storage, network security and secret handling.
4. Configure reproducible release builds and protected signing.
5. Publish the exact corresponding source, upstream notices and GPL materials for every distributed binary.
6. Produce signed release APK and release notes; maintain a documented update process.

Acceptance gate:
- Release build is signed and install/upgrade tested on real devices.
- Critical regression checklist passes.
- No embedded credentials or user session data.
- Corresponding source and license notices are published alongside the release.

## Global product rules

- This is an independent third-party client, not an official Telegram app.
- A local visual customization changes only how LUMTRIX renders a profile.
- Verify ownership against authoritative Telegram/TON data before showing a verified state.
- Never ask users to paste login codes, passwords, session files or private keys into support chats.
- Preserve upstream copyright and license notices. Telegram Android source is GPL-2.0-or-later; comply with source-distribution obligations.
