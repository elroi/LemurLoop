---
agent: cursor-glm
model: glm-5.2-high
stage: 1
task_id: list-chrome-consistency
date: 2026-12-13
baseline_commit: 4261d71788006313b812a4d60d8a447a46e59acd
independence: confirmed
inputs_consulted:
  - tmp/.multi-agent-convergence-protocol.md
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmsAddSpeedDial.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmListScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmDetailScreen.kt (lines 420-510, 1190-1320)
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerSettingsScreen.kt (grep only)
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerKeypadScreen.kt (grep only)
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerFocusScreen.kt (grep only)
  - app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchDetailScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/reminder/ReminderListScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/reminder/ReminderEditorScreen.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerListController.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchController.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerLayoutRules.kt (grep only)
  - app/src/main/java/com/elroi/lemurloop/domain/reminder/ReminderArming.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/ReminderListViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/AlarmViewModel.kt (lines 75-119)
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt (lines 60-120, 280-300)
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/HomeTab.kt (grep only)
  - app/src/main/java/com/elroi/lemurloop/data/local/dao/StopwatchSessionDao.kt
  - app/src/main/res/values/strings.xml (grep)
  - app/src/main/res/values-he/strings.xml (grep)
  - app/src/test/java/com/elroi/lemurloop/domain/timer/TimerListControllerTest.kt (grep)
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchControllerTest.kt (grep)
  - app/src/test/java/com/elroi/lemurloop/ui/viewmodel/ReminderListViewModelTest.kt
  - app/src/test/java/com/elroi/lemurloop/HebrewResourceParityTest.kt
  - git rev-parse HEAD (confirmed baseline 4261d71)
  - diff values-he vs values-iw strings.xml (parity confirmed)
---

# Recommendation: adopt with amendments

The plan delivers the three founder locks (list+editor chrome, one Add placement, one delete pattern) and almost every load-bearing claim I checked is true against the code at `4261d71`. But it carries three real risks it does not name, and one stated goal that is not backed by its own implementation steps. None of these reopen a founder lock; each is a concrete amendment the winner should fold in before phase one.

The strongest of the unnamed risks: unifying alarm save onto the FAB's builder silently drops `aiPersona` (the bottom Save button sets it, the FAB does not) and silently forces `isEnabled = true` on every edit (the bottom button preserves the current enabled state). Both are behavior changes hidden behind "build the alarm the way the FAB does today." The second: Stopwatch undo is specified in the locked choices as a Timer-style 5-second snapshot window with `clearUndo()`, but the implementation text and the test list only cover restore-and-reseed — expiry and snackbar-dismiss are unguarded, so a late tap or a dismissed snackbar could revive a deleted stopwatch. The third: the maintainer persona says "one swipe chrome composable under `ui/components` so the four lists cannot drift," but the implementation steps edit each screen in place; no shared composable is in the work list.

# Reasoning (verified findings)

Notation: `[verified]` I opened the file and read the lines; `[plausible]` consistent with the code, not directly run; `[unverified]` I did not check it.

## What the plan gets right (verified)

- **Alarm list already implements the target delete chrome.** `AlarmListScreen.kt` lines 205-225 and 285-305 already use `SwipeToDismissBox` for both directions (`StartToEnd || EndToStart`), animate an error-colored background (`MaterialTheme.colorScheme.error` + `onError` tinted `Icons.Default.Delete`), and show a snackbar whose action re-inserts via `viewModel.addAlarm(alarm)` and whose dismiss leaves the row deleted. The only alarm-list change the lock actually requires is dropping the long-press confirm dialog (`onLongClick = { alarmToDelete = alarm }` at lines 249/328 and the `alarmToDelete` AlertDialog). `[verified]`
- **Alarm undo restores the same id and re-arms.** `AlarmViewModel.addAlarm` (lines 75-84) calls `repository.insertAlarm(alarm)` (same `Alarm` object, same `id`) and `scheduler.schedule(alarm)` when `isEnabled`. `[verified]`
- **Alarm editor has two divergent save paths.** The check FAB builder (lines 463-501) and the bottom "Save alarm" button (lines 1200-1276) are different `copy(...)` sites. The plan's claim that the bottom button drops vibration/snooze/math fields is `[verified]`: the bottom button omits `isSnoozeEnabled`, `vibrationPattern`, `vibrationCrescendoStartGapSeconds`, `mathProblemCount`, `mathGraduallyIncreaseDifficulty`, and `smileFallbackMethod`, and uses raw `label` instead of `label.takeIf { it.isNotBlank() }`.
- **"New Alarm" / "Edit Alarm" are hardcoded.** `AlarmDetailScreen.kt` line 427: `Text(if (alarmId.isNullOrBlank()) "New Alarm" else "Edit Alarm")`. The plan's move to `values`/`values-he`/`values-iw` is needed. `[verified]`
- **Alarm editor trash has no confirm.** Lines 444-449 call `viewModel.deleteAlarm(it); onNavigateUp()` directly. The plan's "gain that dialog" is needed. `[verified]`
- **Stopwatch detail Delete has no confirm.** `StopwatchDetailScreen.kt` lines 110-113 / 188-189: `onDelete = { viewModel.delete(session.id); onBack() }` behind an `OutlinedButton`. Plan's "gain that dialog" is needed. `[verified]`
- **Reminder list delete is overflow-menu + AlertDialog.** `ReminderListScreen.kt` lines 70-86 (confirm) and 200-212 (overflow `DropdownMenuItem`). Plan replaces this with swipe + snackbar + undo. `[verified]`
- **Reminder editor has no trash action.** `ReminderEditorScreen.kt` top bar has only a Save `TextButton` (lines 141-145). Plan adds a trash action using `reminder_delete_confirm` (= "למחוק את התזכורת?"). `[verified]`
- **Reminders is already a tab.** `HomeTab.kt` line 44 registers `HomeTab(Screen.Reminders.route, R.string.home_tab_reminders, ...)`, and `LemurLoopNavGraph.kt` lines 91-99 wrap `ReminderListScreen` in `HomeTabRoute(..., reminders = {...}, showBack = false)`. So the dial row to Reminders is redundant, as the founder locked. `[verified]`
- **Timer undo keeps the 5-second window + `clearUndo()`.** `TimerListController.kt` lines 20-30, 110-145, and tests `undo_afterFiveSeconds_expires`/`clearUndo_dropsTheSnapshot` (TimerListControllerTest lines 94-111). `[verified]`
- **Stopwatch `deleteAndReseedIfLast` always reseeds with id 0.** `StopwatchSessionDao.kt` lines 44-50 delete then `insert(idleSeed())` where `idleSeed()` uses `id = 0L`. So the auto-seed is a stable, identifiable row. `[verified]`
- **Reminder undo can re-arm via `ReminderArming.saveAndArm`.** `ReminderArming.kt` lines 17-27 `upsert(reminder)` returns the same id (Room `REPLACE` re-inserts a non-conflicting id) then `armExisting` reschedules. `ReminderListViewModel.setEnabled` already shows this pattern. `[plausible]`
- **Back arrows on timer sub-screens misuse `btn_cancel`.** `TimerSettingsScreen.kt` line 69, `TimerKeypadScreen.kt` line 76, `TimerFocusScreen.kt` line 70 all use `Icons.AutoMirrored.Filled.ArrowBack` with `contentDescription = stringResource(R.string.btn_cancel)`. That is semantically wrong (a back affordance read as "Cancel"). The plan's switch to `btn_back` is a real accessibility fix, not just cosmetic. `[verified]` `StopwatchDetailScreen.kt` line 89 has the same bug. `[verified]`
- **`alarm_list_title` is "LemurLoop", `home_tab_alarms` is "Alarms"/"שעון".** The Alarms top bar currently shows the app name; the lock swaps it for the tab label. `[verified]` in `values/strings.xml` line 381-382 and `values-he/strings.xml` lines 383-384.
- **`timer_empty` is "No timers" / "אין טיימרים".** The lock changes it to "No timers yet" matching the `alarm_list_empty` "אין עדיין שעונים" pattern. `[verified]`
- **`values-he` and `values-iw` parity is enforced by `HebrewResourceParityTest`.** Adding new strings to both identically is the only way to keep the test green. `[verified]`

## Defects / gaps (verified severity)

### D1 — High: unifying alarm save onto the FAB builder drops `aiPersona` and forces `isEnabled = true` on every edit

The FAB builder (`AlarmDetailScreen.kt` lines 463-501) does **not** set `aiPersona`. The bottom Save button (lines 1210-1270) **does** set `aiPersona = aiPersona`. The plan locks: "One top-bar Save builds the alarm the way the FAB does today." Literal execution drops `aiPersona` for every save: for a new alarm `currentAlarm` is null and `Alarm(time = time)` defaults `aiPersona`; for an edit the FAB `copy(...)` preserves the previously-stored `aiPersona` (so edits are fine), but any user who picks a different AI persona in the editor and hits the (now removed) bottom button path today would, under the unified FAB path, lose that change. `[verified]` the field divergence exists; `[plausible]` that the editor exposes an `aiPersona` picker that this regresses (I did not open the briefing section).

The FAB also sets `isEnabled = true` unconditionally (line 500). The bottom button does **not** touch `isEnabled`, so today editing a disabled alarm and saving keeps it disabled. Under the unified FAB path, every save re-enables the alarm. That is a behavior change for the "edit a disabled alarm" case the plan does not acknowledge. `[verified]`

**Amendment:** the single Save builder must be a *merge* of the two paths, not the FAB path verbatim. Required fields in the unified builder: everything the FAB sets today **plus** `aiPersona = aiPersona`, and `isEnabled = currentAlarm?.isEnabled ?: true` (preserve on edit, default-on for new). The plan's pure-alarm-editor builder test (it already lists "vibration, math, and snooze fields survive") should also assert `aiPersona` survives and that `isEnabled` is preserved when editing a disabled alarm.

### D2 — High: Stopwatch undo is underspecified relative to the locked "same snapshot window"

The locked choice says: "Stopwatch and Reminder get the same snapshot window" — i.e. a Timer-style 5-second window with `clearUndo()` on snackbar dismiss. But:

- `StopwatchController.kt` today has **no** `pendingUndo`, no `undoUntilEpochMillis`, no `clearUndo()`, no `undo()`. The whole mechanism is new. `[verified]`
- The implementation text only says: "Undo in `StopwatchController.kt`, using a plain `delete` after the original row is back so the reseed cannot fire mid-undo." It does not specify the window length, expiry behavior, or `clearUndo()`. `[verified]` from the plan text.
- The test list for `StopwatchControllerTest.kt` covers only three cases: non-last restore, last-row untouched-seed removal, last-row with user-modified seed. There is **no** `UndoExpired` test and **no** `clearUndo`-after-dismiss test. `[verified]` from the plan text.

Failure mode if left as written: the snackbar dismiss path has no `clearUndo()`, so a user who swipes the last stopwatch, dismisses the snackbar, then swipes another row, could have two pending snapshots; or a 10-second-late Undo tap resurrects a session the user already mentally deleted. The Timer tests (`undo_afterFiveSeconds_expires`, `clearUndo_dropsTheSnapshot`) exist precisely to lock this. Stopwatch has no equivalent.

**Amendment:** add to the Stopwatch work and tests: a `pendingUndo: StopwatchSession?` + `undoUntilEpochMillis` + `clearUndo()` mirroring Timer; a 5-second `UNDO_WINDOW_MILLIS`; an `UndoExpired` result (or refuse-on-expiry returning `Refused`) and a `clearUndo_dropsTheSnapshot` test; snackbar-dismiss calls `clearUndo()` in `StopwatchScreen`. Same shape for `ReminderListViewModel` undo (it also has no window today — `delete()` just cancels and deletes).

### D3 — Medium: the "untouched idle seed" predicate is not defined

The locked behavior: "Undo of the last row restores that session and removes the auto-seed only while the seed is still an untouched idle row. If the user has started or renamed that seed, Undo restores the deleted session beside it." The implementation text says only "plain `delete` after the original row is back." The predicate for "untouched idle" is left to the implementer. `StopwatchSessionDao.idleSeed()` (lines 59-66) defines idle as `id=0, label=null, phase="Idle", accumulatedMillis=0, runStartedElapsedRealtime=null, lapsText=""`. That is the natural predicate, but the plan does not name it, and the three test cases do not assert the predicate's *negative* (a seed with `phase="Running"` or a non-null `label` is kept).

**Amendment:** lock the predicate explicitly in the plan: a seed is "untouched idle" iff `label == null && phase == StopwatchPhase.Idle && accumulatedMillis == 0L && runStartedElapsedRealtime == null && laps.isEmpty()`. Add a fourth Stopwatch test: undo when the seed has been started leaves two rows (the restored snapshot plus the started seed).

### D4 — Medium: the shared swipe composable is in the persona note but not in the implementation steps

The maintainer persona says: "one swipe chrome composable under `ui/components` so the four lists cannot drift on direction and background again. Undo state stays in the feature controller." The implementation section lists per-screen edits to `TimerScreen.kt`, `StopwatchScreen.kt`, `ReminderListScreen.kt`, and (implicitly) `AlarmListScreen.kt` already having the chrome. There is no step "create `ui/components/SwipeToDeleteRow.kt`" or similar. So the anti-drift goal is aspirational; execution re-implements the background/icon/alignment per screen, which is exactly how the four lists drifted in the first place (Timer's background is a bare `Icon` at `CenterStart` with no error color — `TimerScreen.kt` lines 178-186 — while Alarms already has the error-color + alignment-on-both-sides version).

**Amendment:** add an explicit first implementation step: extract the Alarms-list swipe chrome (the `SwipeToDismissBox` + error background + delete icon + both-direction enable flags + snackbar host interaction) into a small shared composable, with the delete/undo callbacks passed in. Have `AlarmListScreen` consume it too (so the one screen already doing the right thing is not left as the odd one out). Keep `pendingUndo` and `clearUndo()` in the controllers, as the persona says.

### D5 — Low: `deletesWhenSwipingTowardEnd` becomes dead code, on purpose

The plan says: "leave unused `deletesWhenSwipingTowardEnd` and its test alone." `TimerLayoutRules.kt` line 6 defines it; `TimerLayoutRulesTest.kt` lines 12-19 test it. Once both-direction swipe is the chrome, the RTL-direction predicate is no longer consulted. Leaving dead code + a test for it is a maintainer smell the plan explicitly chooses. `[verified]`

**Amendment (optional):** either delete `deletesWhenSwipingTowardEnd` + its test in the same PR, or leave a one-line comment in `TimerLayoutRules.kt` stating it is retained for the plain-keypad creation flow and is intentionally not used by list swipe. Do not leave it silently dead.

### D6 — Low: `addAlarm` on undo re-fires the buddy lifecycle notifier

`AlarmViewModel.addAlarm` (lines 76-83) calls `buddyLifecycleNotifier.onAlarmSaved(previous, alarm)` with `previous = repository.getAlarmById(alarm.id)`. On undo, `previous` is null (the row was deleted), so undo is treated as a fresh "alarm set" for buddy lifecycle. A user who deletes a buddy-enabled alarm and immediately hits Undo could send a "buddy notified: alarm set" message the user did not expect. The plan's undo section does not mention this side effect. `[verified]` the notifier call exists; `[plausible]` that it produces a visible notification.

**Amendment:** either accept this (undo genuinely does re-create the alarm, so a set-notification is arguably correct) and say so in the plan, or thread a `source: Undo` flag through `addAlarm` to suppress the lifecycle notification on undo. State the choice.

### D7 — Low: the Reminder dial row removal leaves a dangling lambda the plan does not name

`AlarmsAddSpeedDial.kt` takes `onReminder`, `onQuickAlarm`, `onAlarm`. `AlarmListScreen.kt` lines 134-137 still pass `onReminder = { addSurface = Closed; onNavigateToReminder() }`. The plan lists editing `AlarmsAddSpeedDial.kt` and "the `onNavigateToReminder` block in `LemurLoopNavGraph.kt`" but does not name the lambda wiring inside `AlarmListScreen.kt`. The implementer will handle it, but the plan's "Entry is the Alarms add speed dial" sentence in `ARCHITECTURE.md` and the `AGENTS.md` reminder entry both need updating, and the `AlarmListScreen` `onNavigateToReminder` parameter would become dead. `[verified]` the lambda exists.

**Amendment:** add `AlarmListScreen.kt`'s `onNavigateToReminder` parameter removal (or repurposing) to the screen edit step explicitly, alongside the nav-graph block removal.

### D8 — Low: Stopwatch detail Delete confirm dialog copy is unspecified

The plan says "Stopwatch detail Delete gain that dialog" but does not name the confirm string. `stopwatch_delete` is "Delete" / "מחיקה" (a button label, not a confirm question). There is no existing `stopwatch_delete_confirm`. A new string is needed in all three locales. `[verified]` no confirm string exists; the alarm confirm (`dialog_delete_alarm_title` = "למחוק את השעון?") and reminder confirm (`reminder_delete_confirm` = "למחוק את התזכורת?") establish the question pattern.

**Amendment:** name the new string (e.g. `stopwatch_delete_confirm` = "Delete this stopwatch?" / "למחוק את הסטופר?") in the plan's string step, with `values-he` and `values-iw` identical.

# Risks and unknowns

- **R1 — Stopwatch undo is the largest new mechanism and the plan is thinnest there.** Stopwatch has no controller-level undo today (no `pendingUndo`, no window, no `clearUndo`). The lock promises "the same snapshot window" as Timer, but the implementation text and tests do not back that. This is the single most likely place for a regression or a silent late-revival bug. (D2)
- **R2 — The alarm-save unification has two silent behavior changes the plan does not list.** `aiPersona` loss on the new-alarm path and forced `isEnabled = true` on edit. Both are invisible in a green build. This is the highest-severity *silent* gap: a green `assembleDebug` and a passing builder test (as the plan specifies it) would not catch either. (D1)
- **R3 — "One chrome" is a stated goal the steps do not deliver.** If the four screens are edited in place, Timer and Stopwatch will get a new local swipe implementation, Alarm stays on its own, and the next contributor edits one but not the other three. The drift the founder wants gone returns. (D4)
- **R4 — Reminder undo has no expiry/window either.** The plan mentions "Stopwatch and Reminder get the same snapshot window" but only Stopwatch gets controller text. `ReminderListViewModel` has no `pendingUndo` and no test for undo-expiry. The reminder undo could suffer the same late-tap problem as Stopwatch. (D2)
- **R5 — The plan's verification section is a device walk only for the new chrome.** "Hebrew swipe works both ways" and "last stopwatch still replaced by one idle row when Undo is dismissed" are device-gated. There is no instrumented UI suite (`app/src/androidTest` has no tests). So the chrome contract (both-direction swipe, error color, undo restoration of the same id) is only proven by a human walk. Controller tests cover id restoration but not swipe direction or background color. `[verified]` no androidTest suite exists.
- **R6 — `AlarmListScreen` undo for the *inactive* alarm section re-uses the same code path as active.** Lines 285-305 mirror 205-225. Any change to the shared chrome must touch both call sites unless a shared composable is extracted (D4). The plan does not call out the two-site duplication.

# What I would need to be wrong

- For **D1** to be a non-issue: either `aiPersona` is not user-settable in the alarm editor (so dropping it on save is harmless because nothing changes it), or the bottom Save button's `aiPersona` line is already dead (the field is always the default). I did not open the briefing/AI section of `AlarmDetailScreen` to confirm the `aiPersona` picker exists and is wired. If a reviewer verifies `aiPersona` is read-only/default in the editor, D1's `aiPersona` half collapses (the `isEnabled = true` half stands).
- For **D2** to be a non-issue: the founder may have intended Stopwatch/Reminder undo to have *no* expiry window — a snackbar-time-only undo that dies when the snackbar dismisses, with no 5-second clock. The lock's "same snapshot window" phrasing argues against that, but if the founder clarifies "snackbar-only, no window," then no `UndoExpired` test is needed and the implementation is simpler.
- For **D4** to be a non-issue: the maintainer persona is a *note*, not a locked choice. If the founder is fine with per-screen swipe implementations (and Alarm already proves the pattern), the shared composable is a stretch goal, not a gap. The implementation would still ship; only the anti-drift property is weaker.
- For **D6** to be a non-issue: if `buddyLifecycleNotifier.onAlarmSaved` no-ops when the alarm id is unchanged or when the buddy feature is disabled, undo re-firing it is invisible. I did not open `BuddyLifecycleNotifier`.

# Open questions for the human (only those that change the work)

1. **Stopwatch/Reminder undo window:** is the "same snapshot window" a true 5-second clock with `UndoExpired` + `clearUndo()` (Timer parity, needs new tests), or a snackbar-lifetime-only undo (simpler, no window tests)? D2/D4 turn on this.
2. **Alarm save unification:** should the single builder preserve `isEnabled` on edit (current bottom-button behavior) or always force enabled (current FAB behavior)? And does the editor expose an `aiPersona` picker the unified builder must carry? D1 turns on this.
3. **Shared swipe composable:** is the "one chrome composable under `ui/components`" a locked deliverable for this plan, or a maintainer aspiration that can defer to a follow-up? D4 turns on this. If locked, the phase that extracts it must also re-point `AlarmListScreen` at it (the screen already doing the right thing), which is not in the current steps.
4. **`deletesWhenSwipingTowardEnd`:** delete it with its test, or leave it documented-as-retained? D5.

# Scorecard self-assessment (for the meta-analyst)

- Unique risk found: D1 (`aiPersona` + `isEnabled` silent regressions in the alarm-save unification) and D2 (Stopwatch undo window underspecified vs. the lock) are, as far as I can tell without reading peer passes, the two findings most likely to be uniquely mine — both are silent-failure-class bugs (green build hides them), exactly the class `verify-silent-skip-preconditions` flags.
- Correctness: every load-bearing claim above is marked `[verified]` against the cited file:line or `[plausible]` where stated.
- Completeness: covers all four list screens, both editor save paths, both delete confirm paths, the nav-graph dial removal, the controller undo mechanisms, and the three locale files. I did not open `AlarmCreationWizard.kt`, `QuickAlarmSettingsScreen.kt`, or the alarm editor's briefing/AI section; claims about those are `[unverified]` and noted.
- Actionability: each defect has a concrete amendment (a field to add, a test to add, a predicate to define, a string to name).
- Artifact quality: frontmatter complete, `independence: confirmed` (no peer pass read; the grep for `HebrewResourceParityTest` returned filenames of unrelated-task passes in `docs/product/research/` which I did not open), relative links resolve from this file's location under `docs/product/research/list-chrome-consistency/`.







