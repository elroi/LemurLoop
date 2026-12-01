---
agent: claude
model: claude-sonnet-5
stage: 1
task_id: multi-stopwatch-plan
date: 2026-12-01
baseline_commit: 20ee94b7d5f1afc7d9725365e8e9d61fbb4833a1
independence: confirmed
inputs_consulted:
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchModels.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchController.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchSessionShade.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchNotification.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchLayoutRules.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchBootClearGate.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchBootClearCoordinator.kt
  - app/src/main/java/com/elroi/lemurloop/domain/repository/StopwatchRepository.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/entity/StopwatchSessionEntity.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/dao/StopwatchSessionDao.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchDataWiper.kt
  - app/src/main/java/com/elroi/lemurloop/data/stopwatch/AndroidStopwatchSessionShade.kt
  - app/src/main/java/com/elroi/lemurloop/data/stopwatch/StopwatchNotificationHelper.kt
  - app/src/main/java/com/elroi/lemurloop/service/StopwatchSessionService.kt
  - app/src/main/java/com/elroi/lemurloop/receiver/BootReceiver.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/HomeTab.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/Screen.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/AppDatabase.kt (version/migration list only)
  - app/src/main/java/com/elroi/lemurloop/di/AppModule.kt (stopwatch wiring section)
  - docs/agents/ARCHITECTURE.md (Database, Stopwatch sections)
  - docs/superpowers/specs/2026-11-30-stopwatch-design.md
  - docs/agents/OPEN-THREADS.md
  - .cursor/rules/ui-compose.mdc
  - .cursor/rules/planning-and-tdd.mdc
  - AGENTS.md / CLAUDE.md (project instructions)
  - app/src/test/java/com/elroi/lemurloop/domain/stopwatch/ (directory listing only, to confirm existing test file names)
  - git log -1, git branch -a (to confirm baseline and absence of a feature/multi-stopwatch branch)
  - Task text and embedded ARTIFACT PLAN as given in this prompt
---

## Recommendation

**Adopt with amendments.** The plan's architecture (multi-row Room + id-scoped controller + pure shade policy function + single shared notification) is the right shape and correctly keeps the existing `StopwatchTransitions` pure-domain logic untouched. But it has three concrete gaps that will produce wrong behavior if built as written — a silent empty-list bug on fresh installs, an underspecified and risk-prone Room migration, and scope creep (a whole new detail screen/route) that the product locks never asked for and that works against the "no per-id surfaces" spirit of the locks. None of these require reopening a product lock; all are fixable by amending the plan before Task 1 starts.

## Reasoning

### What's verifiably correct in the plan

- **The singleton-row claim is accurate** `[verified]`. `StopwatchSessionEntity` has `@PrimaryKey val id: Int = SINGLETON_ID` with `SINGLETON_ID = 1`, the DAO's `observe()`/`get()` always query `id = 1`, and `StopwatchRepository` exposes a single `Flow<StopwatchSession>` / `get(): StopwatchSession`, not a list. The plan's "multi-row Room + id-scoped controller" framing is the correct minimal change to the real shape of the code, not a guess.
- **Notification id 223 and FGS `specialUse` are accurate** `[verified]`. `StopwatchNotification.ID = 223`, and `StopwatchSessionService` uses `ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE` (never `dataSync`) on API 29+/34+. The plan's Task 3 instruction to "keep notification id 223" and never use `dataSync` matches what's already locked in code and in `ARCHITECTURE.md`.
- **The shade's three-mode shape (FGS / plain ongoing / cancelled) matches the current `AndroidStopwatchSessionShade.sync()`** `[verified]` — Running starts the FGS, Paused stops the FGS and posts a plain ongoing notification via `StopwatchNotificationHelper.postPaused`, Idle calls `stopAndCancel()`. Extending `sync()` to take `List<StopwatchSession>` and introducing a pure `StopwatchShadePolicy.evaluate()` ahead of the Android-aware shade is a sound way to keep the Android class thin, consistent with the existing split between `StopwatchTransitions` (pure) and `AndroidStopwatchSessionShade` (platform).
- **Migration mechanics (bump + migration + register all three)** are correctly described per `ARCHITECTURE.md`'s own "Database" section, which the plan's Task 1 explicitly echoes ("Follow ARCHITECTURE colliding-migration lesson").
- **`StopwatchActionReceiver` being `exported=false`** (noted in `ARCHITECTURE.md`'s device-smoke lessons, not in the plan) is not actually a problem for the plan's per-id action-intent design: `PendingIntent`s issued by the app's own notification actions resolve by explicit component, independent of the `exported` flag, which only gates other apps/components broadcasting directly. The plan doesn't need to address this, and doesn't claim otherwise.

### Gap 1 — fresh-install / empty-table path can leave the list with zero rows (correctness, high severity)

`[verified]` `StopwatchRepositoryImpl.get()`/`observe()` currently synthesize `StopwatchSession.idle()` **in memory** when the DAO returns null — they never write a row to `stopwatch_session`. There is no `RoomDatabase.Callback.onCreate` seeding a stopwatch row (checked `AppDatabase.kt`'s migration list and `di/AppModule.kt`'s stopwatch provider block; no seed callback exists), and `BootReceiver` only clears/reconciles existing rows — it never creates one. So on a fresh install (or any install where the user has never touched the Stopwatch tab), `stopwatch_session` can be a literally empty table.

The plan's migration task says "copy existing row id=1 **if present**" — correctly anticipating that the row may not exist — but the task breakdown never assigns anyone the job of calling `ensureSeeded()` when the post-migration table is still empty. `ensureSeeded()` is mentioned once, as a repository bullet in Task 1's "Produce" list, with no caller named in Task 1, 2, or 5 (ViewModel init, app startup, or a Room `onCreate`/`onOpen` callback). If nothing calls it, `observeAll()` emits an empty list for any user who never created a legacy singleton row, and the list screen renders zero cards — a direct violation of the locked "always ≥1 row" invariant, on exactly the population (fresh installs) most likely to hit it first.

**Concrete failure:** fresh install → open Stopwatch tab → `stopwatch_session` table is empty → `observeAll()` → `[]` → `StopwatchViewModel.UiState.sessions = emptyList()` → list renders with no Add-affordance-bearing row and no way to create the first stopwatch unless "Add" is independently wired to work from zero rows (also unspecified).

**Amendment:** Task 1 or Task 2 must explicitly own "ensure at least one row exists," called synchronously before the first `observeAll()` collection reaches the UI (e.g., in `StopwatchController` init or a `StopwatchViewModel.init` suspend call that awaits `ensureSeeded()` before exposing `sessions`), with a JVM test that starts from a genuinely empty DAO (not a post-migration single row) and asserts the first `observeAll()` emission is a one-element idle list.

### Gap 2 — the 29→30 migration is more invasive than "ALTER" and the plan hedges on it (correctness/reliability, medium-high severity)

`[verified]` The current entity's primary key is a **non-autoincrement** `Int` fixed at 1 (`@PrimaryKey val id: Int = SINGLETON_ID`). The plan's target schema wants `id INTEGER PK AUTOINCREMENT`, plus new `label TEXT NULL` and `sortOrder INTEGER NOT NULL` columns. Changing a column's autoincrement/constraint semantics is not expressible as a SQLite `ALTER TABLE ADD COLUMN` — SQLite's `ALTER TABLE` can only add nullable columns with a constant default, not retrofit `AUTOINCREMENT` onto an existing `INTEGER PRIMARY KEY`. The plan's own wording — "recreate or `ALTER`" — reads as leaving the harder path (create-new-table / copy / drop / rename, inside one `Migration.migrate()` body using raw SQL via `database.execSQL`) undecided, when in fact only the "recreate" branch is correct for the PK change; the `ALTER` branch is only valid for the two new columns, not the PK semantics. Because this collides with the repo's own documented lesson ("Two branches each adding a migration can collide on the same number... renumber on merge" — `ARCHITECTURE.md` Database section) and because this repo explicitly has multiple agents working in parallel worktrees (per `AGENTS.md`'s "Multiple agents, one repo" section), version 30 is not guaranteed to still be free when this PR lands.

**Concrete failure:** migration mis-specified as a same-table `ALTER TABLE stopwatch_session ADD COLUMN ...` without rebuilding the table → PK stays non-autoincrement `id=1` → `upsert()` on a second created stopwatch collides on `id`, Room's `OnConflictStrategy.REPLACE` (already used today, confirmed in `StopwatchSessionDao.upsert`) silently overwrites the first stopwatch's row with the second's data → "two stopwatches" is actually one row flapping between two states.

**Amendment:** Task 1 should explicitly spell out the migration as a create-copy-drop-rename sequence (or a destructive migration behind the known legacy-row backfill, which is safe here since there is at most one legacy row to preserve), and Task 1's acceptance criteria should include re-checking `AppDatabase.kt`'s current `@Database(version = ...)` value immediately before branching (not trusting the plan's hardcoded "29 → 30") given the documented collision history.

### Gap 3 — the detail route is scope the locks didn't ask for, and cuts against their own spirit (product/architecture, medium severity)

The product locks are explicit that the home surface is a **multi-card list with inline controls** and that there is **no drag reorder** and that **deep link / notification tap → list tab, not a specific id**. Nothing in the locks calls for a per-stopwatch detail screen. Yet the plan's Task 6 adds a new `Screen.StopwatchDetail("stopwatch/{id}")` route, a new `StopwatchDetailViewModel`, and moves rename + lap list + delete there — none of which the locks require, and the lock on "Optional labels" only requires *some* way to set a label, not a dedicated screen.

This matters for two reasons beyond "extra surface the plan didn't need": (a) it's a second navigation destination keyed by a specific stopwatch id, in a feature whose own product intent ("no drag reorder," "list tab not a specific id") reads as deliberately avoiding per-id UI surfaces outside the shared shade; introducing one for rename/laps pulls against that intent even though it doesn't technically violate a locked bullet. (b) it roughly doubles the UI task surface (new route, new ViewModel, new nav-graph wiring, a `SettingsSubScreenRoutesTest`-style route-lock test per the plan's own Task 7) for a need (inline rename, lap visibility) that the existing card-list pattern could plausibly satisfy with an inline editable label field and an expandable/scrollable lap section on the card — which is also more consistent with "multi-card list with inline controls" as the single source of truth for interaction.

**Amendment:** Before Task 6 is scheduled, add an explicit open question/gate: can rename + laps be done inline on the card (tap label to edit; expand/collapse laps within the card) without a second route? If the founder's mockup gate (already named in the plan for "control chrome") is the right place to decide this, fold the detail-route-or-not decision into that same gate rather than defaulting to the heavier option in the written plan.

### Smaller, lower-confidence observations

- `[unverified]` The plan's Task 5 says "per local-first UI rule" as if citing an existing repo rule; I could not find this phrase (or an equivalent "preview on device before PR" rule) in `AGENTS.md`, `CLAUDE.md`, `RULE.md`, or any file under `.cursor/rules/`. It may be a real convention from outside this repo's committed rules, but as written it reads as a citation to a rule this repo doesn't actually have checked in. Worth a one-line confirmation, not a blocker.
- `[verified]` `keepStopwatchScreenOn(phase, keepScreenOnSetting)` today takes a single `StopwatchPhase`. The plan's Task 4 ("`anyRunning && setting`") correctly implies a signature change to take a collection, but doesn't spell out the new signature; trivial to fix in review, flagging only because the file map lists the existing single-phase file without noting the signature changes.
- `[verified]` A design spec already exists for the *current* V1 singleton stopwatch at `docs/superpowers/specs/2026-11-30-stopwatch-design.md`, locked "Status: Locked after product brainstorm + fan-out Stage 3 gates," which explicitly lists "multiple stopwatches" as **out of scope / backlog** for that round. The plan under review is the correct next-phase evolution of that lock, not a contradiction of it — but Task 0 of the plan should link back to this spec explicitly (not just propose a same-week-dated successor doc) so the design history is traceable: a reader hitting `docs/superpowers/specs/2026-12-01-multi-stopwatch-design.md` (not yet written) with no backward link to the 2026-11-30 doc will not know the V1 shape was deliberate, not an oversight.

## Risks and unknowns

- **Risk to my own finding (Gap 1):** if `StopwatchViewModel` (not yet modified, so I'm reasoning from the plan's text, not code that exists yet) is written to call `controller.create()` whenever `sessions.isEmpty()` is observed, the empty-list failure mode self-heals on first UI collection without an explicit `ensureSeeded()` call anywhere. The plan doesn't rule this out, but also doesn't commit to it — it's exactly the kind of implicit behavior that should be a named test, not an accident of how Task 5 happens to be coded.
- **Risk to Gap 2:** I did not run the migration myself (analysis only, as instructed) — my claim that `ALTER TABLE` cannot retrofit `AUTOINCREMENT` is a SQLite semantics fact, not something I executed against this schema. It is very well-established SQLite behavior, but I'm flagging it as inference from documented SQLite semantics rather than from running `sqlite3` against the actual `.db` file.
- **Risk to Gap 3:** this is a judgment call about product fit, not a factual defect — a reasonable founder could decide the detail screen is worth the extra surface (e.g., if lap lists get long). I'm flagging it as a gate that should be made explicitly, not that the plan is wrong to have proposed it.
- **Unknown:** whether another in-flight branch (not visible in this checkout — `git branch -a` shows no `feature/multi-stopwatch` or sibling stopwatch branches locally, but a remote branch from another agent's worktree could exist and not be fetched here) has already claimed Room version 30, which would make Gap 2's collision risk immediate rather than theoretical.

## What you would need to be wrong

- If `StopwatchViewModel` (or whatever first touches the repository after migration) is specified elsewhere — in a design spec this plan references but I either didn't see or doesn't exist yet — to unconditionally call `ensureSeeded()`/`create()` on first load before exposing state, Gap 1 disappears as a defect and becomes merely "underspecified in the plan text, but trivially covered once Task 5 is written."
- If the actual Room migration the implementer writes already does a full create-copy-drop-rename (which is the *correct* path, and arguably what "recreate... the table" in the plan's own Task 1 text means, with "or `ALTER`" being sloppy wording rather than a real intent to try a same-table `ALTER`), Gap 2 is a documentation-clarity issue, not an implementation bug waiting to happen.
- If the founder's planned mockup gate for "control chrome" was always going to include a yes/no on a detail screen (not just button layout on the card), Gap 3 is already covered by process and my flagging it as missing is itself the gap, not the plan's.

## Open questions for the human

1. **Does rename + lap display need a dedicated detail route, or should it live inline on the list card?** This changes Task 6's entire scope (new screen + ViewModel + nav route + route-lock test) versus a card-only change, and should be decided alongside the existing "mockup gate" for control chrome rather than defaulted in the written plan.
2. **Who is responsible for seeding the first row when the Room table is empty, and when does it run (app start, ViewModel init, or a Room callback)?** The answer changes which task (1, 2, or 5) carries the acceptance test for "always ≥1 row" on a genuinely empty table, not just a post-migration single row.
3. **Is Room version 30 still free right now, and should the branch re-check `AppDatabase.kt`'s current version immediately before writing the migration rather than trusting the plan's hardcoded "29 → 30"?** Given the repo's own documented migration-collision history and active multi-agent/multi-worktree usage, this is a cheap check that avoids a real recurrence.
