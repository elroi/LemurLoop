---
agent: codex
model: gpt-5
stage: 1
task_id: figurative-digit-sizes
date: 2026-12-01
baseline_commit: 20ee94b7d5f1afc7d9725365e8e9d61fbb4833a1
independence: compromised — a broad git grep accidentally returned isolated matching lines from older, unrelated Stage 1 reports; no current figurative-digit-sizes peer output was read, and the unrelated lines were not used
inputs_consulted:
  - user-supplied Figurative digit size scale plan and Stage 1 task
  - tmp/.multi-agent-convergence-protocol.md
  - /Users/elroi/.codex/memories/MEMORY.md
  - AGENTS.md instructions supplied in the session
  - git status and git worktree list at the baseline checkout
  - app/src/main/java/com/elroi/lemurloop/domain/lemurdigits/AlarmFigurativeClockFormatter.kt
  - app/src/main/java/com/elroi/lemurloop/domain/lemurdigits/LemurGlyph.kt
  - app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsManager.kt
  - app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsSearch.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchFormatter.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerCreation.kt
  - app/src/main/java/com/elroi/lemurloop/ui/activity/AlarmActivity.kt
  - app/src/main/java/com/elroi/lemurloop/ui/lemurdigits/AlarmFigurativeClock.kt
  - app/src/main/java/com/elroi/lemurloop/ui/lemurdigits/LemurTimeRow.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsSearchLabels.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerControls.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerFocusScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerKeypadScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/SettingsViewModel.kt
  - app/src/main/res/values/strings.xml
  - app/src/main/res/values-he/strings.xml
  - app/src/main/res/values-iw/strings.xml
  - app/src/test/java/com/elroi/lemurloop/HebrewResourceParityTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/lemurdigits/AlarmFigurativeClockFormatterTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/lemurdigits/LemurGlyphMapperTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/manager/SettingsSearchTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/timer/TimerLayoutRulesTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/screen/settings/SettingsSubScreenRoutesTest.kt
  - docs/agents/OPEN-THREADS.md
  - docs/design/lemur-figurative-digits/LEMUR-FIGURATIVE-DIGITS-SPEC.md
  - docs/design/lemur-figurative-digits/LESSONS.md
  - docs/product/research/lemur-figurative-digits/lemur-figurative-digits-s1-antigravity.md (accidental grep excerpt only; unrelated prior task; not used)
  - docs/product/research/timer-voice-cues/timer-voice-cues-s1-cursor-gemini.md (accidental grep excerpt only; unrelated prior task; not used)
  - docs/product/research/timer-voice-cues/timer-voice-cues-s1-cursor-glm.md (accidental grep excerpt only; unrelated prior task; not used)
  - docs/product/research/xtreme-stopwatch-plan/xtreme-stopwatch-plan-s1-antigravity.md (accidental grep excerpt only; unrelated prior task; not used)
  - docs/product/research/xtreme-stopwatch-plan/xtreme-stopwatch-plan-s1-cursor-glm.md (accidental grep excerpt only; unrelated prior task; not used)
---

# Recommendation

**Amend, then accept.** Keep the shared named roles, three discrete steps, Settings placement, default-OFF gate, and stopwatch deferral. Do not implement the current clamp or the single `TimerMicro` role as written: the clamp crosses `sp` and `dp` units, and the 28sp micro baseline can make the existing three-preset row wider than the screen.

The plan is directionally sound, but those are concrete layout failures rather than taste disagreements. The amendments below are a bounded correction, not a re-scope.

## Findings and required amendments

### 1. Clamp only after converting both operands to the same unit

**High severity.** [verified] [`LemurTimeRow.kt`](../../../../app/src/main/java/com/elroi/lemurloop/ui/lemurdigits/LemurTimeRow.kt) converts a `TextUnit` baseline to `Dp` through `LocalDensity`; therefore an `sp` baseline changes in rendered `dp` when font scale changes. [verified] The plan instead defines `heightSp(...)`, `maxHeightDp(...)`, then says to apply `min(scaledHeight, cap)`. Those numbers are not commensurate.

Concrete failure: font scale 2.0 + Default timer focus + 320dp glyph allowance → scaled value is numerically 72sp and the proposed cap is about 76.19dp → numeric `min(72, 76.19)` selects 72 → converting 72sp at that font scale produces roughly 144dp → the supposedly capped `HH:mm:ss` row is roughly 605dp wide and clips.

Amend Task 1 and Task 3 so domain code provides baselines/multipliers and glyph advance math, while Compose does:

1. convert scaled `sp` to rendered `Dp` using the current `Density` and font scale;
2. calculate the cap from the actual local width constraint;
3. take `min(scaledHeightDp, capHeightDp)`; and
4. pass that `Dp` to `LemurTimeRow`.

Add a test whose operands are explicitly named by unit, plus a non-default-font-scale case. A `Float`-only `min` test can bless the dimensional bug.

### 2. Split keypad digits from preset strings

**High severity.** [verified] [`TimerKeypadScreen.kt`](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerKeypadScreen.kt) has two materially different small uses of `TimerDigits`: single digit-pad characters and three preset buttons in one horizontal `Row`. [verified] [`TimerCreation.kt`](../../../../app/src/main/java/com/elroi/lemurloop/domain/timer/TimerCreation.kt) supplies three presets, and every preset is formatted as `HH:mm:ss`. [verified] The locked glyph metrics in [`LemurGlyph.kt`](../../../../app/src/main/java/com/elroi/lemurloop/domain/lemurdigits/LemurGlyph.kt) give `HH:mm:ss` an advance of 420 units, or width `4.2 × height`.

Concrete failure: if `TimerMicro = 28sp` is applied to both uses, the three preset glyph rows alone require about `3 × 4.2 × 28 = 352.8dp` at default font scale, before the Row's 16dp total spacing and before any `TextButton` content padding. That already exceeds the roughly 352dp content width of a 384dp screen after the screen's verified 16dp side padding; Large is wider still. Per-child clamping against the whole Row does not solve the aggregate width.

Amend the role table and call-site map:

- `TimerKeypadHero`: 72sp, subject to actual constraints;
- `TimerKeypadDigit`: 28sp for the one-character pad buttons;
- `TimerPreset`: retain a separately taste-locked small baseline near the current label-sized rendering, or change the preset layout to weighted cells and clamp each glyph row to its cell after button padding;
- `TimerFocus` and `TimerList`: keep the proposed 72sp and 40sp as device-validation candidates.

Do not let the generic name `TimerMicro` silently assign the same size to one glyph and an eight-glyph string.

### 3. Make the source of available width executable, not optional prose

**Medium severity.** [verified] the current call sites provide no width to `TimerDigits`. The focus screen has 24dp side padding, the keypad has 16dp side padding, the list places the timer beside a weighted label and an overflow button, and the alarm parent has 32dp side padding. See [`TimerFocusScreen.kt`](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerFocusScreen.kt), [`TimerScreen.kt`](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt), [`TimerKeypadScreen.kt`](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerKeypadScreen.kt), and [`AlarmActivity.kt`](../../../../app/src/main/java/com/elroi/lemurloop/ui/activity/AlarmActivity.kt).

Concrete failure: using `LocalConfiguration.screenWidthDp` instead of the composable's actual constraint treats padded or sibling-occupied width as available → the arithmetic cap passes → the row still clips in its real slot.

Amend Task 3 to require constraint-derived width at each consumer, including sibling/button padding. Name the mechanism (`BoxWithConstraints`, a custom measured layout, or an explicit allotted width) rather than “configuration/constraints.” Test width math in Java Virtual Machine (JVM) tests and verify the actual constraint wiring on-device.

### 4. Keep the three steps, but harden persistence

I agree with Compact/Default/Large at 0.85/1.0/1.15. A continuous slider would add false precision while caps erase part of its range. A Material 3 Slider with `steps = 1` does represent three selectable positions; a segmented row would also be acceptable if device review finds the named states clearer. This is a product judgment, not a verified repository fact.

**Medium severity.** [verified] the existing boolean preference explicitly defaults to false in [`SettingsManager.kt`](../../../../app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsManager.kt). The new integer preference does not yet exist. The plan does not specify decoding malformed or future values.

Concrete failure: stored integer outside 0–2 + ordinal array indexing → exception during Flow mapping → settings and every consumer collecting the step can fail instead of falling back.

Require an explicit stable codec (`0 -> Compact`, `1 -> Default`, `2 -> Large`, else `Default`) and tests for absent, valid, and invalid stored values. Make the persistence round-trip test required, not optional. Initialize the Compose collector to Default so a stored enabled flag does not first render Compact.

### 5. Settings placement is right; search and internationalization are not complete yet

Directly under the figurative toggle, disabled while OFF, is coherent. Persisting the dormant step while the main flag remains OFF does not conflict with the founder hold.

**Medium severity.** [verified] search filtering in [`SettingsSearch.kt`](../../../../app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsSearch.kt) operates on hard-coded English `title`, `description`, and `section` strings. [verified] display labels are separately localized through [`SettingsSearchLabels.kt`](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsSearchLabels.kt). Consequently, adding Hebrew resources localizes the result after it is found but does not make a Hebrew query find it.

Concrete failure: app locale Hebrew + user searches the localized Hebrew size label → registry still compares the query with English fields → no result.

The plan must choose and state one of two scopes: (a) accept English-only search matching and test only registry/display wiring, or (b) make the searchable corpus resolve localized strings before matching. Do not claim localized search from resource additions alone.

Also decide the click target. [verified] `Section("HELP")` expands and scrolls to the Help & System section, while exact-row scrolling requires an `InlineAction` handled by `SettingsViewModel` and `SettingsScreen`. If “search finds the size row” means navigation to the row, add `scroll_figurative_digit_size`, its handler, and a row offset; a registry entry alone reaches only the section.

Required coverage: `SettingsSearchLabels` title and description mappings, target behavior, English matching (and Hebrew matching only if chosen), and identical `values-he`/`values-iw` resources. [verified] [`HebrewResourceParityTest.kt`](../../../../app/src/test/java/com/elroi/lemurloop/HebrewResourceParityTest.kt) enforces byte identity.

### 6. Baselines: preserve the alarm lock; treat timer values as hypotheses

[verified] 118sp/54sp are both in [`AlarmFigurativeClock.kt`](../../../../app/src/main/java/com/elroi/lemurloop/ui/lemurdigits/AlarmFigurativeClock.kt) and recorded as founder/device locked in the [design spec](../../../design/lemur-figurative-digits/LEMUR-FIGURATIVE-DIGITS-SPEC.md) and [lessons](../../../design/lemur-figurative-digits/LESSONS.md). Default should preserve those values when width allows; narrower devices and large font scales legitimately invoke the cap.

The 72sp focus, 40sp list, and 28sp keypad-digit values are reasonable starting hypotheses, not yet taste locks. [verified] the existing timer derives figurative height from Material typography at each call site, so 40sp and 28sp are not merely centralizing today's values; they deliberately change them. Device acceptance must cover the smallest supported width, large font scale, long timer labels, the preset row, and Compact/Default/Large. The known smaller-surface muddiness risk remains documented in the [lessons](../../../design/lemur-figurative-digits/LESSONS.md).

### 7. Stopwatch deferral is correct, but “automatic” reuse is not

[verified] [`StopwatchFormatter.kt`](../../../../app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchFormatter.kt) emits `MM:SS.cc` or `H:MM:SS.cc`; [verified] the mapper accepts digits and colon only, so the period forces whole-row fallback; [verified] [`StopwatchScreen.kt`](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchScreen.kt) currently renders plain `Text`.

Do not force a decimal policy into this pull request. Amend the follow-up wording from “Size step will apply automatically once grafted” to “the same stored step and roles can be reused when explicitly wired after a decimal policy is approved.” Record the three policy choices and the need for a stopwatch-specific role/constraint budget in the open thread. Nothing applies automatically through the current fallback path.

### 8. Expand verification beyond the new math test

The narrow commands in the plan omit existing settings and localization contracts. [verified] [`SettingsSubScreenRoutesTest.kt`](../../../../app/src/test/java/com/elroi/lemurloop/ui/screen/settings/SettingsSubScreenRoutesTest.kt) checks that every registry item has non-fallback labels, and `HebrewResourceParityTest` sits outside the proposed `domain.lemurdigits.*` filter.

Require:

- focused size/codec/search tests;
- the full `./gradlew :app:testDebugUnitTest` suite;
- device checks at Compact/Default/Large with figurative ON and classic rendering OFF;
- alarm Preview plus timer focus, list, keypad hero, digit pad, and all three presets;
- at least one narrow-width configuration and one increased-font-scale configuration; and
- a cold-start check with a saved non-default step.

The setting label should also receive disabled styling and a localized accessibility state description; `enabled = false` on the Slider alone does not define the appearance or spoken name of the surrounding label. This is an amendment recommendation, not a verified current failure.

## Risks and unknowns

- [unverified] No physical-device rendering was performed in this analysis-only pass; the timer taste judgments remain hypotheses until founder/device review.
- [unverified] Material 3's exact Slider accessibility announcement for this dependency version was not executed. Explicit localized state semantics should be verified rather than assumed.
- [verified] The existing `rememberFigurativeLemurDigitsEnabled()` creates a DataStore collector at each composable call. A parallel size-step helper would add another collector per timer row. This is not proven harmful at current list sizes, but passing screen-level state is cleaner and should be considered.
- [verified] the default-OFF hold is documented in the spec, lessons, and open threads. Size work can land behind it without changing exposure, provided no default is flipped.

## What I would need to be wrong

The strongest case against my amendments would be evidence that `heightSp` is only a misleading name and the implementation always converts to `Dp` before comparing with the cap, plus an explicit call-site map that excludes preset strings from the 28sp role or reallocates each preset enough measured width. Those two implementation details would remove the two high-severity failures. They are not present in the reviewed plan.

## Open questions for the human

1. Should Settings search match Hebrew queries, or is localized result display with English-only matching an accepted existing limitation? This changes whether the search architecture is in scope.
2. Is 28sp intended only for the one-character keypad buttons, or also for the three `HH:mm:ss` preset labels? The latter requires a layout change or a distinct smaller role.
3. Is accessibility font scaling expected to enlarge figurative image glyphs until the width ceiling, or should figurative glyph size ignore font scale? Either policy can be implemented, but it must be explicit before the clamp tests are frozen.
