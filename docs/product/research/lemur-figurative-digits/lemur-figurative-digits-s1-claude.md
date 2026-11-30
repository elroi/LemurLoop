---
agent: claude
model: claude-sonnet-5
stage: 1
task_id: lemur-figurative-digits
date: 2026-11-30
baseline_commit: b499b3bb87532c36f97492d81aa8eafeb883f338
independence: confirmed
inputs_consulted:
  - app/src/main/java/com/elroi/lemurloop/ui/theme/Color.kt
  - app/src/main/java/com/elroi/lemurloop/ui/theme/Type.kt
  - gradle/libs.versions.toml
  - app/src/main/java/com/elroi/lemurloop/ui/activity/AlarmActivity.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerFocusScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerControls.kt (via subagent)
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/Screen.kt (via subagent)
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/HomeTab.kt (via subagent)
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt (via subagent)
  - app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsManager.kt (via subagent)
  - app/src/main/res/values/strings.xml, values-he/strings.xml, values-iw/strings.xml (via subagent, stopwatch string check)
  - AGENTS.md (project instructions, already in context)
  - CLAUDE.md (already in context)
  - tmp/.multi-agent-convergence-protocol.md (the protocol itself, required to run Stage 1)
  - The embedded ARTIFACT PLAN text in the task prompt
  - One Explore subagent dispatched by me, scoped to read-only verification of three specific factual questions (stopwatch feature existence, `TimerDigits` definition, settings-flag precedent). It did not see any other agent's pass or this document; it only read repository source. Its grep/read results are folded into the findings below and cited as "(via subagent)".
---

## Recommendation

**Adopt with amendments.** The tiered concept (silhouette-first functional tier, richer delight tier, Material fallback) is sound and matches precedent (novelty LCD watches that keep the digit legible under the creature). But the plan has one factual error serious enough to change scope (it designs for a **stopwatch surface that does not exist in this app**), one surface-coverage gap serious enough to break glance-reading on the one screen that matters most for wake reliability (12-hour **AM/PM suffix** coexisting with figurative glyphs on the ringing alarm), and the recognizability claims for 4/5/7/8-vs-0/6-vs-9 are design hypotheses dressed as settled poses — the plan's own "recognition gate" (section 1) already half-admits this, so the fix is sequencing, not rejection.

Required amendments before this plan is buildable:

1. Drop "stopwatch" from the functional-tier surface list, or replace it with a concrete statement that stopwatch is currently an unimplemented placeholder tab (`HomeDestination.Unavailable`) and that shipping figurative digits there means building the stopwatch feature first — a materially larger scope than the plan implies.
2. Add an explicit rule for the 12-hour AM/PM suffix: when `!is24Hour`, `AlarmActivity` renders a second, smaller `Text(" a")` next to the digit row (`AlarmActivity.kt:883-888`). The plan's `LemurTimeRow` has no answer for a text glyph sharing a row with figurative-digit glyphs. Either keep AM/PM as plain `Text` fallback-styled text next to the figurative row (simplest, but visually inconsistent — a lemur row next to Latin letters), or formally exclude 12-hour locales from the functional tier for phase one and say so.
3. Phase one ships **pose thumbnails + the glance-test gate only** — see challenge 4 below — not VectorDrawable + `LemurTimeRow` scaffolding in the same phase. The plan's own delivery sequence already lists this as steps 1–2 before step 3; the risk is only that "Adopt as written" could be read as green-lighting all five steps as one PR. Make the phase boundary explicit in the plan text itself, not just implied by ordering.
4. Name a fallback trigger list for the functional tier, not just "settings off or high fontScale": TalkBack enabled, Battery Saver / Doze-restricted rendering, locale using non-Latin numeral systems, and the 12-hour AM/PM case above. "High fontScale" alone under-specifies when the system must fall back.

With these four amendments the plan is close to buildable as a design-and-glance-gate-first project; without them, "ship stopwatch digits" and "handle every clock format" are promises the plan cannot keep as written.

## Reasoning

**Theme and dependency claims check out.** `Color.kt` confirms `LemurTeal` (`0xFF0A8E7A`), `LemurLavender`, `LemurCream`, `LemurBlack` exist exactly as the plan assumes for the delight-tier palette `[verified]`. `Type.kt` confirms time today is rendered through default Material `Typography`/`FontFamily.Default`, not a custom font `[verified]`. `gradle/libs.versions.toml` has no Lottie, Rive, or Coil entries — the plan's claim "No Lottie or Rive dependency exists today" and its explicit "Out: Rive" / "no Lottie except onboarding, later" framing is consistent with the current dependency graph `[verified]`.

**Big digits today are plain Compose `Text`, confirming the plan's premise but also its blast radius.** `AlarmActivity.kt:872-888` renders the ringing-alarm clock as plain `Text` at 64sp/32sp with no semantics override `[verified]`. `TimerFocusScreen.kt` renders the countdown through a dedicated `TimerDigits(text, style)` composable (`TimerControls.kt:33-38`), which is itself just a `Text` wrapped in a forced-LTR `CompositionLocalProvider` `[verified, via subagent]`. Two things follow: (a) the plan is right that there is no tabular-number affordance today — `fontFeatureSettings`/`tnum` does not appear anywhere in the app's time-rendering code `[verified]` — so its EM-box/fixed-advance-width design principle is solving a real gap, not a hypothetical one; and (b) the existing `TimerDigits` abstraction is a reasonable graft point for a figurative-digit swap, which the plan does not call out but should, as it is lower-risk than touching `AlarmActivity`'s inline `Text` calls directly.

**The forced-LTR RTL pattern the plan proposes already exists and already works.** `TimerDigits` wraps its `Text` in `CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr)` specifically so digit order does not reverse under Hebrew RTL `[verified, via subagent]`. This is exactly the plan's "time row forced LTR; chrome follows app RTL" rule — it is not a new idea, it is existing, working precedent, which *raises* confidence in that part of the plan rather than lowering it.

**The stopwatch claim is wrong, and it is not a trivial miss.** There is no stopwatch ViewModel, domain class, or screen anywhere in `app/src/main`. `Screen.kt` declares `object Stopwatch : Screen("stopwatch")`, `HomeTab.kt:40` wires it to `HomeDestination.Unavailable`, and the nav graph renders that as a generic `FeatureUnavailableScreen` `[verified, via subagent]`. The plan's "What to review" framing from the task ("alarm ring, timer, stopwatch big digits") and the plan text's own implicit scope both treat stopwatch as a existing rendering surface alongside alarm and timer. It is not — it is a nav stub. Shipping figurative digits "on the stopwatch" is not a digit-asset problem; it is a build-the-feature-first problem, and conflating the two understates cost in exactly the way the scorecard's completeness axis is meant to catch.

**Settings-flag precedent for a "fun mode" toggle exists and is cheap.** `SettingsManager.kt` has at least three instances of the `booleanPreferencesKey` → `...Flow` (with default) → `suspend fun save...` pattern (`IS_CLOUD_AI_ENABLED` at line 246/295-297/372-376; `IS_CELSIUS_KEY`; `IS_AUTO_LOCATION_KEY`) `[verified, via subagent]`. Gating figurative digits behind a new boolean of the same shape is a known-cost, well-precedented change — this de-risks the "optional fun mode" half of the locked tiered system; the plan should cite this pattern explicitly as the implementation target rather than leaving "a settings flag" unspecified.

## Pose recognizability — are 4/5/7/8-vs-0/6-vs-9 glance-safe, or wishful?

Genuinely uncertain, and the plan is honest about that uncertainty in one place (the "Recognition gate: ≥8/10 testers" line) while being more confident than warranted elsewhere (the pose table reads as settled art direction, not hypotheses awaiting a test). Specific concerns, not generic doubt:

- **0 vs 8 vs 6/9 is the real failure cluster, not evenly distributed risk.** The plan already names this ("avoids looking like 8" for 0; "keep waist pinch strong so it doesn't read as 0" for 8). A figure built from one continuous curled-mammal silhouette naturally wants to look like a closed loop — 0, 6, 8, 9 are all "a loop with a modifier," and the differentiator in every case is a small negative-space gap or a stroke thickness/pinch, which is exactly the kind of detail that degrades first under a 64sp bold sans fallback comparison, at distance, at 50% night-dim opacity (the plan's own stated test condition), or when anti-aliased at small icon sizes. This is a concrete failure mode, not "this seems fragile": at arm's length and night-dim, an 8 with an under-pinched waist and a 0 with an under-sized overlap gap converge on the same blob.
- **4 is the highest-risk individual glyph.** The plan's own answer for 4 is "the open triangle of 4 is negative space" formed by a tucked rear leg — i.e., recognizing 4 depends on correctly reading an absence (what the leg is *not* doing) rather than a positive stroke. Every other digit in the table is built from positive strokes (bars, bowls, stems). An asymmetric reliance on negative space for exactly one digit is a plausible glance-test failure the plan does not flag as different-in-kind from the others.
- **7 depends on an "outstretched arm or stiff tail" reading as a bar, with no base "to keep it distinct from 1 and 2."** That is a correct differentiation strategy against 1, but the plan never checks 7 against **4** — both use a diagonal/stem plus a single crossing stroke, and a sleepy viewer's main confusion in real LCD-style digits is usually 4-vs-7 and 7-vs-1, not 7-vs-2.
- The plan's recognition gate (1 second, ≥8/10, no briefing) is a legitimate test design, but it is not yet run, and the pose table is written with the confidence of a result, not a hypothesis. That gap between stated confidence and actual evidence is the core issue, not any single pose choice.

**What would change my mind on this axis:** a conducted glance-test (even an informal 10-person one) showing ≥8/10 on the 0/6/8/9/4 cluster specifically, not just an aggregate across all ten digits — an aggregate could hide a cluster failure behind easy wins on 1, 2, 3, 5.

## Dual-tier (A+B) cost and brand consistency

The dual-tier approach is right for the product lock as stated, but the plan understates two costs:

- **Asset-authoring cost is roughly 2x, not additive-small.** Tier A (mono silhouette) and Tier B (limited-color vector) share a pose but are two independently-drawn/tuned asset sets (one must survive a 1-bit/single-fill reduction and night-dim test; the other is a 4-fill illustration). The plan's delivery sequence lists them as sequential phases, which is the right call operationally, but the "Design principles" section's "delight art is a painted version of the functional glyph, not a different alphabet" undersells that painting a convincing, on-brand version of a silhouette that must *also* degrade gracefully to single-fill is a real constraint on the illustrator, not a free consequence of sharing a pose.
- **Brand consistency risk is real but bounded by the existing palette.** Because `LemurTeal`/`LemurLavender`/`LemurCream`/`LemurBlack` already exist and the plan explicitly reuses them for Tier B (`[verified]` palette exists; plan's "max ~4 fills" claim is a design choice, unverifiable against code), the risk is lower than "designing a new palette" would be, but the plan does not address the one place inconsistency will actually surface: a user who sees Tier A (flat black silhouette, alarm/timer) and Tier B (colorful illustration, onboarding) back-to-back in the same session (e.g., finish onboarding, immediately set a timer) with no stated transition or shared framing device. That is a product-flow question, not an art-direction one, and the plan does not address it.

## VectorDrawable + Compose + TalkBack contract — sound, with gaps

Mechanically sound for what it covers, but incomplete for what a ringing alarm actually needs:

- **The core contract is right and matches what the codebase already proves out.** VectorDrawable + ColorFilter tinting, a fixed-viewBox `LemurDigit` composable, and parent-level semantics with decorative `null` children is idiomatic Compose/Android and is not contradicted by anything in this codebase.
- **Missing: the 12-hour AM/PM suffix gap** (see Recommendation, amendment 2) — this is the single largest hole, because it is not a hypothetical edge case, it is the default US/Hebrew-locale 12-hour format path through the exact file (`AlarmActivity.kt`) the plan targets first.
- **Missing: explicit interaction with Battery Saver / Doze on the alarm-ring critical path.** The plan says "No per-frame animation on alarm critical path," which covers animation, but the alarm-ring screen already re-renders its time string every second via a `LaunchedEffect` polling loop (`AlarmActivity.kt:860-866`, `[verified]`). Swapping eight `Text` characters for eight `VectorDrawable`/Compose-vector digit lookups every second, on the one screen where a dropped frame or an extra allocation during a low-battery wake event is highest-stakes, deserves one sentence in the plan ("digit lookups are a cheap map/array index, not image decode, so this is not a concern") rather than silence. It is probably fine — VectorDrawable inflation is cheap and can be cached — but "probably fine, unstated" is exactly the gap a wake-reliability-focused review exists to surface.
- **Missing: what `fontScale` actually triggers the Text fallback, and whether that threshold is tested against the system Settings → Accessibility → Font size slider, not just a hypothetical.** The plan says "high fontScale" without a number or a verification step.
- **Reasonable omission, correctly scoped out:** the plan explicitly keeps the fallback as `Text` with `tnum`, not a parallel asset pipeline — this is the right minimal scope for a fallback and I would not add to it.

## Phase one: design gate only, or jump to engineering scaffolding?

**Design gate only.** The plan's own delivery sequence (pose thumbnails → art-direction freeze → functional SVG/VectorDrawable+LemurTimeRow behind a flag → delight pass → optional motion) already encodes this answer correctly — the risk is purely that "Adopt the plan as written" could be read as approving steps 1–5 as one deliverable. Given:

- the pose recognizability question is unresolved (see above),
- the stopwatch-surface claim is wrong and needs descoping,
- and the AM/PM gap needs a product decision (plain-text fallback next to figurative digits, or exclude 12-hour locales from phase one),

none of steps 3–5 should start until a human has seen the ≥8/10 glance-test result on the actual hard cluster (0/6/8/9/4), not an aggregate score, and has picked an AM/PM answer. Building `LemurDigit`/`LemurTimeRow` scaffolding before that gate risks building the wrong EM-box/viewBox contract around poses that get redrawn after a failed glance test — rework, not waste, but avoidable rework.

## Risks and unknowns

- **Risk to my own recommendation: I have not run the glance test myself**, so "4/5/7/8 vs 0/6 vs 9 is wishful" is my design judgment reading the pose descriptions in prose, not a measured result. The plan could be right that these poses work; I am flagging unresolved risk, not a disproven claim.
- **Risk: I may be over-weighting the stopwatch finding.** It is possible the task's own framing ("alarm ring, timer, stopwatch big digits") introduced the stopwatch surface into scope independently of the plan author's intent, and the plan author simply inherited the task's list without separately re-deriving it from the codebase. If so, the fix is the same (descope stopwatch, or scope it as "build the feature, then skin it"), but the plan itself is less at fault than this review implies.
- **Risk: the AM/PM gap may already have an obvious house answer** (e.g., "LemurLoop only ships 24-hour format in v1" or "AM/PM always renders as plain Text, full stop, no debate") that simply was not written into the plan because it felt too obvious to the author. I could not find evidence either way in the codebase — `AlarmActivity.kt` branches on `is24HourFormat`, so both paths are live today, which is why I am treating this as a real gap rather than a settled non-issue.
- **Unverified:** actual rendering cost of per-second VectorDrawable swap on a Doze-restricted, low-battery device — I did not benchmark this, I only noted the existing polling loop and flagged the silence.

## What I would need to be wrong

- If a glance test already exists (outside this repo, in design tooling I have no access to) showing ≥8/10 recognition specifically on the 0/6/8/9/4 cluster, the recognizability concern drops substantially and "Adopt with amendments" could tighten to "Adopt," with the AM/PM and stopwatch amendments still standing.
- If LemurLoop's product decision is already "v1 ships 24-hour format only" (plausible for a developer-first alarm app, unverified here), the AM/PM amendment is moot and should be struck.
- If "stopwatch" in the task's framing was deliberately aspirational — i.e., this plan is meant to also greenlight building the stopwatch feature, not just skin an existing one — then my amendment 1 is a scope clarification the plan should make explicit, not a defect; the recommendation would stay "adopt with amendments" either way, just with a different amendment.

## Open questions for the human

1. **Does LemurLoop v1 need figurative digits on a 12-hour clock with AM/PM, or is 24-hour-only an acceptable phase-one constraint?** This changes whether `LemurTimeRow` needs a mixed-glyph-plus-text contract at all, or can stay pure-digit.
2. **Is "stopwatch" in scope because the feature is about to be built anyway, or was it inherited from the task framing in error?** This changes whether phase one's surface list is {alarm, timer} or {alarm, timer, stopwatch feature build}.
3. **Who runs the glance test, and against what population** (internal team vs. outside testers unfamiliar with the project)? An internal-only test is more likely to pass on familiarity bias (testers already know the poses are supposed to be digits) rather than genuine cold recognizability, which is the actual bar the plan sets for itself.
