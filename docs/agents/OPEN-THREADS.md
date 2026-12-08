# Open threads

Work in progress across agent sessions: handoffs, pending decisions, and fixes waiting on verification. Any agent may add, update or remove entries. Date each entry, and remove it once it's resolved (git history keeps the record).

## Quick Alarm defaults — PR0 → PR1 → PR2 (2026-12-08)

Plan amended after Cursor+Gemini fan-out + meta; founder took meta defaults. Corpus: [docs/product/research/quick-alarm-defaults/](../product/research/quick-alarm-defaults/). Plan: `~/.cursor/plans/quick_alarm_defaults_2fcebd6b.plan.md` (mirror `artifact-plan.md` in that folder).

| Phase | Branch (intended) | Scope | Status |
|-------|-------------------|--------|--------|
| **PR0** | `fix/quick-alarm-pipeline-hygiene` | `AlarmDetailScreen` load vibration fields; `AlarmService` pass `aiPersona` into on-device `speak` | **Done (smoke PASS 2026-12-08)** — vib load + on-device TTS persona; JVM + SM-S928B. Merged PR #68. |
| **PR1** | `feature/quick-alarm-defaults-sheet` | DataStore + sheet UX (label, duration, presets, gear) + factory/create path; duration seed/backspace fixes | **JVM + device smoke PASS 2026-12-08** (SM-S928B EN) — awaiting founder OK before commit/push; PR2 not started |
| **PR2** | `feature/quick-alarm-defaults-ring` | Ring controls on Quick settings (AlarmDetail contract); no persona picker | After PR1 — **do not start** until founder OK |

Locked: create-row separate + global briefing content/prompts/name; no Quick persona UI; factory-fresh defaults; clear-to-Empty seed backspace; sheet gear; omit `briefingUserName`. Persona-keyed briefing cache **deferred**. Remove this entry when PR2 merges (or the thread is abandoned).

## `feature/per-alarm-persona` — revive or abandon? (2026-09-17)

The last remaining old remote branch. It has two unmerged commits not in `main`: `f9a0c92` (three-tier AI intelligence UI with a Local AI toggle) and `7d71682` (API key UX with a stacked verify button and status chip). It was never opened as a PR. The decision is pending on whether it overlaps with the current Intelligence Health and API Credentials settings. **Don't delete it** until that's decided.

## Timer last-10 countdown rhythm — merged, refined, Hebrew/screen-off check pending (2026-11-29)

The original fix (`claude/countdown-rhythm-fix-9lyls2`, PR #29) is **merged to `main`**: the cue fires 1.5 s early to warm up Text-to-Speech (TTS), and each digit is pinned to the wall clock instead of chaining on the previous one. Device QA on 2026-11-29 (Samsung SM-S928B, English) confirmed the beat is much better **and** surfaced two follow-ups, both fixed in branch `fix/timer-countdown-cadence` (unit-tested, English verified by ear + mic):

1. **Word-onset unevenness** — scheduling is even to ±13 ms (measured via on-device `onStart`), but "seven"/"six" open with a soft `s` that delays the heard syllable ~150 ms, so 8→7 sounded late. Added coarse per-locale onset compensation (`TimerLastTenCadence.onsetCompensationMillis`); inter-digit spread dropped from ±120 ms to ±30 ms. See known_bugs.md "Spoken countdown beat".
2. **Display off-by-one** — speech said `ceil(remaining)` ("10") while the display showed `floor` ("9"); `formatCountdown` now rounds up to match.
3. **First-digit cold-start** — "ten" lagged because the audio path cooled in the ~1.5 s warm-up gap. `primeVoicePath` now fills that window with muted real words (`speakMuted`, volume 0) to keep the engine hot; opening digits are stable by ear.
4. **TTS init race (reliability bug, fixed)** — an `onCreate` race could leave the engine "failed" and the countdown **silent**; readiness now comes from `status` alone. See known_bugs.md "Timer voice cue TTS init race".

**Still pending before mass production:** by-ear check with the **screen off**, in **Hebrew**, and re-characterising the onset tiers if the shipping default TTS voice differs from the measured Samsung/Google one. (Also noted this session: the QA phone was flaky on USB/wireless `adb` — unrelated to the app.)

## Device verification (2026-09-17 / updated 2026-12-01)

- **BUG-2** — verified; closed out of pending (see [known_bugs.md](../../known_bugs.md)).
- **BUG-4** — **natural path verified** 2026-11-30 (SM-S928B): sound + TTS on, no Stop tap; `onSpeechCompleted` → auto `ACTION_STOP_TTS` → `handleStopTts` + `onDestroy` both logged `WakeupCheck: Scheduling wakeup check`; `WakeupCheckActivity` after 1-minute delay. Manual Stop path verified earlier same day.
- **BUG-5** — **closed (JVM)** 2026-12-01: option (2) landed — injectable `SmsSender` + `MainThreadPoster`; `AccountabilityManagerTest` throws into catch and asserts Toast is only shown from the posted main-thread action (not on the caller). Device catch still hard to force (`SEND_SMS` early-return / `"000"` does not throw); not required once the unit lock exists.

## Lemur figurative digits — size scale + keypad plain Text; default ON accepted (2026-12-02)

Phase 1–3 merged (PRs #41–#43). Size scale (gates **1A–6A**, PR #49) + keypad plain Text (PR #50). Shared `FigurativeDigitSizes` + Compact/Default/Large; alarm Default `HH:mm` **118.sp** / `:ss` **54.sp`. **Keypad creation UI** stays plain `Text` when figurative ON; focus/list/alarm stay figurative. **Founder accept 2026-12-02:** Settings / missing-key default is **ON** (`FigurativeDigitsConfig.DEFAULT_ENABLED`). Fan-out corpus: [docs/product/research/figurative-digit-sizes/](../product/research/figurative-digit-sizes/).

**Device QA (2026-12-02, SM-S928B):** `pm clear` + install from `feature/figurative-default-on` — Settings **Lemur figurative digits** switch **ON** after onboarding; size step **Default** selected; timer keypad creation still shows plain `00:00:00` / digit Text. Stale “off by default” settings copy fixed in the same branch.

**Device checklist (2026-12-02, SM-S928B, `feature/figurative-device-checklist`):** Large≈Default clamp on ~384 dp Preview; Compact/Default/Large Preview + Compact timer list/focus; keypad plain Text; HE 12h Preview system `AM` Text. Recorded in [LEMUR-FIGURATIVE-DIGITS-SPEC.md](../design/lemur-figurative-digits/LEMUR-FIGURATIVE-DIGITS-SPEC.md). Compact list/micro muddiness noted as taste (Fork 2 parked).

**`fontScale` > 1 (2026-12-02, SM-S928B, `feature/figurative-fontscale-qa`):** `font_scale=1.3` — Preview Compact **761×282** / Default **896×332** / Large **900×333** (Large≈Default under width clamp; same as fontScale 1.0 px). Timer focus+list figurative OK; keypad plain Text; stopwatch detail hybrid + plain `.cc` readable. No code fix. Screenshots: primary `tmp/figurative-fontscale-qa/`. Checklist box checked in SPEC.

**Stopwatch ~60 Hz focus cost (2026-12-02, SM-S928B, `feature/stopwatch-figurative-perf`):** `adb dumpsys gfxinfo` on running detail — Default hybrid p99 **11 ms** vs plain OFF **10 ms** (hybrid rerun **11 ms**); Large hybrid p99 **12 ms**; missed vsync 0; GPU p99 ≈2 ms. **Verdict: keep hybrid as-is** (pass vs 16.67 ms tick budget). No product code fix. Evidence: primary `tmp/stopwatch-figurative-perf/`; harness in [tools/measure-stopwatch-focus-gfxinfo.sh](../design/lemur-figurative-digits/tools/measure-stopwatch-focus-gfxinfo.sh). Recorded in SPEC Execution / Perf gate.

**Human D1 closed (2026-12-02, founder):** Skip unbriefed human re-run. Product cute `selected/` art is accepted; the gate HTML still points at older `thumbnails/v1` SVG (not what the app shows). Agent-equivalent D1 remains on file. Reopen only on an explicit ask (e.g. rewire gate to `selected/` + new battery).

**Timer-ring figurative (2026-12-03, founder OK):** Grafted on `feature/timer-ring-figurative` — label + static figurative/`Text` `00:00:00` via `TimerDigits` + `TimerFocus` + clamp; colon advance ship 30; no negative dark-mode set. **Device smoke PASS** 2026-12-03 SM-S928B (figurative ON). See SPEC [Timer-ring digits](../design/lemur-figurative-digits/LEMUR-FIGURATIVE-DIGITS-SPEC.md#timer-ring-digits-locked-2026-12-03).

**Stopwatch list figurative (2026-12-05, founder OK):** Home cards hybrid = figurative time + plain `.cc`; role reuses **`TimerList` 40.sp** (no `StopwatchList`); laps/shade/notification stay plain. Grafted on `feature/stopwatch-list-figurative`; try-on SM-S928B. See SPEC [Stopwatch `.cc` policy](../design/lemur-figurative-digits/LEMUR-FIGURATIVE-DIGITS-SPEC.md#stopwatch-cc-policy-locked-2026-12-02).

**Still open:** none for figurative list leftover (Fork 2 remains parked below).

**Fork 2 silhouette — parked (founder 2026-12-02):** Explicit create→inspect on `feature/figurative-fork2-silhouette`. Candidates in [thumbnails/fork2/](../design/lemur-figurative-digits/thumbnails/fork2/) (digits 0–9, gallery + drafts). Taste verdict: **looks bad** — do **not** cement over `selected/`, do **not** ImageVector-wire. Phase 1 cute set remains ship source. Reopen only on a new explicit founder ask (not a quiet size bump).
