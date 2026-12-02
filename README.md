# LUMTRIX PROFILE

Unofficial native Android Telegram client fork project.

> This is an independent third-party client. It is not affiliated with Telegram.
> Telegram Android source is GPL-2.0-or-later; derivative distributions must preserve applicable notices and publish corresponding source.

## Product direction

LUMTRIX PROFILE is a native Android Telegram client with a profile customization and collectible gifts layer. It is not a Mini App or an in-Telegram plugin.

### Planned modules

- **LUMTRIX UI** — dark graphite surfaces, neon violet/blue accents and restrained glow.
- **Profile Studio** — local profile presentation, backgrounds, badges and layout options.
- **Gift Gallery** — collectible gift cards with artwork, model/number metadata and animation support.
- **Collectible identities** — collectible usernames and +888 numbers only where reliable Telegram account/API data makes them available.
- **Ownership status** — verified Telegram/TON ownership is separated from local showcase and demo items.
- **Telegram core** — preserve chats, channels, calls, media, notifications and account security from upstream.

## Three-stage delivery plan

1. **Stage 1 — Native Telegram client foundation:** upstream source and submodules, unique LUMTRIX app identity, native theme/settings, debug build and real-device core-functionality tests.
2. **Stage 2 — Profile Studio and NFT gifts:** profile editor, collectible gallery, artwork/animations, metadata and authoritative ownership states.
3. **Stage 3 — Hardening and release:** security/privacy review, regression and device testing, signed APK, release notes and corresponding source publication.

Detailed plan: [docs/ROADMAP.md](docs/ROADMAP.md). Stage 1 execution checklist: [docs/STAGE_1.md](docs/STAGE_1.md).

## Important boundaries

- A local visual customization changes only how this client renders a profile. It does not modify how the profile appears in official Telegram or other clients.
- A collectible is marked **Verified ownership** only after checking an authoritative Telegram/TON source. Manual/demo entries are labelled **Local showcase — not verified ownership** or **Demo item**.
- Never ask users to paste Telegram login codes, passwords, session files or API secrets into support chats.
- The app must use its own app identity, API credentials, branding and signing key. Do not impersonate the official Telegram app.

## Build baseline

Use the upstream Telegram Android source and follow its current README/build requirements:
https://github.com/DrKLO/Telegram

The upstream source requires recursive submodules and app-specific API/Firebase/signing configuration. Confirm exact Android Studio, SDK and NDK versions against upstream before each build. See [docs/BUILD.md](docs/BUILD.md).

## Current development state

Stage 1 is active. The repository currently contains project documentation, theme tokens, setup/validation scripts and GitHub Actions checks. It is **not yet an installable Telegram client**: upstream Android source has not yet been imported and no APK has been built or device-tested. See [STATUS.md](STATUS.md).

## License

Telegram Android source is published under GNU GPL v2 or later. Preserve all upstream copyright and license notices and comply with the applicable corresponding-source obligations when distributing a derivative.
