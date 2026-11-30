---
agent: cursor-claude
model: claude-sonnet-5-5-high
stage: 1
task_id: xtreme-stopwatch-plan
date: 2026-11-30
baseline_commit: b499b3bb87532c36f97492d81aa8eafeb883f338
independence: confirmed
inputs_consulted:
  - tmp/.multi-agent-convergence-protocol.md
  - ARTIFACT DESIGN and ARTIFACT PLAN text embedded in the task prompt (the 2026-11-30 spec and plan are not in the baseline commit; confirmed with git ls-tree)
  - app/src/main/AndroidManifest.xml
  - app/build.gradle.kts (grep for compileSdk, minSdk, targetSdk, room, mockk)
  - gradle/libs.versions.toml (grep)
  - app/src/main/java/com/elroi/lemurloop/receiver/BootReceiver.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerBootReconciler.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerSchedulePlan.kt (TimerClockEvents)
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerAlarmIntents.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerRingPorts.kt, TimerRingSession.kt, TimerVoiceCueNotification.kt (notification ids by grep)
  - app/src/main/java/com/elroi/lemurloop/data/repository/TimerDataWiper.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/AppDataRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/TimerSettingsDataStore.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/AppDatabase.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/entity/TimerEntity.kt
  - app/src/main/java/com/elroi/lemurloop/di/AppModule.kt
  - app/src/main/java/com/elroi/lemurloop/service/TimerRingService.kt
  - app/src/main/java/com/elroi/lemurloop/service/TimerVoiceCueService.kt
  - app/src/main/java/com/elroi/lemurloop/service/SleepTrackingService.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/HomeTab.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt
  - app/src/main/java/com/elroi/lemurloop/ui/MainScreen.kt
  - app/src/main/java/com/elroi/lemurloop/MainActivity.kt (onNewIntent region)
  - app/src/main/java/com/elroi/lemurloop/LemurLoopApp.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/TimerViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsSearch.kt (grep)
  - app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsSearchLabels.kt (grep)
  - app/src/main/res/xml/backup_rules.xml, app/src/main/res/xml/data_extraction_rules.xml
  - app/src/test/java/com/elroi/lemurloop/ui/navigation/HomeTabsTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/screen/settings/SettingsSubScreenRoutesTest.kt
  - docs/agents/ARCHITECTURE.md, AGENTS.md (via the rules context), docs/HEBREW-TRANSLATION-GLOSSARY.md (grep)
  - docs/superpowers/specs/2026-11-11-home-shell-design.md and docs/superpowers/plans/2026-11-12-home-shell.md (grep for Stopwatch)
  - https://developer.android.com/develop/background-work/services/fgs/timeout
  - https://developer.android.com/develop/background-work/services/fgs/service-types
  - https://developer.android.com/develop/background-work/services/fgs/launch
  - https://developer.android.com/develop/ui/views/notifications/build-notification (searched for swipe and ongoing rules; nothing conclusive)
---

# Xtreme-style stopwatch plan: Stage 1 review (cursor-claude)

## Recommendation

**Adopt with amendments.** The product locks are coherent and the domain-first, Room-backed design is sound. The pure-transition core, `elapsedRealtime` time model, single-row persistence and separate-from-`CountdownTimer` structure deliver locks V1-B, persistence A and Approach 1's structural half.

Six defects keep the plan from delivering the locks as written. In severity order:

1. **Blocking.** A foreground service (FGS) of type `dataSync` has a hard 6-hour limit per 24 hours on apps that target Android 15. This repo targets 35. When the limit hits, the service must `stopSelf()` within seconds or the app crashes. Either way the sticky notification disappears while the stopwatch is still Running or Paused, which breaks the Notification B lock after 6 hours of background time. The plan treats `dataSync` as safe because "the permission is already in the manifest" and defers the question to "hardening later". Replace the mechanism (Amendment A1).
2. **High.** The content tap "opens the Stopwatch tab" has no implementation task. `MainActivity` and `MainScreen` hard-code a Timer-only open request. Neither file is in the plan's file map (A3).
3. **High.** Three writers (UI, notification actions, boot reconcile) mutate one persisted row. The plan never says the controller is a process-wide singleton with a transactional read-modify-write, and the existing Timer pattern constructs its controller per ViewModel. Lap-vs-Pause and double-tap races lose data (A2).
4. **High.** The tick design contradicts the spec's 1/100 s display and copies a Timer loop that never stops. The plan says "~100ms or 250ms if matching timer". A centisecond display refreshed every 100 or 250 ms visibly stutters. Timer's loop runs unconditionally for the ViewModel's lifetime (A4).
5. **Medium-high.** `MIGRATION_28_29` is hand-written SQL that every existing user runs, and the repo has no migration test infrastructure at all. The plan's "register in all three places" and "test helpers that list migrations" do not match the codebase (A5).
6. **Medium.** The `BootReceiver` change shares one `try` block with alarm rescheduling, and the plan's reboot detection depends on a receiver that is nearly redundant. Lazy boot-count validation on read is the authoritative path (A6).

Everything else is amendments (A7 onward).

## Reasoning

### Verified facts about the baseline

| Claim in spec or plan | Verdict | Evidence |
|---|---|---|
| `AppDatabase` is version 28 | `[verified]` | `@Database(... version = 28, exportSchema = false)` in `AppDatabase.kt` |
| Migration is registered in "all three places", including "test helpers" | `[verified]` partly wrong | ARCHITECTURE.md's three are: bump version, add `MIGRATION_x_y`, add to `addMigrations(...)` in `AppModule.kt` (ends at `MIGRATION_27_28`). `rg MIGRATION` over `app/src/test` and `app/src/androidTest` returns nothing. No test helper lists migrations. The new entity must also be added to the `@Database(entities = [...])` list, and a DAO provider added to `AppModule` (the plan does not say so). |
| `dataSync` "already permitted in the manifest" | `[verified]` but irrelevant | `FOREGROUND_SERVICE_DATA_SYNC` permission is declared. `SleepTrackingService` is the only `dataSync` service, and sleep tracking is a documented placeholder. |
| `targetSdk` | `[verified]` 35 | `app/build.gradle.kts`: `compileSdk = 35`, `minSdk = 26`, `targetSdk = 35` |
| No existing `onTimeout` handler | `[verified]` | `rg onTimeout app/src` is empty |
| Notification ids to avoid: 111, timer ring, finished, voice cue, sleep | `[verified]` | alarm 111 (`AlarmService.NOTIFICATION_ID`), sleep 2 (`startForeground(2, ...)`), timer finished 220, timer ring 221, timer voice cue 222. The spec names no stopwatch id. "Must not be" is prose, not a contract. |
| `HomeTabRoute` has named slots | `[verified]` | `private fun HomeTabRoute(route, onNavigateToSettings, timer, alarmList)`. `alarmList` is last on purpose. It is private, so no unit test can prove wiring (AGENTS.md says the same). Spec Testing says "named slot wiring (`HomeTabsTest`)", which overclaims: `HomeTabsTest` only covers `homeTabBody`. |
| `HomeTabsTest` currently asserts Stopwatch is `Unavailable` | `[verified]` | `homeTabs_orderAndDestination_matchesShell` asserts `HomeDestination.Unavailable` for index 2. `otherRoutes` does not include `stopwatch_settings`. |
| `BootReceiver` handles `BOOT_COMPLETED` only | `[verified]` wrong | It also receives `TIME_SET` (manifest intent-filter and `TimerClockEvents.reconciles`). Alarms and timers share one `try`. |
| Wipe path is next to `TimerDataWiper` | `[verified]` | `AppDataRepositoryImpl.wipeAll()` calls `timerDataWiper.wipe()`. The `AppDataRepositoryImpl` constructor is built in `AppModule`, so adding a wiper changes that provider. |
| Timer pattern for ticks | `[verified]` | `TimerViewModel.init` launches `while (true) { ...; delay(250) }` with no lifecycle gating |
| Timer pattern for controller scope | `[verified]` | `TimerViewModel` constructs `TimerListController(...)` as a private field, one per ViewModel instance |
| Content tap can open a tab | `[verified]` timer-only | `MainActivity.noteTimerTabRequest` increments `openTimerNonce`. `MainScreen(openTimerNonce)` navigates to `Screen.Timer.route` only. |
| Backup scope | `[verified]` | `backup_rules.xml` and `data_extraction_rules.xml` include `domain="database"` path `.`, so the whole `alarm_pal_db` is backed up and device-transferred. `android:allowBackup="true"`. |
| POST_NOTIFICATIONS is requested only in onboarding | `[verified]` | Only `OnboardingScreen.kt` references it. |
| `dataSync` 6 h per 24 h timeout, `onTimeout`, crash if not stopped | `[verified]` | Android docs, "Foreground service timeouts" (fetched 2026-11-30): applies to apps targeting Android 15+, shared across all the app's `dataSync` FGS, resets when the user brings the app to the foreground, throws `RemoteServiceException` if the service does not stop, and `ForegroundServiceStartNotAllowedException` when starting another after exhaustion |
| `dataSync` described as data transfer, with `BOOT_COMPLETED` launch ban on Android 15 | `[verified]` | Same docs, "Service types". A stopwatch is not in the listed use cases. `specialUse` is the escape hatch and needs a manifest property reviewed in Play Console. |

### Findings, with concrete failure and amendment

**F1 (blocking): `dataSync` is the wrong FGS type for an open-ended session.**

- Inputs and state: user taps Play, backgrounds the app, leaves the stopwatch Running for 6 or more hours (an overnight, a long event). Pausing does not help, because the service stays foreground while Paused by design.
- Wrong outcome: the system calls `onTimeout`. LemurLoop has no handler. If the service does not stop, the app crashes with `RemoteServiceException`. If the handler is added and calls `stopSelf()`, the notification vanishes while the session is still Running, breaking Notification B. After exhaustion, `startForeground` from background throws `ForegroundServiceStartNotAllowedException`, so a later Play from a non-visible context (for example a shade Resume that needs a new service start after a kill) fails.
- Extra: the budget is shared with `SleepTrackingService`, which is also `dataSync`. And the plan defers "Play FGS policy if `dataSync` is challenged" to later hardening, while the timeout is a runtime crash, not a policy question.
- The plan's own Time Model does not need a live process at all: elapsed is derived from `elapsedRealtime`. An FGS buys only (a) process liveness, which nothing here needs, and (b) un-swipeable notification behaviour.

**F2 (high): tab deep link not planned.** Spec: "Content tap opens the Stopwatch tab". Plan Task 3: "content intent → Stopwatch tab". Nothing in the file map touches `MainActivity.kt`, `MainScreen.kt` or an intents object. The current mechanism is a Timer-specific boolean and a Timer-specific nonce. An implementer who reuses the Timer path opens the Timer tab. One who builds a second path forgets `onCreate` versus `onNewIntent` (cold-start tap) coverage; `noteTimerTabRequest` is called from both today, so that has to be preserved. `MainActivity` is also `standard` launch mode in the manifest, so intent flags matter. A device smoke test would catch the wrong tab, but only the Running case is in the smoke list.

**F3 (high): lost updates across writers.**

- State: session Running, 5 laps. User taps Lap in the shade (receiver or service thread) at the same instant the UI Pause runs.
- Both read the row, one writes `laps+1`, the other writes `phase=Paused` from the old laps. Last writer wins and the lap or the pause is lost. Double-tapped Lap gives two laps with near-identical totals.
- The plan says "`StopwatchController` — applies transitions, persists" and Hilt DI, but not scope, serialization, or a `@Transaction`. Following the Timer pattern gives each ViewModel its own controller and the service a separate one.
- Related: the controller must take its `now` timestamp at the call site before it suspends on any lock or database I/O. Otherwise lap totals drift by queue latency, which is visible at 1/100 s.

**F4 (high): tick design contradicts the display.** Spec: digits to 1/100 s. Plan Task 4: "tick ~100ms (or 250ms if matching timer)". At 100 ms the hundredths digit only changes every 10 units, which reads as a bug. At 250 ms it is worse. The "or 250ms if matching timer" clause is the exact trap, since `TimerViewModel` ticks at 250 ms. Timer's loop also runs for the ViewModel's whole lifetime with no lifecycle gating. `MainScreen` tab clicks use `popUpTo(...saveState = true)` and `restoreState = true` (`[verified]` in `MainScreen.kt`), so a saved tab's back stack entry keeps its ViewModelStore `[unverified]`, meaning a hidden Stopwatch ViewModel could keep ticking on the Alarms tab. Battery and jank, not correctness, but it is a plan-level contradiction.

**F5 (medium-high): migration blast radius with no test.** A schema mismatch between the hand-written `CREATE TABLE` and the generated entity throws on first database open. That breaks alarms for every upgrading user, not just the stopwatch. ARCHITECTURE.md already records a past identity-hash crash. The repo has `exportSchema = false`, no Room testing artifact, no Robolectric, and no `androidTest` tests (`[verified]` by grep of `build.gradle.kts` and `libs.versions.toml`). The plan's "unit-test repository where JVM-friendly (fakes)" cannot cover the migration. The only real check is install v28 with data, then install v29 over it, which the plan does not list.

**F6 (medium): `BootReceiver` coupling and a redundant mechanism.**

- `BootReceiver` is the only path that reschedules alarms after reboot. Alarms, timers and a new stopwatch branch share one `try`; the first exception skips the rest. If the stopwatch branch is added before or inside the same block as alarms, a stopwatch bug (including a Room error) can prevent alarm rescheduling. Alarm firing is the product's core promise.
- The receiver also gets `TIME_SET`. If the stopwatch branch reuses `TimerClockEvents.reconciles(action)`, a clock change clears a Running stopwatch. That contradicts the spec's "wall-clock changes do not stretch or shrink elapsed time".
- After a reboot the old process, service and notification are gone anyway. The receiver's only real job is eager row cleanup. The boot-count mismatch check on read already makes the row correct. Spec and plan list both and never say which is authoritative.
- The plan says "process-start reconcile if boot count mismatches" but names no hook. `LemurLoopApp.onCreate` is main-thread and Room disallows main-thread queries (`allowMainThreadQueries` is absent, `[verified]` by grep). The spec's `bootCount()` is also undefined when unavailable, and the spec does not say whether an unreadable value clears or keeps the session.

### Smaller gaps (each is a silent-skip candidate)

- **Lap cap is a silent no-op.** The Lap button stays enabled at 200 and does nothing. Notification actions are only rebuilt on update, so the shade Lap action also stays. Cap-gating must be in `UiState` and in the notification builder.
- **Service start failure.** If `startForegroundService` throws (background-start rules, missing permission), the plan does not say whether the transition rolls back. It must not: the stopwatch keeps running and only the notification is lost.
- **Notification permission.** POST_NOTIFICATIONS is requested only in onboarding. If denied, an FGS runs invisibly in the system task manager with no shade and no actions. Spec and plan are silent.
- **Process death and force-stop.** The plan says "restore" without defining who re-posts the notification. After a process kill or force-stop, the row says Running but no notification exists until something calls an idempotent `syncNotification()`. If an FGS is kept, `START_STICKY` with a null-intent rebuild from the repository is required `[unverified]` on Android 12+ background-start rules for system restarts.
- **Display format undefined.** Nothing defines output at or above 1 h, 10 h and 100 h, floor vs round for centiseconds, or fit-to-width. Centisecond off-by-one bugs live here. The plan has no formatting function and no table-driven test.
- **Backup restore.** The whole database is backed up and device-transferred (see table). A Running row restored on a new device carries another device's `runStartedElapsedRealtime` and `bootCount`. If the counts happen to match, elapsed is arbitrary or negative. Probability low, effect visible. Cheapest defence: validity checks on read (`now >= runStart`, `bootCount` equal) and `coerceAtLeast(0)` on display. Exclusion from backup would need the session outside `AppDatabase`, which conflicts with the lock.
- **Notification clock source.** `setWhen`/chronometer needs a wall-clock `when`, and the platform maps it to `elapsedRealtime` at inflate time `[unverified]`. A `TIME_SET` after posting could shift the displayed chronometer until the next repost. The model is unaffected. Cheap defence: repost on `TIME_SET` while Running (a different branch from clearing).
- **Plan hygiene.** The plan header slug is "Composer (Cursor agent router)", which is not a model slug per the plan-naming rule. The persona review is four affirming bullets and the Review integration table has a single founder row, so no reliability or failure-mode finding has actually been integrated. The five todos have no ordering for the migration, which should ship alone first.

## Amendments (replacement rules)

**A1. Replace the FGS mechanism. Preferred: ordinary ongoing notification, no FGS.**

- Delete `StopwatchSessionService` and the `dataSync` manifest entry. Add `StopwatchNotificationPort` (post, cancel) implemented in `data` with `NotificationManagerCompat`.
- Running: `setOngoing(true)`, `setUsesChronometer(true)`, `setWhen(wallNow - elapsed)`, category `CATEGORY_STOPWATCH` (`[unverified]` that the compat constant exists at this library version; fall back to `CATEGORY_PROGRESS` or none), actions Pause and Lap as `PendingIntent.getBroadcast` to a non-exported `StopwatchActionReceiver` (`goAsync`, controller call, finish). Paused: no chronometer, frozen formatted text, actions Resume and Reset.
- Add `setDeleteIntent` pointing at the same receiver to re-post if the user swipes it away (Android 14+ allows swiping non-FGS ongoing notifications `[unverified]`; this must be a device-QA gate, not an assumption).
- Add an idempotent `syncNotification()` (post if Running or Paused, cancel if Idle). Call it from `MainActivity.onStart`, the action receiver, and the `BOOT_COMPLETED` branch (cancel).
- Why this still honors the locks: Approach 1's non-negotiables (separate `domain/stopwatch`, Room session, not `CountdownTimer`) are unchanged. The "dedicated FGS" half is a mechanism, and an FGS adds nothing to an `elapsedRealtime` model. A plain notification also survives app process death, while an FGS notification dies with its service.
- Fallback if device QA shows the swipe-and-repost is unacceptable: keep an FGS with type `specialUse`, which has no 6-hour timeout per the Android docs and needs the manifest `PROPERTY_SPECIAL_USE_FGS_SUBTYPE` and a Play declaration. Third choice, only with an explicit product concession: keep `dataSync`, implement `onTimeout` to `stopSelf()` and re-post a plain notification, start it only from direct user taps, and document that stickiness degrades after 6 hours.
- Whatever is chosen, write a JVM test that pins the stopwatch notification id against the five existing ids (2, 111, 220, 221, 222) and name the constant (for example 230), so "must not collide" is a contract.

**A2. Single-writer controller.** `StopwatchController` is `@Singleton`, owns a `Mutex`, and exposes `suspend fun apply(op)` that does the read, transition and write in one critical section (or a DAO `@Transaction`). The caller passes `nowElapsedRealtime` captured at the event origin. The ViewModel, the action receiver and the boot reconcile all use that one instance. JVM test with a fake repository: concurrent Lap and Pause (launch both from a test dispatcher), and double Lap. Do not copy `TimerViewModel`'s per-ViewModel controller.

**A3. Add the deep link as its own task.** Files: `MainActivity.kt`, `MainScreen.kt`, plus either a generalized intent object or a `StopwatchIntents` constant. Replace `openTimerNonce: Int` with a single `openTabRequest` (route plus nonce) so Timer and Stopwatch share one path. Cover cold start (`onCreate`) and `onNewIntent`. Add `stopwatch_settings` to `HomeTabsTest.otherRoutes`. Add a pure test for the intent-to-route decision. Add "tap shade body from cold start lands on Stopwatch" to the device smoke list.

**A4. Replace the tick rule.** Digits are driven by a frame clock inside the digits composable only (for example `withFrameMillis` inside a `LaunchedEffect` keyed on `phase == Running`), reading the pure `elapsedAt(now)`. The ViewModel exposes persisted state only and has no timer loop. Lap list and controls do not recompose per frame. Remove "250 ms if matching timer" from the plan. Add `StopwatchFormat` as a pure function with table-driven tests (0 ms, 999 ms floors to `0.99`, 59 min 59.99 s, 1 h, 99 h and 100 h width, negative clamp to zero).

**A5. Migration gate.** Ship `MIGRATION_28_29`, the entity and DAO as their own first pull request. Mandatory manual gate in the plan: install the baseline v28 build with at least one alarm and one timer, then install the branch build over it, then confirm alarms and timers load and the stopwatch tab opens. Record the exact `CREATE TABLE` against the entity's column list in the pull request description. Fix the plan wording to the three real registration points plus the entity list and the DAO provider. Optionally turn on `exportSchema` in a separate change; do not bundle it.

**A6. Boot handling.** Make boot-count validation the authoritative path in the repository read (`current()` returns Idle and clears the row if mismatch or `now < runStart`). Define `bootCount()` unavailable as "cannot validate, apply `now >= runStart` only", not "mismatch". The `BOOT_COMPLETED` branch only cancels the notification and eagerly clears. Put that branch last, in its own `runCatching`, and only for `ACTION_BOOT_COMPLETED`. Add a JVM test that `TIME_SET` does not clear the stopwatch.

**A7. Lap cap in state.** `UiState.canLap = phase == Running && laps.size < MAX_LAPS`. The notification builder omits the Lap action at cap, and the controller refuses it in the transition (already in the plan). Test all three.

**A8. Failure semantics.** Notification post failure never rolls back a transition. If notifications are denied, the in-app screen is the only surface and no banner is shown in V1 (record this as a decision, not an accident).

**A9. Docs and QA.** Add stopwatch device QA to `docs/agents/MANUAL-DEVICE-QA.md` (where Timer QA lives) rather than only to the spec. Add an OPEN-THREADS line for any unverified device behaviour. Fix the plan slug. Add the persona-review failure-mode findings to a real Review integration table.

## Risks and unknowns (including to my own recommendation)

- My preferred A1 depends on Android 14+ behaviour for dismissing non-FGS ongoing notifications and for `deleteIntent` firing. I could not verify either from the fetched pages. If both behave worse than I expect on real devices, `specialUse` is the better answer, and it costs a Play Console declaration.
- The 6-hour limit applies when the app is in the background and resets when the user brings it to the foreground. Most real stopwatch sessions are short, so F1 is rare in frequency. I rate it blocking because the failure is a crash or a broken lock, not a cosmetic glitch, and it is cheap to avoid now and expensive after release.
- F4's "hidden ViewModel keeps ticking" depends on how Navigation 2.5.1 retains saved back-stack entries. I did not verify it. The contradiction between "1/100 s" and "100 or 250 ms" does not depend on it.
- The backup-restore race and the chronometer wall-clock drift are real but low-probability. I included them because the plan is silent, not because they should block.
- I did not run the app or any build. No device behaviour in this review is observed.

## What I would need to be wrong

- **On F1 and A1.** Evidence that stopwatch sessions are short enough that the timeout never fires in practice, plus a Play Console precedent that `dataSync` is accepted for this use. Even then the plan should at least implement `onTimeout`, so the crash path is closed. If the founder's reading of the Approach 1 lock is "must be an FGS" as a product promise (un-swipeable on every Android version), then A1's preferred option is out and `specialUse` is the answer, not `dataSync`.
- **On F3.** If the implementer makes the controller a singleton with a lock on their own, the finding is moot. It stays a plan gap because nothing says so.
- **On F2.** If the founder accepts that a notification tap simply opens the app on whichever tab was last open, the deep link can be dropped. The spec says otherwise.
- **On F5.** If a migration test harness is added elsewhere before this work, the gate becomes automatic.
- **Strongest argument against adopting at all.** The locks are fine, and a reject would be an over-reaction: every defect above has a local amendment and none requires reopening the locks. A plain "adopt" would be wrong because F1 contradicts a lock after six hours.

## Open questions for the human

1. Is the "dedicated FGS" part of Approach 1 a product requirement (the notification must be un-swipeable on all supported Android versions) or an implementation choice? If it is a requirement, the answer is `specialUse` with a Play declaration, and A1's no-FGS option is out. If it is a choice, the no-FGS option is cheaper and has no timeout.
2. When the system or user removes the notification while the stopwatch is still Running (6-hour limit under `dataSync`, force-stop, notification permission denied), is it acceptable that the in-app tab is the only surface until the app is opened again?
3. Should a Paused session with laps be restorable from a cloud or device-transfer backup onto a new device, or must it always arrive Idle? This decides whether the session needs to live outside `AppDatabase`.
4. Is a silent no-op at the 200-lap cap acceptable, or should the Lap control show a disabled state and the shade drop the action? I assumed disabled and dropped (A7).
