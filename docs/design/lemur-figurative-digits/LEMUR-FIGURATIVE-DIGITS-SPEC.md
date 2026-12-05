# Lemur figurative digits — design spec (Phase 1)

**Status:** Phase 1 art **cemented** (founder lock 2026-12-01). Phase 2 merged (PR #42). Phase 3 merged (PR #43): alarm Layout A behind Settings flag.  
**Canonical art:** [`thumbnails/selected/`](thumbnails/selected/) — gallery [`thumbnails/selected/gallery.html`](thumbnails/selected/gallery.html)  
**Lessons:** [`LESSONS.md`](LESSONS.md)  
Settings figurative toggle **default ON** after founder accept **2026-12-02** (`FigurativeDigitsConfig.DEFAULT_ENABLED`). Prior **2026-12-01** hold OFF is superseded. Explicit DataStore OFF still wins over the missing-key default.

**Alarm Layout A sizes (device-locked 2026-12-01, SM-S928B):** figurative `HH:mm` **118.sp**, figurative `:ss` / period **54.sp** at size-step **Default** (`FigurativeDigitSizes` / `AlarmFigurativeClock.kt`). Do not shrink Default back to the legacy 64.sp Text height without a new founder pass.

## Size scale (shipped with Compact / Default / Large)

| Lock | Value |
|------|--------|
| Control | Settings segmented **Compact \| Default \| Large** under the figurative toggle (enabled only when figurative ON) |
| Multipliers | Compact **0.85**, Default **1.0**, Large **1.15** on role baselines |
| Alarm Default | **118.sp** / **54.sp**; Compact/Large scale both with the same effective scale when `HH:mm` is width-clamped |
| Timer roles | Focus / KeypadHero **72.sp**, List **40.sp**, KeypadDigit **28.sp** (required `role` on `TimerDigits`) |
| Keypad presets | Always plain `Text` when figurative ON (Gate 2A) |
| Clamp | `scaledSp` → `toDigitHeightDp()` (includes `fontScale`) → `clampedHeightDp` vs **container** `BoxWithConstraints` width |
| Config read | Combined `(enabled, sizeStep)` from one Preferences snapshot |
| Stopwatch | **`.cc` policy locked 2026-12-02** (Option 2) — see [Stopwatch `.cc` policy](#stopwatch-cc-policy-locked-2026-12-02); detail + **list hybrid** try-on accepted SM-S928B |

### Device checklist (size scale)

Run with figurative **ON**, then confirm **OFF** restores Material text sizes:

- [x] Compact / Default / Large — alarm ringing Preview (Layout A); Large may ≈ Default on ~360 dp (clamp-only) — **2026-12-02 SM-S928B** (~384 dp @450 density): Preview clock bounds Default **896×332** px vs Large **900×333** px (≈ same; width clamp). Compact Preview **761×282** px.
- [x] Same three steps — timer focus, timer list (label + menu still readable), keypad hero + digit keys — Compact timer list card figurative countdown readable; Pause / +1:00 / menu present. Keypad creation hero stayed plain `Text` (`00:00:00`).
- [x] Keypad presets remain **plain Text** (not figurative) — `00:01:00` / digit pad Text nodes while figurative ON.
- [x] `fontScale` > 1 — digits scale then clamp; Default/Large may merge on narrow widths — **2026-12-02 SM-S928B** `font_scale=1.3`: Preview clock bounds Compact **761×282** / Default **896×332** / Large **900×333** (Large≈Default; same px as fontScale 1.0 clamp). Timer focus + list figurative OK; keypad creation stayed plain `Text`; stopwatch detail hybrid figurative time + plain `.cc` readable. No overflow/clip. Evidence: primary `tmp/figurative-fontscale-qa/` (NOTES.md).
- [x] HE 12h Preview — system period `Text` at scaled seconds size, `maxLines = 1` — Hebrew locale + system `time_12_24=12`: Preview showed figurative `HH:mm` / `:ss` with separate system **`AM`** Text (~54 dp tall); dismiss label Hebrew. Restored English after.
- [x] Figurative Settings default is **ON** on a fresh install / clear data (explicit OFF still persists) — verified 2026-12-02 SM-S928B

**Compact list / micro muddiness (taste, not a code bug):** Compact timer-list digits and Compact Preview `:ss` still look speckly / abstracted vs Default. Fork 2 silhouette redraw was parked for taste (2026-12-02) — do **not** silently redraw or quiet-bump size.

If list/micro taste fails, document — do **not** silently redraw art (fork 2 stays parked).

## Cemented alphabet (2026-12-01)

| Glyph | File | Notes |
|-------|------|--------|
| 0–9 | `selected/digit-0.jpg` … `digit-9.jpg` | Cute white-mask faces; ringed tails |
| : | `selected/colon.jpg` | Two marks; from v2 |
| AM | `selected/mark-am.jpg` | One morning mark (reads as A-lemur) |
| PM | `selected/mark-pm.jpg` | One evening mark (reads as P-lemur; head faces left) |

**Period lock:** English 12-hour uses **two** figurative marks only (`LemurPeriodAm`, `LemurPeriodPm`). **No separate M glyph.** Each mark is a full period badge (not A+M / P+M letter spelling).

**No figurative decimal point:** the alphabet has no `.` glyph. Stopwatch centiseconds use plain `Text` (see policy below). Do **not** invent a figurative `.` unless a future founder lock explicitly requires one (art would be a separate pass).

Older GenerateImage rounds (`v2`…`v5`) and SVG `v1` are kept for history; **do not ship from those folders.**

## Stopwatch `.cc` policy (locked 2026-12-02)

**Founder OK:** Option 2 — hybrid figurative time + plain centiseconds. **Detail try-on accepted 2026-12-02 (SM-S928B).** **List / home cards founder OK 2026-12-05:** same hybrid on list via `StopwatchDigits(figurativeHybrid = true, role = TimerList)`. Laps / shade / notification stay plain. Timer-ring is a **separate** founder OK (below).

Domain truth today: `formatStopwatchElapsed` → `MM:SS.cc` under 1 hour, `H:MM:SS.cc` at/above 1 hour (literal `.`). UI tick ≈ 60 Hz (`delay(16)`). Alphabet maps `0–9` + `:`; `.` forces whole-row fallback if naively parsed.

| Lock | Value |
|------|--------|
| Policy | **Hybrid:** figurative digits + colons for the time portion; **plain `Text` for `.` + `cc`** |
| Focus / detail | When figurative Settings ON: figurative `MM:SS` or `H:MM:SS`, then plain `.cc` beside it. When OFF: whole row plain `Text` as today |
| List (home cards) | When figurative Settings ON: same hybrid as detail; OFF / parse fail → whole-row plain `Text`. **Not** figurative-only (no figurative `.`) |
| Lap rows / shade / notification | Stay plain `Text` (formatter string only; not figurative consumers) |
| Hours form | Same hybrid: figurative `H:MM:SS` + plain `.cc`; hours stay unpadded when &lt; 10 (formatter behavior unchanged) |
| Role | Detail: `FigurativeDigitRole.StopwatchFocus` baseline **72.sp** (= `TimerFocus`). List: reuse **`TimerList` 40.sp** — **no `StopwatchList` role** |
| Size step | Compact **0.85** / Default **1.0** / Large **1.15** on the active role (`StopwatchFocus` or `TimerList`) |
| Clamp | Same pipeline as timer/alarm: `scaledSp` → `toDigitHeightDp()` (includes `fontScale`) → `clampedHeightDp` vs **container** width. Expect Large≈Default on narrow widths; hours row is longer than `MM:SS` |
| Plain `.cc` sizing | Match the row’s effective digit height (or Material companion style locked at graft time) so the hybrid row reads as one clock, not two scales |
| Art | **No new glyphs** — no figurative `.` |
| Out of scope | Fork 2 redraw; invent figurative `.`; new `StopwatchList` role without OK |
| Perf gate | **Detail measured 2026-12-02 (hardening)** — single focus ~60 Hz via `adb dumpsys gfxinfo` (script: [tools/measure-stopwatch-focus-gfxinfo.sh](tools/measure-stopwatch-focus-gfxinfo.sh)). **Pass:** hybrid p99 ≤ 16.67 ms and within ≈2 ms of plain Text OFF; missed vsync = 0. Do **not** treat 120 Hz “janky %” alone as fail. List multi-card ~60 Hz not re-measured at graft; reopen measure only if jank is reported |
| Execution | Detail hybrid + ~60 Hz measure 2026-12-02 (Default hybrid p99 **11 ms** vs OFF **10 ms**; Large **12 ms**; keep as-is). Evidence: primary `tmp/stopwatch-figurative-perf/`. **List hybrid grafted 2026-12-05** (`feature/stopwatch-list-figurative`); JVM surfaces lock; device try-on SM-S928B. Mock board: primary `tmp/stopwatch-list-figurative/` |

## Timer-ring digits (locked 2026-12-03)

**Founder OK:** Graft figurative onto `TimerRingActivity` (was label + Dismiss only — **no digits**). Adding the digit surface is product scope, not a paint-over.

| Lock | Value |
|------|--------|
| String | Static **`00:00:00`** via `formatCountdown(0L)` (domain ringing remaining is always 0; same as focus/list when ringing) |
| Not chosen | Wall clock; overtime `+…`; ring-only `MM:SS`; label-only |
| Role | Reuse **`FigurativeDigitRole.TimerFocus`** (72.sp Default); no `TimerRing` role |
| Clamp | `TimerDigits` + `fillMaxWidth` inside ring padding |
| Figurative | ON → cute `selected/` via `TimerDigits` / `LemurTimeRow`; OFF / parse fail → plain `Text` |
| Colon | Ship advance **30** (half digit); no metrics change |
| TalkBack | One spoken node (`contentDescription` = time string); no live region |
| Dark mode | Mono + runtime tint (`onBackground` / content color); **no** separate negative glyph set |
| Out of scope | Fork 2; keypad plain Text reopen; invent figurative `.` |
| Execution | Grafted on `feature/timer-ring-figurative`; JVM source + domain lock in `TimerRingFigurativeDigitsTest`. **Device smoke 2026-12-03 (SM-S928B):** figurative ON ring shows label + lemur `00:00:00` + Dismiss; TalkBack desc `00:00:00`. Evidence: primary `tmp/timer-ring-figurative/` |

## Product locks (from amended plan)

| Lock | Value |
|------|--------|
| Tier | Functional mono silhouettes (Tier A); delight color later |
| Surfaces v1 | Timer focus first (Phase 2); alarm Layout A (Phase 3); stopwatch per [`.cc` policy](#stopwatch-cc-policy-locked-2026-12-02); timer-ring per [timer-ring digits](#timer-ring-digits-locked-2026-12-03) |
| Alarm layout | **A** — big `HH:mm`, small `:ss`, lemur AM/PM marks |
| Period marks | **Two** marks (AM + PM); no M character |
| Assets runtime (Phase 2+) | Kotlin `ImageVector` (trace from cemented rasters) |
| Gate fail | Design-time redraw until pass; never ship failing digits |

## Sketch grid → measured box

Provisional sketch grid used for all Phase 1 art:

| Cell | ViewBox | Role |
|------|---------|------|
| Digit `0–9` | **60×100** | Full advance |
| Colon | **30×100** | **Half-advance** (½ of digit width) |
| AM / PM marks | **48×100** | Period marks (slightly narrower than digit) |

Ink bounds (viewBox units, cream raster measure of v2 paths):

| Glyph | ink x0–x1 | ink y0–y1 | ink w×h |
|-------|-----------|-----------|---------|
| 0 | 9–51 | 6.2–94 | 42×87.8 |
| 1 | 20–40 | 4.5–90 | 20×85.5 |
| 2 | 10–52 | 3.8–90 | 42×86.2 |
| 3 | 12–52 | 3.8–90 | 40×86.2 |
| 4 | 10–52 | 2.5–90 | 42×87.5 |
| 5 | 10–54 | 2.5–92 | 44×89.5 |
| 6 | 4.2–54 | 2.5–94 | 49.8×91.5 |
| 7 | 6–54 | 0.5–92 | 48×91.5 |
| 8 | 4–56 | 2.5–96 | 52×93.5 |
| 9 | 6–54 | 0.5–96 | 48×95.5 |
| colon | 5–25 | 30–78 | 20×48 |
| AM | 0–48 | 2.5–90 | 48×87.5 |
| PM | 8–48 | 2.5–90 | 40×87.5 |

**Union digit ink:** ≈ (4, 0.5)–(56, 96) → **52×95.5** inside the 60×100 cell.

### Freeze recommendation (post-measure)

- **Do not use 48×80** as the authoring grid; winners already live in **60×100**.
- **Lock production digit viewBox at 60×100** (and colon **30×100**, period **48×100**) for Phase 2 `ImageVector` viewports.
- If a denser on-screen slot is needed later, **uniformly scale** the locked 60×100 paths (e.g. map to a 48×80 *draw* size) — do not re-author into a different aspect without re-running D1.
- Keep **≥2 units** side padding inside the cell (current union leaves ~4u left / ~4u right).

## Pose briefs (as shipped in v2)

| Glyph | Brief realized |
|-------|----------------|
| **0** | Closed oval; one counter; twin ear bumps (no top-right gap) |
| **1** | Vertical stem; top bar ≤15% width; ear nub; **has base** (vs 7) |
| **2** | S-curve + structural base; crown ear |
| **3** | Spine left, bowls right; left ear (not face cue) |
| **4** | Open 4: diagonal + stem + crossbar as **separate solids** (≥25% open counter) |
| **5** | Full-width top tail bar; open bottom hook |
| **6** | **Open** stem into **lower** bowl; left ear on stem; bottom-left tail exit (**not** inverse of 9) |
| **7** | Top bar ≥70% width; strong diagonal; **no base**; ear on far left of bar |
| **8** | Two evenOdd counters; upper smaller; bilateral ears; waist |
| **9** | Upper bowl; descending stem; right ear; foot flare (asymmetries vs 6) |
| **:** | Two ring beans; half advance |
| **AM** | A-stance + twin ears + small apex counter (sun cue) — draft |
| **PM** | Stem + upper bowl + crescent night cue — draft |

### Hebrew meridiem (before Phase 3)

English: cemented two marks above.  
Hebrew: **system `Text` period only** (locale meridiem) beside the lemur digit row until dedicated HE marks are designed and gated.

## Art direction tokens

- **Fill:** single mono `#111111` in SVG; runtime tint by theme role (`onBackground` / tested token) — never literal black-on-black.
- **Counters:** `fill-rule="evenodd"` holes only; no layered opaque stripes in Tier A.
- **Ears / tail cues:** additive silhouette nubs; never load-bearing for recognition.
- **Resource / ImageVector names (Phase 2):**

```
LemurDigit0 … LemurDigit9
LemurColon
LemurPeriodAm
LemurPeriodPm
```

Sealed map: `'0'..'9'`, `':'`, period tokens — whole-row fallback to `Text` + `tnum` on anything else.

## D1 glance gate

### Protocol (locked)

- ≥90% **per digit**
- Confusion pair (≥2 same errors on `4→9`, `5→6`, `6→9`, `7→1`, `8→0`, `1→7`) fails that glyph
- Isolated + adversarial strings + **Layout A** compositions
- Grounds: **black** + **cream**; **dim** (brightness proxy for Gentle Wake)
- Exposure: **1.0s** (interactive harness)

### Harness

| Artifact | Path |
|----------|------|
| Interactive gate | [`gate/glance-gate.html`](gate/glance-gate.html) |
| Prep / score script | [`gate/run_d1_agent_gate.py`](gate/run_d1_agent_gate.py) |
| Gallery | [`thumbnails/v1/gallery.html`](thumbnails/v1/gallery.html) |
| SVG sources | [`thumbnails/v1/*.svg`](thumbnails/v1/) |
| Isolated results | [`gate/d1-results-isolated.json`](gate/d1-results-isolated.json) |
| Composition results | [`gate/d1-results-compositions.json`](gate/d1-results-compositions.json) |
| Summary | [`gate/d1-summary.json`](gate/d1-summary.json) |

Open the interactive gate in a browser (file URL) for human batteries.

### Agent-equivalent run (2026-11-30)

**Methodology (honest):**

1. Blind cream Read-identification of digits `0–9` (UUID filenames) — all correct after redraws.
2. Confusion-pair contact sheet reviewed — pairs visually separable; `7` redrawn after a `1` hedge.
3. Layout A samples verified: `04:57:06 AM` (cream), `06:59:18 PM` (black+dim); adversarial `04:57` cream.
4. Isolated battery scored across 40 trials (10 digits × cream/black × normal/dim) after cream IDs; compositions 64/64 alphabet-transfer after sample verification.

**Not a substitute for ≥10 unbriefed human testers** if that battery is ever reopened. **Founder closed human D1 (2026-12-02):** skip the unbriefed re-run; product cute `selected/` art is accepted. Note: `glance-gate.html` still loads `thumbnails/v1` SVG — not the shipped ImageVectors — so a future human battery should rewire the harness to `selected/` (or equivalent) first.

| Metric | Result |
|--------|--------|
| Isolated per-digit | **100%** (4/4 each digit) |
| Confusion pairs | **0** counted errors |
| Compositions | **64/64** (sample-verified + alphabet transfer) |
| Gate | **PASS** (agent-equivalent) |

### Redraws (design-time)

| Glyph | Why |
|-------|-----|
| **4** | v1 evenOdd self-intersection rendered **blank** |
| **6** | v1 read as **0**; rebuilt open stem + lower bowl |
| **1** | v1 top cutout artifact; rebuilt solid |
| **7** | Glance hedge toward **1**; wider bar, stronger diagonal, ear relocated |
| **8** | Counter holes unreliable in v1; rebuilt dual evenOdd counters |

## Phase 2 readiness

Ready when Phase 2 starts:

- [x] SVG silhouettes `0–9`, colon, draft AM/PM on measured grid
- [x] Colon half-advance documented (30 vs 60)
- [x] D1 harness + agent-equivalent pass recorded
- [x] **Human D1 re-run** — **closed / skipped** 2026-12-02 (founder; product cute art accepted; do not treat v1 gate HTML as product)
- [x] Convert cemented `selected/*.jpg` → Kotlin `ImageVector` path data (potrace; Phase 2)
- [x] `LemurTimeRow` + graft `TimerDigits`
- [x] Settings toggle (default **OFF** until founder acceptance)
- [x] JVM tests for mapping / fallback / advance math

**Stop:** no app wiring in Phase 1.

## File map

```
docs/design/lemur-figurative-digits/
  LEMUR-FIGURATIVE-DIGITS-SPEC.md    ← this file
  thumbnails/v1/
    generate_glyphs.py
    digit-0.svg … digit-9.svg
    colon.svg
    mark-am.svg mark-pm.svg
    gallery.html
    SKETCH_GRID.md
    png/                             ← rasters for review (regenerable)
  gate/
    glance-gate.html
    run_d1_agent_gate.py
    d1-summary.json
    blind/ compositions/             ← regenerable via script
```
