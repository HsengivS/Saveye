# Quickstart

Get Saveye built, installed, and nudging you within a few minutes.

## Prerequisites

| Requirement | Version |
|---|---|
| Android Studio | Ladybug (2024.2.1) or newer |
| JDK | 17 (bundled with recent Android Studio) |
| Android SDK Platform | API 35 (`compileSdk`/`targetSdk`) |
| Android SDK Build-Tools | matching API 35 |
| Device or emulator | Android 8.0 (API 26) or newer — `minSdk 26` |

You'll also need network access to Google's Maven repo (`dl.google.com`) the first
time you sync, to resolve AGP and Jetpack dependencies.

## Installation

### 1. Clone the repo

```
git clone <repo-url> saveye
cd saveye
```

### 2. Get the Android SDK components

Open Android Studio → **Settings → Languages & Frameworks → Android SDK**, and under
**SDK Platforms** install **Android 15.0 (API 35)**. Under **SDK Tools**, make sure
**Android SDK Build-Tools** and **Android SDK Command-line Tools** are installed.

If you're building from the CLI instead, point `local.properties` at your SDK:

```
echo "sdk.dir=/path/to/Android/sdk" > local.properties
```

(`local.properties` is git-ignored — every developer sets their own path.)

### 3. Open and sync

Open the project root in Android Studio and let it sync, or sync from the CLI:

```
./gradlew help
```

A successful run here confirms Gradle, the Android Gradle Plugin, and all
dependencies resolved correctly.

## Quickstart: build and run

### Build a debug APK

```
./gradlew assembleDebug
```

Output lands at `app/build/outputs/apk/debug/app-debug.apk`.

### Install and launch on a connected device or emulator

```
./gradlew installDebug
adb shell am start -n com.saveye.eyecare/.MainActivity
```

Or just hit **Run ▶** in Android Studio with a device/emulator selected.

## First launch

Saveye needs two permissions before it can nudge you — neither is granted
automatically.

```mermaid
flowchart TD
    A[Launch Saveye] --> B[Open Timer tab]
    B --> C{Usage access granted?}
    C -- No --> D[Tap 'Open settings' on the prompt card]
    D --> E[Grant Saveye usage access in system Settings]
    E --> F[Return to Saveye]
    C -- Yes --> F
    F --> G[Toggle 'Background tracking' on]
    G --> H{Android 13+?}
    H -- Yes --> I[Grant the notification permission prompt]
    H -- No --> J[Tracking active]
    I --> J
```

1. **Usage access** (`PACKAGE_USAGE_STATS`) — this is a special permission Android
   doesn't offer a runtime dialog for. Open the **Timer** tab; if it's not granted
   yet, you'll see a card explaining why, with an **Open settings** button that jumps
   straight to the right system screen. Find Saveye in the list and enable it, then
   return to the app.
2. **Notifications** (Android 13+) — the standard runtime permission prompt appears
   the first time a break nudge is due. Allow it, or nudges won't show.
3. **Toggle tracking on** from the Timer screen. This starts the foreground service
   (you'll see a low-priority "Saveye is tracking screen time" notification) and
   kicks off the background polling loop.

Once tracking is on, use every 20 minutes of continuous screen time as-is, or tune
it:

- **Settings** tab → adjust work interval (5–60 min) and break duration (10–60 sec).
- **History** tab → see each break session and whether it was completed or skipped.
- **Stats** tab → daily screen-time totals and break counts.

For a battery-optimization exemption prompt (recommended so the tracking service
isn't killed by aggressive OEM battery managers), see the note in `README.md` under
Background persistence.

## Running the tests

```
./gradlew test                 # JVM unit tests — mappers, repositories, ViewModels
./gradlew connectedAndroidTest # instrumented tests — needs a device/emulator
```

See `README.md`'s Testing section for what each layer covers.

## Troubleshooting

| Symptom | Likely cause |
|---|---|
| Tracking toggle stays disabled | Usage access not granted yet — recheck via the Timer screen's settings prompt. |
| No nudge notification appears | Notification permission (Android 13+) not granted, or the device's Do Not Disturb blocks alarm-category sounds. |
| Gradle sync fails resolving AGP/Jetpack | No network access to `dl.google.com` — check your network/proxy config. |
| Tracking stops after the app is swiped away | Expected on some OEMs (Xiaomi/MIUI, Oppo, Vivo) unless the app is exempted from battery optimization — see `README.md`. |
