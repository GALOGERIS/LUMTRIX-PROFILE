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

## Current implementation

The repository now includes native Android Java and resource assets for the LUMTRIX theme, a local-only Profile Studio screen, and a patch script that connects the screen to Telegram's Settings overflow menu. The upstream bootstrap is pinned to official Telegram Android commit `378037ad3c81fe838d8e16fbf3af0b4b58e9f0df`.

To apply the integration after downloading the source:

```bash
bash scripts/get-upstream.sh
python3 scripts/apply-lumtrix-integration.py
```

The integration patch changes the app package to `com.lumtrix.profile`, app label and launcher icon, adds a Settings menu entry for Profile Studio, and clears the upstream sample API ID/hash so the developer must configure their own credentials.

## Important boundaries

- A local visual customization changes only how this client renders a profile. It does not modify how the profile appears in official Telegram or other clients.
- A collectible is marked **Verified ownership** only after checking an authoritative Telegram/TON source. Manual/demo entries are labelled **Local showcase — not verified ownership** or **Demo item**.
- Never ask users to paste Telegram login codes, passwords, session files or API secrets into support chats.
- The app must use its own app identity, API credentials, branding and signing key. Do not impersonate the official Telegram app.

## Build baseline

The source bootstrap targets the official repository at https://github.com/TelegramMessenger/Telegram-Android and pins the reviewed commit listed above. The upstream README currently specifies Android Studio 2025.1.4, Android SDK 36 and Android NDK 27.2.12479018. Verify exact requirements before building. See [docs/BUILD.md](docs/BUILD.md).

## Honest build status

The native integration layer and patcher are committed, but the upstream source has not yet been downloaded into this execution environment, and no APK has been built, installed or device-tested. App-owned Telegram API credentials, Firebase configuration and signing setup are still required. See [STATUS.md](STATUS.md).

## License

Telegram Android source is published under GNU GPL v2 or later. Preserve all upstream copyright and license notices and comply with the applicable corresponding-source obligations when distributing a derivative.
