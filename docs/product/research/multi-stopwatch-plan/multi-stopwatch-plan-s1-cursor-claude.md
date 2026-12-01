---
agent: cursor-claude
model: claude-sonnet-5-5-high
stage: 1
task_id: multi-stopwatch-plan
date: 2026-12-01
baseline_commit: 20ee94b7d5f1afc7d9725365e8e9d61fbb4833a1
independence: confirmed
inputs_consulted:
  - tmp/.multi-agent-convergence-protocol.md
  - ARTIFACT PLAN (embedded in the task prompt; not a repo file)
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchController.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchModels.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchTransitions.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchSessionShade.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchIntents.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchNotification.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchLayoutRules.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchFormatter.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchBootClearCoordinator.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchBootClearGate.kt
  - app/src/main/java/com/elroi/lemurloop/domain/repository/StopwatchRepository.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/entity/StopwatchSessionEntity.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/dao/StopwatchSessionDao.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/AppDatabase.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchDataWiper.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/AppDataRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/stopwatch/AndroidStopwatchSessionShade.kt
  - app/src/main/java/com/elroi/lemurloop/data/stopwatch/StopwatchNotificationHelper.kt
  - app/src/main/java/com/elroi/lemurloop/service/StopwatchSessionService.kt
  - app/src/main/java/com/elroi/lemurloop/receiver/StopwatchActionReceiver.kt
  - app/src/main/java/com/elroi/lemurloop/receiver/BootReceiver.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/StopwatchViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/MainScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/Screen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/HomeTab.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt (lines 100-145)
  - app/src/main/java/com/elroi/lemurloop/di/AppModule.kt (migrations + stopwatch providers)
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/SettingsViewModel.kt (wipeAllData only)
  - app/src/main/AndroidManifest.xml (stopwatch lines)
  - app/src/main/res/values/strings.xml (stopwatch_* lines)
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchControllerTest.kt
  - app/build.gradle.kts and gradle/libs.versions.toml (grep for Room/test deps)
  - docs/agents/ARCHITECTURE.md (Database + Stopwatch sections)
  - AGENTS.md and the always-applied workspace rules (loaded into context)
---

# Review of the multi-stopwatch list implementation plan

## Recommendation

**Adopt with amendments.** The architecture (multi-row Room table, id-scoped controller behind one Mutex, one shared shade at notification id 223, a pure shade policy) is the right shape and I would not change it. The plan does not yet deliver its own locks safely, for five reasons that I verified in the baseline code:

1. The claim "pure per-session `StopwatchTransitions` unchanged" is false once `StopwatchSession` gains `id`/`label`/`sortOrder`. Reset and Start-from-Idle would silently drop the label, or insert a duplicate row (F1).
2. `StopwatchSessionService` builds the foreground notification itself from the singleton `repository.get()`. The plan has no task for it, so the shade policy can be bypassed (F2).
3. The "summary lines" for a status-only shade would show frozen elapsed times for Running rows. Nothing ticks the notification (F3).
4. The migration is the highest-blast-radius step, and the repo has no way to test SQL on the JVM. The plan's "migration unit or mapping test" cannot prove it (F4).
5. The "always at least one row" invariant has no owner on the wipe path and the read paths (F5).

The PR split also does not compile as written (F8). Every other finding is medium or low and listed below with replacement rules.

## Verified findings

Marks: `[verified]` = I opened the file and read the cited lines or ran the cited search. `[unverified]` = inferred, not checked.

### F1 (High): Transitions are not identity-preserving, so the "unchanged" claim is false

Evidence `[verified]`:
- `StopwatchTransitions.play` from `Idle` constructs a fresh `StopwatchSession(phase=Running, accumulatedMillis=0, ..., laps=emptyList())`. It does not `copy`.
- `StopwatchTransitions.reset` returns `StopwatchEdit.Applied(StopwatchSession.idle())`.
- `forceClear` returns `StopwatchSession.idle()`, and `reconcile` delegates to it.
- `StopwatchSessionEntity.toDomain()` returns `StopwatchSession.idle()` on an unparseable phase.
- `StopwatchSession.idle()` is a no-arg factory. `StopwatchControllerTest` asserts `assertEquals(StopwatchSession.idle(), rig.repo.session)` after reset and after `forceClear`.

Failure: the row "Laundry" (id 7) is Paused. The user taps Reset. The transition returns `idle()`, which has default identity (id 0, label null). With `@PrimaryKey(autoGenerate=true)` plus the existing `OnConflictStrategy.REPLACE` insert, id 0 means "insert a new row". The result is either a lost label or a new unlabeled card next to the old Paused one, depending on how the mapper copies the id. Start-from-Idle has the same hole: a named, idle card loses its name the moment the user starts it. The plan's QA tests (two ids Running, delete-last reseeds, setLabel blank to null) do not cover this, because none of them exercise reset or play-from-idle on a labeled row.

Replacement rule: keep `StopwatchSession` and `StopwatchTransitions` literally unchanged. This makes the plan's "unchanged" statement true and leaves the V1 transition tests and `StopwatchControllerTest` assertions valid. Add a wrapper, for example `StopwatchEntry(id: Long, label: String?, sortOrder: Int, session: StopwatchSession)`. The repository and controller deal in entries and apply `entry.copy(session = result.session)`. The entity maps to and from the wrapper. Add tests: reset keeps id and label; play-from-idle keeps id and label; `forceClear` keeps label (see F7).

### F2 (High): The foreground service reads the singleton and builds the notification itself; the plan never touches it

Evidence `[verified]`:
- `StopwatchSessionService.onStartCommand` runs `runBlocking { repository.get() }`, stops itself if the phase is not Running, and otherwise calls `StopwatchNotificationHelper.build(this, session, now)` and `startForeground(223, ...)`.
- `AndroidStopwatchSessionShade.sync` for Running only calls `StopwatchSessionService.start(...)`. The notification content therefore comes from the service's own repository read, not from the object passed to `sync`.
- The plan's file map lists "service/receiver" but no task describes changing them. Task 3 changes `sync(sessions)` and the helper only.

Failure: after Task 1, `repository.get()` no longer exists with that meaning. The "temporary adapter" in PR 1 would likely map it to "the first Running row". Then with two Running rows, `sync(list)` (policy: status-only, no actions) runs, but the service starts and overwrites notification 223 with a single-row notification that has Pause and Lap buttons. That breaks the shade-actions lock directly. Separately, the policy decision (made from the list passed to `sync`) and the service's re-read can disagree, so the decision is made twice.

Replacement rule: the notification content is computed in exactly one place: `StopwatchNotificationHelper.build(context, view: ShadeView, nowElapsed)`. The service reads the full list (`getAll()`), runs `StopwatchShadePolicy.evaluate`, and uses the same helper that the Paused-only path uses. If the policy returns `Cancelled` or `PausedOngoing`, the service calls `stopSelf()`. Add a task for the service, and add a JVM test for the policy and a device smoke step for "2 Running, then FGS notification has no action buttons".

Related inherited inconsistency `[verified]`: the service returns `START_STICKY`. After an out-of-memory kill, the system can restart the service with a null intent, and `onStartCommand` re-reads Room and re-posts the foreground notification. That is a background self-revive of the shade. The ARCHITECTURE Stopwatch section says "no background self-revive", and the plan's reliability persona repeats "never revive shade in background". Either the sticky restart is the intended behavior (then fix the wording) or it is not (then change the return value). Decide before writing the smoke steps, because "kill app, Soft restore" tests different things depending on how the kill was done (`am kill` versus force-stop versus swipe).

### F3 (High): "Summary lines" with elapsed times will be frozen, because nothing ticks the notification

Evidence `[verified]`:
- The only live time source in the shade is `setUsesChronometer(true)` with a single `setWhen`, which exists for exactly one Running stopwatch.
- The service has no loop or ticker. The notification is rebuilt only when `sync` runs (a controller mutation, `softRestore`, or `TIME_SET`).

Failure: Task 3 says "Notification copy: labeled or elapsed-only; truncate summary when many." For two or more non-idle rows (status-only mode) with a Running row, the notification would show "Laundry 02:14.50" frozen at the moment of the last mutation, while the stopwatch is actually at 09:00. A user who glances at the shade reads a wrong time with no hint that it is stale.

Replacement rules:
- Status-only copy must not contain elapsed time for Running rows. Use counts ("2 running, 1 paused") and, optionally, labels without times.
- Paused rows may show their frozen elapsed time, because it is not changing.
- The chronometer and the `when` anchor exist only in the single-non-idle, single-Running case (the exact case that also gets actions).
- `refreshRunningNotificationWhen()` becomes a plain `shade.sync(allEntries)`, because only the chronometer case depends on `when`.
- Policy test: table-driven rows assert that no `ShadeView` in the multi-Running case carries a time field.

### F4 (High): The migration cannot be tested by the plan's stated tests

Evidence `[verified]`:
- `@Database(..., version = 29, exportSchema = false)`. No schema JSON exists to feed a migration test helper.
- `app/build.gradle.kts` has no `room-testing`, no Robolectric, and no SQLite JVM driver. The only Room dependencies are runtime, ktx, and compiler. `androidTestImplementation` entries exist but `AGENTS.md` and the grep confirm there are no instrumented tests.
- No existing test references any `MIGRATION_` value (`rg -l "MIGRATION_" app/src/test` is empty).
- `docs/agents/ARCHITECTURE.md` Database records a real on-device crash from two colliding migration numbers (identity-hash mismatch).
- V1 table was created by `MIGRATION_28_29` with `id INTEGER NOT NULL ... PRIMARY KEY(id)` (no AUTOINCREMENT).

Failure: the plan's Task 1 test is "migration unit or mapping test that singleton-shaped legacy columns map to first row". A mapping test exercises Kotlin, not SQL. A migration with a typo, a wrong column type, or a missing column for the entity's expected schema passes every JVM test and then crashes the app on open for every existing user who has opened the Stopwatch tab. That is a worse failure than any UI defect in the plan. The plan also offers "recreate or ALTER". `ALTER` cannot change the primary key to AUTOINCREMENT, so only the recreate path (create new table, copy rows, drop old, rename) can match the plan's own "AUTOINCREMENT" requirement.

Replacement rules:
- State that the migration is verified only on device, and make it a hard gate before merge: install the V1 debug build, create a Running or Paused row with laps, `adb install -r` the new build, open the Stopwatch tab, and confirm the row survived with its elapsed time, no label, and the app launches. Record the V1 row via a Room probe before and after (the V1 smoke lessons already use this technique).
- Use recreate-copy-drop-rename. Copy id 1 with its original id so a Running row keeps its `runStartedElapsedRealtime`.
- Register `MIGRATION_29_30`, bump the version to 30, and add it to `addMigrations` in `di/AppModule.kt` (the file where `MIGRATION_28_29` is registered), all three sites.
- If the founder wants automated protection, make adding Robolectric or `room-testing` (with `exportSchema = true`) a separate, explicit decision, because it touches Gradle rules and the version catalog.
- The mapping test is still worth writing, but label it as mapping coverage, not migration coverage.

### F5 (Medium-High): The "always at least one row" invariant has no owner on several paths

Evidence `[verified]`:
- V1 is robust to an empty table because `StopwatchRepositoryImpl.observe()` maps a missing row to `StopwatchSession.idle()`.
- `StopwatchController.clearForWipe()` does `shade.stopAndCancel()` then `repository.clear()`. The plan's multi-row version also ends at zero rows. `StopwatchDataWiper.wipe()` calls it, and `AppDataRepositoryImpl.wipeAll()` calls the wiper.
- `SettingsViewModel.wipeAllData()` runs the wipe and resets drafts. The portion I read does not navigate away or recreate the stopwatch view model.
- The plan's `softRestore()` is described as "reconcile target (or all)". It does not mention seeding. `StopwatchViewModel` calls `softRestore()` in `init`, which runs only when the view model is created.
- A list needs a row id to act on. `observeAll()` with zero rows has no placeholder that can be played.

Failure `[unverified]` whether the stopwatch view model is still alive after a Settings wipe (depends on back stack retention for the tab destination): wipe from Settings, return to the Stopwatch tab, and the list is empty with no Start button until the process restarts. This breaks the "last-delete never leaves a blank tab" persona goal on a different path.

Replacement rule: one `ensureSeeded()` inside the controller, under the Mutex, called from: view model init, `softRestore`, `delete` of the last row, `forceClear`, and after `clearForWipe` (seed after clearing, then sync). Add a UI empty-state fallback that triggers one `ensureSeeded()` rather than rendering a blank list. Test: wipe leaves exactly one idle unnamed row.

### F6 (Medium): Notification action PendingIntents ignore extras; the receiver has silent-skip branches

Evidence `[verified]`:
- `actionPendingIntent` uses fixed request codes 2231 to 2234, the action string, the receiver component, and `FLAG_UPDATE_CURRENT or FLAG_IMMUTABLE`. Intent identity for `PendingIntent` compares action, data, type, class, and categories, not extras.
- The receiver today matches only on action and calls `controller.pause()`, `play()`, `lap()`, or `reset()`.
- The Paused notification is a plain `notify` (not tied to a service), so it can outlive a process and an app update with the old, id-less actions still attached `[unverified]` for the update case, but the plain-notify behavior is verified.

Failures:
- With `FLAG_UPDATE_CURRENT`, rebuilding the notification with a different `stopwatchId` rewrites the extras of the earlier, still-registered PendingIntent. An old notification instance or a retained action then targets the new id.
- An id-less action (from a pre-upgrade Paused notification) reaches the new receiver. If the receiver requires an id and silently returns when it is missing, the button does nothing and the stale notification stays.
- A delete followed by a create on a table without AUTOINCREMENT could reuse an id (F4), so a stale action for the deleted row would act on a different, new stopwatch.

Replacement rule: put the id in the intent data (for example `lemurloop://stopwatch/action/{id}`), so each id gets its own PendingIntent identity and nothing is overwritten. The receiver's contract: an action applies only if that id is still the single non-idle row; a missing id, an unknown row, or a non-single state results in no state change plus a `shade.sync(list)` to repair the stale buttons. Do not treat that outcome as success. Keep AUTOINCREMENT. Add receiver-level JVM tests through the controller for each of the three outcomes.

### F7 (Medium): Boot clear as "clear all, seed one idle" destroys labels, and it is not a product lock

Evidence `[verified]`: `BootReceiver` calls `StopwatchBootClearCoordinator`, which calls `controller.forceClear()`. In V1 that resets the one row to idle. The reason for clearing is that `elapsedRealtime` restarts at boot, so stored `runStartedElapsedRealtime` values are meaningless. Labels and the existence of cards do not have that problem.

Failure: a user with five named cards (for example a cooking set) reboots the phone and returns to one unnamed card. The plan's reliability persona writes this as the rule, but the founder's locks only say "always at least one row" and "delete last then re-seed". They say nothing about reboot deleting cards.

Replacement rule (needs the founder's call, see Open questions): `forceClear` resets the time state of every row to idle and keeps the rows and labels. Seeding is then only for the empty case (F5). If the founder prefers the plan's behavior, document it as a deliberate loss of labels, not as a side effect.

### F8 (Medium): The PR sequence does not compile as written, and the verification command silently skips a stated gate

Evidence `[verified]`:
- Changing `play()` to `play(id)` breaks `StopwatchViewModel` (`controller.play()`), `StopwatchActionReceiver`, the service (F2), the shade interface (`sync(StopwatchSession)`), the `StopwatchBootClearActions` wiring in `AppModule`, and `StopwatchControllerTest` (a fake repository with a single `session` field). PR 1's "temporary adapter, or shade updated in same PR if small" is an unresolved "or".
- Tasks 4 (keep-screen-on) and 7 (strings, nav, docs) are not assigned to any of the three PRs.
- Task 8 runs `./gradlew :app:testDebugUnitTest --tests "*Stopwatch*"`. `HebrewResourceParityTest` (file `app/src/test/java/com/elroi/lemurloop/HebrewResourceParityTest.kt`) and `HomeTabsTest` do not match that filter, yet the plan says `HebrewResourceParityTest` "must stay green". That claim is not covered by the command.

Replacement rules:
- Merge the old PR 1 and PR 2 into one backend PR: entry wrapper, repository, migration, controller, policy, shade, service, receiver, boot and wipe wiring, plus a minimal view model change that binds the existing singleton screen to the first row by id. The UI PR then ships the list, detail route, strings, keep-screen-on, and docs. This keeps every PR compiling and avoids a throwaway adapter.
- Name the exact verification command for each PR. The full `./gradlew :app:testDebugUnitTest` is the one CI runs (per `AGENTS.md`), so run it before any PR, not only the filtered one.
- Map every task to a PR in a table.

### F9 (Medium, UX and performance): Lap on the card has no visible result, and the tick design will not scale

Evidence `[verified]`:
- The lap list exists only inside `StopwatchScreen` today. The plan moves laps to the detail route only (Task 6) while keeping a Lap button on the card.
- `StopwatchScreen` holds one `nowElapsed` state updated roughly every frame (`withFrameNanos` plus `delay(16)`) and keys the tick on `state.session.phase`. The digits show centiseconds (`formatStopwatchElapsed`).

Failures:
- The user taps Lap on a card and nothing visible changes (the digits keep running). There is no confirmation that the lap registered, and `MAX_LAPS = 200` can refuse the tap silently.
- If the plan's list screen keeps one screen-level `nowElapsed` read by every card in composition, every visible card recomposes about 60 times per second, and the key must become "any row Running", not one row's phase. With no cap on the count, this scales with the number of visible cards.

Replacement rules: show lap count and last split on the card (this also gives Lap its feedback). Read the tick in the leaf (pass a `() -> Long` or hoist a single ticker that cards read in a draw or derived scope). Key the tick on `anyRunning`. Show a refused-lap state (disabled button) when at `MAX_LAPS`, as the V1 `canLap` already does.

### F10 (Low): Detail route and view model details are unspecified

Evidence `[verified]`: `Screen.TimerFocus` ("timer_focus/{timerId}", `NavType.LongType`) is the in-repo precedent. `selectedHomeTab(route)` and `showsHomeBar(route)` compare routes by exact equality, so a "stopwatch/{id}" route would hide the bar (not a bug, but should be intentional). The plan does not say what the detail screen does when the id no longer exists (deleted in the list, wiped, cleared).

Replacement rule: name the route like the precedent (for example `stopwatch_detail/{stopwatchId}`), use `LongType`, read the id from `SavedStateHandle`, and pop back once when the row disappears. Delete from the detail screen navigates up exactly once. Add a route test in the `SettingsSubScreenRoutesTest` style.

### F11 (Low): Play-declared foreground-service subtype text

Evidence `[verified]`: the manifest property `PROPERTY_SPECIAL_USE_FGS_SUBTYPE` reads "Ongoing stopwatch chronometer while the session is running", and a comment says Play Console must match it. After F3, the status-only foreground state has no chronometer. Update the manifest text and the Play declaration together so they stay accurate ("one or more running stopwatches").

### F12 (Low): Smaller points

- `StopwatchRepository.upsert` returns `Unit`. `create()` needs the new row id (for focus, scroll, or a test). Return the id.
- `sortOrder` duplicates what an AUTOINCREMENT id already gives (creation order, never reused) `[verified for V1 shape only]`. Dropping the column removes one field from the migration, the entity, and the mapper. Keeping it is defensible if reordering is expected later, but then say so.
- `mutate(id)` only reconciles the target row. Other rows with an invalid `runStartedElapsedRealtime` stay stale until `softRestore`. `elapsedAt` already returns 0 for them, so the UI is safe. The shade policy must treat "Running with invalid start" as Idle to avoid a phantom FGS (add to policy tests).
- The Mutex stays a single global one. That is correct here, because the shade needs a consistent full list. Say so, so nobody later "optimizes" it into per-id locks.
- Shade must also sync after `setLabel`, `delete(id)` of a Running row, and `create()`. The plan's "after mutations" covers it in prose. Add one test per operation.
- The transition from "one Running, one Paused" (foreground) to "all Paused" goes through `stopService` followed by a plain `notify` on the same id. V1 device smoke verified this ordering for the single-row case (ARCHITECTURE smoke step 1). Add that mixed transition to the device smoke list rather than assuming it.

## Risks and unknowns

- I did not run the app or any Gradle task. All findings are from reading code at the baseline commit. The race in the last bullet of F12 and the PendingIntent behavior in F6 follow documented Android semantics, but I did not reproduce them on a device (`[unverified]` on device).
- Whether the stopwatch view model stays alive across a Settings wipe (F5) depends on navigation back stack retention, which I did not trace.
- The plan's founder mockup gate on card controls is orthogonal to these findings. Nothing here changes the control chrome.
- The product locks themselves are consistent. I found no severe internal contradiction, so I did not reopen any lock. One tension to note: "status-only when 2 or more are non-idle" plus "FGS while any Running" produces a shade that cannot show live time for 2 or more. F3 resolves it with counts, which respects both locks.

## What would need to be true for me to be wrong

- F1: if `StopwatchSession.idle()` and the constructor calls in `StopwatchTransitions` were changed in a way the plan does not state (for example, transitions take the whole entry), then "unchanged" is shorthand rather than wrong, and the finding downgrades to a wording fix. The V1 code gives no sign of that.
- F2: if the plan intends the service to be rewritten under "service/receiver" in the file map, the finding is a missing task rather than a missing design. The cost is the same: it needs a task and a test.
- F3: if the founder accepts a frozen time in the status-only notification, F3 is a product choice. I would still recommend against it, because a wrong time with no stale marker is worse than no time.
- F4: if the founder accepts adding Robolectric or `room-testing` with exported schemas, an automated migration test becomes possible and my "device-only" gate relaxes.
- F7: if the founder wants reboot to reset the whole list, the plan's behavior is right and F7 is only a documentation request.
- The strongest argument against my recommendation as a whole: the plan is only a plan, and a careful implementer following TDD would hit F1, F2, and F8 as compile errors or red tests in the first PR and fix them then. That is true, but F3, F4, F5, F6, and F7 do not produce compile errors or red tests. They produce silent wrong behavior or an on-device crash, and the plan's own verification list would not catch them.

## Open questions for the human

1. **Reboot semantics (F7):** after a reboot, should all cards and labels be deleted (the plan's behavior), or should the cards and labels be kept and only the times reset? This changes `forceClear`, the boot tests, and the smoke steps.
2. **Reset semantics (F1):** does Reset keep the label? I assumed yes. If no, say so; the entry wrapper still helps, but a test must lock the choice.
3. **Status-only shade copy (F3):** is "2 running, 1 paused" (counts only, no times) acceptable, or does the founder want labels and times, which would need a ticking notification (a per-second update loop in the service, with battery and notification-rate cost)?
4. **Migration verification (F4):** is an on-device upgrade smoke a sufficient gate, or should this work add Room schema export plus an instrumented or Robolectric migration test (a separate dependency decision)?
5. **Sticky restart (F2):** is restarting the foreground service after an out-of-memory kill acceptable (and the "no background self-revive" wording should change), or should the service return `START_NOT_STICKY`?
6. **Lap feedback (F9):** is showing lap count and last split on the card acceptable, given the lock that the card's default includes Lap?
