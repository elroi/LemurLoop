---
agent: cursor-glm
model: glm-5.2-high
stage: 1
task_id: multi-stopwatch-plan
date: 2026-12-01
baseline_commit: 20ee94b7d5f1afc7d9725365e8e9d61fbb4833a1
independence: confirmed
inputs_consulted:
  - tmp/.multi-agent-convergence-protocol.md
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchModels.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchController.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchSessionShade.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchTransitions.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchNotification.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchIntents.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchLayoutRules.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchBootClearCoordinator.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchBootClearGate.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchSettings.kt
  - app/src/main/java/com/elroi/lemurloop/domain/repository/StopwatchRepository.kt
  - app/src/main/java/com/elroi/lemurloop/data/stopwatch/AndroidStopwatchSessionShade.kt
  - app/src/main/java/com/elroi/lemurloop/data/stopwatch/StopwatchNotificationHelper.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/entity/StopwatchSessionEntity.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/dao/StopwatchSessionDao.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/AppDatabase.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchDataWiper.kt
  - app/src/main/java/com/elroi/lemurloop/di/AppModule.kt
  - app/src/main/java/com/elroi/lemurloop/service/StopwatchSessionService.kt
  - app/src/main/java/com/elroi/lemurloop/receiver/StopwatchActionReceiver.kt
  - app/src/main/java/com/elroi/lemurloop/receiver/BootReceiver.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/StopwatchViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/Screen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt
  - app/src/main/java/com/elroi/lemurloop/ui/MainScreen.kt
  - app/src/main/java/com/elroi/lemurloop/MainActivity.kt
  - app/src/main/AndroidManifest.xml
  - docs/agents/ARCHITECTURE.md (Stopwatch section)
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchControllerTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchBootClearCoordinatorTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchLayoutRulesTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchIntentsTest.kt
  - app/src/test/java/com/elroi/lemurloop/data/local/entity/StopwatchSessionEntityMappingTest.kt
  - app/src/test/java/com/elroi/lemurloop/data/repository/StopwatchDataWiperTest.kt
---

# Stage 1 Pass — Multi-stopwatch list plan review (cursor-glm)

## Recommendation

**Adopt with amendments.** The plan is structurally sound, faithful to the locked product decisions, and reuses the right V1 seams (id-scoped controller, shared shade, `StopwatchShadePolicy` extraction, single Room migration with the three registration sites). It does not reopen any product lock. However it under-specifies the two pieces most likely to bite on-device: (1) the Foreground Service (FGS) `StopwatchSessionService.onStartCommand` re-read path and the Running-notification chronometer behavior under multiple Running rows, and (2) the PR 1 → PR 2 ordering around removing the no-arg controller overloads that `StopwatchActionReceiver` currently calls. Both are fixable with concrete replacement rules (below) and do not require reopening any product lock. There is also one migration correctness trap (AUTOINCREMENT + Room identity hash) the plan gestures at but does not lock.

## Reasoning (grounded in verified code)

### What the plan gets right

- **Id-scoped controller with a single Mutex** matches the existing `StopwatchController` (`domain/stopwatch/StopwatchController.kt:14-83`) which already serializes all mutations through one `Mutex`. Scoping `play(id)`/`pause(id)` behind the same Mutex preserves the "sole mutation path" contract documented at line 16. [verified]
- **Shared shade, notification id 223** matches `StopwatchNotification.ID = 223` (`domain/stopwatch/StopwatchNotification.kt:8`) and the manifest's single `StopwatchSessionService` declaration with `foregroundServiceType="specialUse"` (`AndroidManifest.xml:148-154`). Keeping one id is correct and avoids a two-shades race. [verified]
- **Three migration registration sites** matches the ARCHITECTURE lesson (`docs/agents/ARCHITECTURE.md:33`): `@Database` version, `MIGRATION_x_y` val in `AppDatabase.kt`, and `addMigrations(...)` in `di/AppModule.kt:34-58`. The plan names all three. [verified]
- **Boot clear semantics** match `StopwatchBootClearCoordinator` / `StopwatchBootClearGate` (`domain/stopwatch/StopwatchBootClearCoordinator.kt`, `StopwatchBootClearGate.kt`): clear at most once per `BOOT_COUNT`, skip same-boot redelivery. The plan's "forceClear / boot path: clear all → seed one idle → shade sync" is the right multi-row generalization; the coordinator just calls `controller.forceClear()` which now clears all rows. The coordinator itself needs no change. [verified]
- **Deep link → list tab, not a specific id** matches the existing `StopwatchIntents.show()` → `lemurloop://stopwatch` → `MainActivity` nonce → `MainScreen` navigates to `Screen.Stopwatch.route` (`ui/MainScreen.kt:73-81`, `MainActivity.kt:248-254`). The plan's lock is already satisfied by V1 wiring; no intent change is required. [verified]
- **`StopwatchTransitions` stays pure per-session** is correct: the existing `StopwatchTransitions` (`domain/stopwatch/StopwatchTransitions.kt`) operates on a single `StopwatchSession` and is already id-free. The plan reuses it unchanged, which is the right call. [verified]
- **`keepStopwatchScreenOn` → `anyRunning && setting`** matches the existing signature `keepStopwatchScreenOn(phase: StopwatchPhase, keepScreenOnSetting: Boolean)` (`domain/stopwatch/StopwatchLayoutRules.kt:3`) and its test (`StopwatchLayoutRulesTest.kt`). Generalizing the first arg to "any Running" is mechanical. [verified]

### Verified gaps (the amendments)

#### G1 — FGS service re-read path is unspecified (highest severity)

`StopwatchSessionService.onStartCommand` (`service/StopwatchSessionService.kt:31-44`) currently does `runBlocking { repository.get() }` and `if (session.phase != StopwatchPhase.Running) { stopSelf(); return }`, then builds the notification from that single session via `StopwatchNotificationHelper.build(this, session, ...)`. The shade's Running branch (`data/stopwatch/AndroidStopwatchSessionShade.kt:21-23`) only calls `StopwatchSessionService.start(context)` — it does **not** build the notification; the service builds it from the repo.

Under the plan, `StopwatchSessionShade.sync(sessions: List<StopwatchSession>)` changes signature, but Task 3 only says "Wire `StopwatchSessionShade.sync(sessions)`" and "Notification copy: labeled or elapsed-only; truncate summary when many." It does **not** specify that `StopwatchSessionService.onStartCommand` must stop reading `repository.get()` (singleton) and instead read the full list (or receive the list via the start intent / a side channel). Concrete failure: shade calls `service.start(context)` because some row is Running, the service re-reads `repository.get()` which now either (a) no longer exists, (b) returns the first row which happens to be Paused/Idle, and the service calls `stopSelf()` immediately — FGS never actually starts, defeating the "FGS while any Running" lock. This is a silent-skip: a green build looks identical to a working shade.

**Amendment (replacement rule):** Task 3 must add an explicit sub-step: "`StopwatchSessionService.onStartCommand` must derive `anyRunning` and the summary notification from the **full list**, not from `repository.get()`. Preferred: move Running-notification construction into the shade (symmetry with the Paused path, where the shade already calls `StopwatchNotificationHelper.postPaused`), and demote the service to a `startForeground` shell that receives the built `Notification` via the start intent. Add a JVM test (or, since there is no Robolectric suite, a device-smoke item) asserting: with row A Paused and row B Running, `service.start` results in a Running FGS, not `stopSelf`." The plan's device-smoke checklist should include "two rows: A Paused, B Running → shade is FGS Running, not cancelled."

#### G2 — Running notification chronometer behavior under multiple Running rows is unspecified

The V1 Running notification uses `setUsesChronometer(true)` + `setWhen(wallWhen)` with a single elapsed anchor (`data/stopwatch/StopwatchNotificationHelper.kt:58-66`). A chronometer has exactly one `when`. With two Running rows that started at different times, there is no single correct `when`. The plan says "truncate summary when many" but does not lock the chronometer decision. Concrete failure: implementer picks "chronometer-tick the first Running row" → the notification shows one watch's elapsed while the summary text says "2 running" (incoherent); or implementer disables the chronometer whenever `actionTargetId == null` → a single Running watch (actionTargetId set) ticks, but two Running watches show a static summary that does not tick at all, a silent UX regression vs V1.

**Amendment (replacement rule):** Task 3 must lock one behavior: "When exactly one session is non-idle (`actionTargetId != null`) and that session is Running, use the chronometer with that session's `when`. When two or more sessions are Running (actionTargetId null), the notification is a non-ticking summary (no `setUsesChronometer`); state this as an accepted UX delta in the design spec." `StopwatchShadePolicy.evaluate` should carry enough to build this: `actionTargetId` plus, for the single-Running case, the target session's elapsed/run-start so the shade can compute `when`. State the delta explicitly so it is not rediscovered in review.

#### G3 — PR 1 → PR 2 controller overload ordering is unresolved (compilation/ordering risk)

PR 1 scope is "Domain + Room multi-row (models, repo, controller id APIs, migration, tests)" with a "temporary adapter" option for the shade. But `StopwatchActionReceiver.onReceive` (`receiver/StopwatchActionReceiver.kt:21-32`) currently calls `controller.pause()` / `controller.play()` / `controller.lap()` / `controller.reset()` — **no-arg**. If PR 1 changes the controller to id-scoped only (`play(id)` etc.) and removes the no-arg overloads, the receiver stops compiling, so PR 1 cannot ship green. If PR 1 keeps the no-arg overloads, the plan does not say what they target (first Running? the shade's current target? the row the still-singleton shade is syncing?). The "temporary adapter" sentence leaves this open.

**Amendment (replacement rule):** Lock one of:
- **(Preferred) PR 1 keeps no-arg overloads as `controller.{play,pause,lap,reset}()` that operate on a single "primary" row (first Running, else first Paused, else the only row)**, and the shade adapter syncs that same primary row. Document the "primary" rule in the design spec and add a JVM test pinning it. PR 2 then removes the no-arg overloads and the adapter together when the receiver switches to id extras.
- **(Alternative) Fold shade + receiver into PR 1** (the plan's "or shade updated in same PR if small" branch), so no-arg overloads are removed in the same PR that updates the receiver. State this explicitly and drop the "temporary adapter" option.

The plan must pick one and delete the "or" — soft optionality is execution debt for the next session (per `throwaway-prototypes.mdc`).

#### G4 — Migration 29→30: AUTOINCREMENT requires a recreate, and the Room identity hash must match

The existing table (`data/local/AppDatabase.kt:194-205`) is created with `id INTEGER NOT NULL ... PRIMARY KEY(id)` — **no AUTOINCREMENT**. The plan says "recreate or ALTER table: drop singleton-only assumption; `id` INTEGER PK AUTOINCREMENT." SQLite `ALTER TABLE` cannot change a column's PK-ness or add AUTOINCREMENT; only a full recreate (create new table, copy, drop, rename) works. Offering "or ALTER" is a trap. Additionally, if the entity declares `@PrimaryKey(autoGenerate = true) val id: Long`, Room expects `INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL` and generates an identity hash from the full column list; a migration whose resulting schema does not match byte-for-byte (column names, nullability, AUTOINCREMENT, default values for `label`/`sortOrder`) throws `IllegalStateException: Migration didn't properly handle` on first open. The plan references the colliding-migration lesson but does not lock the recreate path or the identity-hash match.

**Amendment (replacement rule):** Task 1 must say: "Migration 29→30 is a **recreate** (not ALTER): `CREATE TABLE stopwatch_session_new (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, phase TEXT NOT NULL, accumulatedMillis INTEGER NOT NULL, runStartedElapsedRealtime INTEGER, lapsText TEXT NOT NULL, label TEXT, sortOrder INTEGER NOT NULL DEFAULT 0); INSERT INTO stopwatch_session_new SELECT id, phase, accumulatedMillis, runStartedElapsedRealtime, lapsText, NULL, 0 FROM stopwatch_session; DROP TABLE stopwatch_session; ALTER TABLE stopwatch_session_new RENAME TO stopwatch_session;`" — and add a JVM migration test (Room's `MigrationTestHelper` is not in the suite; the plan's "migration unit or mapping test" should at minimum assert the post-migration schema columns/nullability/PK via a `SupportSQLiteDatabase` query, or document that this is a device-smoke item). The `@Database` version goes 29 → 30, the `MIGRATION_29_30` val is added in `AppDatabase.kt`, and it is appended to `addMigrations(...)` in `di/AppModule.kt:34-58`. Verify the entity's expected schema (especially `label` nullability and `sortOrder` default) matches the migration output exactly.

#### G5 — `refreshRunningNotificationWhen()` multi-row semantics unspecified

`StopwatchController.refreshRunningNotificationWhen()` (`domain/stopwatch/StopwatchController.kt:62-66`) currently refreshes the chronometer `when` only if the single session is Running. `BootReceiver` calls this on `TIME_SET` (`receiver/BootReceiver.kt:99-103`). With multi-row and a non-ticking summary (G2), "refresh `when`" is only meaningful when exactly one Running. The plan lists `refreshRunningNotificationWhen()` in Task 2's produce list but does not specify the multi-row behavior.

**Amendment (replacement rule):** Task 2 must specify: "`refreshRunningNotificationWhen()` re-syncs the shade with the full list (no-op for the chronometer when the notification is a non-ticking summary; refreshes the single chronometer `when` only when `actionTargetId` is set and that target is Running)." Add a JVM test: two Running + `TIME_SET` → shade re-synced, no crash; one Running + `TIME_SET` → `when` refreshed.

### Minor / low-severity

- **M1 — `StopwatchActionReceiver` legacy-intent tolerance.** When the receiver starts requiring a `stopwatchId` extra, an intent from a notification posted before an app update (or a stale `PendingIntent` the system replays) will have no extra. Specify graceful behavior: missing `stopwatchId` → no-op (or log), do not crash. [verified the receiver is `exported=false`, so the blast radius is internal — `AndroidManifest.xml:117-118`]
- **M2 — `sortOrder` "creation order" vs `id` autoincrement.** The plan says "`sortOrder` = creation order" and `id` is AUTOINCREMENT. If `sortOrder` is just `id`, it is redundant; if it is a separate monotonic counter, the plan should say how it is assigned (`nextSortOrder = max(existing) + 1` or `count + 1`). Pick one. Low severity but the kind of thing that gets improvised.
- **M3 — `StopwatchSessionEntity.id` type change Int → Long.** The DAO `observe(id: Int)` and `get(id: Int)` (`data/local/dao/StopwatchSessionDao.kt:11-17`) must change to `Long`, and the default-arg `id: Int = StopwatchSessionEntity.SINGLETON_ID` must be removed (there is no singleton anymore). All call sites updated. [verified]
- **M4 — `StopwatchDataWiperTest` and `StopwatchControllerTest` fakes.** Both tests hand-roll a `StopwatchRepository` fake (`StopwatchControllerTest.kt:100-117`, `StopwatchDataWiperTest.kt:22-36`). When the repository interface changes to `observeAll(): Flow<List<StopwatchSession>>` + `get(id)` + `upsert(session)` + `delete(id)` + `clearAll` + `ensureSeeded()`, both fakes must be rewritten. The plan's Task 1 says "repository fake used by later controller tests" — good, but call out that the existing `StopwatchDataWiperTest` fake also needs updating (not in the plan's file map). [verified]
- **M5 — `StopwatchViewModel.init { controller.softRestore() }`.** Must remain; with multi-row `softRestore` reconciles all. Plan Task 5 covers the ViewModel; ensure `softRestore` is still called on first composition so reopen-after-kill restores all Running rows. [verified at `ui/viewmodel/StopwatchViewModel.kt:49-53`]

## Risks and unknowns

- **R1 — On-device FGS start/stop churn.** With many rows flipping between Running/Paused, the shade calls `service.start`/`service.stop` repeatedly. V1 already does this for one session; multi-row increases the rate. `START_STICKY` + `stopSelf` on non-Running re-read (G1) could cause flapping if the service re-reads a stale list. The G1 amendment (service reads the full list, not a singleton) prevents this; without it, flapping is likely. Not verified on-device — device smoke must cover rapid play/pause across two rows.
- **R2 — `runBlocking` in `onStartCommand`.** `StopwatchSessionService.onStartCommand` uses `runBlocking { repository.get() }` (`service/StopwatchSessionService.kt:32`). Under multi-row this becomes `runBlocking { repository.getAll() }`. `runBlocking` on a Service main thread is a known smell V1 already accepts; the plan does not change this. Flagging only.
- **R3 — Notification summary copy + Hebrew.** "truncate summary when many" needs EN + `values-iw` + `values-he` strings (Task 7 lists all three). Plurals (`@plurals`) for "1 running" / "2 running" should be considered; the plan does not mention plurals. Low risk, easy to miss.
- **R4 — Whether `StopwatchShadePolicy` should own the chronometer `when` computation.** The plan puts `actionTargetId` in the policy but not the target session's elapsed/run-start. If the shade needs `when` for the single-Running chronometer (G2), either the policy returns the target session too, or the shade re-derives it from the list. The plan is silent. Minor design decision that changes the policy's return shape.

## What I would need to be wrong

The strongest argument against this pass's position (adopt-with-amendments rather than reject):

- **The FGS service re-read (G1) is actually handled by the shade passing the list via the start intent, and "Wire `StopwatchSessionShade.sync(sessions)`" implicitly requires the shade to pass the full list to the service.** If the intended design is that the shade *owns* notification construction (it already does for Paused — `StopwatchNotificationHelper.postPaused` is called from the shade, not the service), then the Running path should *also* move notification construction into the shade, and the service becomes a thin `startForeground` shell that receives the built `Notification` via the intent. In that reading, G1 dissolves: the service never re-reads the repo. **For me to be wrong on the severity of G1, the plan would need to make this explicit** — that the shade builds the Running notification too, and the service is demoted to a `startForeground` wrapper. The current V1 code does *not* do this (the service builds the Running notification), so the plan would need to call out this architectural shift. It does not. So G1 stands as written, but the fix is exactly this: move Running-notification construction into the shade and make the service a wrapper. If the meta-analysis confirms this is the intended design, G1 becomes a "make it explicit" amendment rather than a "missing" one.
- **The chronometer multi-Running regression (G2) is acceptable and obvious.** If the founder already accepts "summary does not tick when 2+ Running" (a natural consequence of the shared-shade lock), then G2 is documentation, not a defect. For me to be wrong, the founder would need to have said this is fine. The plan does not record that, so flagging it is correct.

## Open questions for the human

1. **Running-notification construction site.** Should the shade own building the Running notification (service becomes a thin `startForeground` wrapper that never re-reads the repo), or should the service keep building it from the full list? This decides G1's fix. (Recommended: shade owns it, for symmetry with the Paused path and to eliminate the re-read race.)
2. **Chronometer when 2+ Running.** Confirm a non-ticking summary is acceptable when two or more watches are Running (only the single-Running case ticks). This decides G2's lock.
3. **PR 1 shape.** Keep no-arg controller overloads with a "primary row" rule (preferred), or fold shade+receiver into PR 1? This decides G3.
4. **`sortOrder` semantics.** Is `sortOrder` a separate counter from `id`, or just `id`? If separate, assign as `max(existing)+1` or `count+1`? This decides M2.

## Summary

The plan is adoptable. The five amendments (G1–G5) are concrete replacement rules, not reopenings of product locks. G1 (FGS service re-read) and G3 (PR 1 overload ordering) are the two that, if left as written, would most likely cause a non-green PR or a silent shade failure on-device. G2 (chronometer under multi-Running) and G4 (AUTOINCREMENT recreate + identity hash) are correctness traps the plan gestures at but does not lock. G5 is a small completeness gap. None require reopening a product lock; all are executable without rewriting the plan's structure.
