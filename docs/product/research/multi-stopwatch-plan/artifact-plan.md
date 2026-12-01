# Artifact: multi-stopwatch plan (embedded in fan-out task)\n\nNot on baseline commit. Stage 1 seats must treat the copy inside `tmp/task-multi-stopwatch-plan.md` as authoritative.\n\n# Multi-stopwatch list implementation plan

**Slug:** composer (Auto)

> **For agentic workers:** Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans. Work on `feature/multi-stopwatch` (never `main`). TDD by default.

**Goal:** Users can create many stopwatches with optional labels, run them in parallel, and control them from the Stopwatch tab without opening each one.

**Architecture:** Multi-row Room `stopwatch_session` + id-scoped `StopwatchController`; pure per-session `StopwatchTransitions` unchanged; one shared shade (notification id 223) driven by the full list; list UI on the home tab + detail route for rename/laps/delete.

**Tech stack:** Kotlin, Room (v29 → v30), Hilt, Compose Navigation, existing stopwatch FGS `specialUse`.

## Locked product decisions

- Main tab: multi-card list with inline controls (default: Play/Pause/Resume/Reset/Lap on card; **mockup gate may only change control chrome**, not the rest).
- Labels: optional (`null`/blank = unnamed; show elapsed-only).
- No hard cap; always ≥1 row (delete last → re-seed idle unnamed).
- Shared shade: FGS if any Running; plain ongoing if only Paused; cancel if all Idle.
- Shade actions: only when **exactly one** non-idle; otherwise status-only (tap → Stopwatch tab).
- Per-stopwatch notifications: **future only** (keep action/id structure extensible).
- No drag reorder; `sortOrder` = creation order.
- Deep link / notif content → list tab, not a specific id.
- Out of scope: share, voice, volume, figurative digits on cards.

## Persona review (folded in)

- **Maintainer:** Extract pure `StopwatchShadePolicy` (list → mode + optional action target id) so Android shade stays thin; keep Mutex on controller; document migration 29→30 next to other Room migrations.
- **Product/UX:** Empty label OK; Add is one tap; last-delete never leaves a blank tab; Hebrew strings in all three `values*` folders.
- **Reliability:** Soft restore must survive same-boot `BOOT_COMPLETED` for **many** Running rows; boot clear seeds one idle; never revive shade in background.
- **QA:** JVM locks for parallel play, shade action gating, migration singleton→row, keep-screen-on with any Running; device smoke checklist in `ARCHITECTURE.md`.

## File map (primary)

- Domain: [`StopwatchModels.kt`](app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchModels.kt), [`StopwatchController.kt`](app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchController.kt), new `StopwatchShadePolicy.kt`, [`StopwatchSessionShade.kt`](app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchSessionShade.kt), [`StopwatchLayoutRules.kt`](app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchLayoutRules.kt), [`StopwatchIntents.kt`](app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchIntents.kt) (action extras carry `stopwatchId` when single-target)
- Data: [`StopwatchSessionEntity.kt`](app/src/main/java/com/elroi/lemurloop/data/local/entity/StopwatchSessionEntity.kt), DAO, [`StopwatchRepositoryImpl.kt`](app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchRepositoryImpl.kt), [`AppDatabase.kt`](app/src/main/java/com/elroi/lemurloop/data/local/AppDatabase.kt) (`MIGRATION_29_30`), [`AndroidStopwatchSessionShade.kt`](app/src/main/java/com/elroi/lemurloop/data/stopwatch/AndroidStopwatchSessionShade.kt), [`StopwatchNotificationHelper.kt`](app/src/main/java/com/elroi/lemurloop/data/stopwatch/StopwatchNotificationHelper.kt), service/receiver
- UI: [`StopwatchScreen.kt`](app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchScreen.kt), new detail screen, [`StopwatchViewModel.kt`](app/src/main/java/com/elroi/lemurloop/ui/viewmodel/StopwatchViewModel.kt), [`Screen.kt`](app/src/main/java/com/elroi/lemurloop/ui/navigation/Screen.kt) + nav graph
- Docs: new design spec under `docs/superpowers/specs/`; update [`ARCHITECTURE.md`](docs/agents/ARCHITECTURE.md) Stopwatch section; strings `values` / `values-iw` / `values-he`

```mermaid
flowchart TD
  ListUI[StopwatchListTab] --> VM[StopwatchViewModel]
  DetailUI[StopwatchDetail] --> DetailVM[StopwatchDetailViewModel]
  VM --> Ctrl[StopwatchController]
  DetailVM --> Ctrl
  ShadeRx[StopwatchActionReceiver] --> Ctrl
  Ctrl --> Repo[StopwatchRepository]
  Ctrl --> Policy[StopwatchShadePolicy]
  Ctrl --> Shade[StopwatchSessionShade]
  Repo --> Room[(stopwatch_session rows)]
  Shade --> FGS[StopwatchSessionService]
  Shade --> Notif[Notification 223]
```

## PR sequence

1. **Domain + Room multi-row** (models, repo, controller id APIs, migration, tests) — shade still works for “primary”/first Running if needed via temporary adapter, or shade updated in same PR if small.
2. **Shared shade policy + Android sync(list)** + action gating tests.
3. **List + detail UI** + strings + nav (after optional founder mockup on card controls; default = full inline including Lap).

## Task breakdown

### Task 0: Spec + branch

- Write `docs/superpowers/specs/2026-12-01-multi-stopwatch-design.md` capturing locked decisions (this plan’s locks).
- Branch from `origin/main`: `feature/multi-stopwatch`.
- Do not start UI until Tasks 1–2 are green (mockup can run in parallel with Task 2).

### Task 1: Domain model + repository + Room migration (TDD)

**Produce:** `StopwatchSession` gains `id: Long`, `label: String?`, `sortOrder: Int`. Repository:

- `observeAll(): Flow<List<StopwatchSession>>`
- `get(id)`, `upsert`, `delete(id)`, `clearAll`
- `ensureSeeded()` / create helper used by controller

**Tests first:** entity mapping (label null, sortOrder); migration unit or mapping test that singleton-shaped legacy columns map to first row; repository fake used by later controller tests.

**Migration 29→30:** recreate or `ALTER` table: drop singleton-only assumption; `id` INTEGER PK AUTOINCREMENT; add `label` TEXT NULL; add `sortOrder` INTEGER NOT NULL; copy existing row id=1 if present; register in `AppDatabase` with all three registration sites (version, migrations list, DI if any). Follow ARCHITECTURE colliding-migration lesson.

### Task 2: Id-scoped controller (TDD)

**Produce:** `play(id)` / `pause(id)` / `lap(id)` / `reset(id)` / `create()` / `delete(id)` / `setLabel(id, String?)` / `softRestore()` / `forceClear()` / `clearForWipe()` / `refreshRunningNotificationWhen()`.

**Behavior locks:**

- Mutex; reconcile target (or all on softRestore); refuse missing id.
- `create()`: append idle unnamed with next `sortOrder`.
- `delete(id)`: if last remaining → insert one idle unnamed.
- `forceClear` / boot path: clear all → seed one idle → shade sync.
- After mutations: `shade.sync(sessions)` with **full list**.

**Tests:** two ids both Running; delete last reseeds; setLabel blank→null; softRestore reconciles multiple; wipe stops shade then clears.

### Task 3: Shade policy + Android list sync (TDD)

**Produce:** pure `StopwatchShadePolicy.evaluate(sessions) -> ShadeView` with modes `Foreground` | `PausedOngoing` | `Cancelled`, summary lines, `actionTargetId: Long?` (non-null iff exactly one non-idle).

Wire `StopwatchSessionShade.sync(sessions: List<StopwatchSession>)`. Notification copy: labeled or elapsed-only; truncate summary when many. Content intent → existing tab deep link. Action intents include `stopwatchId` when `actionTargetId` set; receiver calls `controller.pause(id)` etc. When `actionTargetId == null`, build notification **without** action buttons.

**Tests:** table-driven policy cases (0/1/2 Running, mix Paused, all Idle). Keep notification id **223**.

### Task 4: Layout rules + keep-screen-on

Update `keepStopwatchScreenOn` to `anyRunning && setting` (or equivalent). Tests for multi-session.

### Task 5: List UI + ViewModel

**UiState:** `sessions: List<...>`, `keepScreenOnSetting`, `ready`. Events: play/pause/lap/reset/create by id; navigate to detail.

**Screen:** LazyColumn cards; Add control; settings gear; shared frame tick while any Running and composed; controls default full set including Lap (mockup may relocate Lap only).

**Local preview gate:** show on device/emulator and get founder OK before commit/PR of UI (per local-first UI rule).

### Task 6: Detail route

`Screen.StopwatchDetail("stopwatch/{id}")`; rename field; lap list; controls; delete. ViewModel loads by id (or shares controller observeAll + filter).

### Task 7: Strings, nav wiring, docs

- EN + `values-iw` + `values-he` (glossary for stopwatch terms).
- Update `ARCHITECTURE.md` Stopwatch: multi-row, shared shade, Soft/boot multi, device smoke.
- `HebrewResourceParityTest` must stay green.
- Route tests if pattern exists (`SettingsSubScreenRoutesTest` style) for detail route.

### Task 8: Verification

```bash
./gradlew :app:testDebugUnitTest --tests "*Stopwatch*"
./gradlew :app:assembleDebug
```

Device smoke (manual): two Running in parallel; kill app → Soft restore both; force-stop + same-boot BOOT_COMPLETED does not clear; real reboot → one idle; shade status-only with two non-idle; actions when only one non-idle.

## Post-delivery / smoke

- **Minimum smoke:** install debug → create 2+ watches → run both → leave app → shade summary → reopen Soft restore → reboot clears.
- **Future:** per-notification shade (product decision 2) as separate plan; do not implement in this branch.

## Execution starter (for a new chat)

Copy after plan approval:

1. Read this plan + `docs/superpowers/specs/2026-12-01-multi-stopwatch-design.md` (create in Task 0 if missing).
2. `git fetch` / `git worktree list` / status — if primary tree dirty, use a worktree.
3. `git checkout -b feature/multi-stopwatch origin/main`
4. Execute Task 1 TDD first; stop for review before UI PR if splitting PRs.
5. Do not implement per-watch notifications; do not reopen cap/shade locks.
6. Ask before commit/push/PR.
