# Lemur figurative digits — lessons (2026-12-01)

Durable learnings from Phase 1 art. Canonical assets: [`thumbnails/selected/`](thumbnails/selected/) (`LOCKED.md`). Spec: [`LEMUR-FIGURATIVE-DIGITS-SPEC.md`](LEMUR-FIGURATIVE-DIGITS-SPEC.md).

## Art pipeline

1. **Character-first ≠ code-first SVG.** Geometric “digit + ear nubs” can look legible as numerals and still fail “reads as a lemur.” For mascot figurative glyphs: **GenerateImage → founder iterate → cement `selected/` → later trace to `ImageVector`.** Do not ship the early SVG path experiments (`thumbnails/v1`) as the product alphabet.
2. **Cement with a folder.** Multiple `v2`…`v5` rounds are fine for exploration; the ship source of truth is **`thumbnails/selected/`** + `LOCKED.md` + gallery — not chat history.
3. **Lock a face grammar early.** Once a cute white-mask face wins, every new glyph must use that face as a reference. Otherwise you get two face families (e.g. 5/6/9 drifted).
4. **Put anatomy in the prompt as hard rules.** One tail (not both sides), tip direction (root vs tip), “not a 3,” “tail up not down,” open counter size. Models ignore soft wishes; reference a winner JPG.
5. **Period marks = two badges.** English 12-hour uses **AM** and **PM** figurative marks only — **no separate M.** Matches the app’s one period slot and Layout A width. Hebrew period stays system `Text` until dedicated marks exist.
6. **Split sessions.** Art exploration/cement in one chat; commit/PR and Phase 2 (`ImageVector` / `TimerDigits`) in a fresh chat when context is full.

## What failed earlier

- Agent-only “D1” on geometric SVG did not prove product art — founder “looks like a lemur?” overturned it.
- GenerateImage without winner references drifts (faces, tails, A≈4, colon≈8).

## Phase 2 reminder

Trace from **`selected/*.jpg`**, not from `v1` SVG or unpicked `v2`–`v5` drafts.

## Phase 3 — ring size & verification (2026-12-01)

1. **Cute faces muddy at Text-clock size.** Cemented white-mask glyphs tinted mono at ~64 sp read as dirty speckles, not theme. **Fork 1 (size only)** rescued the ringing alarm: Layout A locked at **`HH:mm` 118.sp** / **`:ss` 54.sp** (founder-accepted on SM-S928B). Constants live in `AlarmFigurativeClock.kt`.
2. **Width ceiling before “go larger.”** Approximate `HH:mm` row width ≈ `2.7 × heightDp` (four digit advances + half-advance colon). On ~384 dp-wide phones with 32 dp side padding, ~118 sp is the edge before horizontal clip — compute before bumping.
3. **Fork 2 parked after taste fail (2026-12-02).** Create→inspect on branch `feature/figurative-fork2-silhouette` produced Tier A silhouette candidates under `thumbnails/fork2/` (digits only). Founder: **looks bad** — keep parked; do **not** cement over `selected/` or ImageVector-wire. List muddiness may remain; durable fix is still a better redraw + D1 when reopened explicitly — not endless size bumps.
4. **Visual proof ≠ a11y tree.** Figurative `:ss` may look like system Text in a screenshot caption while uiautomator has **no** seconds `TextView` (Icons + parent `contentDescription` only). Trust pixels + node class.
5. **Settings default is ON** after founder accept **2026-12-02** (`FigurativeDigitsConfig.DEFAULT_ENABLED`; SettingsManager / ViewModel `stateIn` / `FigurativeDigitsConfig()` share that constant — avoid AlarmDefaults-style divergence). **2026-12-01** hold OFF is superseded. Users who already wrote OFF in DataStore stay OFF. Cold-start `produceState(FigurativeDigitsConfig())` now matches the ON default; an explicit OFF user may briefly flash ON until DataStore collects.

## Size scale (shipped 2026-12-01; gates 1A–6A)

1. **Figurative ≠ Text metrics.** Timer inheriting Material `fontSize` keeps faces muddy; alarm looked good only after an explicit larger scale (118/54). ON surfaces use `FigurativeDigitSizes` role baselines × Compact/Default/Large, not “whatever the TextStyle was.”
2. **Clamp is typed.** Never `min(sp, dp)`. Convert scaled `sp` with `toDigitHeightDp()` (includes `fontScale`), then clamp in **dp** against **container** constraints (`BoxWithConstraints`), not raw screen width.
3. **Call-site map beats role poetry.** Timer **creation keypad** (hero time, digit keys, presets) stays plain `Text` even when figurative is ON — fun glyphs belong on **displayed** surfaces (alarm Preview/ring, timer focus, timer list). The alarm **list** stays plain `headlineLarge` even when figurative digits are ON. Gate 2A already locked presets; post–size-scale taste extended that to hero + digit pad. Domain still keeps `TimerKeypadHero` / `TimerKeypadDigit` baselines for history/tests; UI does not wire them. Do not invent a shared micro role that overflows preset chips.
4. **Named size steps → segmented control** in Settings (Compact/Default/Large). Live DataStore write like the figurative flag; combine `(enabled, step)` in one read (`figurativeDigitsConfigFlow` / `rememberFigurativeDigitsConfig`) to avoid a second cold-start size flash.
5. **Fan-out on judgement plans pays.** Stage 1/2 corpus: [`docs/product/research/figurative-digit-sizes/`](../../product/research/figurative-digit-sizes/). Soft optionality and unit-mismatched clamps are exactly what independent reviews catch.
6. **Stopwatch Option 2 is shipped + measured.** `.cc` policy locked **2026-12-02**: focus + **list** = figurative time + plain `.cc`; laps/shade/notification = plain `Text`; detail role `StopwatchFocus` **72.sp**; list reuses `TimerList` **40.sp** (no `StopwatchList`); **no** figurative `.` glyph. Detail ~60 Hz gfxinfo **2026-12-02** keep-as-is; list hybrid founder OK **2026-12-05**. See SPEC “Stopwatch `.cc` policy”.
7. **List Compact can look muddy.** Device QA after size scale: timer-list digits at Compact may still feel dirty. Do **not** silently redraw art. Fork 2 silhouette pass was tried and **parked for taste** (2026-12-02); reopen only on an explicit founder ask. **2026-12-02 checklist:** Compact timer-list + Compact Preview `:ss` still muddy/abstract vs Default; Large≈Default on SM-S928B (~384 dp) — Preview clock px Default 896×332 ≈ Large 900×333.
8. **120 Hz “janky %” ≠ sole perf fail.** Stopwatch UI ticks ≈60 Hz (`delay(16)`). On a 120 Hz panel, gfxinfo flags many frames past the ~8.3 ms deadline even when p99 stays under the **16.67 ms** tick budget. Prefer p99 vs 16.67 ms, ON vs OFF delta, missed vsync = 0; ignore raw janky % alone (SPEC Perf gate / `tools/STOPWATCH-FOCUS-GFXINFO.md`).

## Process — art, QA, settings (2026-12-02)

1. **Create → inspect → decide before `ImageVector`.** Fork 2 (and any redraw) stays in `thumbnails/…` until founder cements; do not wire Compose from unpicked drafts.
2. **Phase 1 refs poison style shifts.** Feeding cemented cute `selected/*.jpg` into GenerateImage reintroduces white-mask faces. For Tier A silhouettes, prompt without those refs (or with strong no-face constraints) and compare in a gallery.
3. **Floating ear nubs recreate mud.** Detached squares/triangles at Compact read as speckles — the same failure mode as cute faces at small size. Ear/tail cues must be **fused** into the filled stroke or omitted.
4. **Clamp proof = Preview clock bounds.** On device, Edit Alarm → **Preview** (not adb-started `AlarmService`). Compare uiautomator `content-desc` time-row bounds in px across Compact/Default/Large (e.g. Default ≈ Large under width clamp). **`fontScale` > 1 does not escape that ceiling** — SM-S928B `font_scale=1.3` (2026-12-02): Compact **761×282** / Default **896×332** / Large **900×333**, same merge px as fontScale 1.0. Digits scale via `toDigitHeightDp` then width-clamp; do not treat “Large looks the same” as a bug when bounds match.
5. **App language is not in Settings search.** `SettingsSearch` has no Language row — searching “Language” / “Hebrew” finds nothing. Path: Settings → **Help & System** → **App language**.
6. **Figurative size step controls are section UI, not search rows.** Search can land on “Lemur figurative digits” / “Figurative digit size” titles, but Compact/Default/Large live in **Help & System** (scroll to the segmented control). Do not expect those chips in the search-results list.
7. **Preserve gitignored QA artifacts before worktree teardown.** Device screencaps under worktree `tmp/` are lost on `worktree remove` unless copied first (e.g. primary `tmp/device-checklist-pr53/`, `tmp/figurative-fontscale-qa/`).
8. **Park notes / checklist closes belong on `main`.** Taste-fail, finished device boxes, and “no code fix” outcomes go in SPEC + OPEN-THREADS + this file via a **docs-only PR** when measurement shows no product bug — do not invent a code change to “complete” the thread.
9. **Never judge product figurative from `glance-gate.html` / `thumbnails/v1`.** The interactive D1 harness still loads old geometric SVG. The app ships cute cemented `selected/` ImageVectors. Founder almost “dropped” glyphs after a phone D1 demo of **v1** — product art was fine. Human D1 **closed 2026-12-02** (agent-equivalent pass stands; skip unbriefed battery). Any future human gate must rewire to `selected/` (or equivalent) first — see [`gate/README.md`](gate/README.md).
10. **Timer-ring figurative is not a paint-over.** Pre-graft `TimerRingActivity` was label + Dismiss only — **no countdown digits**. Founder OK 2026-12-03 added a static `00:00:00` surface (`TimerDigits` + `TimerFocus`), not a drop-in onto an existing clock. List figurative stays a separate founder OK. Mockups that size `colon.jpg` by JPG aspect (same box as digits) lie about ship colon advance (30); size by `LemurGlyphMetrics`. Founder “colon much narrower” after a bad mock is **not** alone a reason to change global `COLON_VIEWPORT_WIDTH` — compare ship half (30) in Compose/`LemurTimeRow` first.
11. **Phone HTML demos are fragile.** `adb reverse` + Chrome to a laptop `http.server` dies on force-stop / reverse reset; lock screen yields black screencaps. Prefer in-app surfaces for product taste; use long hold-frames if the gate must be screenshotted.
12. **No negative / dark-mode glyph alphabet.** Tier A is mono `ImageVector` + Compose `Icon` tint (`onBackground` / content color). Cream JPG mockup cards on black are not what the app draws. White faces in `selected/` rasters become evenodd holes at runtime (background shows through) — that is accepted Tier A, not a prompt to duplicate inverted assets. Delight/opaque face fills need a separate founder OK.
