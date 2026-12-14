---
agent: cursor-claude
model: claude-sonnet-5-5-high
stage: 1
task_id: list-chrome-consistency
date: 2026-12-13
baseline_commit: 4261d71788006313b812a4d60d8a447a46e59acd
independence: confirmed
inputs_consulted:
  - tmp/.multi-agent-convergence-protocol.md
  - "Embedded ARTIFACT PLAN and founder locks (from the task text in the prompt)"
  - "Directory names only (no file contents) from `ls docs/product/research` and `ls tmp`, run to check the output folder existed"
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerListController.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerLayoutRules.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchController.kt
  - app/src/main/java/com/elroi/lemurloop/domain/repository/StopwatchRepository.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/dao/StopwatchSessionDao.kt
  - app/src/main/java/com/elroi/lemurloop/domain/reminder/ReminderArming.kt
  - app/src/main/java/com/elroi/lemurloop/domain/buddy/AlarmBuddyLifecycleNotifier.kt
  - app/src/main/java/com/elroi/lemurloop/domain/model/Alarm.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/ReminderListViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/ReminderEditorViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/TimerViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/StopwatchViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/AlarmViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmListScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmsAddSpeedDial.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmDetailScreen.kt (lines 77-215, 415-510, 1170-1280, grep for aiPersona / alarmId)
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerKeypadScreen.kt (lines 1-110)
  - app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchDetailScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/reminder/ReminderListScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/reminder/ReminderEditorScreen.kt (lines 1-260)
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/HomeTab.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/Screen.kt (grep)
  - app/src/main/java/com/elroi/lemurloop/ui/MainScreen.kt
  - app/src/main/java/com/elroi/lemurloop/service/AlarmService.kt (lines 310-330)
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchControllerTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/timer/TimerListControllerTest.kt (lines 1-125)
  - app/src/test/java/com/elroi/lemurloop/ui/viewmodel/ReminderListViewModelTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/navigation/HomeTabsTest.kt
  - app/src/main/res/values/strings.xml, values-iw/strings.xml, values-he/strings.xml (grep only)
  - gradle/libs.versions.toml (grep only)
  - AGENTS.md, docs/agents/ARCHITECTURE.md (grep only), known_bugs.md (grep only), docs/agents/OPEN-THREADS.md (grep only)
---

# Stage 1 pass: list-chrome-consistency (cursor-claude)

No other agent's output was opened. All repository facts below were read at the baseline commit; `[verified]` means I read the cited lines, `[unverified]` means I am inferring from library behaviour or have not run it.

## Recommendation

**Adopt with amendments.** The plan correctly maps the founder's three locks onto the code and most of its "already exists" claims check out. It does not yet deliver the locks as written, in four places that would ship as defects:

1. **Undo is wrong or dead when two items are deleted in quick succession.** The plan keeps undo state "in the feature controller", and the only existing controller (timer) has a single undo slot and an unconditional `clearUndo()`. Two swipes inside the snackbar lifetime restore the wrong timer or silently do nothing (F1).
2. **"One Save, built the way the check FAB does" silently drops the AI persona.** The check FAB is not a superset of the bottom button. It omits `aiPersona`, which the bottom button saves (F2).
3. **The timer cap behaviour the founder locked is not existing behaviour.** Today the add button always opens the keypad; the limit banner only appears after the keypad returns. The plan lists no code or test for gating the FAB (F3).
4. **The Reminder editor trash and the stopwatch undo each need files the plan does not list** (`ReminderEditorViewModel`, `StopwatchRepository` and three test fakes), and the stopwatch mechanism as written adds an interface method it does not need (F4, F5).

None of these reopen a founder lock. Each is a mechanism or completeness fix inside the locks. The amendments are concrete replacement rules under each finding.

## Reasoning: claims in the plan checked against the baseline

| Plan claim | Verdict | Evidence |
|---|---|---|
| Alarm swipe already works from either side and Undo re-inserts the same `Alarm` | Confirmed | `AlarmListScreen.kt` 202-222: `StartToEnd` or `EndToStart`, then `showSnackbar(... actionLabel ...)`, then `viewModel.addAlarm(alarm)` on `ActionPerformed`. The undo closure captures its own `alarm`. |
| Timer swipes one way only; Timer has an inline Undo button | Confirmed | `TimerScreen.kt` 161-175: `confirmValueChange` accepts only `StartToEnd`; `enableDismissFromEndToStart = false`. Inline undo `TextButton` at 101-105. |
| Stopwatch and Reminder lists have no swipe today | Confirmed | `StopwatchScreen.kt` and `ReminderListScreen.kt` contain no `SwipeToDismissBox`. Reminder delete is an overflow item with a dialog (66-85, 191-215). |
| Timer already restores and reschedules inside 5 seconds | Confirmed | `TimerListController.kt` 107-143, `UNDO_WINDOW_MILLIS = 5_000L`, `armRestored`. |
| Reminders is already its own tab with its own FAB | Confirmed | `HomeTab.kt` 40-45; `ReminderListScreen.kt` 105-112. The doc sentence "Entry is the Alarms add speed dial ... not a More tab" in `docs/agents/ARCHITECTURE.md` line 49 is stale and correctly targeted for edit. |
| `deletesWhenSwipingTowardEnd` is unused in production | Confirmed | Only `TimerLayoutRulesTest.kt` references it. Leaving it is dead code, not a defect. |
| "Existing limit message stays and the FAB does not open another keypad" at 20 timers | **Not existing behaviour** | See F3. |
| "The check FAB ... builds the alarm" is the right base; bottom button "drops vibration, math, and snooze fields" | **Partly wrong** | See F2. |
| "Undo state stays in the feature controller" is safe | **Wrong for multi-delete** | See F1. |
| Stopwatch undo needs "a plain `delete`" | **Unneeded and costly** | See F5. |
| Stopwatch and Reminder "get the same snapshot window" | Under-specified | No owner or key for the snapshot (F1, F5). |
| "Back arrows ... use `btn_back`" in "screens listed above" | **Dangling reference** | Nothing is listed above. Six arrows use `btn_cancel` today (F7). |

## Verified findings

### F1. Single-slot undo plus queued snackbars restores the wrong item or nothing (high)

**State:** `TimerListController` holds one `pendingUndo` (line 20) and `clearUndo()` nulls it with no id check (29-31). `delete()` overwrites it (113). `TimerViewModel.undo()` calls `controller.undo()` with no id (93). `run{}` discards every result except `LimitReached` (117-122), so `Refused` and `UndoExpired` are silent. `[verified]`

**Sequence in the plan's design:** snackbar dismiss calls `clearUndo()` and the Undo action calls `undo()`.

1. t=0 swipe timer A: `pendingUndo = A`, snackbar A shown.
2. t=2s swipe timer B: `pendingUndo = B`. Snackbar B waits behind snackbar A. (`SnackbarHostState.showSnackbar` serialises calls. `[unverified]` against Material3 1.3 source, but the alarm list's per-item `launch { showSnackbar }` relies on the same behaviour.)
3. Branch 1: user taps Undo on snackbar A. `undo()` restores B, not A. Wrong item.
4. Branch 2: snackbar A times out and its dismiss handler calls `clearUndo()`, which wipes B's snapshot. Snackbar B then shows an Undo that returns `Refused`, swallowed by `run{}`. The tap does nothing.
5. Branch 3: B waits long enough that `now >= undoUntilEpochMillis` (5 s from delete, not from when B's snackbar appears). `undo()` returns `UndoExpired`, swallowed. Material snackbars with an action also extend their timeout when an accessibility service is active, `[unverified]`, so the fixed 5 s window and the snackbar lifetime are two different clocks.

The Alarm list does not have this bug today because each swipe's closure owns its `alarm`. The plan trades that property for a controller slot.

**Amendment (replacement rule):** the snapshot is owned by the closure that shows the snackbar, not by a global slot. Concretely:

- `delete(id)` returns the snapshot (or a token). The screen holds it and passes it to `restore(snapshot)`.
- If a shared slot is kept, `undo(id)` and `clearUndo(id)` act only when the id matches the slot, and `undo` returns a result the screen can show (not swallowed).
- Choose one display rule and write it in the plan (see Open question 1): either "a new delete dismisses the current snackbar, so only the latest delete is undoable" (`currentSnackbarData?.dismiss()`), or "snackbars queue and each carries its own snapshot".
- Drop the controller's 5 s wall-clock as the authority for list Undo. The snackbar's lifetime is the window. Keep `UndoExpired` only if the timer keeps a separate guard, and test it.
- Add the test the plan lacks: delete A, delete B, undo A restores A (and not B); dismiss A does not clear B.

### F2. The check FAB is not the superset the plan assumes; one Save must be built from a field-complete source (high)

`[verified]` in `AlarmDetailScreen.kt`:

- The check FAB `copy(...)` (lines 460-502) never sets `aiPersona`. `aiPersona` appears only at lines 110 (state), 151/161/331/373 (change detection and snapshot), 1104-1127 (the persona picker UI), 1223 and 1256 (the **bottom button**). The persona picker is live UI. After the plan's change, a persona edit lights up Save (via `hasChanges`) and then is not persisted.
- The bottom button omits what the plan lists (vibration pattern and gap, `mathProblemCount`, `mathGraduallyIncreaseDifficulty`, `smileFallbackMethod`, `isSnoozeEnabled`), but those are only the bottom button's gaps.
- Other behavioural differences between the two builders that "build it like the FAB" decides without saying so:
  - `isEnabled`: the FAB forces `isEnabled = true` (line 500). The bottom button never sets it. Editing an **inactive** alarm and pressing Save now re-enables and schedules it. See Open question 2.
  - `label`: the FAB stores `null` for blank. The bottom button stores `""`. `AlarmItem` renders `""` as the word "Alarm" and `null` as no label line (`AlarmListScreen.kt` 444-452). The unified Save changes how blank-label alarms look on the list, even though blank-name words are parked.
  - `userName`, `buddyMessage`: gated on `buddyEnabled` in the FAB; ungated (only `ifBlank { null }`) in the bottom button. `userName` is read only by the buddy flow (`AlarmService.kt` 322, `AccountabilityManager.kt` 135), so this is a quiet data change for users who toggle buddy off, not a ringing bug.
  - `mathDifficulty`: the FAB zeroes it when `smileToDismiss && smileFallbackMethod == "NONE"`. The bottom button does not.
- `docs/agents/ARCHITECTURE.md` lines 25-27 already document that a FAB `copy()` once dropped `isVoiceChallengeEnabled` and that no test guards the builders.

**Amendment:** the new builder takes the existing `AlarmStateSnapshot` (declared near line 1897; it is already the field list the change detector uses and includes `aiPersona`, `vibrationPattern`, `vibrationCrescendoStartGapSeconds`, `isVoiceChallengeEnabled`) as its input, so there is one field list instead of a third. The plan's test should be a **field-parity test**: for every constructor property of `Alarm` except `id` and a short, named exemption list, change that input from its default and assert the output differs from the stored alarm (or, equivalently, compare `Alarm::class` constructor parameter names to the builder's written set). The plan's test as written ("blank label becomes null, vibration/math/snooze survive") would pass while `aiPersona` is still dropped.

### F3. The timer cap behaviour is new work, not "existing" (high)

`[verified]`:

- The add button always navigates: `LemurLoopNavGraph.kt` 126-128 (`onAdd = { navController.navigate(Screen.TimerNew.route) }`).
- The limit banner is driven only by `TimerViewModel.run{}` returning `LimitReached` (119), which comes from `duplicate()`, `undo()`, and `start()` (the keypad). `TimerKeypadScreen.kt` 65-69 calls `viewModel.start(...)` on the parent-scoped ViewModel and immediately `onBack()`, so today at the cap the user types a duration, the keypad closes, and the banner appears on the list.
- `run{}` also resets `limitReached` to `false` after any other command (119), so the banner can vanish on an unrelated action.

So "the FAB does not open another keypad" is a behaviour change that needs a new ViewModel entry point and a test; neither is in the plan's file list or test list. The `TimerScreen` bullet says only "FAB, both-direction swipe, snackbar".

**Amendment:** add `TimerViewModel.onAddRequested(): Boolean` (or a suspend check against `repository.count()`, the same source `TimerCreation` uses) that sets `limitReached` and returns `false` at the cap; the screen navigates only on `true`. Add a JVM test (cap reached: no navigation signal, `limitReached == true`; below cap: navigation). The controller, not the list size in UI state, is the authority, because `state.timers` can lag the repository by a frame.

### F4. Reminder editor trash and Reminder undo need files the plan omits (medium-high)

`[verified]`:

- `ReminderEditorViewModel` has no `delete`, no `ReminderScheduler`, and closes the screen through `savedId` (`ReminderEditorScreen.kt` 98-100). A trash action needs a deletion path that cancels the schedule, removes the row, and signals navigation. The plan lists `ReminderEditorScreen.kt` but not `ReminderEditorViewModel.kt` or its tests.
- The new trash must be hidden for a new (unsaved) reminder (`editingExisting == false`) and while `missing`.
- `ReminderListViewModel.delete(id)` today does not return the row. Undo needs the snapshot taken before deletion (`repository.getById` first). Restoration via `ReminderArming.saveAndArm` recalculates the next occurrence (`ReminderArming.kt` 17-52); if the occurrence has passed (a one-time reminder deleted shortly before it fires) the row comes back `isEnabled = false`. That is probably acceptable, but it is a behaviour the plan's "re-arms the same id" test should state explicitly, and the test should cover it.
- Snapshot ownership and lifetime: the ViewModel is cleared when the tab leaves composition, so Undo disappears with the snackbar. This is fine if stated.

### F5. Stopwatch undo mechanism: right goal, wrong tool (medium)

`[verified]`:

- `StopwatchRepository` (lines 6-14) has no plain delete. Adding one breaks three implementers: `StopwatchRepositoryImpl`, `StopwatchControllerTest.FakeRepo` (line 171), `StopwatchViewModelTest.FakeRepo` (line 186), and the anonymous `StopwatchRepository` in `StopwatchDataWiperTest` (line 25).
- It is also unneeded. Once the original row is back (count is 2), `deleteAndReseedIfLast(seedId)` cannot reseed. The plan's stated reason ("so the reseed cannot fire mid-undo") is satisfied by ordering, not by a new method.
- Restoring the same id must use `upsert`. `FakeRepo.insert` assigns `nextId++` and ignores `session.id` (StopwatchControllerTest lines 182-187), so a test using `insert` would "restore" with a new id and the plan's "same id" lock would be untested.
- `deleteAndReseedIfLast` returns `Unit` (DAO 44-50), so the controller cannot learn the seed id from it. Inside the same `Mutex` block it can read `getAll()` after the delete: if the deleted row was the only row, the single remaining row is the seed. Store that id in the snapshot. "Untouched idle" should mean `phase == Idle`, `label == null`, no laps, `accumulatedMillis == 0`, **and** `id == seedId`; matching "any idle unnamed row" is ambiguous when the user has also added a row with the FAB.
- The snapshot must be invalidated by `forceClear()` (boot) and `clearForWipe()` (privacy wipe) in the same controller (lines 74-83). As the plan stands, Undo after "wipe all data" within the window would resurrect a wiped session, and Undo after boot clear would restore a `Running` row with a pre-boot `runStartedElapsedRealtime` anchor.
- Deleting a `Running` row is a new gesture on this list. Undo restores the same anchor, so elapsed time continues as if never deleted, which is the right outcome; add a test for it. The shade must be synced on both delete and undo (`shade.sync` in both paths).

### F6. Stopwatch detail delete may navigate up twice (medium, `[unverified]` at runtime)

`StopwatchDetailScreen.kt` 68-71 calls `onBack()` from a `LaunchedEffect` whenever `session == null`; the Delete button (110-113) calls `viewModel.delete(...)` then `onBack()`. After the delete, the Room flow emits and the detail screen, still composed during the exit animation, runs its effect and calls `onBack()` again. With the tab stack `[AlarmList, Stopwatch, Detail]` the second `navigateUp()` can leave the user on Alarms, not on the Stopwatch list. I did not run it. The plan adds a confirm dialog in front of this path but does not touch the duplicate navigation. Add one device-walk step: "delete from stopwatch detail lands on the Stopwatch tab", and make exactly one of the two callers navigate.

### F7. String and file inventory is incomplete (medium)

`[verified]` by grep:

- **Strings the plan needs but does not list:** snackbar messages for timer, stopwatch, and reminder delete (only `alarm_list_deleted` exists, formatted for an alarm time); a stopwatch confirm dialog title and message (none exist; the alarm ones are `dialog_delete_alarm_*`); an undo label for non-alarm lists (`timer_undo` exists, `alarm_list_undo` exists; choose one shared key and remove the other); the top-bar Save label (`btn_save` exists and is the obvious choice). New keys must go into `values`, `values-he`, `values-iw`, with the last two identical (`HebrewResourceParityTest`).
- **Strings that become unused:** `alarms_fab_reminder`, `content_desc_save_alarm`, `alarm_detail_btn_save_alarm`, `timer_undo` (if replaced), and possibly `timer_delete` / `stopwatch_delete` usage depending on the swipe icon description. Decide delete-or-keep so lint does not flag them.
- **The back-arrow sweep has no file list.** The six `btn_cancel` back arrows are: `TimerSettingsScreen.kt` 69, `TimerKeypadScreen.kt` 76, `TimerFocusScreen.kt` 70, `StopwatchSettingsScreen.kt` 44, `StopwatchDetailScreen.kt` 88, `QuickAlarmSettingsScreen.kt` 149. `AlarmCreationWizard.kt` 270 has `contentDescription = null` on its back arrow, which is outside the plan but is the same class of miss for the Alarms feature; call it in or out explicitly.
- **`AlarmListScreen.onNavigateToReminder`** is a required parameter (line 63) as well as the nav block; the parameter must be deleted, not defaulted to `{}` (AGENTS.md rule on nav lambdas).
- **`AlarmItem.onLongClick`** (line 415) goes away with the long-press confirm; `combinedClickable` becomes `clickable`.
- **Timer empty copy:** Hebrew reminders use "אין ... עדיין" (value order differs between `reminder_list_empty` and `alarm_list_empty`), so the plan's "matching the 'עדיין' pattern" is ambiguous. Name the exact Hebrew string for `timer_empty`.

### F8. A FAB in the shared slot overlaps the last row's trailing control; the device-walk step tests the wrong thing (medium)

`[verified]` list bottom padding: Alarms `PaddingValues(16.dp)`, Timer and Reminder `PaddingValues(vertical = 8.dp)`, Stopwatch the same. The trailing controls sit at the row end: the alarm `Switch` (`AlarmListScreen.kt` 474), the reminder switch and overflow (`ReminderListScreen.kt` 190-212), the timer overflow menu (`TimerScreen.kt` 210-213). A standard FAB (56 dp plus margins) sits on the bottom end of the content area, so the last row's trailing control can sit permanently under the FAB because a `LazyColumn` cannot scroll past its last item. This overlap is `[unverified]` on a device, but the paddings are `[verified]`. The plan's device-walk step is "FABs clear the bottom bar", which the nested `Scaffold` handles; the real check is "the FAB does not cover the last row's switch or menu".

**Amendment:** the shared list chrome owns one bottom content-padding constant (about 88 dp, FAB height plus both margins) applied to all four lists. This is not the parked "card padding" item; it is clearance for the lock the founder just made.

### F9. Swipe-only delete removes every non-gesture path on two lists (medium; mechanism, not a lock reopen)

After the plan: Alarm loses long-press delete (still has the editor trash). Reminder loses the overflow delete (gains an editor trash). **Timer has no editor delete** (`TimerFocusScreen.kt` contains no delete, `[verified]` by grep) and never had a non-swipe delete, so its only deletion path is a horizontal gesture. Stopwatch gains a list swipe plus the confirm-guarded detail button. `SwipeToDismissBox` in Compose BOM 2024.10.01 (Material3 1.3, `gradle/libs.versions.toml` line 10) exposes no delete action to TalkBack by default `[unverified]`. The plan's own persona note wants one shared swipe chrome composable under `ui/components`; that is the single place to add `semantics { customActions = ... }` with a delete action that goes through the same snackbar/undo path. Without it the repo's "all interactive elements must have clear labels" rule is not met for timer rows.

### F10. Alarm Undo re-sends the buddy "alarm set" message (low-medium, pre-existing, now locked in as the contract)

`AlarmViewModel.addAlarm` (75-84) reads `previous = repository.getAlarmById(alarm.id)`, which is `null` after deletion, then calls `buddyLifecycleNotifier.onAlarmSaved(previous, alarm)`. With `previous == null`, `AlarmBuddyLifecycleNotifier.onAlarmSaved` (21-31) sends `sendAlarmLifecycleSetMessage` when `notifyBuddyOnSet && isEnabled` and the buddy is confirmed. `deleteAlarm` (112-117) sends nothing. So delete then Undo messages a real person "alarm set" for an alarm they never heard was removed. The plan's "Alarm already re-inserts the same `Alarm` via `addAlarm`" treats this path as correct. **Amendment:** add a `restoreAlarm(alarm)` that inserts and schedules without calling the notifier, and a test that restore does not notify.

### F11. "Is this a new alarm" is tested three different ways on the screen that gains a delete dialog (low-medium, partly `[unverified]`)

`AlarmDetailScreen.kt`: title uses `alarmId.isNullOrBlank()` (427), trash uses `alarmId != null` (442), FAB visibility uses `alarmId == null` (455). The nav graph creates the detail route with an empty id for new alarms (`createRoute(alarmId ?: "")`, lines 65 and 238), and the screen's own title check suggests the route yields `""`, not `null` (`[unverified]`: I did not run the navigation parse). If so, the New Alarm editor already shows a trash icon whose action finds `currentAlarm == null`. With the plan's new confirm dialog, that becomes a confirm dialog for deleting nothing. **Amendment:** one `isNew = alarmId.isNullOrBlank()` drives title, trash visibility, and Save visibility; define Save visibility (always visible on a new alarm; visible or enabled only when `hasChanges` on an existing one, matching the FAB's current rule), because the plan says "one top-bar Save" but not when it shows.

## Risks and unknowns

- **The shared swipe composable is under-specified.** Alarms uses a per-row `isVisible` flag plus a 300 ms `delay` before deleting (`AlarmListScreen.kt` 193-204); Timer deletes at once. The plan says one composable "so the four lists cannot drift" but gives no API. If the animation or the confirm-then-delete ordering is left to each list, the four lists drift again on the first change. State the signature (swipe-both-ways, background, icon, `onDelete`, optional accessibility action, bottom padding constant) in the plan.
- **Tab switch cancels the snackbar.** Each list's `rememberCoroutineScope` is tied to the composition; leaving a tab cancels `showSnackbar` with a `CancellationException`. A dismiss handler written as a plain `after-showSnackbar` statement will not run on cancellation, which is the right behaviour for "stays deleted", but if `clearUndo()` is placed there it will be skipped and a stale snapshot stays in a singleton until expiry. Use `try/finally` or id-guarded expiry (F1).
- **FAB add is not idempotent for stopwatch.** Stopwatch `create()` has no cap in the controller; a held FAB can add many rows. Not in scope, but the FAB removes the app-bar plus's accidental-tap distance.
- **Persona review lens (maintainer, QA):** the plan's tests land before screens, but nothing in it tests a Composable. The AGENTS.md note that "a unit test cannot prove a composable is wired" applies to swipe direction, FAB placement, and the Reminder dial removal. The device walk is the only proof; it should list the failure-specific checks above (F6, F8, two-quick-deletes) rather than a general pass.
- **Sequence risk:** do not land the string and back-label sweep in the same pull request as the delete and Save changes; a Hebrew parity failure would block a behaviour fix. (A sequencing suggestion, not a finding.)

## What would need to be true for me to be wrong

- If the founder wants "only the latest delete is undoable" **and** the screens dismiss the previous snackbar on every new delete, F1's first two branches disappear, though the unconditional `clearUndo()` and the swallowed `UndoExpired` still need the id guard. That narrows F1 from high to medium, not to zero.
- If persona is meant to be edited elsewhere now, F2's `aiPersona` claim weakens. The picker is still live at `AlarmDetailScreen.kt` 1104-1127 and the model field is used by on-device TTS persona resolution (ARCHITECTURE.md line 120), so I think this is unlikely.
- If the founder accepts "FAB opens the keypad at the cap and the banner appears after", F3 vanishes, but that contradicts the written lock ("the FAB does not open another keypad").
- F6 (double back) and F11 (`""` route argument) are runtime-dependent and could be false; they cost one device-walk step each to settle.
- F8 depends on actual FAB geometry on a device; if the last row's trailing control clears the FAB on a typical screen height, the 88 dp constant is cosmetic.

## Open questions for the human

1. **Multi-delete policy.** When a second item is swiped while the first snackbar is showing, should the first snackbar be dismissed (only the newest delete is undoable, earlier deletes become permanent), or should each delete keep its own queued Undo? The alarm list queues today. This decides whether the controller keeps one slot or whether every list carries per-delete snapshots.
2. **Editing an inactive alarm and pressing Save.** The check FAB re-enables the alarm (`isEnabled = true`), the bottom button leaves it as it was. Which should the one Save do for an existing alarm? New alarms are enabled either way.
3. **Blank-label alarms.** The unified Save stores `null` instead of `""`, so a blank-label alarm shows no label line rather than the word "Alarm". Is that acceptable given blank-name words are parked, or should the list render `null` as the word too?
4. **Timer has no non-gesture delete.** Is adding an accessibility custom action on the shared swipe composable enough, or should the timer focus screen get a trash action (editor delete with a confirm) so all four features have the same two paths?
