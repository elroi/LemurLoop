---
agent: claude
model: claude-sonnet-5
stage: 1
task_id: figurative-digit-sizes
date: 2026-12-01
baseline_commit: 20ee94b7d5f1afc7d9725365e8e9d61fbb4833a1
independence: confirmed
inputs_consulted:
  - app/src/main/java/com/elroi/lemurloop/ui/lemurdigits/AlarmFigurativeClock.kt
  - app/src/main/java/com/elroi/lemurloop/ui/lemurdigits/LemurTimeRow.kt
  - app/src/main/java/com/elroi/lemurloop/domain/lemurdigits/LemurGlyph.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerControls.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerFocusScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerKeypadScreen.kt
  - app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsManager.kt
  - app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsSearch.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsScreen.kt (lines ~110-120, ~470-900, ~1460-1490)
  - app/src/main/java/com/elroi/lemurloop/ui/theme/Type.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchFormatter.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchScreen.kt
  - app/src/main/res/values/strings.xml, values-he/strings.xml, values-iw/strings.xml (figurative keys only)
  - docs/design/lemur-figurative-digits/LESSONS.md
  - AGENTS.md (this repo's shared agent instructions)
  - git grep / git log for file-existence and call-site verification (no other agent passes read)
---

# Figurative digit size scale — Stage 1 review (claude)

## Recommendation

**Amend then accept.** The shared-role architecture, discrete size step, and width-clamp-wins principle are the right shape, and every file the plan names exists with the signature it describes — this is not a plan written against stale ground truth. But it is not safe to hand to a builder as-is: it has an internal arithmetic contradiction in its own width-physics example, it omits how the clamp is actually wired into two screens that have **no width-reading code today**, and it collapses five real Timer call sites (five different current font sizes) into three roles without saying which call site gets which role — the gaps that matter most are in Task 3, not in the architecture.

## Reasoning

**1. Shared `FigurativeDigitSizes` roles + width clamp — sound, with one caveat.** [verified] `AlarmFigurativeClock.kt:32-33` and `TimerControls.kt:54` are exactly the two call sites the plan says they are, and neither currently clamps against available width — `rg BoxWithConstraints` under `ui/` returns nothing, and `AlarmFigurativeClock` reads only `LocalConfiguration` for locale, never for width. Centralizing baselines in one domain object is correct and keeps the Phase 3 device-locked alarm numbers out of UI code. The caveat: "width clamp always wins" is stated as a principle but Task 3 only says to apply `min(scaledHeight, maxHeightForGlyphs(...)) with available width from configuration/constraints` — that phrase hides the actual work. For Alarm there is no existing width-measurement hook to attach to. For the Timer list row (`TimerScreen.kt:182-194`) the figurative digits share a `Row` with a weighted `Text` label and a menu icon, so "available width" is not a screen constant — it depends on how much the label and icon claim, which is only known via `BoxWithConstraints` or `onSizeChanged`, neither of which exists in that file today. The plan should name the mechanism (`BoxWithConstraints` around each clamp site) as an explicit task, not leave it as an implementation detail.

**2. Discrete Compact/Default/Large (0.85/1.0/1.15) vs continuous slider — agree.** The "why stepped" rationale (JVM-testable exact multipliers, founder taste is coarse) is sound and matches this repo's existing pattern: `SettingsScreen.kt:505` already uses a stepped `Slider` (`steps = 11` for 10s increments) for a different setting, so a discrete-step `Slider` is not a new UI idiom here [verified].

**3. Baseline numbers — the alarm number is safe; the timer number's own justification is internally inconsistent.** [verified] Alarm 118.sp/54.sp and the "118.sp is the edge before clip" ceiling are not independent claims invented for this plan — `docs/design/lemur-figurative-digits/LESSONS.md:25-26` already documents a **device-verified** result: "`HH:mm` row width ≈ `2.7 × heightDp` ... on ~384 dp-wide phones with 32 dp side padding, ~118 sp is the edge before horizontal clip." That is self-consistent (`HH:mm` advance = 4 digits + 1 colon = 4×60+30 = 270, and 270/100 = 2.7, matching `LemurGlyphMetrics` exactly). This means **Default (1.0×) at 118.sp is already sitting at the documented clip edge on the reference device.** Large (1.15×) scales that to 135.7.sp — a size the plan's own prior lesson says will clip — unless the clamp is real and tested on-device, not just described. This is the single most load-bearing fact in the plan and the plan does not call it out; it only says "Alarm baselines... Compact/Large scale from that" as if scaling were free.

   Separately, the plan's own **timer** physics example contradicts itself: the locked-decisions table states "`HH:mm:ss` advance 420 → width ≈ `4.2×height`; ~76 dp max on ~**384 dp** usable," but Task 1's test spec says "width cap for advance 420 @ **320 dp** ≈ 76.19." Both can't be true: `384 / 4.2 ≈ 91.4`sp, not 76; `320 / 4.2 ≈ 76.19`sp, matching the Task 1 number. One of the two usable-width figures in the plan is simply wrong — most likely the table's "384 dp" is a copy-paste of the alarm's reference device width, not the timer's actual usable width budget. A builder who codes the table's number and a builder who codes the test's number will ship different clamp behavior from the same plan.

**4. Settings placement — mostly complete, confirm registry entries.** [verified] The figurative toggle already exists at `SettingsScreen.kt:1472-1483`, the search registry has a `figurative_lemur_digits` entry at `SettingsSearch.kt:167-172`, and `enabled = <other flag>` gating an adjacent control is an established pattern (`SettingsScreen.kt:744`, `enabled = isOutputEnabled`). The plan's ask (new `SettingSearchItem`, three locale strings) is the right, minimal set. Not addressed: whether the new size-step row needs its own search entry distinct from the existing figurative-toggle entry, or whether the existing entry's description should be updated to mention sizing — `SettingsSearchLabels`/registry conventions elsewhere in this file suggest each control gets its own row, so this is likely one more `SettingSearchItem` than the plan's file map implies.

**5. Stopwatch deferred on `.cc` — correct gate.** [verified] `LemurGlyphMapper.mapChar` (`LemurGlyph.kt`) has no case for `.`, so `StopwatchFormatter`'s `MM:SS.cc` format (confirmed literally in `StopwatchFormatter.kt:19,22`) forces `LemurGlyphParseResult.Fallback` on every call — deferring stopwatch is not caution, it is already a hard blocker in the mapper today. Correct to park it; no decimal policy is owed by this plan.

**6. Default figurative flag held OFF — no conflict.** [verified] `SettingsManager.kt:309-311` defaults `isFigurativeLemurDigitsEnabledFlow` to `false`, matching `IS_FIGURATIVE_LEMUR_DIGITS_ENABLED`'s doc comment ("Default OFF until founder accepts"). A size step stored independently and defaulting to `Default (1.0)` has no interaction with the flag default; `enabled = isFigurativeLemurDigitsEnabled` on the new Slider is the only coupling needed, and that's what's planned.

**7. Missing tests / silent-skip paths / registry gaps — one real gap found beyond the clamp issue above.** The plan names 5 Timer baselines-to-call-sites conceptually as 3 roles (`TimerFocus` 72, `TimerList` 40, `TimerMicro` 28) but [verified] there are **five** `TimerDigits(...)` call sites today, each passing a distinct Material style: `TimerFocusScreen.kt:76` (`displayLarge`, 57.sp default), `TimerKeypadScreen.kt:94` (`displayMedium`, 45.sp, the "keypad hero" the plan folds into the 72.sp `TimerFocus` role), `TimerScreen.kt:189` (`titleLarge`, 22.sp, the list row), `TimerKeypadScreen.kt:111` (`labelLarge`, 14.sp, duration preset chips inside `TextButton`s), and `TimerKeypadScreen.kt:134` (`headlineSmall`, 24.sp, the digit-pad buttons). [verified via `Type.kt`: the app overrides only `bodyLarge`, so every other Material style is the unmodified M3 default.] The plan's `TimerMicro` baseline (28.sp) is written as "micro/keypad digits," but that phrase covers two call sites whose *current* rendered sizes differ by 1.7×  (24.sp pad buttons vs 14.sp preset chips). Forcing both to an identical 28.sp figurative height means the preset-chip row gets a ~2× figurative-digit jump relative to its current text size while sitting inside a `TextButton` with Material's default padding — a real risk of the glyph row overflowing or visually dwarfing the chip's label padding, not covered by the plan's device-checklist ("timer focus/list on timer + alarm Preview" never mentions the keypad preset row or digit pad). File map Task 3 should enumerate the five call sites explicitly and assign each one a role, rather than naming three roles and leaving the mapping implicit.

   One more gap: the Settings registry currently has **one** figurative entry; adding a size-step control without its own `SettingSearchItem` means searching "size" or "compact" in Settings search won't find the new row (per this repo's documented rule: "A registry row alone... a new row needs a `SettingSearchItem`").

## Risks and unknowns

- **[Unique, highest severity] Large step on Alarm HH:mm (135.7.sp) scales past a device-verified clip edge (118.sp) with no existing width-measurement code to clamp it.** Concrete failure: user sets step to Large on a phone at or near the reference width (~384 dp usable, per `LESSONS.md`); `AlarmFigurativeClock` has no `BoxWithConstraints`/`onSizeChanged` today, so unless Task 3 adds one, the role×step scale is applied unclamped and `HH:mm` clips horizontally on the ringing alarm screen — the one screen this feature cannot silently break, because it's what founder device-QA already gated on in Phase 3.
- **[Unique] Internal contradiction in the plan's own timer width-physics worked example** (384 dp vs 320 dp usable width for the same `HH:mm:ss` advance-420 calculation) means a builder following the locked-decisions table and a builder following the Task 1 test spec will implement different clamp ceilings from the same document.
- **[Unique] Five Timer call sites, three named roles, no explicit mapping** — risk concentrated in the keypad preset chips (`labelLarge`, 14.sp today) jumping to 28.sp inside a `TextButton`, a context the plan's device checklist doesn't mention testing.
- Settings search: the plan's file map says "search registry" singular; if the size-step row doesn't get its own `SettingSearchItem`, it's unreachable by search even though it's reachable by scrolling.
- Risk to my own recommendation: I am treating the `LESSONS.md` "~118 sp is the edge" claim as load-bearing for the Large-step risk, but that line is itself marked as an approximation ("approximate... compute before bumping"), not a hard device failure log for 135.7.sp specifically — the actual clip point could be a few sp higher or lower than I'm assuming. The direction of the risk (scaling toward a known-approximate ceiling without a new clamp mechanism) holds regardless of the exact number.

## What you would need to be wrong

If Task 3's "apply `min(scaledHeight, maxHeightForGlyphs(...))`" already implies — in the plan author's intent — that a `BoxWithConstraints` wrapper goes around *every* role consumer including `AlarmFigurativeClock`, and the file map's silence on this is just terseness rather than a gap, then amendment (1) collapses to "make the implicit explicit" rather than "add missing design work." I'd also be wrong about the severity of the Timer call-site gap if the composing agent already intends `TimerMicro` to apply only to the digit-pad buttons and planned a fourth, unnamed role for the preset chips — but nothing in the plan text supports that reading; "TimerMicro... micro/keypad digits" explicitly groups both under one baseline.

## Open questions for the human

1. Is the Alarm Large-step clip risk (118.sp → 135.7.sp against a device-verified ~118.sp edge) acceptable to ship with an *unspecified* clamp mechanism, or must Task 3 explicitly add `BoxWithConstraints` (or equivalent) to `AlarmFigurativeClock` before this plan is approved? This changes whether Task 3 is scoped as written or needs a sub-task.
2. Should the plan fix the 384 dp vs 320 dp discrepancy before building, or is 320 dp (the Task 1 test's number) simply the intended usable-width constant and the locked-decisions table prose is the typo? Either answer is fine, but the plan currently asserts both.
3. Do the keypad preset chips and digit-pad buttons get the same `TimerMicro` role as currently written, or does the plan need a fourth role (or an explicit "accept the preset-chip size jump") — this changes the Task 3 scope and the device QA checklist.
