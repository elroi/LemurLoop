---
agent: codex
model: gpt-5
stage: 1
task_id: multi-stopwatch-plan
date: 2026-12-01
baseline_commit: 20ee94b7d5f1afc7d9725365e8e9d61fbb4833a1
independence: confirmed
inputs_consulted:
  - task prompt, including the embedded ARTIFACT PLAN
  - tmp/.multi-agent-convergence-protocol.md
  - AGENTS.md instructions injected in the task context
  - git status, worktree, revision, and recent-log metadata at the baseline commit
  - repository-wide rg search results under app/src/main and app/src/test for stopwatch, migration, notification, boot, wipe, ordering, transaction, and localization symbols
  - /Users/elroi/.codex/memories/MEMORY.md keyword search results only; no substantive prior stopwatch review was used
  - /Users/elroi/Library/CloudStorage/GoogleDrive-elroi.luria@gmail.com/My Drive/Journal/Journal/Journal/2026-12-01.md tail, solely to avoid a duplicate session-start entry
  - docs/agents/OPEN-THREADS.md
  - docs/agents/ARCHITECTURE.md
  - docs/superpowers/specs/2026-11-30-stopwatch-design.md
  - .github/workflows/unit-tests.yml
  - app/build.gradle.kts
  - gradle/libs.versions.toml
  - app/src/main/AndroidManifest.xml
  - app/src/main/java/com/elroi/lemurloop/di/AppModule.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchModels.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchTransitions.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchController.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchSessionShade.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchNotification.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchIntents.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchLayoutRules.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchBootClearCoordinator.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchBootClearGate.kt
  - app/src/main/java/com/elroi/lemurloop/domain/repository/StopwatchRepository.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/AppDatabase.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/entity/StopwatchSessionEntity.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/dao/StopwatchSessionDao.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchDataWiper.kt
  - app/src/main/java/com/elroi/lemurloop/data/stopwatch/AndroidStopwatchSessionShade.kt
  - app/src/main/java/com/elroi/lemurloop/data/stopwatch/StopwatchNotificationHelper.kt
  - app/src/main/java/com/elroi/lemurloop/service/StopwatchSessionService.kt
  - app/src/main/java/com/elroi/lemurloop/receiver/StopwatchActionReceiver.kt
  - app/src/main/java/com/elroi/lemurloop/receiver/BootReceiver.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/StopwatchViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/Screen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/MainScreen.kt
  - app/src/main/res/values/strings.xml stopwatch search results
  - app/src/main/res/values-iw/strings.xml stopwatch search results
  - app/src/main/res/values-he/strings.xml stopwatch search results
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchControllerTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchBootClearGateTest.kt search results
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchBootClearCoordinatorTest.kt search results
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchLayoutRulesTest.kt search results
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchNotificationIdTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchIntentsTest.kt
  - app/src/test/java/com/elroi/lemurloop/data/local/entity/StopwatchSessionEntityMappingTest.kt search results
  - app/src/test/java/com/elroi/lemurloop/data/repository/StopwatchDataWiperTest.kt
  - app/src/test/java/com/elroi/lemurloop/HebrewResourceParityTest.kt search results
  - app/src/test/java/com/elroi/lemurloop/ui/navigation/HomeTabsTest.kt search results
  - https://developer.android.com/reference/android/app/PendingIntent
  - https://developer.android.com/reference/android/app/Service.html
  - https://developer.android.com/develop/background-work/services
  - https://developer.android.com/training/data-storage/room/migrating-db-versions
  - https://developer.android.com/reference/androidx/room/Transaction
---

# Recommendation: adopt with amendments

Do not execute the plan as written. Its product direction and broad layering are sound, but several omitted rules can corrupt row identity, violate the always-at-least-one-row lock, miss the foreground-service deadline, revive the shade contrary to Soft restore, or make future per-stopwatch actions target the wrong session. These are plan defects, not implementation polish.

The plan becomes adoptable after the amendments below are made before the specification work (Task 0) writes the design specification. I did not run tests or builds; this is a static review at the exact baseline commit, and the only repository write is this Stage 1 artifact.

## Baseline facts checked

- [verified] The checkout is detached at the requested baseline commit `20ee94b7d5f1afc7d9725365e8e9d61fbb4833a1`; `origin/main` and local `main` point at the same commit. No peer review artifact was opened.
- [verified] Room is version 29. `MIGRATION_28_29` creates `stopwatch_session` with an integer primary key, and `AppModule` registers that migration. The entity and Data Access Object (DAO) still enforce singleton identifier (ID) `1` through default queries and mapping.
- [verified] The controller is a process singleton with a coroutine `Mutex`; the repository exposes one session; the wipe path calls `stopAndCancel()` and then clears the row.
- [verified] Running uses a `specialUse` foreground service (FGS), paused uses a plain ongoing notification, and notification ID `223` is locked in code and test.
- [verified] `BOOT_COMPLETED` is filtered through `StopwatchBootClearCoordinator` and `StopwatchBootClearGate`; `TIME_SET` only refreshes the running shade. Same-boot redelivery is deliberately skipped.
- [verified] The Stopwatch home route uses the named `stopwatch` slot in `HomeTabRoute`; notification content already routes to the list tab contract rather than an item.
- [verified] Continuous integration (CI) runs the full Java Virtual Machine (JVM) unit suite, while the plan's final command filters to test class names containing `Stopwatch`. `HebrewResourceParityTest` does not match that filter.

## Verified findings and required amendments

### 1. Critical: unchanged transitions cannot safely own new row metadata

[verified] The plan says `StopwatchSession` gains `id`, `label`, and `sortOrder` while pure `StopwatchTransitions` stays unchanged. Today, `play()` from Idle constructs a new `StopwatchSession`; `reset()`, invalid-clock reconciliation, and force-clear return `StopwatchSession.idle()`. Those operations reconstruct the whole object rather than copy timing fields.

Concrete failure: a named row with ID 42 is started or reset. If the new fields are required, unchanged code does not compile. If defaults are added to preserve compilation, the transition produces a default ID, null label, and default order. The repository can insert or overwrite the wrong row, leave row 42 behind, erase its label, or reorder it.

Required replacement rule:

- Make transitions operate on timing state only, or make every transition use `copy` and preserve `id`, normalized `label`, and creation order.
- Define reset and invalid-clock reconciliation explicitly as "clear phase, elapsed, start anchor, and laps; preserve row identity, label, and order." Only delete-last, fresh seed, boot clear, and data wipe create a new unnamed row.
- Add tests that start, pause, reset, and reconcile a non-default ID with a non-null label and assert metadata remains unchanged. Corrupt-phase entity mapping must also preserve the row's identity, label, and order while degrading only its timing state to Idle.

### 2. Critical: the at-least-one invariant is neither atomic nor consistently applied

[verified] The plan exposes separate `delete(id)`, `clearAll`, and `ensureSeeded()` operations and says delete-last and boot clear should clear then seed. It also says `clearForWipe()` clears data, and its proposed wipe test only checks that the shade stops and rows clear. The baseline repository likewise implements clear as a separate DAO statement.

Concrete failures:

- Delete-last executes delete, Room emits `[]`, and the list renders empty before the seed insert; a crash or cancellation between statements leaves it permanently empty.
- Fresh install can emit an empty ready list before `softRestore()` seeds it.
- Wipe completes with zero rows, directly contradicting the locked "always at least one row" state unless a later path happens to seed.
- Boot clear can expose the same intermediate empty list.

A controller `Mutex` serializes controller callers but does not make multiple Structured Query Language (SQL) statements one database transaction or prevent intermediate Flow emissions.

Required replacement rule:

- Put invariant-changing operations behind transactional DAO/repository methods: `deleteAndReseedIfLast(id)`, `replaceAllWithIdleSeed()`, and idempotent `ensureSeeded()`.
- `softRestore`, boot clear, and wipe must return a non-empty ordered list from the same transaction that changes storage. Wipe may delete user stopwatch data, but its transaction must leave one structural idle unnamed seed.
- Gate `UiState.ready` until the initial seed/reconcile transaction returns; never publish `ready=true` with an empty list.
- Add real-DAO tests for fresh install, delete-last, wipe, and boot clear, including observing that no empty list is emitted.

### 3. High: creation order and generated-ID mechanics are underspecified

[verified] The proposed repository API has `upsert` but no insert method returning the generated `Long` ID. The plan says `id` is autoincremented and `sortOrder` is the next value, but it does not require `@PrimaryKey(autoGenerate = true)`, specify how `create()` obtains the ID, make order allocation atomic, or require `ORDER BY`. Existing DAO queries are singleton queries and provide no list-order precedent.

Concrete failure: `create()` inserts an entity with a placeholder ID but cannot return the durable ID to the caller; or two allocation steps derive the same order; or `observeAll()` returns database order that happens to change after migration or table maintenance, making cards move despite the creation-order lock.

Required replacement rule:

- Prefer ID itself as creation order and query `ORDER BY id ASC`, eliminating redundant `sortOrder`. If a separate order column is retained for future flexibility, make it a `Long`, allocate it inside the insert transaction, and query `ORDER BY sortOrder ASC, id ASC`.
- Add a dedicated insert DAO method returning `Long`; use a true generated primary key. Do not overload update/upsert with placeholder-ID creation.
- Key every Compose list item by durable stopwatch ID. Add an ordering test across insert, delete, reset, process reopen, and migration.

### 4. Critical: the existing FGS lifecycle contradicts the plan's reliability promise

[verified] `StopwatchSessionService.onStartCommand()` currently calls `runBlocking { repository.get() }` before `startForeground()`, then returns `START_STICKY` after a successful start. The proposed unbounded list makes a full-list read potentially more expensive. Android's official service documentation requires promotion within five seconds, and the `Service` reference says `START_STICKY` asks the system to recreate a killed service, including a null-intent restart.

Concrete failures:

- A large list or contended Room query blocks the service main thread before foreground promotion, risking the five-second FGS failure or an Application Not Responding (ANR) condition.
- The process is killed while a stopwatch is Running; `START_STICKY` can recreate the service and shade without an app/tab open, contrary to the plan's "never revive shade in background" and Soft-restore statements.

Required replacement rule:

- The service must call `startForeground()` immediately with a cheap generic notification that has no unsafe actions, then load/evaluate the authoritative list asynchronously and replace notification 223. It must stop if the resulting policy is not `Foreground`.
- Return `START_NOT_STICKY` for the Soft model. If background sticky revival is actually desired, that is a product change and must be stated and tested rather than inherited accidentally.
- Update the manifest `specialUse` subtype text from singular "session" to one-or-more stopwatch sessions, and include this manifest change in the file map.
- Add lifecycle tests where the service starts against Running, only Paused, and all Idle lists, plus a device check for process kill without an app reopen.

### 5. High: multi-running notification elapsed text has no truthful update model

[verified] The existing helper can display one live Android chronometer. The plan replaces it with summary lines but specifies neither an update cadence nor which elapsed time drives a chronometer. Controller shade synchronization occurs after mutations and `TIME_SET`, not on a periodic tick.

Concrete failure: two sessions are Running with different start anchors. A notification summary containing per-row elapsed values becomes stale immediately; one chronometer cannot advance two independent values. Periodically rebuilding the shared notification would introduce unplanned background work and scaling cost.

Required replacement rule:

- For exactly one non-idle Running session, keep the live chronometer and targetable actions.
- For two or more non-idle sessions, make the status-only copy truthful without periodic work: stable labels plus counts such as "2 running, 1 paused". Do not show snapshot elapsed values as though live.
- If the founder requires live elapsed values for multiple rows in the shade, add an explicit update scheduler, power/cadence policy, and device tests; that is materially larger than the current plan.

### 6. High: adding only a `stopwatchId` extra paints future actions into a corner

[verified] Current action `PendingIntent`s use one fixed request code per action and have no data Uniform Resource Identifier (URI). The plan says to add `stopwatchId` as an extra and claims the action/ID structure remains extensible for future per-stopwatch notifications. Android's official `PendingIntent` reference says extras do not distinguish pending intents; same action, data, component, categories, flags, and request code retrieve the same token, while `FLAG_UPDATE_CURRENT` replaces its extras.

Concrete future failure: two per-stopwatch notifications each create a Pause action that differs only by the ID extra. They share one pending intent; the later build updates the token, so tapping Pause on stopwatch A can pause stopwatch B. V1 does not need per-stopwatch notifications, but this identity contract must be correct now to satisfy the "must not paint into a corner" lock.

Required replacement rule:

- Define `StopwatchActionIntentSpec(action, targetId)` now with a target-specific data URI, for example `lemurloop://stopwatch/action/pause/42`, in addition to the validated ID extra. Data participates in pending-intent identity; extras alone do not.
- Keep V1 on notification ID 223 and create actions only for the policy's sole target. Add a pure test proving two target IDs produce distinct intent identities and a receiver test proving missing, malformed, deleted, and stale IDs are refused safely.

### 7. High: a mapping test is not acceptable migration proof

[verified] The plan permits a "migration unit or mapping test." A mapping test never executes `MIGRATION_29_30`, validates Room's expected schema, or proves the old singleton row survives the table rebuild. The baseline has `exportSchema = false`, no Room migration-testing dependency, no files under `app/src/androidTest`, and CI runs JVM tests only. Android's Room migration guidance recommends exported schemas and `MigrationTestHelper` to validate schema and preserved data.

Concrete failure: mapping tests pass while the shipped database upgrade fails Room schema validation on launch, drops laps, changes nullability, or fails to advance the autoincrement sequence.

Required replacement rule:

- Remove "or mapping test." Require an executable 29-to-30 migration test that creates the exact version-29 table, inserts representative Running and Paused singleton data including laps, runs the migration, validates the version-30 schema, and asserts the row becomes ID 1 with null label and correct creation order.
- Decide explicitly whether to add schema export plus Room migration testing to automated CI, or to add an instrumented migration lane. If neither is feasible, require a documented install-old/build-new device upgrade as release evidence; a mapper test is still insufficient.

### 8. Medium: the verification and Pull Request sequence permit false green states

[verified] The final verification block runs only `*Stopwatch*` tests and assemble. That omits at least `HebrewResourceParityTest`, despite the localization and navigation work (Task 7) requiring parity, and does not reproduce the full CI command. The proposed first Pull Request (PR) also permits a temporary "primary/first Running" shade adapter after storage becomes multi-row.

Concrete failures:

- Hebrew resources diverge while the documented commands pass.
- Multiple rows exist while the temporary adapter exposes actions for one arbitrary Running row even though another session is non-idle, violating the locked status-only policy.
- A full-suite regression appears only after push.

Required replacement rule:

- Finish with `./gradlew :app:testDebugUnitTest` and `./gradlew :app:assembleDebug`; focused stopwatch tests are an earlier fast loop, not the final gate. Run the migration test lane separately.
- Do not merge a multi-row persistence state with a first-row shade adapter. Land persistence, policy, action targeting, service lifecycle, boot, and wipe as one behaviorally coherent backend slice, or keep multi-row creation unreachable behind an explicit internal gate until the shared shade is correct.
- Device smoke must include Running to only-Paused transition, process kill with no reopen, one-target action switching between different IDs, multiple non-idle status-only shade, same-boot `BOOT_COMPLETED`, real reboot, and upgrade from a version-29 database.

### 9. Medium: detail deletion needs a navigation outcome

[verified] The plan adds delete to a detail route but does not define what happens after the observed ID disappears. This is especially visible when deleting the last row, because the reseeded row has a different generated ID.

Concrete failure: the detail screen remains bound to a deleted ID and renders stale state, an empty state, or controls that repeatedly target a missing row.

Required replacement rule: `delete(id)` returns an explicit result; on success, detail navigates up to the Stopwatch list and never silently retargets to the replacement seed. Add a route/ViewModel test for ordinary delete, last-delete reseed, and an ID deleted elsewhere.

## Risks and unknowns in this recommendation

- [unverified] A generic immediate FGS notification followed by asynchronous authoritative refresh may produce a brief visible copy change on some devices. That is preferable to missing the foreground deadline, but it needs device observation.
- [unverified] Room may coalesce invalidations such that a particular delete-then-insert implementation rarely exposes `[]`; rarity does not make the two-statement invariant atomic, so the transaction amendment still stands.
- [unverified] The founder may intend reset to erase a label. The plan does not say so. Preserving it is the least surprising interpretation because reset currently clears timing, while delete/reseed is the explicit identity replacement operation.
- [unverified] Notification layouts and truncation vary by Android version and original equipment manufacturer. The summary needs device checks with long English and Hebrew labels; policy unit tests alone cannot prove rendering.
- [verified] No test or build was executed in this pass, so source-level findings are verified against the baseline code and official platform documentation, not against runtime output.

## What would need to be true for me to be wrong

The strongest case against these amendments is that the plan is intentionally architectural and workers will independently infer all missing mechanics. More specifically:

- The identity finding disappears if `StopwatchSession` is redesigned as a stable metadata wrapper around a separate transition-owned timing value, despite the current plan saying the session itself gains the fields.
- The empty-list finding disappears if every delete/clear/seed operation is already intended as one DAO transaction and wipe also seeds, despite the plan's separate APIs and opposite wipe wording.
- The service findings disappear if implementation changes to immediate foreground promotion and `START_NOT_STICKY`, despite neither being in the task breakdown.
- The future action collision disappears if target ID is placed in a URI or otherwise in pending-intent identity, not only in the documented extra.
- The stale summary finding disappears if multi-session shade copy contains only stable labels/counts and never promises live per-row elapsed values.

Those would make my severity assessment too high, but they are precisely the rules an executable plan should state before separate workers implement different interpretations.

## Open questions for the human

1. For two or more non-idle stopwatches, should the shared shade show only stable labels and Running/Paused counts, or must it show live elapsed values for each visible row? The latter requires a new periodic-update and power policy.
2. Does Reset preserve the optional label? I recommend yes; changing the answer alters transition semantics, tests, and detail copy.
3. Is adding exported Room schemas plus an automated migration-test lane acceptable in this change, or should the project instead require instrumented/device upgrade evidence for 29-to-30? A mapping-only test should not be an option.
4. Should an Add action return the new ID and immediately open detail for naming, or remain on the list as the plan currently implies? This changes the creation API and navigation tests, though not the one-tap creation lock.
