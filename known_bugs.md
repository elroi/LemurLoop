# Known Bugs

This document tracks bugs identified in the `aNewDawnAlarmClock` project.

## Verified (device)

### BUG-2: AlarmActivity Intent Extra Key Typo
*   **Issue**: The intent extra key for "Evasive Snoozes Before Moving" was misspelled in `AlarmActivity.kt`, causing the setting to be ignored.
*   **Fix**: Updated to use the consistent `AlarmService.EXTRA_EVASIVE_SNOOZES_BEFORE_MOVING` constant.
*   **Status**: Verified on device 2026-11-30 (Samsung SM-S928B). With `EXTRA_IS_EVASIVE_SNOOZE=true` and `snoozeCount > evasiveSnoozesBeforeMoving` (threshold 1 → count 2), the Snooze button drifts and uses funny labels (e.g. "Too slow!"); at count == threshold the button stays fixed beside Dismiss. Extras wiring is live.

### BUG-4: Wakeup Check Skipped after Natural TTS Completion
*   **Issue**: The "Smart Wakeup" safety check only triggered if the user manually stopped the briefing. If the briefing finished naturally, the check was skipped.
*   **Fix**: `AlarmService.onDestroy()` also calls `scheduleWakeupCheck()` when smart wakeup + briefing were active and `ttsJob` was not cancelled (belt-and-suspenders beside `handleStopTts()`).
*   **Status**: Verified on device 2026-11-30 (SM-S928B). Alarm with Smart Wakeup + Briefing + TTS + **sound on**, wakeup-check delay 1 minute. Briefing finished naturally (no Stop tap). Log: `TTS finished speaking` → `onSpeechCompleted` → UI auto-sends `ACTION_STOP_TTS` (~2 s) → `handleStopTts` → `WakeupCheck: Scheduling wakeup check` (logged twice: `handleStopTts` + `onDestroy`) → `WakeupCheckActivity` after the delay. On-device TTS spoke (Cloud precompute miss/fallback OK). Manual Stop path was already confirmed earlier the same day.

### Timer keep-screen-on setting ignored (2026-11-30)
*   **Issue**: Timer list/focus kept the screen on whenever any timer was `Running`, ignoring `TimerSettings.keepScreenOn`.
*   **Fix**: `keepTimerScreenOn(timers, keepScreenOnSetting)` ANDs the setting (mirrors Stopwatch); `TimerViewModel` observes `TimerSettingsRepository`.
*   **Status**: Merged in [PR #38](https://github.com/elroi/LemurLoop/pull/38) (`fix/timer-keep-screen-on` → `main`).

## Pending Verification (Fixed in `fix/bug-fixes-2026-03`)

### BUG-5: AccountabilityManager Toast Threading Crash
*   **Issue**: `Toast.makeText()` was called from a background IO coroutine when an SMS failed, which causes an Android runtime crash.
*   **Fix**: Wrapped the Toast call in a `Handler(Looper.getMainLooper()).post` block.
*   **Status**: Fixed in code (`AccountabilityManager.sendSms` catch posts Toast on the main looper). **Toast-on-exception path still unverified on device** (2026-11-30): `SEND_SMS` denied → early return before `sendSms` (no Toast); with permission, `sendTextMessage("000")` does not throw (logs `SMS sent`). No crash / no `CalledFromWrongThreadException` in those runs. Hitting the `catch` needs a sync `SmsManager` throw without product changes — see options in [OPEN-THREADS.md](docs/agents/OPEN-THREADS.md).
*   **Manual test checklist** (when a sync failure can be forced):
    1. Set up an alarm with a **Buddy** phone number and a short accountability delay.
    2. Force `sendSms`'s `SmsManager` call to **throw** (permission revoke alone is insufficient — it returns before `sendSms`).
    3. Trigger the alarm and let the accountability timer elapse without dismissing.
    4. **Expected**: Toast `toast_sms_failed` on the main thread; no crash / no `CalledFromWrongThreadException` in logcat or `cache/crash_*.txt`.

### BUG-8: AlarmService.handleSnooze() Dropped Extras on Snooze
*   **Issue**: `handleSnooze()` built the re-fire `Intent` for `AlarmReceiver` by hand with a manual `putExtra` chain that silently omitted `EXTRA_BRIEFING_TIMEOUT` (and, before an earlier partial fix, also omitted the Smart Wakeup extras and `EXTRA_BRIEFING_ENABLED`). Any alarm with a non-default "briefing timeout" (how long to wait for reading when TTS is off) reset to the 30s default after every snooze.
*   **Fix**: Extracted the forwarded-extras mapping into a pure `AlarmSnoozeExtras.build(...)` function (`app/src/main/java/com/elroi/lemurloop/service/AlarmSnoozeExtras.kt`), covering every extra `AlarmReceiver` forwards on initial fire, including `EXTRA_BRIEFING_TIMEOUT`. `handleSnooze()` now applies this map to the `Intent` instead of listing `putExtra` calls by hand, so a future extra added to one side can't silently drop off the other without the test noticing. Regression test: `AlarmSnoozeExtrasTest` (`app/src/test/java/com/elroi/lemurloop/service/AlarmSnoozeExtrasTest.kt`) asserts the forwarded key set matches `AlarmReceiver`'s canonical set and that a non-default briefing timeout survives.
*   **Status**: Fixed in code, JVM unit test covers it (no manual verification needed — this is a pure-function regression test, not a UI behavior).

## Open bugs (not fixed)

_None currently tracked as open product bugs. Remaining item under Pending Verification: BUG-5 Toast-on-exception device path._

## Known Limitations

### Spoken countdown beat — residual word-onset unevenness (mitigated)
*   **Issue**: The timer last-10 spoken countdown schedules every digit evenly on the beat — verified on-device that the Text-to-Speech (TTS) engine's `onStart` intervals land within ±13 ms of 1.000 s. But number words begin with sounds of different loudness: the vowel in "eight" is audible instantly, while the soft "s" in "seven"/"six" delays the *heard* syllable by ~150 ms. So an evenly-*scheduled* countdown can still *sound* uneven. The most audible case is the gap before "seven" right after "eight" (~145 ms late), caught by ear during device QA (2026-11) and confirmed by measuring each word's onset-to-audible-energy delay from on-device synthesis.
*   **Fix (mitigation)**: Two parts, both in `TimerVoiceCueService.speakLastTen`:
    1. `TimerLastTenCadence.onsetCompensationMillis(language, digit)` speaks late-onset words a little earlier (coarse tiers: 0 / 80 / 140 ms), per locale, so audible energy lands closer to the beat. Tiers derived from on-device synthesis of each digit (Samsung/Google TTS, English + Hebrew, 2026-11). Unit test: `TimerLastTenCadenceTest`.
    2. The first digit ("ten") was cold-starting late because the EnterLastTen cue fires ~1.5 s early and the audio path cooled during the wait. `primeVoicePath` now fills that window with **muted** real number words (volume 0, `speakMuted`), keeping the synth + playback path hot so the opening digits do not wobble.
*   **Residual / limitation**: Coarse tiers leave ~20–40 ms of residual spread — well under the ~145 ms that was audible, but not zero. The tier values are **TTS-engine/voice-specific**; a different engine or voice could need different tiers. Only English and Hebrew are characterised; any other language returns 0 compensation, i.e. the plain even schedule — never *worse* than before. Muting via `KEY_PARAM_VOLUME = 0` is assumed to still exercise the audio path; if a future engine optimises silent playback away, priming would stop warming it.
*   **Status**: Mitigated in code + JVM unit test; device-verified by ear (English, screen on, Samsung SM-S928B, 2026-11). Before mass production, verify with the **screen off** and in **Hebrew**, and re-characterise the tiers if the shipping default TTS voice differs from the one measured here.

### Timer voice cue TTS init race (fixed, device-verified)
*   **Issue**: `TimerVoiceCueService.onCreate` created the `TextToSpeech` engine and, in the init callback, decided readiness from `status == SUCCESS && tts != null`. The callback can fire **before** the constructor returns and assigns `tts`, so `tts` was null, readiness resolved **false**, the utterance listener was never attached, and `speakLastTen` bailed at `if (!ttsReady.await()) return` — the spoken countdown **silently did not play**. Intermittent (timing-dependent; reproduced consistently after many rapid relaunches).
*   **Fix**: The init callback now signals readiness from `status` alone (no field read), and the audio attributes + utterance listener are configured on the constructor's returned reference after construction.
*   **Status**: Fixed in code; device-verified the countdown plays again (2026-11). No unit test — the race is in Android TTS construction timing, not pure logic.
