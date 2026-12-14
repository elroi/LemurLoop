---
agent: cursor-gemini
model: gemini-4-carbon-high
stage: 1
task_id: list-chrome-consistency
date: 2026-12-13
baseline_commit: 4261d71788006313b812a4d60d8a447a46e59acd
independence: confirmed
inputs_consulted:
  - tmp/.multi-agent-convergence-protocol.md
  - AGENTS.md
  - docs/agents/ARCHITECTURE.md
  - docs/RTL-LOCALIZATION.md
  - docs/HEBREW-TRANSLATION-GLOSSARY.md
  - gradle/libs.versions.toml
  - app/src/main/java/com/elroi/lemurloop/di/AppModule.kt
  - app/src/main/java/com/elroi/lemurloop/ui/MainScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/Screen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmsAddSpeedDial.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmListScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmDetailScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmCreationWizard.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/LemurChatScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/QuickAlarmBottomSheet.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/QuickAlarmSettingsScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerKeypadScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerFocusScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerSettingsScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchDetailScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchSettingsScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/reminder/ReminderListScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/reminder/ReminderEditorScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/reminder/ReminderChrome.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/reminder/ReminderAboutPriorityScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/AlarmViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/TimerViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/StopwatchViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/ReminderListViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/ReminderEditorViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/domain/model/Alarm.kt
  - app/src/main/java/com/elroi/lemurloop/domain/buddy/AlarmBuddyLifecycleNotifier.kt
  - app/src/main/java/com/elroi/lemurloop/domain/buddy/BuddySmsTemplates.kt
  - app/src/main/java/com/elroi/lemurloop/domain/manager/AccountabilityManager.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerListController.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerCreation.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerLayoutRules.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchController.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchModels.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchTransitions.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchLayoutRules.kt
  - app/src/main/java/com/elroi/lemurloop/domain/repository/StopwatchRepository.kt
  - app/src/main/java/com/elroi/lemurloop/domain/reminder/ReminderArming.kt
  - app/src/main/java/com/elroi/lemurloop/domain/reminder/ReminderFireHandler.kt
  - app/src/main/java/com/elroi/lemurloop/domain/reminder/ReminderDismissHandler.kt
  - app/src/main/java/com/elroi/lemurloop/domain/reminder/ReminderOccurrenceCalculator.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/dao/AlarmDao.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/dao/TimerDao.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/dao/StopwatchSessionDao.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/dao/ReminderDao.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/entity/ReminderEntity.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/AlarmRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/TimerRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/ReminderRepositoryImpl.kt
  - app/src/main/res/values/strings.xml
  - app/src/main/res/values-he/strings.xml
  - app/src/test/java/com/elroi/lemurloop/HebrewResourceParityTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/navigation/HomeTabsTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/navigation/ReminderRoutesTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/navigation/StopwatchDetailRouteTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/screen/alarm/AlarmDetailVibrationLoadTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchFigurativeHybridSurfacesTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/screen/timer/TimerKeypadPlainDigitsTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/timer/TimerListControllerTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/timer/TimerLayoutRulesTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchControllerTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/viewmodel/StopwatchViewModelTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/viewmodel/ReminderListViewModelTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/viewmodel/ReminderEditorViewModelTest.kt
---

# Stage 1 Review — List-Chrome Consistency Plan

## Recommendation

**Adopt with amendments.** All founder locks hold without reopening, and the overall architecture (shared swipe-to-delete user interface (UI) component, feature-owned Undo snapshots, single alarm-save builder, scaffold floating action button (FAB) placement) is sound. However, executing the plan literally as written introduces **silent data loss** (`aiPersona` dropped on every alarm save; rapid consecutive swipes wiping Undo), **broken founder locks** (the Timer FAB still opens the keypad at 20 timers; `AlarmDetailScreen` shows a Delete confirmation dialog on unsaved New Alarm drafts; Stopwatch editor delete can surface a list Undo snackbar), **spurious outbound Short Message Service (SMS) alerts** when undoing an alarm swipe, and **missing domain/ViewModel contracts** (`StopwatchRepository` has no plain `delete`, and `ReminderEditorViewModel` has no delete path). Fold the concrete replacement rules below into the plan before implementation.

---

## Reasoning and Verified Findings

### 1. Critical Defect — Building `Alarm` "the way the FAB does today" silently drops `aiPersona` and breaks blank `{name}` SMS fallback

- **Plan claim:** *"One top-bar **Save** builds the alarm the way the FAB does today (`label.takeIf { it.isNotBlank() }`, and the vibration, math, and snooze fields the bottom button currently drops)."*
- **Verified ground truth:**
  1. In [AlarmDetailScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmDetailScreen.kt) lines 461–501, the check FAB `alarm.copy(...)` **omits `aiPersona = aiPersona` completely** `[verified]`. Only the bottom **Save alarm** button (lines 1223 and 1256) writes `aiPersona = aiPersona` `[verified]`.
     - **Failure trace:** User opens `AlarmDetailScreen`, enables Wake-up Briefing, selects an artificial intelligence (AI) persona (`"COACH"`, `"SURPRISE"`, etc., line 1127), and taps the new single top-bar **Save**. For a new alarm (`Alarm(time = time)`), `aiPersona` defaults to `null` ([Alarm.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/model/Alarm.kt) line 53), silently discarding the selection; for an edited alarm (`currentAlarm.copy(...)`), `aiPersona` silently keeps the old stored value. Removing the bottom button while copying the FAB builder breaks per-alarm persona persistence completely `[verified]`.
  2. In [AlarmDetailScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmDetailScreen.kt) lines 467–469, the FAB writes `buddyName = if (buddyEnabled) buddyName else null`, `userName = if (buddyEnabled) buddyUserName else null`, and `buddyMessage = if (buddyEnabled) buddyMessage else null` without `.ifBlank { null }` (unlike the bottom button at lines 1212–1214) `[verified]`.
     - **Failure trace:** User enables Accountability Buddy, leaves "Your name" blank (`buddyUserName == ""`), enters a custom missed-alarm message `"Hey, {name} is still asleep!"`, and taps Save. In [AccountabilityManager.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/manager/AccountabilityManager.kt) lines 67–68, `customMessage.replace("{name}", userName ?: context.getString(R.string.buddy_missed_alarm_they))` uses null-coalescing (`?:`) rather than `isNullOrBlank()` `[verified]`. Because `userName` is `""` (non-null), `{name}` expands to `""` (`"Hey,  is still asleep!"`) instead of `"they"`.
  3. In [AlarmDetailScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmDetailScreen.kt) line 477, the FAB gates `mathDifficulty` only on `if (smileToDismiss && smileFallbackMethod == "NONE") 0 else mathDifficulty`, ignoring `mathEnabled` when `!smileToDismiss` if `mathDifficulty` remained non-zero from defaults `[verified]`.

### 2. Critical Defect — Timer 20-timer cap lock is not implemented on the `+` action today (`TimerViewModel` omitted from plan)

- **Founder lock & plan claim:** *"Timer add still opens the keypad. At the 20-timer cap, the existing limit message stays and the FAB does not open another keypad."* Plan Implementation touches [TimerScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt) only ("Timer and Stopwatch move the app-bar plus there").
- **Verified ground truth:**
  - Today, [TimerScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt) lines 72–74 (`IconButton(onClick = onAdd)`) and [LemurLoopNavGraph.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt) line 127 (`onAdd = { navController.navigate(Screen.TimerNew.route) }`) **never check the 20-timer cap** `[verified]`.
  - In [TimerViewModel.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/viewmodel/TimerViewModel.kt) lines 57 and 117–121, `limitReached` is a `private val MutableStateFlow(false)` that only turns `true` after `controller.start`, `controller.duplicate`, or `controller.undo` returns `TimerCommandResult.LimitReached` `[verified]`. Today, tapping `+` with 20 timers **does** open [TimerKeypadScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerKeypadScreen.kt) (lines 65–69), and the banner only appears after typing a duration, tapping Start, and popping back `[verified]`.
  - **Failure trace:** User has 20 timers (either freshly created, or after dismissing the banner via `clearLimitMessage()`, or after reopening the app) and taps the new Timer FAB. Moving `onClick = onAdd` to `FloatingActionButton` without adding a gate in `TimerViewModel` opens `TimerKeypadScreen` and never sets `limitReached = true`, violating the founder lock `[verified]`.

### 3. Unique Risk — Unkeyed `clearUndo()`, Snackbar queueing, and 5-second wall-clock expiry race on consecutive swipes and accessibility timeouts

- **Plan claim:** *"Timer’s inline Undo button goes away; the snackbar calls the existing `TimerListController.undo()`."* *"Timer already restores and reschedules inside a 5-second window; snackbar dismiss calls `clearUndo()` so a late tap cannot revive it. Stopwatch and Reminder get the same snapshot window."*
- **Verified ground truth & three concrete failure modes:**
  1. **Consecutive swipes wipe the newer snapshot (`clearUndo()` is unkeyed):** [TimerListController.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/timer/TimerListController.kt) lines 20 and 29–31 store a single `pendingUndo: CountdownTimer?` and expose an unkeyed `clearUndo()` `[verified]`, while [TimerViewModel.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/viewmodel/TimerViewModel.kt) line 92 runs `delete(id)` asynchronously on `viewModelScope` `[verified]`.
     - **Failure trace:** User swipes Timer 1 (`id = 1`), then 1 second later swipes Timer 2 (`id = 2`). `delete(2)` overwrites `pendingUndo = timer2`. Whether Snackbar 1 is dismissed via `currentSnackbarData?.dismiss()` to show Snackbar 2 immediately or allowed to finish its `SnackbarHostState` mutex queue first, Snackbar 1's `showSnackbar(...)` returns `SnackbarResult.Dismissed` and calls unkeyed `clearUndo()` — **wiping `timer2` from `pendingUndo`**. When the user taps **Undo** on Snackbar 2, `undo()` returns `Refused` and Timer 2 is permanently lost. Worse, if snackbars queue without dismissing Snackbar 1 first, tapping **Undo** on Snackbar 1 restores **Timer 2** while labeled for Timer 1! Replicating this pattern onto `StopwatchController` and `ReminderListViewModel` spreads the bug to three tabs.
  2. **Hard 5-second controller deadline vs Android `AccessibilityManager` snackbar duration:** [TimerListController.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/timer/TimerListController.kt) lines 123–126 and 168 reject `undo()` once `now() >= undoUntilEpochMillis` (`5_000L`) `[verified]`. That 5-second cutoff existed only to hide the old inline `TextButton` (`undoVisible` polled every 250 ms in [TimerViewModel.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/viewmodel/TimerViewModel.kt) line 79) `[verified]`.
     - **Failure trace:** User has TalkBack, Switch Access, a password-manager accessibility service, or Android's "Time to take action" set to 10–30 seconds. Material 3 `SnackbarHost` passes `hasAction = true` (`FLAG_CONTENT_CONTROLS`) to `AccessibilityManager.calculateRecommendedTimeoutMillis`, keeping the Undo snackbar on screen for 10–30+ seconds. Tapping the visible **Undo** button at 6 seconds hits `UndoExpired` and silently fails to restore the row.
  3. **UI-scope `delay(300)` drops deletes on tab switch:** [AlarmListScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmListScreen.kt) lines 205–207 and 285–287 launch on `rememberCoroutineScope()` and `delay(300)` **before** calling `viewModel.deleteAlarm(alarm)` `[verified]`.
     - **Failure trace:** User swipes an alarm and taps another bottom-bar tab within 300 ms. `AlarmListScreen` leaves composition, cancelling `coroutineScope` before `deleteAlarm` executes; the alarm remains in Room and scheduled in `AlarmManager` `[verified]`.

### 4. Unique Risk — Alarm list Undo via `AlarmViewModel.addAlarm` sends spurious outbound SMS to accountability buddies

- **Plan claim:** *"Alarm already re-inserts the same `Alarm` via `addAlarm`."*
- **Verified ground truth:**
  - [AlarmListScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmListScreen.kt) lines 218 and 298 call `viewModel.addAlarm(alarm)` on Undo `[verified]`.
  - [AlarmViewModel.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/viewmodel/AlarmViewModel.kt) lines 75–83 look up `val previous = repository.getAlarmById(alarm.id)` (which is `null` because `deleteAlarm` just deleted the row), insert, schedule, and call `buddyLifecycleNotifier.onAlarmSaved(previous, alarm)` `[verified]`.
  - [AlarmBuddyLifecycleNotifier.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/buddy/AlarmBuddyLifecycleNotifier.kt) lines 25–30 treat `previous == null` as a newly created alarm and call `accountabilityManager.sendAlarmLifecycleSetMessage(phone, saved)` whenever `saved.notifyBuddyOnSet && saved.isEnabled` and the buddy is confirmed `[verified]`.
  - **Failure trace:** User accidentally swipes an enabled alarm configured with `notifyBuddyOnSet = true` and a confirmed buddy, then immediately taps **Undo**. The app sends a real carrier SMS ("alarm ... is set for ...") to the buddy.

### 5. Verified Gaps in Stopwatch Undo — Missing `StopwatchRepository.delete`, unrecorded auto-seed identifier, and editor-delete snackbar leak

- **Verified ground truth:**
  1. **Missing repository method:** [StopwatchSessionDao.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/local/dao/StopwatchSessionDao.kt) line 32 has `suspend fun delete(id: Long)`, **but [StopwatchRepository.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/repository/StopwatchRepository.kt) lines 6–16 and [StopwatchRepositoryImpl.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchRepositoryImpl.kt) lines 10–46 only expose `deleteAndReseedIfLast(id: Long)`** `[verified]`. Because `StopwatchController` lives in `domain`, it cannot call data access object (DAO) methods directly; `StopwatchRepository`, `StopwatchRepositoryImpl`, and the `FakeRepo` classes in [StopwatchControllerTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchControllerTest.kt) (line 171) and [StopwatchViewModelTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/ui/viewmodel/StopwatchViewModelTest.kt) (line 186) all need `suspend fun delete(id: Long)`.
  2. **Auto-seed ambiguity:** `deleteAndReseedIfLast(id)` ([StopwatchSessionDao.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/local/dao/StopwatchSessionDao.kt) lines 45–50) returns `Unit`, not the new seed's `id` `[verified]`.
     - **Failure trace:** User swipes the last stopwatch (`id = 5`), auto-seeding `id = 6`. Before the snackbar closes, user starts `id = 6` and taps the `+` FAB to add an idle row `id = 7`, then taps **Undo**. If `undo()` searches `getAll()` for "any untouched idle row" rather than checking the exact `seededId` created during `delete(5)`, it deletes `id = 7` (the row the user explicitly created) instead of keeping both!
  3. **Shared ViewModel / singleton controller between Detail and List:** [StopwatchDetailScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchDetailScreen.kt) lines 63–64 share `StopwatchViewModel` from the `Screen.Stopwatch.route` backstack entry, and `StopwatchController` is a `@Singleton` ([AppModule.kt](../../../../app/src/main/java/com/elroi/lemurloop/di/AppModule.kt) line 385) `[verified]`.
     - **Failure trace:** If `StopwatchViewModel` exposes reactive `undoVisible` state (like `TimerViewModel`) and `StopwatchDetailScreen` calls `viewModel.delete(session.id)` followed by `onBack()` (lines 110–113), `StopwatchScreen` will immediately display an Undo snackbar for an editor-confirmed delete — violating *"Editor delete confirms, and does not offer Undo"*. In addition, `forceClear()` and `clearForWipe()` on `@Singleton` `StopwatchController` ([StopwatchController.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchController.kt) lines 74–83) must clear any pending snapshot.

### 6. Verified Gaps in Alarm and Reminder Editors — New-Alarm Trash bug, Save enabled state, top-bar crowding, and missing `ReminderEditorViewModel` delete

- **Verified ground truth:**
  1. **`AlarmDetailScreen` renders the Trash action on unsaved New Alarms (`alarmId == ""`):** [LemurLoopNavGraph.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt) lines 64, 208, and 238 navigate to New Alarm via `Screen.AlarmDetail.createRoute("")` (`"alarm_detail?alarmId="`), passing `alarmId = ""` (non-null empty string) `[verified]`. `AlarmDetailScreen` checks `!alarmId.isNullOrBlank()` at line 276 and `alarmId.isNullOrBlank()` at line 427, **but line 442 checks `if (alarmId != null)`** `[verified]`.
     - **Failure trace:** User opens **New Alarm** (`alarmId == ""`, `currentAlarm == null`), sees the Trash icon in the top bar, and taps it. Under the plan, a confirmation dialog asks *"Delete Alarm? Are you sure you want to delete this alarm?"* on an alarm that has never been saved, and confirming runs a no-op `currentAlarm?.let { ... }` `[verified]`.
  2. **Do not copy the old FAB's `hasChanges || alarmId == null` gate onto top-bar Save:** In [AlarmDetailScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmDetailScreen.kt) line 455, the check FAB used `visible = hasChanges || alarmId == null`, and lines 341–378 capture `initialState` **after** applying `creationDraft` from `LemurChatScreen` `[verified]`. Because `alarmId` is `""` (not `null`), `hasChanges || alarmId == null` evaluates to `false` on every freshly opened New Alarm and every `LemurChatScreen` -> Detailed handoff! Previously only the unconditional bottom button allowed saving without first mutating a field. Top-bar **Save** must stay unconditionally enabled once loaded.
  3. **Top-bar title crowding in `AlarmDetailScreen` and `ReminderEditorScreen`:**
     - In [AlarmDetailScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmDetailScreen.kt) lines 426–450, `TopAppBar.actions` already renders `TextButton("Guided Wizard")` (~122 density-independent pixels (dp)) + `IconButton(Delete)` (48 dp) `[verified]`. Adding `TextButton("Save")` (~64 dp) plus the 52 dp navigation icon consumes ~290 dp on a 360–393 dp portrait phone, leaving ~70–103 dp for `"Edit Alarm"` / `"עריכת שעון"` (`titleLarge` 22 scale-independent pixels (sp), no `maxLines = 1`), forcing multi-line vertical title wrapping `[verified]`. Note also that `onSwitchToWizard` opens [AlarmCreationWizard.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmCreationWizard.kt) (line 189), which always constructs a new random universally unique identifier (UUID) `Alarm` and cannot edit an existing `alarmId` `[verified]`.
     - In [ReminderEditorScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/reminder/ReminderEditorScreen.kt) lines 120–147, `CenterAlignedTopAppBar` uses `R.string.reminder_save` (`"Save reminder"` / `"שמירת תזכורת"`, [strings.xml](../../../../app/src/main/res/values/strings.xml) line 920) `[verified]`. Adding a 48 dp Trash `IconButton` alongside that two-word button narrows the centered `"Edit reminder"` / `"עריכת תזכורת"` title enough to wrap at large font scales unless `maxLines = 1, overflow = TextOverflow.Ellipsis` is set.
  4. **`ReminderEditorViewModel` lacks scheduler injection and a delete action (omitted from plan):** [ReminderEditorScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/reminder/ReminderEditorScreen.kt) line 84 uses its own `ReminderEditorViewModel` (not `ReminderListViewModel`), and [ReminderEditorViewModel.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/viewmodel/ReminderEditorViewModel.kt) lines 35–40 neither inject `ReminderScheduler` nor expose `delete()` `[verified]`. Calling `onBack()` before a suspend delete finishes races `viewModelScope` cancellation when the `reminder_edit/{id}` entry pops.

### 7. Verified UI, Accessibility, Localization, and Documentation Gaps

1. **Shared `SwipeToDismissBox` composable traps (`compose-bom = 2024.10.01`, Material 3 1.3.0):**
   - **Stale closure in `rememberSwipeToDismissBoxState`:** `rememberSwipeToDismissBoxState` persists `confirmValueChange` via `rememberSaveable` without updating it on recomposition. In [AlarmListScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmListScreen.kt) line 201 today, `confirmValueChange` closes directly over `alarm` `[verified]`. On `StopwatchScreen` (ticks every 16 ms, laps/phase change under the same `key = { it.id }`), `TimerScreen` (pause/rename in place), `ReminderListScreen` (enable switch in place), and `AlarmListScreen` (returned from edit), omitting `rememberUpdatedState` inside the shared swipe wrapper causes swipe/Undo to capture and restore a stale pre-mutation snapshot.
   - **Mid-drag transparent background glitch:** [AlarmListScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmListScreen.kt) lines 231–232 compute background color and icon alignment from `dismissState.targetValue` `[verified]`. Because `SwipeToDismissBox` uses a 50% positional threshold, `targetValue` stays `Settled` for the first 49% of a drag — drawing a `Color.Transparent` background with an `onError` icon aligned to `CenterEnd` even during a `StartToEnd` swipe, then flashing red at 50%. Keying off `dismissState.dismissDirection` renders the error background and correct start/end icon from the first pixel of drag in both left-to-right (LTR) and right-to-left (RTL) layouts.
2. **FAB occludes trailing controls on the last list item:** [TimerScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt) line 112, [StopwatchScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchScreen.kt) line 152, and [ReminderListScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/reminder/ReminderListScreen.kt) line 134 use `contentPadding = PaddingValues(vertical = 8.dp)`, and [AlarmListScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmListScreen.kt) line 175 uses `PaddingValues(16.dp)` `[verified]`. Moving Timer and Stopwatch `+` from the top bar into the 56 dp bottom-end FAB slot (and dropping Reminder's trailing overflow button so `Switch` moves to the trailing edge, where `end = 4.dp` at `ReminderListScreen.kt:164` also leaves the switch flush against the card border) causes the FAB to cover the bottom card's interactive controls unless `LazyColumn` bottom `contentPadding` reserves ~88 dp.
3. **Missed unlabeled back arrow in `AlarmCreationWizard.kt` + unlisted back-arrow screens:**
   - Five screens use `R.string.btn_cancel` on `ArrowBack` today (none explicitly named earlier in the plan despite *"screens listed above"*): [TimerKeypadScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerKeypadScreen.kt) (line 76), [TimerFocusScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerFocusScreen.kt) (line 70), [TimerSettingsScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerSettingsScreen.kt) (line 69), [StopwatchDetailScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchDetailScreen.kt) (line 88), [StopwatchSettingsScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchSettingsScreen.kt) (line 44), and [QuickAlarmSettingsScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/QuickAlarmSettingsScreen.kt) (line 149) `[verified]`.
   - **Missed completely by the plan:** [AlarmCreationWizard.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmCreationWizard.kt) line 270 has `Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, ...)` `[verified]` — an unlabeled back button inside the Alarm feature that must also receive `R.string.btn_back`.
4. **Unspecified localized strings & leftover long-click modifier:**
   - [strings.xml](../../../../app/src/main/res/values/strings.xml) and [values-he/strings.xml](../../../../app/src/main/res/values-he/strings.xml) have **no** deleted-snackbar message strings for Timer, Stopwatch, or Reminder, and **no** delete-confirmation dialog body string for Stopwatch detail (`stopwatch_delete` is `"Delete"` / `"מחיקה"`, line 758) `[verified]`.
   - Note Hebrew empty-state word order: `alarm_list_empty` is `"אין עדיין שעונים"` ([values-he/strings.xml](../../../../app/src/main/res/values-he/strings.xml) line 392) whereas `reminder_list_empty` is `"אין תזכורות עדיין"` (line 869) `[verified]`. Matching `alarm_list_empty` as specified yields `"אין עדיין טיימרים"` for `timer_empty`.
   - In [AlarmListScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmListScreen.kt) lines 421–424, `AlarmItem` uses `.combinedClickable(onClick = onClick, onLongClick = onLongClick)` `[verified]`; replace with `.clickable(onClick = onClick)` so long-press does not remain a dead haptic target.
5. **Missed documentation lines:** Beyond [AGENTS.md](../../../../AGENTS.md) line 46 and [docs/agents/ARCHITECTURE.md](../../../../docs/agents/ARCHITECTURE.md) line 49, **line 55 of [docs/agents/ARCHITECTURE.md](../../../../docs/agents/ARCHITECTURE.md)** (`1. Alarms tab → **Add Alarm** → **Reminder**. The title is Reminders.`) and **lines 18 and 33 of [docs/RTL-LOCALIZATION.md](../../../../docs/RTL-LOCALIZATION.md)** (which state Timer swipe-to-delete only works start-to-end / leftward in Hebrew) will become false `[verified]`.
6. **Source-text unit tests to preserve:** [AlarmDetailVibrationLoadTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/ui/screen/alarm/AlarmDetailVibrationLoadTest.kt) (lines 24, 33) asserts exact substrings in `AlarmDetailScreen.kt`, and [StopwatchFigurativeHybridSurfacesTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchFigurativeHybridSurfacesTest.kt) asserts exact substrings in `StopwatchScreen.kt` and `StopwatchDetailScreen.kt` `[verified]`. Refactoring those files must keep those substrings intact.

---

## Actionable Amendments (Concrete Replacement Rules)

1. **Merged pure Alarm save builder (`AlarmDetailSaveBuilder`):**
   - Replace *"builds the alarm the way the FAB does today"* with: build from `currentAlarm?.copy(...) ?: Alarm(time = time, ...)` including **`aiPersona = aiPersona`**, `label = label.trim().takeIf { it.isNotBlank() }`, `mathDifficulty = if (!mathEnabled && !smileToDismiss) 0 else if (smileToDismiss && smileFallbackMethod == "NONE") 0 else mathDifficulty`, `mathProblemCount`, `mathGraduallyIncreaseDifficulty`, `isSnoozeEnabled`, `snoozeDurationMinutes`, `isSmoothFadeOut`, `vibrationPattern`, `vibrationCrescendoStartGapSeconds`, `isEnabled = true`, and `.trim().ifBlank { null }` normalization on `buddyPhoneNumber`, `buddyName`, `userName` (preserved even when `!buddyEnabled` or gated consistently with `.ifBlank { null }`), `buddyMessage`, and all three `buddyLifecycle*Message` fields. Assert **every property of `Alarm`** in `AlarmDetailSaveBuilderTest`.
2. **`AlarmDetailScreen` top-bar chrome & delete guard:**
   - Gate the top-bar Trash `IconButton` on `!alarmId.isNullOrBlank() && currentAlarm != null` (fixing `alarmId != null` showing Trash on `alarmId == ""`).
   - Keep top-bar **Save** (`R.string.btn_save`) unconditionally visible and enabled once initial state loads (never gated on `hasChanges || alarmId == null`).
   - Hide `TextButton(R.string.alarm_detail_guided_wizard)` when `!alarmId.isNullOrBlank()` (since Wizard only creates new alarms) and add `maxLines = 1, overflow = TextOverflow.Ellipsis` on both `AlarmDetailScreen` and `ReminderEditorScreen` top-bar titles so `"Edit Alarm"` / `"Edit reminder"` cannot wrap vertically.
3. **`AlarmViewModel.restoreAlarm` for silent Undo:**
   - Add `fun restoreAlarm(alarm: Alarm)` in `AlarmViewModel` that inserts `alarm` and schedules it when `alarm.isEnabled` **without** calling `buddyLifecycleNotifier.onAlarmSaved`. Call `restoreAlarm` from `AlarmListScreen` snackbar Undo, and test in `AlarmViewModelTest` that Undo does not send `notifyBuddyOnSet` SMS.
4. **Timer 20-timer cap gate on FAB tap:**
   - Add `fun onAddClicked(onNavigateToKeypad: () -> Unit)` (or `requestAdd(): Boolean`) in `TimerViewModel`: if `state.value.timers.size >= TimerLimits.MAX_TIMERS` (or `repository.count() >= TimerLimits.MAX_TIMERS`), set `limitReached.value = true` and do **not** call `onNavigateToKeypad`; otherwise invoke `onNavigateToKeypad()`. Add unit tests covering `< 20` vs `== 20` timers.
5. **Keyed Undo & single-active snackbar rule across all four lists:**
   - Before calling `snackbarHostState.showSnackbar(...)` on any list, call `snackbarHostState.currentSnackbarData?.dismiss()` so rapid swipes replace rather than queue.
   - Commit the delete immediately upon swipe confirmation (remove `delay(300)` before `deleteAlarm` in `AlarmListScreen`).
   - Key `undo(expectedId: Long)` and `clearUndo(expectedId: Long)` by item `id` in `TimerListController` (preserving no-arg overloads if existing tests call them), `StopwatchController`, and `ReminderListViewModel` so dismissing Snackbar 1 in `try/finally` never clears Row 2's snapshot.
   - Do **not** add a hard 5-second wall-clock cutoff to `StopwatchController` or `ReminderListViewModel`; bound their snapshots solely by keyed `clearUndo(id)` on snackbar dismiss/dispose (plus `forceClear()` and `clearForWipe()` on `@Singleton` `StopwatchController`) so Android accessibility control timeouts (> 5 s) never expire a visible Undo button.
6. **Stopwatch repository contract, exact `seededId`, and list-only Undo:**
   - Add `suspend fun delete(id: Long)` to `StopwatchRepository`, `StopwatchRepositoryImpl` (`dao.delete(id)`), and test fakes.
   - Separate `StopwatchController.deleteFromList(id: Long)` (records `PendingUndo(session, autoSeededId)` where `autoSeededId` is the new row inserted when `deleteAndReseedIfLast` ran on the last session) from `StopwatchController.delete(id: Long)` (used by `StopwatchDetailScreen` confirm-delete; clears any matching `pendingUndo` and records none).
   - On `undo(expectedId)`: `upsert(snapshot)` first, then call plain `repository.delete(autoSeededId)` **only if** `autoSeededId != null` and `repository.get(autoSeededId)` still satisfies `phase == Idle && label == null && accumulatedMillis == 0L && runStartedElapsedRealtime == null && laps.isEmpty()`, then `shade.sync(repository.getAll())`.
7. **`ReminderEditorViewModel` delete path:**
   - Inject `ReminderScheduler` into `ReminderEditorViewModel`, add `deleted: Boolean = false` to `ReminderEditorUiState`, and add `fun delete()` (no-op unless `editingExisting && reminderId != null`; calls `scheduler.cancel(reminderId)` then `repository.delete(reminderId)`, then sets `deleted = true`). In `ReminderEditorScreen`, show the Trash `IconButton` only when `state.editingExisting && !state.loading && !state.missing`, confirm with `R.string.reminder_delete` / `R.string.reminder_delete_confirm`, and navigate up via `LaunchedEffect(state.deleted) { if (state.deleted) onBack() }`. Add tests in `ReminderEditorViewModelTest.kt`.
8. **Shared `SwipeToDeleteRow` composable & list bottom clearance:**
   - In `ui/components`, wrap `onDelete` with `rememberUpdatedState`, enable both `StartToEnd` and `EndToStart`, compute background color (`Color.Transparent` when `dismissDirection == Settled` else `MaterialTheme.colorScheme.error`) and icon alignment (`CenterStart` for `StartToEnd`, `CenterEnd` for `EndToStart`) from `dismissState.dismissDirection` (not `targetValue`), and snap back to `Settled` if the row stays/re-enters while non-settled.
   - Set `bottom = 88.dp` on all four list `LazyColumn` `contentPadding` values so the 56 dp FAB never blocks trailing switches or menus, and change `ReminderRow` horizontal padding from `end = 4.dp` to `end = 12.dp` once the trailing `IconButton` is removed.
9. **Complete back-arrow, string-resource, and documentation list:**
   - Switch `ArrowBack` `contentDescription` to `R.string.btn_back` in all **seven** places: `TimerKeypadScreen.kt:76`, `TimerFocusScreen.kt:70`, `TimerSettingsScreen.kt:69`, `StopwatchDetailScreen.kt:88`, `StopwatchSettingsScreen.kt:44`, `QuickAlarmSettingsScreen.kt:149`, and `AlarmCreationWizard.kt:270`.
   - Lock exact strings in `values/strings.xml`, `values-he/strings.xml`, and byte-identical `values-iw/strings.xml` for: `alarm_detail_new_title` / `alarm_detail_edit_title`, `timer_empty` (`"No timers yet"` / `"אין עדיין טיימרים"`), `stopwatch_delete_confirm`, and the deleted-snackbar messages for Timer, Stopwatch, and Reminder.
   - Update `AGENTS.md:46`, `docs/agents/ARCHITECTURE.md:49` **and `:55`**, and `docs/RTL-LOCALIZATION.md:18` **and `:33`**.

---

## Risks and Unknowns

1. **Keeping `TimerListController`'s 5-second `UNDO_WINDOW_MILLIS` vs accessibility snackbar timeouts:**
   - The plan instructs *"Keep `UndoExpired`"* in `TimerListControllerTest`. Keeping `UNDO_WINDOW_MILLIS = 5_000L` inside `TimerListController.undo()` preserves that existing Java Virtual Machine (JVM) unit test, **but** creates a residual risk to our own amended plan: on devices where `AccessibilityManager` extends action-snackbar duration to 10–30 seconds, Timer Undo alone will still expire at 5.0 seconds while visible unless `UNDO_WINDOW_MILLIS` is either removed in favor of snackbar-driven `clearUndo(id)` or widened when triggered from a snackbar.
2. **Deleting an actively alerting Reminder:**
   - `ReminderListViewModel.delete` currently calls `scheduler.cancel(id)` + `repository.delete(id)` without calling `ReminderDismissHandler.dismiss(id)` ([ReminderDismissHandler.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/reminder/ReminderDismissHandler.kt) lines 18–23) `[verified]`. If a Low shade notification or lingering Medium/High heads-up is currently displayed when the user deletes that reminder from the list or editor, the already-posted notification remains in the shade `[verified]`. Calling `ReminderDismissHandler` on delete would clean it up, though Undo could not re-post an already-fired past one-shot surface.
3. **No instrumented Compose test suite (`app/src/androidTest` is empty):**
   - As noted in [AGENTS.md](../../../../AGENTS.md) line 60, unit tests cannot verify Compose gesture directions, `SwipeToDismissBoxState` resets after Undo, top-bar title ellipsis, or FAB overlap on real screen densities `[verified]`. The manual device walk in both English and Hebrew (including rapid back-to-back swipes and 20-timer FAB tap) carries the entire UI integration burden.

---

## What Would Need to Be True for Me to Be Wrong

- **On Alarm Save (`aiPersona` & buddy fields):** `aiPersona` on `AlarmDetailScreen` would have to be dead UI that nothing at ring/briefing time reads — which is false: `Alarm.aiPersona` ([Alarm.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/model/Alarm.kt) line 53) is persisted in Room and used by `resolveOnDeviceTtsPersona()` and `BriefingGenerator` ([docs/agents/ARCHITECTURE.md](../../../../docs/agents/ARCHITECTURE.md) line 120) `[verified]`.
- **On Timer 20-cap FAB:** `Screen.TimerNew` navigation would have to be intercepted upstream of `TimerScreen` — which is false: `LemurLoopNavGraph.kt:127` calls `navController.navigate(Screen.TimerNew.route)` unconditionally `[verified]`.
- **On `AlarmDetailScreen` New Alarm Trash & Save:** Navigation to New Alarm would have to pass `alarmId = null` rather than `""` — which is false: `Screen.AlarmDetail.createRoute("")` produces `"alarm_detail?alarmId="`, which is why lines 276 and 427 of `AlarmDetailScreen.kt` already had to use `isNullOrBlank()` instead of `== null` `[verified]`.
- **On Alarm Undo SMS:** Either `notifyBuddyOnSet` would have to be unused, or `AlarmRepository.deleteAlarm` would have to be a soft-delete — both false (`AlarmDao.kt:23` is `@Delete`, and `AlarmBuddyLifecycleNotifier.kt:25–28` sends SMS whenever `previous == null && saved.notifyBuddyOnSet && saved.isEnabled`) `[verified]`.

---

## Open Questions for the Human

1. **`AlarmDetailScreen` top-bar actions when editing an existing alarm:** With **Save** moving into the top bar, keeping **"Guided Wizard"** + **Trash** + **Save** together crowds `"Edit Alarm"` (~70 dp left on a 360 dp width), and switching to Wizard cannot edit an existing alarm anyway (it creates a new UUID row). Should **"Guided Wizard"** be shown **only on New Alarm** (`alarmId.isNullOrBlank()`), leaving **Edit Alarm** with just **Trash** + **Save**?
2. **`TimerListController` 5-second timeout vs accessibility snackbars:** Do you want to keep `UNDO_WINDOW_MILLIS = 5_000L` + `UndoExpired` in `TimerListController` as written in the plan, or drop the 5-second wall-clock cutoff (relying on snackbar dismiss -> `clearUndo(id)` across all four lists) so Android's "Time to take action" / TalkBack snackbar timeouts (> 5 s) still honor Undo when tapped?
3. **Copy lock for the four unspecified new strings:** Should the implementation use aligned phrasing across features — specifically `"Deleted %1$s"` / `"נמחק %1$s"` (or generic `"Timer deleted"` / `"Stopwatch deleted"` / `"Reminder deleted"`) for the three new list snackbars, and `"Delete Stopwatch?"` + `"Delete this stopwatch?"` (`"למחוק את הסטופר?"`) for the Stopwatch detail confirmation dialog?
