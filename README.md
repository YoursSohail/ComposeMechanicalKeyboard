# Keyforge — Compose Mechanical Keyboard

A small experimental Android app that renders a realistic 60% mechanical keyboard using **only Jetpack Compose** drawing APIs — Canvas, shapes, gradients, text, and Material 3 controls. There are no image assets in the keyboard UI, and it deliberately does not type into anything.

## What's inside

- Classic ANSI 60% QWERTY layout (61 keys) with every key declared explicitly so no row is skipped
- Keycaps drawn as layered shapes: switch housing, side walls, top face, highlight, and legend
- Press animation: keycaps physically depress and haptic feedback fires on touch
- Multi-touch aware key press handling
- RGB modes:
  - **Static** — one solid color
  - **Rainbow wave** — color sweeps across the board
  - **Breathing** — synchronized brightness pulse
  - **Reactive** — keys light up while pressed, then fade
  - **Ripple** — an expanding wave originates from the tapped key
  - **Off**
- Hue spectrum bar, quick color swatches, brightness slider, and speed slider
- RGB case underglow and LED strip, also drawn on Canvas

## Run

Open the project in Android Studio and run the `app` configuration on a device or emulator.

Or from a terminal with a JDK available:

```bash
./gradlew assembleDebug
```

The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## Structure

- `ui/keyboard/KeyboardSpec.kt` — key layout, RGB modes, settings model
- `ui/keyboard/RgbEngine.kt` — per-key lighting math
- `ui/keyboard/MechanicalKeyboard.kt` — Canvas rendering and pointer handling
- `ui/keyboard/RgbControls.kt` — mode chips, hue bar, sliders, swatches
- `KeyboardLabScreen.kt` — demo screen
