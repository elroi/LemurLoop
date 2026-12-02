# Open threads

Work in progress across agent sessions: handoffs, pending decisions, and fixes waiting on verification. Any agent may add, update or remove entries. Date each entry, and remove it once it's resolved (git history keeps the record).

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

**Device checklist (2026-12-02, SM-S928B, `feature/figurative-device-checklist`):** Large≈Default clamp on ~384 dp Preview; Compact/Default/Large Preview + Compact timer list/focus; keypad plain Text; HE 12h Preview system `AM` Text. Recorded in [LEMUR-FIGURATIVE-DIGITS-SPEC.md](../design/lemur-figurative-digits/LEMUR-FIGURATIVE-DIGITS-SPEC.md). Compact list/micro muddiness noted as taste (Fork 2 parked). **`fontScale` > 1** still unchecked. Human D1 still optional.

**Still open:**

- `fontScale` > 1 clamp merge check (device).
- Optional human D1 glance-gate.
- **Stopwatch figurative graft (policy locked, execution not started):** `.cc` / centisecond **Option 2** locked 2026-12-02 in [LEMUR-FIGURATIVE-DIGITS-SPEC.md](../design/lemur-figurative-digits/LEMUR-FIGURATIVE-DIGITS-SPEC.md) — focus hybrid (figurative `MM:SS` / `H:MM:SS` + plain `.cc`); list / laps / shade stay plain `Text`; role `StopwatchFocus` **72.sp**; reuse size step + typed clamp; **no** figurative `.` glyph. **Try-on accepted 2026-12-02 (SM-S928B):** detail hybrid + list plain. Still measure ~60 Hz focus cost when hardening; no timer-ring.

**Fork 2 silhouette — parked (founder 2026-12-02):** Explicit create→inspect on `feature/figurative-fork2-silhouette`. Candidates in [thumbnails/fork2/](../design/lemur-figurative-digits/thumbnails/fork2/) (digits 0–9, gallery + drafts). Taste verdict: **looks bad** — do **not** cement over `selected/`, do **not** ImageVector-wire. Phase 1 cute set remains ship source. Reopen only on a new explicit founder ask (not a quiet size bump).
