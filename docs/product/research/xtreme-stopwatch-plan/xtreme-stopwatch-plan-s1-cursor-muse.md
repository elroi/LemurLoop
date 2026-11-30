---
agent: cursor-muse
model: muse-wonder-1.0-high
stage: 1
task_id: xtreme-stopwatch-plan
date: 2026-11-30
baseline_commit: b499b3bb87532c36f97492d81aa8eafeb883f338
independence: confirmed
inputs_consulted:
  - tmp/.multi-agent-convergence-protocol.md
  - app/src/main/AndroidManifest.xml
  - app/src/main/java/com/elroi/lemurloop/data/local/AppDatabase.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/Converters.kt
  - app/src/main/java/com/elroi/lemurloop/di/AppModule.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/HomeTab.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/Screen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/HomeTabsTest.kt (app/src/test)
  - app/src/main/java/com/elroi/lemurloop/receiver/BootReceiver.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/AppDataRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/TimerDataWiper.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/TimerRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/TimerSettingsRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/TimerSettingsDataStore.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/CountdownTimer.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerTransitions.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerSettings.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerLayoutRules.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerRingPorts.kt
  - app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsSearch.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsSearchLabels.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsScreen.kt (search-event branch only)
  - app/src/test/java/com/elroi/lemurloop/ui/screen/settings/SettingsSubScreenRoutesTest.kt
  - app/src/main/java/com/elroi/lemurloop/service/SleepTrackingService.kt
  - app/src/main/java/com/elroi/lemurloop/service/TimerRingService.kt (foreground promotion only)
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerControls.kt
  - app/src/main/java/com/elroi/lemurloop/LemurLoopApp.kt
  - app/src/main/java/com/elroi/lemurloop/MainActivity.kt
  - docs/HEBREW-TRANSLATION-GLOSSARY.md (Stopwatch row, via search)
  - AGENTS.md (workspace rules, loaded in session context)
---

# Recommendation

**Adopt with amendments.** The locked product shape (one stopwatch, Approach 1, Room 29, separate foreground service) is sound and matches the codebase's Timer precedent. Do not start Task 1 until amendments A1–A6 below are folded into the plan as replacement rules: the plan as written (a) cannot deliver its own sticky-notification content tap, (b) silently breaks the settings-search row it promises, (c) contradicts the 1/100 s spec with its own tick rate, and (d) leaves process-death restore, reboot race, and concurrent-writer behaviour unspecified in ways that will fail on device exactly where the manual checklist claims to test them. None of these requires reopening a product lock; all are mechanism gaps.

Independence note: no file under `docs/product/research/xtreme-stopwatch-plan/` existed when I checked (empty directory) `[verified]`, and I read no peer pass for this task. One early workspace-wide search returned snippets of an unrelated earlier research task (timer voice cues); I did not open those files and used none of their content — every claim below is from files listed above.

# Reasoning — what I verified in the baseline

| Plan/spec claim | Verdict |
|---|---|
| Room is version 28, bump to 29 with `MIGRATION_28_29` | Correct. `@Database(..., version = 28)` and `MIGRATION_27_28` in [AppDatabase.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/local/AppDatabase.kt); migrations registered only in `AppModule`'s `addMigrations(...)` — I found no test helper listing migrations `[verified]`, so "register in all three places" is really two places plus the `@Database` entity list. Harmless, but the plan should not send the implementer hunting for a third list that does not exist. |
| `HomeTabRoute` named slots; Stopwatch tab is `Unavailable` today | Correct. [HomeTab.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/navigation/HomeTab.kt) has `AlarmList, Timer, Unavailable`; [LemurLoopNavGraph.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt) shows the trailing-lambda trap is real (comment: "a trailing lambda would bind to `timer`"). Plan's named-slot rule is right. |
| Foreground Service (FGS) type `dataSync` "already permitted" | Half true. `FOREGROUND_SERVICE_DATA_SYNC` is declared and `SleepTrackingService` already uses `dataSync` `[verified]` in [AndroidManifest.xml](../../../../app/src/main/AndroidManifest.xml). But permission existing ≠ type appropriate; see F4. |
| Notification id must avoid 111 / timer / sleep ids | Correct but unpriced. Taken ids: alarm `111` `[verified]`, sleep `2` (`startForeground(2, ...)` in SleepTrackingService) `[verified]`, timer finished `220`, timer ring `221`, timer voice cue `222` `[verified]`. The plan never assigns the stopwatch an actual number; see F5. |
| Wipe path "next to `TimerDataWiper`" | Correct shape. `AppDataRepositoryImpl.wipeAll()` calls `timerDataWiper.wipe()` then clears alarms/sleep/settings `[verified]`; a `StopwatchDataWiper` (or extending that call) fits. |
| BootReceiver clears on `BOOT_COMPLETED` | Receiver exists, handles `BOOT_COMPLETED` + `TIME_SET`, uses `goAsync()` + IO coroutine `[verified]`. Two traps inside it the plan does not mention; see F2. |
| Glossary has Stopwatch = סטופר | Correct `[verified]`. |
| Timer tick precedent | `TimerViewModel` ticks at 250 ms `[verified]`. Fine for whole-second countdowns; fatal for centiseconds; see F1. |

# Findings

### F1 — The plan's tick rate contradicts the spec's 1/100 s digits (verified internal contradiction)
Spec: "Digits show total elapsed to **1/100 s**." Plan Task 4: "tick ~100ms while Running (or 250ms if matching timer)."
Concrete failure: at a 100 ms tick the hundredths digit only ever shows 0; at 250 ms the display updates four times a second. Either way the shipped screen visibly does not do what the spec's first UI sentence promises, and no JVM test in the plan would catch it (the plan tests `elapsedAt`, not render cadence). This is the Timer precedent being copied past its validity: `formatCountdown` in [TimerLayoutRules.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/timer/TimerLayoutRules.kt) deliberately rounds to whole seconds, so "matching timer" is the wrong anchor entirely.

### F2 — Reboot clear has a race and a negative-elapsed window the plan does not close (verified mechanism gap)
The plan's reboot story is: BootReceiver clears on `BOOT_COMPLETED`; process-start reconcile compares boot count. Three concrete failures:
1. **Negative elapsed.** After reboot, `elapsedRealtime` restarts near zero while the stored `runStartedElapsedRealtime` may be hours. Any read before reconcile computes `accumulated + (now − runStarted)` as a large negative. The spec's `elapsedAt` formula has no `coerceAtLeast(0)` and no `runStarted > now ⇒ invalid` rule. If reconcile is "helper called somewhere" rather than a gate before first render, the user sees a negative or clamped-wrong time, and a Lap tap in that window persists a negative split.
2. **`TIME_SET` trap.** The existing receiver reconciles timers on **both** `BOOT_COMPLETED` and `TIME_SET` (`TimerClockEvents.reconciles`) `[verified]`. Wall-clock changes must *not* clear an elapsedRealtime-based stopwatch — that is the spec's own time-model claim. A naive "extend BootReceiver" edit that hooks the stopwatch clear into the existing combined branch would clear the stopwatch whenever the user changes the clock. The plan says "on BOOT_COMPLETED" but never warns that the receiver's existing control flow merges the two actions.
3. **Boot-count source unspecified.** The plan invents `bootCount()` on a clock port but never says where boot count comes from on Android, what permission/availability constraints it has across API 26–35 (minSdk 26, targetSdk 35 `[verified]`), or what happens when it is unavailable. There is a strictly simpler in-repo-consistent detector the plan ignores: `runStartedElapsedRealtime > nowElapsedRealtime` (or stored boot-time epoch mismatch) is itself proof of reboot for a Running session, needing no platform counter. The plan should either lock the boot-count source with a fallback or adopt the monotonic-comparison rule — currently it locks neither while promising JVM tests for "boot-count mismatch."

### F3 — "Content tap opens the Stopwatch tab" has no mechanism, and the plan's file map omits the files that implement the Timer equivalent (verified omission)
This is not a `PendingIntent.getActivity(MainActivity)` one-liner in this app. The Timer precedent required three coordinated pieces: an intent contract (`TimerAlarmIntents.wantsTimerTab` / `EXTRA_OPEN_TIMER_TAB`), `MainActivity.noteTimerTabRequest` bumping a nonce in both `onCreate` and `onNewIntent`, and `MainScreen(openTimerNonce = …)` reacting to it `[verified]` in [MainActivity.kt](../../../../app/src/main/java/com/elroi/lemurloop/MainActivity.kt). A bare activity intent reopens the app at whatever the locked start route/tab session state gives — i.e., the tap lands on Alarms and the smoke test "shade → open" passes while never opening Stopwatch. The plan's file map lists no `MainActivity.kt`, no `MainScreen.kt`, no stopwatch intent-contract file. Concrete failure: V1 ships, minimum smoke says "open → (Stopwatch)", tester's tap lands on the previous tab, finding is filed as flaky navigation.

### F4 — `dataSync` is the wrong-typed long-running FGS, and "process death restore" is asserted without a restarter (partially verified; platform behaviour unverified)
Two distinct problems:
1. **Type fitness `[unverified platform claim]`:** on current Android versions the `dataSync` foreground-service type carries background-start and duration/timeout restrictions and Play-policy scrutiny for apps whose service does no data synchronization; a stopwatch session can legitimately run for many hours (an overnight paused-then-resumed run, a multi-hour race). The plan's only mitigation is one line in Post-delivery ("Play FGS policy if `dataSync` is challenged") — deferring the central platform risk of the design to after it ships. The plan must state, before Task 3: the `startForeground(id, notification, type)` overload pattern (the codebase already does this conditionally in `TimerRingService.promoteToForeground` `[verified]`), what happens when the type's limits bite mid-run, and why `dataSync` rather than a justified alternative.
2. **Nobody restarts the service after process death `[verified gap]`.** The plan says Controller starts the service on Running/Paused — but the Controller is invoked from the ViewModel/UI path. If the system kills the process while Running (the exact scenario "survive process death" promises), the FGS dies with it; nothing in Tasks 1–5 re-creates it until the user happens to reopen the app. Elapsed time still reads correctly on reopen (monotonic clock survives process death), so the failure is silent: the sticky notification — a locked product feature — is simply absent for the whole killed interval, and notification Pause/Lap are gone too. The spec's own manual checklist ("process kill restores session") would pass on time display while the notification promise fails. The plan needs a service-side rule: `START_STICKY` + on (re)start, read the persisted session and re-promote/re-post or stop-self if Idle — plus who starts the service on process start (`LemurLoopApp.onCreate` currently starts nothing `[verified]`).

### F5 — Notification identity, channel importance, and concurrency are left as adjectives, not values (verified)
- **No id locked.** "must not be 111, timer ring, timer finished, timer voice cue, or sleep" with no chosen number invites a collision (e.g. `2` would silently replace the sleep-tracking notification; `22x` neighbours invite off-by-one). Timer code locks ids as named constants (`TimerFinishedNotification.ID = 220` etc.) `[verified]`; the plan should do the same and unit-assert inequality, as the plan's own test list does not currently include such a test.
- **"low/default importance"** is a soft option, not a lock. Default importance for an ongoing, frequently-reposting notification risks audible/heads-up behaviour the spec elsewhere forbids ("no sound"). Lock one value.
- **Concurrent writers, no serialization.** Session mutations can arrive simultaneously from: UI (Play/Pause/Lap/Reset), notification actions (service), BootReceiver (clear), and wipe-all. All do read–transition–write against a single Room row. Pure transitions "refuse invalid" does not help when two Running-readers race (UI Lap and shade Pause both read Running; last write wins; the lap or the pause silently vanishes). The plan assigns no single-writer discipline (e.g. one `Mutex`-guarded controller method through which *every* mutation, including service and boot paths, must pass). This is the stopwatch analogue of the repo's known "arm/cancel sites multiply" lesson, and it is cheapest to lock now.

### F6 — Settings search will silently do nothing as planned (verified omission)
Per the repo's own warning, a registry row alone is a silent no-op. Verified chain for a new sub-screen: registry item in [SettingsSearch.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsSearch.kt) **+** title/description in [SettingsSearchLabels.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsSearchLabels.kt) **+** a branch in `settingsSubScreen()` **+** a branch in `SettingsScreen`'s `OpenSubScreen` handler, where `null -> Unit` `[verified]` — plus a new `onNavigateToStopwatchSettings` parameter threaded from `LemurLoopNavGraph`'s Settings composable. The plan's file map names `SettingsSearch.kt`, "labels", and the routes test, but **not** `SettingsScreen.kt` and not the Settings-screen navigation parameter. As scoped, Task 4 can complete with every listed test green except the routes test — which the plan does list, and which would in fact go red (`everySubScreenRoute_isHandled` asserts every registry route resolves) `[verified]` — so this is catchable, but only if the implementer treats that red as a file-map gap rather than "fixing" the test. The plan should name `SettingsScreen.kt` explicitly.

### F7 — Soft optionality left in the persistence layer (plan-quality defect)
"Laps stored as a structured column (JSON string **or** TypeConverter list)" resolves neither option, in a repo where the only existing converters are `LocalDateTime` ones `[verified]` and where a hand-written `CREATE TABLE` in the migration must match Room's expected schema exactly or the app crashes on upgrade (the repo has already lived a colliding-migration incident, per AGENTS.md). With `exportSchema = false` there is no checked-in schema to diff against, so the JSON-string choice (plain `TEXT` column, no converter registration, deterministic migration SQL) is materially safer and JVM-testable. The plan should lock it, cap the stored JSON by construction (200 laps), and state what happens on unparseable stored JSON (treat as Idle? drop laps?) — a corrupted-row rule the plan omits entirely. Same class of soft option elsewhere: "fixed id `1` **or** upsert-one", "low/default", "~100ms (**or** 250ms)". Each is execution debt handed to the implementer.

### F8 — Smaller verified gaps worth one line each in the plan
- **Keep-screen-on mechanism already exists** as `KeepTimerScreenOn` (0.dp `AndroidView` with `keepScreenOn = true`) in [TimerControls.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerControls.kt) `[verified]`. Reuse/generalize it; the plan invents the feature without citing the precedent, and its gate must be `visible && Running && setting on` — pausing must release the screen lock immediately (spec says only while Running; plan's UiState tick wording does not state the release condition).
- **Digits LTR in Hebrew:** precedent is `CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr)` around `TimerDigits` `[verified]`; cite it rather than re-deriving.
- **Wipe must stop the FGS *before* clearing**, and `TimerDataWiper` shows wipe also has service-stop and grant-release side effects `[verified]`; plan says "stop session service, clear row, clear settings" but Task 2 scopes the service port to Task 3 — ordering dependency between tasks is unstated (Task 2's wipe cannot be tested end-to-end before Task 3 exists; sequence or stub explicitly).
- **`POST_NOTIFICATIONS`:** requested only in onboarding `[verified]`; if denied/skipped, the FGS still runs but the sticky shade is invisible on Android 13+. The plan should state the accepted behaviour (feature silently degraded) rather than letting smoke-test failure discover it.
- **Lap-at-cap feedback:** spec allows silent no-op, but with the Lap button still visibly enabled; acceptable per lock, yet the plan should at least disable the Lap control at 200 so the refusal is discoverable. (Product-lock-compliant; mechanism only.)

# Amendments (concrete replacement rules for the plan)

- **A1 (fixes F1).** Replace "tick ~100ms (or 250ms if matching timer)" with: *while the Stopwatch tab is visible and phase is Running, recompose the digits at ≤20 ms cadence (or on animation frame); when not visible or not Running, no ticking loop runs. Add a JVM test for the formatter: `formatStopwatch(61_234) == "01:01.23"` (exact truncation rule — floor, not round — stated in the spec).* Also lock the format for ≥1 h (`HH:MM:SS.cc`) and for the Paused notification text (same formatter).
- **A2 (fixes F2).** State three rules in the spec's Time model section: (1) `elapsedAt` clamps at 0 and treats `runStartedElapsedRealtime > now` as *invalid session → Idle*; (2) process-start reconcile runs before the first session read that UI can render (name the call site — ViewModel init or `LemurLoopApp` — not "process start" in the abstract); (3) the stopwatch boot-clear hooks **only** `BOOT_COMPLETED`, never the `TIME_SET` branch. Lock the boot source: either `Settings.Global` boot count with the monotonic-comparison as fallback, or drop boot count and use the monotonic rule alone — but the JVM "boot" tests must test the rule actually shipped.
- **A3 (fixes F3).** Add to the file map: a `StopwatchIntents` contract (domain), `MainActivity.kt` (nonce in `onCreate`/`onNewIntent`), `MainScreen.kt` (stopwatch nonce parameter mirroring `openTimerNonce`). Add a JVM test for the intent contract mirroring the timer-tab tests, and change minimum smoke wording to "shade tap lands on the Stopwatch tab with the session showing."
- **A4 (fixes F4).** Before Task 3, add a short FGS decision note to the plan: chosen type, the typed `startForeground` overload, expected behaviour at platform duration/background limits, and the restart contract — *service is `START_STICKY`; every `onStartCommand` (including null intent) loads the persisted session, re-promotes with the correct phase notification if Running/Paused, and stops itself if Idle.* Add `LemurLoopApp`/process-start handling (or explicitly accept and document the "notification absent until next open" degradation — but then strike "sticky" from the process-death promise in the spec so the checklist tests the real claim). Device smoke must include "swipe away / force-stop-adjacent kill while Running → notification returns without opening the app" *or* the accepted-degradation wording.
- **A5 (fixes F5).** Lock `StopwatchNotification.ID = 223` and `CHANNEL_ID = "stopwatch_session"`, importance `LOW`, silent; add a unit test asserting the id differs from 111, 2, 220, 221, 222. Add the single-writer rule: *all session mutations (UI, notification actions, boot clear, wipe) go through one serialized controller entry (e.g. Mutex-guarded); service and receiver never write the repository directly.* Add a JVM test that concurrent pause+lap applies exactly one (or both in a defined order — but define it).
- **A6 (fixes F6).** Add `SettingsScreen.kt` (+ its new navigation parameter and the `LemurLoopNavGraph` Settings call site) to the Task 4 file map, and keep `SettingsSubScreenRoutesTest` as the locking test.
- **A7 (fixes F7).** Lock laps storage as a JSON string in a `TEXT` column; lock the row as fixed primary key `1`; state the corrupt-JSON rule (unparseable row → session treated as Idle and row rewritten on next mutation); write the migration `CREATE TABLE` to match the entity field-for-field and add a migration/round-trip test with a fake or in-memory Room where JVM-feasible.
- **A8 (fixes F8).** Cite `KeepTimerScreenOn` and `TimerDigits` as the reuse precedents; state keep-screen-on releases on pause/tab-leave/setting-off; state wipe ordering (stop service port first) and the Task 2↔3 dependency; state the `POST_NOTIFICATIONS`-denied degradation explicitly; disable Lap at cap.
- **A9 (scope hygiene).** The plan's "register ×3" for migrations should read "entity list in `@Database` + `addMigrations` in `AppModule`" — verified there is no third registry `[verified]`; keeping a phantom third place invites a future agent to invent one.

# Risks and unknowns

- **My biggest uncertainty is platform, not repo.** The `dataSync` duration/Play-policy exposure (F4.1) is stated from Android platform knowledge, not verified against current documentation in this pass `[unverified]`. If current policy treats an ongoing-timer `dataSync` FGS benignly, A4 shrinks to just the restart contract — which stands on repo evidence alone.
- **Boot-count availability** across API 26–35 is likewise unverified here; A2 is written to survive either answer by preferring the monotonic rule.
- I did not verify AVG's Xtreme behaviour (notification actions, chronometer) against any external source; I treated the spec's account of it as the locked product input, per instructions.
- Room migration correctness (exact column types vs. generated schema) cannot be fully verified from source reading with `exportSchema = false`; A7's round-trip test is the mitigation, and ultimately only a device/upgrade test proves it.

# What would need to be true for me to be wrong

- If the team is content for "1/100 s" to mean "the stored value has centisecond precision" while the visible digits update at 100–250 ms, F1 collapses — but then the spec sentence should be rewritten, because users will read the frozen hundredths digit as a bug.
- If process-death in the target usage realistically only happens when the user next opens the app anyway (alarm-clock usage pattern: morning interaction, not all-day timing), the F4.2 restart gap matters less; the honest fix is then to soften the spec's "sticky … survive process death" wording, which is a founder-visible change, not a silent implementer choice.
- If a single-writer race (F5) is judged unreachable because notification actions and UI cannot truly overlap in human time, the Mutex rule is cheap insurance anyway; I would drop it only with a written argument, not by default.
- If `SettingsScreen.kt` was intended to be covered by "labels" in the file map, F6 is a wording fix (A6) rather than a scope gap — the test listed in the plan would force the right files to be touched either way.

# Open questions for the human (answers change the work)

1. **FGS type decision:** is `dataSync` a deliberate, policy-checked choice for a potentially multi-hour stopwatch, or should the plan evaluate the alternative type/justification before Task 3? (Changes Task 3 scope and the hardening backlog entirely.)
2. **Process-death promise:** must the sticky notification *return on its own* after a system kill (requires A4's restart contract), or is "correct time + notification restored on next app open" the accepted V1 meaning of "survive process death"? (Changes whether `LemurLoopApp`/service-restart work is in V1.)
3. **Boot detection:** boot count via platform counter, or the monotonic `runStarted > now` rule alone? (Changes the clock port, the JVM tests, and F2's edge cases.)
4. **Elapsed overflow/format ceiling:** is there a maximum display (e.g. 99:59:59.99) at which the stopwatch auto-pauses or keeps counting, and what does the notification chronometer show past it? (The spec is silent; Timer has `MAX_DURATION_MILLIS` as precedent for locking one.)
