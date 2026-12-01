---
name: Figurative digit sizes
overview: "Shared figurative size roles + a Settings size step (Compact/Default/Large) that multiplies baselines when the flag is ON; timer width-capped; alarm 118/54 at Default; stopwatch deferred on .cc."
todos:
  - id: sizes-api-tests
    content: "Task 1: FigurativeDigitSizes roles, SizeStep multipliers, width-cap JVM tests"
    status: pending
  - id: settings-size-step
    content: "Task 2: DataStore + Settings UI size control under figurative toggle; search registry; EN/he/iw strings"
    status: pending
  - id: wire-alarm-timer
    content: "Task 3: Alarm + TimerDigits roles × SizeStep; clamp to width"
    status: pending
  - id: docs-device
    content: "Task 4: SPEC/LESSONS/OPEN-THREADS + device checklist; no default ON"
    status: pending
  - id: stopwatch-followup
    content: "Follow-up only: stopwatch after .cc policy lock"
    status: pending
isProject: false
---

# Figurative digit size scale

**Slug:** composer

> **For agentic workers:** execute task-by-task on a `feature/*` worktree off `origin/main`. TDD where JVM-testable. Do not flip Settings default ON (founder hold 2026-12-01). Ask before commit/push/PR.

**Goal:** When `isFigurativeLemurDigitsEnabled` is ON, figurative time glyphs use shared size roles, optionally scaled by a user **size step** in Settings, so faces stay readable across alarm and timer (and future surfaces that adopt the same API).

**Architecture:** `FigurativeDigitSizes` holds baseline heights per role. A persisted `FigurativeDigitSizeStep` (Compact / Default / Large) multiplies those baselines. Width clamp always wins so Large cannot clip `HH:mm:ss`. Alarm Layout A at **Default** remains founder-locked **118.sp / 54.sp**. Timer uses role baselines (not Material `fontSize`) when figurative is ON. Stopwatch stays plain `Text` until decimal policy is locked.

**Tech stack:** Kotlin, Jetpack Compose, DataStore via `SettingsManager`, existing `LemurTimeRow` / `TimerDigits` / `AlarmFigurativeClock`.

## Locked decisions

| ID | Lock |
|----|------|
| Trigger | Size bump + size step apply only when figurative flag is ON; flag OFF keeps today’s Material text sizes |
| Shared API | Named roles in `FigurativeDigitSizes` + `FigurativeDigitSizeStep` multiplier; no scattered magic numbers |
| Size control UI | **Stepped control, not a continuous free slider.** Three steps: Compact / Default / Large. Ship as Material3 `Slider` with `steps = 1` (three ticks) **or** a 3-option segmented row — prefer **Slider with discrete steps** under the figurative toggle for consistency with other Settings rows. Continuous float ranges are out of scope (harder to taste-lock and to test). |
| Size step storage | DataStore key beside the flag (e.g. `figurative_lemur_digits_size_step` int 0/1/2). Default = **Default (1.0)**. |
| Multipliers | Compact **0.85**, Default **1.0**, Large **1.15** applied to every role baseline, then `min(scaled, widthCap)` |
| Alarm baselines | **118.sp** (`HH:mm`) / **54.sp** (`:ss` / period) at Default — Phase 3 device lock. Compact/Large scale from that. |
| Timer focus / keypad hero | Baseline **72.sp** (width physics: `HH:mm:ss` advance 420 → width ≈ `4.2×height`; ~76 dp max on ~384 dp usable). Large ≈ 82.8 before clamp. |
| Timer list | Baseline **40.sp**; micro/keypad digits **28.sp** |
| Settings placement | Directly under **Lemur figurative digits** in Help & System; control **enabled only when figurative ON** (disabled + dim when OFF). Add `SettingSearchItem` + EN/`values-he`/`values-iw` strings. |
| Default figurative flag | Still **held OFF** until founder accept after size pass |
| Fork 2 | Still parked; no silhouette redraw |
| TimerRing | Still not a figurative digit consumer |
| Stopwatch | **Out of this plan’s code PRs.** `.` in `MM:SS.cc` forces mapper fallback. Next gate: hybrid Text `.cc` / omit / new glyph. Size step will apply automatically once grafted. |

## Why stepped (not continuous)

- Founder taste is “looks good,” not 1 sp precision.
- Width caps make continuous Large meaningless past ~76 sp on timer.
- Three named steps are searchable, localizable, and JVM-testable (exact multipliers).

```mermaid
flowchart TD
  Flag[figurative flag ON]
  Step[SizeStep Compact Default Large]
  Scale[FigurativeDigitSizes baselines]
  Clamp[width clamp]
  Alarm[Alarm Layout A]
  TimerFocus[Timer focus]
  TimerList[Timer list]
  Flag --> Step
  Flag --> Scale
  Step --> Scale
  Scale --> Clamp
  Clamp --> Alarm
  Clamp --> TimerFocus
  Clamp --> TimerList
```

## Current ground truth (code)

- Alarm figurative sizes: private `118.sp` / `54.sp` in [`AlarmFigurativeClock.kt`](app/src/main/java/com/elroi/lemurloop/ui/lemurdigits/AlarmFigurativeClock.kt)
- Timer figurative height = `style.fontSize.toDigitHeightDp()` in [`TimerControls.kt`](app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerControls.kt)
- Flag: [`SettingsManager.kt`](app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsManager.kt) `isFigurativeLemurDigitsEnabledFlow` default `false`
- Stopwatch: plain `Text` in [`StopwatchScreen.kt`](app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchScreen.kt); format has `.` in [`StopwatchFormatter.kt`](app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchFormatter.kt)
- Metrics: [`LemurGlyph.kt`](app/src/main/java/com/elroi/lemurloop/domain/lemurdigits/LemurGlyph.kt) `LemurGlyphMetrics`

## File map

| File | Responsibility |
|------|----------------|
| Create `domain/lemurdigits/FigurativeDigitSizes.kt` | Role baselines, `SizeStep` enum + multipliers, `heightFor(role, step)`, `maxHeightForGlyphs(...)` |
| Modify `SettingsManager` / `SettingsViewModel` / `SettingsScreen` | Persist + collect size step; discrete Slider under figurative toggle |
| Modify `SettingsSearch.kt` + labels + `values`/`values-he`/`values-iw` | Search + copy |
| Modify `AlarmFigurativeClock.kt` | Role × step (+ clamp if needed) |
| Modify `TimerControls.kt` + timer call sites | Role × step when figurative ON |
| Collect step in `rememberFigurative…` path or parallel `rememberFigurativeDigitSizeStep()` | UI reads one Flow for step |
| SPEC / LESSONS / OPEN-THREADS | Document roles, multipliers, stepped control; stopwatch `.cc` gate |
| Tests | `FigurativeDigitSizesTest`; optional SettingsManager fake for step round-trip if pattern exists |

## Persona review (folded in)

- **Maintainer:** Step enum in domain; Compose only displays it. Alarm baselines named so Phase 3 lock is not a magic couplet in UI.
- **Product/UX:** Slider without the figurative flag ON would confuse; disable until ON. Three labels beat a naked 0–100 track.
- **Reliability:** Clamp after multiply so Large + long timer string never clips.
- **QA:** Device: ON → step Compact/Default/Large on timer focus + alarm Preview; OFF → classic sizes; search finds the size row.

## Implementation tasks

### Task 1: `FigurativeDigitSizes` + `SizeStep` (TDD)

**Files:** `FigurativeDigitSizes.kt`, `FigurativeDigitSizesTest.kt`

- Enum `FigurativeDigitSizeStep { Compact, Default, Large }` with multipliers 0.85 / 1.0 / 1.15
- Roles: `AlarmHourMinute`, `AlarmSeconds`, `TimerFocus`, `TimerList`, `TimerMicro` with baselines 118 / 54 / 72 / 40 / 28 `.sp`
- `heightSp(role, step) = baseline * multiplier` (Float for tests; UI converts via `.sp`)
- `maxHeightDp(glyphs, maxWidthDp)` using `LemurGlyphMetrics.rowAdvance`
- Tests: Default alarm HM = 118; Large timer focus = 72*1.15; width cap for advance 420 @ 320 dp ≈ 76.19; clamp example `min(scaled, cap)`

### Task 2: Settings persistence + UI

- `SettingsManager`: key + `figurativeLemurDigitsSizeStepFlow` + `saveFigurativeLemurDigitsSizeStep`
- `SettingsViewModel` expose + update
- `SettingsScreen`: under figurative switch, discrete Slider (value 0f..2f, steps=1) with label Compact/Default/Large; `enabled = isFigurativeLemurDigitsEnabled`
- Settings search registry + three locale string files
- Follow existing Settings row patterns; no new dependency

### Task 3: Wire alarm + timer

- `rememberFigurativeDigitSizeStep()` (EntryPoint or pass from ViewModel where already injected)
- Alarm: `heightFor(AlarmHourMinute, step)` / `AlarmSeconds`
- `TimerDigits(text, style, role)`: figurative ON → scale height; OFF → `Text(style)`
- Call sites pass `TimerFocus` / `TimerList` / `TimerMicro`
- Apply `min(scaledHeight, maxHeightForGlyphs(...))` with available width from configuration/constraints

### Task 4: Docs + device checklist

- SPEC / LESSONS / OPEN-THREADS: stepped size control; baselines; multipliers; default step = Default; figurative flag still held OFF; stopwatch still blocked on `.cc`
- Device: ON + each step on timer focus/list + alarm Preview; confirm clamp on Large; OFF unchanged

### Task 5 (follow-up — do not implement here)

Stopwatch figurative graft after `.cc` policy; reuse roles × same SizeStep.

## Global constraints

- Branch/worktree off `origin/main`; never commit primary untracked `xtreme-*-plan/` / `tmp/`
- Do not flip figurative default ON
- Do not redraw alphabet / fork 2
- Do not wire TimerRing
- Ask before commit / push / PR / merge

## Verification

```bash
./gradlew :app:testDebugUnitTest --tests "com.elroi.lemurloop.domain.lemurdigits.FigurativeDigitSizesTest"
./gradlew :app:testDebugUnitTest --tests "com.elroi.lemurloop.domain.lemurdigits.*"
```

Device: Settings → figurative ON → size Compact/Default/Large → Timer + Alarm Preview.

## Review integration

- Founder 2026-12-01: increase figures when ON across surfaces → shared baselines + size step.
- Founder “maybe digit-size-slider?” → locked as **discrete 3-step Slider** (not continuous), under the figurative toggle, multiplier on baselines, width clamp wins.
