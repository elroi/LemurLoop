---
agent: cursor
model: Composer (Cursor agent router; plan author, not a Stage 1 seat)
stage: 2
task_id: xtreme-stopwatch-plan
date: 2026-11-30
baseline_commit: b499b3bb87532c36f97492d81aa8eafeb883f338
independence: confirmed
inputs_consulted:
  - docs/product/research/xtreme-stopwatch-plan/xtreme-stopwatch-plan-s1-cursor-claude.md
  - docs/product/research/xtreme-stopwatch-plan/xtreme-stopwatch-plan-s1-cursor-muse.md
  - docs/product/research/xtreme-stopwatch-plan/xtreme-stopwatch-plan-s1-cursor-kimi.md
  - docs/product/research/xtreme-stopwatch-plan/xtreme-stopwatch-plan-s1-cursor-glm.md
  - docs/product/research/xtreme-stopwatch-plan/xtreme-stopwatch-plan-s1-codex.md
  - docs/product/research/xtreme-stopwatch-plan/xtreme-stopwatch-plan-s1-antigravity.md
  - docs/product/research/xtreme-stopwatch-plan/artifact-design.md
  - docs/product/research/xtreme-stopwatch-plan/artifact-plan.md
  - app/build.gradle.kts
  - app/src/main/AndroidManifest.xml
  - app/src/main/java/com/elroi/lemurloop/MainActivity.kt
  - app/src/main/java/com/elroi/lemurloop/ui/MainScreen.kt
  - app/src/main/java/com/elroi/lemurloop/receiver/BootReceiver.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/TimerViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsSearch.kt
  - https://developer.android.com/develop/background-work/services/fgs/timeout
  - tmp/agent-runs/xtreme-stopwatch-plan/seats
  - verify.sh output for this task_id
---

# Stage 2 meta-analysis — xtreme-stopwatch-plan

Scorecard weighting (locked before Stage 1): unique risk found (×3), verified severity, actionable amendments.

## 1. Provenance

**6 files, 6 independent voices.** `verify.sh` clean after a hygiene fix of Claude’s frontmatter (inline comment on `independence:` tripped the parser; claim remained `confirmed`). Distinct SHA-1 hashes. No peer citations in `inputs_consulted`. Models: Claude Sonnet 5.5 High, Muse Wonder 1.0 High, Kimi K3 Max, GLM 5.2 High, GPT-5 (Codex), Gemini 4 Neon High (Antigravity).

**Self-disclosure:** I authored the design/plan under review (Composer). I did **not** sit Stage 1. That is a conflict of interest on the artifact, not a derived Stage 1 voice. Convergence below is from the six seats; my role is verification and gate framing. See “Where the other passes beat the plan I wrote.”

## 2. Convergence (treat as settled unless a gate below overturns)

All six: **adopt with amendments.** None reopen the product locks (Xtreme-shaped V1 B, persist A, notif B, Approach 1 separate package). All challenge mechanism.

| Settled finding | Voices | Meta verdict |
|---|---|---|
| **`dataSync` cannot uphold uncapped Running/Paused sticky on `targetSdk 35`** (6 h / 24 h shared budget; Paused burns it; `onTimeout` crash if ignored; Play type mismatch) | 6/6 | **CONFIRMED** against Android docs + `targetSdk = 35` in `app/build.gradle.kts`. Plan’s “hardening later” is wrong; this is a **Task 0 / launch gate**. |
| **Content tap → Stopwatch tab unwired**; `MainActivity` / `MainScreen` are Timer-only (`openTimerNonce` → `Screen.Timer`) and absent from the file map | 6/6 (strength varies) | **CONFIRMED** in `MainActivity.kt` / `MainScreen.kt`. |
| **Tick ~100–250 ms contradicts locked 1/100 s digits** | ≥5/6 | **CONFIRMED** plan text vs `TimerViewModel` 250 ms precedent. |
| **Concurrent UI + shade mutations** need one serialized controller (not Timer’s per-ViewModel controller) | ≥5/6 | **CONFIRMED** as plan gap; Timer pattern would make it worse. |
| **Settings search needs more than registry/labels/test** (`SettingsScreen`, nav callback, enum/`settingsSubScreen`) | Muse, Kimi, GLM, AGY, Claude | **CONFIRMED** against AGENTS.md settings-search checklist and code. |
| **Boot clear must not ride `TIME_SET` / timer reconcile** | Claude, Muse, Kimi, AGY | **CONFIRMED** — `BootReceiver` + `TimerClockEvents.reconciles`. |
| **“Register migration ×3” mis-describes the repo** (val + `AppModule`; no test helper list) | Claude, Muse, Kimi, Codex, AGY | **CONFIRMED**. |
| **Notification id never chosen** (avoid 2, 111, 220–222) | Muse, Kimi, Claude, AGY | **CONFIRMED**. |
| **Process-death “restore sticky” underspecified** (`START_STICKY` / null-intent / who restarts) | Muse, Codex, Claude, Kimi, AGY | **CONFIRMED** as gap (product meaning is a gate). |
| **Soft optionality** (JSON vs TypeConverter; fixed id vs upsert; low vs default importance) | Muse, Kimi, AGY | **CONFIRMED** plan debt. |

## 3. Divergence (each becomes one founder gate)

### Gate G1 — Foreground service strategy (highest stakes; 6/6 agree `dataSync` fails)

Seats disagree on the **replacement**, not the rejection:

| Option | Who leans | Notes |
|---|---|---|
| **A. `specialUse` FGS** for Running and Paused | Codex (Task 0), Claude, AGY option 1 | Keeps Approach 1 “dedicated FGS”; Play declaration required; no 6 h `dataSync` budget |
| **B. FGS only while Running; plain ongoing notification while Paused** | Kimi (recommended) | Keeps shade sticky; Paused does not burn FGS budget |
| **C. No FGS** — `NotificationManager` ongoing + system Chronometer RemoteViews + `BroadcastReceiver` actions | GLM (preferred), AGY option 2 | Softens Approach 1’s “dedicated FGS” mechanism while keeping product locks; Play/FGS risk gone |

**Meta recommendation:** Prefer **A or C** after one founder pick. Do **not** keep `dataSync`. If choosing C, amend Approach 1 wording to “dedicated session notification pipeline” rather than requiring an FGS.

### Gate G2 — Process-death sticky promise

- **Hard:** notification returns without opening the app (`START_STICKY` + null-intent rebuild). Muse/Codex/Claude.
- **Soft:** time+row survive; notification returns on next open. Muse explicitly offers this as founder-visible soften.

**Meta recommendation:** Soft is honest for V1 if force-stop is already out of scope; if marketing “sticky” means shade always present after kill, pick Hard and budget Task 0/3 for it.

### Gate G3 — Boot / validity detection

- Platform `BOOT_COUNT` + mismatch clear (plan) vs monotonic `runStarted > now ⇒ invalid` (Muse/Claude/AGY) vs wall-clock sanity on backup restore (Codex/Kimi).

**Meta recommendation:** Lock **BOOT_COMPLETED-only clear** + **`elapsedAt` clamp / invalid-if-`runStarted > now`** as mandatory. Treat `BOOT_COUNT` as optional hardening, not sole authority (backup coincidence is real: `backup_rules.xml` includes the DB — **CONFIRMED**).

### Gate G4 — `POST_NOTIFICATIONS` denial

- Codex: may need Play-blocked until granted if sticky shade is binding.
- Others: explicit degraded mode (in-app works; shade absent).

**Meta recommendation:** Degraded mode for V1 unless you want shade as a hard launch gate.

### Gate G5 — Lap persistence shape

- JSON/`TEXT` (Muse) vs child table (Kimi) vs delimiter/`org.json` (AGY — no serializer on classpath **CONFIRMED**).

**Meta recommendation:** Lock **delimiter or `org.json` TEXT** (no new dependency) or **child table**; do not leave “JSON or TypeConverter.”

## 4. Where the other passes beat the plan I wrote

1. **`dataSync` as launch gate, not hardening** — every seat; Codex/Claude/AGY with docs. Changes Task 0 ordering.
2. **MainActivity/MainScreen intent contract** — I named “content intent → tab” without the Timer nonce pattern’s real files.
3. **Timer `keepScreenOn` setting is ignored in UI** (AGY, verified) — copying Timer would ship a dead toggle.
4. **Android 14+ ongoing notifications are swipe-dismissible** (AGY) — spec “cannot swipe away” is false; amend copy.
5. **Chronometer `setWhen` is wall-clock** (AGY/Kimi) — need TIME_SET refresh without clearing session.
6. **HomeTabRoute: insert `stopwatch` before `alarmList`** (AGY) — preserve trailing-lambda safety.
7. **Kimi’s FGS-only-while-Running** — mechanism that keeps Notification B without burning budget while Paused.

## 5. Unique risks (1-of-N, high value)

| Finding | Seat | Severity after verify |
|---|---|---|
| Timer keepScreenOn setting unused by screens | AGY | **CONFIRMED** — stopwatch must not copy blindly |
| Ongoing swipe-dismissible on API 34+ | AGY | **PLAUSIBLE/CONFIRMED** platform — amend spec wording |
| Chronometer wall-clock drift on TIME_SET | AGY (+Kimi) | **CONFIRMED** mechanism mismatch |
| Tabular numerals / digit jitter at high FPS | AGY | **PLAUSIBLE** — cheap to lock |
| `HomeTabRoute` parameter order | AGY | **CONFIRMED** |
| POST_NOTIFICATIONS as product gate | Codex | **CONFIRMED** capability gap; product choice |
| Migration needs real upgrade test lane | Codex/Claude | **CONFIRMED** infra absence |
| Child-table laps vs JSON | Kimi | Design choice; classpath **CONFIRMED** no kotlinx-serialization |
| FGS may be unnecessary (Chronometer) | GLM/AGY | Mechanism alternative; not WRONG |

## 6. Defects in the artifacts themselves

- Plan deferred FGS policy; seats correctly reclassified as blocking.
- File map incomplete (MainActivity, MainScreen, SettingsScreen, LemurLoopApp/service restart).
- Soft optionality left unlocked (tick, FGS type, laps storage, notification id/importance).
- Spec claims non-swipeable sticky — platform false on modern Android.
- Relative links in passes to `../../../../app/...` resolve from the research directory.

## 7. Scorecard (shape, not a single average)

| Pass | Unique risk (×3) | Correctness (×2) | Completeness (×2) | Actionability (×1) | Artifact quality (×1) |
|---|---|---|---|---|---|
| cursor-claude | High (backup, rollback, migration blast) | High | High | Highest (numbered amendments) | High |
| codex | High (POST_NOTIFICATIONS gate, Task 0) | Highest on FGS docs | High | High (replacement rules) | High |
| antigravity | **Highest** (keepScreenOn bug, chronometer, swipe, slot order) | High | Highest breadth | High | High (long) |
| cursor-muse | High (process-death restart, settings silent skip) | High (marked platform unverified honestly) | High | High | High |
| cursor-kimi | High (FGS-only-Running fork, no serializer) | High | Medium-high | High | High |
| cursor-glm | High (no-FGS Chronometer thesis) | Medium-high (Play claims less docs-cited) | Medium-high | Medium-high | High |

## 8. Recommendation

**Merge with attribution — do not re-run Stage 1.**

- **Primary amendment spine:** [cursor-claude](xtreme-stopwatch-plan-s1-cursor-claude.md) (actionable A1…) + [codex](xtreme-stopwatch-plan-s1-codex.md) Task 0 FGS feasibility gate.
- **Fold unique:** AGY platform/UI traps; Muse process-death + settings file map; Kimi FGS-while-Running option into Gate G1; GLM no-FGS as Gate G1 option C.
- **Stage 4 writer:** whoever the founder names after answering G1–G5; default **Claude seat’s amendments as the plan rewrite template**, with Codex owning the FGS Task 0 section.

**Do not implement** until Gates G1–G5 are answered. Product locks stay; Approach 1’s “dedicated FGS” mechanism is the only lock that Gate G1 option C would soften.

## Open questions for the human (gates)

1. **G1 FGS:** A `specialUse` · B FGS only while Running · C no FGS (ongoing + Chronometer)?
2. **G2 Process death:** Hard sticky restart without open · Soft restore on next open?
3. **G3 Boot validity:** BOOT_COMPLETED + monotonic invalidation (recommended) · also require BOOT_COUNT?
4. **G4 Notifications permission:** Degraded without shade · Block Play until granted?
5. **G5 Laps storage:** TEXT delimiter/`org.json` · child table · add kotlinx-serialization?

## Stage 3 answers (founder, 2026-11-30)

| Gate | Answer |
|---|---|
| G1 | **B** — FGS only while Running; plain ongoing while Paused |
| G2 | **B** Soft — shade on next open |
| G3 | **A** — BOOT_COMPLETED + monotonic invalidation |
| G4 | **A** Degraded without shade |
| G5 | **A** — TEXT column, no new dependency |

Plan and spec updated to these locks. Ready for Stage 4 plan execution when the founder asks to implement.
