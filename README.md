# Saveye

Offline-first Android app that nudges users to follow the 20-20-20 rule: every 20
minutes of screen time, take a 20-second break and look 20 feet away. No network/API
calls — purely local, backed by Room.

## Stack

- Jetpack Compose (Material 3) UI
- Room for local persistence (sessions, daily stats, settings)
- Kotlin Coroutines/Flow for all async work
- Hilt for DI
- `UsageStatsManager` for screen-time tracking, `WorkManager` for the polling loop
- Notification (`IMPORTANCE_HIGH`, `USAGE_ALARM` audio attributes) for the break nudge

## Building

```
./gradlew assembleDebug
```

Requires the Android SDK (`compileSdk 35`, `minSdk 26`) and network access to Google's
Maven repo (`dl.google.com`) to resolve AGP/Jetpack dependencies. This scaffold was
authored in a sandboxed environment without SDK/network access to `dl.google.com`, so
the Gradle build has **not** been compiled or run here — review before shipping.

## First-run permissions

`PACKAGE_USAGE_STATS` has no runtime dialog; the Timer screen prompts the user to grant
it via `Settings.ACTION_USAGE_ACCESS_SETTINGS` when tracking is off. Notifications
(`POST_NOTIFICATIONS`) use the standard Android 13+ runtime prompt, not yet wired into
the UI in this scaffold — add an `ActivityResultContracts.RequestPermission()` launcher
before shipping.

## Known deviations from the original design doc

- WorkManager's `PeriodicWorkRequest` has a 15-minute minimum interval, too coarse for
  the ~1-minute threshold check described in the plan. `ScreenTimeCheckWorker` instead
  self-reschedules a `OneTimeWorkRequest` chain via `TrackingScheduler` to get ~1-minute
  polling without that floor.
- Gamification/`Achievement` schema and the v2 overlay nudge are intentionally not
  implemented, per the plan's deferred-scope section.
