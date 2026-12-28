# Golden Palette

Android app (Kotlin + Jetpack Compose) that turns one color into a ready-to-use palette and outfit looks.

## Features

- **Palette** — pick any color (2D pad, hue slider, or hex/name input) and get the 4-color golden-angle palette from the reel rule:
  - **Main** — your base color
  - **Accent** — hue − 137.5°, brightness 95% (use only on clickable things)
  - **Light** — saturation × 0.382, brightness 81%
  - **Dark** — brightness × 0.382
  - Tap any swatch to copy its hex. Live mockups preview the palette on web, mobile app, brochure and flyer layouts.
- **Outfits** — scan face/wrist with the camera or pick Warm / Cool / Neutral undertone, browse curated outfits by occasion, preview them on a mannequin, swap the bottom, save looks, and see the 61.8% / 23.6% / 14.6% golden-ratio outfit breakdown.

## Install on Android (Termux / phone)

1. Open [Releases](https://github.com/saddaum/goldenpallet-/releases) on your phone.
2. Download the latest `GoldenPalette-*.apk`.
3. Open it and allow "Install unknown apps" for your browser/file manager if asked.

You can also download the debug APK from the **Actions** tab → latest successful **Build APK** run → `GoldenPalette-APK` artifact.

## Build / release

- Every push to `main` builds a debug APK with GitHub Actions.
- To publish a downloadable APK, push a version tag:

```bash
git tag v1.1
git push origin v1.1
```

The workflow builds the APK and creates a GitHub Release with `GoldenPalette-v1.1.apk` attached.

## Project layout

- `app/src/main/java/com/example/goldenpalette/Theme.kt` — warm graphite palette, Instrument Sans typography, shared components
- `colorlogic.kt` — color math, 4-color rule, swatch cards
- `Designstudioscreen.kt` — color picker, palette card, live mockups
- `ClothesStudioScreen.kt`, `ClothesData.kt`, `OutfitCanvas3D.kt`, `mannequin/` — outfit studio
- `MainActivity.kt` — app shell and bottom tabs

---

UI pass guided by [unslop](https://github.com/heydamir/unslop) by Damir Sokolovsky (@heydamir), CC BY 4.0.
Typeface: [Instrument Sans](https://fonts.google.com/specimen/Instrument+Sans), SIL Open Font License 1.1.
