# Xtreme-style stopwatch

**Date:** 2026-11-30  
**Status:** Locked after product brainstorm. Implementation follows this spec.  
**Reference:** Alarm Clock Xtreme stopwatch (AVG FAQ / Play listing). Timer design remains separate (`2026-11-12-timer-design.md`).

The Stopwatch home tab becomes a real elapsed-time stopwatch. One session, laps, sticky shade notification while Running or Paused, keep-screen-on while the tab is visible and Running. Share and volume-button control stay later. Sleep stays not ready. Timers and alarms are untouched.

## Locked product (V1)

- **One** stopwatch on the Stopwatch tab (not a list of stopwatches).
- Digits show total elapsed to **1/100 s**, left-to-right even in Hebrew.
- Phases: **Idle**, **Running**, **Paused**.
- Controls:
  - Idle: **Play**
  - Running: **Pause**, **Lap**
  - Paused: **Play** (resume), **Reset** (clears time and all laps → Idle)
- **Lap** only while Running. Newest lap first. Each lap stores split duration and cumulative total at lap time.
- Lap cap: **200**. Further Lap taps are refused (no toast required in V1; UI simply no-ops / ignores).
- **Sticky ongoing notification** while Running or Paused. Cleared when Reset returns to Idle.
  - Running: chronometer-style elapsed; actions Pause, Lap.
  - Paused: paused label + frozen time; actions Resume, Reset.
  - Content tap opens the Stopwatch tab.
- **Keep screen on** default **on**, only while the Stopwatch tab is visible and phase is Running. Toggle lives on Stopwatch settings.
- **Survive** leaving the app and process death (persist + restore). **Reboot** (or boot-count mismatch) clears the session to Idle zero.
- No share, no volume-key control, no voice callouts, no multiple stopwatches, no coupling to alarms or countdown timers.

## Time model

Elapsed time uses monotonic `SystemClock.elapsedRealtime()`, not wall clock.

- Running: `elapsed = accumulatedMillis + (nowElapsedRealtime - runStartedElapsedRealtime)`.
- Paused / Idle: `elapsed = accumulatedMillis` (Idle is always 0 with empty laps).
- Wall-clock or time-zone changes do not stretch or shrink elapsed time.
- After reboot, `elapsedRealtime` restarts; stored run-start values are invalid. Boot reconciliation clears to Idle.

## Architecture

Do **not** extend `CountdownTimer` or the timer Room table.

```
UI (StopwatchScreen / Settings) → StopwatchViewModel
  → StopwatchController (repo + session service port)
  → StopwatchRepository (Room) + StopwatchSettingsRepository (DataStore)
  → StopwatchSessionService (FGS + sticky notification)
BootReceiver / process start → clear session when boot count mismatches or BOOT_COMPLETED
```

### Domain (`domain/stopwatch`)

- `StopwatchSession` — phase, `accumulatedMillis`, `runStartedElapsedRealtime` (nullable when not Running), ordered laps, `bootCount`.
- `StopwatchLap` — `splitMillis`, `totalMillis`.
- `StopwatchPhase` — Idle | Running | Paused.
- `StopwatchTransitions` — pure play / pause / resume / lap / reset; refuse invalid transitions; refuse lap at cap.
- `StopwatchClock` (or injected longs) — `elapsedRealtimeMillis()`, `bootCount()` for tests.
- `StopwatchController` — applies transitions, persists, starts/stops session service.
- `StopwatchSessionServicePort` — start/update/stop for Running/Paused; Idle stops.

### Data

- Room table `stopwatch_session` — single row (fixed id `1` or upsert-one). Bump `AppDatabase` from 28 → 29; add `MIGRATION_28_29`; register migration in all three places (database annotation/list, `AppModule` builder, any test helpers that list migrations).
- Laps stored as a structured column (JSON string or TypeConverter list) on that row.
- DataStore `stopwatch_settings` with `keepScreenOn: Boolean = true`. Not on `SettingsManager`.
- Wipe-all: stop session service, clear session row, clear stopwatch settings (extend wipe path next to `TimerDataWiper`).

### Service / platform

- `StopwatchSessionService` — foreground while Running or Paused.
- Foreground service type: **`dataSync`** (already permitted in the manifest; no media playback).
- Notification channel id `stopwatch_session` (low/default importance, no sound). Notification id must not be `111`, timer ring, timer finished, timer voice cue, or sleep tracking ids.
- `startForeground` before any slow work. Sticky (`ongoing`); user cannot swipe it away; Reset/Idle cancels it.
- Boot: on `BOOT_COMPLETED`, clear stopwatch session to Idle and ensure service/notification are stopped. Do not auto-resume after reboot.

### UI / navigation

- `HomeDestination.Stopwatch` + `HomeTabBody.Stopwatch`.
- `HomeTabRoute` gains a **named** `stopwatch: @Composable () -> Unit` slot (same discipline as `timer` / `alarmList`).
- `StopwatchScreen` — title, settings gear, digits, lap list, phase controls.
- `Screen.StopwatchSettings` route `stopwatch_settings` (not a home-tab route → bar hidden).
- Settings search: Stopwatch + Keep screen on → `stopwatch_settings` sub-screen; update `SettingsSubScreenRoutesTest` / labels as required.
- Strings in `values`, `values-iw`, `values-he`. Glossary already has Stopwatch = סטופר.

## Deliberate divergences from Xtreme

| Xtreme | LemurLoop V1 |
|---|---|
| Share results | Deferred |
| Volume buttons for start/pause/lap | Deferred |
| Sticky while running (FAQ example) | Sticky while Running **or** Paused |
| Reboot behavior unspecified in FAQ | Explicitly clear to Idle on reboot |

## Out of scope

Share; volume-button control; stopwatch voice callouts; Cloud TTS; multiple stopwatches; Sleep tab behavior; NLP; buddy SMS / briefing / math / smile; storing stopwatch as an alarm or timer row; online radio.

## Testing

**JVM (required)**

- Transitions: play, pause, resume, lap, reset; refuse lap while Idle/Paused; refuse lap at 200; reset clears laps.
- `elapsedAt` across pause/resume segments (table-driven).
- Boot-count mismatch / clear → Idle.
- Home tabs: Stopwatch destination is `Stopwatch`, not `Unavailable`; body mapping; named slot wiring (`HomeTabsTest`).
- Settings search route/title for stopwatch settings.

**Manual device QA**

- Tick continues with screen off; shade shows Running chronometer and Paused state; process kill restores session; reboot → Idle; keep-screen-on on the tab; Hebrew/RTL (digits LTR, bar order).

## Post-delivery

- Minimum smoke: start → background → shade Pause → open → Lap → Pause → Reset; kill process while Running and restore; reboot clears.
- Hardening later: share, volume keys, any FGS type Play policy follow-ups.
- Backlog: share, volume control, voice callouts.
