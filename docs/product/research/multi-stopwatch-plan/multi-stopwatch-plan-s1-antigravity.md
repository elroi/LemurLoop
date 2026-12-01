---
agent: antigravity
model: Gemini 4 Neon (High)
stage: 1
task_id: multi-stopwatch-plan
date: 2026-12-01
baseline_commit: 20ee94b7d5f1afc7d9725365e8e9d61fbb4833a1
independence: confirmed
inputs_consulted:
  - tmp/.multi-agent-convergence-protocol.md
  - AGENTS.md
  - docs/agents/ARCHITECTURE.md
  - docs/superpowers/specs/2026-11-30-stopwatch-design.md
  - docs/HEBREW-TRANSLATION-GLOSSARY.md
  - docs/RTL-LOCALIZATION.md
  - app/build.gradle.kts
  - gradle/libs.versions.toml
  - app/src/main/AndroidManifest.xml
  - app/src/main/java/com/elroi/lemurloop/MainActivity.kt
  - app/src/main/java/com/elroi/lemurloop/di/AppModule.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/AppDatabase.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/dao/StopwatchSessionDao.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/entity/StopwatchSessionEntity.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/dao/TimerDao.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/entity/TimerEntity.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/AppDataRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchBootClearStoreImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchDataWiper.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchSettingsDataStore.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchSettingsRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/TimerRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/stopwatch/AndroidStopwatchSessionShade.kt
  - app/src/main/java/com/elroi/lemurloop/data/stopwatch/StopwatchNotificationHelper.kt
  - app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsSearch.kt
  - app/src/main/java/com/elroi/lemurloop/domain/repository/StopwatchRepository.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchBootClearCoordinator.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchBootClearGate.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchController.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchFormatter.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchIntents.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchLapCodec.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchLayoutRules.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchModels.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchNotification.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchSessionShade.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchSettings.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchTransitions.kt
  - app/src/main/java/com/elroi/lemurloop/receiver/BootReceiver.kt
  - app/src/main/java/com/elroi/lemurloop/receiver/StopwatchActionReceiver.kt
  - app/src/main/java/com/elroi/lemurloop/service/StopwatchSessionService.kt
  - app/src/main/java/com/elroi/lemurloop/ui/MainScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/HomeTab.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/Screen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchSettingsScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerControls.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerFocusScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/StopwatchSettingsViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/StopwatchViewModel.kt
  - app/src/main/res/values/strings.xml
  - app/src/test/java/com/elroi/lemurloop/HebrewResourceParityTest.kt
  - app/src/test/java/com/elroi/lemurloop/data/local/entity/StopwatchSessionEntityMappingTest.kt
  - app/src/test/java/com/elroi/lemurloop/data/repository/StopwatchDataWiperTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchBootClearCoordinatorTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchBootClearGateTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchControllerTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchIntentsTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchLayoutRulesTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchNotificationIdTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchTransitionsTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/navigation/HomeTabsTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/screen/settings/SettingsSubScreenRoutesTest.kt
---

# Multi-stopwatch list implementation plan — Stage 1 review

## Recommendation

**Adopt with amendments.** The plan's core architecture — multi-row Room `stopwatch_session` table, identifier-scoped `StopwatchController`, pure `StopwatchShadePolicy`, shared notification identifier (ID) `223`, and home list tab plus detail route — is the right direction and stays faithful to the locked product decisions. However, the plan cannot be executed safely as written: verified against baseline commit `20ee94b7d5f1afc7d9725365e8e9d61fbb4833a1`, it contains **3 critical defects** (silent row duplication and label loss in `StopwatchTransitions`, Android 12–15 Foreground Service (FGS) lifecycle crashes and notification races, and an underspecified multi-running chronometer/upgrade-action contract) and **6 high/medium gaps** (invalid `ALTER TABLE` migration option with zero Java Virtual Machine (JVM) Structured Query Language (SQL) coverage, broken always-at-least-one-row invariant after Wipe All Data, a notification deep link that restores the Detail screen instead of the list tab, unguarded per-keystroke rename-to-shade updates, destructive reboot deletion of named stopwatches, and an under-scoped test/Pull Request (PR) plan). Apply the concrete replacement rules below before writing Task 0's design specification or starting implementation.

## Summary of verified findings

Each finding is numbered as Finding 1 (F1) through Finding 9 (F9) below.

| ID | Severity | Area | Concrete failure (state or input -> wrong outcome) |
|---|---|---|---|
| F1 | Critical | Domain transitions | Plan says `StopwatchTransitions` stays unchanged -> `play()` from Idle, `reset()`, `reconcile()`, and `toDomain()` wipe `id`/`label`/`sortOrder`, inserting duplicate unnamed rows on Play/Reset and stranding original rows. |
| F2 | Critical | FGS & shade lifecycle | `StopwatchSessionService` uses `START_STICKY`, bypasses controller `Mutex`/reconcile, calls `stopSelf()` without `startForeground()`, triggers `startForegroundService()` from background `TIME_SET`, and races `stopService()` against `postPaused()` on notification ID `223` -> crashes (`ForegroundServiceDidNotStartInTimeException`, `ForegroundServiceStartNotAllowedException`), background FGS revival, or vanished Paused shade. |
| F3 | Critical | Shade policy & upgrade | Android notifications support one chronometer timestamp (`setWhen`), yet the plan omits how 2+ Running or 1 Running + 1 Paused render; `ShadeView` omits phase/lap-cap fields; leftover Version 1 (V1) notifications lack `stopwatchId` extra -> misleading/frozen shade or dead notification buttons after upgrade to Version 2 (V2). |
| F4 | High | Room migration 29->30 | SQLite `ALTER TABLE` cannot add `AUTOINCREMENT`; repo has `exportSchema = false` and no `room-testing`/Robolectric -> following the `ALTER` path breaks ID monotonicity, and Task 1's "migration unit test" cannot execute SQL, leaving upgrade crashes undetected until device install. |
| F5 | High | Always >=1 row invariant | `clearForWipe()` leaves 0 rows while a live `StopwatchViewModel` stays mounted (no re-`init`); non-transactional `delete`+`insert` emits transient `[]`; Detail screen lacks auto-pop on delete -> blank Stopwatch tab or stranded Detail screen. |
| F6 | High | Controller & reboot semantics | Task 1 omits `getAll()` and `create()` ID return; mutating one row while another has invalid monotonic `runStarted` feeds invalid state to `shade.sync()`; `forceClear()` on reboot deletes all user-created named stopwatches instead of resetting elapsed state. |
| F7 | High | Navigation & Detail User Interface (UI) | `MainScreen.kt` navigates to `Screen.Stopwatch` with `restoreState = true` -> notification tap while `StopwatchDetail` is on back stack restores Detail instead of the list tab. Detail also misses `softRestore()` after process death, keep-screen-on, frame tick, `NavType.LongType`, `WindowInsets(0)`, and commit-based rename. |
| F8 | Medium | Performance, User Experience (UX) & Hebrew | Reading `nowElapsed` above `LazyColumn` recomposes all cards at 60 hertz (Hz); inline Lap on list cards has no visible feedback; Add appends off-screen without scroll; pure-domain shade copy breaks Hebrew plurals and Right-to-Left (RTL) / Left-to-Right (LTR) numeral isolation. |
| F9 | Medium | Phasing, File Map & Continuous Integration (CI) | PR 1/PR 2 split forces throwaway adapters across 6 callers; Task 8 runs `--tests "*Stopwatch*"`, skipping `HebrewResourceParityTest` and `HomeTabsTest`; File Map omits 7 files that must change. |

## Reasoning and verified findings

### F1 (Critical): `StopwatchTransitions` cannot stay "unchanged" — it silently corrupts row identity and duplicates rows

- **Plan claim:** Architecture states *"pure per-session `StopwatchTransitions` unchanged"*.
- **Code verification `[verified]`:**
  - In [StopwatchTransitions.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchTransitions.kt#L28-L35), `play()` on `StopwatchPhase.Idle` constructs a brand-new `StopwatchSession(phase = Running, accumulatedMillis = 0L, runStartedElapsedRealtime = nowElapsedRealtime, laps = emptyList())` instead of calling `session.copy(...)`.
  - In [StopwatchTransitions.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchTransitions.kt#L78-L85), both `reset(session)` and `forceClear(session)` return `StopwatchSession.idle()` instead of `session.copy(...)`. `reconcile(session, now)` ([StopwatchTransitions.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchTransitions.kt#L19-L24)) delegates to `forceClear(session)`.
  - In [StopwatchSessionEntity.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/local/entity/StopwatchSessionEntity.kt#L18-L21), `toDomain()` returns `StopwatchSession.idle()` when `phase` fails to parse, dropping `id`, `label`, and `sortOrder`.
  - In [StopwatchSessionDao.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/local/dao/StopwatchSessionDao.kt#L18-L19), `upsert` uses `@Insert(onConflict = OnConflictStrategy.REPLACE)`.
- **Concrete failure:** If `StopwatchSession` adds `id: Long = 0L`, `label: String? = null`, `sortOrder: Int = 0` so `StopwatchTransitions` compiles unchanged:
  1. User creates stopwatch #2 (`id = 2, label = "Pasta", sortOrder = 1, phase = Idle`) and taps **Play**. `StopwatchTransitions.play()` returns `id = 0, label = null, sortOrder = 0`. Room's `@PrimaryKey(autoGenerate = true)` treats `id = 0` as a new insert (`id = 3`). Result: `"Pasta"` remains stuck Idle, and a duplicate unnamed Running row (`id = 3`) appears at the top of the list.
  2. User pauses `"Pasta"` (`id = 2`) and taps **Reset**. `StopwatchTransitions.reset()` returns `id = 0, label = null, sortOrder = 0`. Result: `"Pasta"` remains Paused forever, and another duplicate Idle row (`id = 4`) is inserted.
  3. On `reconcile()` with `runStartedElapsedRealtime > now`, `forceClear(session)` drops `id = 2` and inserts a phantom Idle row while leaving the corrupt Running row in Room.
- **Concrete replacement rule:** Add [StopwatchTransitions.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchTransitions.kt) to Task 1/Task 2. Update `play()` (Idle branch), `reset()`, and `reconcile()` to use `session.copy(phase = ..., accumulatedMillis = 0L, runStartedElapsedRealtime = ..., laps = emptyList())` so `id`, `label`, and `sortOrder` are unconditionally preserved. Update `StopwatchSessionEntity.toDomain()` fallback to preserve `id`, `label`, and `sortOrder`. Lock all transitions with tests in [StopwatchTransitionsTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchTransitionsTest.kt) and [StopwatchSessionEntityMappingTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/data/local/entity/StopwatchSessionEntityMappingTest.kt).

### F2 (Critical): Four Android FGS and notification-223 lifecycle defects in `StopwatchSessionService`, `AndroidStopwatchSessionShade`, and `BootReceiver`

The plan adds `StopwatchShadePolicy` and updates `StopwatchSessionShade.sync(sessions)`, but leaves the existing V1 service/shade/receiver plumbing unexamined. Four concrete runtime failures exist on Android 12–15 (`targetSdk = 35` `[verified]` in [app/build.gradle.kts](../../../../app/build.gradle.kts#L59)):

1. **`START_STICKY` contradicts the "never revive shade in background" / Soft restore lock `[verified]`:**
   - [StopwatchSessionService.kt](../../../../app/src/main/java/com/elroi/lemurloop/service/StopwatchSessionService.kt#L60) returns `START_STICKY`.
   - **Concrete failure:** After low-memory process kill while any stopwatch is Running, Android re-creates `StopwatchSessionService` in the background with `intent = null`, either reviving the shade in the background (violating the process-death restore gate (Gate 2) Soft restore lock and the plan's Reliability lock) or failing FGS start restrictions on Android 12+.
   - **Replacement rule:** Return `START_NOT_STICKY`. Process-death restoration belongs exclusively to `controller.softRestore()` when the UI opens.

2. **`startForegroundService()` -> `stopSelf()` without `startForeground()` crashes on fast state flips `[verified]`:**
   - [AndroidStopwatchSessionShade.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/stopwatch/AndroidStopwatchSessionShade.kt#L22) calls `StopwatchSessionService.start(context)` (`startForegroundService`).
   - [StopwatchSessionService.kt](../../../../app/src/main/java/com/elroi/lemurloop/service/StopwatchSessionService.kt#L33-L37) reads Room via `runBlocking` on the main thread (bypassing `StopwatchController`'s `Mutex` and `StopwatchTransitions.reconcile()`), and if no Running row is found, calls `stopSelf()` **without calling `startForeground()`**.
   - **Concrete failure:** User taps Play on Watch A, then quickly pauses, resets, or deletes Watch A before `onStartCommand()` runs (or `BOOT_COMPLETED` clears the database in that window) -> `onStartCommand()` sees 0 Running rows -> calls `stopSelf()` without `startForeground()` -> Android 12+ throws fatal `ForegroundServiceDidNotStartInTimeException`.
   - **Replacement rule:** Whenever `StopwatchSessionService.onStartCommand()` is invoked on Application Programming Interface (API) 26+, if the policy evaluates to non-Foreground, immediately call `ServiceCompat.startForeground(...)` with a minimal silent placeholder notification on channel `stopwatch_session` followed by `ServiceCompat.stopForeground(this, STOP_FOREGROUND_REMOVE)` and `stopSelf()` (or when transitioning to Paused, `STOP_FOREGROUND_DETACH` + `postPaused`). Also evaluate reconciled sessions through the shared `StopwatchShadePolicy` (not raw `repository.get()`).

3. **Background `TIME_SET` calls `startForegroundService()`, violating Soft restore and crashing on Android 12+ `[verified]`:**
   - [BootReceiver.kt](../../../../app/src/main/java/com/elroi/lemurloop/receiver/BootReceiver.kt#L98-L105) handles `TIME_SET` by calling `controller.refreshRunningNotificationWhen()`.
   - [StopwatchController.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchController.kt#L61-L66) calls `shade.sync(...)` whenever Room has a `Running` row, and `AndroidStopwatchSessionShade.sync()` unconditionally calls `StopwatchSessionService.start()` (`startForegroundService()`).
   - **Concrete failure:** User has a Running stopwatch -> user force-stops app (or Operating System (OS) kills process; Room still holds `Running` for Soft restore) -> wall clock adjusts (`TIME_SET`) while app is in background -> `BootReceiver` runs `refreshRunningNotificationWhen()` -> `startForegroundService()` from an unexempted background broadcast throws `ForegroundServiceStartNotAllowedException` (or if temporarily exempt, revives the shade in the background against Soft restore). Even when the FGS *is* already running, calling `startForegroundService()` just to update notification copy/chronometer is unnecessary and fragile compared to `NotificationManagerCompat.notify(223, ...)`.
   - **Replacement rule:** Track active FGS state in-process (e.g., `@Volatile var isForegroundActive` on `StopwatchSessionService`), and expose a dedicated `shade.refreshChronometerIfActive(sessions)` (or have `AndroidStopwatchSessionShade` update via `NotificationManagerCompat.notify(223, ...)` when the service is already active, and no-op in `refreshRunningNotificationWhen()` when `isForegroundActive == false`). Wrap `startForegroundService()` calls in `try/catch (ForegroundServiceStartNotAllowedException)` on API 31+ so degraded cases never crash.

4. **Running -> Paused transition races `stopService()` against `postPaused()` on the same notification ID `223` `[verified]`:**
   - [AndroidStopwatchSessionShade.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/stopwatch/AndroidStopwatchSessionShade.kt#L24-L31) calls `StopwatchSessionService.stop(context)` (asynchronous binder Inter-Process Communication (IPC)) immediately followed by `StopwatchNotificationHelper.postPaused(context, ...)` using the exact same `StopwatchNotification.ID` (`223`).
   - [StopwatchSessionService.kt](../../../../app/src/main/java/com/elroi/lemurloop/service/StopwatchSessionService.kt) has no `onDestroy()` and never calls `STOP_FOREGROUND_DETACH`.
   - **Concrete failure:** User pauses the last Running stopwatch (or pauses 1 of 1) -> `postPaused()` posts notification `223` synchronously -> milliseconds later `StopwatchSessionService` processes `stopService()` and tears down its foreground notification `223`, silently wiping out the Paused ongoing notification.
   - **Replacement rule:** Send an explicit stop-to-paused action to `StopwatchSessionService` (when active) that calls `ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_DETACH)`, posts the Paused notification on ID `223`, and calls `stopSelf()`, OR call `stopForeground(STOP_FOREGROUND_DETACH)` in `onDestroy()` before the Paused notification is posted, while `stopAndCancel()` explicitly cancels ID `223`.

### F3 (Critical): Multi-stopwatch shade rendering contradiction, incomplete `StopwatchShadePolicy` output, and V1-to-V2 upgrade `PendingIntent` hazard

- **Code verification `[verified]`:**
  - [StopwatchNotificationHelper.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/stopwatch/StopwatchNotificationHelper.kt#L57-L76) uses Android's single `setUsesChronometer(true)` + `setWhen(System.currentTimeMillis() - elapsed)` for Running, and omits the Lap action when `session.laps.size >= StopwatchLimits.MAX_LAPS` (`200`).
  - [StopwatchNotificationHelper.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/stopwatch/StopwatchNotificationHelper.kt#L142-L150) creates action `PendingIntent`s with fixed request codes `2231`–`2234` and no `stopwatchId` extra in V1.
  - [StopwatchActionReceiver.kt](../../../../app/src/main/java/com/elroi/lemurloop/receiver/StopwatchActionReceiver.kt#L19-L34) dispatches `ACTION_PAUSE`, `ACTION_RESUME`, `ACTION_LAP`, `ACTION_RESET` with no ID argument today.
- **Concrete failures:**
  1. **Chronometer contradiction for >=2 Running (and 1 Running + 1 Paused):** Android `NotificationCompat.Builder` supports at most **one** live chronometer (`setUsesChronometer(true)`). Task 3 says *"Notification copy: labeled or elapsed-only; truncate summary when many"* without specifying chronometer behavior. If an implementer prints formatted elapsed strings for 2 Running watches, those numbers immediately freeze and go stale in the shade (unless polled every second, which Android throttles and drains battery). If an implementer turns on `setUsesChronometer(true)` for 2 Running watches, the single ticking timer contradicts the multi-watch summary. And for **1 Running + 1 Paused**, there are 2 non-idle watches (so actions MUST be omitted per lock), leaving ambiguous whether the single Running watch gets a live chronometer or static count copy.
  2. **Under-specified `ShadeView` contract:** Task 3 defines `ShadeView` as `modes Foreground | PausedOngoing | Cancelled, summary lines, actionTargetId: Long?`. Without also outputting `actionTargetPhase: StopwatchPhase?`, `canLap: Boolean`, `chronometerBaseElapsedMillis: Long?`, and structured summary items (rather than pre-formatted English strings), `StopwatchNotificationHelper` must re-implement business rules (phase-to-action mapping, 200-lap cap suppression, chronometer eligibility) outside the pure policy — or silently drop the V1 200-lap-cap notification rule.
  3. **V1-to-V2 upgrade stale notification button:** A user on V1 has a Paused notification in the shade (`PendingIntent` lacks `EXTRA_STOPWATCH_ID`). App updates to V2; Room migrates row `id = 1`. User taps **Resume** or **Reset** on the leftover V1 notification before opening the app -> `intent.getLongExtra(EXTRA_STOPWATCH_ID, -1L)` returns `-1L` -> `StopwatchActionReceiver` silently ignores it, leaving a dead V1 notification stuck in the shade.
- **Concrete replacement rule:**
  - Define `StopwatchShadeView` as pure structured data (no localized prose in `domain`):
    - `mode: ShadeMode` (`Foreground`, `PausedOngoing`, `Cancelled`)
    - `singleActionTarget: ShadeActionTarget?` (`id: Long`, `phase: StopwatchPhase`, `canLap: Boolean`) — non-null if and only if `nonIdle.size == 1`
    - `chronometerElapsedMillis: Long?` — non-null **only** when `running.size == 1` (works cleanly for both 1 Running alone and 1 Running + N Paused; when `running.size >= 2`, `chronometerElapsedMillis = null` and notification shows localized count + label summary without frozen per-watch ticking digits)
    - `runningCount: Int`, `pausedCount: Int`, `pausedSummaries: List<PausedSummary>` (safe static elapsed for Paused-only mode), `runningLabels: List<String?>` (truncated in UI/helper with `+N more` localized resource)
  - In [StopwatchActionReceiver.kt](../../../../app/src/main/java/com/elroi/lemurloop/receiver/StopwatchActionReceiver.kt): require `val id = intent.getLongExtra(EXTRA_STOPWATCH_ID, NO_ID)`. If `id <= 0L` (e.g., leftover V1 notification), call `controller.softRestore()` to replace the stale V1 shade with the V2 shade instead of silently failing or mutating an arbitrary row.

### F4 (High): Room migration 29 -> 30 cannot use `ALTER TABLE` and cannot be SQL-tested on JVM as planned

- **Code verification `[verified]`:**
  - [AppDatabase.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/local/AppDatabase.kt#L190-L214): version `29`, `exportSchema = false`, and `MIGRATION_28_29` created `stopwatch_session` with `` `id` INTEGER NOT NULL, ..., PRIMARY KEY(`id`) `` (no `AUTOINCREMENT`).
  - [StopwatchSessionEntity.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/local/entity/StopwatchSessionEntity.kt#L11-L12): `@PrimaryKey val id: Int = SINGLETON_ID` (non-autogenerated `Int`, whereas multi-row needs `@PrimaryKey(autoGenerate = true) val id: Long = 0L`, matching [TimerEntity.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/local/entity/TimerEntity.kt#L10-L11)).
  - [app/build.gradle.kts](../../../../app/build.gradle.kts#L180-L188) and [gradle/libs.versions.toml](../../../../gradle/libs.versions.toml): JVM test dependencies are ONLY `junit`, `mockk`, `kotlinx-coroutines-test`, and `jsonOrgJvm`. There is **no** `androidx.room:room-testing`, **no** Robolectric, **no** JVM SQLite driver, and **no** `app/src/androidTest` suite (confirmed in [AGENTS.md](../../../../AGENTS.md)).
  - [AppModule.kt](../../../../app/src/main/java/com/elroi/lemurloop/di/AppModule.kt#L34-L59): migration registration has only **two** files / three edits: `@Database(version = 30)`, `val MIGRATION_29_30` in `AppDatabase.kt`, and `.addMigrations(..., MIGRATION_29_30)` in `AppModule.kt`. Entity and Data Access Object (DAO) are already registered (the V1 spec [2026-11-30-stopwatch-design.md](../../../superpowers/specs/2026-11-30-stopwatch-design.md#L78) explicitly warned *"no phantom third registry"*).
- **Concrete failures:**
  1. Task 1 says *"recreate or `ALTER` table"* while specifying an autoincrementing Primary Key (PK) (`id INTEGER PK AUTOINCREMENT`). SQLite `ALTER TABLE` **cannot** add `AUTOINCREMENT` to an existing PK. Using `ALTER TABLE` leaves `stopwatch_session` without `sqlite_sequence` monotonicity, so deleting the highest-ID stopwatch and adding a new one **reuses the deleted ID** — colliding with in-flight `PendingIntent`s, navigation back-stack entries, and Compose `LazyColumn` keys.
  2. Task 1 asks for a *"migration unit or mapping test"*, but no JVM SQL runner exists in the project. A mapping test never runs `MIGRATION_29_30`, so any SQL typo or Room `TableInfo` mismatch (`NOT NULL`, column affinity, `AUTOINCREMENT`) passes all JVM tests and crashes every upgrading user on launch.
- **Concrete replacement rule:**
  - Mandate **table recreation** in `MIGRATION_29_30` (never `ALTER TABLE`): create `stopwatch_session_new` with `id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL`, `label TEXT`, `sortOrder INTEGER NOT NULL`, `phase TEXT NOT NULL`, `accumulatedMillis INTEGER NOT NULL`, `runStartedElapsedRealtime INTEGER`, `lapsText TEXT NOT NULL`; copy via `INSERT INTO stopwatch_session_new (id, label, sortOrder, phase, accumulatedMillis, runStartedElapsedRealtime, lapsText) SELECT id, NULL, 0, phase, accumulatedMillis, runStartedElapsedRealtime, lapsText FROM stopwatch_session`; `DROP TABLE stopwatch_session`; `ALTER TABLE stopwatch_session_new RENAME TO stopwatch_session`.
  - Add an explicit Task 1 verification gate: after `./gradlew :app:assembleDebug`, diff the `CREATE TABLE` SQL in `MIGRATION_29_30` against Kotlin Symbol Processing (KSP)-generated `AppDatabase_Impl.createAllTables` (zero new dependencies, catches 100% of Room schema validation mismatches).
  - Add a mandatory **in-place upgrade device smoke test** to Task 8: install baseline v29 Android Package (APK) -> start/pause a stopwatch with laps -> install v30 APK over it without uninstalling -> verify row 1 + elapsed + laps survive with `label = null`.

### F5 (High): The "always >=1 row" invariant breaks on Wipe All Data, empty-database cold start, non-atomic delete-reseed, and Detail deletion

- **Code verification `[verified]`:**
  - [StopwatchDataWiper.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchDataWiper.kt#L10-L13) calls `controller.clearForWipe()` then `settingsRepository.clear()`.
  - [AppDataRepositoryImpl.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/repository/AppDataRepositoryImpl.kt#L15-L21) invokes `stopwatchDataWiper.wipe()` during Wipe All Data from Settings while `MainScreen` and any saved tab ViewModels remain alive in process.
  - [StopwatchViewModel.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/viewmodel/StopwatchViewModel.kt#L48-L52) runs `controller.softRestore()` only once in `init`.
  - [MainScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/MainScreen.kt#L92-L96) preserves tab ViewModels via `popUpTo(Screen.AlarmList.route) { saveState = true }` and `restoreState = true`.
- **Concrete failures:**
  1. **Blank tab after Wipe All Data:** User visits Stopwatch tab (`StopwatchViewModel` constructed, `init` already ran) -> opens Settings -> Wipe All Data -> `clearForWipe()` calls `shade.stopAndCancel()` and `repository.clearAll()`, leaving **0 rows** -> user returns to Stopwatch tab -> `StopwatchViewModel` is restored without re-running `init` -> `observeAll()` emits `emptyList()` -> **blank Stopwatch tab**, violating the locked invariant *"always >=1 row"*.
  2. **Transient empty-list flash on delete-last and cold start:** If `delete(id)` executes `dao.delete(id)` followed by a separate `dao.insert(idle)`, Room invalidation fires between the two statements, emitting `emptyList()` to `observeAll()` (and risking a 0-row database on crash between statements). Similarly, on a fresh install or empty upgraded database (V1 does not seed a row until opened `[verified]` in [StopwatchRepositoryImpl.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchRepositoryImpl.kt#L14-L20)), `observeAll()` emits `emptyList()` before `softRestore()` completes; if `StopwatchUiState` sets `ready = true` on that first emission, the user sees a blank screen.
  3. **Stranded Detail screen on deleting the last watch:** User opens Detail for the sole stopwatch (`id = 1`) -> taps Delete -> `delete(1)` removes `1` and seeds `id = 2` -> Detail is still bound to `id = 1` (now missing). Without explicit one-shot `onBack()` handling (like [TimerFocusScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerFocusScreen.kt#L48-L50)), the screen stays blank or double-pops past the Stopwatch tab if both `onDelete` and `LaunchedEffect` pop.
- **Concrete replacement rule:**
  - Implement atomic `@Transaction` methods on [StopwatchSessionDao.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/local/dao/StopwatchSessionDao.kt): `deleteAndEnsureSeeded(id: Long)` and `clearAllAndSeed()` (and `ensureSeeded()`).
  - Have `clearForWipe()` call `shade.stopAndCancel()` then `repository.clearAllAndSeed()` (keeps the database at >=1 unnamed idle row without waking the shade). Update [StopwatchDataWiperTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/data/repository/StopwatchDataWiperTest.kt) accordingly.
  - Gate `StopwatchUiState.ready` on `sessions.isNotEmpty()` (or seed inside `softRestore()` before setting ready), and in `StopwatchDetailScreen` auto-pop once (`var popped by remember { mutableStateOf(false) }`) when `ready && session == null`.

### F6 (High): Missing repository APIs, partial-list reconciliation bug, and destructive reboot wipe of named stopwatches

- **Code verification `[verified]`:**
  - [StopwatchController.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchController.kt#L42-L81) currently operates on a single `repository.get()`.
  - [StopwatchBootClearCoordinator.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchBootClearCoordinator.kt#L24-L38) calls `actions.forceClear()` (wired to `controller.forceClear()` in [AppModule.kt](../../../../app/src/main/java/com/elroi/lemurloop/di/AppModule.kt#L298-L301)) whenever `BOOT_COUNT` changes.
- **Concrete failures:**
  1. **Missing `getAll()` and `create()` ID return in Task 1:** Task 1 lists `observeAll()`, `get(id)`, `upsert`, `delete(id)`, `clearAll`, `ensureSeeded()`, omitting `getAll(): List<StopwatchSession>`. Yet Task 2 needs `getAll()` on **every** mutation to pass the full list to `shade.sync(sessions)`, in `softRestore()`, in `refreshRunningNotificationWhen()`, and to compute `nextSortOrder = (all.maxOfOrNull { it.sortOrder } ?: -1) + 1`. Likewise, `create()` should return the created `StopwatchSession` (using `@Insert` returning `Long`, matching [TimerDao.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/local/dao/TimerDao.kt#L21-L22)) so UI can scroll to the new card and tests can target the returned ID without re-querying.
  2. **Stale invalid Running row leaks into `shade.sync()`:** Task 2 says *"reconcile target (or all on softRestore)"*. If Watch A has an invalid monotonic `runStartedElapsedRealtime > now` (e.g., user opens app after reboot before `BOOT_COMPLETED` arrives and taps Play on Watch B before `softRestore()` completes), reconciling only Watch B passes the unreconciled Watch A to `shade.sync(sessions)`, causing `StopwatchShadePolicy` to misclassify Watch A as Running.
  3. **Reboot silently destroys all user-named stopwatches:** Task 2 specifies `forceClear / boot path: clear all -> seed one idle -> shade sync`. In V1 there was only one ephemeral unnamed stopwatch, so clearing to idle lost nothing persistent. In multi-stopwatch, users create named watches (for example `"Morning Run"`, `"Coffee"`, `"Study"`). Carrying over V1's wipe-all `forceClear()` deletes every stopwatch row and every label on every phone reboot or OS update — an unrequested data-loss regression not required by the product locks. Furthermore, `Paused` stopwatches store `accumulatedMillis` (not `elapsedRealtime`), so their elapsed times do not even depend on monotonic uptime across reboots.
- **Concrete replacement rule:**
  - Add `suspend fun getAll(): List<StopwatchSession>` and `suspend fun insert(session: StopwatchSession): Long` (or `upsert(): Long`) to `StopwatchRepository`.
  - Pass `nowElapsedRealtime` into `StopwatchShadePolicy.evaluate(sessions, nowElapsedRealtime)` and/or reconcile all rows on every controller mutation before `shade.sync()`, so an invalid monotonic Running row can never activate the FGS.
  - Resolve **Open Question 1** (reboot behavior) with the founder before implementing Task 2; default recommendation is **reset all rows in place to Idle while preserving `id`, `label`, and `sortOrder`** (instead of deleting all rows).

### F7 (High): Notification deep link breaks from Detail screen, plus six Detail/List UI gaps

- **Code verification `[verified]`:**
  - [MainScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/MainScreen.kt#L73-L81) handles `openStopwatchNonce` with:
    ```kotlin
    navController.navigate(Screen.Stopwatch.route) {
        popUpTo(Screen.AlarmList.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
    ```
  - [StopwatchScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchScreen.kt#L77-L92) uses `Scaffold(topBar = { TopAppBar(...) })` **without** `contentWindowInsets = WindowInsets(0)` (unlike [TimerScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt#L61-L65), which uses `contentWindowInsets = WindowInsets(0)` and `CenterAlignedTopAppBar`, matching [AGENTS.md](../../../../AGENTS.md) and [RTL-LOCALIZATION.md](../../../RTL-LOCALIZATION.md#L32)).
  - [LemurLoopNavGraph.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt#L100-L113) declares typed `NavType.LongType` for `TimerFocus`.
  - [TimerFocusScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerFocusScreen.kt#L75) mounts `KeepTimerScreenOn(keepOn)` independently because the list screen is unmounted while Detail is open.
- **Concrete failures:**
  1. **Deep link violates "notif -> list tab not a specific id":** User is on `StopwatchDetail("stopwatch/1")` (or switches to Alarms tab leaving `StopwatchDetail` in saved tab state) -> taps the stopwatch notification -> `MainScreen` runs `navigate(Screen.Stopwatch.route)` with `restoreState = true` -> Navigation Compose restores `StopwatchDetail("stopwatch/1")` instead of landing on the Stopwatch list tab.
  2. **Process death on Detail skips `softRestore()`:** If `StopwatchDetailScreen` uses its own `StopwatchDetailViewModel` and Android restores the killed process directly onto `StopwatchDetail`, `StopwatchViewModel.init` does not run -> `controller.softRestore()` never runs -> Running shade stays absent and invalid monotonic timestamps are not reconciled until the user navigates back.
  3. **Per-keystroke rename floods Room and `NotificationManager` / FGS:** Task 6 mentions a *"rename field"* without specifying commit semantics. Calling `controller.setLabel(id, text)` on every `onValueChange` while a stopwatch is Running triggers Room writes + `shade.sync()` + notification updates on every typed character, hitting Android's notification rate limit and causing Input Method Editor (IME) cursor jumps as `Flow` re-emits.
  4. **Screen sleeps and digits freeze on Detail:** Task 6 omits both `KeepTimerScreenOn` and a local frame-tick loop on `StopwatchDetailScreen`. Since `StopwatchScreen` is not composed while Detail is active, the screen can sleep and digits will not tick while viewing a Running stopwatch in Detail.
  5. **Missing `NavType.LongType` argument & missing `WindowInsets(0)`:** Omitting `NavType.LongType` on `Screen.StopwatchDetail` causes `getLong("stopwatchId")` to silently return `0L`. Omitting `contentWindowInsets = WindowInsets(0)` on `StopwatchScreen` causes double bottom/top inset padding inside `MainScreen`'s `Scaffold` on `targetSdk = 35`.
  6. **Missing LTR numeral isolation:** Task 5 and Task 6 do not carry forward `CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr)` and `fontFeatureSettings = "tnum"` (verified in [StopwatchScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchScreen.kt#L118-L128)) onto the new cards and Detail screen.
- **Concrete replacement rule:**
  - In [MainScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/MainScreen.kt#L73-L81), change `openStopwatchNonce` navigation to pop back to `Screen.Stopwatch.route` (`inclusive = false`) if already in the back stack, or navigate with `restoreState = false` so notification taps always land on the list tab.
  - Call `controller.softRestore()` in `StopwatchDetailViewModel.init` as well (idempotent under `Mutex`), mount `KeepTimerScreenOn(keepStopwatchScreenOn(anyRunning, keepScreenOnSetting))`, and run a `LaunchedEffect(session.phase == Running)` frame tick in `StopwatchDetailScreen`.
  - Persist rename only on explicit commit (dialog Save / keyboard Done / blur), trim whitespace, map blank -> `null`, cap length at 40 characters (matching [HEBREW-TRANSLATION-GLOSSARY.md](../../../HEBREW-TRANSLATION-GLOSSARY.md#L16)), and have `controller.setLabel()` short-circuit (no write, no `shade.sync()`) if normalized label is unchanged.
  - Use `Screen.StopwatchDetail("stopwatch_detail/{stopwatchId}")` with `createRoute(stopwatchId: Long)` and `NavType.LongType` (mirroring `TimerFocus`), `contentWindowInsets = WindowInsets(0)` and `CenterAlignedTopAppBar` on `StopwatchScreen`, and LTR + `tnum` on all elapsed and lap digits.

### F8 (Medium): Uncapped list recomposition, missing inline Lap feedback / Add scroll, and Hebrew shade formatting

- **Verified context:** [StopwatchScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchScreen.kt#L59-L72) stores `nowElapsed` at the screen root; [HebrewResourceParityTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/HebrewResourceParityTest.kt#L13-L32) enforces byte-identical `values-he/strings.xml` and `values-iw/strings.xml`.
- **Concrete failures:**
  1. **60 Hz full-list recomposition:** Hoisting `nowElapsed` above `LazyColumn` and passing `nowElapsed: Long` into every card recomposes `Scaffold`, `TopAppBar`, and every Idle/Paused card ~30–60 times per second whenever any single watch runs.
  2. **Zero feedback on inline Lap tap:** Because the lap list moves to Detail, tapping **Lap** on a Running list card gives no visible confirmation unless the card displays a compact lap indicator (e.g., latest lap count or split).
  3. **Invisible Add on long lists:** Because `sortOrder` = creation order, Add appends to the bottom; with >=5 cards, tapping Add adds a row below the fold with no feedback unless `LazyListState` scrolls to the new item.
  4. **Hebrew plurals and bidirectional mixing in shade:** Putting formatted summary strings in pure Kotlin `StopwatchShadePolicy` prevents localized Hebrew strings (`1` vs `2+` stopwatches) and risks broken punctuation order when LTR `MM:SS.cc` is embedded in an RTL notification line without Unicode LTR isolate markers (`\u2066...\u2069`).
- **Concrete replacement rule:**
  - Key the shared tick `LaunchedEffect` on `state.hasAnyRunning` (`Boolean`, never `state.sessions`), and pass `nowProvider: () -> Long` only into Running cards' digit composable so Idle/Paused cards never recompose on ticks.
  - Show a compact lap count/latest-lap badge on Running/Paused cards when `laps.isNotEmpty()`, and scroll `LazyListState` to the newly created stopwatch ID after `create()`.
  - Keep `StopwatchShadePolicy` string-free; format localized strings and `<plurals>` in `StopwatchNotificationHelper` using `values`, `values-iw`, and `values-he` (byte-identical), wrapping formatted elapsed times in `\u2066...\u2069`.

### F9 (Medium): PR split churn, incomplete File Map, and under-scoped test command

- **Code verification `[verified]`:**
  - Codebase grep confirms **6 production callers** break the moment `StopwatchRepository` / `StopwatchController` signatures change: `StopwatchViewModel`, `StopwatchScreen`, `StopwatchActionReceiver`, `StopwatchSessionService`, `AndroidStopwatchSessionShade`, and `AppModule` — plus `StopwatchDataWiperTest`.
  - [SettingsSubScreenRoutesTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/ui/screen/settings/SettingsSubScreenRoutesTest.kt) tests only `SettingsSearchRegistry` sub-screen routes (`timer_settings`, `stopwatch_settings`), **not** detail routes. The actual navigation route test is [HomeTabsTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/ui/navigation/HomeTabsTest.kt#L18-L34).
  - [AGENTS.md](../../../../AGENTS.md) states CI runs `./gradlew :app:testDebugUnitTest`. Task 8 runs only `--tests "*Stopwatch*"`, which excludes `HebrewResourceParityTest`, `HomeTabsTest`, and `SettingsSubScreenRoutesTest`.
- **Concrete replacement rule:**
  - **PR sequence:** Combine Tasks 1–3 + Task 4 into **PR 1 (Domain + Room v30 + Shared Shade Policy/Service/Receiver)** with a thin temporary adapter *only* in `StopwatchViewModel` (observing `sessions.first()`), so the database, controller, shade, FGS, and receiver land clean once with zero throwaway shade adapters. Then land **PR 2 (List + Detail UI + Nav + Strings + `ARCHITECTURE.md`)** after the local UI preview gate. (Alternatively, ship in a single PR if keeping `main` free of unused v30 schema is preferred.)
  - **File Map additions:** Add `StopwatchTransitions.kt`, `AppModule.kt`, `MainScreen.kt`, `StopwatchDataWiper.kt`, `StopwatchDataWiperTest.kt`, `HomeTabsTest.kt`, and `AndroidManifest.xml` (`PROPERTY_SPECIAL_USE_FGS_SUBTYPE` wording check).
  - **Task 7 & 8 verification:** Update `HomeTabsTest.otherRoutes` with `Screen.StopwatchDetail.route` and `"stopwatch_detail/7"` (instead of `SettingsSubScreenRoutesTest`). Run the full CI suite `./gradlew :app:testDebugUnitTest` plus `./gradlew :app:assembleDebug` and `./gradlew :app:lintDebug`.

## Actionable plan amendments (drop-in replacement rules)

Apply these exact edits to the Artifact Plan before executing Task 0:

1. **Task 0 (Spec + branch):** Record answers to Open Questions 1–3 below in `docs/superpowers/specs/2026-12-01-multi-stopwatch-design.md`, including the multi-running chronometer rule and reboot row-preservation rule.
2. **Task 1 (Model + Repository + Migration 29->30):**
   - Add `StopwatchTransitions.kt` updates (`copy()` preservation of `id`, `label`, `sortOrder` across `play`, `reset`, `reconcile`) and `StopwatchSessionEntity.toDomain()` corrupt-phase preservation.
   - Add `getAll(): List<StopwatchSession>`, `insert(session): Long` (or `upsert(): Long`), and atomic `@Transaction` DAO methods `deleteAndEnsureSeeded(id)`, `clearAllAndSeed()`, and `ensureSeeded()`.
   - Replace *"recreate or `ALTER` table"* with mandatory **table recreation** (`id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL`, `label TEXT`, `sortOrder INTEGER NOT NULL`).
   - Replace the plan's three-site Dependency Injection (DI) wording (*"all three registration sites (version, migrations list, DI if any)"*) with the actual two files: `AppDatabase.kt` (`version = 30`, `MIGRATION_29_30`) and `AppModule.kt` (`addMigrations`).
   - Add build verification: inspect KSP-generated `AppDatabase_Impl.createAllTables` SQL against `MIGRATION_29_30`.
3. **Task 2 (Controller):**
   - Return created `StopwatchSession` from `create()`; normalize `setLabel()` (trim, blank -> `null`, max 40 chars, no-op if unchanged).
   - Reconcile all invalid Running rows before calling `shade.sync(sessions)`.
   - Have `clearForWipe()` call `shade.stopAndCancel()` then `repository.clearAllAndSeed()` (never leaves 0 rows; never wakes shade).
   - Gate `refreshRunningNotificationWhen()` so it refreshes an already-active FGS notification only (never calls `startForegroundService()` from background `TIME_SET`).
4. **Task 3 (Shade policy + Service + Receiver):**
   - Return structured `StopwatchShadeView` (`mode`, `singleActionTarget(id, phase, canLap)`, `chronometerElapsedMillis`, counts/summaries — no hardcoded English prose).
   - Fix `StopwatchSessionService`: return `START_NOT_STICKY`, use shared `StopwatchShadePolicy`, guard `onStartCommand` empty-running stop against `ForegroundServiceDidNotStartInTimeException`, use `STOP_FOREGROUND_DETACH` on Running -> Paused handoff, and catch `ForegroundServiceStartNotAllowedException` on API 31+.
   - In `StopwatchActionReceiver`: when `EXTRA_STOPWATCH_ID` is missing/invalid (e.g., leftover V1 notification), call `controller.softRestore()` rather than silently dropping or guessing an ID.
   - Reserve future per-watch notification strategy in `StopwatchNotification.kt` comments (tag-based or dedicated ID block outside `{2, 111, 220, 221, 222}`).
5. **Task 5 (List UI + ViewModel):**
   - Set `contentWindowInsets = WindowInsets(0)` and `CenterAlignedTopAppBar` on `StopwatchScreen`.
   - Defer `nowElapsed` reads into Running-card digit composables; key tick `LaunchedEffect` on `state.hasAnyRunning`.
   - Keep LTR + `tnum` on all digits; show compact lap badge on cards with laps; auto-scroll `LazyListState` on Add; gate `ready` so an empty pre-seed database never flashes a blank tab.
6. **Task 6 (Detail route):**
   - Route: `Screen.StopwatchDetail("stopwatch_detail/{stopwatchId}")` with `NavType.LongType` and `createRoute(Long)`.
   - Fix [MainScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/MainScreen.kt#L73-L81) `openStopwatchNonce` so notification tap always returns to the Stopwatch list tab (`restoreState = false` / pop to `Screen.Stopwatch.route`).
   - Add `controller.softRestore()` in `StopwatchDetailViewModel.init`, `KeepTimerScreenOn`, local frame tick, LTR + `tnum` digits, commit-based rename (40-char cap), and one-shot `onBack()` when `ready && session == null`.
7. **Task 7 & 8 (Tests, Strings, Verification):**
   - Update [HomeTabsTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/ui/navigation/HomeTabsTest.kt) (not `SettingsSubScreenRoutesTest`), [StopwatchDataWiperTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/data/repository/StopwatchDataWiperTest.kt), and all three `strings.xml` files (`values`, `values-iw`, `values-he`) with LTR isolates for notification times.
   - Run full `./gradlew :app:testDebugUnitTest`, `./gradlew :app:assembleDebug`, and `./gradlew :app:lintDebug`.
   - Add **v29 -> v30 in-place upgrade**, **Wipe All Data -> return to Stopwatch tab**, **notification tap while on Detail**, and **Running -> Paused shade retention** to the manual device smoke checklist.

## Risks and unknowns (including risks to this recommendation)

- **Original Equipment Manufacturer (OEM) notification throttling and `specialUse` Play review `[unverified]`:** Even with commit-only rename and no 1 Hz shade polling, rapid manual taps across multiple stopwatches trigger bursts of `NotificationManager.notify(223, ...)` updates; some OEMs silently drop burst updates. Updating `PROPERTY_SPECIAL_USE_FGS_SUBTYPE` in [AndroidManifest.xml](../../../../app/src/main/AndroidManifest.xml#L152-L154) may trigger Play Console re-verification of the `specialUse` declaration on the next release — keep the manifest property text accurate but minimal.
- **Unbounded list scaling with embedded `lapsText` `[verified]`:** Keeping laps in `StopwatchSessionEntity.lapsText` (the lap storage gate (Gate 5) lock) means `observeAll()` reads and decodes all laps for every row on every state change. With 200 laps per watch (~4 KB), ~50–100 full stopwatches remain manageable, but extreme stress counts (hundreds of watches with full laps) could add noticeable main-thread mapping latency on low-end devices. If needed later, a lightweight DAO projection for the list tab can be introduced without changing the schema.
- **DataStore shared between settings and boot-clear gate `[verified]`:** [StopwatchSettingsRepositoryImpl.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchSettingsRepositoryImpl.kt#L28) clears the entire `stopwatch_settings` DataStore on Wipe All Data, which also deletes `last_handled_boot_count` stored by [StopwatchBootClearStoreImpl.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchBootClearStoreImpl.kt#L25). If a user wipes within 2 minutes of boot, starts stopwatches, force-stops, and receives OEM `BOOT_COMPLETED` redelivery before 2 minutes uptime, those stopwatches would be cleared. (Pre-existing V1 behavior, low probability.)
- **Risk to this recommendation:** Combining Tasks 1–4 into PR 1 makes PR 1 larger than the plan's original 3-PR split; if the founder strictly prefers smaller diffs for review, keeping a 3-PR split is possible only if PR 1 explicitly budgets and removes temporary adapters in `StopwatchViewModel`, `AndroidStopwatchSessionShade`, `StopwatchSessionService`, and `StopwatchActionReceiver`.

## What you would need to be wrong

The strongest argument against **"Adopt with amendments"** (in favor of adopting the plan unchanged) is that a skilled implementer using Test-Driven Development (TDD) would hit compile errors in `StopwatchTransitions`, `StopwatchDataWiper`, `StopwatchActionReceiver`, and `StopwatchSessionService` immediately and fix F1, `getAll()`, and `NavType.LongType` organically during coding. That argument still fails on the **non-compiling-error runtime bugs** that JVM tests cannot catch:

- `StopwatchSessionService`'s `START_STICKY` background revival, `startForegroundService` + `stopSelf()` crash, background `TIME_SET` FGS crash, and Running -> Paused `stopService()` vs `postPaused()` race (F2);
- `MainScreen.kt`'s `restoreState = true` deep-link bug returning to Detail instead of the list tab (F7);
- `ALTER TABLE` silently dropping `AUTOINCREMENT` and Room migration SQL typos shipping untested (F4);
- Wipe All Data leaving a live `StopwatchViewModel` on a blank tab (F5);
- Reboot silently erasing all user-created named stopwatches (F6).

Conversely, the strongest argument to **reject** the plan outright would be if the founder decides multi-running shade without individual live chronometers is unacceptable UX — in which case the "shared single notification ID 223" product lock itself would need to be reopened in favor of per-stopwatch notifications now. Within the locked product constraints, "Adopt with amendments" is the right call.

## Open questions for the human

Only questions whose answer changes the code:

1. **Reboot behavior for named stopwatches (`forceClear`):** On a real device reboot, should LemurLoop **(a) reset every stopwatch to Idle in place while preserving rows, labels, and `sortOrder`** (recommended — avoids wiping users' named stopwatches on phone restart), **(b) reset only Running stopwatches to Idle while keeping Paused stopwatches' frozen elapsed times and all labels**, or **(c) delete all rows and labels and re-seed one unnamed Idle row** (the plan's current Task 2 wording)?
2. **Shade chronometer when 1 Running + >=1 Paused (and >=2 Running):** Confirm the notification display rule:
   - **1 Running alone:** live chronometer + Pause/Lap actions (matches V1).
   - **1 Running + >=1 Paused:** status-only (no actions per lock) — should it still show a **live chronometer for the single Running watch** plus summary text (e.g., `"Run · +1 paused"`), or no chronometer (count-only summary)?
   - **>=2 Running:** confirm **no chronometer** and **status-only count + truncated label summary** (e.g., `"2 running: Run, Pasta"`), since Android only supports one chronometer per notification and 1 Hz notification polling is hostile to battery/throttling.
3. **Deleting a Running or Paused stopwatch:** Should tapping Delete on the Detail screen delete immediately (matching Timer's direct delete, stopping FGS if it was the last Running watch), or show a confirmation dialog when the watch is non-idle (or has laps)?
4. **PR boundary preference:** Prefer **2 PRs** (PR 1: Domain + Room v30 + Shared Shade/Service/Receiver with a thin temporary adapter only in `StopwatchViewModel`; PR 2: List + Detail UI + Nav + Strings after local UI preview) or **1 combined feature PR** (avoiding shipping an unused v30 schema to `main` ahead of UI)?
