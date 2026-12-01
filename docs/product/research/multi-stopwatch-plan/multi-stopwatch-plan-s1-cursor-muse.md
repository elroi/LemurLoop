---
agent: cursor-muse
model: muse-wonder-1.0-high
stage: 1
task_id: multi-stopwatch-plan
date: 2026-12-01
baseline_commit: 20ee94b7d5f1afc7d9725365e8e9d61fbb4833a1
independence: compromised — did not open any Stage 1 pass for this task; a filename glob and one repo-wide search surfaced two one-line snippets from a predecessor task's research files (about the absence of Robolectric); no peer reasoning for this task was consulted and every fact relied on below was re-verified directly in code/catalog files listed here
inputs_consulted:
  - tmp/.multi-agent-convergence-protocol.md
  - ARTIFACT PLAN embedded in the task prompt (Composer / Auto multi-stopwatch list plan)
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchModels.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchController.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchTransitions.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchSessionShade.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchIntents.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchNotification.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchLayoutRules.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchBootClearCoordinator.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchBootClearGate.kt
  - app/src/main/java/com/elroi/lemurloop/domain/repository/StopwatchRepository.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/entity/StopwatchSessionEntity.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/entity/TimerEntity.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/dao/StopwatchSessionDao.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchDataWiper.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/AppDatabase.kt
  - app/src/main/java/com/elroi/lemurloop/data/stopwatch/AndroidStopwatchSessionShade.kt
  - app/src/main/java/com/elroi/lemurloop/data/stopwatch/StopwatchNotificationHelper.kt
  - app/src/main/java/com/elroi/lemurloop/service/StopwatchSessionService.kt
  - app/src/main/java/com/elroi/lemurloop/receiver/StopwatchActionReceiver.kt
  - app/src/main/java/com/elroi/lemurloop/receiver/BootReceiver.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/StopwatchViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/Screen.kt
  - app/src/main/java/com/elroi/lemurloop/di/AppModule.kt
  - app/src/main/java/com/elroi/lemurloop/AndroidManifest.xml
  - app/src/main/res/values/strings.xml
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchControllerTest.kt
  - app/src/test/java/com/elroi/lemurloop/data/local/entity/StopwatchSessionEntityMappingTest.kt
  - gradle/libs.versions.toml
  - docs/agents/ARCHITECTURE.md
---

# Multi-stopwatch list plan — Stage 1 review (cursor-muse)

## Recommendation

**Adopt with amendments.** The plan's direction — multi-row Room table, id-scoped controller behind the existing Mutex, pure shade policy, one shared shade on notification id 223, list plus detail — is the right evolution of the shipped singleton and respects every product lock. But the plan as written is not executable without the implementer silently inventing behaviour in at least four load-bearing places: identity preservation in the "unchanged" transitions, what the foreground service (FGS) actually displays, how the 29→30 migration can physically produce an `AUTOINCREMENT` key, and how the always-≥1-row invariant is seeded. Each of those has a concrete wrong-outcome path against the checked-in code (below). Fold the amendments in §Amendments into Tasks 1–3 before Task 0 is declared done; none of them reopen a product lock.

## Reasoning — what the plan gets right, verified

- Baseline shape matches the plan's premise. [verified] `StopwatchSession` has no id/label/sortOrder (`StopwatchModels.kt`); the entity hard-codes `SINGLETON_ID = 1` and `fromDomain` always writes it; the Data Access Object (DAO) queries `WHERE id = :id` with that default (`StopwatchSessionDao.kt`). Singleton is real, not documentation drift.
- Notification id 223, channel `stopwatch_session`, and the exclusion note are as the plan states (`StopwatchNotification.kt`) [verified]. Keeping 223 for the shared shade is consistent.
- Room is at version 29 with `MIGRATION_28_29` creating `stopwatch_session`, registered in exactly two places I could find: the `@Database(version = 29)` annotation and the `addMigrations(...)` list in Dependency Injection (DI) (`AppModule.kt`) [verified]. The plan's "register in all three sites (version, migrations list, DI if any)" hedges a third site that does not obviously exist — see Finding 3.
- The boot story the plan must extend is real and delicate [verified]: `BootReceiver` routes `BOOT_COMPLETED` to `StopwatchBootClearCoordinator`, which clears at most once per `BOOT_COUNT` and deliberately skips same-boot redelivery so Soft restore survives force-stop (`StopwatchBootClearGate.kt`, `docs/agents/ARCHITECTURE.md` Stopwatch section). The plan correctly identifies multi-row Soft restore and boot reseed as reliability-critical.
- The controller is a process singleton with one Mutex and is the sole mutation path for user interface (UI), shade actions, boot clear, and wipe (`StopwatchController.kt` doc comment) [verified]. Id-scoping its methods is the correct seam; a second mutation path would be the wrong design.
- The plan's insistence on a pure `StopwatchShadePolicy`, Test-Driven Development (TDD) ordering, Hebrew strings in all three `values*` folders, and the local-preview gate before committing the UI pull request (PR) all match repo rules and the existing test layout (`StopwatchControllerTest` with fakes, no mocking framework needed for the controller) [verified].

## Findings

Severity order. Every claim is marked; failure stated as state → wrong outcome.

### F1 (high) — "Pure per-session `StopwatchTransitions` unchanged" is false once the session gains identity fields

The plan's Architecture line says `StopwatchTransitions` stays unchanged, and Task 1 adds `id`, `label`, `sortOrder` to `StopwatchSession`. But `play` from Idle and `reset` construct a brand-new `StopwatchSession(...)` / return `StopwatchSession.idle()` rather than `copy(...)` (`StopwatchTransitions.kt`: `play`, `reset`, `forceClear`) [verified]. `pause` and `lap` use `copy` and would survive; `play`/`reset`/`forceClear` would silently drop id, label, and sortOrder.

Concrete failure: user names a stopwatch "Pasta", pauses, taps Reset on the card → `reset(id)` applies `Transitions.reset` → row is upserted as an unnamed idle session with whatever default id the new object carries (0 under an autoGenerate scheme) → the named row is orphaned or overwritten and the list shows an unnamed card, or a second row appears. This is exactly the repo's known silent-`copy(...)`-drop failure class (the creation-UI save-builder gotcha in `AGENTS.md`). The plan's Task 2 test list ("setLabel blank→null") never tests label/id survival across play-after-idle, reset, or forceClear, so this ships green.

### F2 (high) — The FGS itself reads the singleton; Task 3 rewires the shade interface but never rewrites the service's data source

`StopwatchSessionService.onStartCommand` does `runBlocking { repository.get() }` and builds the foreground notification from that one session, stopping itself if it is not Running (`StopwatchSessionService.kt`) [verified]. The plan changes `StopwatchSessionShade.sync(session)` to `sync(sessions: List<...>)` and updates `AndroidStopwatchSessionShade` / `StopwatchNotificationHelper`, but the File map mentions "service/receiver" only as a trailing word and no task produces the service change.

Concrete failure: two stopwatches Running → controller calls `shade.sync(list)` → shade starts the service → service re-reads a single row (which row is undefined once `get()` becomes `get(id)`) and either `stopSelf()`s because that row is Paused (killing the FGS while another watch runs — the exact thing the shared-shade lock forbids) or posts a one-watch chronometer notification that the next `sync(list)` overwrites, flip-flopping. The plan's JVM policy tests cannot catch this; only the listed device smoke would, late.

Related undefined behaviour in the same task: with ≥2 Running, a single notification chronometer can only count from one `when`. The plan never says whether the FGS notification shows counts only, the earliest runner's chronometer, or something else. Left unspecified, an implementer will reuse `build(...)`'s `setUsesChronometer(true)` path with an arbitrary session and the shade will display one watch's elapsed labelled as if it were the stopwatch. That is a silent-substitution failure: a green-looking shade stating a wrong time.

### F3 (high) — Migration 29→30 as worded cannot produce its own schema, and there is no test harness that would catch a bad one

Plan: "recreate or `ALTER` table … `id` INTEGER PK AUTOINCREMENT; add `label` TEXT NULL; add `sortOrder` INTEGER NOT NULL; copy existing row id=1 if present". SQLite `ALTER TABLE` cannot change a primary key into `AUTOINCREMENT`, and cannot add a `NOT NULL` column without a default [verified — SQLite semantics; the existing table was created as `` `id` INTEGER NOT NULL, PRIMARY KEY(`id`) `` in `MIGRATION_28_29`, `AppDatabase.kt`]. So "recreate or ALTER" are not interchangeable options: only recreate (new table, copy, drop, rename) yields the stated schema, and recreate must also preserve the `sqlite_sequence` high-water mark or reseeded rows can reuse ids (see F5).

Blast radius if the hand-written `CREATE TABLE` disagrees with the Room-generated schema: Room validates the identity hash on database open, and this is the app's only database (`alarm_pal_db`, alarms + timers + stopwatch) [verified `AppModule.kt`]. State → outcome: user upgrades with a running stopwatch → identity mismatch throws on first open → alarms and timers break too, not just the stopwatch tab.

There is no safety net today: `exportSchema = false`, no `room-testing` artifact, no Robolectric in the version catalog (`gradle/libs.versions.toml`) [verified], and tests are JVM-only under `app/src/test`. The plan's "migration unit or mapping test that singleton-shaped legacy columns map to first row" would test the entity mapper (already covered in style by `StopwatchSessionEntityMappingTest`) and would pass even with broken migration Structured Query Language (SQL). The real check — install v29 build, create data, install v30 build over it — appears nowhere in Task 8.

### F4 (high) — Always-≥1-row has no owner on the read path; an unseeded empty table produces a broken first tap

Current singleton behaviour hides this: repository `observe()`/`get()` map a missing row to `StopwatchSession.idle()` (`StopwatchRepositoryImpl.kt`) [verified], so the UI always has a session. In multi-row form an empty table maps naturally to an empty list. The plan says `ensureSeeded()` is a "create helper used by controller" but never states who calls it, when, relative to `observeAll()` emission, or what id an unpersisted seed would carry.

Concrete failure: fresh install (migration 28→29 created an empty table; no row ever written) → list ViewModel collects `observeAll()` → emits `emptyList()` before any seeding runs → either a blank tab (violating "never leaves a blank tab") or an ephemeral idle card with placeholder id 0 → user taps Play → `play(0)` → controller "refuse missing id" (plan's own lock) → Start button visibly does nothing. The same hole opens after `clearForWipe()` (which the plan keeps as shade-stop + clear) and between `delete(last)` and its reseed if those are two separate DAO calls interrupted by process death. Seeding must be a repository/DAO transaction, invoked before the UI's `ready` flag can enable controls — the plan's `ready` field exists (`StopwatchUiState.ready` today [verified]) but Task 5 never ties it to seeding.

### F5 (medium-high) — Shade action addressing: extras are not PendingIntent identity, and the stale-action case is unlocked

Today `actionPendingIntent` builds broadcast PendingIntents with fixed request codes 2231–2234 and action-only intents (`StopwatchNotificationHelper.kt`) [verified]. Android PendingIntent identity ignores extras. The plan adds a `stopwatchId` extra "when single-target" but locks nothing about: (a) a notification posted by the old app version (no extra) tapped after upgrade; (b) an action tapped after its target was deleted/reset but before the shade re-posted; (c) how the receiver distinguishes "extra absent" from "id 0".

If the implementer defaults a missing extra to the first non-idle row (the tempting adapter), state → outcome: user pauses watch A from the shade, deletes A in-app, old notification still visible → tap Resume → resumes watch B. Wrong watch, no error. The plan's "refuse missing id" covers the controller, not the receiver's defaulting choice. Also, the "must not paint into a corner" lock for future per-stopwatch notifications needs one sentence the plan omits: per-watch PendingIntents will need a per-watch data Uniform Resource Indicator (URI) (e.g. `lemurloop://stopwatch/{id}`), because request-code-plus-extra cannot address unbounded ids. Without noting it, someone will later "extend" the fixed 2231–2234 scheme and collide.

One more unlocked sub-case in the same area: shade actions for exactly-one-non-idle must be phase-correct and cap-correct. Current helper shows Pause+Lap while Running (Lap omitted at `MAX_LAPS`), Resume+Reset while Paused [verified]. Task 3's `ShadeView` specifies `actionTargetId` but no action set; a table-driven policy test that only asserts the target id will pass a shade that offers Lap on a Paused watch (silently Refused by `Transitions.lap`) or Reset on a Running watch (silently Refused by `Transitions.reset` — reset is Paused-only [verified]).

### F6 (medium) — PR 1's "temporary adapter" can merge a state that violates the headline lock, with undefined "first"

PR sequence item 1 allows shade to keep working for the "'primary'/first Running" via a temporary adapter if merging PR 1 alone. "First" is undefined until `observeAll()` ordering is locked (Task 1 never specifies `ORDER BY sortOrder, id` on the DAO query — current DAO has no multi-row query at all [verified]). If PR 1 merges, the shipped app can show one watch's shade while another runs — a silent lock violation that a later PR "fixes", with no test marking the interim state as known-broken. Either PR 1 must be unmergeable alone (stacked PRs / feature flag) or the adapter must be deleted in the same PR; the plan should say which. This is a process gap, but it is exactly how interim adapters become permanent.

### F7 (medium) — Detail route: missing-id, delete-while-viewing, and Long-argument mechanics are unspecified

Task 6 proposes `Screen.StopwatchDetail("stopwatch/{id}")`. Existing typed routes in this codebase (`Screen.TimerFocus`, `Screen.AlarmDetail`) each carry a `createRoute` and, for AlarmDetail, an explicit `arguments` list [verified `Screen.kt`]. The plan names no `NavType.Long` argument declaration, no behaviour when the id does not exist (deep link after wipe; delete from within detail; reseed replacing the viewed id), and no rule that Delete pops the back stack before the reseeded row emits. Failure: user deletes the last stopwatch from detail → reseed inserts a new id → detail ViewModel filtering `observeAll()` for the old id emits nothing forever → dead screen with controls bound to a missing id (every tap Refused, silently). Also unaddressed: Task 4's keep-screen-on rule (`anyRunning`) and the frame tick are specified only for the list; a user who opens detail on the sole Running watch gets neither unless Task 6 inherits them, which the plan does not state.

### F8 (medium) — `create()` contract is too thin to build the UI on

Task 2 lists `create()` with no return value and Task 1's `upsert` with no id semantics. The UI needs the new row's id (LazyColumn keys, scroll-to-new, possible rename affordance) and the repository needs a rule for id allocation (autoGenerate sentinel 0, following the `TimerEntity` `@PrimaryKey(autoGenerate = true) val id: Long = 0` precedent [verified]) versus max+1 under the controller Mutex. Only the controller holds the Mutex; if any future caller (wipe, boot, a widget) creates rows through the repository directly, max+1 races. Lock: creation only via controller, `create(): Long` returning the persisted id, `sortOrder = max+1` computed inside the same transaction. The plan also never locks DAO ordering; add `ORDER BY sortOrder ASC, id ASC` to `observeAll()` and a test with out-of-order insertion.

### F9 (low-medium) — Label and summary text rules stop one step short of implementable

Plan locks: blank→null, elapsed-only display when unnamed. Not locked: trimming (`"  Pasta  "` stored verbatim?), single-line enforcement (a newline in a label lands in the notification summary and card), maximum length, and the exact summary format when many ("truncate summary when many" is not a rule). A testable replacement exists cheaply: counts-first summary (`2 running · 1 paused`) plus at most the first two non-idle by sortOrder, named or elapsed-only. Similarly, card controls: "default full set including Lap" must be read as the existing phase-gated sets (Idle: Start; Running: Pause+Lap; Paused: Resume+Reset [verified in `StopwatchScreen.kt`]) — if the mockup gate renders Reset while Running, the button is a silent no-op (F5's refusal problem on the card). State this in Task 5 so the mockup gate cannot accidentally lock dead buttons; the gate may move Lap's chrome, not make Refused actions tappable.

Also noted, not a defect: `refreshRunningNotificationWhen()` (Time Zone/time-set path via `BootReceiver` [verified]) is carried into Task 2's produce list with no multi-row semantics. One line suffices: on time-set, `shade.sync(list)` iff any Running; Paused elapsed values are monotonic-based and need no refresh.

## Amendments (concrete replacement rules to fold into the plan)

1. **Task 1/2 — Transitions identity rule.** Replace "pure per-session `StopwatchTransitions` unchanged" with: every `StopwatchEdit.Applied` result must preserve `id`, `label`, `sortOrder` of its input; implement `play`/`reset` via `copy` or re-attach identity in the controller. Add tests: `reset_afterPause_preservesIdLabelSortOrder`, `play_fromIdle_preservesLabel`, plus entity round-trip with label/sortOrder (extending `StopwatchSessionEntityMappingTest` style). `forceClear` per-row in boot/wipe flows is superseded by Amendment 4.
2. **Task 3 — Service contract.** Add an explicit produce: `StopwatchSessionService.onStartCommand` builds from the full list via `StopwatchShadePolicy` (reads `observeAll().first()` or a repository `getAll()`), `stopSelf()` only when no Running row exists. Lock the Running-shade content rule before implementation — my recommendation: chronometer **off** and counts/title only when ≥2 non-idle; single-Running keeps today's chronometer. Whatever is chosen, write it as a policy field (`showChronometerForId: Long?`) so it is JVM-testable.
3. **Task 1 — Migration.** Delete "or ALTER". Specify table-recreate SQL (create `stopwatch_session_new` with `id INTEGER PRIMARY KEY AUTOINCREMENT`, copy with `sortOrder = 0` for the legacy row, drop, rename), preserving the id high-water mark. Name the exact registration sites: `@Database(version = 30)` and `MIGRATION_29_30` in `AppModule.addMigrations` (state that no third site exists, per verification, or name it). Add verification Task 8 cannot skip: build v29, run, create a Running stopwatch with laps; install v30 over it; row survives as first row. State plainly that JVM tests do not cover this. Fix the plan's "all three registration sites" wording so an implementer does not hunt for a phantom site or, worse, invent one.
4. **Task 1/2 — Seeding & atomicity.** Add repository contract: `observeAll()` never surfaces an unusable empty state to the UI — seeding happens in a `@Transaction` (`ensureSeeded()` called from controller init/`softRestore` before `ready`), `delete(id)` + last-row reseed is a single transaction, `forceClear`/wipe semantics are: boot → clear all + seed one idle in one transaction; wipe → clear all, and next `ensureSeeded` recreates the row (state which, and match `StopwatchDataWiperTest`). Tests: fresh-install first emission has exactly one persisted row with a real id; play on it Applies.
5. **Task 3 — Action addressing.** Lock: receiver treats missing `stopwatchId` extra as no-op (never defaults to another row); controller Refused/missing-id from a shade action is logged, not silent; `ShadeView` includes the phase- and lap-cap-correct action list, table-tested for (1 Running at lap cap), (1 Paused), (1 Running + 1 Paused → no actions). Add the one-line future-proofing note: per-watch notifications later must key PendingIntents by per-watch data URI, not request code.
6. **PR sequence.** PR 1 either does not merge alone (stack on PR 2) or deletes the temporary adapter in-PR; remove "'primary'/first Running" from mergeable scope, or mark it explicitly as a throwaway behind no release. DAO `observeAll()` gets `ORDER BY sortOrder ASC, id ASC` in Task 1 with a test.
7. **Task 6 — Detail.** Specify `navArgument` of type Long with `createRoute(id)`, missing-id → pop back to list (tested at ViewModel level: filter emits missing → one-shot navigation event or empty state that pops), Delete pops the back stack unconditionally, and detail inherits the any-Running keep-screen-on + frame tick rules. Thread navigation as a screen-level callback (`onOpenDetail: (Long) -> Unit`) from the nav graph, not a ViewModel navigation event, per repo UI rules.
8. **Task 2 — `create()` signature.** `suspend fun create(): Long` (persisted id), allocation inside the repository transaction; `sortOrder = COALESCE(MAX(sortOrder), -1) + 1` or equivalent, controller-only creation documented.
9. **Task 5 — Controls & text.** Phase-gated control sets identical in availability to today's `StopwatchControls`; the mockup gate may relocate Lap but may not render an action the domain would Refuse. Labels: trim, blank→null, single-line, and a stated max length (pick one in Task 0 spec; enforce in `setLabel`, test it). Shade summary format locked as counts-first with at most two named/elapsed entries in sortOrder order.

## Risks and unknowns (including to this recommendation)

- The amendments assume the detail screen is wanted in v1 at all. The product locks require rename/laps/delete somewhere; the plan puts them on a detail route. If the founder would accept inline rename on the card, Task 6 shrinks — but laps already exist on today's single screen, so some surface must show them per watch. My recommendation keeps detail, but this is the largest scope chunk and the least lock-protected.
- I verified behaviour from code and docs, not by running the app or the test suite [unverified: runtime behaviour of FGS start from the shade receiver under Android 14+ background-start rules with multiple rows — no multi-row code exists yet, so this can only be settled by the Task 8 device smoke, which the plan does include].
- The chronometer-off recommendation for multi-Running (Amendment 2) is a judgement call; showing the longest-running watch's chronometer with its label is defensible. What is not defensible is leaving it unspecified.
- Migration risk assessment assumes no schema JSON is committed anywhere (`exportSchema = false` [verified]); if a schema snapshot exists outside the repo, the over-install smoke is still required but cheaper to write.

## What would need to be true for me to be wrong

- If the implementing agent treats the plan's Architecture slogans ("Transitions unchanged", "recreate or ALTER") as shorthand and independently derives copy-preserving transitions and a recreate migration with tests, Findings 1 and 3 become documentation nits rather than defects. The plan's own test lists, however, do not force that derivation — my position is that a plan whose tests pass under the broken reading is defective even if a strong implementer rescues it.
- If `StopwatchSessionService` were already list-aware, F2 collapses; it is not [verified above], but if the team considers the service an obvious part of "Android sync(list)" in Task 3, the amendment is one sentence rather than a new task.
- If Room in this project were configured with schema export or an instrumentation harness I failed to find in the catalog and `AppModule`, the migration-testing gap narrows. I checked the version catalog and test tree layout [verified]; a harness outside Gradle (manual checklist culture) would only partly substitute.

## Open questions for the human (answers change the work)

1. Multi-Running shade content: counts-only, or a labelled chronometer for one watch (which one)? This changes `StopwatchShadePolicy`'s output shape and the notification strings in all three locales.
2. May a Running stopwatch be deleted (from detail/card) without confirmation, and may Reset be offered anywhere other than Paused? Today's domain refuses Reset unless Paused; surfacing it elsewhere creates dead buttons.
3. Does tapping Add stay on the list (rename later via detail), or open detail for the new watch so it can be named immediately? Changes Task 5/6 wiring and the `create(): Long` consumption.
4. Label constraints: maximum length and whether labels are single-line — pick numbers in the Task 0 spec so `setLabel` can be tested.
5. Is the detail screen in v1 scope, or could rename/delete/laps live on an expanded card? This is the biggest remaining scope lever; the locks mandate the capabilities, not the route.

