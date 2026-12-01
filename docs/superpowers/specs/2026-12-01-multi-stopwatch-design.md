# Multi-stopwatch list

**Date:** 2026-12-01  
**Status:** Locked after fan-out Stage 2 + founder Gates A1–D1. Phase 1 (domain / Room / shade foundation) ships before list UI.  
**Predecessor:** [2026-11-30-stopwatch-design.md](2026-11-30-stopwatch-design.md) (V1 singleton elapsed stopwatch).  
**Fan-out:** `docs/product/research/multi-stopwatch-plan/` (Stage 2 meta + Stage 1 passes).  
**Plan:** `~/.cursor/plans/multi_stopwatch_list_65b9e141.plan.md`.

The Stopwatch home tab evolves from one fixed Room row into many stopwatches with optional labels, parallel runs, a shared shade, and (in a later PR) a multi-card list plus thin detail. Timing model, Soft restore, boot clear, and notification id **223** from the V1 spec remain.

## Locked product

- **Many** stopwatches; optional labels (`null` / blank = unnamed). No hard cap.
- Always **≥1** row in DB. Delete-last, boot clear, and Settings wipe leave **one idle unnamed seed in the same transaction** (Gate **D1**).
- List order: `ORDER BY id ASC` — **no `sortOrder`** (Gate **C1**). No drag reorder.
- Main tab (UI phase): multi-card list with inline Play / Pause / Resume / Reset / Lap. Mockup gate may change **control chrome only**.
- Detail route `stopwatch/{id}` (Gate **A1**, UI phase): rename, full lap list, delete. List keeps transport controls. Missing id → pop to list.
- Deep link / notification content tap → Stopwatch **list tab**, not a specific id.
- Shared shade notification id **223** (unchanged channel).
  - FGS if **any** Running; plain ongoing if only Paused; cancel if all Idle.
  - Actions + live chronometer only when **exactly one** non-idle.
  - Gate **B1:** ≥2 non-idle → status-only **counts + labels** (e.g. `2 running · Cooking, Work`) — no snapshot or ticking multi-elapsed.
- Per-stopwatch notifications: **future only**. V1 still uses **target-specific data URIs** (+ id extra) for action PendingIntents so identity does not paint into a corner.
- Soft FGS restore: prefer `START_NOT_STICKY`; no background self-revive.
- Out of scope: share, voice, volume, figurative digits on cards, periodic shade ticker, per-watch notifications.

## Founder gates (2026-12-01)

| Gate | Lock |
|------|------|
| A1 | Thin detail route for rename / full laps / delete |
| B1 | Multi-shade = counts + labels only |
| C1 | Drop `sortOrder`; order by `id ASC` |
| D1 | Wipe leaves one idle unnamed seed in the same transaction |

## Domain

- `StopwatchSession` gains `id: Long` and `label: String?`. Timing fields unchanged from V1.
- `StopwatchTransitions` **preserve `id` and `label`** on play / pause / lap / reset / reconcile / forceClear-of-timing. Only create / delete / seed allocate new ids.
- `StopwatchController` is id-scoped (`play(id)`, …), Mutex singleton; `create()`, `delete(id)`, `setLabel`, transactional seed / wipe / delete-last; `shade.sync(fullList)` after mutations.
- Pure `StopwatchShadePolicy.evaluate(sessions)` → mode, summary, `actionTargetId`.
- Action URI shape: `lemurloop://stopwatch/action/{pause|resume|lap|reset}/{id}`.

## Data

- Room `stopwatch_session`: `id` **AUTOINCREMENT**, nullable `label`. Migration **recreate-copy-drop-rename** only (SQLite cannot ALTER into AUTOINCREMENT). Re-check `AppDatabase` version at branch time (assumed 29→30).
- Copy legacy singleton row if present; empty table → no row until `ensureSeeded`.
- DAO / repo: `observeAll` by `id ASC`; transactional `ensureSeeded`, `deleteAndReseedIfLast`, `replaceAllWithIdleSeed`.

## Architecture (phase 1)

```
UI (list later) → StopwatchController (@Singleton, Mutex)
  → StopwatchRepository (multi-row Room)
  → StopwatchShadePolicy → StopwatchSessionShade
    → any Running: StopwatchSessionService (list-aware, START_NOT_STICKY)
    → only Paused / multi status: NotificationManager id 223
Boot / wipe → replaceAllWithIdleSeed (D1)
StopwatchActionReceiver → id from data URI / extra → controller.*(id)
```

## Phased delivery

1. **PR1 (this phase):** design spec, multi-row domain + Room + migration, id-scoped controller + seed/wipe/delete, shade policy + list-aware FGS/Soft + B1 copy + action URIs. Keep existing single-card UI compiling via thin adapters if needed. No list/detail Compose.
2. **Later:** list + detail UI, strings, ARCHITECTURE updates, device smoke.

## Verification (phase 1)

```bash
./gradlew :app:testDebugUnitTest --tests "*Stopwatch*"
# If strings change: also *HebrewResourceParityTest* or full unit suite
```
