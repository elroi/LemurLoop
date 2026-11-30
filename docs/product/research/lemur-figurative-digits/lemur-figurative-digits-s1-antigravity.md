---
agent: antigravity
model: Gemini 4 Neon (High)
stage: 1
task_id: lemur-figurative-digits
date: 2026-11-30
baseline_commit: b499b3bb87532c36f97492d81aa8eafeb883f338
independence: confirmed
inputs_consulted:
  - tmp/.multi-agent-convergence-protocol.md
  - AGENTS.md
  - gradle/libs.versions.toml
  - app/build.gradle.kts
  - app/src/main/AndroidManifest.xml
  - app/src/main/java/com/elroi/lemurloop/LemurLoopApp.kt
  - app/src/main/java/com/elroi/lemurloop/MainActivity.kt
  - app/src/main/java/com/elroi/lemurloop/ui/MainScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/theme/Color.kt
  - app/src/main/java/com/elroi/lemurloop/ui/theme/Theme.kt
  - app/src/main/java/com/elroi/lemurloop/ui/theme/Type.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/HomeTab.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/Screen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt
  - app/src/main/java/com/elroi/lemurloop/ui/activity/AlarmActivity.kt
  - app/src/main/java/com/elroi/lemurloop/ui/activity/TimerRingActivity.kt
  - app/src/main/java/com/elroi/lemurloop/ui/activity/WakeupCheckActivity.kt
  - app/src/main/java/com/elroi/lemurloop/service/AlarmService.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmListScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmDetailScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/LemurChatScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/onboarding/OnboardingScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/home/FeatureUnavailableScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerFocusScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerKeypadScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerControls.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerSettingsScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsSearchLabels.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/SettingsViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/TimerViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/components/AlarmComponents.kt
  - app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsManager.kt
  - app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsSearch.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerLayoutRules.kt
  - app/src/main/res/values/colors.xml
  - app/src/main/res/values/themes.xml
  - app/src/main/res/values/ic_launcher_background.xml
  - app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml
  - app/src/test/java/com/elroi/lemurloop/HebrewResourceParityTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/screen/settings/SettingsSubScreenRoutesTest.kt
  - docs/RTL-LOCALIZATION.md
  - docs/agents/ARCHITECTURE.md
  - Embedded artifact plan `lemur_figurative_digits` (Composer research plan) provided in the Stage 1 task prompt
---

## Recommendation

**Adopt with amendments.**

Keep the founder's locked product architecture — a tiered Liquid Crystal Display (LCD) silhouette functional set (Tier A) plus a richer illustrated delight set (Tier B), standard Material typography as the accessibility fallback, digit silhouette first, and modular tail-segment numerals (Approach C) parked for version 1 (v1) — and keep the plan's core technical choice of vector assets rendered in Jetpack Compose rather than a custom TrueType Font (TTF) or sprite sheet. Do **not** execute the plan as written: it contains multiple verified mismatches with the LemurLoop codebase at commit `b499b3bb87532c36f97492d81aa8eafeb883f338` and seven concrete failure modes spanning dark-mode invisibility, vector tint collapse, 8-character clock overflow, wake-critical recomposition jank, TalkBack speech regressions, silent fallback gaps, and an under-powered 80% single-digit glance gate. Gate Phase 1 strictly on **pose thumbnails, Scalable Vector Graphics (SVG) silhouette proofs, and a tightened blind glance test** before writing any Android or Compose code.

---

## Verified Codebase Audit (Claims vs. Ground Truth)

Every factual claim below was checked against commit `b499b3bb87532c36f97492d81aa8eafeb883f338`.

| Plan claim or assumption | Status | Verified ground truth in repository |
|---|---|---|
| Time is plain Compose `Text` with `FontFamily.Default` (`Type.kt`). | `[verified]` true | [Type.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/theme/Type.kt) defines only `bodyLarge` with `FontFamily.Default`; `displayLarge`, `displayMedium`, and `headlineLarge` inherit Material 3 defaults. No `fontFeatureSettings = "tnum"` exists anywhere in `app/src/main/java/`. |
| Brand palette is teal, lavender, cream, and black (`Color.kt`). | `[verified]` true, but missing dark-theme implication | [Color.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/theme/Color.kt) defines `LemurTeal` (`#0A8E7A`), `LemurLavender` (`#A56DDA`), `LemurCream` (`#FFF8E1`), `LemurDarkTeal` (`#065E51`), `LemurWhite` (`#FFFFFF`), and `LemurBlack` (`#000000`). Critically, [Theme.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/theme/Theme.kt) sets `DarkColorScheme.background` and `surface` to pure `LemurBlack` (`#000000`). |
| No Lottie or Rive dependency exists today. | `[verified]` true (also no Coil) | [libs.versions.toml](../../../../gradle/libs.versions.toml) and [app/build.gradle.kts](../../../../app/build.gradle.kts) contain no Lottie, Rive, or Coil. Compose Bill of Materials (BOM) is `2024.10.01`, `minSdk = 26`, `targetSdk = 35`, `vectorDrawables { useSupportLibrary = true }`, and release builds enable `isMinifyEnabled = true` and `isShrinkResources = true`. |
| Real timekeeping targets include alarm ring, timer, and **stopwatch** big digits. | `[verified]` **partially false** | **Stopwatch does not exist.** [HomeTab.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/navigation/HomeTab.kt) maps `Screen.Stopwatch` to `HomeDestination.Unavailable`, which renders [FeatureUnavailableScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/home/FeatureUnavailableScreen.kt). Furthermore, [TimerRingActivity.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/activity/TimerRingActivity.kt) displays **no digits at all** — only the timer label and a Dismiss button. Actual big-digit surfaces today are [AlarmActivity.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/activity/AlarmActivity.kt) (`AlarmFiringScreen`, `64.sp`), [TimerFocusScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerFocusScreen.kt) (`displayLarge`), [TimerKeypadScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerKeypadScreen.kt) (`displayMedium`), and [WakeupCheckActivity.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/activity/WakeupCheckActivity.kt) (`PlainWakeupCheckScreen` seconds countdown, `displayLarge`). |
| Clock display implied as `HH:mm` with "~50% opacity (night dim)". | `[verified]` **false** | `AlarmFiringScreen` ([AlarmActivity.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/activity/AlarmActivity.kt)) renders **8-character** `"HH:mm:ss"` (24-hour) or `"hh:mm:ss"` plus `" a"` at `32.sp` (12-hour), ticking every 1 second. `TimerFocusScreen` renders `"HH:mm:ss"` (`%02d:%02d:%02d` in [TimerLayoutRules.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/timer/TimerLayoutRules.kt)), updating from a 250-millisecond loop in [TimerViewModel.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/viewmodel/TimerViewModel.kt). There is **no 50% opacity night-dim mode**; Gentle Wake ramps hardware `window.attributes.screenBrightness` from **`0.01f` (1% backlight)** using `LightSensorManager` lux readings. |
| "No per-frame animation on alarm critical path." | `[verified]` **conflicts with existing code** | `AlarmFiringScreen` ([AlarmActivity.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/activity/AlarmActivity.kt)) **already runs a 60+ frames per second (FPS) `withFrameNanos` loop** when Evasive Snooze is active, reading `posX`/`posY` directly in the composable body and recomposing the entire screen — including the clock — every frame. |
| Right-to-Left (RTL) handling forces Left-to-Right (LTR) on time rows. | `[verified]` **only on Timers today** | [TimerControls.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerControls.kt) wraps `TimerDigits` in `LocalLayoutDirection provides LayoutDirection.Ltr`, matching [RTL-LOCALIZATION.md](../../../RTL-LOCALIZATION.md). However, `AlarmFiringScreen` ([AlarmActivity.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/activity/AlarmActivity.kt)) does **not** force LTR on its clock `Row`, so 12-hour `"hh:mm:ss"` + `" a"` reorders visually under Hebrew RTL. |
| Settings flag, vector assets, and accessibility tests fit existing patterns. | `[verified]` **missing critical repo contracts** | Zero `VectorDrawable` Extensible Markup Language (XML) files exist in `app/src/main/res/drawable/` today (only `ic_splash_logo.png`; launcher foreground is Portable Network Graphics (PNG) in [ic_launcher.xml](../../../../app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml)). [themes.xml](../../../../app/src/main/res/values/themes.xml) uses `Theme.AppCompat.Light.NoActionBar` with no `values-night` theme. [SettingsScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsScreen.kt) has no Appearance section and requires explicit Save for draft settings, plus updates to [SettingsSearch.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsSearch.kt), [SettingsSearchLabels.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsSearchLabels.kt), [SettingsSubScreenRoutesTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/ui/screen/settings/SettingsSubScreenRoutesTest.kt), and byte-identical `values-he` / `values-iw` files enforced by [HebrewResourceParityTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/HebrewResourceParityTest.kt). `app/src/androidTest` contains zero tests, and zero references to `fontScale` or `ANIMATOR_DURATION_SCALE` exist in the codebase. |

---

## Reasoning: Evaluating the Four Core Challenges

### 1. Pose Viability for 4, 5, 7, 8 vs. 0, and 6 vs. 9 (Glance Test)

The plan correctly flags `4`, `5`, `7`, `8` vs. `0`, and `6` vs. `9` as hard digits, **but the proposed poses for `4`, `5`, `0`, and `8` are wishful as written**, and the **80% single-digit recognition gate is mathematically too weak** for a real clock.

- **4 (Wishful — high failure risk):** A "hanging/climber" lemur with a tucked rear leg produces an organic teardrop/vertical blob rather than the three crisp intersecting strokes and open triangular counter that identify `4`. Under half-awake blur or 1% Gentle Wake brightness, a vertical hanging torso reads as `1` or `9`.
  - *Required pose fix:* Force geometric negative space — use a stiff horizontal tail as the crossbar, a bent raised arm/torso forming a clean diagonal or vertical left stroke (closed-top or sharp open-top `4`), and vertical hind legs + torso as the right stem, guaranteeing the upper-left counter occupies at least 25% of the interior bounding area.
- **5 (Wishful — severe confusion with `6`, `S`, and `3`):** A seated primate curves naturally into a `C`/`6` posture; shoulders and an arm rarely produce the sharp top-left 90-degree corner and flat top bar that distinguish `5` from `6` and `S`.
  - *Required pose fix:* Put the **stiff tail across the top** as the crisp horizontal top bar (anchored to a tight upper-left head/shoulder corner), keep the torso as a short vertical upper-left stem, and open the bottom-left hook wide (gap at least 25% of cell width) so blur never closes the bowl into a `6`.
- **7 (Viable only if top bar is heavy):** Using "one outstretched arm" as the top bar makes `7` top-light and easily confused with a leaning `1`; placing a rounded head at the top-right vertex risks turning `7` into `9`.
  - *Required pose fix:* Use the **full-width thick ringed tail** as the horizontal top bar (spanning 85–95% of the 48-unit cell width) and the leaping body as a clean diagonal from top-right to bottom-left, keeping the head inline with the diagonal stroke.
- **8 vs. 0 (High mutual confusion — plan's `0` fix is counterproductive):** Adding a "slight overlap gap at top-right" to `0` does **not** separate `0` from `8`; instead it risks making `0` read as `6`, `C`, or `G`. Meanwhile, squeezing two interior counters plus three horizontal strokes (top, waist, bottom) into an 80-unit height leaves very thin counters on `8` that fill in at 30–40 density-independent pixel (dp) phone sizes, collapsing `8` into a lumpy `0`.
  - *Required pose fix:* Keep `0` a **completely closed, symmetric oval** with one large uninterrupted counter (at least 40% of cell width). For `8`, enforce **deep bilateral waist notches** pinching inward at least 25% from *both* left and right outer edges, and hold both interior counters open with minimal protruding ear mass.
- **6 vs. 9 (Moderate-high confusion if thin-stemmed):** If the rising tail on `6` and descending tail on `9` are visually thinner than the curled body loop, half-awake readers see "heavy round blob + faint tail" and must parse vertical alignment quickly.
  - *Required pose fix:* Make the tail stem at least 70% of the bowl stroke thickness, curve the tip distinctly across the horizontal midline (top-right hook on `6`, bottom-left hook on `9`), and anchor the closed bowl firmly in the lower 55% (`6`) versus upper 55% (`9`) of the cell.
- **Glance gate math is under-specified and too permissive:** Passing 8/10 (80%) per isolated digit yields a **41.0% full-string accuracy** on a 4-digit time ($0.8^4 = 0.4096$) and **26.2%** on a 6-digit `HH:mm:ss` alarm screen ($0.8^6 = 0.2621$). Even with time-domain constraints (first digit `0–2`), misreading `06:45` as `08:45` or `07:55` as `07:35` breaks the core utility of an alarm clock. The gate must move to **at least 95% per digit** across a blind 10×10 confusion matrix **and at least 90% whole-string accuracy** on realistic multi-digit clock strings at actual phone dp size and low backlight.

### 2. Dual-Tier A+B Feasibility, Cost, and Brand Consistency

The founder's tiered product lock (Tier A functional silhouette + Tier B illustrated delight) is viable, **but the plan understates three real costs and leaves Tier B's scope internally inconsistent**:

1. **Tight outline coupling creates an art-direction trap:** Tier A must ruthlessly simplify anatomy into bold stencil geometry to survive a 1-second glance at 36–48 dp. Painting those exact blunt outlines with 4 fills for a 120 dp hero card in [OnboardingScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/onboarding/OnboardingScreen.kt) risks looking stiff; conversely, designing Tier B charm first and stripping color for Tier A will sink the glance test. Treat "shared pose grammar" as **shared silhouette proportions and pose family**, not mandatory identical vector control points.
2. **Dark-mode cost and missing brand illustration baseline:** Today the app has zero vector illustrations — `OnboardingScreen` uses 56 scale-independent pixel (sp) emoji (`⏰`, `🛡️`, `🚀`) in a `120.dp` `primaryContainer` badge, while [AlarmListScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmListScreen.kt) and [TimerScreen.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt) use single-line empty-state `Text`. Producing 11 Tier A vectors + 11 Tier B vectors (plus dark-mode contrast handling — see Risk 1 below) is 22+ bespoke assets with no existing mascot style guide beyond the raster launcher icon.
3. **Internal scope contradiction on Tier B:** The locked choice lists Tier B for "onboarding, empty states, and optional fun mode," yet Delivery Sequence Step 4 narrows it to "(onboarding/empty only)." Neither `OnboardingScreen` nor the empty alarm/timer screens currently display numeric clocks. Unless "optional fun mode" actually applies Tier B digits to a real non-wake-critical clock (such as `TimerFocusScreen` or `AlarmListScreen`), drawing all 10 Tier B digits solely to show a static `07:00` or `00:00` wastes 6–8 illustrations. Decoupling Tier A (ship first, prove glance legibility) from Tier B (separate milestone after defining whether "fun mode" uses full 0–9 color digits or just 2–3 mascot spot illustrations) honors the lock without front-loading wasted art cost.

### 3. Android / Compose / VectorDrawable / TalkBack Technical Contract

The core choice — static vector assets in Compose instead of a `.ttf` icon font, WebP sprites, or Rive — is sound for v1, **but six Android and codebase-specific defects exist in the plan's contract**:

1. **`ColorFilter.tint` destroys layered stripes:** The plan proposes SVG layers (`body/tail/stripes/eyes`) exported to functional `VectorDrawable`s tinted via `ColorFilter`. Compose `ColorFilter.tint(color)` uses `BlendMode.SrcIn`, which replaces **every opaque pixel** with the same tint color. Any white/cream stripe path drawn on top of the body collapses into a flat solid blob. Functional stripes and eyes **must be boolean-subtracted transparent cutouts** (single compound path using `fillType="evenOdd"`, natively supported since `minSdk = 26` `[verified]`), never stacked opaque fills.
2. **Dark-mode XML limitation for Tier B:** Because [themes.xml](../../../../app/src/main/res/values/themes.xml) is `Theme.AppCompat.Light.NoActionBar` and dark mode is managed purely in Compose ([Theme.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/theme/Theme.kt)), multi-fill XML `VectorDrawable`s cannot automatically adapt to `LemurLoopTheme` dark mode via `?attr` or `values-night` without also wiring DayNight themes. Tier B vectors should either be **theme-parameterized Compose `ImageVector` / `Canvas` components** consuming `MaterialTheme.colorScheme`, or explicit light/dark asset pairs selected via `isSystemInDarkTheme()`.
3. **R8 resource shrinking breaks dynamic resource lookup:** [app/build.gradle.kts](../../../../app/build.gradle.kts) enables `isShrinkResources = true` on release builds `[verified]`. Mapping `'0'..'9'` via `resources.getIdentifier("ic_lemur_digit_$c", ...)` will strip all 11 drawables from release Android Package (APK) / App Bundle builds unless keep rules are added. Digit lookup must use a static `when (ch)` map to `R.drawable.ic_lemur_digit_0` .. `R.drawable.ic_lemur_colon`.
4. **RTL mirroring footgun:** Digit `VectorDrawable` XMLs must **never** set `android:autoMirrored="true"`, or Hebrew RTL flips every digit horizontally (`2` → `5`, `6` → backward `6`, `7` → backward `7`). In addition, `AlarmFiringScreen`'s outer clock row (including 12-hour `AM`/`PM`) must be explicitly wrapped in `LayoutDirection.Ltr` so Hebrew meridiem labels (`לפנה"צ` / `אחה"צ`) do not scramble around the digits.
5. **TalkBack semantics contract is incomplete:** Setting the parent's `contentDescription` to the raw visual string (`"07:05:12"` or `"00:05:30"`) causes TalkBack to read literal colons and leading zeros clumsily — especially on timers where `formatCountdown` always pads hours (`00:05:30`). The parent `LemurTimeRow` must use `Modifier.clearAndSetSemantics { contentDescription = spokenAccessibilityLabel }` (not un-cleared `semantics`, which leaks sibling `AM`/`PM` text and causes double-reading), accept a dedicated locale-formatted spoken string (wall clock via `DateUtils.formatDateTime`; timer via localized hours/minutes/seconds plural resources), and **never** set `liveRegion` on ticking clocks.
6. **Fallback and wake-critical constraints are underspecified:** Checking only `fontScale` misses Display Size scaling (narrow dp width at `fontScale = 1.0f`), Android 12+ Bold Text (`Configuration.fontWeightAdjustment > 0`), Android High-Contrast Text, non-American Standard Code for Information Interchange (ASCII) localized digits produced by default-locale `DateTimeFormatter` in [AlarmActivity.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/activity/AlarmActivity.kt) lines 873 and 879 `[verified]`, and cold-start DataStore latency in `AlarmActivity`.

### 4. Phase 1 Scope: Design Gate Only vs. Engineering Scaffolding

**Phase 1 must ship pose thumbnails, SVG silhouette proofs, and the blind glance gate ONLY — zero production Kotlin/Compose code, zero settings flags, zero `AlarmActivity` changes.**

- **Why:** The sole existential risk is whether 0–9 lemur silhouettes are legibly readable at a 1-second half-awake glance. Until the 11 glyphs pass that gate, the final cell aspect ratio (`48×80` digits vs. narrower colon), stroke density, and even whether wake-critical `AlarmActivity` can safely host Tier A remain unproven.
- Building `LemurTimeRow`, DataStore keys, `SettingsSearchRegistry` entries, and triple-localized Hebrew/English strings ahead of validated artwork creates dead code, risks breaking wake-critical screens with placeholders, and violates LemurLoop's rule against introducing unconsumed components.
- Phase 1 can be validated cheaply using a static SVG contact sheet plus a tiny offline HyperText Markup Language (HTML) / JavaScript flash-test page (in a scratch/research folder, outside `app/`) that renders realistic 4-digit and 6-digit clock strings at true phone physical width (~36–48 dp equivalent) on `#000000` and `#FFF8E1` backgrounds and logs a 10×10 confusion matrix.

---

## Concrete Amendments (Replacement Rules for the Plan)

Apply these ten replacement rules directly to the `lemur_figurative_digits` plan before execution:

1. **Fix target surface inventory:** Remove Stopwatch (not implemented — `FeatureUnavailableScreen`) and `TimerRingActivity` (renders no digits) from v1 scope. Lock v1 functional targets to: (a) `TimerFocusScreen` (`displayLarge` countdown, lowest wake risk — ship first in code) and (b) `AlarmFiringScreen` (`AlarmActivity`, only after `TimerFocusScreen` + glance gate pass). Explicitly **forbid** figurative digits on `MathChallengeDialog`, `WakeupCheckActivity` math prompts, `TimerKeypadScreen` digit buttons, small list cards (`< 36.dp` digit height), and notifications.
2. **Split typographic em-square (EM) box advance width for colons and fix `AlarmFiringScreen` 8-character layout:** Keep digits fixed at **48×80** logical units, but set `ic_lemur_colon` to **18×80** (constant narrow advance width — still zero horizontal jitter). On `AlarmFiringScreen`, render `HH:mm` (or `hh:mm`) in large figurative digits and move `:ss` and `AM`/`PM` to compact secondary standard `Text` (with `tnum`), so 4 large digits get ~55–64 dp width each instead of getting crushed to 28 dp on 360 dp phones.
3. **Replace the 80% glance gate with a multi-digit confusion-matrix gate:** Require **at least 95% per-digit accuracy** across unbriefed testers (minimum 20 trials per digit, zero confusion pair exceeding 5% error) AND **at least 90% exact accuracy** on 1-second flashes of realistic 4-digit and 6-digit strings (including adversarial strings `08:45`, `06:59`, `17:47`, `23:54`) rendered at 36–48 dp scale on both `#000000` and `#FFF8E1` backgrounds at dimmed (~5–10%) display brightness.
4. **Revise high-risk poses before drawing:** Lock `0` as a completely closed oval (remove the top-right gap); add deep bilateral waist notches on `8`; use a stiff full-width tail as the top bar of `7` and `5`; enforce a >= 25% interior negative-space counter on `4` and >= 25% lower-left opening on `5`; keep tail stems >= 70% of bowl stroke weight on `6` and `9`.
5. **Enforce single-path transparent cutouts and no auto-mirroring on Tier A XML:** Tier A `VectorDrawable`s must use compound paths (`fillType="evenOdd"`) with **transparent negative-space cutouts** for stripes/eyes (never opaque white overlay paths) so `ColorFilter.tint` works cleanly; forbid `android:autoMirrored="true"`; cap `pathData` length at `< 600` characters per glyph and map digits via a static `when` expression (never `getIdentifier`, which breaks under `isShrinkResources = true`).
6. **Fix Tier B dark-mode contrast:** Replace *"palette LemurBlack body"* on Tier B with a theme-aware palette contract: on dark surfaces (`#000000`), use a high-contrast body tone (e.g., light cream/silver-grey body or `#26292B` body inside a subtle cream/teal container badge) implemented via Compose `ImageVector` / theme tokens rather than static light-only XML `VectorDrawable`s.
7. **Lock a quantitative fallback policy (pure domain function, unit-tested):** Fall back the **entire** time row to standard `Text` with `fontFeatureSettings = "tnum"` whenever **any** condition holds:
   - User setting is OFF (default OFF on initial release until validated, or confirm opt-in policy in Open Questions).
   - `LocalDensity.current.fontScale >= 1.3f`.
   - `Configuration.fontWeightAdjustment > 0` (Android 12+ Bold Text) or High-Contrast Text is enabled.
   - Computed per-digit width from `BoxWithConstraints` is `< 32.dp`.
   - Any character in the formatted string falls outside ASCII `'0'..'9'` and `':'` (and explicitly pass `Locale.US` when generating digit strings for `AlarmFiringScreen`, matching `TimerLayoutRules.kt`).
8. **Isolate `AlarmActivity` from DataStore flash and Evasive Snooze recomposition:**
   - Pass the resolved boolean flag into `AlarmActivity` via `Intent` extra from [AlarmService.kt](../../../../app/src/main/java/com/elroi/lemurloop/service/AlarmService.kt) (and `AlarmDetailScreen` preview intent), or read an eagerly initialized in-memory cache in [LemurLoopApp.kt](../../../../app/src/main/java/com/elroi/lemurloop/LemurLoopApp.kt), so cold lockscreen wake never flashes Material → Lemur digits.
   - Refactor `AlarmFiringScreen` evasive snooze button positioning from body-read `posX`/`posY` (`AlarmActivity.kt` lines 850–851) to `Modifier.offset { IntOffset(posX.roundToInt(), posY.roundToInt()) }` and keep `LemurTimeRow` in its own skippable composable with primitive parameters.
9. **Specify exact TalkBack, RTL, and reduced-motion contracts:**
   - Wrap the entire clock display (digits + optional `:ss` + `AM`/`PM`) in `CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr)`.
   - Use `Modifier.clearAndSetSemantics { contentDescription = spokenLabel }` on the parent row with all child icons/images set to `contentDescription = null`; provide a locale-aware spoken string (e.g., `DateUtils.formatDateTime` for wall clocks, localized duration plurals for timers); never attach `liveRegion` to ticking clocks.
   - Check `Settings.Global.ANIMATOR_DURATION_SCALE == 0f` before running any optional colon blink or onboarding motion.
10. **Include LemurLoop's Settings and Localization wiring checklist in Phase 2:** Decide exact Settings placement (new Appearance group or under Help & System; immediate-save vs. Save-button draft), register the item in `SettingsSearchRegistry`, add labels in `SettingsSearchLabels`, update `SettingsSubScreenRoutesTest`, and add identical Hebrew strings to both `res/values-iw/strings.xml` and `res/values-he/strings.xml` so `HebrewResourceParityTest` stays green. Keep Phase 1 strictly design-gate-only.

---

## Risks and Unknowns

### Product, User Experience (UX), and Technical Risks (Input/State → Wrong Outcome)

1. **Dark-theme Delight invisibility (`[verified]` in `Theme.kt`):**
   - *Input/State:* System dark theme (`DarkColorScheme.background = LemurBlack` `#000000`) + Tier B vector drawn with `LemurBlack` (`#000000`) body fill.
   - *Wrong Outcome:* 1:1 contrast ratio; the lemur body vanishes completely into the black Organic Light-Emitting Diode (OLED) background, leaving detached cream/teal fragments.
2. **Vector tint stripe erasure:**
   - *Input/State:* Artist exports Tier A SVG with separate opaque white/cream stripe paths over a black body + Compose renders with `ColorFilter.tint(onBackground)`.
   - *Wrong Outcome:* `BlendMode.SrcIn` tints all opaque layers identically, turning striped lemur tails into solid featureless blobs (or without tint, leaving stark white bars on dark backgrounds).
3. **8-character `HH:mm:ss a` crush on 360 dp screens (`[verified]` in `AlarmActivity.kt`):**
   - *Input/State:* 12-hour clock (`hh:mm:ss` + `AM`/`PM` or Hebrew `לפנה"צ`) on `AlarmFiringScreen` (296 dp usable width after `32.dp` horizontal padding) with 8 equal `48×80` glyphs.
   - *Wrong Outcome:* Digits shrink to ~27–30 dp wide (or clip horizontally), destroying counter legibility and causing half-awake misreads.
4. **Evasive Snooze 60–120 FPS recomposition storm (`[verified]` in `AlarmActivity.kt`):**
   - *Input/State:* User snoozes past `evasiveSnoozesBeforeMoving` → `withFrameNanos` mutates `posX`/`posY` read in `AlarmFiringScreen`'s composition scope every frame.
   - *Wrong Outcome:* 6–8 `VectorDrawable` nodes re-evaluate every frame on the wake-critical alarm Activity, risking frame drops and missed dismiss/snooze taps on budget Android phones.
5. **Cold lockscreen flag flash or main-thread block (`[verified]` in `AlarmActivity.kt`):**
   - *Input/State:* `AlarmActivity` reads DataStore asynchronously via `collectAsState(initial = false)` (or blocks `onCreate` with `runBlocking`).
   - *Wrong Outcome:* Either a jarring layout jump from standard text to lemur silhouettes 20–100 ms after screen wake, or an Application Not Responding (ANR) delay under lockscreen/Doze wake pressure.
6. **Non-ASCII localized digits breaking glyph mapping (`[verified]` in `AlarmActivity.kt`):**
   - *Input/State:* Device system locale uses Eastern Arabic/Persian digits (`٠٧:٣٠:٠٠`) with `app_language = "system"` + `DateTimeFormatter.ofPattern("HH:mm:ss")` (no `Locale.US` in `AlarmActivity.kt` lines 873/879).
   - *Wrong Outcome:* Character mapper encounters non-ASCII digits and silently renders blank spaces, crashes, or produces an unreadable mixed string on a ringing alarm.
7. **R8 release resource stripping (`[verified]` in `app/build.gradle.kts`):**
   - *Input/State:* Release build (`isShrinkResources = true`) + dynamic `resources.getIdentifier(...)` lookup for `ic_lemur_digit_0..9`.
   - *Wrong Outcome:* Debug builds work, but release APK strips all 11 digit drawables, causing `Resources.NotFoundException` crashes or blank clocks in production.
8. **TalkBack verbose/garbled time speech and double-reading:**
   - *Input/State:* `LemurTimeRow` sets raw `"00:05:30"` as `contentDescription` without `clearAndSetSemantics` (or adds `liveRegion` to a 1-second ticking clock).
   - *Wrong Outcome:* TalkBack reads "zero zero colon zero five colon three zero", double-reads `AM`/`PM`, or continuously interrupts focus on Snooze/Dismiss every second.
9. **RTL horizontal digit flipping:**
   - *Input/State:* Hebrew locale (`iw`/`he`) + `android:autoMirrored="true"` accidentally left on exported `VectorDrawable`s, or un-wrapped 12-hour `Row` in `AlarmFiringScreen`.
   - *Wrong Outcome:* Digits mirror backwards (`2` looks like `5`, `6` flips) or `לפנה"צ` jumps to the wrong side of the clock.
10. **Unverified User Interface (UI) layer in Continuous Integration (CI) (`[verified]` in `app/src/androidTest`):**
    - *Input/State:* `app/src/androidTest` has zero tests; CI runs only `./gradlew :app:testDebugUnitTest` (Java Virtual Machine (JVM) tests).
    - *Wrong Outcome:* Broken `VectorDrawable` XMLs, TalkBack semantics regressions, or clipped layouts on 320 dp screens pass CI green and ship undetected unless caught by explicit manual Quality Assurance (QA) or newly added Robolectric/Compose tests.

### Risks to This Review's Own Recommendation

- **Over-gating could kill momentum:** Raising the glance gate to >= 95% per digit and blocking all Kotlin code in Phase 1 might stall a solo founder if recruiting 10+ unbriefed testers is slow, turning a fun brand differentiator into abandoned research. Mitigation: 5 unbriefed testers doing 4 randomized passes each already provides 20 trials per digit (~2 minutes per tester with a lightweight HTML flash script).
- **Tighter stencil geometry could erase lemur charm:** Forcing strict geometric counters on `4`, `5`, and `8` might make Tier A look like a generic rounded font with stripes rather than recognizable lemurs, undermining why the feature exists.
- **Changing `AlarmFiringScreen` from `HH:mm:ss` to big `HH:mm` + small `:ss` alters existing layout:** If the founder strongly prefers equal-sized seconds on the ringing alarm screen, narrowing the colon alone still leaves 6 digits (`6 × 48 + 2 × 18 = 324` units → ~44 dp per digit in 24-hour mode without AM/PM), which is tighter but might survive testing — worth confirming as an open question.

### Unknowns

- `[unverified]` **Artist/tooling capacity:** Whether the founder is commissioning a type illustrator, drawing SVGs in Figma/Illustrator, or generating vectors with Artificial Intelligence (AI) tools strongly affects how many silhouette iterations Phase 1 realistically supports.
- `[unverified]` **User preference on default state:** Whether functional lemur digits should default to OFF (opt-in beta) or ON (with opt-out to standard digits) once the glance gate passes is not locked in the plan.

---

## What Would Need to Be True for This Recommendation to Be Wrong

This "Adopt with amendments, design-gate-first" recommendation would be **wrong** in two opposite directions:

1. **Wrong to adopt even with amendments (should have been Reject):** If blind testing shows that *no* ring-tailed lemur silhouette can simultaneously exceed ~90% 1-second recognition on `4`, `5`, and `8` **and** remain recognizably a lemur without briefing. In that case, functional timekeeping digits on wake-critical alarm screens are a dead end, and the right plan would instead be a clean custom geometric/tabular display typeface paired with a dedicated lemur mascot illustration beside the clock.
2. **Wrong to block engineering behind a strict Phase 1 gate (should have been faster parallel build):** If LemurLoop already has an experienced vector illustrator ready to deliver validated glyphs within 24–48 hours *and* the founder wants to evaluate the silhouettes directly on a real physical phone at 1% Gentle Wake brightness inside `TimerFocusScreen` (behind a debug-only or default-OFF flag) rather than in a browser mockup. On-device OLED viewing at 1% brightness is genuinely more faithful than a laptop monitor — though a 1-screen standalone preview harness would still beat wiring `SettingsManager` + `AlarmActivity` prematurely.

---

## Open Questions for the Human

Only questions whose answers materially change Phase 1 or Phase 2 work:

1. **Alarm ringing clock format (`HH:mm` + small `:ss` vs. full-size `HH:mm:ss`):** Today `AlarmFiringScreen` renders 8 equal-size characters (`HH:mm:ss`, plus `AM`/`PM` in 12-hour mode). May we render `HH:mm` in large lemur digits with `:ss` and `AM`/`PM` as compact secondary standard text, or must all 6 digits (`HH:mm:ss`) be lemur silhouettes? *(Changes minimum glyph width math and Phase 1 test strings.)*
2. **Scope of Tier B "optional fun mode":** Is Tier B truly limited to onboarding and empty states (as in Delivery Sequence Step 4 — in which case 2–3 bespoke mascot illustrations or 3–4 digits suffice), or should users be able to toggle Tier B full-color digits onto live non-wake-critical clocks like `TimerFocusScreen` and `AlarmListScreen`? *(Changes Tier B asset count from ~3 illustrations to 11 dark-mode-aware color vectors.)*
3. **Default setting and Settings location:** When Tier A ships in Phase 2, should Lemur digits default to **OFF** (opt-in) or **ON** (opt-out) after passing the glance gate, and should the toggle live in a new **Appearance** section of `SettingsScreen` or under **Help & System** (saving immediately vs. via the top-bar Save button)? *(Changes `AlarmDefaults` / `SettingsManager`, `SettingsSearchRegistry`, and cold-launch default behavior.)*
4. **Wake-up check (`PlainWakeupCheckScreen`) inclusion:** Should the large 60-second `displayLarge` countdown in [WakeupCheckActivity.kt](../../../../app/src/main/java/com/elroi/lemurloop/ui/activity/WakeupCheckActivity.kt) stay standard Material text permanently (recommended for wake reliability), or opt into Tier A functional silhouettes? *(Changes v1 surface list and QA matrix.)*
