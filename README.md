# Golden Palette

Android app (Kotlin + Jetpack Compose) that turns one colour into a ready-to-use palette and outfit looks.

## Features

- **Design Live** — pick any colour (2D pad, hue slider, or HEX/name input) and get the 4-colour golden-angle palette from the reel rule:
  - **Main** — your base colour
  - **Accent** — hue − 137.5°, brightness 95% (use only on clickable things)
  - **Light** — saturation × 0.382, brightness 81%
  - **Dark** — brightness × 0.382
  - Tap any swatch to copy its HEX. Live mockups preview the palette on Web, Mobile App, Brochure and Flyer layouts.
- **Clothes Live** — scan face/wrist with the camera or pick Warm / Cool / Neutral undertone, browse curated outfits by occasion, preview them on a 3D-style mannequin, swap the bottom, save looks, and see the 61.8% / 23.6% / 14.6% golden-ratio outfit breakdown.

## Install on Android (Termux / phone)

1. Open [Releases](https://github.com/saddaum/goldenpallet-/releases) on your phone.
2. Download the latest `GoldenPalette-*.apk`.
3. Open it and allow "Install unknown apps" for your browser/file manager if asked.

You can also download the debug APK from the **Actions** tab → latest successful **Build APK** run → `GoldenPalette-APK` artifact.

## Build / release

- Every push to `main` builds a debug APK with GitHub Actions.
- To publish a downloadable APK, push a version tag:

```bash
git tag v1.0
git push origin v1.0
```

The workflow builds the APK and creates a GitHub Release with `GoldenPalette-v1.0.apk` attached.

## Project layout

- `app/src/main/java/com/example/goldenpalette/colorlogic.kt` — colour maths, 4-colour rule, swatch cards
- `Designstudioscreen.kt` — colour picker, palette card, live mockups
- `ClothesStudioScreen.kt`, `ClothesData.kt`, `OutfitCanvas3D.kt`, `mannequin/` — outfit studio
- `MainActivity.kt` — theme and bottom tabs
