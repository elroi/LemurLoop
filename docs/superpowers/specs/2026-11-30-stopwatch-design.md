# Xtreme-style stopwatch

**Date:** 2026-11-30  
**Status:** Locked after product brainstorm + fan-out Stage 3 gates.  
**Reference:** Alarm Clock Xtreme stopwatch (AVG FAQ / Play listing). Timer design remains separate (`2026-11-12-timer-design.md`).  
**Fan-out:** `docs/product/research/xtreme-stopwatch-plan/`.

The Stopwatch home tab becomes a real elapsed-time stopwatch. One session, laps, shade notification while Running or Paused, keep-screen-on while the tab is visible and Running. Share and volume-button control stay later. Sleep stays not ready. Timers and alarms are untouched.

## Locked product (V1)

- **One** stopwatch on the Stopwatch tab (not a list of stopwatches).
- Digits show total elapsed to **1/100 s**, left-to-right even in Hebrew, tabular numerals.
- Phases: **Idle**, **Running**, **Paused**.
- Controls:
  - Idle: **Play**
  - Running: **Pause**, **Lap**
  - Paused: **Play** (resume), **Reset** (clears time and all laps → Idle)
- **Lap** only while Running. Newest lap first. Each lap stores split duration and cumulative total at lap time.
- Lap cap: **200**. At cap, Lap is disabled in UI and omitted from the notification (not a silent enabled no-op).
- **Ongoing notification** while Running or Paused. Cleared when Reset returns to Idle.
  - Running: chronometer-style elapsed; actions Pause, Lap. Backed by a **foreground service**.
  - Paused: paused label + frozen time; actions Resume, Reset. **Plain ongoing notification** (no FGS).
  - Content tap opens the Stopwatch tab (`MainActivity` / `MainScreen` intent contract, mirror Timer).
  - On API 34+, ongoing notifications may be user-dismissible; do not claim “cannot swipe away.”
- **Keep screen on** default **on**, only while the Stopwatch tab is visible and phase is Running. The settings toggle must actually gate this (do not copy Timer’s unused-setting bug).
- **Survive** leaving the app and process death for the **session row and elapsed truth**. Shade restore after process kill is **Soft**: returns on next app open (not required to self-revive without opening).
- **Reboot:** clear to Idle. Validity: `BOOT_COMPLETED` clear plus monotonic invalidation (`runStartedElapsedRealtime > now` → Idle). Do not clear on `TIME_SET`.
- **`POST_NOTIFICATIONS` denied:** degraded — in-app works; shade may be absent.
- No share, no volume-key control, no voice callouts, no multiple stopwatches, no coupling to alarms or countdown timers.

## Stage 3 gates (founder)

| Gate | Lock |
|---|---|
| G1 FGS | FGS **only while Running**; plain ongoing while **Paused**. Never `dataSync`. |
| G2 Process death | Soft shade restore on next open |
| G3 Boot | `BOOT_COMPLETED` + monotonic invalidation |
| G4 Notifications permission | Degraded without shade |
| G5 Laps | Single Room `TEXT` column (delimiter or `org.json`); no new serialization library |

## Time model

Elapsed time uses monotonic `SystemClock.elapsedRealtime()`, not wall clock.

- Running: `elapsed = accumulatedMillis + (nowElapsedRealtime - runStartedElapsedRealtime)`.
- Paused / Idle: `elapsed = accumulatedMillis` (Idle is always 0 with empty laps).
- `elapsedAt` never returns negative; invalid run-start → treat session as Idle.
- Wall-clock or time-zone changes do not stretch or shrink domain elapsed time.
- Shade Chronometer uses wall-clock `setWhen`; on `TIME_SET` while Running, **refresh** the notification `when` without clearing the session.
- After reboot, `elapsedRealtime` restarts; stored run-start values are invalid → Idle.

## Architecture

Do **not** extend `CountdownTimer` or the timer Room table.

```
UI → StopwatchViewModel
  → StopwatchController (@Singleton, Mutex) → Repo + NotifPort
  → Room stopwatch_session + DataStore stopwatch_settings
  → Running: StopwatchSessionService (FGS, non-dataSync)
  → Paused: NotificationManager ongoing only
BootReceiver BOOT_COMPLETED → force-clear to Idle
```

### Domain (`domain/stopwatch`)

- `StopwatchSession` — phase, `accumulatedMillis`, `runStartedElapsedRealtime` (nullable when not Running), ordered laps. Optional `bootCount` is not the sole validity authority.
- `StopwatchLap` — `splitMillis`, `totalMillis` (and stable lap number for UI keys).
- `StopwatchPhase` — Idle | Running | Paused.
- `StopwatchTransitions` — pure play / pause / resume / lap / reset; refuse invalid; refuse lap at cap.
- Force-clear for boot/wipe (not phase-gated reset).
- `StopwatchController` — sole mutation path for UI, shade actions, boot clear, wipe.
- Formatter — floor to centiseconds; `MM:SS.cc` under 1 h; hours included at ≥1 h.

### Data

- Room table `stopwatch_session`, fixed id `1`. Bump `AppDatabase` 28 → 29; `MIGRATION_28_29`; register entity/DAO and migration in `AppModule` (no phantom third registry).
- Laps: **TEXT** column (delimiter or `org.json`). Corrupt text → empty laps / safe Idle policy.
- DataStore `stopwatch_settings` with `keepScreenOn: Boolean = true`.
- Wipe-all: cancel notification / stop FGS, clear session, clear settings.

### Service / notification

- **Running:** `StopwatchSessionService` FGS; type **not** `dataSync` (prefer `specialUse` + Play property, documented at implement time); `startForeground` before slow work; notification id **223**, channel `stopwatch_session`, importance LOW, silent.
- **Paused:** stop FGS; post plain ongoing notification with same id/channel.
- **Idle:** stop FGS; cancel notification.
- Shade actions go through the singleton controller (receiver/`goAsync` as needed).

### UI / navigation

- `HomeDestination.Stopwatch` + `HomeTabBody.Stopwatch`.
- `HomeTabRoute` named `stopwatch` slot **before** `alarmList`.
- Digits tick on animation frame (or ≤16–20 ms) only while tab visible and Running.
- `StopwatchSettingsScreen` via `stopwatch_settings`; settings search full wiring including `SettingsScreen`.
- Strings in `values`, `values-iw`, `values-he`. Glossary: Stopwatch = סטופר.

## Deliberate divergences from Xtreme

| Xtreme | LemurLoop V1 |
|---|---|
| Share results | Deferred |
| Volume buttons | Deferred |
| Sticky/FGS while running (FAQ) | FGS while Running; plain ongoing while Paused |
| Reboot unspecified | Clear to Idle on reboot |
| Implied always-present shade | Soft restore after process kill; degraded if notifications denied |

## Out of scope

Share; volume-button control; stopwatch voice callouts; Cloud TTS; multiple stopwatches; Sleep tab; NLP; buddy SMS / briefing / math / smile; storing stopwatch as alarm/timer; online radio; Hard sticky self-revive without opening the app.

## Testing

**JVM**

- Transitions + force-clear; `elapsedAt`; invalid run-start; formatter boundaries; lap at 200.
- Intent contract for opening Stopwatch tab.
- Home tabs destination/body; settings search route.
- Notification id ≠ {2, 111, 220, 221, 222}.

**Manual device QA**

- Running FGS shade → Pause drops FGS but keeps plain ongoing → Resume restores FGS.
- Kill while Running → reopen restores time and shade (Soft).
- Reboot → Idle; TIME_SET does not clear; keep-screen-on toggle works; notifications denied → in-app still works; Hebrew digits LTR.

## Post-delivery

- Minimum smoke: Task checklist above.
- Hardening: share, volume keys, Hard process-death revive, Play `specialUse` polish.
- Backlog: share, volume control, voice callouts.
