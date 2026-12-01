---
agent: antigravity
model: gemini-4-neon-high
stage: 1
task_id: figurative-digit-sizes
date: 2026-12-01
baseline_commit: 20ee94b7d5f1afc7d9725365e8e9d61fbb4833a1
independence: confirmed
inputs_consulted:
  - tmp/.multi-agent-convergence-protocol.md
  - AGENTS.md
  - app/src/main/java/com/elroi/lemurloop/domain/lemurdigits/LemurGlyph.kt
  - app/src/main/java/com/elroi/lemurloop/domain/lemurdigits/AlarmFigurativeClockFormatter.kt
  - app/src/main/java/com/elroi/lemurloop/ui/lemurdigits/LemurTimeRow.kt
  - app/src/main/java/com/elroi/lemurloop/ui/lemurdigits/AlarmFigurativeClock.kt
  - app/src/main/java/com/elroi/lemurloop/ui/lemurdigits/LemurGlyphImageVectors.kt
  - app/src/main/java/com/elroi/lemurloop/ui/lemurdigits/LemurDigit0.kt
  - app/src/main/java/com/elroi/lemurloop/ui/lemurdigits/LemurColon.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerControls.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerFocusScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerKeypadScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerSettingsScreen.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerCreation.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerLayoutRules.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/CountdownTimer.kt
  - app/src/main/java/com/elroi/lemurloop/ui/activity/AlarmActivity.kt
  - app/src/main/java/com/elroi/lemurloop/ui/activity/TimerRingActivity.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchSettingsScreen.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchFormatter.kt
  - app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsManager.kt
  - app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsSearch.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsSearchLabels.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/SettingsViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/TimerSettingsDataStore.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/TimerSettingsRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/ui/theme/Type.kt
  - app/src/main/AndroidManifest.xml
  - app/src/main/res/values/strings.xml
  - app/src/main/res/values-he/strings.xml
  - app/src/main/res/values-iw/strings.xml
  - gradle/libs.versions.toml
  - app/src/test/java/com/elroi/lemurloop/HebrewResourceParityTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/lemurdigits/LemurGlyphMapperTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/lemurdigits/AlarmFigurativeClockFormatterTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/manager/SettingsSearchTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/screen/settings/SettingsSubScreenRoutesTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/viewmodel/SettingsCompactionTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/timer/TimerLayoutRulesTest.kt
  - app/src/test/java/com/elroi/lemurloop/data/repository/TimerSettingsRepositoryImplTest.kt
  - docs/design/lemur-figurative-digits/LEMUR-FIGURATIVE-DIGITS-SPEC.md
  - docs/design/lemur-figurative-digits/LESSONS.md
  - docs/agents/ARCHITECTURE.md
  - docs/agents/OPEN-THREADS.md
  - docs/product/research/lemur-figurative-digits/README.md
  - docs/RTL-LOCALIZATION.md
  - docs/HEBREW-TRANSLATION-GLOSSARY.md
---

# Stage 1 (Independent Fan-Out) Plan Review — Figurative Digit Size Scale

## Recommendation

**Amend then accept.** Do not implement the Composer-authored plan as-is, and do not reject the overall architecture. Centralizing role baselines in a pure-domain `FigurativeDigitSizes` Application Programming Interface (API), using three discrete steps (Compact, Default, Large), holding the figurative Settings toggle OFF by default, and deferring Stopwatch are the right structural decisions. However, code verification against baseline commit `20ee94b7d5f1afc7d9725365e8e9d61fbb4833a1` uncovered **seven concrete failure modes** — including immediate horizontal clipping of timer preset buttons even at Compact, sibling starvation of timer list labels and overflow menus, a Scale-Independent Pixels (sp) versus Density-Independent Pixels (dp) clamping unit mismatch under Android system font scaling, coupled-ratio distortion and Hebrew 12-hour text overflow on the ringing alarm, a guaranteed second cold-start visual flash plus 28–40 duplicate DataStore collectors, an internal arithmetic contradiction in the plan's own width physics, and a Settings control choice (`Slider` instead of `SingleChoiceSegmentedButtonRow`) that contradicts existing Settings conventions. Apply Amendments A1 through A9 below before starting implementation.

---

## Reasoning (Verified Against Baseline `20ee94b7`)

All factual claims below were checked against the repository at commit `20ee94b7d5f1afc7d9725365e8e9d61fbb4833a1` and marked `[verified]` or `[unverified]`.

### 1. Shared `FigurativeDigitSizes` Roles and Width Clamp — Sound Concept, Broken Details

The domain layer already isolates glyph mapping and advance metrics cleanly in [LemurGlyph.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/lemurdigits/LemurGlyph.kt) (`DIGIT_VIEWPORT_WIDTH = 60f`, `DIGIT_VIEWPORT_HEIGHT = 100f`, `COLON_VIEWPORT_WIDTH = 30f`, `PERIOD_VIEWPORT_WIDTH = 48f`, and `LemurGlyphMetrics.rowAdvance`) `[verified]`. Adding `FigurativeDigitSizes` beside it keeps sizing pure-Kotlin and Java Virtual Machine (JVM) testable. However, the plan's clamp design has **four concrete failure modes**:

1. **Unit-mismatch and system `fontScale` failure (`sp` vs `dp`):**
   - [LemurTimeRow.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/lemurdigits/LemurTimeRow.kt) lines 63–66 define `TextUnit.toDigitHeightDp()` as `with(LocalDensity.current) { this@toDigitHeightDp.toDp() }`, which multiplies `.sp` by `density.fontScale` `[verified]`.
   - The plan defines `heightSp(role, step)` in `sp` and `maxHeightDp(glyphs, maxWidthDp)` in `dp`, then specifies `min(scaled, cap)` without specifying the conversion order.
   - **Concrete failure:** `fontScale = 1.3` (Android Large Display/Font Accessibility (a11y) setting) + clamping `heightSp` against `maxHeightDp` *before* calling `.toDigitHeightDp()` → rendered height is `cap * 1.3` dp, exceeding `maxWidthDp` by **30%** and clipping horizontally. Even when `.toDigitHeightDp()` runs *before* clamping, `TimerFocus` Default (`72.sp * 1.3 = 93.6 dp`) exceeds the 360 dp phone cap (`74.3 dp`), collapsing Default and Large to identical clamped sizes.
2. **Unbounded or wrong-scope width source (`LocalConfiguration` vs sibling constraints):**
   - Task 3 says *"available width from configuration/constraints"*.
   - **Concrete failure:** Using `LocalConfiguration.current.screenWidthDp` inside [TimerScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt) (`TimerRow`, line 189) or [TimerKeypadScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerKeypadScreen.kt) (presets row, line 111) compares a **single** `TimerDigits` against the entire screen width (`360–411 dp`), ignoring outer padding, card padding, and sibling controls — so the clamp **never triggers** while the row overflows. Conversely, using `BoxWithConstraints` inside an unweighted `Row` child lets earlier children consume full remaining width and starves later siblings (detailed in Section 3 below).
3. **Division-by-zero and non-positive constraint edge cases:**
   - The formula `maxWidthDp * (DIGIT_VIEWPORT_HEIGHT / rowAdvance)` is unguarded in Task 1.
   - **Concrete failure:** `glyphs = emptyList()` (`rowAdvance == 0f`) → `Float.POSITIVE_INFINITY` or `NaN` passed to `Modifier.size(...)`; `maxWidthDp <= 0f` (possible during tight Compose layout passes) → negative or zero height without an explicit floor/guard.
4. **Guaranteed second cold-start flash and 28–40x DataStore collector fan-out:**
   - [AlarmActivity.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/activity/AlarmActivity.kt) lines 874–879 conditionally compose `AlarmFigurativeClock` inside `if (figurativeEnabled)` where `rememberFigurativeLemurDigitsEnabled()` starts at `produceState(initialValue = false)` ([LemurTimeRow.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/lemurdigits/LemurTimeRow.kt), lines 78–87) `[verified]`.
   - [TimerKeypadScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerKeypadScreen.kt) invokes `TimerDigits` **14 times** on one screen (1 hero at line 94, 3 presets at line 111, 10 keypad digits at line 134) `[verified]`; [TimerScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt) invokes it up to **20 times** (`TimerLimits.MAX_TIMERS = 20` in [CountdownTimer.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/timer/CountdownTimer.kt), line 31) `[verified]`.
   - **Concrete failure:** Implementing a parallel `rememberFigurativeDigitSizeStep()` (Plan File Map and Task 3) inside `AlarmFigurativeClock` or inside `if (figurativeEnabled)` in [TimerControls.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerControls.kt) guarantees a **3-stage visual jump** for Compact/Large users on every alarm wake: frame 0 `AlarmSystemTextClock` (`enabled = false`) → frame 1 `AlarmFigurativeClock` enters composition for the first time with `produceState(initialValue = Default)` (`118.sp`) → frame 2 DataStore emits `Compact`/`Large` and the clock jumps size a second time. Simultaneously, `TimerKeypadScreen` spawns **28** separate DataStore collectors (up to **40** on `TimerScreen`), each waking on unrelated writes to `user_settings` DataStore.

### 2. Discrete Compact/Default/Large (0.85 / 1.0 / 1.15) vs Continuous Slider — Agree on Discrete Steps, Reject `Slider` UI Control

- **Agree on 3 discrete steps (`0.85 / 1.0 / 1.15`):** Continuous float ranges are harder to taste-lock, localize, and test, and width caps render fine-grained upper increments meaningless on narrow screens. Keeping 3 named steps is sound.
- **Reject Material3 `Slider(steps = 1)` in favor of `SingleChoiceSegmentedButtonRow`:**
  - The plan claims *"prefer Slider with discrete steps under the figurative toggle for consistency with other Settings rows"*. Verification of [SettingsScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsScreen.kt) proves the opposite `[verified]`:
    - All **6** existing `Slider`s in `SettingsScreen.kt` (lines 505, 724, 754, 776, 818, 870) control **numeric ranges** (10–120 seconds, 1–60 seconds, 0–20 minutes, 0–60 minutes, 0–5 snoozes, 1–10 math problems) AND mutate **in-memory draft state** (`_draftAlarmDefaults`), never writing to DataStore live `[verified]`.
    - All discrete named mode choices in `SettingsScreen.kt` use **`SingleChoiceSegmentedButtonRow` + `SegmentedButton`** (lines 658–668 for Guided Wizard vs Simple Setup; lines 891–901 for smile fallback None vs Math), already imported at lines 66–68 `[verified]`. Likewise, [TimerSettingsScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerSettingsScreen.kt) uses `FilterChip` rows for named enum modes (lines 84–88, 119–124) and `Slider` only for numeric volume/ramp (lines 101, 112) `[verified]`.
  - **Concrete failures of a 3-tick `Slider` here:**
    1. **Float-truncation bug if copied from existing rows:** Every `Slider` in `SettingsScreen.kt` uses `it.toInt()` (lines 507, 726, 756, 778, 820, 872) `[verified]`. On `valueRange = 0f..2f, steps = 1`, binary floating-point snapping values like `0.99999994f` or `1.9999999f` truncate via `.toInt()` to `0` or `1`, making Large or Default unreachable (must use `.roundToInt()`).
    2. **Live DataStore write storm:** Calling `settingsManager.save...` from `Slider.onValueChange` fires repeated disk transactions during drags unless buffered with local state until `onValueChangeFinished`.
    3. **Weak discoverability and Right-to-Left (RTL) / TalkBack clarity:** A 3-tick `Slider` displays only the active step label unless custom tick captions are bolted on, whereas `SingleChoiceSegmentedButtonRow` shows all three localized labels (`Compact`, `Default`, `Large`) at once, supports `enabled = isFigurativeLemurDigitsEnabled` directly on each `SegmentedButton`, mirrors cleanly in Hebrew RTL, and issues exactly one DataStore write per tap.

### 3. Baseline Numbers (`118 / 54 / 72 / 40 / 28`) — Four Verified Layout Physics Failures

All five `TimerDigits` call sites and the single `AlarmFigurativeClock` call site were verified `[verified]`. Standard Material3 `Typography` defaults apply because [Type.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/theme/Type.kt) overrides only `bodyLarge` `[verified]`. Advance widths from [LemurGlyph.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/lemurdigits/LemurGlyph.kt): Hours:Minutes (`HH:mm`) = `4*60 + 30 = 270` (`2.7 * height`); `:ss` = `30 + 2*60 = 150` (`1.5 * height`); Hours:Minutes:Seconds (`HH:mm:ss`) = `6*60 + 2*30 = 420` (`4.2 * height`); single digit = `60` (`0.6 * height`) `[verified]`.

| Call site | File & line `[verified]` | Current Material3 OFF size | Proposed role & Default / Large | Glyph advance | Rendered width at `fontScale = 1.0` (Default / Large) | Available width on 360 dp / 411 dp phone | Verdict |
|---|---|---|---|---|---|---|---|
| Ringing alarm `HH:mm` | `AlarmActivity.kt:876`, `AlarmFigurativeClock.kt:67` | `64.sp` (`HH:mm:ss`) | `AlarmHourMinute`: `118` / `135.7` | `270` (`2.7x`) | `318.6` / `366.4 dp` | `296` / `347 dp` (`padding(32.dp)`) | **Clips on 360 dp even at Default; Large clips on 411 dp** |
| Ringing alarm `:ss` + period | `AlarmFigurativeClock.kt:77,84,93` | `32.sp` (`a`) | `AlarmSeconds`: `54` / `62.1` | `150` (+ `48` English (EN) or Hebrew (HE) `Text`) | EN: `114.9` / `130.9 dp`; HE: `:ss` + `54–62.sp` bold `" לפנה״צ"` | `296` / `347 dp` | **HE 12-hour `SystemText` wraps/clips; independent clamp breaks `118:54` ratio** |
| Timer focus countdown | `TimerFocusScreen.kt:76` | `displayLarge` (`57.sp`) | `TimerFocus`: `72` / `82.8` | `420` (`4.2x`) | `302.4` / `347.8 dp` | `312` / `363 dp` (`padding(24.dp)`) | **Fits 411 dp; on 360 dp Large clamps to `74.3 dp` (+3% over Default)** |
| Timer keypad hero | `TimerKeypadScreen.kt:94` | `displayMedium` (`45.sp`) | `TimerFocus`: `72` / `82.8` | `420` (`4.2x`) | `302.4` / `347.8 dp` | `328` / `379 dp` (`padding(16.dp)`) | **Fits width on 411 dp, but Column has NO `verticalScroll` → Start button clips vertically** |
| Timer list row | `TimerScreen.kt:189` | `titleLarge` (`22.sp`) | `TimerList`: `40` / `46.0` | `420` (`4.2x`) | `168.0` / `193.2 dp` | `304` / `355 dp` **shared with label + 48 dp menu** | **Crushes label to `62.8 dp` at Large on 360 dp (`4.8 dp` at `fontScale = 1.3`)** |
| Timer keypad digit keys (`0`–`9`) | `TimerKeypadScreen.kt:134` | `headlineSmall` (`24.sp`) | `TimerMicro`: `28` / `32.2` | `60` (`0.6x`) | `16.8` / `19.3 dp` | ~`104` / `121 dp` per key (`weight(1f)`) | **Safe horizontally** |
| Timer keypad presets (`00:01:00`, `00:05:00`, `00:10:00`) | `TimerKeypadScreen.kt:111` | `labelLarge` (`14.sp`) | `TimerMicro`: `28` / `32.2` | `420` (`4.2x`) **x 3 buttons** | `3 * (117.6 + 24) + 16 = 440.8 dp` (Compact `387.9 dp`, Large `493.7 dp`) | `328` / `379 dp` (unweighted `Row`, no scroll) | **CRITICAL: Clips off-screen EVEN AT COMPACT on both 360 dp and 411 dp phones** |

Concrete failure details:

1. **Plan's own arithmetic contradiction (`384 dp` vs `320 dp`):** Locked Decisions says *"`HH:mm:ss` advance 420 → width ≈ `4.2xheight`; ~76 dp max on ~384 dp usable"*, while Task 1 says *"width cap for advance 420 @ 320 dp ≈ 76.19"*. Because `384 / 4.2 = 91.43 dp` whereas `320 / 4.2 = 76.19 dp`, the Locked Decisions prose misstated the usable width by `64 dp` `[verified]`.
2. **Timer presets overflow at every step including Compact:** [TimerCreation.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/timer/TimerCreation.kt) line 58 defines 3 presets (`1m`, `5m`, `10m`), each formatted as `"%02d:%02d:%02d"` (`420` advance) in [TimerKeypadScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerKeypadScreen.kt) lines 108–114 inside an unweighted `Row(horizontalArrangement = Arrangement.spacedBy(8.dp))` `[verified]`. At `TimerMicro = 28.sp`, even **Compact (`23.8.sp`)** needs `3 * (99.96 + 24 dp TextButton horizontal padding) + 16 = 387.9 dp`, exceeding both `328 dp` (360 dp phone) and `379 dp` (411 dp phone). If `BoxWithConstraints` is added inside `TimerDigits`, presets 1 and 2 measure unclamped (`141.6 dp` each) while preset 3 receives only the leftover `44.8–95.8 dp` and shrinks asymmetrically to a tiny stub.
3. **Timer keypad vertical overflow:** [TimerKeypadScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerKeypadScreen.kt) lines 87–93 use a non-scrollable `Column(Modifier.fillMaxSize().padding(padding).padding(16.dp))` `[verified]`. Bumping the hero from `45.sp` to `72–82.8.sp` plus keypad keys to `28–32.2.sp` raises body height to ~`600+ dp` (+ `64 dp` top bar + system bars ≈ `710+ dp`, higher at `fontScale = 1.3` or landscape — neither `MainActivity` nor `AlarmActivity` locks orientation in [AndroidManifest.xml](../../../../app/src/main/AndroidManifest.xml) lines 42–63 `[verified]`), clipping the Start button off the bottom.
4. **`TimerRow` label and menu starvation:** In [TimerScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt) lines 183–194, `Row` holds `Text(Modifier.weight(1f))`, unweighted `TimerDigits`, and unweighted `TimerRowMenu` (`48 dp` `IconButton`) `[verified]`. Compose measures unweighted children before weighted children: at Large (`46.sp`, `fontScale = 1.0`), `TimerDigits` consumes `193.2 dp`, leaving `62.8 dp` for the timer label on a 360 dp phone; at Large + `fontScale = 1.3` (`251.2 dp`), the label collapses to **`4.8 dp`**, and at `fontScale = 1.5` (`289.8 dp`), `TimerDigits` pushes `TimerRowMenu` itself past the card edge.
5. **Alarm Layout A (the ringing-alarm two-row clock: big `HH:mm` over small `:ss` + period) padding, coupled ratio, and Hebrew 12-hour `SystemText`:**
   - [AlarmActivity.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/activity/AlarmActivity.kt) line 858 applies `Modifier.fillMaxSize().padding(32.dp)` (`64 dp` horizontal padding) `[verified]`. On a 360 dp phone (`296 dp` usable), Default `118.sp` (`318.6 dp`) already overflows by `22.6 dp`, so clamping makes Default and Large identical (`109.6 dp`). On a 411 dp phone (`347 dp` usable), Large (`366.4 dp`) clamps to `128.5 dp` (~`1.09x`, not `1.15x`). (Consistent with [LESSONS.md](../../../design/lemur-figurative-digits/LESSONS.md) line 26 noting `118.sp` is already at the width ceiling `[verified]`.)
   - Independent row clamping lets `HH:mm` shrink (`135.7 → 109.6 dp`) while `:ss` stays unclamped (`62.1 dp`), breaking the founder-locked `118:54` (`2.185:1`) proportion down to `1.76:1`.
   - In Hebrew 12-hour mode, [AlarmFigurativeClockFormatter.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/lemurdigits/AlarmFigurativeClockFormatter.kt) lines 39–40 emit `AlarmFigurativePeriod.SystemText` (`" לפנה״צ"` / `" אחה״צ"`), which [AlarmFigurativeClock.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/lemurdigits/AlarmFigurativeClock.kt) lines 93–99 render as `Text(fontSize = AlarmFigurativeSecondsHeight, fontWeight = FontWeight.Bold)` `[verified]`. At `54–62.1.sp` bold, 6–7 Hebrew glyphs plus `:ss` (`81–93 dp`) exceed `296–347 dp` and wrap or clip, and `maxHeightForGlyphs(...)` cannot see `Text` width.
6. **Small-glyph readability floor (Fork 1 vs Fork 2):** [LESSONS.md](../../../design/lemur-figurative-digits/LESSONS.md) lines 25–27 record that cemented cute-face glyphs tinted monochrome muddy around `~64.sp` `[verified]`. That means `TimerList` (`40.sp`, Compact `34.sp`) and `TimerPreset` (`16–18.sp`) will test the limits of Fork 1 (size-only pass on cemented art) before Fork 2 (silhouette redraw); this is acceptable for an opt-in OFF-by-default pass, provided device Quality Assurance (QA) explicitly checks legibility at Compact on `TimerList` and `TimerKeypadScreen`.

### 4. Settings Placement, Persistence, Search, and Internationalization (i18n) — Four Concrete Gaps

- **Placement (under figurative toggle in Help & System, disabled when OFF):** Correct location (`SettingsScreen.kt:1464–1485`) `[verified]`. Disabling and dimming (`alpha = 0.38f`, matching `SettingsScreen.kt:737` and `TimerSettingsScreen.kt:205` `[verified]`) when OFF prevents confusion while preserving the user's selected step across toggle OFF/ON cycles.
- **Gap 1 — Live DataStore write vs Save draft is unspecified:** [SettingsViewModel.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/viewmodel/SettingsViewModel.kt) lines 193–202 explicitly keep `isFigurativeLemurDigitsEnabled` as a **live DataStore write**, excluded from `hasChanges` (lines 231–244) and the Save button `[verified]`. The plan omits this constraint for the size step.
  - **Concrete failure:** Implementing size step inside `_draft*` / `hasChanges` makes toggling figurative ON take effect immediately while changing size requires tapping Save and triggers the "Discard changes?" dialog on back navigation.
- **Gap 2 — Positional `int 0/1/2` storage breaks repo convention and lacks invalid-value fallback:** Every enum/mode setting in [SettingsManager.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsManager.kt) (`ALARM_CREATION_STYLE`, `APP_LANGUAGE`, `PREFERRED_AI_TIER`, `AI_FALLBACK_ORDER`) and [TimerSettingsRepositoryImpl.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/repository/TimerSettingsRepositoryImpl.kt) (`TimerSound`, `TimerVibration`) uses **`stringPreferencesKey`** with safe `fromStored(...)` fallback `[verified]`. Positional `int 0/1/2` breaks if steps are ever reordered or inserted, and the plan specifies no fallback for out-of-range values. (`SettingsManager.clearAll()` at line 632 wipes the entire `user_settings` DataStore, so Danger Zone reset automatically clears the new key `[verified]`.)
- **Gap 3 — Stale existing figurative toggle copy:** [strings.xml](../../../../app/src/main/res/values/strings.xml) lines 812 & 814, [values-he/strings.xml](../../../../app/src/main/res/values-he/strings.xml) lines 810 & 812, [values-iw/strings.xml](../../../../app/src/main/res/values-iw/strings.xml) lines 810 & 812, and [SettingsSearch.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsSearch.kt) line 169 all still describe figurative digits as *"on timer countdowns"* only, omitting the ringing alarm wired in Phase 3 (the alarm Layout A pass) `[verified]`. Placing a size row for "alarm and timer" directly beneath a toggle claiming "timer countdowns" creates contradictory User Interface (UI) copy.
- **Gap 4 — Search matching and Hebrew resource parity:**
  - [SettingsViewModel.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/viewmodel/SettingsViewModel.kt) line 823 runs `searchSettings(query, SettingsSearchRegistry.allItems)` against the English registry strings only, while [SettingsScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsScreen.kt) lines 361–363 render localized labels from [SettingsSearchLabels.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsSearchLabels.kt) `[verified]`. The new `SettingSearchItem` needs rich English search keywords (`"size"`, `"compact"`, `"large"`, `"lemur"`, `"figurative"`, `"digits"`, `"alarm"`, `"timer"`) AND entries in both `SettingsSearchLabels.titleRes` and `SettingsSearchLabels.descriptionRes`.
  - [HebrewResourceParityTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/HebrewResourceParityTest.kt) lines 18–23 require `values-he/strings.xml` and `values-iw/strings.xml` to stay byte-identical (currently verified identical) `[verified]`. Hebrew copy must follow [HEBREW-TRANSLATION-GLOSSARY.md](../../../HEBREW-TRANSLATION-GLOSSARY.md) (`שעון מעורר` / `טיימר`, never `אזעקה`) `[verified]`.

### 5. Stopwatch Deferred on `.cc` — Correct Gate, Missing 60 Hertz (Hz) Performance & Width Context

- **Verified ground truth:** [StopwatchScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchScreen.kt) is live (wired at `LemurLoopNavGraph.kt:125`, superseding the stale note in [docs/product/research/lemur-figurative-digits/README.md](../lemur-figurative-digits/README.md) line 25) and renders plain `Text` with `fontFeatureSettings = "tnum"` at lines 118–128 and 175–188 `[verified]`. [StopwatchFormatter.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchFormatter.kt) lines 22 and 24 always include `.` (Minutes:Seconds.Centiseconds (`MM:SS.cc`) under 1 hour; `H:MM:SS.cc` at 1 hour and above), which forces `LemurGlyphMapper.parseTimeText` ([LemurGlyph.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/lemurdigits/LemurGlyph.kt), lines 69–77) to return `Fallback` `[verified]`.
- **Verdict:** **Deferring Stopwatch is the right gate.** Including a decimal policy in this Pull Request (PR) would mix an un-gated art/User Experience (UX) decision (hybrid `Text` `.cc` vs omitting centiseconds vs authoring a new decimal glyph) into a sizing pass.
- **Missing gate criterion to record in Task 4 docs:** [StopwatchScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchScreen.kt) lines 62–72 tick at **`~60` Frames Per Second (fps)** (`withFrameNanos` + `delay(16L)`) while running `[verified]`. Each cemented glyph is a dense potrace `ImageVector` ([LemurDigit0.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/lemurdigits/LemurDigit0.kt) is **611 lines** of Bezier paths; [LemurColon.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/lemurdigits/LemurColon.kt) is **342 lines**) `[verified]`. Re-rasterizing changing centisecond `ImageVector`s at 60 Hz risks frame drops, AND `HH:MM:SS.cc` reaches 10–11 characters (`540+` advance). Record both the **60 Hz rendering budget** and the **10+ character `H:MM:SS.cc` width** alongside the `.` policy in `OPEN-THREADS.md` / `LEMUR-FIGURATIVE-DIGITS-SPEC.md` so Task 5 strongly favors hybrid plain `Text` `.cc` (or 1 Hz figurative `MM:SS` + `Text` `.cc`) without re-discovering the jank risk late.
- **TimerRing confirmation:** [TimerRingActivity.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/activity/TimerRingActivity.kt) lines 113–148 show only the timer label and a Dismiss button (zero countdown digits) `[verified]`, confirming the plan's lock not to wire `TimerRing`.

### 6. Default Figurative Flag Still Held OFF — No Conflict; Right Sequencing

- **Verified ground truth:** [SettingsManager.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsManager.kt) line 310 defaults `isFigurativeLemurDigitsEnabledFlow` to `false`; [SettingsViewModel.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/viewmodel/SettingsViewModel.kt) line 196 initializes `StateFlow` to `false`; [OPEN-THREADS.md](../../../agents/OPEN-THREADS.md) line 30 and [LESSONS.md](../../../design/lemur-figurative-digits/LESSONS.md) line 29 document the 2026-12-01 founder hold `[verified]`.
- **Verdict:** No conflict. Running the Fork 1 size pass behind the OFF-by-default flag lets the founder evaluate readability across alarm and timer at Compact / Default / Large on device without exposing unaccepted art to default users. Ensure toggling OFF preserves the stored `FigurativeDigitSizeStep` and keeps classic `AlarmSystemTextClock` / Material `Text` paths completely untouched.

### 7. Missing Tests, Silent-Skip Paths, and Settings Registry Gaps

1. **Silent-skip in `SettingsSubScreenRoutesTest` (`descriptionRes` and section identifiers (IDs) unchecked):** [SettingsSubScreenRoutesTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/ui/screen/settings/SettingsSubScreenRoutesTest.kt) lines 25–29 only assert `SettingsSearchLabels.titleRes(item.id) != R.string.settings_screen_title` `[verified]`. Forgetting to add the new ID to `SettingsSearchLabels.descriptionRes(id)` silently displays `"Search settings..."` (`R.string.settings_search_hint`, line 88) while all tests stay green! Similarly, no test guards that every `SettingSearchTarget.Section(sectionId)` matches a real section ID (`"MORNING"`, `"WAKEUP"`, `"ACCOUNTABILITY"`, `"INTELLIGENCE"`, `"HELP"`).
2. **Incomplete Verification commands (skips parity and registry tests):** The plan's Verification section only runs `--tests "com.elroi.lemurloop.domain.lemurdigits.*"`, which skips `HebrewResourceParityTest`, `SettingsSubScreenRoutesTest`, `SettingsSearchTest`, and `SettingsCompactionTest` `[verified]`. Continuous Integration (CI) runs the full `./gradlew :app:testDebugUnitTest` (`AGENTS.md`) `[verified]`.
3. **No persistence round-trip or `SettingsViewModel` live-write test:** The plan marks persistence testing as *"optional ... if pattern exists"*. A real JVM DataStore test pattern already exists in [TimerSettingsRepositoryImplTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/data/repository/TimerSettingsRepositoryImplTest.kt) lines 163–178 (`PreferenceDataStoreFactory` with temp directory) `[verified]`, and a ViewModel test pattern exists in [SettingsCompactionTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/ui/viewmodel/SettingsCompactionTest.kt) `[verified]`. Add tests locking: (a) `FigurativeDigitSizeStep.fromStored` handles `null`, unknown strings, and round-trips all 3 values; (b) `SettingsViewModel.updateFigurativeDigitSizeStep(...)` delegates to `SettingsManager` AND leaves `hasChanges.value == false`.
4. **Silent-skip risk if `TimerDigits(..., role = ...)` has a default argument:** If `role` has a default parameter, any of the 5 call sites can silently fall back to the wrong role. Make `role: FigurativeDigitRole` a **required** parameter (no default) so the Kotlin compiler forces every call site to declare its role explicitly.
5. **Missing `FigurativeDigitSizesTest` boundary cases:** Add tests for `emptyList()` (no divide-by-zero), `maxWidthDp <= 0f`, `fontScale = 1.3f` / `1.5f` applied before clamping, coupled Alarm `HH:mm` + `:ss` scaling ratio preservation, and `TimerPreset` / `TimerRow` width budgets at 360 dp and 411 dp.
6. **Zero `androidTest` coverage in repo:** `app/src/androidTest` does not exist (`app/src/` contains only `main` and `test`) `[verified]`. Because JVM unit tests cannot catch Compose clipping, Task 4's manual device QA checklist MUST explicitly include: 360 dp / compact width (or Display Size = Large), Android Font Size = Large (`fontScale > 1.0`), Hebrew 12-hour alarm Preview, `TimerKeypadScreen` presets + Start button reachability, and `TimerScreen` row label + overflow menu visibility at Large.

---

## Actionable Amendments (Apply Before Implementation)

- **Amendment A1 (Roles & `TimerKeypadScreen` fix):** Split `TimerMicro` into `TimerKeypadKey` (`28.sp`, single-digit keypad buttons at `TimerKeypadScreen.kt:134`) and `TimerPreset` (`16.sp` baseline, 8-glyph preset buttons at `TimerKeypadScreen.kt:111`). In `TimerKeypadScreen.kt:108–114`, give the preset `Row` `Modifier.fillMaxWidth()`, give each preset `TextButton` `Modifier.weight(1f)` with compact `contentPadding = PaddingValues(horizontal = 4.dp)` (or wrap the row in `horizontalScroll`), and clamp each preset against its equal 1/3 slot width. Add `.verticalScroll(rememberScrollState())` to `TimerKeypadScreen.kt:87–93` so the Start button never clips vertically.
- **Amendment A2 (Unit-safe `dp` clamping + `fontScale`):** Define pure-domain `clampedHeightDp(role, step, glyphs, maxWidthDp, fontScale = 1f): Float` where `scaledDp = role.baselineSp * step.multiplier * fontScale` is computed **before** clamping against `maxHeightDp(glyphs, maxWidthDp)`, with guards `if (advance <= 0f || maxWidthDp <= 0f) return 0f`. Pass `LocalDensity.current.fontScale` from Compose and pass the resulting `.dp` directly to `LemurTimeRow`. Fix the `384 dp` vs `320 dp` arithmetic contradiction in Locked Decisions (`384 / 4.2 = 91.43 dp`; `320 / 4.2 = 76.19 dp`), and consider setting `TimerFocus` baseline to `68.sp` (instead of `72.sp`) if Compact/Default/Large differentiation on 360 dp phones matters (`57.8 / 68.0 / 74.3 dp` vs `61.2 / 72.0 / 74.3 dp`).
- **Amendment A3 (`TimerRow` sibling protection):** In `TimerScreen.kt:183–194`, either (a) lower `TimerList` baseline to `32.sp` and clamp against an explicit reserved budget `maxWidth = (cardInnerWidth - 48.dp - 96.dp).coerceAtLeast(120.dp)` so the label (`>= 96 dp`) and overflow menu (`48 dp`) are never starved, OR (b) stack `TimerDigits` on a second line beneath the label + overflow menu row when figurative is ON (keeping `TimerList = 40.sp` cleanly readable at all 3 steps and at `fontScale = 1.3`).
- **Amendment A4 (Alarm Layout A padding, coupled scaling, and Hebrew 12-hour period):**
  1. Reduce horizontal padding on `AlarmFigurativeClock`'s container in `AlarmActivity.kt:858` (e.g., move `padding(horizontal = 32.dp)` to buttons/label and keep `16.dp` horizontal padding on the clock → `328 dp` on 360 dp phones, `379 dp` on 411 dp phones) so Default `118.sp` (`318.6 dp`) fits 360 dp phones and Large `135.7.sp` (`366.4 dp`) is genuinely larger than Default on 411 dp phones.
  2. Couple `AlarmHourMinute` and `AlarmSeconds` scaling in `FigurativeDigitSizes.alarmHeightsDp(hhmmGlyphs, maxWidthDp, step, fontScale)`: compute `effectiveScale = min(step.multiplier * fontScale, maxHeightDp(hhmmGlyphs, maxWidthDp) / AlarmHourMinute.baselineSp)` and apply `effectiveScale` to both `AlarmHourMinute` (`118f`) and `AlarmSeconds` (`54f`) so the locked `118:54` ratio never distorts when clamped.
  3. Scale `AlarmFigurativePeriod.SystemText` (`AlarmFigurativeClock.kt:95`) to `0.55f * alarmSecondsHeight` with `maxLines = 1, softWrap = false` (or `TextOverflow.Ellipsis`), matching `AlarmSystemTextClock`'s 2:1 clock-to-period ratio (`64.sp` / `32.sp`), so Hebrew 12-hour `" לפנה״צ"` / `" אחה״צ"` never wraps or clips at Large.
- **Amendment A5 (Atomic `FigurativeDigitsConfig` collection):** Expose ONE `figurativeDigitsConfigFlow: Flow<FigurativeDigitsConfig>` (mapping both `IS_FIGURATIVE_LEMUR_DIGITS_ENABLED` and `FIGURATIVE_LEMUR_DIGITS_SIZE_STEP` from the same DataStore `Preferences` snapshot, with `.distinctUntilChanged()`) in `SettingsManager`. Collect it ONCE per screen (`AlarmActivity`, `TimerScreen`, `TimerFocusScreen`, `TimerKeypadScreen`) via a single helper `rememberFigurativeDigitsConfig()` (or provide via a `CompositionLocal`) and pass `sizeStep` into `AlarmFigurativeClock` and `TimerDigits`. Eliminates both the guaranteed 2nd alarm-wake size flash and the 28–40x collector fan-out.
- **Amendment A6 (Settings UI control & persistence contract):**
  1. Replace the 3-tick `Slider` with **`SingleChoiceSegmentedButtonRow` + 3 `SegmentedButton`s** (`Compact`, `Default`, `Large`), matching `SettingsScreen.kt:658,891`. Set `enabled = isFigurativeLemurDigitsEnabled` on each button and dim the row title/subtitle (`alpha = 0.38f`) when OFF. (If founder overrides and insists on `Slider`, mandate `value.roundToInt()` and local drag state committing to DataStore only in `onValueChangeFinished`.)
  2. Store as **`stringPreferencesKey("figurative_lemur_digits_size_step")`** (`"compact"` / `"default"` / `"large"`) with `FigurativeDigitSizeStep.fromStored(raw: String?): FigurativeDigitSizeStep` defaulting unknown/null values to `Default`.
  3. Explicitly specify that `figurativeDigitSizeStep` is a **live DataStore write** in `SettingsViewModel` (outside `_draft*` / `hasChanges`), matching `isFigurativeLemurDigitsEnabled`.
- **Amendment A7 (Settings search, copy & i18n):**
  1. Update stale toggle descriptions in `values/strings.xml:812,814`, `values-he/strings.xml:810,812`, `values-iw/strings.xml:810,812`, and `SettingsSearch.kt:169` to mention both alarm and timer.
  2. Add `SettingSearchItem(id = "figurative_lemur_digits_size", ...)` with rich English keywords, add both `titleRes` and `descriptionRes` branches in `SettingsSearchLabels.kt`, and add byte-identical Hebrew strings to `values-he` and `values-iw`.
- **Amendment A8 (Tests & Verification):**
  1. Require `role: FigurativeDigitRole` with no default value on `TimerDigits`.
  2. Expand `SettingsSubScreenRoutesTest` to assert `SettingsSearchLabels.descriptionRes(item.id) != R.string.settings_search_hint` and valid `Section` IDs for **all** items in `SettingsSearchRegistry.allItems`.
  3. Add unit tests for `FigurativeDigitSizesTest` (including empty glyphs, `<= 0` width, `fontScale > 1f`, coupled Alarm ratio), `FigurativeDigitSizeStep.fromStored` round-trip/fallback, and `SettingsViewModel` live-write + `hasChanges == false`.
  4. Change Verification in the plan to run full `./gradlew :app:testDebugUnitTest` (covering `HebrewResourceParityTest`, `SettingsSubScreenRoutesTest`, `SettingsCompactionTest`, and `domain.lemurdigits.*`) plus expanded Task 4 device QA cases (Hebrew 12-hour alarm Preview, `fontScale > 1.0`, `TimerKeypadScreen` presets + Start button, `TimerScreen` row label + overflow menu).
- **Amendment A9 (Stopwatch Task 5 documentation lock):** In Task 4 docs (`OPEN-THREADS.md` and `LEMUR-FIGURATIVE-DIGITS-SPEC.md`), record that the future Stopwatch gate must decide **both** the `.` / `.cc` visual policy **and** the **60 Hz potrace `ImageVector` performance budget** plus `H:MM:SS.cc` (10+ glyph) width cap.

---

## Risks and Unknowns

- **Risk to Amendment A1 (`TimerPreset` at `16.sp`):** At `16.sp` (Compact `13.6.sp`), cemented white-mask potrace faces are tiny and may read as dark blobs rather than cute lemurs (per [LESSONS.md](../../../design/lemur-figurative-digits/LESSONS.md) line 25 `[verified]`). Keeping presets as plain `Text` (or using short labels like `"1m"`, `"5m"`, `"10m"`, which naturally trigger `LemurGlyphMapper` fallback to `Text`) may look cleaner than 16 dp figurative rows — this is a founder taste call.
- **Risk to Amendment A4 (changing `AlarmActivity` padding):** Reducing horizontal padding on `AlarmFigurativeClock` in `AlarmActivity.kt:858` shifts the visual margin of the clock slightly closer to screen edges relative to the Snooze/Dismiss buttons below it. Verify on device (both portrait and landscape) that `16.dp` side padding still feels balanced on the founder's SM-S928B (`~384–411 dp` width) `[unverified on device]`.
- **Risk to Amendment A3 (`TimerRow` stacking vs `32.sp` inline):** Stacking `TimerDigits` below the label in `TimerScreen.kt:183` makes each timer card ~`40–48 dp` taller, showing fewer simultaneous timers on screen (up to 20 timers allowed). Conversely, keeping it inline at `32.sp` shrinks the digits noticeably compared to the plan's `40.sp` target.
- **Unknown — Cold-start `produceState(false)` flash on `AlarmActivity`:** Amendment A5 eliminates the **second** size-step flash, but the existing timer-wiring pass (Phase 2) carry-over (frame 0 flashing `AlarmSystemTextClock` before DataStore emits `enabled = true`, noted in `LESSONS.md:29` `[verified]`) remains unless `SettingsManager` preloads/caches a `StateFlow` at `Application.onCreate` or reads synchronously once. Fixing that is out of scope unless founder wants it folded in.
- **Unknown — Exact SM-S928B effective `smallestScreenWidthDp` and `fontScale`:** Baseline `118.sp` was founder-verified on Samsung SM-S928B (`LESSONS.md:25–26` cites `~384 dp` `[verified]`), which varies with Samsung Display Zoom settings. Exact visual threshold for "muddy" at `32–40.sp` can only be judged on-device.

---

## What You Would Need to Be Wrong

My **Amend then accept** recommendation would be over-engineered (and the original plan closer to shippable as-is) **only if all of the following were true**:

1. `TimerKeypadScreen` presets were intentionally moved out of `TimerDigits` (so `TimerMicro = 28.sp` only touched single-digit keypad keys) AND `TimerKeypadScreen` was only ever used on tall viewports (`>= 800 dp` height) at `fontScale = 1.0`. (At baseline `20ee94b7`, `TimerKeypadScreen.kt:111` calls `TimerDigits` for all 3 presets inside an unweighted `Row`, and the screen has no `verticalScroll` `[verified]`.)
2. LemurLoop only targeted `>= 411 dp` phones at `fontScale = 1.0` in English 24-hour mode — in which case `TimerRow` label squeezing, `AlarmActivity` `padding(32.dp)` clipping at Default `118.sp`, and Hebrew 12-hour `SystemText` wrapping would rarely surface. (LemurLoop explicitly supports Hebrew RTL localization and arbitrary Android devices `[verified]`.)
3. The founder strongly prefers a 3-tick `Slider` over `SingleChoiceSegmentedButtonRow` for the tactile "size slider" mental model despite every other discrete mode picker in `SettingsScreen.kt` using `SingleChoiceSegmentedButtonRow`. (If so, Amendment A6 reduces to keeping `Slider` with `roundToInt()` + `onValueChangeFinished` + explicit tick labels, while A1–A5 and A7–A9 still stand.)

---

## Open Questions for the Human

1. **`TimerKeypadScreen` presets (`00:01:00`, `00:05:00`, `00:10:00`):** Should presets use a smaller `TimerPreset` figurative role (`~16.sp` in equal-weight buttons), keep a scrollable horizontal row at a larger size, or stay plain `Text` (since cemented faces muddy below `~30.sp`)?
2. **`TimerRow` list layout when figurative is ON (`TimerScreen.kt:183`):** Do you prefer keeping `TimerDigits` inline beside the timer label at a smaller baseline (`~32.sp` with a reserved label width budget), or stacking `TimerDigits` onto its own line inside the card so `40.sp`–`46.sp` fits cleanly even on 360 dp phones and larger Android font scales?
3. **Settings UI widget (`SingleChoiceSegmentedButtonRow` vs `Slider`):** Are you good switching from a 3-tick `Slider` to a 3-option `SingleChoiceSegmentedButtonRow` (`Compact | Default | Large`, matching Alarm creation style and Smile fallback in `SettingsScreen.kt`), or do you specifically want a `Slider`?
4. **System `fontScale` behavior for vector figurative digits:** When a user raises Android system Font Size (e.g. `1.3x`), should figurative digits scale with `fontScale` (clamped in `dp` after scaling, so Large/Default may merge on narrow screens), or should figurative roles be `dp`-based (controlled exclusively by LemurLoop's Compact/Default/Large step so `AlarmLayoutA` and `TimerFocus` keep predictable proportions)?
