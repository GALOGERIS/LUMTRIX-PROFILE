# LUMTRIX PROFILE — implementation plan

## Phase 1 — client foundation
- Fork/track upstream Telegram Android source without losing upstream notices.
- Set a distinct package/application ID, app name, icon and API credentials.
- Keep upstream authentication, MTProto, chats, calls, notifications and media behavior intact.
- Establish reproducible debug and release builds.

## Phase 2 — LUMTRIX visual system
- Base: near-black graphite.
- Primary accent: electric violet.
- Secondary accent: deep/cyan blue.
- Cards: subtle gradients, thin borders, controlled glow and consistent spacing.
- Respect Android system bars, accessibility contrast, font scaling and reduced motion.

## Phase 3 — Profile Studio
- Native settings entry: LUMTRIX Profile.
- Preview own profile before applying local presentation settings.
- Background, accent, badge visibility and collection showcase layout.
- Clear label that custom presentation is local to this client.

## Phase 4 — Gift Gallery
- Responsive grid/list of gift collectibles.
- Artwork and optional animation/video preview.
- Metadata fields: collection, model, number, backdrop, symbol, source and verification state.
- States: Verified, Local showcase, Demo.
- Manual entries must never be represented as verified ownership.

## Phase 5 — collectible identity
- Display collectible usernames and +888 phone numbers only when the account/API provides reliable data.
- Link to authoritative source when possible.
- Do not claim that a local profile edit changes the user's Telegram identity.

## Phase 6 — quality and release
- Test login, 2FA, chats, groups, channels, notifications, media upload/download, voice/video calls, battery use and Android versions.
- Test upgrade/install separately from the official client; avoid shared package IDs and signing keys.
- Publish complete corresponding source and license notices with every distributed build.
