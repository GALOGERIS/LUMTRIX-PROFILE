# LUMTRIX native Android integration layer

This folder contains the native Android assets used by the Stage 1 integration patch.

## Contents

- `src/main/java/org/lumtrix/profile/theme/LumtrixPalette.java` — shared color constants.
- `src/main/java/org/lumtrix/profile/theme/LumtrixSystemBars.java` — system status/navigation bar styling.
- `src/main/java/org/lumtrix/profile/ui/LumtrixProfilePreviewView.java` — reusable profile preview card.
- `src/main/java/org/lumtrix/profile/ui/LumtrixProfileStudioActivity.java` — native Profile Studio screen with editable local preview fields and private-preference persistence.
- `src/main/java/org/lumtrix/profile/ui/LumtrixGiftGalleryActivity.java` — searchable two-column native NFT Gift Gallery with result count and empty state; demo records only until real Telegram gift objects and media are connected.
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
- The screens do not assert NFT or collectible ownership. Gallery sample records are labelled demo-only and are not linked to Telegram account data.
- The LUMTRIX theme is applied only to the Profile Studio Activity; Telegram's existing global theme is not replaced in Stage 1.

The patcher prepares source integration; an Android SDK/NDK build and real-device tests are still required before an APK can be called ready.
