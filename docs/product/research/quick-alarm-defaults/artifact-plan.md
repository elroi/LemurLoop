---
name: Quick Alarm Defaults
overview: "Phased Quick Alarm defaults: thin alarm-pipeline fixes, then sheet UX + store (PR1), then separate ring profile UI (PR2). Gates G1–G7 locked to Stage 2 meta defaults."
todos:
  - id: pr0-pipeline
    content: "PR0 fix: AlarmDetail vibration load; optional TTS persona pass (shared)"
    status: pending
  - id: pr1-domain-duration
    content: "PR1 TDD: QuickAlarmSettings sheet fields + QuickAlarmDuration seed/backspace"
    status: pending
  - id: pr1-repo-create
    content: "PR1: DataStore/repo/Hilt/wipe + create path + factory retarget (ring literals)"
    status: pending
  - id: pr1-sheet-settings
    content: "PR1: sheet seed/presets/gear + settings screen (sheet fields only) + search/i18n"
    status: pending
  - id: pr2-ring-ui
    content: "PR2: ring controls on QuickAlarmSettingsScreen (AlarmDetail contract)"
    status: pending
  - id: verify-suite
    content: "Full ./gradlew :app:testDebugUnitTest per PR; Hebrew parity"
    status: pending
isProject: false
---

# Quick Alarm defaults settings

**Slug:** grok-4.7

## Locked decisions (founder — meta defaults 2026-12-08)

| Gate | Lock |
|------|------|
| G1 Fully separate | **Creation-row separate** + disposition table. Briefing weather/calendar/fact, persona **prompts**, and user name stay **global**. |
| G2 Quick persona UI | **No** separate persona picker in v1. Store `aiPersona = "COACH"` (flow default); no Quick UI to change it. |
| G3 Upgrade | **Factory fresh** Quick ring/sheet defaults (no one-time seed from Default Alarm Behavior). |
| G4 PRs | **PR0** thin shared fixes → **PR1** sheet UX + store → **PR2** ring profile UI. |
| G5 Seeded pad | **Clear-to-Empty** on backspace from seed/preset; fix invalid minutes / digitCount invariants. |
| G6 Gear | **Yes** — gear on `QuickAlarmBottomSheet` → `Screen.QuickAlarmSettings`. |
| G7 briefingUserName | **Omit** from Quick settings; factory sets `userName = null`. |

Also locked from brainstorming: dedicated DataStore (not `SettingsManager`); Settings **Help & System** section + search; buddy/voice challenge hard-off; default duration `0` = empty pad; three presets default 30/120/480; `mathProblemCount = 3`; `defaultLabel = ""`.

## Field disposition

**Owned by `QuickAlarmSettings` (create path reads only this store):**
- Sheet: `defaultLabel`, `defaultDurationMinutes`, `preset0/1/2Minutes`
- Ring on Alarm row: sound on/URI, vibrate + pattern + crescendo gap, gentle wake / crescendo, snooze + evasive, math + smile (+ CAMERA when smile on), `isBriefingEnabled` / `isTtsEnabled` / `briefingTimeoutSeconds`, smart wakeup trio, `isSmoothFadeOut`, `aiPersona` (fixed `"COACH"` in v1, no picker)

**Global by design (never Quick toggles):**
- `briefingIncludeWeather/Calendar/Fact`, persona prompt strings, `briefingUserName` / greeting name

**Dropped / hard-off:** buddy*, `isVoiceChallengeEnabled`, `aiPersonaSurprise` boolean

## Architecture

```mermaid
flowchart LR
  Gear[Sheet gear / Help / search] --> Screen[QuickAlarmSettingsScreen]
  Screen --> VM[QuickAlarmSettingsViewModel]
  VM --> Repo[QuickAlarmSettingsRepository]
  Repo --> DS[quick_alarm_settings DataStore]
  Sheet[QuickAlarmBottomSheet] --> AlarmVM[AlarmViewModel]
  AlarmVM --> Repo
  AlarmVM --> Factory[QuickAlarmFactory]
```

- Repository: `suspend fun update(transform: (QuickAlarmSettings) -> QuickAlarmSettings)` inside one `dataStore.edit`.
- Presets: three `intPreferencesKey`s (not a string set).
- Sheet: load settings before show (suspend `get()` or nullable `StateFlow` + wait); never seed from `stateIn` initial into unkeyed `remember`.
- Text fields: local state; commit on focus loss / IME Done / debounce; trim label only at commit / create.
- Nav: `onNavigateToQuickAlarmSettings: () -> Unit` **without** `= {}`.
- Ring UI (PR2): model **AlarmDetail / wizard**, not incomplete Settings Wake-Up rows (`isBriefingEnabled`, smart wakeup, explicit `isSnoozeEnabled`, `RAPID_PULSE`, ringtone Silent disabled, smile+CAMERA).

## Phases

### PR0 — Shared alarm pipeline (`fix/quick-alarm-pipeline-hygiene`)

- [`AlarmDetailScreen.kt`](app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmDetailScreen.kt): load `vibrationPattern` + `vibrationCrescendoStartGapSeconds` from the alarm row (omit today → edit/save overwrites with general defaults).
- [`AlarmService.kt`](app/src/main/java/com/elroi/lemurloop/service/AlarmService.kt): pass `alarm.aiPersona` into on-device `ttsManager.speak` (stops null → general defaults). Cheap shared fix; still valuable with G2=No.
- Persona-keyed briefing cache: **defer** (G2=No; no separate Quick persona picker).
- Tests for the vibration load / TTS persona pass where practical.
- Stop for founder OK after device smoke on edit+save vibration and on-device briefing voice.

### PR1 — Sheet UX + store (`feature/quick-alarm-defaults-sheet`)

**TDD first**
1. `QuickAlarmDurationTest`: clear-to-Empty from seed/preset backspace; never `minutes > 59`; `digitCount = 0` when packed is 0; `480` / `30` scenarios from meta.
2. `QuickAlarmSettingsTest`: normalize clamps; `defaultLabel ""`; `mathProblemCount` default **3**; three preset keys; literal ring defaults from `alarmDefaultsFlow` fallbacks (not `AlarmDefaults()` ctor).
3. Retarget `QuickAlarmFactoryTest` to `QuickAlarmSettings`; `userName` null; full `Alarm` equality fixture with every ring field non-default.

**Then**
- Domain/repo/DataStore/Hilt/wipe (`AppDataRepositoryImpl` + `AppModule` dual construction).
- `createQuickAlarm` uses Quick repo only; label blank → UI `R.string.quick_alarm_default_label`.
- Sheet: seed duration, dynamic presets + localized format strings, gear → settings.
- `QuickAlarmSettingsScreen` **sheet section only** (label, default duration via digit-pad dialog, three presets); ring section stub or hidden until PR2.
- Search + Help & System row + `HomeTabsTest` + `SettingsSubScreenRoutesTest` (title **and** description unique).
- Strings EN / `values-iw` / `values-he`; delete obsolete fixed preset string resources when unused.
- Verify: `./gradlew :app:testDebugUnitTest` (includes Hebrew parity).
- Local UI preview / device smoke; founder OK before push.

### PR2 — Ring profile UI (`feature/quick-alarm-defaults-ring`)

- Full ring controls on `QuickAlarmSettingsScreen` per AlarmDetail contract (list in disposition “Owned”).
- No persona picker (G2); `aiPersona` stays stored `"COACH"` unless later product unlocks it.
- ARCHITECTURE.md note: new per-alarm options must consider Quick settings.
- Same full unit suite + device smoke (change snooze/sound → FAB Quick Alarm → confirm).

## Out of scope

- Buddy / voice challenge on Quick Alarm
- Copy-from-Default-Alarm-Behavior / upgrade seed
- Separate Quick persona picker or persona-keyed briefing cache (until G2 reopened)
- Shared Wake-Up composable extract
- Instrumented UI tests
- `briefingUserName` on Quick settings

## Post-delivery

- Minimum smoke: gear/Help → set label + preset + (PR2) snooze → FAB Quick Alarm → confirm.
- Hebrew RTL chip labels and sheet LTR digit pad.
- CI: full unit test job green.

## Review integration

- Stage 1: `docs/product/research/quick-alarm-defaults/*-s1-cursor-{claude,gemini}.md`
- Stage 2: `docs/product/research/quick-alarm-defaults/quick-alarm-defaults-s2-meta-cursor.md`
- Stage 3: founder accepted **meta defaults** (this file). Ready for Stage 4 phase one = **PR0** only, then stop.
