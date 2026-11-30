---
name: Stopwatch feature
overview: Implement an Xtreme-style single stopwatch (play/pause/reset/laps, sticky Running/Paused notification, keep-screen-on) as a new domain package wired into the existing Stopwatch home tab, per the locked design spec.
todos:
  - id: domain-transitions
    content: TDD StopwatchTransitions + session/lap model
    status: pending
  - id: persistence-wipe
    content: Room v29 session, DataStore settings, wipe + boot reconcile
    status: pending
  - id: session-fgs
    content: StopwatchSessionService sticky notification + controller
    status: pending
  - id: ui-nav
    content: HomeDestination.Stopwatch, screens, settings search, strings
    status: pending
  - id: boot-docs-verify
    content: Boot clear, ARCHITECTURE note, unit tests + device smoke
    status: pending
isProject: false
---

# Stopwatch Feature Implementation Plan

**Slug:** Composer (Cursor agent router)  
**Spec:** [docs/superpowers/specs/2026-11-30-stopwatch-design.md](docs/superpowers/specs/2026-11-30-stopwatch-design.md)

> **For agentic workers:** Prefer `superpowers:subagent-driven-development` or `superpowers:executing-plans`. Work on `feature/stopwatch` (never `main`). TDD for domain transitions before UI.

**Goal:** Replace the Stopwatch tab’s “not ready” shell with one Xtreme-shaped elapsed stopwatch: play/pause/resume/reset/laps, sticky shade while Running or Paused, keep-screen-on, persist across process death, clear on reboot.

**Architecture:** New `domain/stopwatch` + Room single-row session + DataStore settings + `StopwatchSessionService` (FGS `dataSync`). UI ViewModel depends on domain only. Do not extend `CountdownTimer`.

**Tech stack:** Kotlin, Jetpack Compose, Hilt, Room (v29), DataStore, Foreground Service, Navigation Compose.

## Global constraints

- Product locks in the spec are binding (V1 scope, divergences, out-of-scope).
- Branch: `feature/stopwatch` from `origin/main` (worktree if primary checkout is busy).
- Strings in `values` / `values-iw` / `values-he`; digits LTR in Hebrew.
- Named `HomeTabRoute` slots only — never a trailing lambda for stopwatch.
- Notification id/channel must not collide with alarm `111`, timer ring/finished/voice-cue, or sleep.
- FGS type: `dataSync` (permission already in manifest).
- Room: bump 28→29, migration, register in **all three** places.
- CI bar: `./gradlew :app:testDebugUnitTest`.

## Persona review (folded in)

- **Maintainer:** Separate package; migration checklist; wipe path next to `TimerDataWiper`; ARCHITECTURE.md / AGENTS.md one-liner when done.
- **Product/UX:** Xtreme control map; sticky while paused; no share/volume in V1.
- **Reliability:** `elapsedRealtime` + boot clear; FGS owns sticky notification.
- **QA:** Pure JVM transition/`elapsedAt`/boot tests before UI; device smoke listed in Post-delivery.

## File map

| Area | Create / modify |
|---|---|
| Domain | Create `domain/stopwatch/*` (session, lap, phase, transitions, controller, ports, settings model) |
| Repo interfaces | Create `domain/repository/StopwatchRepository.kt`, `StopwatchSettingsRepository.kt` |
| Data | Create entity/DAO/impl + DataStore; modify `AppDatabase.kt` (v29 + migration); wipe wiring in `AppModule` / data wipe |
| Service | Create `service/StopwatchSessionService.kt`; manifest service entry `foregroundServiceType="dataSync"` |
| Boot | Modify `BootReceiver.kt` to clear stopwatch on `BOOT_COMPLETED` |
| UI | Create `ui/screen/stopwatch/StopwatchScreen.kt`, `StopwatchSettingsScreen.kt`; `ui/viewmodel/StopwatchViewModel.kt`, `StopwatchSettingsViewModel.kt` |
| Nav | Modify `HomeTab.kt`, `Screen.kt`, `LemurLoopNavGraph.kt` (`HomeTabRoute` + stopwatch composable + settings route) |
| Settings search | Modify `SettingsSearch.kt`, labels, `SettingsSubScreenRoutesTest` |
| Strings / glossary / RTL checklist | `strings.xml` ×3; glossary/RTL if new terms |
| Tests | `StopwatchTransitionsTest`, boot/reconcile test, update `HomeTabsTest` |
| Docs | Spec already written; on ship: ARCHITECTURE.md Timers/Stopwatch note, OPEN-THREADS if needed |

## Implementation tasks

### Task 1: Domain model + transitions (TDD)

- Red: `StopwatchTransitionsTest` — play from Idle; pause/resume; lap while Running; refuse lap Idle/Paused; reset clears; lap at 200 refused; `elapsedAt` across segments.
- Green: `StopwatchPhase`, `StopwatchLap`, `StopwatchSession`, `StopwatchTransitions`, limits (`MAX_LAPS = 200`).
- Commit on feature branch when asked / at task gate.

### Task 2: Persistence + settings + wipe

- Room `stopwatch_session` + DAO + `StopwatchRepositoryImpl`.
- `MIGRATION_28_29`, version 29, register ×3.
- DataStore `stopwatch_settings` (`keepScreenOn` default true).
- Boot/reconcile helper: boot-count mismatch or explicit clear → Idle.
- Extend app wipe to clear stopwatch session + settings and stop the session service port.
- Unit-test repository/reconcile where JVM-friendly (fakes).

### Task 3: Session FGS + notification

- `StopwatchSessionService` + port implementation used by controller.
- Channel `stopwatch_session`; ongoing notification; phase-gated actions; content intent → Stopwatch tab.
- Controller starts service on Running/Paused, stops on Idle.
- Manifest service registration with `dataSync`.

### Task 4: Wire home tab + screens

- `HomeDestination.Stopwatch` / `HomeTabBody.Stopwatch`; update `HomeTabsTest`.
- Named `stopwatch` slot on `HomeTabRoute`; wire `StopwatchScreen` in nav graph; `stopwatch_settings` route.
- `StopwatchViewModel`: single `UiState` (preferred) — phase, display millis, laps, keepScreenOn; tick ~100ms while Running (or 250ms if matching timer).
- Settings screen: Keep screen on only.
- Settings search registry + sub-screen route test.
- Localization ×3.

### Task 5: Boot clear + docs + verify

- `BootReceiver`: on `BOOT_COMPLETED`, clear stopwatch to Idle / stop service.
- Process-start reconcile if boot count mismatches.
- Update [docs/agents/ARCHITECTURE.md](docs/agents/ARCHITECTURE.md) with a short Stopwatch subsection pointing at the spec.
- Run `./gradlew :app:testDebugUnitTest`.
- Manual smoke checklist from the spec (device).

## Post-delivery

- **Minimum smoke:** start → leave app → shade Pause → open → Lap → Pause → Reset; kill while Running → restore; reboot → Idle; keep-screen-on; Hebrew digits LTR.
- **Hardening later:** share, volume keys, Play FGS policy if `dataSync` is challenged.
- **Backlog:** share, volume control, voice callouts.

## Review integration

| Round | Source | Verdict | Plan change |
|---|---|---|---|
| Brainstorm 2026-11-30 | Founder | Locked Approach 1 + scope B + persist A + notif B | Spec + this plan |

## Out of scope (do not implement)

Share, volume-button control, voice callouts, multi-stopwatch, Sleep tab, timer/alarm coupling.
