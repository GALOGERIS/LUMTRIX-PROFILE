# Stage 1 — Native Telegram client foundation

**Status: BLOCKED pending complete upstream source and Android build environment.** This is an execution checklist, not a claim that the APK exists.

## 1. Upstream source intake
- [ ] Fetch Telegram Android source with recursive submodules.
- [ ] Record upstream repository URL, exact commit SHA and retrieval date.
- [ ] Preserve upstream license and copyright files.
- [ ] Inventory Gradle modules, app entry points, package references and build variants.
- [ ] Keep LUMTRIX changes in a clearly identifiable patch/branch.

Command from the repository root:

```bash
bash scripts/get-upstream.sh
```

## 2. Application identity
- [ ] Use application ID `com.lumtrix.profile` (confirm no collision before release).
- [ ] Set app label to `LUMTRIX PROFILE`.
- [ ] Create original launcher icon and in-app branding; do not use Telegram's official logo as the LUMTRIX identity.
- [ ] Review deep links, authorities, providers, permissions and exported components for package-ID collisions.
- [ ] Keep debug and release application IDs/signing configurations deliberate and documented.

## 3. Private app configuration
- [ ] Create app-owned Telegram API credentials through Telegram's developer portal.
- [ ] Create the app's own Firebase Android configuration if push delivery requires it.
- [ ] Create a dedicated release signing key and backup it securely.
- [ ] Configure values locally or as protected CI secrets.
- [ ] Confirm secret files are ignored by Git; never commit credentials, signing keys or session data.

## 4. Native LUMTRIX foundation
- [ ] Add theme resources based on `config/lumtrix-theme.json`.
- [ ] Add shared colors, typography, spacing, surfaces and accessible contrast.
- [ ] Add native LUMTRIX settings entry.
- [ ] Add baseline profile screen with local-only presentation notice.
- [ ] Preserve Telegram navigation and core screens until each replacement is tested.

## 5. Build and device verification
- [ ] Run `bash scripts/check-build-environment.sh`.
- [ ] Build debug variant using upstream-supported Gradle tasks.
- [ ] Install on a real Android device.
- [ ] Test login, 2FA, chats, groups, channels, notifications, media upload/download and calls.
- [ ] Record device model, Android version, build variant, commit SHA and test results.
- [ ] Fix critical regressions before Stage 1 is accepted.

## Definition of done
Stage 1 is complete only when the actual Telegram upstream source is integrated, the unique LUMTRIX app builds and installs, core Telegram functionality passes real-device tests, and source/license obligations are preserved. A documentation-only repository or static UI preview does not satisfy this gate.
