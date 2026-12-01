---
agent: cursor-kimi
model: kimi-k3-max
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
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchIntents.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchTransitions.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchLayoutRules.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchNotification.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchBootClearCoordinator.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchBootClearGate.kt
  - app/src/main/java/com/elroi/lemurloop/data/stopwatch/AndroidStopwatchSessionShade.kt
  - app/src/main/java/com/elroi/lemurloop/data/stopwatch/StopwatchNotificationHelper.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/entity/StopwatchSessionEntity.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/dao/StopwatchSessionDao.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/AppDatabase.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchDataWiper.kt
  - app/src/main/java/com/elroi/lemurloop/domain/repository/StopwatchRepository.kt
  - app/src/main/java/com/elroi/lemurloop/service/StopwatchSessionService.kt
  - app/src/main/java/com/elroi/lemurloop/receiver/StopwatchActionReceiver.kt
  - app/src/main/java/com/elroi/lemurloop/receiver/BootReceiver.kt
  - app/src/main/java/com/elroi/lemurloop/di/AppModule.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/StopwatchViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/Screen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/HomeTab.kt
  - app/src/main/java/com/elroi/lemurloop/ui/MainScreen.kt
  - app/src/main/java/com/elroi/lemurloop/MainActivity.kt
  - app/src/main/AndroidManifest.xml
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchControllerTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchNotificationIdTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/StopwatchIntentsTest.kt
  - app/src/test/java/com/elroi/lemurloop/HebrewResourceParityTest.kt (existence only, via ls)
  - docs/superpowers/specs/2026-11-30-stopwatch-design.md
  - docs/agents/ARCHITECTURE.md (Stopwatch section)
  - known_bugs.md (grep for stopwatch)
  - git log / git status at baseline
---

# Multi-stopwatch plan review — cursor-kimi Stage 1 pass

**Recommendation: adopt with amendments.** The plan's architecture is the right shape —
pure per-session transitions, a single Mutex controller as the sole mutation path, a pure
`StopwatchShadePolicy`, one shared shade on id 223, list UI plus a detail route. Every
product lock is honored on paper. But the plan has one concrete data-corruption trap in
its own Task 1–2 spec, one verification claim that cannot execute on this repo's test
infrastructure, one underspecified shade behavior for the multi-Running case, and two
seeding paths that can violate the "always ≥1 row" lock. All are fixable with the
amendments below; none requires reopening the product locks.

## Reasoning

### What I verified about the baseline (ground truth)

- Singleton persistence [verified]: `StopwatchSessionEntity` hardcodes
  `id = SINGLETON_ID = 1`; the DAO's `observe`/`get` default to id 1; the repository maps
  a missing row to `StopwatchSession.idle()`.
- Room is at version 29 [verified]: `stopwatch_session` was created by `MIGRATION_28_29`
  with `id INTEGER NOT NULL PRIMARY KEY` (no AUTOINCREMENT), `phase`, `accumulatedMillis`,
  `runStartedElapsedRealtime`, `lapsText`. The plan's "v29 → v30 / `MIGRATION_29_30`" is
  consistent. Migrations are registered in exactly one place, `AppModule.addMigrations`;
  the version lives in `@Database`; there is no third registry.
- The controller is a process singleton with a `Mutex`, and is genuinely the sole
  mutation path [verified]: UI (`StopwatchViewModel`), shade actions
  (`StopwatchActionReceiver`), boot (`StopwatchBootClearCoordinator` → `forceClear`),
  wipe (`StopwatchDataWiper` → `clearForWipe`) all go through it. The plan preserves this.
- Shade mechanics [verified]: `AndroidStopwatchSessionShade.sync(session)` starts the
  foreground service (FGS) on Running, stops FGS + posts a plain ongoing notification on
  Paused, cancels on Idle. Notification id 223 / channel `stopwatch_session` are locked by
  `StopwatchNotificationIdTest`. FGS type is `specialUse` with the manifest
  `PROPERTY_SPECIAL_USE_FGS_SUBTYPE` property — no new FGS type is needed for multi.
- `StopwatchSessionService.onStartCommand` reads the **singleton** repository
  (`repository.get()`), stops itself unless that session is Running, and **builds the
  notification itself** via `StopwatchNotificationHelper.build(context, session, now)`
  [verified]. This is the piece the plan's Task 3 mentions only as "service/receiver" in
  the file map.
- Boot semantics [verified]: `StopwatchBootClearCoordinator` dedups by
  `Settings.Global.BOOT_COUNT` with a 120 s fresh-boot fallback; `TIME_SET` only refreshes
  the Running notification's wall-clock `when`. Both are count-agnostic, so "many Running
  rows" needs no gate change — the plan's persona review says this correctly.
- Deep link [verified]: content tap → `MainActivity` nonce → `MainScreen` navigates to
  `Screen.Stopwatch.route`. The lock "deep link → list tab, not a specific id" is
  satisfied by the existing mechanism with no changes.
- Test infrastructure [verified]: `app/src` contains only `main` and `test`; **there is no
  `androidTest` directory at all**. AGENTS.md states tests are JVM-only.
  `HebrewResourceParityTest` exists in `app/src/test`.
- The V1 spec (`docs/superpowers/specs/2026-11-30-stopwatch-design.md`) explicitly locked
  "no multiple stopwatches" as out of scope [verified]. The new plan legitimately
  supersedes that lock; the old document will contradict the code until marked superseded.

### Where the plan is strong

- `StopwatchShadePolicy` as a pure function `List<StopwatchSession> → ShadeView` is the
  right extraction; it matches how the rest of `domain/stopwatch` is built (pure
  transitions, thin Android shell) and makes the "exactly one non-idle" gate table-testable.
- "After mutations: `shade.sync(sessions)` with the full list" is the correct rule; the
  most likely multi-stopwatch bug (syncing only the mutated session) is pre-empted.
- Behavior locks in Task 2 (Mutex, refuse missing id, delete-last reseed, boot clear →
  seed one idle) map cleanly onto the verified controller structure.
- Keeping id 223, `specialUse`, the existing tab deep link, and the boot coordinator
  avoids every device-verified gotcha recorded in `ARCHITECTURE.md` (G1–G4, same-boot
  `BOOT_COMPLETED` redelivery).
- The PR sequence is sane, and Task 5 carries the repo's local-preview-before-PR gate.

## Findings (ordered by severity)

### F1 — Task 1–2 spec has a concrete identity-loss trap in `reset` / `play(Idle)` / `reconcile` (high)

The plan says "pure per-session `StopwatchTransitions` unchanged" and "`StopwatchSession`
gains `id: Long`, `label: String?`, `sortOrder: Int`". Those two sentences collide in the
verified code:

- `StopwatchTransitions.reset()` returns `StopwatchEdit.Applied(StopwatchSession.idle())`
  [verified — `StopwatchTransitions.kt`]. A fresh `idle()` has no `id`/`label`/`sortOrder`.
- `play()` from `Idle` constructs a brand-new `StopwatchSession(...)` rather than
  `session.copy(...)` [verified]. Same problem.
- `reconcile()` returns `forceClear(session)` = `StopwatchSession.idle()` [verified].
- The controller persists `result.session` verbatim [verified — `StopwatchController.kt`
  `mutate`], and with multi-row the entity mapping must use `session.id` instead of the
  hardcoded `SINGLETON_ID` [verified — `StopwatchSessionEntity.fromDomain` today].

Concrete failure: user resets a labeled stopwatch (id 7, label "Mile") → transition emits
`idle()` with default id (0 or whatever the default is) → controller upserts → Room sees
id 0 with `@PrimaryKey(autoGenerate = true)` and **inserts a new row** instead of
replacing row 7. Row 7 stays Running/Paused in the table; a phantom idle row appears; the
label is lost. Same trap fires on `play` from Idle and on any `reconcile` that clears a
corrupt row. Likelihood is high — an implementer following "transitions unchanged" and
"controller upserts the result" lands here directly.

Amendment A1 (replacement rule): **identity fields are never constructed by transitions.**
Either (a) transitions stay timing-only and the controller wraps every `Applied` with
`session.copy(id = original.id, label = original.label, sortOrder = original.sortOrder)`
before upsert, or (b) `reset`/`play`/`forceClear` are rewritten to
`session.copy(phase = Idle, accumulatedMillis = 0, runStartedElapsedRealtime = null, laps = emptyList())`.
Pick (b) for purity, and add a Task 2 test: `reset_preservesIdLabelAndSortOrder`. Also
state the product rule explicitly (reset clears time and laps, keeps the card and its
label) — see Q1.

### F2 — The plan's migration verification claim is not executable on this repo (high)

Persona/QA section locks "JVM locks for … migration singleton→row"; Task 1 asks for a
"migration unit or mapping test that singleton-shaped legacy columns map to first row".
[Verified] there is no `androidTest` source set; Room's `MigrationTestHelper` is
instrumented-only, and there is no Robolectric dependency. As written, the promised test
cannot exist. Either the implementer silently downgrades to a mapping test (the actual
SQL — the risky part — goes untested and the plan looks greener than it is), or they add a
heavy test dependency nobody approved.

Two sub-points make the SQL itself the riskiest artifact in the plan:

- SQLite cannot `ALTER` a primary key. Moving `id` from `INTEGER PRIMARY KEY` to
  `INTEGER PRIMARY KEY AUTOINCREMENT` requires table recreation (create new →
  `INSERT … SELECT` → drop → rename). The plan's "recreate or `ALTER`" understates this:
  only recreate delivers the stated schema. (AUTOINCREMENT is also unnecessary —
  `INTEGER PRIMARY KEY` already auto-assigns `max+1`; same-boot id reuse is not a
  scenario here. Keeping it is harmless but must match the entity exactly.)
- With `exportSchema = false` [verified in `@Database`], Room still validates the migrated
  table against entity expectations at first open; a hand-written `CREATE TABLE` that
  diverges in nullability/defaults/PK crashes with "Migration didn't properly handle" —
  on every user's device, on a table that lives next to their alarms.

Amendment A2: (i) mandate recreation, not "recreate or ALTER"; (ii) write the `CREATE
TABLE` to match the new entity field-for-field and say so in the task; (iii) reclassify
migration verification honestly: JVM tests cover entity↔domain mapping and policy;
the 29→30 upgrade is verified by a named device/emulator check (install v29 build, run a
session with laps, upgrade, open: row preserved as first row, label null, no crash), added
to the Task 8 smoke list; (iv) if automated coverage is wanted, say "add Robolectric or
`room-testing` + `androidTest`" as an explicit, justified dependency decision — do not
smuggle it in as a "unit test".

### F3 — The multi-Running shade content model is unspecified (medium-high)

The product lock says "status-only" when not exactly one non-idle; Task 3 says "summary
lines", "labeled or elapsed-only", "truncate summary when many". What it never says: while
two or more sessions are Running, **does the shade show live elapsed times, and if so,
how?** The V1 mechanism was `setUsesChronometer(true)` anchored with wall-clock `setWhen`
[verified in `StopwatchNotificationHelper.build`] — a chronometer can track exactly one
session. For N>1 the choices are: (a) static text with snapshot elapsed (goes stale the
moment it posts, while an FGS makes the notification look alive — wrong times on the
user's shade until the next mutation); (b) chronometer for one session (misleading); (c)
per-second reposting (battery/notification spam); (d) summary without elapsed
("2 stopwatches running", tap to open). The plan picks none. "Green build, wrong shade" is
exactly the silent-failure shape this repo's rules warn about.

Amendment A3: lock option (d) as the default in Task 3 — when `actionTargetId == null`,
the shade carries **no per-session elapsed** (label + state, or a count line), no
chronometer; snapshot-elapsed or earliest-start chronometer may only enter via the same
founder mockup gate that governs card chrome. Add policy tests asserting "no chronometer /
no elapsed text when >1 non-idle".

### F4 — The "always ≥1 row" lock has two uncovered paths: fresh install and post-wipe (medium)

Task 2 covers delete-last reseed, and Task 1 names an `ensureSeeded()` helper "used by
controller" — but never says *when it runs*. Two verified paths empty the table without
deleting rows one by one:

- `clearForWipe()` stops the shade and calls `repository.clear()` [verified —
  `StopwatchDataWiper`/`StopwatchController`]. Task 2's own behavior lock is "wipe stops
  shade then clears" — no reseed. Concrete failure: Settings → wipe all data → open
  Stopwatch tab → empty `LazyColumn`, violating the lock until something else seeds.
- Fresh install: the table starts empty; the V1 safety net (`repository.observe()`
  substituting `StopwatchSession.idle()` for a missing row [verified in
  `StopwatchRepositoryImpl`]) disappears in the multi-row mapping. If nothing calls
  `ensureSeeded()` before first composition, first-time users see a blank tab.

Amendment A4: name the seeding triggers explicitly — `softRestore()` runs
`ensureSeeded()` first (covers fresh install and every tab open, since the ViewModel's
`init` calls `softRestore()` [verified in `StopwatchViewModel`]); `forceClear()` and
`clearForWipe()` re-seed one idle unnamed before returning. Add tests:
`clearForWipe_leavesOneIdleRow`, `softRestore_emptyTable_seedsOneIdle`.

### F5 — The FGS service still speaks singleton, and Task 3 doesn't say who rewrites it (medium)

[Verified] `StopwatchSessionService` injects `StopwatchRepository`, calls `get()` (which
post-multi no longer exists in that form), stops itself unless the one session is Running,
and builds the notification from a single session. After Task 1 this file does not
compile, so the work is forced — but it is unplanned work: the implementer must invent the
"any Running" guard and, more importantly, decide where notification construction lives.
If the service keeps self-building from "the first Running row" while
`StopwatchNotificationHelper` posts list-driven summaries for Paused, the two shade
surfaces diverge (different copy for the same state).

Amendment A5: Task 3 explicitly includes: service guard becomes "any session Running"
(policy-driven), and **one shared builder** renders `ShadeView` → `Notification`, used by
both the service (Foreground mode) and the helper (PausedOngoing mode). Also update
`refreshRunningNotificationWhen()` (TIME_SET) to refresh when *any* session is Running —
the plan lists the method in Task 2 but never gives its multi semantics.

### F6 — PR 1's "temporary adapter" is undefined (low-medium)

PR 1 allows "shade still works for 'primary'/first Running if needed via temporary
adapter". "Primary" has no definition (first by `sortOrder`? lowest id?), and an
ill-defined facade is where singleton assumptions leak back in. In practice PR 1 ships no
creation UI, so at most one row exists and the risk is latent, not active.

Amendment A6: prefer the plan's own alternative — fold the shade change into PR 1 (it is
small: policy + two call sites + service guard). If an adapter is truly needed, define it
as "first by `sortOrder`, no action buttons when >1 non-idle" and delete it in PR 2 in the
same diff that wires `sync(list)`.

### F7 — Documentation supersession is incomplete (low)

Task 7 updates `ARCHITECTURE.md` but not: (a) the V1 spec, which will keep asserting "no
multiple stopwatches" to every future agent that reads it as ground truth; (b) `AGENTS.md`,
which states "Room `AppDatabase` (version 29)" and describes the stopwatch as a singleton
in its Architecture summary. This repo's agents treat committed docs as shared memory;
stale contradictions here are how the next plan gets mis-briefed.

Amendment A7: Task 7 also marks `2026-11-30-stopwatch-design.md` as superseded by the new
spec (one-line header), updates the AGENTS.md stopwatch bullets and Room version, and
re-points the `ARCHITECTURE.md` spec link.

## Risks and unknowns

- **Risk to my own F1:** if the plan author intended `id`/`label`/`sortOrder` to live only
  on the entity and never on the domain `StopwatchSession` (a wrapper type like
  `StopwatchEntry(session, meta)`), the trap vanishes — but the plan literally says
  "`StopwatchSession` gains `id: Long`", so I judge the literal reading.
- **Chronometer anchoring after soft restore** [verified V1 behavior]: `setWhen` is derived
  from elapsed at build time. For the single-Running multi case this still works; for the
  `PausedOngoing` aggregate nothing changes. No new risk beyond F3.
- **PendingIntent reuse across action targets** (request codes 2231–2234 with
  `FLAG_UPDATE_CURRENT` + immutable [verified]): target switching updates extras correctly
  because every mutation re-posts the notification. I found no defect here, but the
  `stopwatchId` extra wiring deserves one Task 3 test (`action_intent_carriesTargetId`).
- **Background FGS starts**: shade Resume → `startForegroundService` from a broadcast
  receiver is device-verified working in V1 (notification interaction exemption) and multi
  does not change that path. The latent V1 edge (TIME_SET refresh from `BootReceiver`
  after a process death, when no FGS is actually running) predates this plan and is
  unchanged by it; noting it so it isn't attributed to multi later.
- **Battery/perf**: one shared frame tick while any card is Running and composed (Task 5)
  matches V1 cost. Fine.
- **Route coexistence** of `stopwatch` and `stopwatch/{id}` is safe with exact pattern
  matching; on the detail destination `showsHomeBar` returns false, so the home bar hides
  there — presumably intended, worth one line in the detail-screen task.

## What I would need to be wrong

- F1: the identity fields never land on the domain session (contradicting the plan text),
  or the controller already re-attaches identity in a draft I haven't seen. Then the trap
  is a wording issue, not a defect.
- F2: the team privately intends migration verification to be manual and treats "JVM
  lock" as loose language. The colliding-migration lesson in `ARCHITECTURE.md` exists
  precisely because migration claims were once trusted without execution, so I read the
  plan strictly.
- F3: "status-only" was always meant as "no elapsed at all when >1 non-idle", in which
  case "labeled or elapsed-only" copy needs deleting rather than a new lock — same
  amendment, smaller delta.
- Overall: if every amendment lands, my residual objection is nil — the plan's skeleton
  (pure policy, Mutex controller, shared shade, list UI) matches the codebase's proven
  shape, and I found no conflict with any product lock.

## Open questions for the human

1. **Reset semantics:** does Reset on a card keep the card and its label (my assumption —
   mirrors V1 "clears time and all laps → Idle" and the ≥1-row model), or should it also
   clear the label? This changes Task 2's tests and A1's wording.
2. **Multi-Running shade copy:** lock "no per-session elapsed when >1 non-idle" (my A3
   default), or does the founder want snapshot times / earliest-start chronometer despite
   staleness? This sets Task 3's scope and whether the shade joins the mockup gate.
3. **Migration test investment:** accept device-verified-only for 29→30 (my A2 default),
   or approve Robolectric/`room-testing` as a new test dependency for automated migration
   coverage? This is a dependency decision the repo rules reserve for explicit choice.

---

*Independence note: search results surfaced a prior fan-out folder
(`docs/product/research/xtreme-stopwatch-plan/`, the V1 singleton round). I did not open
any `*-s1-*.md` / `*-s2-*.md` file or that folder's artifact files; the V1 spec and the
shipped code were my only sources of product truth.*
