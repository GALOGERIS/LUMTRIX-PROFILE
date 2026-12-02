# LUMTRIX native Android integration layer

This folder contains the native Android assets used by the Stage 1 integration patch.

## Contents

- `src/main/java/org/lumtrix/profile/theme/LumtrixPalette.java` — shared color constants.
- `src/main/java/org/lumtrix/profile/theme/LumtrixSystemBars.java` — system status/navigation bar styling.
- `src/main/java/org/lumtrix/profile/ui/LumtrixProfilePreviewView.java` — reusable profile preview card.
- `src/main/java/org/lumtrix/profile/ui/LumtrixProfileStudioActivity.java` — native Profile Studio screen with editable local preview fields and private-preference persistence.
- `src/main/java/org/lumtrix/profile/ui/LumtrixGiftGalleryActivity.java` — searchable two-column native NFT Gift Gallery connected to the signed-in Telegram account; renders Telegram-returned gift documents, unique numbers and model names.
- `src/main/java/org/lumtrix/profile/data/LumtrixTelegramGiftSource.java` — read-only adapter for the signed-in account’s saved Star Gifts through Telegram `StarsController` / `getSavedStarGifts`. It exposes server-returned titles, unique collectible numbers and model attribute names; filters refunded/unsaved records and listens for gift-list updates.
- `res/values/lumtrix_colors.xml` and `lumtrix_styles.xml` — Android theme resources.
- `res/drawable/lumtrix_launcher.xml` — original LUMTRIX launcher artwork.

## Apply to upstream

From the repository root, run:

```bash
bash scripts/get-upstream.sh
python3 scripts/apply-lumtrix-integration.py
```

The patcher verifies the pinned upstream commit, copies the native source/resources, registers Profile Studio and Gift Gallery activities, adds a **LUMTRIX PROFILE** action to Telegram Settings' overflow menu, updates the application ID/name/icon, and clears sample API credentials.

## Behavior and safety

- Profile Studio values are stored only in this app's private preferences.
- The screen does not modify the Telegram account's server-side profile.
- The profile preview remains local-only and does not update server-side profile fields.
- The gift data adapter reads the current signed-in account’s saved-gift list. A unique gift number is exposed only for Telegram `TL_starGiftUnique` objects; model names are exposed only when Telegram returns a model attribute.
- The adapter does not prove on-chain ownership and does not mutate gifts. Gift media is requested through Telegram’s native `BackupImageView`/`ImageLocation` pipeline; animation playback and polishing still require device verification.
- The LUMTRIX theme is applied only to the Profile Studio Activity; Telegram's existing global theme is not replaced in Stage 1.

The patcher prepares source integration; an Android SDK/NDK build and real-device tests are still required before an APK can be called ready.
