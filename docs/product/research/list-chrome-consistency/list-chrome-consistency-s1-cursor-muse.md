---
agent: cursor-muse
model: muse-wonder-1.0-high
stage: 1
task_id: list-chrome-consistency
date: 2026-12-13
baseline_commit: 4261d71788006313b812a4d60d8a447a46e59acd
independence: confirmed
inputs_consulted:
  - tmp/.multi-agent-convergence-protocol.md
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmsAddSpeedDial.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmListScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmDetailScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerKeypadScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerFocusScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchDetailScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/reminder/ReminderListScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/reminder/ReminderEditorScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/Screen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/AlarmViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/TimerViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/StopwatchViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/ReminderListViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/ReminderEditorViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerListController.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerLayoutRules.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchController.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchModels.kt
  - app/src/main/java/com/elroi/lemurloop/domain/reminder/ReminderArming.kt
  - app/src/main/java/com/elroi/lemurloop/domain/model/Alarm.kt
  - app/src/main/java/com/elroi/lemurloop/domain/buddy/AlarmBuddyLifecycleNotifier.kt
  - app/src/main/java/com/elroi/lemurloop/domain/repository/StopwatchRepository.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/ReminderRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/dao/StopwatchSessionDao.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/QuickAlarmSettingsScreen.kt
  - app/src/main/res/values/strings.xml
  - app/src/main/res/values-he/strings.xml
  - app/src/main/res/values-iw/strings.xml
  - app/src/test/java/com/elroi/lemurloop/domain/timer/TimerListControllerTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchControllerTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/viewmodel/ReminderListViewModelTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/viewmodel/ReminderEditorViewModelTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/viewmodel/StopwatchViewModelTest.kt
  - app/src/test/java/com/elroi/lemurloop/HebrewResourceParityTest.kt
  - docs/agents/ARCHITECTURE.md
  - AGENTS.md
---

# List-chrome consistency plan — Stage 1 review (cursor-muse)

## Recommendation

**Adopt with amendments.** The founder locks are deliverable and most of the substrate already exists, but do not start implementation until amendments A1–A6 below are written into the plan as replacement rules. As drafted, the plan silently picks the wrong alarm-save semantics on two fields, has no mechanism for its own timer-cap lock, and omits the view-model/repository files that two of its undo paths must touch. Those are not implementation details; each produces a concrete wrong outcome (stated per finding). No founder lock needs reopening.

## What is already true (verified, grounds for adopt)

- Alarm list swipe already matches the lock: both `SwipeToDismissBoxValue` directions, error background, delete icon, snackbar Undo, dismiss keeps deleted [verified: `AlarmListScreen.kt` active and inactive item blocks]. The real alarm work is removing long-press and de-duplicating that twice-copied swipe block, not building swipe.
- The Alarms floating action button (FAB) is already a speed dial with scrim; removing the Reminder row is a subtraction [verified: `AlarmsAddSpeedDial.kt`, `AlarmListScreen.kt`]. Reminders is already a bottom-bar tab with its own FAB [verified: `LemurLoopNavGraph.kt` Reminders route, `ReminderListScreen.kt`].
- Timer undo substrate is real: `TimerListController.delete/undo/clearUndo`, 5-second window, `UndoExpired`, and a `clearUndo_dropsTheSnapshot` test all exist [verified: `TimerListController.kt`, `TimerListControllerTest.kt`].
- Reminder re-arm on undo is sound: `ReminderArming.saveAndArm` upserts (same id is preserved by the Room upsert), then schedules or cancels and rewrites `lastScheduledEpochMillis` [verified: `ReminderArming.kt`, `ReminderRepositoryImpl.kt`].
- Stopwatch reseed is real and transactional at the data access object (DAO) layer [verified: `StopwatchSessionDao.deleteAndReseedIfLast`].
- `home_tab_alarms` exists in all three locales (Hebrew "שעון") [verified: `values/strings.xml`, `values-he/strings.xml`, `values-iw/strings.xml`].

## Verified findings

Severity order. Every claim below was checked against the baseline commit.

### F1 (High) — "Build it the way the FAB does today" silently re-enables disabled alarms and drops the persona edit

The two save paths in `AlarmDetailScreen.kt` diverge on more than the plan lists. The check FAB [verified: FAB `onClick` in `AlarmDetailScreen.kt`] sets `label.takeIf { it.isNotBlank() }`, the smile-math override, `mathGraduallyIncreaseDifficulty`, `isSnoozeEnabled`, both vibration fields — and `isEnabled = true`. The bottom button [verified: bottom Save `onClick` in the same file] keeps the raw `label` string, drops those fields, but sets `aiPersona = aiPersona` and preserves the stored `isEnabled` (copy semantics).

Concrete failures if the plan's sentence is followed literally:

- State: an existing **disabled** alarm is edited; user taps the new top-bar Save. FAB semantics → `isEnabled = true` → `AlarmViewModel.addAlarm` schedules it [verified: `AlarmViewModel.addAlarm` schedules when `isEnabled`]. Wrong outcome: an alarm the user deliberately turned off rings, as a side effect of a chrome-consistency change. Neither the founder locks nor the plan ever state this choice.
- State: user changes the briefing persona in the editor, saves via FAB path. FAB copy does not carry `aiPersona`, so the stored value survives and the edit is silently lost. The bottom button applies it. "The way the FAB does today" regresses this.
- Buddy fields also diverge (FAB nulls `buddyName`/`userName` when buddy is off; the bottom button writes `userName = buddyUserName.ifBlank { null }` even when buddy is off) [verified: both `onClick` blocks].

The plan's builder test ("blank label becomes null; vibration, math, and snooze fields survive") would pass while both failures ship.

**Amendment A1 (replacement rule):** the plan must contain a field-by-field decision table for the builder, not the phrase "the way the FAB does today". Minimum rows requiring an explicit locked value: `isEnabled` (recommend: preserve the existing alarm's value; `true` only for a new alarm, matching `Alarm(isEnabled = true)` default [verified: `Alarm.kt`]), `aiPersona` (take the editor value, as the bottom button does), `label` (blank → null), buddy fields when buddy is off (null), smile-math override, `mathGraduallyIncreaseDifficulty`, `isSnoozeEnabled`, both vibration fields. The builder test must assert each row, including "editing a disabled alarm keeps it disabled" and "a changed persona survives". Also lock the top-bar Save's visibility rule (FAB is `hasChanges || new`; bottom button is always present) — the plan never says which the single Save inherits.

### F2 (High) — The timer-cap FAB lock has no mechanism, and the snackbar has nothing to call

- Today the Timer top-bar plus navigates unconditionally (`LemurLoopNavGraph.kt`: `onAdd = { navigate(TimerNew) }`), and the cap only surfaces *after* the keypad tries to start: `TimerKeypadScreen.start` calls `viewModel.start(...)` then `onBack()` unconditionally, and `TimerViewModel` turns `LimitReached` into the banner [verified: all three files]. So "at the cap the FAB does not open another keypad" requires a pre-navigation gate the plan never specifies: who owns the count check (`TimerListUiState.timers.size` vs a controller query), and what sets `limitReached` when navigation is refused — there is no `TimerViewModel` entry point for that today.
- "Snackbar dismiss calls `clearUndo()`" — `TimerViewModel` exposes `undo()` and `delete(id)` but **no** `clearUndo()`; the controller is private to the view model [verified: `TimerViewModel.kt`]. The plan's file list for the timer names only `TimerScreen.kt`. Same class of omission: `StopwatchViewModel` has no `undo()` and `ReminderListViewModel` has no `undo()`/`clearUndo()` [verified: both files], yet the screens are the only files listed for wiring their snackbars.

**Amendment A2:** add to the plan's file list `TimerViewModel.kt` (expose `clearUndo()` that also refreshes `undoVisible`; add the cap gate, e.g. FAB handler checks the current count and calls a `showLimitReached()` instead of `onAdd`), `StopwatchViewModel.kt` (expose `undo()`/`clearUndo()`), and `ReminderListViewModel.kt` undo exposure. Add a controller/view-model test: at 20 timers, the add action sets the limit state and does not navigate (assertable at view-model level; the navigation half is device-walk).

### F3 (High) — Stopwatch undo: missing files, missing atomicity, missing renamed-seed test

- The plan says undo uses "a plain `delete` after the original row is back". `StopwatchRepository` has **no** plain delete — only `deleteAndReseedIfLast` [verified: `StopwatchRepository.kt`, `StopwatchRepositoryImpl.kt`]. Adding it changes the interface, which breaks every fake: `StopwatchControllerTest.FakeRepo`, `StopwatchViewModelTest.FakeRepo`, and the anonymous fake in `StopwatchDataWiperTest` [verified: all three]. None of these files, nor `StopwatchRepository.kt`/`StopwatchRepositoryImpl.kt`, is in the plan's list. The DAO already has `delete(id)` [verified: `StopwatchSessionDao.kt`], so the change is small — but unlisted interface work in a tests-first plan is how the red phase surprises.
- Atomicity: `StopwatchController` is documented as the sole mutation path behind one `Mutex` [verified: class doc and `delete`]. If undo checks "seed still untouched" and then upserts/deletes in separate calls without holding that mutex, this interleaving is possible: delete last row → seed inserted → user taps Play on the seed (mutex-free gap) → undo deletes the now-running seed and restores the old row. The user loses a running stopwatch they started. The plan's sentence does not state that check-upsert-delete-shade-sync is one `mutex.withLock` block.
- The founder lock covers a seed the user "has started **or renamed**"; the plan's test list only has "undo leaves a seed the user already started". A renamed-but-idle seed (set via detail rename) is exactly the case an `phase == Idle`-only check gets wrong. Untouched must be defined: `phase == Idle && label == null && accumulatedMillis == 0 && laps.isEmpty() && runStartedElapsedRealtime == null` (fields per `StopwatchSession.idle()` [verified: `StopwatchModels.kt`]).
- Unstated semantics: restoring a session that was **Running** when deleted restores its old `runStartedElapsedRealtime`, so elapsed time includes the deleted interval. That may be right ("it kept running in spirit"), but the plan must say so, because the alternative (pause-on-restore) changes what the user sees. Also unstated: shade sync after undo (delete syncs the shade today [verified: `StopwatchController.delete`]).

**Amendment A3:** plan text becomes: undo is one `mutex.withLock` block — capture snapshot on delete (including the seed id created by the reseed), on undo upsert the original, then plain-delete the seed only if it still matches the full untouched predicate above, then one shade sync. Add the repository method and the three test fakes to the file list. Add tests: renamed-seed case, started-seed case (exists in plan), undo-of-running keeps running with original anchor (or the locked alternative), and shade sync count.

### F4 (Medium-High) — Reminder editor trash has no delete path; list-delete removal is left implicit

- `ReminderEditorViewModel` has `save()` and **no delete**, and its constructor takes repository + arming + notifications — no scheduler [verified: `ReminderEditorViewModel.kt`]. The editor screen therefore cannot implement the locked trash action by itself. Two clean options: inject `ReminderScheduler` into the view model (constructor change; `ReminderEditorViewModelTest` builds the view model positionally and already owns a `RecordingReminderScheduler` it passes to `ReminderArming` [verified: test file]), or add a `deleteAndDisarm` to `ReminderArming` next to `saveAndArm` (keeps the cancel-then-delete ordering in one domain place; the list view model's `delete` could reuse it). The plan lists only `ReminderEditorScreen.kt` for this and neither option. It also never says the trash shows only when `editingExisting` and not while `loading`/`missing`, nor that confirm navigates back without going through the `savedId` effect.
- On the list, deletion today is overflow → confirm dialog (`pendingDelete`) [verified: `ReminderListScreen.kt`]. The lock says list delete becomes swipe + snackbar Undo and the overflow row goes away. The plan must state explicitly that the `pendingDelete` dialog is removed from the list screen (it is the same dialog copy the *editor* gains — easy to confuse during implementation).

**Amendment A4:** pick the arming-level delete (recommendation: `ReminderArming` gains the cancel+delete used by both list undo-delete and editor delete, so ordering `cancel` before `delete` — already locked by `delete_cancelsScheduleThenRemovesRow` [verified: `ReminderListViewModelTest.kt`] — exists once), name `ReminderEditorViewModel.kt` (+ its test) in the file list, gate the trash on `editingExisting && !loading && !missing`, and state the list `pendingDelete` removal in one sentence.

### F5 (Medium) — Alarm undo stays a UI-closure, contradicting the plan's own "undo state stays in the controller" rule

Alarm has no controller; its undo snapshot is the `alarm` value captured by a coroutine launched inside `confirmValueChange` in the composable, with a 300 ms `delay` before `deleteAlarm` and the snackbar shown on the screen's `SnackbarHostState` [verified: `AlarmListScreen.kt`, both copies]. The plan's maintainer note says "Undo state stays in the feature controller, not in the composable", but its Alarm step is only "bar title, drop long-press delete" — so the finished state violates its own rule, and alarm undo remains the one feature whose undo dies with the composition and whose two list sections carry two copies of the logic. Related pre-existing effect the plan should at least name: undo calls `addAlarm(alarm)`, which looks up `previous` (now null after delete) and calls `AlarmBuddyLifecycleNotifier.onAlarmSaved(null, alarm)` — i.e. delete-then-Undo can send the buddy "alarm set" Short Message Service (SMS) a second time for a confirmed buddy with `notifyBuddyOnSet` [verified: `AlarmViewModel.addAlarm/deleteAlarm`, `AlarmBuddyLifecycleNotifier.onAlarmSaved`]. Not created by this plan, but the plan re-locks this undo path as the permanent pattern.

**Amendment A5:** either (a) move alarm undo state into `AlarmViewModel` (snapshot + `undoDelete()`), matching the rule the plan states for the other three, or (b) delete that sentence from the persona notes and explicitly scope alarm as the exception. Silent contradiction is the bad outcome. If (a), add a view-model test that delete-then-undo re-inserts the same id and reschedules only when enabled.

### F6 (Medium) — `btn_back` scope is not enumerable from the plan

Current `btn_cancel`-as-back-arrow sites [verified by search of the four features]: `TimerKeypadScreen`, `TimerFocusScreen`, `TimerSettingsScreen`, `StopwatchDetailScreen`, `StopwatchSettingsScreen`, `QuickAlarmSettingsScreen`. The plan says "back-arrow descriptions in the timer, stopwatch, and quick-alarm screens listed above" — but the quick-alarm settings screen and the timer/stopwatch settings and focus screens are **not** listed above, so an implementer following the file list leaves half of them. Note the founder lock also protects the timer limit banner's close control staying `btn_cancel` [verified: `TimerScreen.kt` limit row] — a blanket find-replace of `btn_cancel` in `TimerScreen.kt` would break that lock, since the same file uses `btn_cancel` for dialog dismiss buttons too.

**Amendment A6:** replace that sentence with the six file names above, plus the explicit exclusion "limit banner close and all dialog Cancel buttons keep `btn_cancel`". Add a grep-level check to verification (no `ArrowBack` with `btn_cancel` remains in those files).

### F7 (Medium) — Snackbar copy strings are never enumerated

There is an `alarm_list_deleted`/`alarm_list_undo` pair, but no deleted-message string for timer, stopwatch, or reminder, and only `timer_undo` as a stray Undo label [verified: `values/strings.xml`]. The plan's strings sentence covers only New/Edit Alarm and the timer empty copy. Per repo rules every new string goes into `values`, `values-he`, `values-iw` with the two Hebrew files byte-identical [verified: `HebrewResourceParityTest.kt` compares file text]. **Amendment A7:** enumerate the new keys (deleted-message per feature or one shared "Deleted" + Undo reuse decision) in the plan, in all three files.

### F8 (Medium) — Alarm trash is reachable on a brand-new alarm

The trash renders when `alarmId != null`; the "new" route passes `alarmId = ""` (`createRoute(alarmId ?: "")` → `AlarmDetail.createRoute("")` [verified: `LemurLoopNavGraph.kt`, `Screen.kt`]), so on New Alarm the trash is visible, `currentAlarm` is null, and tapping it silently navigates up, discarding the draft with no discard dialog. Adding the confirm dialog under the same condition makes it worse: "Delete this alarm?" for an alarm that does not exist. **Amendment A8:** gate trash and dialog on `currentAlarm != null` (a loaded, persisted alarm), and add that state to the device walk.

### F9 (Low-Medium) — Docs update is one sentence short of self-consistent

The plan updates the "Entry is the Alarms add speed dial" sentence in `docs/agents/ARCHITECTURE.md` [verified: that sentence exists in the Reminders section], but the same section's device smoke step 1 still reads "Alarms tab → Add Alarm → Reminder" [verified: same file], which becomes false the moment the dial row is removed. The `AGENTS.md` line "Alarms FAB → list and editor" needs the same fix [verified: AGENTS.md Reminders bullet]. **Amendment A9:** name both spots (architecture entry sentence *and* smoke step 1; the AGENTS.md bullet).

### F10 (Low) — Smaller unspecified mechanics

- Snackbar duration vs the 5-second windows: alarm today uses `SnackbarDuration.Short`; the plan never locks duration for the four lists, nor what a second swipe-delete does to the first snapshot (single-slot overwrite is the Timer controller's model [verified: one `pendingUndo` field]; stopwatch/reminder "same snapshot window" inherits this silently). State both: one duration, and "a second delete replaces the first snapshot; the first item is then unrecoverable" or the alternative.
- Toolbar back on the alarm editor: `BackHandler` fires only when `hasChanges` [verified: `AlarmDetailScreen.kt`], while the toolbar arrow calls `onNavigateUp` directly. "Uses the same discard dialog" must be conditional (dialog only when `hasChanges`, otherwise navigate) or every unedited open-then-back gains a dialog.
- Shared swipe composable placement ("under `ui/components`") is asserted in the persona notes but the implementation list never names creating it, and the alarm screen's duplicated blocks are the main drift risk it exists to kill. Name the file and which of the four lists adopt it in this change (all four, or say which are deferred).

## Risks and unknowns

- No instrumented user interface (UI) suite exists, so swipe-vs-card-button gesture competition (stopwatch cards carry Play/Pause/Lap buttons; reminder rows carry a Switch) is only provable on device. The plan's device walk covers Hebrew both-direction swipe, which is the right check, but should add "row buttons still tappable after the swipe wrapper" per list.
- Right-to-left (RTL): `SwipeToDismissBoxValue.StartToEnd/EndToStart` are logical directions; the existing alarm code accepts both values, which is why Hebrew works there. The shared composable must keep "accept both" rather than mapping visual left/right. The plan leaves the old `deletesWhenSwipingTowardEnd` helper and its test alone [verified: `TimerLayoutRules.kt`, used by no production call site today] — harmless, but the plan should not imply it drives the new swipe.
- The 300 ms `delay` + `AnimatedVisibility` hide-then-delete in the alarm list interacts with any shared composable; removing it changes list animation timing. Unspecified in the plan.
- Timer undo at the list cap returns `LimitReached` and keeps the snapshot [verified: `TimerListControllerTest.undo_whenTheListIsFull_isRefused`]; with the inline Undo button gone, that state has no visible surface except the limit banner. Acceptable, but the snackbar action tap at cap will appear to do nothing except possibly show the banner — worth one device-walk line.

## What I would need to be wrong

- On F1: if the founder actually intends "saving an edit re-enables the alarm" as product behavior (some alarm apps do treat Save as arm), then FAB semantics are a feature — but that decision is currently invisible in both the locks and the plan, and the `aiPersona` drop would still be a regression with no defender.
- On F3: if the implementer naturally writes undo as a single mutex block and updates all fakes without being told, F3 is process noise. The verified part — the interface and fakes are absent from the file list of a tests-first plan — stands regardless.
- On F5(buddy SMS): if `notifyBuddyOnSet` alarms are rare and a duplicate "set" message on undo is considered harmless, F5's second half is minor. The architectural contradiction (plan states a rule its own steps don't implement) stands either way.

## Open questions for the human

1. Alarm Save on an existing **disabled** alarm: preserve disabled, or re-enable (today's FAB behavior)? This changes the builder table and one test. (Blocks A1.)
2. Single-slot undo for stopwatch/reminder (second swipe-delete makes the first permanent), matching Timer — acceptable, or must each snackbar undo its own row as alarms do today? (Changes controller design for two features.)
3. Restoring a stopwatch that was Running when swiped away: elapsed keeps counting across the deleted interval, or it comes back paused at the deletion moment?
4. Timer has no delete anywhere except the swipe (TimerFocus screen has no delete [verified: `TimerFocusScreen.kt`]) — after this plan, is swipe-only deletion acceptable for accessibility, or should the focus screen gain the editor-style delete as part of "one delete pattern"? The founder locks say editor delete confirms for alarm/stopwatch/reminder and are silent on timer focus.
