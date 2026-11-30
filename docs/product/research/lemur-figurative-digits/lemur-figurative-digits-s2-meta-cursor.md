---
agent: cursor
model: composer
stage: 2
task_id: lemur-figurative-digits
date: 2026-11-30
baseline_commit: b499b3bb87532c36f97492d81aa8eafeb883f338
independence: confirmed
inputs_consulted:
  - docs/product/research/lemur-figurative-digits/lemur-figurative-digits-s1-claude.md
  - docs/product/research/lemur-figurative-digits/lemur-figurative-digits-s1-codex.md
  - docs/product/research/lemur-figurative-digits/lemur-figurative-digits-s1-antigravity.md
  - docs/product/research/lemur-figurative-digits/lemur-figurative-digits-s1-cursor-muse.md
  - tmp/task-lemur-figurative-digits.md
  - tmp/agent-runs/lemur-figurative-digits/baseline
  - tmp/agent-runs/lemur-figurative-digits/seats
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/HomeTab.kt
  - app/src/main/java/com/elroi/lemurloop/ui/activity/AlarmActivity.kt
  - app/src/main/java/com/elroi/lemurloop/ui/activity/TimerRingActivity.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerControls.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerLayoutRules.kt
  - app/src/main/java/com/elroi/lemurloop/ui/theme/Theme.kt
  - app/src/main/java/com/elroi/lemurloop/ui/theme/Color.kt
  - app/build.gradle.kts
  - app/src/main/res/drawable/ (listing)
  - gradle/libs.versions.toml
---

# Stage 2 meta-analysis — lemur figurative digits

## Self-disclosure

I did **not** write a Stage 1 pass. I (Composer in Cursor) authored the **artifact under review** — the original research plan. That is a ratification risk for Stage 2. Mitigations: (1) every load-bearing repo claim below was re-checked at baseline `b499b3b`; (2) convergence defaults to Stage 1 agreement, not the original plan; (3) 1-of-N findings that contradict the plan are called out loudly; (4) the recommendation is a **merge map**, not “keep my plan.”

## 1. Provenance findings

| File | Agent / model | Independence | Peer citations | Notes |
|------|---------------|--------------|----------------|-------|
| `…-s1-claude.md` | claude / claude-sonnet-5 | confirmed | none | Used a read-only Explore subagent; disclosed |
| `…-s1-codex.md` | codex / gpt-5 | confirmed | none | Deepest surface inventory |
| `…-s1-antigravity.md` | antigravity / Gemini 4 Neon (High) | confirmed | none | Densest Android failure modes |
| `…-s1-cursor-muse.md` | cursor-muse / muse-wonder-1.0-high | confirmed | none | Strongest pose-brief corrections |

`verify.sh` (Stage 1): 4 files, distinct hashes, 4 distinct models, 0 derivation hits, 0 blocking issues.

**4 files, 4 independent voices.** No exclusions from convergence tallies.

## 2. Convergence (treat as settled unless a gate overturns)

All four recommend **Adopt with amendments** — not reject, not adopt as written.

1. **Phase one is design-only.** Pose thumbnails + a real glance / confusion gate **before** VectorDrawable production, `LemurTimeRow`, Settings DataStore flag, or `AlarmActivity` wiring. Scaffolding before the gate creates sunk-cost pressure to ship failing glyphs.
2. **Stopwatch is not a v1 consumer.** `HomeTab.kt` maps Stopwatch to `HomeDestination.Unavailable` — `CONFIRMED`. Naming it as a big-digit surface inflates scope.
3. **Poses in the plan are hypotheses, not an alphabet.** Especially 4, 5, 7, 8↔0, 6↔9. Aggregate ≥8/10 can hide a dead digit.
4. **Alarm clock format is underspecified.** `AlarmActivity` shows `HH:mm:ss` at 64.sp, and in 12-hour mode a separate `" a"` at 32.sp — `CONFIRMED` (lines 868–888). Any `LemurTimeRow` that only knows digits+colon is incomplete.
5. **Timer path already has the right seam.** `TimerDigits` + forced LTR exists; `formatCountdown` is always `"%02d:%02d:%02d"` with `Locale.US` — `CONFIRMED`. Prefer extending that boundary over a parallel orphan component.
6. **Timer ring is not a digit surface today.** `TimerRingActivity` is title + Dismiss — `CONFIRMED`.
7. **TalkBack must be re-engineered.** Today time is `Text` (free semantics). Parent must expose **one localized spoken time**; children decorative; **no liveRegion** on a 1s / 250ms ticker.
8. **Whole-row fallback to system `Text`.** Never half-lemur / half-blank when an unmapped character appears (AM/PM, non-ASCII digits, width failure).
9. **Share pose grammar, not identical outlines** across Tier A and Tier B. Exact shared contours couple the tiers into a two-way failure.
10. **No Lottie/Rive in v1.** Absent from catalog — `CONFIRMED`. Also: `res/drawable/` is only `ic_splash_logo.png` — first vector pipeline in the repo — `CONFIRMED`.

Product locks (tiered A+B, silhouette-first, C parked, Material fallback) are **not** reopened by any pass.

## 3. Divergence (decision gates for the founder)

Each item is one question. Recommended default is listed first.

### D1 — Glance-gate strictness

- **claude:** keep ≥8/10 but require the hard **cluster** (0/6/8/9/4) to pass, not only the aggregate.
- **cursor-muse:** ≥10 testers; **≥90% per digit**; confusion pair ≥2 same errors → fail glyph; isolated **and** full strings; black **and** cream; dim.
- **codex:** ≥20 naive; **≥18/20 per digit**; adversarial strings; design gate product bar.
- **antigravity:** **≥95% per digit**, ≥20 trials/digit, ≤5% pair error, **≥90% whole-string**, dim OLED-like.

**Survives verification:** aggregate-only ≥8/10 is unsafe (`CONFIRMED` as a design logic risk; math on 0.8^n is PLAUSIBLE illustration, not empirical). Exact 90 vs 95 and N=10 vs 20 are capacity questions.

**Recommended default:** Muse/Codex middle — per-digit ≥90% (or ≥18/20), named confusion pairs, isolated + adversarial clock strings, both grounds, dim. Do **not** require 95%/20-participant lab unless recruiting is funded; founder may accept a weaker documented gate.

### D2 — First engineering surface after the gate

- **codex / antigravity / muse:** pilot on **`TimerFocusScreen` / `TimerDigits`** first; alarm ring is a later reliability slice.
- **claude:** emphasizes alarm AM/PM as the hole that must be designed before scaffolding, but still wants design gate first.

**Recommended default:** Timer-focus pilot first (existing LTR seam, no lock-screen / AM/PM / Gentle Wake). Alarm ring second with explicit layout + TalkBack + cold-start flag delivery.

### D3 — What the ringing alarm displays in lemur mode

- **antigravity:** large figurative `HH:mm`; compact system `:ss` + AM/PM (avoids 8-slot crush on ~360dp).
- **others:** keep today’s full `HH:mm:ss` + AM/PM as text beside glyphs, but warn about width.

**Recommended default:** Antigravity layout for v1 lemur mode on alarm — big `HH:mm` lemurs; seconds + period as secondary `Text`. Changing product behavior needs an explicit yes.

### D4 — AM/PM brand treatment

- Keep as system `Text` beside lemurs (muse A7, claude option A).
- Or exclude 12-hour from functional tier phase one (claude option B).
- Or invent letterform glyphs (expands scope; no pass recommends for v1).

**Recommended default:** System `Text` beside the row; closed character grammar = `[0-9:]` only.

### D5 — Default setting when Tier A ships

Opt-in (default OFF) vs opt-out (default ON). Affects gate strictness and blast radius.

**Recommended default:** **Default OFF** until one release of opt-in survival; then reconsider.

### D6 — Fun mode / Tier B scope

- **muse:** fun mode **out of v1**; delight = onboarding/empty only.
- **antigravity / codex:** clarify whether Tier B is clock-capable or illustration-only (2–3 spots vs full 0–9 color set).

**Recommended default:** Fun mode out of v1; Tier B = onboarding/empty illustrations (may be fewer than 10 digits). Full-color live clocks deferred.

### D7 — Asset runtime format

- Plan + most: SVG → checked-in **VectorDrawable**.
- **muse (1-of-4):** Kotlin **`ImageVector`** may fit this repo better (Material icons pattern; unit-testable; no SVG conversion surprises).

**Recommended default:** Designer SVG → convert **during** the thumbnail/gate phase for **one densest glyph (8)** on-device; if conversion is clean, lock VectorDrawable XML in-repo. If conversion fights counters, switch to ImageVector for Tier A. Do not discover conversion after freezing ten drawings.

### D8 — Gate-failure outcome

If 4 or 7 fails twice: kill functional tier vs redraw budget vs ship mixed (system digits for failing glyphs — visually rejected by muse).

**Recommended default:** Budgeted redraw round(s); if still fail, **functional tier does not ship**; delight/onboarding may still proceed. No mixed lemur/system digit row.

## 4. Where Stage 1 beats the plan I authored

(Not “other passes beat my Stage 1” — I had none. These are places Stage 1 correctly overturns the original plan.)

1. **Stopwatch / timer-ring as consumers** — plan overstated surfaces. Changes v1 inventory.
2. **AM/PM + `HH:mm:ss` + width** — plan designed for four digits + colon. Changes `LemurTimeRow` and alarm layout.
3. **`ColorFilter.tint` + layered stripes** (antigravity) — plan’s layered SVG + tint is a concrete erasure failure. Tier A must be single-fill / evenOdd cutouts.
4. **R8 `getIdentifier`** (antigravity) — `isShrinkResources = true` — `CONFIRMED`. Static `when` → `R.drawable.*` only.
5. **Evasive snooze `withFrameNanos` recomposition** (antigravity) — plan’s “no per-frame animation on alarm path” conflicts with existing clock living in a frame-driven tree — `CONFIRMED` presence of `withFrameNanos` for evasive motion. Clock must be isolatable / skippable.
6. **Gentle Wake is window brightness, not 50% glyph opacity** (muse/antigravity) — `CONFIRMED` `screenBrightness` path. Gate on dim backlight + both grounds.
7. **Dark theme: black body on `LemurBlack` background** — `CONFIRMED` dark background is black; dark `onBackground` is white. Tint by theme role, not literal `LemurBlack`.
8. **`AlarmActivity` `DateTimeFormatter` without `Locale.US`** (antigravity) — unlike timer’s `formatCountdown`. Non-ASCII digit locales can break glyph maps — `CONFIRMED` pattern usage differs.
9. **Pose brief defects** (muse): digit **3** face-direction error; **6/9 “inverse”** manufactures rotation confusion; quantify **1 vs 7**.
10. **48×80 freeze before thumbnails is backwards** (muse) — lock viewBox **after** measuring winning silhouettes; colon half-advance.

## 5. Unique / high-value 1-of-N findings (loud)

| Finding | Source | Verdict |
|---------|--------|---------|
| `ColorFilter.SrcIn` erases opaque stripe layers | antigravity | `CONFIRMED` (Compose/Android tint behavior); plan must forbid layered opaque stripes for Tier A |
| R8 resource shrink + dynamic `getIdentifier` | antigravity | `CONFIRMED` (`isShrinkResources = true`) |
| Evasive snooze frame loop can recompose clock | antigravity | `CONFIRMED` mechanism exists; jank severity `PLAUSIBLE` until measured |
| Non-ASCII digits from alarm `DateTimeFormatter` | antigravity | `CONFIRMED` missing `Locale.US` on alarm path vs timer |
| Cold lockscreen DataStore flash Material→lemur | antigravity / codex | `PLAUSIBLE` — AlarmActivity has no numeral preference today; fail-open Intent/cache required before wake adoption |
| Digit **3** brief produces reversed-3 | muse | `PLAUSIBLE` design defect — treat as required brief rewrite |
| Forbid geometric 6/9 inversion | muse | `PLAUSIBLE` — strongest structural fix for that pair |
| ImageVector alternative to VectorDrawable | muse | `PLAUSIBLE` — worth the D7 gate, not a plan reject |
| TalkBack-on as automatic fallback trigger | claude | **Not adopted** as default — TalkBack users still need a correct spoken clock; force system `Text` when TalkBack is on is optional product policy, not required by a11y (custom glyphs + good semantics can be OK). Prefer muse/codex: always provide correct spoken label; optional separate “system digits when TalkBack” toggle later |
| Battery Saver / Doze as fallback trigger | claude | `PLAUSIBLE` concern, weak as automatic fallback; prefer fail-open performance budgets instead |

## 6. Defects in the artifacts themselves

- **Original plan (embedded task):** factual surface errors (stopwatch); incomplete alarm token model; opacity-as-dim proxy; layered-tint contradiction; gate too coarse; “same outlines” over-coupling.
- **Relative links** in Stage 1 files use deep `../../../../app/...` from `docs/product/research/<task_id>/` — mostly resolve if counted correctly; treat as navigation aids, not CI-checked.
- **claude** is shortest and leans on a subagent for some verifies — still accurate on the claims re-checked here; fewer unique Android failure modes.
- **antigravity** densest; a few product suggestions (Appearance section placement, WakeupCheck inclusion) are optional scope, not defects.
- **No Stage 1 pass is derived.** Do not average away antigravity’s tint/R8/evasive findings.

## 7. Scorecard

Axes: Unique risk ×3, Correctness ×2, Completeness ×2, Actionability ×1, Artifact quality ×1. Scores 1–5 per axis (shape matters; no single average winner number).

| Pass | Unique risk (×3) | Correctness (×2) | Completeness (×2) | Actionability (×1) | Artifact (×1) |
|------|------------------|------------------|-------------------|--------------------|---------------|
| antigravity | **5** (tint, R8, evasive, locale, width math) | **5** | **5** | **5** (10 replacement rules) | **5** |
| cursor-muse | **4** (pose brief bugs, fontScale shrink, first-vector pipeline) | **5** | **5** | **5** (A1–A10) | **5** |
| codex | **4** (fit/tokens/fail-open policy, wake delivery) | **5** | **5** | **4** (sequence + 12 rules) | **5** |
| claude | **3** (stopwatch, AM/PM, TimerDigits graft — fewer Android deep cuts) | **5** | **3** (narrower) | **4** | **4** |

**Shape:** antigravity leads unique risk; muse leads pose/gate actionability; codex leads phased engineering sequence; claude is a sharp short confirmation of the core amendments.

## 8. Recommendation

**Merge with attribution** — then amend the Composer plan (Stage 4 plan author: **this Cursor session** after Stage 3 answers), not a single Stage 1 pass alone.

### Merge map (what to fold)

| Source | Fold into amended plan |
|--------|-------------------------|
| **All four** | Design-gate-first phase; descope stopwatch + timer-ring digits; poses = hypotheses; whole-row Text fallback; TalkBack one spoken node; no liveRegion; no Lottie/Rive v1; share grammar ≠ identical outlines |
| **cursor-muse** | Gate A1 (per-digit + pairs + both grounds); rewrite 3; de-invert 6/9; quantify 1 vs 7; fontScale height×scale with named cap; closed `[0-9:]` grammar; AM/PM as Text; viewBox lock **after** thumbnails; colon half-advance; fun mode out v1 |
| **antigravity** | Surface inventory + forbid list; alarm layout `HH:mm` large / `:ss`+period small (pending D3); evenOdd cutouts + no autoMirror + static drawable map; R8 note; evasive recomposition isolation; Intent/cache flag delivery; Locale.US for mapped digit strings; SettingsSearch + he/iw parity checklist |
| **codex** | Engineering sequence: gate → contract/tests → TimerDigits pilot → AlarmActivity slice → delight; typed tokens; deterministic fallback reason codes; contrast ≥4.5:1 not “50% opacity”; three-state presentation model if Tier B ever clocks |
| **claude** | Explicit `TimerDigits` as graft point; settings boolean pattern already exists; cluster-specific glance reporting |

### Stage 3 — answer these before Stage 4 rewrite

1. **D1** Gate bar (recommended: ≥90% per digit + pair rule + strings + both grounds + dim)?
2. **D3** Alarm lemur layout (recommended: big `HH:mm` + small `:ss`/AM/PM text)?
3. **D5** Default OFF when Tier A ships?
4. **D6** Confirm fun mode out of v1 / Tier B = onboarding-empty only?
5. **D7** Accept “convert glyph 8 on-device during gate, then lock VectorDrawable vs ImageVector”?
6. **D8** Gate-fail twice → redraw then kill functional tier (delight may continue)?

Optional (defaults above if unanswered): D2 timer-first, D4 AM/PM as Text.

### Not Stage 4 yet

Analysis only here. Do not implement assets or Compose. Do not rewrite the full plan until the founder answers (or explicitly accepts the recommended defaults).
