# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

ZenWatchface is a Wear OS watch face written in **Watch Face Format (WFF) version 1**: declarative XML rendered by the system. There is no Kotlin/Java code, and there must be none (`android:hasCode="false"`). The target device is a Galaxy Watch 7 (432x432, round).

## Commands

```bash
./gradlew :watchface:assembleDebug      # watchface/build/outputs/apk/debug/watchface-debug.apk
./gradlew :watchface:assembleRelease    # unsigned; no signing config exists
```

If Gradle complains about Java, point `JAVA_HOME` at Android Studio's bundled `jbr`.

There are no unit tests. **A successful build does not mean the watch face is valid**: Gradle does not check the WFF XML. Validate with Google's tools (download `wff-validator.jar` and `memory-footprint.jar` from the `latest` release of https://github.com/google/watchface, outside the repo):

```bash
java -jar wff-validator.jar 1 watchface/src/main/res/raw/watchface.xml
java -jar memory-footprint.jar --watch-face watchface/build/outputs/apk/debug/watchface-debug.apk \
  --schema-version 1 --ambient-limit-mb 10 --active-limit-mb 100
```

The validator exits 0 even when validation fails, so check its output for `PASSED`. The renderer is more lenient than the validator; a face that looks right on a device can still be invalid.

Install and activate on a device or emulator:

```bash
adb -s <serial> install -r watchface/build/outputs/apk/debug/watchface-debug.apk
adb -s <serial> shell am broadcast -a com.google.android.wearable.app.DEBUG_SURFACE \
  --es operation set-watchface --es watchFaceId nl.zencode.zenwatchface
adb -s <serial> exec-out screencap -p > shot.png    # KEYCODE_SLEEP first, then wait ~5s, for always-on mode
```

## Architecture

Everything is in `watchface/src/main/res/`; `raw/watchface.xml` is the watch face. It uses a 450x450 coordinate space that is scaled to the device.

- **Three parallel font layouts.** `<ListConfiguration id="font">` in the Scene holds one layout (time and always-on time) for each of Manrope, Outfit and Urbanist. The structure is identical, but text size, digit cell positions and vertical offset are tuned per font. A layout change must be made in all three `ListOption`s. The built-in date and weekday have their own font lists, inside their complication slots.
- **Each digit is its own `PartText` cell**, taken from the hour/minute with `subText`. This is deliberate: these fonts have a narrow "1", so a single `TimeText` would shift as the time changes. 12/24-hour mode is handled by `[IS_24_HOUR_MODE]`.
- **Time size is at the limit of the round screen.** The outer digit corners reach a radius of about 209 of 225, and the seconds dot orbits at 210-224. Re-check wide times such as `20:08` when changing sizes.
- **Always-on mode** swaps two groups through `<Variant mode="AMBIENT">` on alpha: `time_*` (regular weight) and `time_ambient_*` (extra-light). The date and weekday are dimmed, and the seconds dot is hidden.
- **Date order** comes from the locale: the expression checks whether `icuBestText("MMdd")` starts with the day, then joins day and month with `/`. The slash is intentional even where the locale uses another separator.
- **Seconds dot** is a `SecondHand` using `drawable-nodpi/second_dot.png`, a tall transparent strip with the dot at the top, rotated around the screen centre. The image is white so that `tintColor` can apply the user's colour.
- **Date and weekday** are complication slots too (ids 4 and 5). Their `<Complication type="EMPTY">` draws the built-in date or weekday, so that is what shows until the user picks something else, and choosing "Empty" brings it back. Keep their default provider `EMPTY`: the system date providers do not give this format. **Never reorder slots, and add new ones after the last**: the system matches saved choices to slots by their order in the file, not by `slotId`, so an update would move them to other slots.
- **Complications**: besides those two there are four `ComplicationSlot`s, empty by default: pills at the top and bottom, circles on both sides of the date (these also support `RANGED_VALUE`). They sit directly in the Scene, the only place the format allows, so they are shared by all fonts and always use Manrope for complication text. There are none beside the weekday because long names need the width. The two pills are identical apart from id, name and position, and so are the two circles: change them together. To test, temporarily set a `DefaultProviderPolicy` such as `WATCH_BATTERY`, preferably under a different `applicationId`: once a slot is filled on a device, it stays filled when the default changes back.

### User settings

A setting spans several files: the declaration in `<UserConfigurations>`, its use in the Scene (a `ListConfiguration` with the same id, or `[CONFIGURATION.<id>.0]` for colours), and labels in both `values/strings.xml` and `values-nl/strings.xml`. Configuration ids used in expressions cannot contain underscores (the validator rejects them), hence `dotColor`.

`<Editable value="true" />` in `xml/watch_face_info.xml` is what makes the Edit button appear on the watch; without it the settings are unreachable.

## Build constraints

- Keep `isMinifyEnabled = true` and `isShrinkResources = false` for both build types. Minify removes generated DEX code; resource shrinking would strip `watchface.xml` and the preview because no code references them, while the build still succeeds.
- `minSdk` is 34 so the face installs on Wear OS 5.
- `drawable/preview.png` is a real rendering shown in the watch face picker. Update it when the default look changes.
- Each bundled font needs its OFL licence in `watchface/src/main/assets/licenses/`, which packages it in the APK as the licence requires.
