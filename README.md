# Meeting Window for Android

An Android port of the iPhone app **Meeting Window**: put your cities side by
side, tap any hour today or later this week, and every city jumps to that
moment. It tells you when a time falls inside everyone's working hours, warns
you before clocks change for daylight saving, and shares the time in every city
with one tap.

Free, no ads, no account, no tracking. The app does not even request the
`INTERNET` permission; the city list and settings live only on the phone.

## Features

- **City cards** with the local time, date, zone abbreviation and the offset
  from your home city ("3 h ahead", "5 h 30 min behind").
- **Hour strips** on every card. Light chips are inside working hours, dark
  chips are outside. Tap any chip in any city and all cities move together.
- **Day picker** for today and the following six days.
- **"Works for everyone"** status line, or the names of the cities that fall
  outside working hours.
- **Daylight-saving warnings** such as "Clocks go back 1 h on Sun, Nov 1" and,
  when a city's offset from home will change, "then 7 h ahead".
- **Share** the selected moment in every city as plain text.
- **Edit mode** to reorder cities, remove them, or pick a new home city.
- **Settings** for working hours and 24-hour time.
- Built-in catalog of about 190 cities; search by city, country or zone.

## Project layout

| Module | What it is |
| --- | --- |
| `core` | Pure Kotlin/JVM. All time-zone math, DST detection, working-hours logic, share text, city catalog and persistence encoding. Fully unit tested. |
| `app` | Android app in Jetpack Compose (Material 3). Thin UI and `SharedPreferences` persistence on top of `core`. |

Requirements: Android Studio Ladybug or newer, JDK 17, Android SDK 35. Minimum
Android version is 8.0 (API 26).

## Build

```bash
./gradlew :core:test            # logic tests, no Android SDK needed
./gradlew :app:assembleDebug    # app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:assembleRelease  # needs a signing config for Play Store upload
```

The GitHub Actions workflow in `.github/workflows/android.yml` runs the tests
and uploads a debug APK on every push.

## Screenshots

Rendered by the Robolectric test in `app/src/test` (run `./gradlew :app:testDebugUnitTest`;
PNGs land in `app/build/screenshots`).

| Main | Edit mode | Add a city | Settings |
| --- | --- | --- | --- |
| ![Main](docs/screenshots/main.png) | ![Edit](docs/screenshots/edit.png) | ![Add city](docs/screenshots/add_city.png) | ![Settings](docs/screenshots/settings.png) |
