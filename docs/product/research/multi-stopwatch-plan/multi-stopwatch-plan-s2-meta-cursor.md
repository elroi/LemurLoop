---
agent: cursor
model: composer (Auto)
stage: 2
task_id: multi-stopwatch-plan
date: 2026-12-01
baseline_commit: 20ee94b7d5f1afc7d9725365e8e9d61fbb4833a1
independence: confirmed
inputs_consulted:
  - docs/product/research/multi-stopwatch-plan/multi-stopwatch-plan-s1-antigravity.md
  - docs/product/research/multi-stopwatch-plan/multi-stopwatch-plan-s1-claude.md
  - docs/product/research/multi-stopwatch-plan/multi-stopwatch-plan-s1-codex.md
  - docs/product/research/multi-stopwatch-plan/multi-stopwatch-plan-s1-cursor-claude.md
  - docs/product/research/multi-stopwatch-plan/multi-stopwatch-plan-s1-cursor-glm.md
  - docs/product/research/multi-stopwatch-plan/multi-stopwatch-plan-s1-cursor-kimi.md
  - docs/product/research/multi-stopwatch-plan/multi-stopwatch-plan-s1-cursor-muse.md
  - docs/product/research/multi-stopwatch-plan/artifact-plan.md
  - tmp/task-multi-stopwatch-plan.md
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchTransitions.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchModels.kt
  - app/src/main/java/com/elroi/lemurloop/service/StopwatchSessionService.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchDataWiper.kt
  - app/src/main/java/com/elroi/lemurloop/data/stopwatch/StopwatchNotificationHelper.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/entity/StopwatchSessionEntity.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/AppDatabase.kt
---

# Stage 2 meta-analysis — multi-stopwatch-plan

Meta-analyst wrote the artifact under review (Composer plan) but **was not a Stage 1 seat**. No Stage 1 self-pass to disclose. Duty here is to verify peers against the baseline, not to defend the plan.

## Provenance

| File | Model | Independence | Notes |
|------|-------|--------------|-------|
| s1-claude | claude-sonnet-5 | confirmed | |
| s1-cursor-claude | claude-sonnet-5-5-high | confirmed (parser false-positive) | Frontmatter value is `confirmed` with a trailing `#` comment; `verify.sh` flagged "COMPROMISED" on the comment noise. Treat as **confirmed**. Same model **family** as claude → one voice for family-shared tallies. |
| s1-codex | gpt-5 | confirmed | |
| s1-antigravity | Gemini 4 Neon (High) | confirmed | Process hung after writing; orchestrator killed `agy` so collect could finish. Pass file complete (53 KB). |
| s1-cursor-muse | muse-wonder-1.0-high | compromised (benign) | Self-reported: glob surfaced predecessor research filenames (Robolectric snippets), **no peer multi-stopwatch pass read**. Keep in scoring; do **not** treat as derivation of this round. |
| s1-cursor-glm | glm-5.2-high | confirmed | |
| s1-cursor-kimi | kimi-k3-max | confirmed | |

**7 files, ~6 independent voices** (claude + cursor-claude share family for convergence counts). Distinct content hashes. No peer citations in derivation check. `verify.sh` exit 1 was hygiene (independence line parse + family share), not a empty/corrupt corpus.

Fan-out note: launch reported `1 launch(es) failed` because antigravity was SIGTERM'd after the pass existed; **0 missing passes**.

## Unanimous → treat as settled

Every independent voice: **adopt with amendments**. Direction (multi-row Room, id-scoped Mutex controller, pure shade policy, shared notification id 223, Soft restore / boot clear) is right. Product locks are not reopened.

**Settled amendments** (CONFIRMED against baseline unless noted):

1. **Transitions must preserve row identity** — `StopwatchTransitions.play` from Idle and `idle()`/`reset`/`forceClear` reconstruct full `StopwatchSession` objects without `id`/`label`/`sortOrder` today. Extending the data class without changing transitions either fails to compile or defaults identity fields and corrupts rows. **CONFIRMED** in `StopwatchTransitions.kt`.

2. **FGS service must become list-aware (or stop owning repo reads)** — `StopwatchSessionService.onStartCommand` does `repository.get()` (singleton) before `startForeground`. Under multi-row that is wrong and Soft-hostile if `START_STICKY` restarts with a stale/wrong read. **CONFIRMED** in `StopwatchSessionService.kt`.

3. **Migration 29→30 must recreate the table for AUTOINCREMENT** — SQLite cannot `ALTER` a non-autoincrement PK into `AUTOINCREMENT`. Plan's "recreate or ALTER" must lock **recreate-copy-drop-rename** only. **CONFIRMED** (SQLite semantics + current `@PrimaryKey` without `autoGenerate`).

4. **Always-≥1 row needs an owned call site + empty-DAO test** — `StopwatchRepositoryImpl` synthesizes `idle()` in memory when the DAO returns null and never seeds a row. Plan mentions `ensureSeeded()` without naming who calls it on fresh install / empty table. **CONFIRMED**.

5. **Wipe / delete-last / boot clear must not leave a durable empty table** — `clearForWipe()` clears storage; wipe test as sketched can assert empty while the product lock requires ≥1. Intermediate `[]` Flow emissions between delete and seed are a real race. **CONFIRMED** for wipe path; PLAUSIBLE for intermediate Flow (design issue).

6. **HebrewResourceParityTest is outside `*Stopwatch*` filter** — CI runs full unit suite; plan Task 8's filtered command alone does not prove string parity. **CONFIRMED** naming.

7. **Action PendingIntent identity for future per-watch notifs** — extras alone do not distinguish PendingIntents. If v1 adds `stopwatchId` extras without a target-specific data URI / request-code scheme, future per-notification shade paints into a corner. **CONFIRMED** Android PendingIntent contract (codex/kimi/others); lock URI scheme now even while v1 stays on id 223.

## Genuine disagreements → founder gates

### Gate A — Detail route vs inline rename/laps

- **Claude family:** detail route is scope the locks did not ask for; prefer inline rename + expandable laps on the card; fold into the mockup gate.
- **Most others:** keep detail for rename + full lap history + delete; list stays control-primary.

**Recommended default:** keep a **thin detail route** (rename, full laps, delete) because lap lists at cap 200 are awkward as always-expanded cards; mockup gate may still collapse rename onto the card later without killing detail for laps.

### Gate B — Shared shade copy when ≥2 non-idle

- **Codex (unique, high value):** do **not** show snapshot elapsed that looks live; use truthful static copy ("2 running, 1 paused" + labels). One chronometer cannot advance two clocks; no periodic shade rebuild in v1.
- Others: truncate summary of labels/elapsed without locking the staleness policy.

**Recommended default:** adopt Codex rule — status-only multi summary is **counts + labels**, chronometer only when exactly one Running.

### Gate C — `sortOrder` column vs `ORDER BY id`

- **Codex:** prefer `id` as creation order; drop redundant `sortOrder` unless reorder is coming (locked out).
- Plan + others: keep `sortOrder`.

**Recommended default:** **drop `sortOrder`**; order by `id ASC`. Matches "no drag reorder" and removes an underspecified allocator.

### Gate D — Wipe leaves a seed row vs empty until next open

- Plan Task 2: wipe clears; softRestore/ensure on next open.
- Codex/Claude: wipe transaction must leave one idle unnamed seed (always ≥1 in DB, not only in UI).

**Recommended default:** wipe ends with **one idle unnamed seed** in the same transaction (matches the lock literally).

## What each pass uniquely caught (why fan-out paid)

| Pass | Unique / strongest contribution |
|------|----------------------------------|
| codex | Soft vs `START_STICKY`; multi-shade staleness policy; PendingIntent data-URI; wipe/seed atomicity; CI filter vs Hebrew parity; prefer `ORDER BY id` |
| claude | Fresh-install empty table + unnamed `ensureSeeded` caller; detail-route scope challenge; Room version re-check before claiming 30 |
| antigravity | Volume of FGS/Android 12–15 crash modes; chronometer/upgrade-action contract under multi-running |
| cursor-glm | PR1→PR2 overload ordering (`StopwatchActionReceiver` still on no-arg APIs); Room identity-hash / AUTOINCREMENT recreate |
| cursor-kimi / muse / cursor-claude | Converging detail on transitions identity, service re-read, migration recreate — corroboration |

## Scorecard (unique-risk ×3 highest)

Approximate relative ranking for **actionable unique risk**, not prose quality:

1. **codex** — most load-bearing unique Soft/PendingIntent/shade-truth amendments  
2. **claude** — empty-seed ownership + detail-scope gate  
3. **cursor-glm** — PR sequencing / receiver overload landmine  
4. **antigravity** — FGS severity catalog (some overlap with codex)  
5. **cursor-kimi / muse / cursor-claude** — strong corroboration, fewer unique blockers  

**Recommendation:** **merge amendments into the plan** (not pick a single Stage 1 author to rewrite from scratch). Composer remains plan owner for Stage 4; fold settled amendments + founder answers to Gates A–D before Task 0 / execution.

## Plan amendment pack (concrete; apply before Task 0)

1. Transitions: preserve `id`/`label` (and order key); reset clears timing/laps only.  
2. DAO: transactional `ensureSeeded`, `deleteAndReseedIfLast`, `replaceAllWithIdleSeed`; wipe uses replace-with-seed.  
3. Migration: recreate-only for AUTOINCREMENT; re-read `AppDatabase` version at branch time (do not hardcode 30 if taken).  
4. Service: list-aware policy; `startForeground` first with cheap notification; prefer `START_NOT_STICKY` for Soft; no background self-revive.  
5. Shade: chronometer + actions iff exactly one non-idle Running/Paused target; multi status-only = labels + counts (Gate B).  
6. Intents: target-specific data URI (+ id extra) for actions now.  
7. Drop `sortOrder` unless Gate C overturns.  
8. Task 8: run full unit suite or explicitly include `HebrewResourceParityTest`.  
9. PR1 must not leave ActionReceiver calling removed no-arg controller methods (same PR as id APIs or temporary adapters).  
10. Gate A: confirm detail vs inline before Task 6.

## Open questions for the founder (decision gates)

Answer these; Stage 4 plan rewrite + build waits on them:

1. **Gate A:** Keep thin detail route, or force rename/laps inline on cards only?  
2. **Gate B:** Accept counts+labels (no live multi elapsed) in the shared shade?  
3. **Gate C:** Drop `sortOrder` and order by `id`?  
4. **Gate D:** Wipe leaves one idle seed in DB immediately?

## Founder gate outcomes (2026-12-01)

- **A1** thin detail route  
- **B1** multi-shade counts + labels only  
- **C1** drop `sortOrder`; order by `id ASC`  
- **D1** wipe leaves one idle unnamed seed in the same transaction  

Implementation plan amended accordingly. Stage 4 / build waits on explicit execute.

## Next

- Stage 4 (Composer): build phase one only when the founder asks to execute.
