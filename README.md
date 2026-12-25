# ZenWatchface

A minimal digital watch face for Wear OS: large time, date, day of the week, and a small dot that circles the edge to show the seconds.

<p align="center">
  <img src="docs/screenshots/manrope.png" width="220" alt="Watch face in Manrope with a grey-green seconds dot">
  <img src="docs/screenshots/outfit.png" width="220" alt="Watch face in Outfit with a blue seconds dot">
  <img src="docs/screenshots/urbanist.png" width="220" alt="Watch face in Urbanist with a pink seconds dot">
</p>
<p align="center"><em>Manrope, Outfit and Urbanist</em></p>

## Features

- **Large time** that nearly fills the screen, in 12 or 24-hour format following the watch's setting
- **Date** as `DD/MM` or `MM/DD`, following the watch's language and region
- **Day of the week** in the watch's language
- **Seconds dot** that moves smoothly around the edge once a minute
- **Three fonts:** Manrope (default), Outfit and Urbanist
- **Nine dot colours:** sage (default), white, yellow, orange, red, pink, purple, blue and green
- **Always-on display** with thin digits, dimmed date and day, and no seconds dot
- Settings in English and Dutch

<p align="center">
  <img src="docs/screenshots/always-on.png" width="220" alt="Always-on display with thin digits">
  <img src="docs/screenshots/customise.png" width="220" alt="Choosing the colour of the seconds dot">
</p>
<p align="center"><em>Always-on display, and choosing a dot colour</em></p>

## Requirements

Wear OS 5 (API 34) or later. Tested on a Samsung Galaxy Watch 7 (40 mm) and the Wear OS 6 emulator.

## Build and install

You need Android Studio, or a JDK and the Android SDK.

```bash
./gradlew :watchface:assembleDebug
```

On the watch, turn on **ADB debugging** and **Wireless debugging** in the developer options and choose **Pair new device**. The pairing port and the connection port are different.

```bash
adb pair <watch-ip>:<pairing-port>
adb connect <watch-ip>:<port>
adb install -r watchface/build/outputs/apk/debug/watchface-debug.apk
```

Then long-press the current watch face, add a new one and pick **ZenWatchface**.

## Customise

Long-press the watch face and open the edit screen. Swipe between **Font** and **Seconds dot**, and use the crown or bezel, or swipe, to change the option.

## How it works

The watch face uses the [Watch Face Format](https://developer.android.com/training/wearables/wff): it is described entirely in XML and contains no code. The design is in [`watchface.xml`](watchface/src/main/res/raw/watchface.xml).

## Licence

ZenWatchface is available under the [MIT License](LICENSE).

The bundled fonts are not covered by it. Manrope, Outfit and Urbanist are licensed under the SIL Open Font License 1.1; the licence texts are in [`licenses`](watchface/src/main/assets/licenses) and are included in the app.
