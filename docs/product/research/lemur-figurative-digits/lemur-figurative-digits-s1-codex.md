---
agent: codex
model: gpt-5
stage: 1
task_id: lemur-figurative-digits
date: 2026-11-30
baseline_commit: b499b3bb87532c36f97492d81aa8eafeb883f338
independence: confirmed
inputs_consulted:
  - "Task prompt, including the embedded ARTIFACT PLAN named lemur_figurative_digits"
  - "tmp/.multi-agent-convergence-protocol.md"
  - "/Users/elroi/.codex/memories/MEMORY.md (fan-out workflow registry only; no task conclusions)"
  - "Baseline commit metadata, tree, selected git history, and worktree/status metadata for b499b3bb87532c36f97492d81aa8eafeb883f338"
  - "Baseline git grep results over app/src/main/java/com/elroi/lemurloop/ui/**, app/src/main/java/com/elroi/lemurloop/util/**, app/src/test/**, and app/src/androidTest/** for time rendering, layout direction, semantics, font scale, image descriptions, settings, and large type"
  - "AGENTS.md (provided in the task context)"
  - "gradle/libs.versions.toml"
  - "app/build.gradle.kts"
  - "app/src/main/AndroidManifest.xml"
  - "app/src/main/java/com/elroi/lemurloop/ui/theme/Type.kt"
  - "app/src/main/java/com/elroi/lemurloop/ui/theme/Color.kt"
  - "app/src/main/java/com/elroi/lemurloop/ui/theme/Theme.kt"
  - "app/src/main/java/com/elroi/lemurloop/ui/MainScreen.kt"
  - "app/src/main/java/com/elroi/lemurloop/ui/navigation/HomeTab.kt"
  - "app/src/main/java/com/elroi/lemurloop/ui/activity/AlarmActivity.kt"
  - "app/src/main/java/com/elroi/lemurloop/ui/activity/TimerRingActivity.kt"
  - "app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmListScreen.kt"
  - "app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmDetailScreen.kt"
  - "app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmCreationWizard.kt"
  - "app/src/main/java/com/elroi/lemurloop/ui/screen/onboarding/OnboardingScreen.kt"
  - "app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt"
  - "app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerFocusScreen.kt"
  - "app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerControls.kt"
  - "app/src/main/java/com/elroi/lemurloop/ui/components/AlarmComponents.kt"
  - "app/src/main/java/com/elroi/lemurloop/domain/timer/CountdownTimer.kt"
  - "app/src/main/java/com/elroi/lemurloop/domain/timer/TimerLayoutRules.kt"
  - "app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsManager.kt"
  - "app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsSearch.kt"
  - "app/src/main/java/com/elroi/lemurloop/ui/viewmodel/SettingsViewModel.kt"
  - "app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsSearchLabels.kt"
  - "docs/agents/ARCHITECTURE.md (section index and subsystem summaries)"
  - "docs/agents/OPEN-THREADS.md"
  - "docs/RTL-LOCALIZATION.md"
  - "Android Developers: https://developer.android.com/guide/topics/ui/accessibility/principles"
  - "Android Developers: https://developer.android.com/develop/ui/compose/accessibility/semantics"
  - "Android Developers: https://developer.android.com/develop/ui/compose/accessibility/merging-clearing"
  - "Android Developers: https://developer.android.com/develop/ui/compose/accessibility/scalable-content"
  - "Android Developers: https://developer.android.com/develop/ui/views/graphics/vector-drawable-resources"
  - "Android Developers: https://developer.android.com/develop/ui/compose/accessibility/testing"
  - "Android Developers: https://developer.android.com/design/ui/mobile/guides/foundations/accessibility"
---

# Recommendation: Adopt with amendments

Keep the locked Approach A (flat monochrome functional tier) plus Approach B (full-color delight tier), the standard-digit fallback, and Approach C parked. Do **not** approve the listed poses as an alphabet or begin app scaffolding yet. Phase one should produce pose variants and a device-sized recognition study; engineering begins only after every functional glyph and the relevant time strings pass.

The plan has the right product hierarchy but treats the hardest claims as settled too early. Its pose table is a brief, not evidence; its `LemurTimeRow` contract omits current 12-hour suffixes, seconds, fit behavior, settings delivery to the wake Activity, and an exact accessibility utterance; and “same outlines” makes the two tiers constrain each other more than the brand requires.

## Verified baseline findings

- **Time is ordinary Compose text today.** `[verified]` `Type.kt` customizes only `bodyLarge`, using `FontFamily.Default`; the inspected alarm and timer surfaces render their clocks with Material `Text`. This supports the plan's broad context claim, although the actual typography varies by surface rather than coming from one clock style.
- **The ringing alarm is the highest-risk integration.** `[verified]` `AlarmActivity.kt` updates a `LocalTime` every second and renders `HH:mm:ss` at `64.sp`; in 12-hour mode it renders `hh:mm:ss` plus a separate `a` suffix at `32.sp`. `AndroidManifest.xml` makes this a show-when-locked, turn-screen-on, single-instance Activity. A renderer designed only around “digits and colon” is incomplete for this surface.
- **Timer digit surfaces already have a useful boundary.** `[verified]` `TimerControls.kt` defines `TimerDigits`, forces only that subtree to left-to-right (LTR), and currently delegates to `Text`. `TimerFocusScreen.kt` uses it with `displayLarge`; `TimerScreen.kt` uses it with `titleLarge`. `formatCountdown` always returns `HH:mm:ss`, and timers may reach `99:59:59`.
- **The timer ringing Activity does not display a countdown.** `[verified]` `TimerRingActivity.kt` currently renders a title and dismiss button. Calling “timer ring” a big-digit landing surface would silently add product scope, not merely replace a renderer.
- **Stopwatch is a placeholder, not an implemented clock surface.** `[verified]` `HomeTab.kt` routes Stopwatch to `HomeDestination.Unavailable`; the baseline tree contains no stopwatch implementation file. The digit component may be designed for future elapsed time, but phase-one estimates and tests must not count a nonexistent consumer.
- **There are more possible clock consumers than the proposed first Pull Request names.** `[verified]` `AlarmListScreen.kt` uses large formatted `Text`; `AlarmDetailScreen.kt` shows a tappable `42.sp` time; `AlarmCreationWizard.kt` has a review-card time. The plan is sensible to exclude list/settings replacement from the first Pull Request, but should name the exact first consumer rather than “behind settings flag.”
- **The brand palette claim is substantially correct.** `[verified]` `Color.kt` defines `LemurTeal`, `LemurLavender`, `LemurCream`, `LemurDarkTeal`, `LemurWhite`, and `LemurBlack`. `Theme.kt` uses cream/white/black surfaces and disables dynamic color by default. A tint still must use resolved semantic theme colors and measured contrast; a palette name alone is not an accessibility decision.
- **No Lottie, Rive, or Coil dependency exists in the version catalog or app dependency block.** `[verified]` Neither `gradle/libs.versions.toml` nor `app/build.gradle.kts` contains those libraries. The app has Compose vector support, `minSdk = 26`, and `vectorDrawables.useSupportLibrary = true`. Adding an animation or image-loader dependency for static numerals would therefore be new cost.
- **Right-to-left (RTL) behavior is not uniform.** `[verified]` The app declares RTL support and documents Hebrew behavior. Timer countdown/keypad digits are intentionally forced LTR. Alarm clock `Row`s and alarm-list time `Text` are not wrapped in the same explicit local direction in the inspected code. A new shared row can improve consistency, but must scope LTR to the time itself so Hebrew chrome still mirrors.
- **The existing accessibility convention is mixed but recognizable.** `[verified]` Decorative navigation icons commonly use `contentDescription = null`; meaningful logo and action images have localized descriptions. The inspected time `Text` relies on native text semantics. There is no existing custom-glyph time semantics contract to inherit.
- **The settings flag is not a one-line addition.** `[verified]` global settings use Preferences DataStore through `SettingsManager`, state is exposed and edited through `SettingsViewModel`, searchable settings are registered in `SettingsSearch.kt` and mapped to localized labels in `SettingsSearchLabels.kt`, and English plus both Hebrew resource trees must stay aligned. `AlarmActivity` does not currently inject `SettingsManager` or collect a numeral-mode preference.
- **Current automated coverage cannot prove the proposed accessibility contract.** `[verified]` the baseline has 50 Java Virtual Machine (JVM) unit-test files and zero `app/src/androidTest` files, although Compose instrumented-test dependencies are declared. Pure digit-token mapping can be unit-tested; TalkBack, rendered semantics, clipping, contrast, and Activity behavior need instrumented/manual evidence.
- **VectorDrawable is a sound static-runtime format, with a conversion caveat.** `[verified]` Android's official documentation describes VectorDrawable as scalable path/group Extensible Markup Language (XML) and supports Android Studio conversion from Scalable Vector Graphics (SVG). It does not make arbitrary layered SVG artwork automatically portable. Masks, strokes, compound counters, and overlaps must be tested after conversion rather than accepted from the master preview.
- **The official Compose accessibility pieces exist, but the plan's shorthand is underspecified.** `[verified]` Android documents `contentDescription = null` for decorative images, `mergeDescendants` for grouping, and `clearAndSetSemantics` for replacing a complex component's descendants. It also warns that clearing semantics removes the original information and that modifier order matters. “Parent semantics = formatted time, children decorative null” is directionally sound, not yet a complete contract.
- **Font scaling and opacity need real acceptance criteria.** `[verified]` Android's Compose guidance says font scaling affects text but not fixed-size images/layout, recommends testing system font/display settings, and describes typical scaling up to about 3.5×. Android's accessibility guidance calls for at least 4.5:1 text contrast. “High fontScale” and “~50% opacity” are not thresholds or contrast results.

## Pose assessment: treat these as hypotheses

The proposed poses are not likely to survive a one-second glance **as written without structural revisions**. `[unverified]` No pose thumbnails or recognition results exist in the supplied artifact, so this is a visual-structure risk assessment, not a verdict on unseen art.

### 4, 5, and 7

- **4:** The brief asks a body, one limb or tail, and a tucked leg to create a stem, crossbar, and negative-space triangle. In a single-fill silhouette, overlaps tend to close the notch; at small size a limb-width bar tends to disappear. Input: a fused or thin negative-space 4 at dim alarm size → outcome: 4 is read as 7, 9, or an animal rather than a numeral. The replacement rule is that the conventional open or closed 4 skeleton must remain readable after all anatomical cues, stripes, eyes, and internal cuts are removed.
- **5:** A seated animal must manufacture three abrupt features—top bar, vertical, bottom bowl—from naturally curved anatomy. Input: rounded shoulder/back and a tail hook → outcome: 5 becomes S, 6, or an unclassifiable seated creature. The top and stem need deliberately numeral-like edges; the tail may decorate the bottom bowl but must not be the only evidence that it is 5.
- **7:** This is the most salvageable of the three if the top bar is full and the diagonal is continuous. The proposed “outstretched arm or stiff tail” is too fragile as the structural bar. Input: a narrow arm at reduced size → outcome: it vanishes and leaves 1; an oversized tail → outcome: the lemur pose looks forced and the delight tier inherits the awkwardness. Build a conventional 7 first and fit the creature into it, not vice versa.

### 8 versus 0, and 6 versus 9

- **8 versus 0:** Recognition depends on the number of counters, not a “waist pinch” alone. A touching double curl can become one filled mass during SVG-to-VectorDrawable conversion or at small size. Input: closed/merged center or a stripe crossing the 0 → outcome: 8 reads 0, or 0 reads 8. Require two persistent counters for 8 and exactly one for 0 at the smallest shipping size, with tail stripes disabled.
- **6 versus 9:** Bowl placement plus a long stem is a reasonable grammar, but the head is an extra mass exactly where the pair is already dense. Input: upper head mass on 6 or lower body mass on 9 → outcome: either becomes 8 or the pair becomes rotationally ambiguous. Require a visibly open stem end and strongly biased bowl position; do not use eyes, ears, stripe direction, or “which way the lemur faces” as disambiguation.
- **Colon:** Keep a conventional two-dot silhouette. “Two beans” can carry the brand at delight scale; two miniature animals introduce unnecessary recognition noise in the functional tier.

The plan's `>=8/10` gate is also ambiguous: it does not say whether that is per digit, per tester, per size, or pooled across easy and hard digits. Pooling would allow perfect 1s and 0s to hide failing 4s and 5s. Ten responses also make one person's mistake swing the pass rate by ten percentage points.

## Dual-tier assessment

The A+B split is right for LemurLoop because it resolves a genuine conflict: timekeeping needs immediate decoding while onboarding and empty states can spend attention on character. `[unverified]` That judgment follows the locked product roles and current wake-critical surfaces; it is not supported by user preference data in the artifact.

The understated cost is not primarily Android Package Kit (APK) size. Eleven simple functional vectors are likely manageable; the larger cost is two alphabets' art direction, conversion, dark/light contrast, four time formats, multiple sizes, Hebrew layouts, TalkBack, and future revisions. The plan doubles that matrix while describing B as a “painted version” of A.

Replace “same outlines” with **shared recognition skeleton and brand grammar**. A and B should share pose intent, tail-ring motif, proportions where useful, and digit identity. They should not be required to share identical contours. An exact shared outline creates a two-way failure: simplifying A makes B stiff and generic, while enriching B contaminates A's silhouette. Freeze A independently; B may derive from it but may redraw anatomy so long as the numeral remains recognizable and the two sets still feel related.

B should not enter implementation until A passes and ships on one non-wake-critical surface. `[unverified]` This sequencing reduces rework and brand inconsistency, but risks making the initial feature feel less magical; that risk is acceptable because the product lock prioritizes functional legibility.

## Android and Compose contract assessment

### What is sound

- Static VectorDrawable assets, Compose rendering, a typed digit/colon mapping, no per-frame alarm animation, LTR isolation for the clock row, and standard `Text` fallback are all appropriate foundations.
- No Lottie or Rive dependency should be added in version one. `[verified]` Those dependencies are absent today; `[unverified]` a static or simple Compose alpha animation covers the stated first-release needs.
- A single parent accessibility node with decorative glyph children is the right shape. Android's official guidance supports decorative null descriptions and parent replacement/merging semantics.

### What is missing or unsafe

1. **Token coverage.** `LemurTimeRow` must not accept an arbitrary localized string and hope every character maps. It needs an explicit model for digits, colon, and standard-text suffixes. The current alarm needs seconds and ante meridiem/post meridiem (AM/PM); timers need two-digit hours through 99. Unknown tokens must choose the whole-row `Text` fallback, not silently drop a character.
2. **Layout fit.** A `48x80` viewport says nothing about rendered width. The plan needs maximum width, glyph gap, colon width, suffix width, minimum readable height, single-line behavior, and an overflow rule. Input: eight 3:5 glyph boxes plus screen padding and `AM`/`PM` on a narrow device → outcome: clipped seconds, wrapped suffix, or compressed illegible animals. If the full row cannot fit at the approved minimum size, render standard `Text` for the entire value.
3. **Semantic utterance.** Do not expose a raw implementation string as the accessibility label. Create one localized time/duration utterance at the row, clear or hide child semantics, and verify what TalkBack actually says for 24-hour clock time, 12-hour time with period, timer duration, zero values, and Hebrew. Preserve the containing card/button's click role when the row is nested; `clearAndSetSemantics` at the wrong level can erase it.
4. **Font and display scale.** Vector glyphs do not inherit text scaling merely because they replace text. Define the automatic standard-text fallback condition before coding, include an explicit “System digits” user choice, and test font scale plus display size through the supported extremes. The fallback layout itself must not clip; swapping to a `64.sp` Text is not proof of large-text accessibility.
5. **Scoped direction.** Force LTR only around digit tokens and colon. Keep Hebrew labels, controls, swipe direction, and chrome in app RTL. Decide and test where `AM`/`PM` sits visually and how the localized semantic phrase is ordered.
6. **Wake-path availability.** `AlarmActivity` has no current numeral preference input. Do not block first draw on a DataStore read and do not flash from system digits to lemur digits after the user wakes. The implementation plan must choose a stable, fail-open delivery mechanism; unavailable or invalid mode means standard `Text` for that Activity invocation.
7. **Silent fallback observability.** “Settings off or high fontScale” is insufficient. The renderer decision should be a small, deterministic policy with reason codes usable in tests: user-system mode, accessibility scale, unsupported token, insufficient width, asset validation failure, or custom-enabled. Otherwise an unexpected fallback can ship unnoticed and product analytics/screenshots will merely show ordinary digits.
8. **Asset and frame budgets.** Limit functional vectors to static fills/compound paths supported by the importer, measure release APK delta, and compare first-draw/frame behavior against `Text` on the alarm Activity and timer focus screen. A malformed resource should fail the build; a renderer/layout issue should fail open to `Text`. No asset or preference work may delay alarm sound/service behavior.
9. **Test split.** JVM tests cover tokenization, digit-resource mapping, renderer decisions, 12/24-hour formats, and fallback reasons. Instrumented Compose tests cover the merged and unmerged semantics trees, LTR-in-RTL layout, clipping at representative device widths/scales, and accessibility checks. Manual device checks cover TalkBack phrasing, lock-screen alarm first draw, dim mode, and one-second recognition. The current repository's JVM-only suite cannot substitute for these checks.

## Concrete replacement rules

Adopt the plan only with the following text replacing or qualifying its current rules:

1. **Phase one is a design gate only.** Produce at least three structurally different monochrome candidates for each hard family (`4`, `5`, `7`, and `0/8/6/9`) plus one candidate for the remaining digits and colon. No app component, setting, dependency, or production resource is added before the gate.
2. **Test glyphs and time strings, not attractive pose sheets.** Flash randomized silhouettes without briefing at the smallest proposed shipping size and at alarm size, in light, dark, and measured dim colors. Include isolated digits and adversarial strings such as `04:57`, `06:59`, `08:08`, `17:41`, and `19:56`; include `HH:mm:ss` and a 12-hour suffix layout. Record first response, latency, and a per-glyph confusion matrix.
3. **The recognition gate is per glyph and per critical context.** Use at least 20 naive first-response participants; each digit must reach at least 18/20 correct at the smallest functional size, no hard pair may show a repeated systematic substitution, and the alarm-size time strings must be read correctly. Treat this as a product gate, not a claim of statistical certainty. A failing glyph is redrawn structurally; adding detail or briefing the tester is not a fix.
4. **Functional anatomy may yield to the numeral.** Eyes, ears, stripes, limb realism, and even the named pose are optional. The conventional digit skeleton, counters, and stroke endpoints are mandatory. Recognition must survive a one-fill rendering with tail stripes and facial details removed.
5. **Share grammar, not exact outlines.** Tier B inherits pose intent, tail motif, and palette relationship from Tier A but may redraw contours. Tier B begins only after Tier A is frozen and proven on one non-wake-critical surface.
6. **Ship one functional consumer before the wake Activity.** The first engineering slice should use the existing `TimerDigits` boundary on timer focus, behind a default-system user mode. Alarm ring integration is a separate reliability slice after sizing, semantics, fallback, and frame evidence exist. Timer ring and Stopwatch are out until product scope or implementation creates those consumers.
7. **Use a three-state presentation model, not an unexplained boolean.** At minimum represent System, Functional lemur, and Delight/fun eligibility explicitly, even if Delight is initially consumed only by onboarding/empty states. Automatic accessibility/layout fallback overrides the selected custom mode without mutating the saved preference.
8. **Fail the whole row to standard `Text`.** Unsupported tokens, insufficient width, accessibility scale, unavailable preference, or any invalid renderer state never produce a mixed or incomplete clock. `AM`/`PM` remains localized standard text unless a separately tested design covers it.
9. **Specify the accessibility node.** The row exposes exactly one localized clock-time or duration utterance; vector children are decorative; nested click roles remain intact. Passing requires semantics-tree assertions plus actual TalkBack checks in English and Hebrew.
10. **Use contrast, not opacity, as the dim gate.** Resolve foreground/background colors in both themes and require at least 4.5:1 for these information-bearing glyphs. A 50% alpha mock is an additional stress view, not the acceptance criterion.
11. **No new image/animation runtime in version one.** Use static VectorDrawable/Compose resources. Measure compressed APK delta and alarm/timer frame behavior before the wake slice; do not assume “vector” means free.
12. **Name every surface and state before broad rollout.** The implementation plan must inventory alarm ring 12/24-hour plus seconds/suffix, timer focus/list through `99:59:59`, alarm list/detail/wizard, onboarding, empty states, Hebrew RTL, light/dark/dim, system/custom modes, and future-only Stopwatch. Each phase explicitly lists which cells it covers and which remain standard text.

## Recommended sequence

1. Pose variants, converted monochrome test vectors, and the recognition/contrast matrix only.
2. Founder art-direction decision using the recorded confusion matrix; freeze Tier A skeletons and separately approve the looser Tier B relationship.
3. Engineering contract: typed tokens, deterministic fallback policy, semantics phrase, LTR scope, fit calculation, mapping tests, and instrumented test harness—without wake-path adoption.
4. Timer-focus pilot using existing `TimerDigits`; verify semantics, Hebrew, scaling, frame behavior, and user setting.
5. Alarm Activity slice with lock-screen/manual TalkBack/performance evidence and standard-text default on any uncertainty.
6. Delight tier for onboarding/empty state, then optional additional noncritical time surfaces. Animation remains a later independent decision.

This sequence preserves the tiered product lock while preventing scaffolding from turning an untested animal pose into an application programming interface (API) and compatibility commitment.

## Risks and unknowns

### Risks in the plan

- **False-positive design gate:** pooled `8/10` results can pass an alphabet with a dangerous 4/7 or 6/9 confusion. Failure chain: easy digits dominate aggregate → team freezes the set → half-awake user reads the wrong time.
- **Wake-screen layout regression:** fixed boxes plus seconds and period text exceed available width. Failure chain: 12-hour narrow device or large display setting → suffix/seconds clip or wrap → alarm time is misleading exactly when attention is lowest.
- **TalkBack regression:** visual children are hidden but the replacement label is raw or clears an ancestor action. Failure chain: custom semantics modifier at the wrong node → TalkBack announces punctuation/digits unnaturally or loses the tappable card role → accessibility is worse than current `Text`.
- **Silent ordinary-digit rollout:** missing tokens or a late preference load trigger fallback without evidence. Failure chain: unsupported `AM`/`PM`, width, or scale → every real device uses standard `Text` → tests of resource mapping pass while the feature is effectively absent.
- **Brand bifurcation:** identical-outline constraint compromises both tiers. Failure chain: functional redraw changes the shared outline → delight art must be redone, or stays inconsistent → maintenance cost and brand drift grow together.
- **Asset conversion surprise:** counters/masks look correct in SVG but merge or disappear in VectorDrawable. Failure chain: unsupported/complex authoring construct → importer flattens paths → 8/0 or 6/9 changes after the design gate.
- **Scope inflation:** “timer ring” and Stopwatch are treated as existing consumers. Failure chain: renderer work also invents new screens/behavior → estimate and quality matrix expand invisibly → wake-critical QA is diluted.

### Risks in this recommendation

- A design-only first phase delays tangible in-app delight and may over-optimize numerals that would be opt-in for most users.
- Twenty naive participants plus device variants cost more than an informal founder review; the sample still does not simulate a truly half-awake population or prove a population error rate.
- Piloting on timer focus before alarm may bias proportions toward `HH:mm:ss` countdowns and postpone discovering alarm-specific suffix/label constraints.
- Requiring 4.5:1 contrast is conservative for large glyphs and may reduce the intended night-dim aesthetic.
- A three-state model may be premature if the founder intends Tier B never to appear in clocks. That ambiguity should be resolved before persistence is designed.

## What would need to be true for me to be wrong

The strongest case against my sequencing is empirical: actual one-fill thumbnails already exist and, after VectorDrawable conversion, naive users read every glyph and adversarial time string rapidly at the smallest/dimmest target; the full `HH:mm:ss` plus 12-hour suffix fits current alarm layouts; TalkBack announces localized time correctly from the proposed parent semantics; and repeated lock-screen launches show no first-frame regression. If those are true, the plan is closer to engineering-ready than its text demonstrates, and pose thumbnails plus scaffolding could share a phase.

The strongest case against loosening “same outlines” is also visual evidence: one contour set could remain unmistakably tabular in Tier A and become expressive, anatomically coherent art in Tier B without extra structural paths. If a designer demonstrates that across all ten digits, identical outlines are an efficiency rather than a coupling risk.

Finally, if the custom functional tier is strictly opt-in, never the default, and never shown when TalkBack or increased scaling is active, the acceptable recognition threshold and wake-path risk can be lower. That would weaken—not eliminate—the need for a per-glyph gate because an opt-in clock can still convey the wrong time.

## Open questions for the human

1. **What is the saved user choice?** Is the intended control System / Functional lemur / Fun, or is Tier B never a clock choice and only an automatic illustration style? This changes the persistence model, settings copy, search entry, and test matrix.
2. **Which first runtime surface is authorized?** Timer focus is the safer existing boundary; alarm ring proves the core promise but requires wake-critical, 12/24-hour, suffix, and lock-screen evidence. The answer changes phase order and acceptance work.
3. **Must the alarm display seconds and the current leading-zero 12-hour format after the redesign?** A “yes” requires eight glyph slots plus suffix and materially changes sizing; a “no” changes existing product behavior and needs a separate decision.
4. **Is Stopwatch expected in the near-term roadmap or only a future compatibility goal?** If near-term, the renderer must reserve elapsed-time formats and possibly fractions; otherwise it should stay out of version-one scope and estimates.
5. **What research capacity is available for the design gate?** If recruiting 20 naive participants is infeasible, the founder should explicitly accept a weaker gate or fund remote testing; silently treating an internal team review as `8/10` would not test first-glance recognition.

## Final position

**Adopt with amendments.** The strategic direction is sound, VectorDrawable plus Compose is appropriate, and the fallback lock is essential. The plan should not be adopted as written because its recognition gate can hide failing digits, its two tiers are over-coupled, and its Android contract omits several current format, accessibility, layout, settings, and wake-path requirements. Approve phase one only as pose/research evidence; let that evidence earn the engineering scaffold.
