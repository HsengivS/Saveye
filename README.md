# Saveye

Offline-first Android app that nudges users to follow the 20-20-20 rule: every 20
minutes of screen time, take a 20-second break and look 20 feet away. No network/API
calls — purely local, backed by Room.

New here? See [`quickstart.md`](quickstart.md) for installation and first-run steps.

## Stack

- Jetpack Compose (Material 3) UI
- Room for local persistence (sessions, daily stats, settings)
- Kotlin Coroutines/Flow for all async work
- Hilt for DI
- `UsageStatsManager` for screen-time tracking, `WorkManager` for the polling loop
- Notification (`IMPORTANCE_HIGH`, `USAGE_ALARM` audio attributes) for the break nudge

## Architecture

Clean-architecture layering: Compose screens talk only to Hilt `ViewModel`s, which
depend on domain repository *interfaces*; Room-backed implementations and the
`UsageStatsManager`/`WorkManager`/notification stack live behind those interfaces.

```mermaid
graph TD
    subgraph UI["UI layer (Jetpack Compose)"]
        TimerScreen --> TimerViewModel
        HistoryScreen --> HistoryViewModel
        StatsScreen --> StatsViewModel
        SettingsScreen --> SettingsViewModel
    end

    subgraph Domain["Domain layer"]
        EBRepo[EyeBreakRepository]
        DSRepo[DailyStatsRepository]
        USRepo[UserSettingsRepository]
    end

    subgraph Data["Data layer"]
        EBRepoImpl[EyeBreakRepositoryImpl] --> EBDao[EyeBreakSessionDao]
        DSRepoImpl[DailyStatsRepositoryImpl] --> DSDao[DailyStatsDao]
        USRepoImpl[UserSettingsRepositoryImpl] --> USDao[UserSettingsDao]
        EBDao --> RoomDb[(Room saveye.db)]
        DSDao --> RoomDb
        USDao --> RoomDb
    end

    subgraph Service["Service layer"]
        ForegroundSvc[TrackingForegroundService] --> Scheduler[TrackingScheduler]
        Scheduler --> Worker[ScreenTimeCheckWorker]
        Worker --> Tracker[ScreenTimeTracker]
        Tracker --> UsageStats[(Android UsageStatsManager)]
        Worker --> Notifier[NudgeNotifier]
        BootReceiver --> ForegroundSvc
    end

    TimerViewModel --> USRepo
    TimerViewModel --> ForegroundSvc
    HistoryViewModel --> EBRepo
    StatsViewModel --> DSRepo
    SettingsViewModel --> USRepo

    EBRepo -.implemented by.-> EBRepoImpl
    DSRepo -.implemented by.-> DSRepoImpl
    USRepo -.implemented by.-> USRepoImpl

    Worker --> USRepo
    Worker --> DSRepo
```

## Data model

Three independent Room tables — no foreign keys between them. `UserSettings` is a
singleton row (`id` pinned to `0`).

```mermaid
classDiagram
    class EyeBreakSessionEntity {
        +Long id
        +Long startTime
        +Long endTime
        +Int intervalMinutes
        +Int breakSeconds
        +Boolean completed
        +Boolean skipped
    }
    class DailyStatsEntity {
        +String date
        +Int totalScreenMinutes
        +Int breaksCompleted
        +Int breaksSkipped
        +Int streakCount
    }
    class UserSettingsEntity {
        +Int id
        +Int workIntervalMinutes
        +Int breakDurationSeconds
        +String notificationStyle
        +Boolean trackingEnabled
    }
```

## Screen-time nudge flow

`WorkManager`'s `PeriodicWorkRequest` has a 15-minute floor, too coarse for the plan's
~1-minute threshold check — so `ScreenTimeCheckWorker` self-reschedules a
`OneTimeWorkRequest` chain instead of using a true periodic request.

```mermaid
sequenceDiagram
    actor User
    participant Timer as TimerScreen
    participant VM as TimerViewModel
    participant Svc as TrackingForegroundService
    participant Sched as TrackingScheduler
    participant Worker as ScreenTimeCheckWorker
    participant UsageStats as UsageStatsManager
    participant Notif as NudgeNotifier

    User->>Timer: Toggle tracking on
    Timer->>VM: setTrackingEnabled(true)
    VM->>Svc: startForegroundService()
    Svc->>Sched: start()
    Sched->>Worker: enqueue OneTimeWorkRequest (delay 0)
    loop every ~1 minute while tracking is enabled
        Worker->>UsageStats: queryEvents(cycleStart, now)
        UsageStats-->>Worker: foreground / background events
        Worker->>Worker: accumulate foreground time
        alt foreground time >= work interval
            Worker->>Notif: notifyBreakDue(breakSeconds)
            Notif-->>User: Heads-up notification + alarm sound
            Worker->>Worker: reset cycle start
        end
        Worker->>Sched: scheduleNextCheck()
    end
```

## Tracking lifecycle

```mermaid
stateDiagram-v2
    [*] --> TrackingOff
    TrackingOff --> TrackingOn: user enables toggle (usage access granted)
    TrackingOn --> TrackingOff: user disables toggle
    TrackingOn --> TrackingOn: WorkManager check every ~1 min
    TrackingOn --> NudgeShown: foreground time >= work interval
    NudgeShown --> TrackingOn: cycle reset
```

## Background persistence / boot flow

```mermaid
flowchart TD
    A[Device boots] --> B[BOOT_COMPLETED broadcast]
    B --> C[BootReceiver.onReceive]
    C --> D{trackingEnabled in UserSettings?}
    D -- No --> E[Do nothing]
    D -- Yes --> F[startForegroundService TrackingForegroundService]
    F --> G[Service calls TrackingScheduler.start]
    G --> H[WorkManager chain resumes polling]
```

`TrackingForegroundService` returns `START_STICKY` so the OS attempts a restart after
the process is killed, but the actual screen-time data comes from `UsageStatsManager`
(OS-owned), so tracking survives even on OEMs that refuse to restart the service.

## Navigation

Bottom nav lets the user jump directly between any of the four screens.

```mermaid
graph TD
    Timer((Timer))
    History((History))
    Stats((Stats))
    Settings((Settings))
    Timer --- History
    Timer --- Stats
    Timer --- Settings
    History --- Stats
    History --- Settings
    Stats --- Settings
```

## Building

```
./gradlew assembleDebug
```

Requires the Android SDK (`compileSdk 35`, `minSdk 26`) and network access to Google's
Maven repo (`dl.google.com`) to resolve AGP/Jetpack dependencies. This scaffold was
authored in a sandboxed environment without SDK/network access to `dl.google.com`, so
the Gradle build has **not** been compiled or run here — review before shipping.

## Testing

```
./gradlew test                # JVM unit tests
./gradlew connectedAndroidTest # instrumented tests, needs a device/emulator
```

| Layer | Coverage | Why |
|---|---|---|
| `ForegroundTimeCalculator` | Unit (`test/`) | Pure event-accumulation logic extracted out of `ScreenTimeTracker` specifically so the continuous-foreground-window algorithm (single/ongoing/consecutive/multiple windows, orphan background events) is testable without instrumentation. |
| `Mappers` (entity ⇄ domain) | Unit (`test/`) | Round-trip conversions, plus the `NotificationStyle` fallback when a stored string doesn't match the enum. |
| Repository impls (`EyeBreak`/`DailyStats`/`UserSettings`) | Unit (`test/`, MockK) | DAO calls happen with the right arguments, "no existing row yet" creates a fresh one, `copy()`-based updates preserve untouched fields. |
| `HistoryViewModel` / `StatsViewModel` / `SettingsViewModel` | Unit (`test/`, MockK + Turbine) | `StateFlow` exposure from a mocked repository `Flow`, and that setting updates persist via `copy()` without clobbering other fields. |
| `AppDatabase` DAOs | Instrumented (`androidTest/`, in-memory Room) | Insert/query round trips for all three tables against a real (in-memory) SQLite engine. |
| `ScreenTimeCheckWorker` | Instrumented (`androidTest/`, `work-testing`) | `doWork()` returns success and skips the stats write when tracking is off, and when tracking is on but `PACKAGE_USAGE_STATS` isn't granted (the default state for an instrumented test process, matching a fresh install). The worker is built directly with fake repositories via a custom `WorkerFactory` — its constructor is public regardless of the `@HiltWorker` annotation, so no Hilt component or real database is needed. |

**Not covered, deliberately:** `TimerViewModel` and the notification/permission
wrappers (`NudgeNotifier`, `UsageStatsPermission`) call straight through to Android
framework statics (`ContextCompat`, `AppOpsManager`, `NotificationManager`) that aren't
meaningfully unit-testable without Robolectric; exercise these via the instrumented
suite or manual device testing instead.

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
