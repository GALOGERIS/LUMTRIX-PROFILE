# LUMTRIX PROFILE

Unofficial Android Telegram client fork project.

> This is an independent third-party client. It is not affiliated with Telegram.
> Telegram Android source is GPL-2.0-or-later; derivative distributions must preserve applicable notices and publish corresponding source.

## Product direction

LUMTRIX PROFILE is a native Android Telegram client with an added profile customization and collectibles layer. It is not a Mini App and does not replace the official Telegram app.

### Planned modules

- **LUMTRIX UI** — dark graphite surfaces, neon violet/blue accents, restrained glow.
- **Profile Studio** — local profile presentation, backgrounds, badges and layout options.
- **Gift Gallery** — collectible gift cards with artwork, model/number metadata and animation support.
- **Collectible identities** — display collectible usernames and +888 numbers where Telegram API/account data makes them available.
- **Ownership status** — distinguish verified Telegram/TON ownership from locally added showcase items. Never label an unverified item as owned.
- **Telegram core** — preserve chats, channels, calls, media, notifications and account security from the upstream client.

## Important boundaries

- A local visual customization changes only how this client renders a profile. It does not modify another user's official Telegram client.
- A collectible gift or username is marked **verified** only after checking an authoritative Telegram/TON source. Manual/demo entries are labelled **Local showcase — not verified ownership**.
- Never ask users to paste Telegram login codes, passwords, session files or API secrets into support chats.
- The app must use its own app identity, API credentials, branding and signing key. Do not impersonate the official Telegram app.

## Build baseline

Use the upstream Telegram Android source and follow its current README/build requirements:
https://github.com/DrKLO/Telegram

The upstream README currently specifies Android Studio, Android SDK/NDK versions, recursive submodules, and app-specific API/Firebase/signing configuration. Confirm the exact requirements against upstream before each build.

## Roadmap

1. Establish upstream-compatible Android build and unique LUMTRIX application identity.
2. Add LUMTRIX theme tokens and settings entry.
3. Add Profile Studio and local preview.
4. Add Gift Gallery with demo/local/verified states.
5. Integrate authoritative collectible metadata where supported.
6. Build, test install/upgrade, notifications, media, calls and account login.

## License

This project is based on Telegram Android source, which Telegram publishes under GNU GPL v2 or later. See upstream license and retain all required copyright and license notices. Any distributed derivative must comply with the applicable GPL source-distribution requirements.
