---
agent: antigravity
model: Gemini 4 Neon (High)
stage: 1
task_id: list-chrome-consistency
date: 2026-12-13
baseline_commit: 4261d71788006313b812a4d60d8a447a46e59acd
independence: confirmed
inputs_consulted:
  - tmp/.multi-agent-convergence-protocol.md
  - AGENTS.md
  - docs/agents/ARCHITECTURE.md
  - docs/HEBREW-TRANSLATION-GLOSSARY.md
  - gradle/libs.versions.toml
  - app/build.gradle.kts
  - app/src/main/java/com/elroi/lemurloop/di/AppModule.kt
  - app/src/main/java/com/elroi/lemurloop/ui/MainScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/Screen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/HomeTab.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmsAddSpeedDial.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmListScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmDetailScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmCreationWizard.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/QuickAlarmSettingsScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/AlarmViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/domain/model/Alarm.kt
  - app/src/main/java/com/elroi/lemurloop/domain/buddy/AlarmBuddyLifecycleNotifier.kt
  - app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsManager.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/AlarmRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/dao/AlarmDao.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerKeypadScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerFocusScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerSettingsScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerControls.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/TimerViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerListController.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerLayoutRules.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerCreation.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/CountdownTimer.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchDetailScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchSettingsScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/StopwatchViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchController.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchModels.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchTransitions.kt
  - app/src/main/java/com/elroi/lemurloop/domain/repository/StopwatchRepository.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/dao/StopwatchSessionDao.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/entity/StopwatchSessionEntity.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/reminder/ReminderListScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/reminder/ReminderEditorScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/reminder/ReminderChrome.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/reminder/ReminderAboutPriorityScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/ReminderListViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/ReminderEditorViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/domain/reminder/Reminder.kt
  - app/src/main/java/com/elroi/lemurloop/domain/reminder/ReminderArming.kt
  - app/src/main/java/com/elroi/lemurloop/domain/reminder/ReminderFireHandler.kt
  - app/src/main/java/com/elroi/lemurloop/domain/reminder/ReminderOccurrenceCalculator.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/ReminderRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/ReminderDataWiper.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/dao/ReminderDao.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/entity/ReminderEntity.kt
  - app/src/main/res/values/strings.xml
  - app/src/main/res/values-he/strings.xml
  - app/src/main/res/values-iw/strings.xml
  - app/src/test/java/com/elroi/lemurloop/domain/timer/TimerListControllerTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchControllerTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/viewmodel/ReminderListViewModelTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/viewmodel/ReminderEditorViewModelTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/viewmodel/StopwatchViewModelTest.kt
  - app/src/test/java/com/elroi/lemurloop/data/repository/StopwatchDataWiperTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/screen/alarm/AlarmDetailVibrationLoadTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/navigation/HomeTabsTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/navigation/ReminderRoutesTest.kt
  - app/src/test/java/com/elroi/lemurloop/HebrewResourceParityTest.kt
---

# Review: List-Chrome Consistency Plan (Stage 1)

## Recommendation

**Adopt with amendments.** Do not reopen any of the six founder locks — all six are sound and achievable cleanly on the baseline commit (`4261d71788006313b812a4d60d8a447a46e59acd`). However, executing the embedded `grok-4.7` plan as written introduces **five high-severity functional, data-loss, or lock-violation defects** and omits required ViewModel, Data Access Object (DAO), Dependency Injection (DI), string-resource, and accessibility work across Alarm, Timer, Stopwatch, and Reminder. Apply the ten concrete amendments below before implementation starts.

---

## Reasoning: Verified Findings Against Baseline Code

Every codebase claim below is verified directly against commit `4261d71788006313b812a4d60d8a447a46e59acd` and marked `[verified]`.

### Finding 1 (Critical — Data Loss): Copying the Floating Action Button (FAB) save path in `AlarmDetailScreen` silently drops `aiPersona` and mutates `isEnabled` / blank buddy fields

- **Plan text:** *"One top-bar **Save** builds the alarm the way the FAB does today (`label.takeIf { it.isNotBlank() }`, and the vibration, math, and snooze fields the bottom button currently drops)."*
- **Code verification:**
  - In [AlarmDetailScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmDetailScreen.kt), the checkmark FAB save builder (`lines 461-501`) **omits `aiPersona` completely** `[verified]`, whereas the bottom Save button (`lines 1223, 1256`) passes `aiPersona = aiPersona` `[verified]`.
  - The FAB save builder (`lines 467-469`) passes `buddyName = if (buddyEnabled) buddyName else null`, `userName = if (buddyEnabled) buddyUserName else null`, and `buddyMessage = if (buddyEnabled) buddyMessage else null`, persisting empty strings `""` instead of `null` when left blank `[verified]`. The bottom button (`lines 1212-1214`) normalizes with `.ifBlank { null }` `[verified]`.
  - The FAB save builder (`line 500`) hardcodes `isEnabled = true` even when editing an existing disabled alarm `[verified]`, whereas the bottom button (`lines 1203-1236`) preserves `currentAlarm.isEnabled` on edits and defaults to `true` on new alarms via [Alarm.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/model/Alarm.kt) `line 10` `[verified]`.
  - Meanwhile, the bottom Save button (`lines 1203-1268`) indeed drops `vibrationPattern`, `vibrationCrescendoStartGapSeconds`, `mathProblemCount`, `mathGraduallyIncreaseDifficulty`, `smileFallbackMethod`, `isSnoozeEnabled`, and (for new alarms) `isSmoothFadeOut` `[verified]`.
- **Concrete failure:** User opens [AlarmDetailScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmDetailScreen.kt), selects a per-alarm Artificial Intelligence (AI) persona override (e.g., `ZEN`), and taps top-bar **Save** → if implemented "the way the FAB does today", `aiPersona` stays `null` on a new alarm (or reverts to the prior stored value on an edit), silently discarding the user's selection. Separately, editing an inactive alarm's label and tapping **Save** unexpectedly re-enables and schedules the alarm.

### Finding 2 (Critical — Lock Violation & Process-Singleton Leaks): `StopwatchDetailScreen` shares `StopwatchViewModel` and `StopwatchController.delete(id)`, triggering a forbidden Undo snackbar on detail delete; `StopwatchController` also lacks `shade.sync` on Undo, wipe/boot cleanup, and repository `delete(id)`

- **Plan text:** *"Editor delete confirms, and does not offer Undo. Alarm editor trash and Stopwatch detail **Delete** gain that dialog."* and *"Undo in `StopwatchController.kt`, using a plain `delete` after the original row is back so the reseed cannot fire mid-undo."*
- **Code verification:**
  - [StopwatchDetailScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchDetailScreen.kt) (`lines 63-64`) scopes `StopwatchViewModel` to the parent `Screen.Stopwatch.route` back-stack entry, sharing the exact same ViewModel instance with [StopwatchScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchScreen.kt) `[verified]`. Its delete handler (`lines 110-113`) calls `viewModel.delete(session.id)` and then `onBack()` `[verified]`.
  - [StopwatchViewModel.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/viewmodel/StopwatchViewModel.kt) (`line 59`) forwards `delete(id)` directly to [StopwatchController.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchController.kt) (`lines 49-54`) `[verified]`.
  - [StopwatchController.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchController.kt) is a process-wide `@Singleton` provided in [AppModule.kt](../../../../app/src/main/java/com/elroi/lemurloop/di/AppModule.kt) (`lines 384-394`), shared with `StopwatchDataWiper` (`clearForWipe()`) and `StopwatchBootClearCoordinator` (`forceClear()`) `[verified]`.
  - [StopwatchRepository.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/repository/StopwatchRepository.kt) (`lines 6-15`) and [StopwatchRepositoryImpl.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchRepositoryImpl.kt) (`lines 10-46`) **do not expose a plain `delete(id: Long)` method** (only [StopwatchSessionDao.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/local/dao/StopwatchSessionDao.kt) `line 32` has it), and `deleteAndReseedIfLast(id: Long)` (`lines 45-50`) returns `Unit`, not the auto-seeded row's `Long?` identifier `[verified]`. Three test fakes implement `StopwatchRepository`: [StopwatchControllerTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchControllerTest.kt), [StopwatchViewModelTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/ui/viewmodel/StopwatchViewModelTest.kt), and [StopwatchDataWiperTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/data/repository/StopwatchDataWiperTest.kt) `[verified]`.
  - [StopwatchSessionEntity.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/local/entity/StopwatchSessionEntity.kt) (`line 12`) uses `@PrimaryKey(autoGenerate = true)` (SQLite `AUTOINCREMENT`), so an auto-seeded row receives a strictly higher `id` than the deleted row `[verified]`.
- **Concrete failures:**
  1. **Lock violation on detail delete:** User opens `StopwatchDetailScreen`, taps **Delete**, confirms the dialog → `viewModel.delete(session.id)` populates `pendingUndo` on the shared `StopwatchController` → `onBack()` returns to `StopwatchScreen` → `StopwatchScreen` immediately shows an **Undo** snackbar for an editor-confirmed delete, violating *"Editor delete confirms, and does not offer Undo."*
  2. **Resurrection across wipe or boot clear:** User swipes a stopwatch on the list (storing `pendingUndo` in the singleton `StopwatchController`), opens Settings and wipes all data (`clearForWipe()`, `StopwatchController.kt:79-83`) or triggers boot clear (`forceClear()`, `lines 74-77`), returns to Stopwatch → stale `pendingUndo` can resurrect wiped data unless both paths clear undo state.
  3. **Missing Foreground Service (FGS) shade on Undo of Running/Paused stopwatch:** `StopwatchController.delete` calls `shade.sync(repository.getAll())` (`line 52`), cancelling or downgrading notification `223` `[verified]`. The plan never mentions calling `shade.sync(repository.getAll())` (or `StopwatchTransitions.reconcile`) inside `StopwatchController.undo()`, which would leave a restored Running stopwatch missing its notification shade.
  4. **Wrong seed deletion / transient 2-row User Interface (UI) flicker:** Without `deleteAndReseedIfLast` returning the exact `autoSeedId: Long?`, if the user swipes the last stopwatch (creating auto-seed `id = 2`), taps the FAB to add a new idle row (`id = 3`), and taps Undo, a heuristic looking for "any idle row" cannot distinguish `id = 2` from `id = 3`. Also, issuing separate `upsert(snapshot)` then `delete(seedId)` outside a Room `@Transaction` emits a transient two-row list on `observeAll()`, causing visible list flicker.

### Finding 3 (Critical — Lock Violation): The 20-timer FAB cap has no ViewModel method or gate in the plan, so tapping the FAB at 20 timers still opens `TimerKeypadScreen`

- **Plan text:** Locked choices: *"At the 20-timer cap, the existing limit message stays and the FAB does not open another keypad."* Implementation section: *"TimerScreen.kt: FAB, both-direction swipe, snackbar instead of the Undo text button."* (No `TimerViewModel` change, no cap check, no test.)
- **Code verification:**
  - In [TimerScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt) (`lines 72-74`), the current top-bar `+` button unconditionally invokes `onAdd` (`navController.navigate(Screen.TimerNew.route)` in [LemurLoopNavGraph.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt) `line 127`) `[verified]`.
  - In [TimerViewModel.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/viewmodel/TimerViewModel.kt) (`lines 57, 117-121`), `limitReached` is only ever set to `true` after `controller.start(...)` or `controller.duplicate(...)` returns `TimerCommandResult.LimitReached` `[verified]`. There is no method to trigger `limitReached` from the list screen, and [CountdownTimer.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/timer/CountdownTimer.kt) `TimerLimits.MAX_TIMERS` (`20`, `line 31`) is never checked in `TimerScreen` `[verified]`.
- **Concrete failure:** With 20 existing timers (`state.timers.size == 20`, `state.limitReached == false`), tapping the Timer FAB either navigates straight into `TimerKeypadScreen` (violating the founder lock) or, if naively gated on `if (!state.limitReached)`, still opens the keypad on the first tap because `limitReached` starts `false`.

### Finding 4 (High — Concurrency, Accessibility, and Side-Effect Bugs in List Undo): Unconditional `clearUndo()` clobbers consecutive swipes, 5-second hard expiry conflicts with accessibility snackbar timeouts, and Alarm Undo fires spurious buddy Short Message Service (SMS) alerts

- **Plan text:** *"Alarm already re-inserts the same `Alarm` via `addAlarm`. Timer already restores and reschedules inside a 5-second window; snackbar dismiss calls `clearUndo()` so a late tap cannot revive it. Stopwatch and Reminder get the same snapshot window."* Persona notes: *"Undo state stays in the feature controller, not in the composable."*
- **Code verification:**
  - [TimerListController.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/timer/TimerListController.kt) (`lines 20-31, 107-143, 168`) holds a single `pendingUndo` slot with `UNDO_WINDOW_MILLIS = 5_000L` and an unconditional `clearUndo()` `[verified]`. [TimerViewModel.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/viewmodel/TimerViewModel.kt) does not expose `clearUndo()`, only exposes a boolean `undoVisible` (polled every 250 ms at `lines 76-81`), and ignores `TimerCommandResult.UndoExpired` in `run(...)` (`lines 118-121`) `[verified]`.
  - [AlarmListScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmListScreen.kt) (`lines 205-220, 285-300`) holds alarm undo entirely inside a composition-scoped `rememberCoroutineScope()` coroutine with `delay(300)` before `viewModel.deleteAlarm(alarm)`, then calls `viewModel.addAlarm(alarm)` on Undo `[verified]` — contradicting the plan's own Maintainer note that undo state stays in the feature controller.
  - [AlarmViewModel.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/viewmodel/AlarmViewModel.kt) (`lines 75-84`) calls `buddyLifecycleNotifier.onAlarmSaved(previous, alarm)` inside `addAlarm(alarm)` `[verified]`. Because the alarm was deleted from Room, `previous` is `null`, so [AlarmBuddyLifecycleNotifier.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/buddy/AlarmBuddyLifecycleNotifier.kt) (`lines 26-30`) executes `accountabilityManager.sendAlarmLifecycleSetMessage(phone, saved)` whenever `notifyBuddyOnSet && saved.isEnabled` and the buddy is confirmed `[verified]`.
- **Concrete failures:**
  1. **Double-swipe clobber:** User swipes row A (`pendingUndo = A`, Snackbar A opens), then 1 second later swipes row B (`pendingUndo = B`). Dismissing Snackbar A (either by timeout or to show Snackbar B) invokes unconditional `clearUndo()`, setting `pendingUndo = null` while Snackbar B is on screen → tapping **Undo** on Snackbar B silently fails and permanently loses row B.
  2. **Stale `LaunchedEffect(undoVisible)`:** Driving the snackbar from a boolean `undoVisible` fails to re-trigger when row B is swiped while `undoVisible` is already `true` from row A.
  3. **Accessibility timeout mismatch:** On Android with TalkBack, Switch Access, or Accessibility Timeout (10 s / 30 s) enabled, `SnackbarDuration.Short` stays visible past 5 seconds (and `SnackbarDuration.Long` is 10 seconds for all users). Tapping the visible **Undo** button at `t = 6s` hits `UndoExpired`, silently doing nothing and losing the item.
  4. **Alarm tab-switch abort & spurious buddy SMS:** Switching bottom tabs within 300 ms of swiping an alarm cancels `AlarmListScreen`'s `rememberCoroutineScope()` before `viewModel.deleteAlarm(alarm)` runs, leaving the swiped alarm undeleted. When an enabled alarm with `notifyBuddyOnSet = true` and a confirmed buddy is swiped and undone via `addAlarm(alarm)`, LemurLoop sends a duplicate "alarm set" SMS to the accountability buddy.

### Finding 5 (High — Editor Bugs & Omitted ViewModel Layer): `AlarmDetailScreen` shows Trash on New Alarm, trips a false Discard dialog on untouched New Alarm, and crowds its top bar; `ReminderEditorViewModel` has no `delete()` or `ReminderScheduler`

- **Code verification:**
  - **Trash on New Alarm:** [LemurLoopNavGraph.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt) (`lines 64, 208, 238`) navigates to `Screen.AlarmDetail.createRoute("")`, passing `alarmId = ""` (non-null empty string) for a new alarm `[verified]`. While [AlarmDetailScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmDetailScreen.kt) uses `alarmId.isNullOrBlank()` for loading (`line 276`) and title (`line 427`), `line 442` checks `if (alarmId != null)` — rendering the Trash icon on **New Alarm** `[verified]`.
  - **False Discard dialog on untouched New Alarm:** [AlarmViewModel.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/viewmodel/AlarmViewModel.kt) (`lines 49-50`) initializes `defaultAlarmSettings` with `AlarmDefaults()`, where `mathProblemCount = 1` ([SettingsManager.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsManager.kt) `line 178`), whereas `alarmDefaultsFlow` defaults `mathProblemCount` to `3` (`SettingsManager.kt:493`) `[verified]`. In `AlarmDetailScreen.kt` (`lines 339-379`), frame 1 captures `initialState` with `mathProblemCount = 1`; milliseconds later DataStore emits `mathProblemCount = 3` and mutates local state while `if (initialState == null)` skips updating `initialState` `[verified]`. Previously toolbar back bypassed `showDiscardDialog` (`line 429`), hiding this bug on toolbar back.
  - **Top-bar crowding in `AlarmDetailScreen`:** `TopAppBar.actions` (`lines 433-450`) currently holds `TextButton("Guided Wizard")` (`"אשף מודרך"` in [values-he/strings.xml](../../../../app/src/main/res/values-he/strings.xml) `line 417`) plus `IconButton(Delete)` `[verified]`. Adding `TextButton("Save")` (`"שמור"`) places three actions alongside Back and `"Edit Alarm"` / `"עריכת שעון מעורר"`. Moreover, `onSwitchToWizard` (`LemurLoopNavGraph.kt:223-227`) always starts a **new** alarm wizard, never editing the open alarm `[verified]`.
  - **Omitted `ReminderEditorViewModel` deletion path:** [ReminderEditorViewModel.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/viewmodel/ReminderEditorViewModel.kt) (`lines 35-40`) injects only `repository`, `arming`, `notifications`, and `savedStateHandle` — it has **no `ReminderScheduler`**, no `delete()` method, and no `deleted` UI state `[verified]`. The plan omits both `ReminderEditorViewModel.kt` and [ReminderEditorViewModelTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/ui/viewmodel/ReminderEditorViewModelTest.kt).
  - **Hilt `@Inject` clock trap on `ReminderListViewModel`:** [ReminderListViewModel.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/viewmodel/ReminderListViewModel.kt) (`lines 25-30`) is `@HiltViewModel @Inject constructor(...)` `[verified]`. Adding a `now: () -> Long = System::currentTimeMillis` parameter directly to that `@Inject` constructor breaks Hilt/Dagger compilation because Dagger cannot inject `Function0<Long>` and ignores Kotlin defaults `[verified]`.
- **Concrete failures:**
  1. Tapping Trash on **New Alarm** opens "Delete Alarm?" for an unsaved alarm.
  2. Opening **New Alarm**, changing nothing, and tapping Toolbar Back pops a spurious **"Discard changes?"** dialog on every fresh install.
  3. On a 360 density-independent pixels (dp) phone in Hebrew, `Edit Alarm` top bar truncates the title against `אשף מודרך` + Trash + `שמור`.
  4. Deleting from `ReminderEditorScreen` without injecting `ReminderScheduler` into `ReminderEditorViewModel` leaves the armed `AlarmManager` trigger live so a deleted reminder still fires.

### Finding 6 (Medium — Incomplete Back-Arrow Audit): Plan misses `AlarmCreationWizard` (`contentDescription = null`) and fails to list five of the six `btn_cancel` screens

- **Plan text:** *"Back arrows on these four features use `btn_back`."* Implementation: *"Back-arrow descriptions in the timer, stopwatch, and quick-alarm screens listed above."*
- **Code verification:** Five of the six `btn_cancel` back arrows were never listed anywhere in the plan, and one Alarm back arrow has `contentDescription = null`:
  1. [TimerKeypadScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerKeypadScreen.kt) `line 76` (`R.string.btn_cancel`) `[verified]`
  2. [TimerFocusScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerFocusScreen.kt) `line 70` (`R.string.btn_cancel`) `[verified]`
  3. [TimerSettingsScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerSettingsScreen.kt) `line 69` (`R.string.btn_cancel`) `[verified]`
  4. [StopwatchDetailScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchDetailScreen.kt) `line 88` (`R.string.btn_cancel`) `[verified]`
  5. [StopwatchSettingsScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchSettingsScreen.kt) `line 44` (`R.string.btn_cancel`) `[verified]`
  6. [QuickAlarmSettingsScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/QuickAlarmSettingsScreen.kt) `line 149` (`R.string.btn_cancel`) `[verified]`
  7. [AlarmCreationWizard.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmCreationWizard.kt) `line 270` (`contentDescription = null`) `[verified]`
- **Concrete failure:** Screen readers announce "Cancel" on the unlisted screens if missed, and "Unlabeled button" on `AlarmCreationWizard`'s back arrow.

### Finding 7 (Medium — Shared Swipe Composable Defects & TalkBack Lockout on Timer): Copying `AlarmListScreen` swipe chrome keeps icon bleed-through and wrong drag alignment, and removes the only non-swipe delete paths without adding custom accessibility actions

- **Code verification:**
  - [AlarmListScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmListScreen.kt) (`lines 230-241, 310-321`) checks `dismissState.targetValue` (which remains `Settled` during the first half of a drag, leaving the background transparent and the icon pinned to `CenterEnd` even on a `StartToEnd` drag) and renders the `Delete` icon at rest behind semi-transparent Inactive cards (`surfaceVariant.copy(alpha = 0.5f)` at `line 425`) `[verified]`.
  - Removing Alarm long-press delete and Reminder overflow delete leaves swipe as the only list-level delete; for **Timer**, neither `TimerRowMenu` (`TimerScreen.kt:224-241`) nor [TimerFocusScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerFocusScreen.kt) nor [TimerControls.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerControls.kt) has a Delete control `[verified]`. Compose Bill of Materials (BOM) `2024.10.01` ([libs.versions.toml](../../../../gradle/libs.versions.toml) `line 10`) Material 3 `SwipeToDismissBox` does not auto-expose a TalkBack / Switch Access delete action `[verified]`.
- **Concrete failure:** (a) Inactive alarm cards show the hidden trash icon bleeding through at rest, and dragging from start to end initially shows no red background until passing the commit threshold; (b) TalkBack and Switch Access users have zero way to delete a timer.

### Finding 8 (Medium — FAB Occlusion, Missing `SnackbarHost`, and Missing String Resources)

- **Code verification:**
  - Neither [TimerScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt), [StopwatchScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchScreen.kt), nor [ReminderListScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/reminder/ReminderListScreen.kt) currently passes `snackbarHost` to `Scaffold` `[verified]`.
  - All four lists lack bottom `LazyColumn` content padding to clear a scaffold FAB: `TimerScreen.kt:112` (`vertical = 8.dp`), `StopwatchScreen.kt:152` (`vertical = 8.dp`), `ReminderListScreen.kt:134` (`vertical = 8.dp`), `AlarmListScreen.kt:175` (`16.dp`) `[verified]`. Moving Timer and Stopwatch Add into the FAB will cover the bottom card's controls/overflow menu when scrolled to the bottom.
  - [values/strings.xml](../../../../app/src/main/res/values/strings.xml) and [values-he/strings.xml](../../../../app/src/main/res/values-he/strings.xml) (`values-iw` is byte-identical per [HebrewResourceParityTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/HebrewResourceParityTest.kt) `lines 18-23` `[verified]`) are missing string resources not named in the plan:
    - Stopwatch detail confirm dialog title and body (only `stopwatch_delete` = `"Delete"` exists at `values/strings.xml:758`) `[verified]`.
    - Swipe-deleted snackbar message strings for Timer, Stopwatch, and Reminder (only `alarm_list_deleted` exists at `values/strings.xml:388`) `[verified]`.
    - Exact Hebrew string for `timer_empty`: `alarm_list_empty` is `"אין עדיין שעונים"` (`values-he/strings.xml:392`) while `reminder_list_empty` is `"אין תזכורות עדיין"` (`values-he/strings.xml:869`) `[verified]`; specify `"אין עדיין טיימרים"` explicitly to avoid drift.
  - Removing `MoreVert` from [ReminderListScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/reminder/ReminderListScreen.kt) (`lines 194-213`) leaves `Row` padding at `start = 12.dp, end = 4.dp` (`line 164`), pushing the `Switch` to `4.dp` from the trailing edge `[verified]`.

### Finding 9 (Medium — Stale Documentation Beyond the Two Lines Named in the Plan)

- **Code verification:**
  - [docs/agents/ARCHITECTURE.md](../../../agents/ARCHITECTURE.md) `line 27` still documents `AlarmDetailScreen`'s three save sites (checkmark FAB + bottom Save button) `[verified]`.
  - [docs/agents/ARCHITECTURE.md](../../../agents/ARCHITECTURE.md) `line 55` (Reminders device smoke step 1) still says `"1. Alarms tab → **Add Alarm** → **Reminder**."`, which will no longer exist `[verified]`.
  - [AGENTS.md](../../../../AGENTS.md) `line 47` and `docs/agents/ARCHITECTURE.md` `line 49` match what the plan already calls out `[verified]`.

---

## Actionable Amendments to the Plan

Replace or append the following concrete rules in the plan before implementation:

1. **Pure Alarm save builder (union of all fields + exhaustive test):**
   - Extract a pure `buildAlarmFromEditor(...)` function next to `AlarmDetailScreen` that populates **every** field of `Alarm`, explicitly including `aiPersona` (missing from the old FAB), `vibrationPattern`, `vibrationCrescendoStartGapSeconds`, `mathProblemCount`, `mathGraduallyIncreaseDifficulty`, `smileFallbackMethod`, `isSnoozeEnabled`, `isSmoothFadeOut`, `label.takeIf { it.isNotBlank() }`, and `.ifBlank { null }` on optional buddy strings (`buddyName`, `userName`, `buddyMessage`, and lifecycle templates).
   - Keep `AlarmDetailScreen`'s load assignments intact so [AlarmDetailVibrationLoadTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/ui/screen/alarm/AlarmDetailVibrationLoadTest.kt) stays green `[verified]`.
   - Write a unit test that passes non-default values for every editable field (including `aiPersona = "ZEN"`, blank label → `null`, blank buddy fields → `null`) and asserts every field on the resulting `Alarm`.

2. **Fix `AlarmDetailScreen` editor chrome traps:**
   - Guard the Trash icon on `!alarmId.isNullOrBlank() && currentAlarm != null` (fixing `line 442`'s `alarmId != null` bug).
   - Hide `Guided Wizard` when editing an existing alarm (`if (alarmId.isNullOrBlank())`), keeping at most two actions in `TopAppBar.actions` (`[Guided Wizard, Save]` for New, `[Delete, Save]` for Edit), with `maxLines = 1, overflow = TextOverflow.Ellipsis` on the title.
   - Fix `initialState` capture on New Alarm so `hasChanges` stays `false` after `defaultAlarmSettings` emits real DataStore defaults before any user edit; wire both `BackHandler` and Toolbar Back through one `handleBack()` helper (`if (hasChanges) showDiscardDialog = true else onNavigateUp()`).

3. **Split Stopwatch delete into undoable vs. permanent + transactional seed tracking + shade sync:**
   - Change `StopwatchSessionDao.deleteAndReseedIfLast(id: Long): Long?` and `StopwatchRepository.deleteAndReseedIfLast(id: Long): Long?` to return the auto-seeded row `id` (or `null` when rows remained), and add `suspend fun delete(id: Long)` (or `@Transaction suspend fun restoreAndDeleteSeed(session: StopwatchSession, seedId: Long?)`) to `StopwatchSessionDao`, `StopwatchRepository`, `StopwatchRepositoryImpl`, and all three test fakes (`StopwatchControllerTest`, `StopwatchViewModelTest`, `StopwatchDataWiperTest`).
   - Add two explicit methods on `StopwatchController` and `StopwatchViewModel`: `deleteWithUndo(id)` (list swipe) and `deletePermanent(id)` (detail confirm dialog; clears any `pendingUndo` and emits no undo prompt).
   - Clear `pendingUndo` inside `forceClear()`, `clearForWipe()`, and `deletePermanent(id)`.
   - In `StopwatchController.undo(token)`, reconcile (`StopwatchTransitions.reconcile(snapshot, nowElapsedRealtime())`), restore `snapshot` with the same `id`, delete `autoSeedId` only when the current row at `autoSeedId` equals `StopwatchSession.idle(id = autoSeedId)`, and call `shade.sync(repository.getAll())`.
   - Add unit tests in `StopwatchControllerTest` covering: non-last undo, last-row undo removing untouched idle seed, last-row undo keeping a started seed, last-row undo keeping a paused seed, last-row undo keeping a renamed seed, `shade.sync` invoked on undo, `deletePermanent` offering no undo, and `clearForWipe()` / `forceClear()` clearing undo.

4. **Tokenise Undo across all four lists and stop Alarm Undo from firing buddy SMS:**
   - Model pending undo in every feature's controller/ViewModel as a monotonically tokenised event (`UndoPrompt(token: Long, ...)`) and make `clearUndo(token: Long)` a no-op if `currentToken != token` so dismissing Snackbar A can never clobber Snackbar B.
   - Drive each list's `SnackbarHost` from `LaunchedEffect(undoPrompt?.token)`, calling `snackbarHostState.currentSnackbarData?.dismiss()` before showing the new snackbar.
   - On `TimerViewModel`, expose `clearUndo(token)` and ensure the active snackbar is dismissed when the 5-second window expires (or align snackbar timeout with the window — see Open Question 2).
   - On `AlarmViewModel`, add `deleteAlarmWithUndo(alarm)` / `undoDeleteAlarm(token)` / `clearUndo(token)` so deletion runs immediately in `viewModelScope` (not behind a composition-scoped `delay(300)`) and Undo re-inserts + reschedules **without** calling `buddyLifecycleNotifier.onAlarmSaved(null, alarm)`.
   - For Reminder Undo, extract a pure domain helper (e.g., `ReminderListUndoBuffer` or `ReminderListController` taking `now: () -> Long`) constructed inside `ReminderListViewModel` (just like `TimerListController` inside `TimerViewModel`), preserving Hilt `@Inject` compatibility while allowing deterministic Java Virtual Machine (JVM) expiry tests in `ReminderListViewModelTest`.

5. **Gate Timer FAB on the 20-timer cap:**
   - Add `fun onAddClicked(): Boolean` (or `fun requestAdd(): Boolean`) to `TimerViewModel`: if `timers.value.size >= TimerLimits.MAX_TIMERS`, set `limitReached.value = true` and return `false`; otherwise return `true` so `TimerScreen` calls `onAdd()`.
   - Add a unit test verifying that requesting add at 20 timers sets `limitReached = true` and refuses navigation.

6. **Wire `ReminderEditorViewModel.delete()` with `ReminderScheduler`:**
   - Inject `ReminderScheduler` into `ReminderEditorViewModel`, add `deleting: Boolean` and `deleted: Boolean` to `ReminderEditorUiState`, implement `delete()` (`scheduler.cancel(id)` then `repository.delete(id)`), trigger `onBack()` on `state.deleted`, and render the top-bar Trash icon in `ReminderEditorScreen` only when `state.editingExisting && !state.loading && !state.missing`.
   - Add a `delete_cancelsScheduleThenRemovesRow` test (plus new-reminder no-op test) to `ReminderEditorViewModelTest`.

7. **Build the shared `ui/components/SwipeToDeleteBox.kt` correctly for Right-to-Left (RTL), bleed-through, and accessibility:**
   - Use `dismissState.dismissDirection` (not `targetValue`) to show `MaterialTheme.colorScheme.error` and align the `Delete` icon to `Alignment.CenterStart` (`StartToEnd`) or `Alignment.CenterEnd` (`EndToStart`), rendering nothing when `Settled` (fixing inactive-card bleed-through and early-drag direction).
   - Attach `Modifier.semantics { customActions = listOf(CustomAccessibilityAction(deleteLabel) { onDelete(); true }) }` so TalkBack and Switch Access can delete on all four lists (especially Timer, which has no detail-screen Delete).

8. **Enumerate all seven back-arrow sites, missing strings, and scaffold/padding wiring:**
   - Update all seven back arrows to `R.string.btn_back`: `TimerKeypadScreen.kt:76`, `TimerFocusScreen.kt:70`, `TimerSettingsScreen.kt:69`, `StopwatchDetailScreen.kt:88`, `StopwatchSettingsScreen.kt:44`, `QuickAlarmSettingsScreen.kt:149`, and `AlarmCreationWizard.kt:270`.
   - Add all required strings to `values/strings.xml`, `values-he/strings.xml`, and `values-iw/strings.xml` (keeping `values-he` and `values-iw` byte-identical): `alarm_detail_new_title`, `alarm_detail_edit_title`, `stopwatch_delete_confirm_title`, `stopwatch_delete_confirm_message`, `timer_deleted`, `stopwatch_deleted`, `reminder_deleted`, and update `timer_empty` (`"No timers yet"` / `"אין עדיין טיימרים"`).
   - Add `snackbarHost = { SnackbarHost(snackbarHostState) }` to `TimerScreen`, `StopwatchScreen`, and `ReminderListScreen`, and add bottom `LazyColumn` content padding (`bottom = 88.dp`) so the last row clears the FAB on all four lists. Fix `ReminderRow` trailing padding from `end = 4.dp` to `end = 12.dp` when removing `MoreVert`.
   - Remove dead list-delete dialogs (`AlarmListScreen.kt:77-100`, `ReminderListScreen.kt:64-86`) and unused `onNavigateToReminder` parameter from `AlarmListScreen`.

9. **Update all four stale doc locations:**
   - [AGENTS.md](../../../../AGENTS.md) `line 47` (Reminders entry)
   - [docs/agents/ARCHITECTURE.md](../../../agents/ARCHITECTURE.md) `line 27` (`AlarmDetailScreen` single save builder), `line 49` (Reminders entry), and `line 55` (Reminders device smoke step 1).

10. **Expand device-walk verification checklist:**
    - Add explicit checks for: (a) 20-timer cap FAB staying on list with banner; (b) rapid double-swipe on Timer/Stopwatch/Reminder verifying second item's Undo works; (c) Stopwatch Detail confirmed delete returning to list with **no** Undo snackbar; (d) editing an alarm's AI Persona + saving via top-bar Save + reopening to confirm persona persisted; (e) opening New Alarm, making no edits, tapping Toolbar Back without a spurious Discard dialog; (f) scrolling to the last item on Timer and Stopwatch to verify controls clear the FAB; (g) Hebrew Edit Alarm top bar fit at normal and large font scale.

---

## Risks and Unknowns

- **Risk to this review's own amendments (scope growth):** Moving Alarm Undo into `AlarmViewModel` and adding tokenised undo across all four features increases the diff compared with the original plan. Mitigation: keep the Undo buffer as a small, reusable pure helper (or per-feature 25-line class) and land tests before screens in the same sequence the plan already uses.
- **Room `SwipeToDismissBox` reset on same-`id` Undo:** When an item is swiped away and restored with the **same** `id`, if the row was briefly kept in composition (for example, if Room emission is slow or a caller forgets to remove the item before Undo), `rememberSwipeToDismissBoxState` keyed only by `LazyColumn` item `id` can remain settled in the dismissed state. Using `key(item.id)` after deletion normally disposes and recreates the state, **except** if a row's delete is delayed or raced; removing the 300 ms delay on Alarm and deleting immediately on commit avoids holding a dismissed `SwipeToDismissBox` in composition. `[unverified on device]`
- **Reminder active notification / ring when deleted:** Both `ReminderListViewModel.delete(id)` (`lines 59-64`) and the planned `ReminderEditorViewModel.delete()` cancel `ReminderScheduler` but do not call `ReminderPresenter.cancelShade/cancelMissed/cancelAlert` or `ReminderRing.stop` (unlike [ReminderDataWiper.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/repository/ReminderDataWiper.kt) `lines 21-25`) `[verified]`. If a user deletes a reminder whose Low-priority shade notification is currently sitting in the notification drawer, that stale notification remains until swiped away. Left out of the mandatory amendments because it is pre-existing behavior, not introduced by this plan, but worth noting.
- **No instrumented UI tests (`app/src/androidTest` is empty):** Per [AGENTS.md](../../../../AGENTS.md) `line 60` `[verified]`, Compose wiring (FAB clearance, snackbar positioning, RTL swipe gesture feel, Hebrew top-bar truncation) cannot be verified by `./gradlew :app:testDebugUnitTest` alone and depends completely on the device walk.
- **Reminder `delete` ordering in existing test:** [ReminderListViewModelTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/ui/viewmodel/ReminderListViewModelTest.kt) `line 70` asserts the exact event list `listOf("cancel:8", "delete:8")` `[verified]`. Any Undo snapshot read (`repository.getById(id)`) in `delete(id)` must not append extra mutations before `cancel`/`delete` (reading `getById` does not record into `events`, so that test stays green `[verified]`).

---

## What Would Need to Be True for Me to Be Wrong

- **For "adopt without amendments" to be right:**
  1. No user ever sets a per-alarm `aiPersona` via `AlarmDetailScreen` (or an implementer independently notices `aiPersona` missing from the FAB save block despite the plan's explicit instruction to mirror the FAB).
  2. An implementer independently splits `StopwatchController.delete` for `StopwatchDetailScreen`, exposes `StopwatchRepository.delete(id)`, adds `shade.sync`, wires `TimerViewModel` 20-cap FAB gating, injects `ReminderScheduler` into `ReminderEditorViewModel`, fixes `AlarmDetailScreen.kt:442`'s `alarmId != null` check, and catches `AlarmCreationWizard.kt:270` without the plan specifying any of them. Relying on ad-hoc heroics during implementation defeats the purpose of reviewing a plan.
- **For "reject / reopen founder locks" to be right:**
  - Reopening the *"swipe-only list delete"* lock would only be justified if adding `CustomAccessibilityAction` to `SwipeToDeleteBox` proved insufficient for TalkBack/Switch Access on Timer (which lacks a detail-screen Delete button). Because Material 3 `SwipeToDismissBox` supports Compose `semantics { customActions = ... }` cleanly, the lock does **not** need to be reopened.
  - Reopening the *"5-second undo window"* lock would only be justified if the founder wants Undo to remain valid for the full accessibility-extended snackbar duration (10–30 s) on Timer as well, which would require changing the existing `TimerListControllerTest.undo_afterFiveSeconds_expires` contract.

---

## Open Questions for the Human

Only questions whose answers change the code:

1. **Editing a disabled alarm in `AlarmDetailScreen`:** When the user edits an existing **inactive** alarm and taps top-bar **Save**, should it stay disabled (preserving `currentAlarm.isEnabled`, as the bottom Save button does today) or automatically turn ON (`isEnabled = true`, as the checkmark FAB does today)?
2. **Undo 5-second window vs. snackbar lifetime (especially under accessibility timeout):** Should the 5-second cutoff remain a hard controller timer across Timer, Stopwatch, and Reminder (meaning the UI must auto-dismiss the snackbar at 5 seconds so an expired **Undo** button is never clickable), or should Stopwatch and Reminder tie undo lifetime to snackbar dismissal (keeping the 5-second cutoff on Timer with UI auto-dismiss at 5 seconds)?
3. **`Guided Wizard` button on Edit Alarm:** In `AlarmDetailScreen`, should `Guided Wizard` be hidden when editing an existing alarm (since the wizard only creates a new alarm and hiding it leaves room in the top bar for Trash + Save in Hebrew), or moved to an overflow menu?
4. **Dead `TimerLayoutRules.deletesWhenSwipingTowardEnd` helper:** The plan explicitly keeps the now-unused `deletesWhenSwipingTowardEnd` function and its test even though it encodes the old single-direction swipe rule. Confirm whether you want it kept verbatim or deleted so future agents are not misled.
