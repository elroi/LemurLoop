---
agent: cursor
model: Composer (Cursor agent router; plan author, not a Stage 1 seat)
stage: 2
task_id: figurative-digit-sizes
date: 2026-12-01
baseline_commit: 20ee94b7d5f1afc7d9725365e8e9d61fbb4833a1
independence: confirmed
inputs_consulted:
  - docs/product/research/figurative-digit-sizes/figurative-digit-sizes-s1-antigravity.md
  - docs/product/research/figurative-digit-sizes/figurative-digit-sizes-s1-claude.md
  - docs/product/research/figurative-digit-sizes/figurative-digit-sizes-s1-codex.md
  - docs/product/research/figurative-digit-sizes/figurative-digit-sizes-s1-cursor-muse.md
  - docs/product/research/figurative-digit-sizes/artifact-plan.md
  - tmp/task-figurative-digit-sizes.md
  - tmp/agent-runs/figurative-digit-sizes/seats
  - verify.sh output for figurative-digit-sizes
  - app/src/main/java/com/elroi/lemurloop/ui/lemurdigits/LemurTimeRow.kt
  - app/src/main/java/com/elroi/lemurloop/ui/lemurdigits/AlarmFigurativeClock.kt
  - app/src/main/java/com/elroi/lemurloop/ui/activity/AlarmActivity.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerControls.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerKeypadScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerFocusScreen.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerCreation.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/CountdownTimer.kt
  - app/src/main/java/com/elroi/lemurloop/domain/lemurdigits/LemurGlyph.kt
  - app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsManager.kt
  - app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsSearch.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/theme/Type.kt
  - docs/design/lemur-figurative-digits/LESSONS.md
---

# Stage 2 meta-analysis — figurative-digit-sizes

Scorecard weighting (locked before Stage 1): unique risk found (×3), verified severity, actionable amendments.

## 1. Provenance

**4 files, 3 independent voices for convergence tallies.**

| Pass | Model | Independence |
|------|--------|--------------|
| antigravity | gemini-4-neon-high | confirmed |
| claude | claude-sonnet-5 | confirmed |
| cursor-muse | muse-wonder-1.0-high | confirmed |
| codex | gpt-5 | **compromised** — accidental grep of older unrelated `*-s1-*` paths; `verify.sh` blocking. Exclude from tallies. Still score original contributions. |

Distinct SHA-1 hashes. No peer citations among the three clean passes. Codex body does not appear to copy peer figurative-digit-sizes findings; compromise is provenance hygiene, not plagiarism of this round.

**Self-disclosure:** I authored the plan under review (Composer). I did **not** sit Stage 1. Conflict of interest is on the artifact, not a derived Stage 1 voice. Convergence below is from the seats; my role is verification and gate framing. See “Where the other passes beat the plan I wrote.”

## 2. Convergence (treat as settled unless a gate below overturns)

All three clean voices (and Codex in substance) recommend **amend then accept**. Shared keep-list:

1. Shared domain `FigurativeDigitSizes` roles + size step — yes.
2. Three discrete steps (Compact / Default / Large), not continuous float — yes.
3. Figurative flag default remains OFF — no conflict with size work.
4. Stopwatch stays out of this PR until `.cc` policy — yes.
5. Alarm Default baselines **118 / 54** stay the founder lock (subject to clamp on narrower widths).
6. Plan as written is **not** safe to hand to a builder: clamp, call-site map, and Settings control/search contracts need amendments first.

## 3. Verified high-severity findings

| Finding | Verdict | Sources |
|---------|---------|---------|
| Plan `min(heightSp, maxHeightDp)` is unit-unsafe; `toDigitHeightDp()` folds `fontScale` | **CONFIRMED** | muse, codex, antigravity; `LemurTimeRow.kt` `TextUnit.toDp()` |
| Five `TimerDigits` call sites; three-role map collapses keypad digit vs three `HH:mm:ss` presets | **CONFIRMED** | all; call sites in Focus/List/Keypad |
| Presets at ~28.sp overflow a horizontal 3-button row | **CONFIRMED** (arithmetic); layout padding details PLAUSIBLE | muse F2, codex #2, antigravity table; `TimerCreation.presets`, no `verticalScroll` on keypad |
| Alarm container `padding(32.dp)` → usable ≪ raw screen; Large (and on ~360 dp, Default) needs a real clamp | **CONFIRMED** direction | `AlarmActivity.kt:858`; LESSONS ~118 edge; muse F1, claude, antigravity |
| Plan Locked table “~76 dp max on ~384 dp usable” vs Task 1 “@ 320 dp ≈ 76.19” contradiction | **CONFIRMED** | claude, antigravity; arithmetic |
| No width measurement at consumers today; “configuration/constraints” is underspecified | **CONFIRMED** | claude; `TimerDigits` has no width param |
| Parallel `remember…Step()` race / collector fan-out risk | **CONFIRMED** mechanism exists today for flag; second collector is a plan defect | muse F3, antigravity A5; `produceState(false)` on flag |
| Settings: discrete named modes use segmented rows; Sliders are numeric draft ranges | **CONFIRMED** | antigravity, muse; `SettingsScreen` Slider vs `SingleChoiceSegmentedButtonRow` |
| Search registry needs labels branches + parity; English-only match is existing behavior | **CONFIRMED** | muse F5, codex #5, antigravity A7 |
| Stopwatch “applies automatically” is false | **CONFIRMED** | muse A7, codex #7, antigravity A9 |
| Coupled alarm HH:mm / :ss ratio under independent clamps; HE SystemText at seconds size | **CONFIRMED** HE uses same `AlarmFigurativeSecondsHeight`; ratio-break under independent clamp **PLAUSIBLE** | antigravity A4; `AlarmFigurativeClock.kt` |
| Timer list unweighted digits starve weighted label | **CONFIRMED** Row structure | antigravity; `TimerScreen` Row |
| Keypad no scroll → taller hero risks Start off-screen | **PLAUSIBLE** (no device measure) | antigravity; no `verticalScroll` **CONFIRMED** |
| Prefer `stringPreferencesKey` for enum-like step | **PLAUSIBLE** good practice; ints also used for numerics | antigravity; Manager uses both |
| “28–40 DataStore collectors” exact count | **PLAUSIBLE** upper bound from 14 keypad + up to 20 list rows × 2 helpers | antigravity |

## 4. Divergence (1-of-N call-outs)

1. **Segmented vs Slider (product)** — muse + antigravity lock segmented; claude accepts stepped Slider as existing idiom; codex treats as judgment. **Survives:** lock **segmented** unless founder overrides (gate Q below). Soft “or” in the plan must die either way.
2. **Alarm padding reduction** — antigravity alone proposes shrinking clock padding so Large stays larger than Default on mid widths. Others require clamp without redesigning margins. **1-of-3 high product impact** — founder gate, not silent implementer choice.
3. **Timer list: lower baseline vs stack digits** — antigravity alone. Others require call-site map + clamp. Gate.
4. **fontScale policy for ImageVector digits** — codex + antigravity raise explicitly; muse A8 records clamp-wins-over-font-scale as accepted trade-off. Gate.
5. **Hebrew search matching in scope** — codex/muse; accept English-only match as status quo unless founder expands. Not a blocker for this size PR if stated.
6. **Codex compromised** — do not count as fourth corroborating voice; its sp/dp and preset findings independently match clean seats (**CONFIRMED**).

## 5. Where the other passes beat the plan I wrote

1. **Unit-typed clamp after `toDigitHeightDp()`** — the plan’s `min(scaled, cap)` would compile and fail under `fontScale ≠ 1`. Muse A3 / Codex #1 / Antigravity A2 replace that contract.
2. **Preset chips ≠ keypad digits** — the plan’s `TimerMicro` silently overflows three `HH:mm:ss` buttons. All seats caught this; the plan’s device checklist never named the keypad.
3. **Soft Slider/segmented hedge** — implementer-facing optionality; muse/antigravity correctly force a lock.
4. **Combined `(enabled, step)` load** — plan’s parallel remember path guarantees a wrong-size first figurative frame for non-Default users on the wake screen.
5. **Search/i18n/verification commands** — plan under-scoped `SettingsSearchLabels`, Hebrew parity, and full unit-test suite relative to repo gates.

## 6. Artifact defects

- Plan Locked Decisions usable-width prose vs Task 1 test number contradict each other (**CONFIRMED**).
- Codex `independence: compromised` → corpus is 3-voice for tallies; Stage 3 must not pretend 4/4 consensus.
- Relative links in Stage 1 passes to app sources resolve from `docs/product/research/figurative-digit-sizes/` via `../../../../app/...` (**spot-checked**).

## 7. Scorecard (shape, not a single total)

| Axis (weight) | antigravity | claude | cursor-muse | codex (original only) |
|---------------|-------------|--------|-------------|------------------------|
| Unique risk (×3) | Highest (list starvation, HE period, keypad vertical, string key, ratio couple) | Strong (384/320 contradiction, BoxWithConstraints gap) | Strong (search scroll InlineAction, decode coin-flip, two-flow race) | Strong (fontScale worked example; preset aggregate width) |
| Correctness (×2) | High; some device widths assumed | High; tight | High; Material default sizes partly unverified | High on verified paths; independence flag |
| Completeness (×2) | Broadest amendment set (A1–A9) | Focused Task-3 gaps | Eight precise replacements | Eight numbered amendments |
| Actionability (×1) | High but heavy (padding redesign, list stack) | High, smaller surface | Highest “apply verbatim” edits | High |
| Artifact quality (×1) | Dense; good | Lean; good | Excellent structure | Good; compromised provenance |

**Strongest Stage 1 packet for merge leadership:** **cursor-muse** (precise replace-text amendments + verified Settings contracts). **Antigravity** uniquely supplies list/HE/keypad-vertical risks that must fold into the merge map. **Claude** is the clearest short statement of the 384/320 self-contradiction and missing width hooks.

## 8. Recommendation

**Merge with attribution — then amend the plan before any implementation.**

Merge map for the winning plan author (Stage 4 / plan amend session):

| Keep from | Content |
|-----------|---------|
| All clean seats | Amend-then-accept; roles + 3 steps; default OFF; stopwatch deferred |
| **cursor-muse** (lead) | A1 segmented lock; A2 combined config flow; A3 unit-typed constraint clamp; A4 five-site role table + split keypad digit vs preset; A6 search/labels/parity/verify commands; A7 stopwatch wording; A8 font-scale/clamp note |
| **antigravity** | Fold: Timer list sibling budget or stack; HE SystemText sizing; optional alarm padding / coupled HH:mm–:ss scale (founder gates); live string (or safe) step codec; stale figurative copy; keypad scroll if hero grows; stopwatch 60 Hz note in OPEN-THREADS |
| **claude** | Fold: explicit `BoxWithConstraints` (or equivalent) as named Task 3 work; fix 384 vs 320 prose; separate search item for size |
| **codex** (original) | Fold: fontScale worked example into tests; English-search scope honesty |

**Do not** pick a single Stage 1 winner as sole plan text — muse is leanest executable core; antigravity’s unique layout risks would otherwise drop.

**Do not** re-run Stage 1 unless founder rejects the shared architecture (unlikely given 3/3 amend-then-accept).

## 9. Decision gates for the human (answer before plan amend / build)

**Answered 2026-12-01 (founder):**

1. Size control → **A** segmented  
2. Keypad presets → **A** plain `Text` (vertical figurative stack considered; not chosen)  
3. Timer list → **A** inline + width budget  
4. Narrow alarm → **A** clamp-only  
5. fontScale → **A** scale then clamp in dp  
6. Search Hebrew → **A** English-only match this PR  

## 10. Suggested next step

1. ~~Founder answers §9 gates~~ done.  
2. ~~Amend plan~~ done (`figurative_digit_sizes-cursor.plan.md`).  
3. Execute on a feature worktree when founder says go — still no default-ON flip. Commit research corpus when asked.
