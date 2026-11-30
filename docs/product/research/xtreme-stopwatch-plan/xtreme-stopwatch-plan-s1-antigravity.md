---
agent: antigravity
model: Gemini 4 Neon (High)
stage: 1
task_id: xtreme-stopwatch-plan
date: 2026-11-30
baseline_commit: b499b3bb87532c36f97492d81aa8eafeb883f338
independence: confirmed
inputs_consulted:
  - tmp/.multi-agent-convergence-protocol.md
  - AGENTS.md
  - app/build.gradle.kts
  - app/proguard-rules.pro
  - app/src/main/AndroidManifest.xml
  - app/src/main/res/xml/backup_rules.xml
  - app/src/main/res/xml/data_extraction_rules.xml
  - app/src/main/java/com/elroi/lemurloop/LemurLoopApp.kt
  - app/src/main/java/com/elroi/lemurloop/MainActivity.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/AppDatabase.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/Converters.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/dao/TimerDao.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/entity/TimerEntity.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/AppDataRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/TimerDataWiper.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/TimerRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/TimerSettingsDataStore.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/TimerSettingsRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/scheduler/AndroidTimerScheduler.kt
  - app/src/main/java/com/elroi/lemurloop/data/timer/AndroidTimerFinishedNotifier.kt
  - app/src/main/java/com/elroi/lemurloop/data/timer/AndroidTimerSideEffects.kt
  - app/src/main/java/com/elroi/lemurloop/di/AppModule.kt
  - app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsSearch.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerAlarmIntents.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerBootReconciler.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerLayoutRules.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerListController.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerRingPorts.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerRingSession.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerSchedulePlan.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerVoiceCueNotification.kt
  - app/src/main/java/com/elroi/lemurloop/receiver/BootReceiver.kt
  - app/src/main/java/com/elroi/lemurloop/receiver/WakeupCheckReceiver.kt
  - app/src/main/java/com/elroi/lemurloop/service/AlarmService.kt
  - app/src/main/java/com/elroi/lemurloop/service/SleepTrackingService.kt
  - app/src/main/java/com/elroi/lemurloop/service/TimerRingService.kt
  - app/src/main/java/com/elroi/lemurloop/service/TimerVoiceCueService.kt
  - app/src/main/java/com/elroi/lemurloop/ui/MainScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/HomeTab.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/Screen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/home/FeatureUnavailableScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsSearchLabels.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerControls.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerFocusScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerSettingsScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/theme/Type.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/TimerViewModel.kt
  - app/src/test/java/com/elroi/lemurloop/HebrewResourceParityTest.kt
  - app/src/test/java/com/elroi/lemurloop/data/repository/TimerDataWiperTest.kt
  - app/src/test/java/com/elroi/lemurloop/data/repository/TimerRepositoryImplTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/navigation/HomeTabsTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/screen/settings/SettingsSubScreenRoutesTest.kt
  - docs/HEBREW-TRANSLATION-GLOSSARY.md
  - docs/RTL-LOCALIZATION.md
  - docs/agents/ARCHITECTURE.md
  - docs/agents/OPEN-THREADS.md
  - docs/superpowers/specs/2026-11-12-timer-design.md
  - Embedded ARTIFACT DESIGN (2026-11-30-stopwatch-design.md) and ARTIFACT PLAN in task prompt
---

## Recommendation

**Adopt with mandatory amendments** before implementation begins.

The plan's high-level separation (`domain/stopwatch` isolated from `CountdownTimer`, single-row Room persistence, separate DataStore settings, and explicit reboot clear) fits LemurLoop's architecture well. However, executing the plan as written will introduce a **guaranteed Android 15 crash/timeout failure** (`foregroundServiceType="dataSync"` under `targetSdk = 35`), **unwired deep-link and Settings navigation** (`MainActivity`, `MainScreen`, and `SettingsScreen` are omitted from the File Map), **corrupted notification chronometer time on wall-clock shifts**, **concurrent state races between User Interface (UI) and notification actions**, **a broken 1/100 s ticker**, and a **high risk of copying an existing `keepScreenOn` bug from the Timer screens**. None of these require reopening the founder's product locks (though one high-leverage mechanism question on Foreground Service (FGS) type versus notification-only delivery should be decided before Task 3).

---

## Reasoning (Verified Against Baseline Commit `b499b3bb`)

### 1. Critical: `foregroundServiceType="dataSync"` Breaks on Android 15 (`targetSdk = 35`) and Risks Play Rejection

- **Verified codebase state:** [app/build.gradle.kts](../../../../app/build.gradle.kts) sets `compileSdk = 35`, `minSdk = 26`, and `targetSdk = 35` `[verified]`. [AndroidManifest.xml](../../../../app/src/main/AndroidManifest.xml) declares `FOREGROUND_SERVICE_DATA_SYNC` `[verified]`, currently attached only to the unimplemented [SleepTrackingService.kt](../../../../app/src/main/java/com/elroi/lemurloop/service/SleepTrackingService.kt) `[verified]`.
- **Concrete failure 1 (6-hour crash/termination):** On Android 15 (Application Programming Interface (API) level 35), apps targeting `targetSdk = 35` are subject to a hard **6-hour cumulative timeout per 24-hour rolling window** across all `dataSync` FGS instances.
  - *State → outcome:* User starts the stopwatch and leaves it Paused overnight (or runs it past 6 hours) — explicitly required by locked Notification B ("sticky ongoing notification while Running or Paused") → at 6 hours, Android invokes `Service.onTimeout(startId, fgsType)`. Because neither the spec nor the plan handles `onTimeout`, Android throws `RemoteServiceException` (`ForegroundServiceDidNotStopInTimeException`) seconds later and **crashes the app**. Even if `onTimeout` calls `stopSelf()`, the FGS and sticky notification are forcefully killed at 6 hours, and further `dataSync` starts in that 24-hour window fail with `ForegroundServiceStartNotAllowedException`.
- **Concrete failure 2 (Play Store policy block):** Google Play's FGS Permissions policy restricts `dataSync` to actual upload/download/backup synchronization. Deferring Play FGS policy to "Hardening later" puts the version 1 (V1) release at risk of Play review rejection.
- **Concrete failure 3 (Background FGS start crash):** If the service was stopped (timeout, Operating System (OS) kill, or force-stop) and a notification action (`Pause`, `Lap`, `Resume`, `Reset`) or process-start hook tries to call `startForegroundService` from the background on Android 12–15, Android throws `ForegroundServiceStartNotAllowedException` (or `BackgroundServiceStartNotAllowedException` for `PendingIntent.getService`).
- **Mechanism analysis:**
  1. *Keeping Approach 1's dedicated FGS lock:* Switch `StopwatchSessionService` from `dataSync` to `foregroundServiceType="specialUse"` (`FOREGROUND_SERVICE_SPECIAL_USE` plus `<property android:name="android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE" android:value="stopwatch_session" />`). `specialUse` has no 6-hour timeout and matches Android's documented category for persistent user-visible stopwatches/timers.
  2. *Alternative mechanism worth confirming with the founder:* A stopwatch plays no audio, runs no sensors, and needs no background Central Processing Unit (CPU) loop because Android's `NotificationCompat.Builder.setUsesChronometer(true)` ticks inside `SystemUI` while the app process is dead. A `NotificationManager`-posted ongoing notification paired with a `BroadcastReceiver` (using `goAsync()`) for `Pause`/`Lap`/`Resume`/`Reset` actions satisfies every user-visible lock (sticky while Running/Paused, survives process death, clears on Reset/reboot) with zero FGS timeouts, zero background-FGS exceptions, and zero Play FGS declarations.

### 2. High: Notification Semantics Mismatch Android 14+/15 and Break Under Wall-Clock Shifts

- **Concrete failure 1 ("User cannot swipe it away" is false on Android 14+):** The spec states *"Sticky (`ongoing`); user cannot swipe it away; Reset/Idle cancels it."* On Android 14+ (API 34 and 35), `setOngoing(true)` notifications — **including FGS notifications** — are swipe-dismissible by the user on an unlocked device.
  - *State → outcome:* User swipes away the notification while Running or Paused → notification disappears while the FGS/session remains active in the background → shade and in-app state diverge silently, and the manual Quality Assurance (QA) check fails if tested against the literal spec text.
- **Concrete failure 2 (`setUsesChronometer(true)` drifts on wall-clock changes):** The spec guarantees that wall-clock or time-zone changes do not stretch or shrink elapsed time because domain logic uses `SystemClock.elapsedRealtime()`. However, `NotificationCompat.Builder.setUsesChronometer(true)` derives its chronometer base from `.setWhen(...)`, which accepts **wall-clock epoch milliseconds** (`System.currentTimeMillis() - elapsedMillis`), not `elapsedRealtime()`.
  - *State → outcome:* Stopwatch is Running; device wall clock adjusts via Network Time Protocol (NTP) sync, manual edit, or travel (`Intent.ACTION_TIME_SET`) → in-app elapsed time stays exact, **but the shade chronometer jumps forward/backward by the wall-clock delta (or displays negative/wrong time)**.
  - **Verified codebase hook:** [AndroidManifest.xml](../../../../app/src/main/AndroidManifest.xml) (line 100) and [BootReceiver.kt](../../../../app/src/main/java/com/elroi/lemurloop/receiver/BootReceiver.kt) (lines 28–62) already receive `Intent.ACTION_TIME_SET` `[verified]`, yet the plan wires `BootReceiver` only for `ACTION_BOOT_COMPLETED`.
  - *Safe fix:* On `ACTION_TIME_SET`, if the persisted session is Running (and boot-valid), refresh the notification's `when` via `NotificationManager.notify(ID, ...)` **without** calling `startForegroundService` from the background.
- **Concrete failure 3 (No shade feedback on Lap & noisy updates):** Neither spec nor plan specifies `setOnlyAlertOnce(true)` or what text updates when the user taps **Lap** in the shade. Without `setOnlyAlertOnce(true)` and `IMPORTANCE_LOW` (`setSilent(true)`), every Lap/Pause/Resume re-alerts; without updating the notification content text (for example, showing `"Lap 3 · 00:12.45"` or lap count), tapping **Lap** in the shade gives zero visible confirmation.
- **Concrete failure 4 (`POST_NOTIFICATIONS` denial):** [AndroidManifest.xml](../../../../app/src/main/AndroidManifest.xml) declares `POST_NOTIFICATIONS` `[verified]`. On Android 13+, if the user denies notifications, the stopwatch must still function cleanly in-app without crashing when posting or updating notifications.

### 3. High: Unsynchronized Concurrent Writes Between UI and Shade Actions

- **Verified codebase trap:** In [TimerViewModel.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/viewmodel/TimerViewModel.kt) (lines 40–46), `TimerViewModel` constructs its own local `TimerListController` instance `[verified]`.
- **Concrete failure:** Unlike Timer (where only the ring screen/service dismisses), Stopwatch accepts state-mutating commands (`Pause`, `Lap`, `Resume`, `Reset`) from **both** `StopwatchViewModel` and `StopwatchSessionService` notification actions. If each creates its own controller or runs unsynchronized read-modify-write calls against the single Room row:
  - *State → outcome:* User taps `Lap` from the shade while `StopwatchViewModel` processes `Pause` (or rapid double-taps `Lap` while Database (DB) Input/Output (I/O) is in flight) → both read the same `StopwatchSession` row, compute transitions against stale state, and the second upsert silently overwrites the first — **losing a lap, violating the 200-lap cap, or corrupting `accumulatedMillis`**.
- **Required fix:** Bind `StopwatchController` as a `@Singleton` in [AppModule.kt](../../../../app/src/main/java/com/elroi/lemurloop/di/AppModule.kt) and serialize all transitions (`play`, `pause`, `resume`, `lap`, `reset`, `reconcile`, `clear`) behind a single coroutine `Mutex`.

### 4. High: Missing Files & Broken Wiring for Notification Tap, `HomeTabRoute`, and Settings Search

Multiple required host files are missing from the plan's File Map and Tasks:

1. **Notification content tap → Stopwatch tab (`MainActivity.kt` and `MainScreen.kt` omitted):**
   - [MainActivity.kt](../../../../app/src/main/java/com/elroi/lemurloop/MainActivity.kt) (lines 65, 180, 217, 224–238) only recognizes `TimerAlarmIntents.wantsTimerTab(...)` via `openTimerNonce` `[verified]`.
   - [MainScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/MainScreen.kt) (lines 33–70) only has `LaunchedEffect(openTimerNonce, isOnboardingComplete)` navigating to `Screen.Timer.route` `[verified]`.
   - [AndroidManifest.xml](../../../../app/src/main/AndroidManifest.xml) (lines 40–50) declares `MainActivity` with default `standard` launch mode (not `singleTop`) `[verified]`.
   - *State → outcome:* Tapping the sticky stopwatch notification either opens the wrong tab (Alarms on cold start, or whichever tab was open) OR, if `FLAG_ACTIVITY_SINGLE_TOP` is omitted (compare [AndroidTimerScheduler.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/scheduler/AndroidTimerScheduler.kt) line 64 `[verified]`), launches a **duplicate `MainActivity` instance** and replays the 1,500 ms splash delay ([MainActivity.kt](../../../../app/src/main/java/com/elroi/lemurloop/MainActivity.kt) lines 199–202 `[verified]`).
2. **Settings search and Settings screen wiring (`SettingsScreen.kt` omitted):**
   - [SettingsSearchLabels.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsSearchLabels.kt) defines `enum class SettingsSubScreen` (`About`, `Onboarding`, `Logs`, `TimerSettings`) `[verified]`.
   - [SettingsScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsScreen.kt) has `onNavigateToTimerSettings: () -> Unit = {}` (line 101), dispatches `SettingsSubScreen` in a `when` block (lines 307–313), and renders a visible "Timer" row in Help & System (lines 1461–1474) `[verified]`.
   - [LemurLoopNavGraph.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt) (lines 186–195) passes `onNavigateToTimerSettings` into `SettingsScreen` `[verified]`.
   - *State → outcome:* Because `SettingsScreen` defaults navigation callbacks to `{}`, adding `SettingsSubScreen.StopwatchSettings` without updating **both** `SettingsScreen.kt` and `LemurLoopNavGraph.kt` passes [SettingsSubScreenRoutesTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/ui/screen/settings/SettingsSubScreenRoutesTest.kt) `[verified]` while silently doing nothing when a user taps the Stopwatch search result.
3. **`HomeTabRoute` parameter ordering hazard:**
   - [LemurLoopNavGraph.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt) (lines 216–222) keeps `alarmList` as the **last** lambda parameter specifically so a trailing lambda on the Alarms route cannot accidentally bind to another tab `[verified]`.
   - Appending `stopwatch: @Composable () -> Unit = {}` after `alarmList` breaks that documented safety invariant; `stopwatch` must be placed **before** `alarmList`, with all call sites passing named arguments.
   - [HomeTabsTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/ui/navigation/HomeTabsTest.kt) (lines 18–33) must also add `Screen.StopwatchSettings.route` to `otherRoutes` so `showsHomeBar` / `selectedHomeTab` are locked for the new sub-screen `[verified]`.
4. **Scaffold window insets on tab screens:**
   - Both [TimerScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt) (line 63) and [FeatureUnavailableScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/home/FeatureUnavailableScreen.kt) (line 28) set `contentWindowInsets = WindowInsets(0)` with `CenterAlignedTopAppBar` because `MainScreen` consumes the outer `Scaffold` padding (`AGENTS.md` `[verified]`). The plan omits this; forgetting it causes double inset padding on `StopwatchScreen`.

### 5. High: Existing Timer Bugs That the Plan Actively Invites Copying

The plan points implementers to Timer patterns in two places where the checked-in Timer implementation has concrete flaws for Stopwatch:

1. **`keepScreenOn` setting is ignored by Timer screens (verified codebase bug):**
   - [TimerScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt) (line 84) and [TimerFocusScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerFocusScreen.kt) (line 53) call `KeepTimerScreenOn(keepTimerScreenOn(state.timers))`, where `keepTimerScreenOn` in [TimerLayoutRules.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/timer/TimerLayoutRules.kt) (lines 11–13) checks **only** `timers.any { it.phase == TimerPhase.Running }` — neither screen nor [TimerViewModel.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/viewmodel/TimerViewModel.kt) ever reads `TimerSettings.keepScreenOn` `[verified]`.
   - *State → outcome:* If the Stopwatch implementer copies Timer's `KeepTimerScreenOn` wiring, toggling "Keep screen on" OFF in `StopwatchSettingsScreen` has zero effect.
   - *Fix:* `StopwatchViewModel` must combine `StopwatchSettingsRepository.observe()` into `UiState`, pass `shouldKeepStopwatchScreenOn(state.phase, state.keepScreenOn)` (unit-tested pure predicate) to `KeepStopwatchScreenOn(...)`, and ensure `AndroidView(keepScreenOn = true)` is only in composition while `StopwatchScreen` is active.
2. **1/100 s resolution vs. 100 ms / 250 ms tick & background CPU burn:**
   - The locked spec mandates **1/100 s** (10 ms) digits, yet Plan Task 4 specifies *"tick ~100ms while Running (or 250ms if matching timer)."*
   - *State → outcome:* At 100 ms, the hundredths digit looks frozen (e.g., `.04`, `.14`, `.24`); at 250 ms (matching [TimerViewModel.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/viewmodel/TimerViewModel.kt) line 69 `[verified]`, which displays whole seconds), hundredths jump in quarters (`.00`, `.25`, `.50`, `.75`), visibly breaking the 1/100 s spec.
   - Furthermore, [TimerViewModel.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/viewmodel/TimerViewModel.kt) (lines 64–71) runs an unbounded `while (true)` loop in `viewModelScope` even when idle or backgrounded `[verified]`. Doing that at 16–33 ms drains battery whenever the app process is alive.
   - Additionally, [Type.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/theme/Type.kt) uses default proportional `FontFamily.Default` without tabular numerals (`fontFeatureSettings = "tnum"`) `[verified]`, which causes severe horizontal digit jitter at 30–60 frames per second (FPS).
   - *Fix:* Tick **only** in the UI layer when `phase == Running` and lifecycle is `STARTED` (via `LaunchedEffect(state.phase)` + `withFrameMillis` or a `repeatOnLifecycle(Lifecycle.State.STARTED)` loop at ~16–33 ms), apply `fontFeatureSettings = "tnum"` + `Locale.US` formatting + `LayoutDirection.Ltr` (matching `TimerDigits` in [TimerControls.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerControls.kt) lines 34–38 `[verified]`) to **both** the main clock and lap rows, and define the exact display format (`MM:SS.cc` under 1 hour, `H:MM:SS.cc` or `HH:MM:SS.cc` at 1 hour+, never wrapping hours modulo 24).

### 6. High: Process-Death Restore, Auto-Backup Corruption, and `LemurLoopApp` Background Traps

- **Concrete failure 1 (Process-start reconcile in `LemurLoopApp.onCreate()`):** Plan Task 5 says *"Process-start reconcile if boot count mismatches"* without specifying the host component. [LemurLoopApp.kt](../../../../app/src/main/java/com/elroi/lemurloop/LemurLoopApp.kt) (lines 69–74) currently runs no boot reconcilers `[verified]`.
  - *State → outcome:* If process-start reconcile is placed in `LemurLoopApp.onCreate()` and attempts to restart `StopwatchSessionService` for a valid Running/Paused session, any background process wakeup (e.g., `AlarmReceiver`, `BriefingWorker`, `SmsOptInReceiver`) will call `startForegroundService` from the background and **crash with `ForegroundServiceStartNotAllowedException`**.
  - *Fix:* Split reconciliation strictly into: (a) **DB-only boot-mismatch clear** safe from anywhere (`BootReceiver`, `LemurLoopApp.onCreate()`, repository reads) that NEVER starts a service; and (b) **foreground-only service sync** when `MainActivity` / `StopwatchScreen` starts (or when `StopwatchSessionService.onStartCommand` is restarted by Android via `START_STICKY` with `intent == null`, where it must call `startForeground` immediately before reading Room, then either update the notification or `stopSelf()` if Idle/boot-mismatched).
- **Concrete failure 2 (Auto-Backup / soft-reboot negative elapsed time):** [AndroidManifest.xml](../../../../app/src/main/AndroidManifest.xml) sets `android:allowBackup="true"` (line 31), and both [backup_rules.xml](../../../../app/src/main/res/xml/backup_rules.xml) and [data_extraction_rules.xml](../../../../app/src/main/res/xml/data_extraction_rules.xml) include `<include domain="database" path="."/>` `[verified]`.
  - *State → outcome:* Restoring a cloud/device backup onto a new device whose `Settings.Global.BOOT_COUNT` happens to match the old device's count (or a custom Android Read-Only Memory (ROM) image or emulator where `BOOT_COUNT` returns `-1`, or a soft/zygote restart that resets `elapsedRealtime` without incrementing `BOOT_COUNT`) leaves `runStartedElapsedRealtime > nowElapsedRealtime`, producing **negative elapsed time**.
  - *Fix:* Reconcile to Idle whenever **any** of the following holds: `session.bootCount != currentBootCount`, `currentBootCount < 0`, or `(session.phase == Running && (session.runStartedElapsedRealtime == null || nowElapsedRealtime < session.runStartedElapsedRealtime))`. Clamp `elapsedAt` defensively to `>= 0L`.

### 7. Medium-High: Room Migration, Serialization, and Domain Model Gaps

- **No JavaScript Object Notation (JSON) library in app dependencies & Release R8 minification:** [gradle/libs.versions.toml](../../../../gradle/libs.versions.toml) and [app/build.gradle.kts](../../../../app/build.gradle.kts) contain **no** `kotlinx-serialization`, Gson, or Moshi — only Android's `org.json` paired with `testImplementation(libs.jsonOrgJvm)` for Java Virtual Machine (JVM) unit tests `[verified]`. Release builds set `isMinifyEnabled = true` ([app/build.gradle.kts](../../../../app/build.gradle.kts) line 100 `[verified]`) with no reflective serializer rules in [app/proguard-rules.pro](../../../../app/proguard-rules.pro) `[verified]`.
  - *Fix:* Encode laps using either a pure-Kotlin reflection-free delimiter string (`"split:total;..."`, zero dependencies, pure JVM testable) or `org.json.JSONArray` with explicit keys (`"s"`, `"t"`), and gracefully fall back to `emptyList()` on malformed data.
- **Room "register ×3" wording inaccuracy & schema drift hazard:** Grepping `MIGRATION_` across `app/src/` confirms there are **no test helpers listing migrations** `[verified]` — only [AppDatabase.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/local/AppDatabase.kt) (`@Database(entities = [...], version = 28, exportSchema = false)` + `MIGRATION_x_y` vals) and [AppModule.kt](../../../../app/src/main/java/com/elroi/lemurloop/di/AppModule.kt) (`addMigrations(...)`) `[verified]`. The "all three" rule in [ARCHITECTURE.md](../../../agents/ARCHITECTURE.md) (line 27) means the three *steps*: (1) bump version 28→29 and register entity + Data Access Object (DAO) on `AppDatabase`, (2) write `MIGRATION_28_29`, and (3) register `MIGRATION_28_29` in `AppModule.addMigrations(...)` (plus provide `StopwatchDao` in `AppModule`). Because `exportSchema = false` `[verified]`, any Structured Query Language (SQL) type/nullability mismatch in `MIGRATION_28_29` will only fail at runtime on upgrade; the plan must pin exact column types and `NOT NULL` clauses.
- **Unconditional clear vs. user Reset:** User `Reset` is valid only from `Paused`, whereas `BootReceiver` and wipe-all ([AppDataRepositoryImpl.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/repository/AppDataRepositoryImpl.kt) `[verified]`) must unconditionally clear any phase (`Running`, `Paused`, or `Idle`). Expose a distinct `clear()` / `forceReset()` operation so `StopwatchDataWiper` (sibling to [TimerDataWiper.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/repository/TimerDataWiper.kt) `[verified]`) and boot clear do not route through phase-gated `reset()`.
- **Lap model details:** Include 1-based `number: Int` on `StopwatchLap` (for stable `LazyColumn` `key = { it.number }` and unambiguous `#1..#200` labels in newest-first order) and explicitly unit-test **Lap across a Pause/Resume boundary** (`splitMillis = totalMillis - previousLapTotalMillis`, not elapsed since `runStartedElapsedRealtime`).

### 8. Medium: Notification Identifiers (IDs), PendingIntent Request Codes, and Hebrew Right-to-Left (RTL) Details

- **Verified existing notification IDs and channels** (must not collide):
  - Alarm: ID `111`, channels `"alarm_ringing_channel_vibrate"`, `"alarm_ringing_channel_silent"`, request codes `1001`/`1002` ([AlarmService.kt](../../../../app/src/main/java/com/elroi/lemurloop/service/AlarmService.kt) lines 913–917 `[verified]`).
  - Sleep: ID `2`, channel `"sleep_tracking_channel"`, request code `0` ([SleepTrackingService.kt](../../../../app/src/main/java/com/elroi/lemurloop/service/SleepTrackingService.kt) lines 53, 92, 110 `[verified]`).
  - Timer Finished: ID `220`, channel `"timer_finished"` ([TimerRingPorts.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/timer/TimerRingPorts.kt) lines 20–21 `[verified]`).
  - Timer Ring: ID `221`, channel `"timer_ring"`, request codes `2101`/`2102` ([TimerRingSession.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/timer/TimerRingSession.kt) lines 82–83; [TimerRingService.kt](../../../../app/src/main/java/com/elroi/lemurloop/service/TimerRingService.kt) lines 147, 153 `[verified]`).
  - Timer Voice Cue: ID `222`, channel `"timer_voice_cue"` ([TimerVoiceCueNotification.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/timer/TimerVoiceCueNotification.kt) lines 4–5 `[verified]`).
  - *Plan gap:* Assign concrete Stopwatch constants now: `StopwatchNotification.ID = 230`, `CHANNEL_ID = "stopwatch_session"`, request codes `2300` (open tab), `2301` (pause), `2302` (lap), `2303` (resume), `2304` (reset).
- **Hebrew glossary and parity requirements:**
  - [HebrewResourceParityTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/HebrewResourceParityTest.kt) (lines 18–23) requires `values-he/strings.xml` and `values-iw/strings.xml` to be **byte-identical** `[verified]`.
  - [HEBREW-TRANSLATION-GLOSSARY.md](../../../HEBREW-TRANSLATION-GLOSSARY.md) defines Stopwatch (`סטופר`), Pause (`השהה`), Resume/Play (`המשך`), and Reset (`איפוס`), but has **no entries for Lap, Split, Total, or Idle Start** `[verified]`. Specifically, Idle Play in Hebrew should be `התחל` ("Start"), distinct from Paused Resume (`המשך`), and Lap (`הקפה` / `הקפות`), Split (`מקטע`), and Total (`סה"כ`) should be added to the glossary.
  - [RTL-LOCALIZATION.md](../../../RTL-LOCALIZATION.md) `[verified]` should gain a Stopwatch row in its manual RTL verification table (Left-to-Right (LTR) digits for both clock and laps, RTL controls and header).

---

## Actionable Amendments to the Plan (Concrete Replacement Rules)

Apply these exact edits to the implementation plan before starting Task 1:

1. **Global Constraints — replace FGS type and add notification/concurrency rules:**
   - Replace `FGS type: dataSync` with **either** `foregroundServiceType="specialUse"` (`FOREGROUND_SERVICE_SPECIAL_USE` + `PROPERTY_SPECIAL_USE_FGS_SUBTYPE`) **or** notification-only (`NotificationManager` + `BroadcastReceiver` actions) pending Open Question 1.
   - Lock `StopwatchNotification.ID = 230`, `CHANNEL_ID = "stopwatch_session"` (`IMPORTANCE_LOW`, no sound/vibration, `setOnlyAlertOnce(true)`), and PendingIntent request codes `2300..2304`.
   - Remove the claim "user cannot swipe it away" on Android 14+; define explicit swipe-dismiss behavior (leave session running/paused; re-post on next transition or foreground entry).
2. **File Map — add missing files:**
   - Add `MainActivity.kt` and `ui/MainScreen.kt` (generalize tab deep-link nonce/route so `StopwatchIntents` opens `Screen.Stopwatch.route` with `FLAG_ACTIVITY_SINGLE_TOP | FLAG_ACTIVITY_CLEAR_TOP` without replaying splash or spawning duplicate activities).
   - Add `ui/screen/settings/SettingsScreen.kt` (`onNavigateToStopwatchSettings` callback, `SettingsSubScreen.StopwatchSettings` dispatch branch, and optional Help & System row).
   - Add `LemurLoopApp.kt` (DB-only boot-mismatch clear on process start — never calling `startForegroundService`).
   - Add `data/repository/StopwatchDataWiper.kt` + `StopwatchDataWiperTest.kt`, and update `AppDataRepositoryImpl.kt` and `AppModule.kt`.
3. **Task 1 (Domain — Test-Driven Development (TDD)):**
   - Add `number: Int` (1-based) to `StopwatchLap`.
   - Add explicit tests for: (a) Lap across Pause/Resume segments (`splitMillis = totalMillis - prevTotalMillis`), (b) Reset refused while Idle or Running, (c) `shouldReconcileToIdle(session, currentBootCount, nowElapsedRealtime)` covering boot mismatch, `bootCount < 0`, and `nowElapsedRealtime < runStartedElapsedRealtime`, (d) `shouldKeepStopwatchScreenOn(phase, keepScreenOn)`, (e) `formatStopwatch(millis)` (`Locale.US`, 1/100 s, `<1h` and `>=1h` formatting, negative clamp to `00:00.00`).
4. **Task 2 (Persistence + Wipe):**
   - Pin exact SQL in `MIGRATION_28_29` matching `@Entity(tableName = "stopwatch_session")`: `id INTEGER PRIMARY KEY NOT NULL`, `phase TEXT NOT NULL`, `accumulatedMillis INTEGER NOT NULL`, `runStartedElapsedRealtime INTEGER`, `lapsSerialized TEXT NOT NULL`, `bootCount INTEGER NOT NULL`.
   - Use reflection-free lap serialization (pure-Kotlin delimiter format or `org.json.JSONArray` with explicit keys) with corrupt-input fallback to `emptyList()`, unit-tested on JVM.
   - Bind `StopwatchController` as a `@Singleton` in `AppModule` with an internal coroutine `Mutex` serializing all commands, plus an unconditional `clear()` method for `BootReceiver` and `StopwatchDataWiper`.
5. **Task 3 (Session Notification / Service):**
   - Handle `START_STICKY` null-intent restart by calling `startForeground(...)` immediately before DB read, then reconciling and stopping if Idle/stale (if keeping FGS). Implement `onTimeout(...)` defensively and wrap any `startForegroundService` call against `ForegroundServiceStartNotAllowedException`.
   - Route notification action buttons (`Pause`, `Lap`, `Resume`, `Reset`) through `@Singleton StopwatchController`; update notification content text on Lap so shade taps give immediate visual feedback.
   - In `BootReceiver.kt`, handle both `ACTION_BOOT_COMPLETED` (unconditional DB clear + stop service / cancel notification) **and** `ACTION_TIME_SET` (refresh Running notification's wall-clock `when` via `NotificationManager.notify`, never calling `startForegroundService`).
6. **Task 4 (UI + Navigation):**
   - Place `stopwatch: @Composable () -> Unit = {}` **before** `alarmList` in `HomeTabRoute`, keeping `alarmList` last and using named arguments at all call sites.
   - Use `Scaffold(contentWindowInsets = WindowInsets(0), topBar = { CenterAlignedTopAppBar(...) })` on `StopwatchScreen`.
   - Replace the 100 ms / 250 ms ViewModel ticker with a lifecycle-aware, Running-only UI frame ticker (`withFrameMillis` or ~16–33 ms under `Lifecycle.State.STARTED`), and render digits with `fontFeatureSettings = "tnum"` + `LayoutDirection.Ltr`.
   - Wire `StopwatchViewModel` to observe `StopwatchSettingsRepository.observe()` so `keepScreenOn` actually controls `KeepStopwatchScreenOn(shouldKeepStopwatchScreenOn(state.phase, state.keepScreenOn))`.
   - Add `Screen.StopwatchSettings.route` to `HomeTabsTest.otherRoutes` and extend `SettingsSubScreenRoutesTest` for Stopwatch search items.
   - Keep `values-he/strings.xml` and `values-iw/strings.xml` byte-identical; update `HEBREW-TRANSLATION-GLOSSARY.md` and `RTL-LOCALIZATION.md`.
7. **Task 5 (Verify + Device QA):**
   - Add to Manual Device QA: (a) wall-clock change while Running verifies shade chronometer stays aligned with in-app digits, (b) toggling "Keep screen on" OFF lets screen dim while Running on Stopwatch tab, (c) tapping notification from another tab or cold process opens Stopwatch tab without duplicate back-stack activity, (d) verifying behavior when notifications are denied or swiped away on Android 14+/15, (e) verifying >6-hour Paused/Running session does not crash (if using `specialUse` or notification-only).

---

## Risks and Unknowns

- **Risk to our `specialUse` FGS recommendation:** Google Play Console requires a written justification (and sometimes a demo video) when declaring `FOREGROUND_SERVICE_SPECIAL_USE`. While stopwatches/timers are a recognized `specialUse` case, Play review can still push back and ask why a non-FGS notification was not used — which strengthens Option B (notification-only without FGS) if the founder is open to revisiting the FGS implementation detail within Approach 1.
- **Risk of `SystemUI` chronometer drift across OEMs:** Some Original Equipment Manufacturer (OEM) Android skins (notably Samsung One UI — note [OPEN-THREADS.md](../../../agents/OPEN-THREADS.md) mentions a Samsung SM-S928B QA device `[verified]`) throttle or freeze `Notification` chronometers in Doze mode or on Always-On Display, and may impose aggressive background-process kills. Updating `when` on `ACTION_TIME_SET` fixes clock jumps, not OEM Doze rendering quirks.
- **Unknown — Auto-Backup exclusion scope:** Excluding `stopwatch_session` from cloud backup is not possible at the per-table level in `backup_rules.xml` because `alarm_pal_db` holds alarms, timers, and stopwatch together (`[verified]`). The defensive monotonic/boot-count sanity guard handles restored rows safely without needing a separate SQLite file.
- **Unknown — Language switch while sticky notification is active:** If the user switches app language in Settings while the stopwatch is Running/Paused, the existing notification text stays in the prior language until the next transition unless `SettingsViewModel` / language switch triggers a notification refresh `[unverified]`.

---

## What Would Need to Be True for Me to Be Wrong

1. **On the `dataSync` crash:** LemurLoop would have to target `targetSdk <= 34` (false: verified `targetSdk = 35` in [app/build.gradle.kts](../../../../app/build.gradle.kts)), **or** Android 15 would have to exempt `dataSync` from the 6-hour/24-hour FGS limit (false: documented Android 15 platform enforcement), **or** no user would ever leave a Running or Paused stopwatch active for more than 6 hours (directly contradicted by Notification Lock B, which keeps the notification alive while Paused indefinitely).
2. **On missing navigation/settings wiring:** `MainActivity`/`MainScreen` would already have generic tab deep-link routing and `SettingsScreen` would already dispatch `StopwatchSettings` (false: verified in [MainActivity.kt](../../../../app/src/main/java/com/elroi/lemurloop/MainActivity.kt), [MainScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/MainScreen.kt), and [SettingsScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsScreen.kt)).
3. **On the 1/100 s ticker and `keepScreenOn` bug:** A 250 ms ticker would be acceptable for a 1/100 s stopwatch (contradicts the visual meaning of 1/100 s), or Timer's `keepTimerScreenOn` would already respect `TimerSettings.keepScreenOn` (false: verified in [TimerLayoutRules.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/timer/TimerLayoutRules.kt) and [TimerScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt)).

---

## Open Questions for the Human

1. **FGS mechanism under `targetSdk = 35`:** Since `dataSync` hits Android 15's 6-hour FGS timeout and Play policy restrictions, should implementation use:
   - **(a) `foregroundServiceType="specialUse"`** (preserves the Approach 1 dedicated FGS lock, adds `FOREGROUND_SERVICE_SPECIAL_USE` + Play Console FGS declaration), or
   - **(b) Notification-only (`NotificationManager` + `BroadcastReceiver` actions, no FGS)** (delivers identical sticky Running chronometer + Paused frozen notification + action buttons with zero FGS timeouts or Play FGS policy review)?
2. **Stopwatch entry row in main Settings screen:** Should [SettingsScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsScreen.kt) also add a visible "Stopwatch" row under Help & System (matching the existing "Timer" row at lines 1461–1474), or should `StopwatchSettings` be reachable only via the Stopwatch tab gear icon and Settings search?
3. **Elapsed time format:** Should the main clock and lap times display `MM:SS.cc` under 1 hour expanding to `H:MM:SS.cc` at 1 hour+, or fixed `HH:MM:SS.cc` from zero (matching Timer's `00:00:00` layout)?
4. **Android 14+ notification swipe behavior:** On Android 14/15 where users can swipe away ongoing notifications, should swiping away simply hide the notification until the next state change/app open (standard Android 14+ behavior), or should a `deleteIntent` re-post it?
