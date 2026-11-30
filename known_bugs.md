# Known Bugs

This document tracks bugs identified in the `aNewDawnAlarmClock` project.

## Pending Verification (Fixed in `fix/bug-fixes-2026-03`)

The following bugs have been implemented but are still awaiting manual verification in the UI/Service layer:

### BUG-2: AlarmActivity Intent Extra Key Typo
*   **Issue**: The intent extra key for "Evasive Snoozes Before Moving" was misspelled in `AlarmActivity.kt`, causing the setting to be ignored.
*   **Fix**: Updated to use the consistent `AlarmService.EXTRA_EVASIVE_SNOOZES_BEFORE_MOVING` constant.
*   **Status**: Verified on device 2026-11-30 (Samsung SM-S928B). With `EXTRA_IS_EVASIVE_SNOOZE=true` and `snoozeCount > evasiveSnoozesBeforeMoving` (threshold 1 → count 2), the Snooze button drifts and uses funny labels (e.g. "Too slow!"); at count == threshold the button stays fixed beside Dismiss. Extras wiring is live.
*   **Manual test checklist**:
    1. Create an alarm with **Evasive Snooze** enabled and **Snoozes before moving** set to `1`.
    2. Trigger the alarm, dismiss the challenge to get to the ringing screen, then tap **Snooze** once (snooze count is now 1, at the threshold).
    3. Let the alarm re-fire after the snooze duration.
    4. On this second ring, tap **Snooze** again.
    5. **Expected**: the Snooze button visibly drifts around the screen on this second tap (evasive behavior engaged), instead of staying put. If it does not move, the setting is still being ignored.

### BUG-4: Wakeup Check Skipped after Natural TTS Completion
*   **Issue**: The "Smart Wakeup" safety check only triggered if the user manually stopped the briefing. If the briefing finished naturally, the check was skipped.
*   **Fix**: Added `scheduleWakeupCheck()` to the `onDestroy()` method of `AlarmService` to ensure it fires regardless of how the briefing ends.
*   **Status**: Fixed in code (`AlarmService.onDestroy()` calls `scheduleWakeupCheck()` when smart wakeup + briefing were active and TTS wasn't cancelled). Awaiting verification of the 3-minute post-briefing safety check.
*   **Manual test checklist**:
    1. Enable **Smart Wakeup** and **Briefing** on an alarm, with a short wakeup-check delay (e.g. 1 minute) for a faster test.
    2. Trigger the alarm and let the briefing play to completion naturally — do **not** tap Stop/Dismiss on the TTS.
    3. Wait for the configured wakeup-check delay after the briefing ends.
    4. **Expected**: the Wake-up Check screen (`WakeupCheckActivity`) appears after the delay, confirming `scheduleWakeupCheck()` fired even though the briefing ended on its own.
    5. Repeat, but this time tap **Stop** on the TTS partway through, and confirm the check still fires (the `handleStopTts()` path).

### BUG-5: AccountabilityManager Toast Threading Crash
*   **Issue**: `Toast.makeText()` was called from a background IO coroutine when an SMS failed, which causes an Android runtime crash.
*   **Fix**: Wrapped the Toast call in a `Handler(Looper.getMainLooper()).post` block.
*   **Status**: Fixed in code (`AccountabilityManager.kt:207-208` posts the `Toast` via `Handler(Looper.getMainLooper())`). Awaiting verification of error handling during SMS failure.
*   **Manual test checklist**:
    1. Set up an alarm with a **Buddy** phone number and a short accountability delay.
    2. Force the SMS send to fail — e.g. revoke the SMS permission, or use an invalid/unreachable phone number, so `sendMissedAlarmMessage()` hits its failure path.
    3. Trigger the alarm and let the accountability timer elapse without dismissing.
    4. **Expected**: a Toast reporting the SMS failure appears (via `R.string.toast_sms_failed`) and the app does **not** crash. Watch Logcat/crash logs (`cacheDir/crash_*.txt`) to confirm no `CalledFromWrongThreadException`.

### BUG-8: AlarmService.handleSnooze() Dropped Extras on Snooze
*   **Issue**: `handleSnooze()` built the re-fire `Intent` for `AlarmReceiver` by hand with a manual `putExtra` chain that silently omitted `EXTRA_BRIEFING_TIMEOUT` (and, before an earlier partial fix, also omitted the Smart Wakeup extras and `EXTRA_BRIEFING_ENABLED`). Any alarm with a non-default "briefing timeout" (how long to wait for reading when TTS is off) reset to the 30s default after every snooze.
*   **Fix**: Extracted the forwarded-extras mapping into a pure `AlarmSnoozeExtras.build(...)` function (`app/src/main/java/com/elroi/lemurloop/service/AlarmSnoozeExtras.kt`), covering every extra `AlarmReceiver` forwards on initial fire, including `EXTRA_BRIEFING_TIMEOUT`. `handleSnooze()` now applies this map to the `Intent` instead of listing `putExtra` calls by hand, so a future extra added to one side can't silently drop off the other without the test noticing. Regression test: `AlarmSnoozeExtrasTest` (`app/src/test/java/com/elroi/lemurloop/service/AlarmSnoozeExtrasTest.kt`) asserts the forwarded key set matches `AlarmReceiver`'s canonical set and that a non-default briefing timeout survives.
*   **Status**: Fixed in code, JVM unit test covers it (no manual verification needed — this is a pure-function regression test, not a UI behavior).

## Open bugs (not fixed)

### Timer keep-screen-on setting ignored (2026-11-30)
*   **Issue**: Timer settings expose **Keep screen on** (`TimerSettings.keepScreenOn`, DataStore + `TimerSettingsScreen`), but `TimerScreen` / `TimerFocusScreen` called `KeepTimerScreenOn(keepTimerScreenOn(state.timers))`. `keepTimerScreenOn` only checked whether any timer is `Running` — it never read the setting — so toggling Off had no effect on list/focus screens.
*   **Contrast**: Stopwatch V1 gates correctly via `keepStopwatchScreenOn(phase, keepScreenOnSetting)` (do not copy the Timer bug when touching keep-screen-on elsewhere).
*   **Status**: Fixed on branch `fix/timer-keep-screen-on` (not merged yet). `keepTimerScreenOn(timers, keepScreenOnSetting)` ANDs the setting; `TimerListUiState.keepScreenOn` / ViewModel observe `TimerSettingsRepository`. Unit test: Off + Running → false.
*   **Tracked**: [docs/agents/OPEN-THREADS.md](docs/agents/OPEN-THREADS.md) (2026-11-30).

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
