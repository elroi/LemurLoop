---
agent: cursor-kimi
model: kimi-k3-max
stage: 1
task_id: list-chrome-consistency
date: 2026-12-13
baseline_commit: 4261d71788006313b812a4d60d8a447a46e59acd
independence: confirmed
inputs_consulted:
  - tmp/.multi-agent-convergence-protocol.md
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmListScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmsAddSpeedDial.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmDetailScreen.kt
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
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/AlarmViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/TimerViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/StopwatchViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/ReminderListViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/ReminderEditorViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerListController.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerLayoutRules.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerCreation.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/CountdownTimer.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchController.kt
  - app/src/main/java/com/elroi/lemurloop/domain/reminder/ReminderArming.kt
  - app/src/main/java/com/elroi/lemurloop/domain/model/Alarm.kt
  - app/src/main/java/com/elroi/lemurloop/domain/repository/StopwatchRepository.kt
  - app/src/main/java/com/elroi/lemurloop/domain/repository/ReminderRepository.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/dao/StopwatchSessionDao.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/dao/AlarmDao.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/dao/TimerDao.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/dao/ReminderDao.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/entity/StopwatchSessionEntity.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/entity/ReminderEntity.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/ReminderRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/TimerRepositoryImpl.kt
  - app/src/main/res/values/strings.xml
  - app/src/main/res/values-he/strings.xml
  - app/src/main/res/values-iw/strings.xml
  - app/src/test/java/com/elroi/lemurloop/domain/timer/TimerListControllerTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchControllerTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/viewmodel/ReminderListViewModelTest.kt
  - app/src/test/java/com/elroi/lemurloop/HebrewResourceParityTest.kt
  - AGENTS.md
  - docs/agents/ARCHITECTURE.md
---

# Stage 1 pass — list-chrome consistency plan review

## Recommendation

**Adopt with amendments.** The plan is unusually well grounded: every load-bearing claim I
checked against the baseline is true, and the mechanisms it leans on (timer undo window,
stopwatch reseed, reminder arming, alarm same-id re-insert) all exist as described. But it
has one high-severity omission that its own test list would not catch — the unified alarm
save built "the way the floating action button (FAB) does today" silently drops the
per-alarm `aiPersona` override, which only the bottom button saves today — plus three
medium/low specification gaps (a broken screen reference in the back-arrow bullet, missing
files and missing seed identity in the stopwatch undo, and unowned timer wiring) that an
executor following the plan literally will either get wrong or have to invent. All are
fixable with concrete replacement rules below; none touches a founder lock.

## What I verified the plan got right

Checked against the baseline commit; each item marked `[verified]` means I read the cited
code myself.

- **Alarm list already implements the target list-delete chrome.** Both-direction
  `SwipeToDismissBox` with error-colored background, delete icon, snackbar with Undo, and
  `viewModel.addAlarm(alarm)` on action, for both the active and inactive sections
  ([AlarmListScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmListScreen.kt),
  dismiss blocks ~lines 201–226 and 281–306). `AlarmViewModel.addAlarm` re-inserts via
  Room `OnConflictStrategy.REPLACE` with the same `Alarm` (String id preserved) and
  reschedules when enabled; `deleteAlarm` cancels the scheduler first
  ([AlarmViewModel.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/viewmodel/AlarmViewModel.kt)
  lines 75–117; [AlarmDao.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/local/dao/AlarmDao.kt)
  lines 20–24). `[verified]` So "one shared chrome" is mostly extraction of the alarm
  pattern, and the founder lock "Undo restores the same id and re-arms" is already true
  for alarms.
- **The alarm long-press confirm dialog exists today** (`alarmToDelete` AlertDialog,
  AlarmListScreen lines 76–100, wired via `onLongClick`) and is what "goes away."
  `[verified]`
- **The speed dial has exactly the three rows the plan describes** (Reminder, Quick Alarm,
  Alarm) and the `onNavigateToReminder` nav-graph block navigates to the Reminders tab
  ([AlarmsAddSpeedDial.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmsAddSpeedDial.kt)
  lines 31–51; [LemurLoopNavGraph.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt)
  lines 76–82). `[verified]`
- **Timer undo is as claimed.** `TimerListController.delete` snapshots the timer and arms
  a 5-second `UNDO_WINDOW_MILLIS`; `undo()` re-upserts the same id and reschedules via
  `TimerSchedulePlan.armRestored`; `clearUndo()` exists; `TimerListControllerTest` has the
  `UndoExpired` case and a `clearUndo` case. The inline Undo affordance is a `TextButton`
  gated on `state.undoVisible` (TimerScreen lines 101–105). `[verified]`
- **Stopwatch reseed is as claimed, and laps ride the same row.**
  `StopwatchSessionDao.deleteAndReseedIfLast` deletes and inserts an idle seed when the
  table empties (lines 45–51); laps are serialized in `lapsText` on the same entity, so a
  session snapshot captures laps with no second table to restore. `[verified]`
- **Reminder delete/arming is as claimed.** `ReminderListViewModel.delete` does
  `scheduler.cancel(id)` then `repository.delete(id)` (lines 59–64), matching the existing
  test `delete_cancelsScheduleThenRemovesRow`. `ReminderArming.saveAndArm` upserts
  (REPLACE, id preserved) and schedules when enabled; the list is ordered by
  `createdAtEpochMillis` descending, which a snapshot restore preserves. The
  "Delete this reminder?" copy exists as `reminder_delete_confirm`. `[verified]`
- **Reminder list already has its own FAB** (ReminderListScreen lines 104–113) and the
  overflow-menu delete with confirm dialog that "goes away" (lines 66–86, 193–212).
  `[verified]`
- **All string claims.** `alarm_list_title` = "LemurLoop" (current bar) vs
  `home_tab_alarms` = "Alarms" / "שעון"; `timer_empty` = "No timers" / "אין טיימרים";
  Hebrew `alarm_list_empty` = "אין עדיין שעונים" (the "עדיין" pattern the plan references
  is real); `btn_back` exists in all three locales; `values-he` and `values-iw` are
  byte-identical and `HebrewResourceParityTest` enforces it; the timer limit banner's
  close control is already `btn_cancel` (TimerScreen line 97). `[verified]`
- **Editor delete gaps are as claimed.** Alarm editor trash deletes immediately with no
  dialog (AlarmDetailScreen lines 442–449); StopwatchDetailScreen Delete deletes and backs
  out with no dialog (lines 110–113, 186–188); ReminderEditorScreen has no trash action at
  all (top bar is back + Save only). `[verified]`
- **"New Alarm" / "Edit Alarm" are hardcoded English** in the AlarmDetailScreen title
  (line 428). `[verified]`
- **Stopwatch bar is a plain `TopAppBar`** titled `home_tab_stopwatch`, not centered;
  its add is an app-bar plus calling `viewModel::create`, which inserts an idle row.
  `[verified]`
- **The 20-timer cap** is `TimerLimits.MAX_TIMERS = 20`, enforced inside
  `TimerCreation.tryCreate`, `duplicate`, and `undo` — not at keypad open; today the
  keypad always opens and the limit banner appears only after a refused `start`.
  `[verified]`
- **Docs lines the plan promises to update exist:** AGENTS.md line 47 ("**Reminders** —
  Alarms FAB → list and editor…") and
  [ARCHITECTURE.md](../../../../docs/agents/ARCHITECTURE.md) line 49 ("Entry is the
  Alarms add speed dial (**Reminder**), not a More tab."). `[verified]`
- **`deletesWhenSwipingTowardEnd` is already dead code at baseline.** It lives in
  `TimerLayoutRules.kt` with a test, and nothing calls it — TimerScreen hardcodes
  `enableDismissFromStartToEnd = true`. The plan's "leave unused … alone" is consistent
  with reality (it stays dead; it does not *become* dead). `[verified]`

## Findings (ordered by severity)

### F1 — High: the unified alarm save drops `aiPersona` (and the plan's own test would pass)

The plan locks: "One top-bar **Save** builds the alarm the way the FAB does today
(`label.takeIf { it.isNotBlank() }`, and the vibration, math, and snooze fields the bottom
button currently drops)." I diffed the two save paths field by field
([AlarmDetailScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmDetailScreen.kt)
FAB copy lines 461–500 vs bottom-button copy lines 1203–1267).

The asymmetry runs **both directions**:

- The button drops, and the FAB has: `label.takeIf { it.isNotBlank() }`,
  `mathProblemCount`, `mathGraduallyIncreaseDifficulty`, `smileFallbackMethod`,
  `isSnoozeEnabled`, `vibrationPattern`, `vibrationCrescendoStartGapSeconds`, the
  conditional `mathDifficulty = if (smileToDismiss && smileFallbackMethod == "NONE") 0 else …`,
  and `isEnabled = true`. (This direction is what the plan names. `[verified]`)
- The FAB drops, and the button has: **`aiPersona`** (button lines 1224 and 1255; absent
  from the FAB list). `aiPersona` is a real, user-editable per-alarm override
  ([Alarm.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/model/Alarm.kt)
  line 53; editor state at AlarmDetailScreen line 110, picker at line 1127). `[verified]`
- They also differ on `userName` gating (FAB: `if (buddyEnabled) buddyUserName else null`;
  button: unconditional `buddyUserName.ifBlank { null }`) and on `isEnabled` (FAB forces
  true; the button preserves the stored flag). `[verified]`

Concrete failure: user opens an existing alarm, changes the AI persona to Comedian, taps
the new top-bar Save → the saved alarm keeps the old persona, because the builder copied
the FAB's field set. For a new alarm, the persona picked in the editor is never persisted
at all. The plan's proposed builder test ("a blank label becomes null and that vibration,
math, and snooze fields survive") passes either way, so the regression ships green.

**Amendment (replacement rule):** the locked choice must read "builds the **union** of
both paths' field sets," and the builder test must enumerate every field — add "aiPersona
survives" (and decide and assert the two semantics the paths disagree on: save forces
`isEnabled = true`, matching the FAB, or preserves the stored flag; `userName` is
buddy-gated or not). This is also the moment to delete the existing opposite-direction
bug (editing persona + tapping the check FAB today silently discards the edit), which the
plan currently re-enshrines as the reference behavior.

### F2 — Medium: the back-arrow bullet names screens that have no back arrows; the real offenders are unlisted

The plan says: "Back-arrow descriptions in the timer, stopwatch, and quick-alarm screens
listed above." The timer and stopwatch screens listed in the Implementation section are
`TimerScreen.kt` and `StopwatchScreen.kt` — both are root tabs with **no navigation icon
at all** `[verified]`. The founder lock ("Back arrows on these four features use
`btn_back`") can therefore ship unmet while the plan is followed to the letter.

Complete enumeration of back arrows (navigationIcon) currently described as `btn_cancel`
`[verified]`:

- [TimerKeypadScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerKeypadScreen.kt) line 76
- [TimerFocusScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerFocusScreen.kt) line 70
- [TimerSettingsScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerSettingsScreen.kt) line 69
- [StopwatchDetailScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchDetailScreen.kt) line 88 (the only one the plan lists)
- [StopwatchSettingsScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchSettingsScreen.kt) line 44
- [QuickAlarmSettingsScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/QuickAlarmSettingsScreen.kt) line 149

Already correct: AlarmDetailScreen (line 430), ReminderListScreen (line 98),
ReminderEditorScreen (line 136). `[verified]`

**Amendment:** replace the vague bullet with the six-file list above (or whichever subset
the human confirms in open question Q2), and state explicitly that the timer limit
banner's close icon is the only `btn_cancel` that stays.

### F3 — Medium: stopwatch undo cannot identify "the auto-seed" as specified, and three needed files are missing from the plan

The plan's mechanism is "a plain `delete` after the original row is back so the reseed
cannot fire mid-undo," removing "the auto-seed only while the seed is still an untouched
idle row." Three concrete gaps:

1. **No plain delete exists at the layer the plan edits.** `StopwatchController` calls
   `repository.deleteAndReseedIfLast(id)`; the domain interface
   [StopwatchRepository.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/repository/StopwatchRepository.kt)
   exposes nothing else. Only the DAO has `delete(id)`
   ([StopwatchSessionDao.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/local/dao/StopwatchSessionDao.kt)
   line 32). `[verified]` The plan's file list names only `StopwatchController.kt`; the
   repository interface and `StopwatchRepositoryImpl.kt` must change too.
2. **The seed's identity is discarded today.** `deleteAndReseedIfLast` returns `Unit` and
   throws away the inserted seed id. Concrete failure without capturing it: user deletes
   the only row (seed S appears), taps the new FAB add (idle row R appears), then taps
   Undo → two untouched idle rows exist and "remove the untouched idle seed" cannot tell S
   from R; removing R destroys a row the user created. `[verified — the ambiguity is in
   the code as written]`
3. **`shade.sync` is absent from the undo description.** Every other controller mutation
   ends with `shade.sync(repository.getAll())`. Concrete failure: delete a *running*
   stopwatch (shade notification removed by delete's sync), tap Undo → the session runs
   again but the shade notification is never reposted until the next unrelated mutation.
   `[verified — sync call sites read; undo is new code the plan describes without it]`

Also: `StopwatchViewModel` has no `undo`/`clearUndo` passthroughs today (methods are
play/pause/lap/reset/create/delete/setLabel). `[verified]`

**Amendment:** specify (a) the repository delete returns the reseed id
(`suspend fun deleteAndReseedIfLast(id: Long): Long?` or a new method) and the controller
stores `(snapshot, seedId?)` in its undo slot; (b) add plain `delete(id)` to the domain
repository; (c) pin the "untouched idle" predicate: `label == null && phase == Idle &&
accumulatedMillis == 0L && laps empty`; (d) undo = `upsert(snapshot)` → if `seedId` row
still matches the predicate, plain-delete it → `shade.sync(getAll())`; (e) add ViewModel
passthroughs. (The DAO `upsert` requires `id > 0`, which the snapshot satisfies.
`[verified]`)

### F4 — Low: two timer wiring pieces have no owner in the plan

- **"Snackbar dismiss calls `clearUndo()`"** is stated in the locked choices as if it
  exists. At baseline TimerScreen has no snackbar at all, and `clearUndo()` is called only
  from `TimerViewModel.onCleared()`; `TimerViewModel` exposes no `clearUndo()` passthrough.
  `[verified]` The mechanism exists in the controller, so this is a small addition — but
  the plan should name it.
- **"The FAB does not open another keypad" at the 20-timer cap** needs a gate that does
  not exist: today the cap is enforced only inside controller commands, and the
  `limitReached` banner flag is a private `MutableStateFlow` set exclusively inside
  `TimerViewModel.run {}` from a command result. `[verified]` The Implementation bullet
  for TimerScreen ("FAB, both-direction swipe, snackbar instead of the Undo text button")
  never mentions the cap. **Amendment:** state where the gate lives — e.g. the screen
  checks `state.timers.size >= TimerLimits.MAX_TIMERS` and calls a new
  `viewModel.showLimitMessage()` instead of navigating — and add a test if the logic sits
  below the screen.

### F5 — Low: the shared swipe composable is promised in persona notes but absent from the Implementation steps

The maintainer persona note says "one swipe chrome composable under `ui/components` so the
four lists cannot drift" — but no Implementation bullet creates it; the four screen
bullets each say "swipe" and would be implemented as four copies. The drift the note
warns about is already visible: the alarm pattern wraps rows in `AnimatedVisibility` and
deletes after a 300 ms delay, while the timer deletes immediately inside
`confirmValueChange` with a transparent background and no error color. `[verified]`
`ui/components` exists (four files). `[verified]` **Amendment:** add an explicit first
screen-phase step that creates the shared composable (direction flags, error background,
icon, snackbar host + Undo/dismiss callbacks) and make each screen bullet consume it;
undo state stays in the feature controllers per the persona note.

### F6 — Low: reminder editor trash has no specified delete path

`ReminderEditorViewModel` has `repository` and `arming` but **no `ReminderScheduler`
dependency and no delete method**. `[verified]` If the implementer deletes the row without
`scheduler.cancel(id)`, a scheduled reminder notification can still fire for a deleted row
(the list path cancels first; the editor should mirror it). The plan names only
`ReminderEditorScreen.kt`. **Amendment:** editor trash → confirm dialog (existing
`reminder_delete` / `reminder_delete_confirm` copy) → `scheduler.cancel(id)` +
`repository.delete(id)` → `onBack()`, with the scheduler dependency added to the editor
ViewModel.

### F7 — Low (pre-existing, cemented by the plan): alarm Undo fires buddy lifecycle events

Undo of a buddy-enabled alarm goes through `addAlarm`, which calls
`buddyLifecycleNotifier.onAlarmSaved(previous = null, alarm)` — i.e., undo notifies the
buddy as if a brand-new alarm was set. `[verified]` This is already true of today's swipe
undo; the plan makes `addAlarm` the canonical restore path without naming the side effect.
Worth a conscious keep-or-suppress decision (Q4), not a blocker.

## Risks and unknowns (including risks to this recommendation)

- **Literal-execution assumption.** My severity ratings assume the executor follows the
  plan's text. A careful implementer diffs the two save paths and notices `aiPersona`
  (F1), greps `btn_cancel` and fixes all six (F2). The amendments exist so the plan does
  not depend on that diligence. If the human believes the executor will do this anyway,
  F1/F2 downgrade to wording nits — but the plan's own test list would still pass with the
  regressions present, which is why I keep F1 at high.
- **Snackbar duration vs the 5-second windows.** The alarm snackbar uses
  `SnackbarDuration.Short`; Material's Short is roughly 4 seconds `[unverified exact
  milliseconds]`, shorter than the 5-second controller windows the plan gives stopwatch
  and reminder. Since the only undo affordance is the snackbar action, an earlier-hiding
  snackbar is safe; "dismiss calls `clearUndo()`" covers the residual gap. No defect, but
  the plan never states a duration — worth one line for consistency (Q5).
- **Chained deletes inside one undo window.** All four undo designs are single-slot
  (timer's `pendingUndo` is one slot `[verified]`; the plan mirrors it). Delete two rows
  quickly and only the second is undoable. Consistent across features, but unstated; for
  stopwatch, deleting the auto-seed itself within the window overwrites the original
  snapshot. Low severity, acceptable, should be named.
- **No instrumented UI suite.** The plan correctly leans on controller tests plus a device
  walk for FAB-vs-bottom-bar clearance and both-direction RTL swipe `[verified — repo docs
  confirm no androidTest suite]`. Risk: the four-lists chrome is exactly the kind of thing
  that regresses visually later; the shared composable (F5) is the only durable guard.
- **`alarms_fab_reminder` becomes an unused string** when the dial row goes away. Harmless;
  the plan doesn't mention it. `[verified the string exists]`

## What would need to be true for me to be wrong

- **On F1:** `aiPersona` is deprecated or removed elsewhere (no evidence — it has a live
  picker in the editor and a field in `Alarm`), or "the way the FAB does today" is meant
  as "the union, fixing the FAB's omissions" — which contradicts the lock's explicit
  parenthetical that enumerates only what the *button* drops.
- **On F2:** "these four features" in the founder lock means only the list and
  editor/detail screens reachable from the tabs, excluding settings subscreens — but
  TimerKeypadScreen (timer creation, where the FAB lands) and TimerFocusScreen (timer
  detail) are squarely the timer feature, so the lock still fails if only the plan's
  listed screens are touched.
- **On F3:** the controller could capture the seed id by diffing `getAll()` before/after
  the delete instead of a repository change — possible, but then the plan should say so,
  and the "untouched idle" predicate still needs pinning.
- **Overall:** if the human intends the plan to be executed with judgment rather than
  literally, most amendments shrink to clarifications. The convergence value of the plan
  (its claims match the code) is high either way.

## Open questions for the human

1. **Unified alarm save semantics (changes the builder and its test):** confirm the
   union field set including `aiPersona`; and on the two disagreements — does Save force
   `isEnabled = true` (FAB behavior) or preserve the stored flag (button behavior), and is
   `userName` gated on `buddyEnabled` (FAB) or not (button)?
2. **Back-arrow lock scope:** all six screens (including the timer, stopwatch, and
   quick-alarm *settings* screens), or only list/editor/detail/creation screens? Changes
   the file count, not the design.
3. **Stopwatch "untouched seed" edge:** a seed the user started and then reset returns to
   `Idle` with zero elapsed and no laps, so it matches the untouched predicate and Undo
   would remove it. Acceptable (no data loss), or should interaction of any kind preserve
   the seed?
4. **Alarm undo + buddy:** keep today's behavior where Undo re-notifies the buddy
   lifecycle (treats the restore as a new save), or suppress buddy events on undo
   restores?
5. **Snackbar duration:** `Short` for all four lists (matches the alarm list today), or
   `Long` to bracket the 5-second controller undo windows?
