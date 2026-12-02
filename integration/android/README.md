# LUMTRIX native Android integration layer

This folder contains reusable Android-native implementation assets for Stage 1. It is deliberately isolated from Telegram's application source until the exact upstream revision and module layout are available.

## Contents

- `src/main/java/org/lumtrix/profile/theme/LumtrixPalette.java` — shared color constants.
- `src/main/java/org/lumtrix/profile/theme/LumtrixSystemBars.java` — system status/navigation bar styling for LUMTRIX-owned screens.
- `src/main/java/org/lumtrix/profile/ui/LumtrixProfilePreviewView.java` — native profile preview card for the future Profile Studio screen.
- `res/values/lumtrix_colors.xml` — Android color resources.
- `res/values/lumtrix_styles.xml` — opt-in dark theme.

## Integration rules

1. Merge the Java files into the app module's Java source tree (or adapt the package name if the final application namespace differs).
2. Merge the XML resources into the app module's `src/main/res/values` directory.
3. Apply `Theme.LumtrixProfile` only to LUMTRIX-owned Activities at first. Do not replace Telegram's global theme in this step.
4. Call `LumtrixSystemBars.apply(this)` from a LUMTRIX-owned Activity during its setup.
5. Instantiate `LumtrixProfilePreviewView` inside the future Profile Studio screen and call `setProfile(...)` with explicitly selected preview values. The component is local presentation only; it does not change Telegram account data.
6. Build against the Android SDK and run the real-device checks in `docs/STAGE_1.md`.

These files are integration-ready building blocks, not a claim that Telegram's upstream source has already been imported or that an APK has been built. The package and Activity wiring must be reconciled with the pinned upstream commit before release.
