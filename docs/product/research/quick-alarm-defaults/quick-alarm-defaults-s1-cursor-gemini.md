---
agent: cursor-gemini
model: gemini-4-carbon-high
stage: 1
task_id: quick-alarm-defaults
date: 2026-12-08
baseline_commit: 41ef240c8d5fd5517d954d789d4b60cb4a62a183
independence: confirmed
inputs_consulted:
  - prompt-embedded: ARTIFACT PLAN (docs/product/research/quick-alarm-defaults/artifact-plan.md, not on baseline commit)
  - tmp/.multi-agent-convergence-protocol.md
  - AGENTS.md
  - CLAUDE.md
  - .cursor/rules/ui-compose.mdc
  - .cursor/rules/gradle-and-deps.mdc
  - .cursor/rules/testing.mdc
  - .cursor/rules/planning-and-tdd.mdc
  - .cursor/rules/local-dev-and-google-cloud.mdc
  - .cursor/skills/lemurloop-architecture/SKILL.md
  - .cursor/skills/lemurloop-ui-and-settings/SKILL.md
  - docs/agents/ARCHITECTURE.md
  - docs/agents/OPEN-THREADS.md
  - docs/HEBREW-TRANSLATION-GLOSSARY.md
  - docs/RTL-LOCALIZATION.md
  - known_bugs.md
  - app/src/main/java/com/elroi/lemurloop/domain/alarm/QuickAlarmFactory.kt
  - app/src/main/java/com/elroi/lemurloop/domain/alarm/QuickAlarmDuration.kt
  - app/src/main/java/com/elroi/lemurloop/domain/model/Alarm.kt
  - app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsManager.kt
  - app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsSearch.kt
  - app/src/main/java/com/elroi/lemurloop/domain/manager/TextToSpeechManager.kt
  - app/src/main/java/com/elroi/lemurloop/domain/generator/BriefingGenerator.kt
  - app/src/main/java/com/elroi/lemurloop/domain/generator/BriefingScriptBuilder.kt
  - app/src/main/java/com/elroi/lemurloop/domain/worker/BriefingWorker.kt
  - app/src/main/java/com/elroi/lemurloop/domain/buddy/AlarmBuddyLifecycleNotifier.kt
  - app/src/main/java/com/elroi/lemurloop/domain/dismissal/MathProblemGenerator.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerSettings.kt
  - app/src/main/java/com/elroi/lemurloop/domain/repository/TimerSettingsRepository.kt
  - app/src/main/java/com/elroi/lemurloop/domain/stopwatch/StopwatchSettings.kt
  - app/src/main/java/com/elroi/lemurloop/domain/repository/StopwatchSettingsRepository.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/TimerSettingsDataStore.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/TimerSettingsRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchSettingsDataStore.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchSettingsRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/AppDataRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/TimerDataWiper.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/StopwatchDataWiper.kt
  - app/src/main/java/com/elroi/lemurloop/data/scheduler/AndroidAlarmScheduler.kt
  - app/src/main/java/com/elroi/lemurloop/receiver/AlarmReceiver.kt
  - app/src/main/java/com/elroi/lemurloop/service/AlarmService.kt
  - app/src/main/java/com/elroi/lemurloop/di/AppModule.kt
  - app/src/main/java/com/elroi/lemurloop/ui/MainScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/Screen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/HomeTab.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/QuickAlarmBottomSheet.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmListScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmsAddSpeedDial.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmDetailScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmCreationWizard.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsSearchLabels.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/settings/HelpScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerKeypadScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerSettingsScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchDetailScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchSettingsScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/components/VibrationUIComponents.kt
  - app/src/main/java/com/elroi/lemurloop/ui/activity/AlarmActivity.kt
  - app/src/main/java/com/elroi/lemurloop/ui/activity/WakeupCheckActivity.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/AlarmViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/SettingsViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/TimerSettingsViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/StopwatchSettingsViewModel.kt
  - app/src/main/res/values/strings.xml
  - app/src/main/res/values-iw/strings.xml
  - app/src/main/res/values-he/strings.xml
  - app/src/test/java/com/elroi/lemurloop/domain/alarm/QuickAlarmFactoryTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/alarm/QuickAlarmDurationTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/manager/AlarmDefaultsTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/manager/SettingsSearchTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/screen/settings/SettingsSubScreenRoutesTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/navigation/HomeTabsTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/screen/timer/TimerKeypadPlainDigitsTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/viewmodel/TimerSettingsViewModelTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/viewmodel/SettingsCompactionTest.kt
  - app/src/test/java/com/elroi/lemurloop/data/repository/TimerSettingsRepositoryImplTest.kt
  - app/src/test/java/com/elroi/lemurloop/data/repository/TimerDataWiperTest.kt
  - app/src/test/java/com/elroi/lemurloop/data/repository/StopwatchDataWiperTest.kt
  - app/src/test/java/com/elroi/lemurloop/HebrewResourceParityTest.kt
---

# Stage 1 Plan Review: Quick Alarm Defaults Settings

## Recommendation

**Adopt with amendments.** The overall architecture — mirroring Timer and Stopwatch with a dedicated Preferences DataStore (`quick_alarm_settings`), domain repository interface, Hilt bindings, wipe hook, and a Settings sub-screen — is sound and aligns cleanly with the codebase. However, **do not execute `artifact-plan.md` as written**: verifying its claims against commit `41ef240c8d5fd5517d954d789d4b60cb4a62a183` uncovered **nine concrete defects and silent-failure paths**, including four places where Quick Alarms still leak or get overwritten by general `AlarmDefaults` at ring/edit time, a keypad Backspace arithmetic bug in `QuickAlarmDuration` that renders `"00h 80m"` once `defaultDurationMinutes` pre-fills, an async DataStore race that silently skips `defaultDurationMinutes` on first sheet open, and missing ring controls on `SettingsScreen` that leave four `QuickAlarmFactory` fields uneditable. Fold the concrete replacement rules below into the plan before writing production code.

---

## Reasoning and Verified Findings

The founder's product locks are internally consistent:
- **Scope C** (sheet User Experience (UX) defaults plus a separate Quick Alarm ring profile),
- **Ring relation A** (fully separate ring profile where Quick Alarms ignore general `AlarmDefaults`),
- **Sheet UX C** (default duration, three editable presets, and default label),
- **Placement A** (dedicated Settings sub-screen following the Timer/Stopwatch pattern, reachable from the Help & System section and Settings search),
- **Storage approach 1** (dedicated DataStore, repository, and User Interface (UI) screen rather than piling keys onto `SettingsManager`),
- Buddy Short Message Service (SMS) accountability and spoken voice challenge hard-off, `0` = empty pad / `1..1439` pre-filled duration, and fresh-install ring behavior matching today's unset `AlarmDefaults`.

The problems are in **whether the artifact plan's mechanism actually delivers those locks** against the live code. Findings are ordered by severity and uniqueness.

---

### Finding 1 (High — Ring relation A violation): On-device Text-to-Speech (TTS) ignores `Alarm.aiPersona` and speaks Quick Alarms using general `AlarmDefaults.aiPersona`

- **Codebase fact `[verified]`:** [`QuickAlarmFactory.kt`](../../../../app/src/main/java/com/elroi/lemurloop/domain/alarm/QuickAlarmFactory.kt) (line 21) copies `aiPersona = defaults.aiPersona` onto `Alarm.aiPersona`. When the alarm fires, [`AlarmService.kt`](../../../../app/src/main/java/com/elroi/lemurloop/service/AlarmService.kt) reads `repository.getAlarmById(it)?.aiPersona` **only** inside `precomputedCloudAudio` for Google Cloud TTS (`AlarmService.kt` lines 340–343). When Cloud TTS is disabled — which is the default on fresh installs (`IS_CLOUD_TTS_ENABLED` defaults to `false` in [`SettingsManager.kt`](../../../../app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsManager.kt) line 311) — or when Cloud TTS synthesis/playback fails (`AlarmService.kt` line 526), or when resuming a paused briefing (`ACTION_RESUME_TTS`, `AlarmService.kt` line 153), `AlarmService` calls `ttsManager.speak(...)` with `personaId = null` (`AlarmService.kt` lines 153, 526, 530). Inside [`TextToSpeechManager.kt`](../../../../app/src/main/java/com/elroi/lemurloop/domain/manager/TextToSpeechManager.kt) (lines 244–250), `applyPersonaVoiceConfig(null)` falls back to `settingsManager.alarmDefaultsFlow.first().aiPersona`.
- **Concrete failure:** User sets general Settings Companion Personality to `ZEN` (`pitch = 1.0f`, `speechRate = 0.7f`, female voice) and Quick Alarm persona to `HYPEMAN` (`pitch = 1.25f`, `speechRate = 1.4f`) without Cloud TTS enabled -> Quick Alarm fires and is dismissed -> briefing text is generated as `HYPEMAN`, **but `AlarmService` speaks it with `ZEN` voice, pitch, and rate from general `AlarmDefaults`**.
- **Replacement rule:** Add [`AlarmService.kt`](../../../../app/src/main/java/com/elroi/lemurloop/service/AlarmService.kt) to **Modify**. Stash `currentAiPersona: String?` from `repository.getAlarmById(alarmId)?.aiPersona` when the alarm starts, and pass `personaId = currentAiPersona` into `ttsManager.speak(filteredBriefing, currentAiPersona)` at lines 526 and 530 and `ttsManager.speak(text, currentAiPersona)` at line 153. Lock with a unit test verifying `TtsEngine.speak` receives the alarm's `aiPersona` override rather than `null`.

---

### Finding 2 (High — Sheet UX defect): `QuickAlarmDuration.withPresetTotalMinutes` + `backspace()` produces invalid `"00h 80m"` displays and phantom `digitCount` lockouts once `defaultDurationMinutes` pre-fills

- **Codebase fact `[verified]`:** [`QuickAlarmDuration.kt`](../../../../app/src/main/java/com/elroi/lemurloop/domain/alarm/QuickAlarmDuration.kt) (lines 38–49) implements `withPresetTotalMinutes(total)` by setting `digitCount = 4` whenever `total > 0` ("so further digits refuse until backspace"). However, `backspace()` (`QuickAlarmDuration.kt` lines 29–36) computes `nextPacked = (hours * 100 + minutes) / 10`, `nextHours = nextPacked / 100`, `nextMinutes = nextPacked % 100`, and `digitCount - 1` **without checking `isValid(nextHours, nextMinutes)` and without resetting `digitCount` to `0` when `nextPacked == 0`**. Moreover, [`QuickAlarmBottomSheet.kt`](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/QuickAlarmBottomSheet.kt) (lines 173–189) has **no Clear button** (only `[Spacer, "0", Backspace]`), and the artifact plan omits `QuickAlarmDuration.kt` and `QuickAlarmDurationTest.kt` from **Modify**.
- **Concrete failure A (Invalid minutes `60..99` on screen):** User sets `defaultDurationMinutes = 480` (`08h 00m`, an 8-hour sleep default and existing preset) or any value where `hours % 10 in 6..9` (`360..599` or `960..1199` minutes) -> opens Quick Alarm sheet (`08h 00m` pre-filled) -> taps Backspace once to enter a custom duration -> `currentPacked = 800`, `nextPacked = 80` -> `QuickAlarmDuration(hours = 0, minutes = 80, digitCount = 3)` -> hero text (`R.string.quick_alarm_duration_hhmm` at `QuickAlarmBottomSheet.kt` lines 88–92) displays **`"00h 80m"`** with `canConfirm = true` (`totalMinutes = 80`).
- **Concrete failure B (Silent digit rejection on `"00h 00m"`):** User sets `defaultDurationMinutes = 30` (`00h 30m`) -> opens Quick Alarm sheet (`hours = 0, minutes = 30, digitCount = 4`) -> taps Backspace twice -> hero displays `"00h 00m"`, **but `digitCount` is `2`, not `0`**. User then types `1`, `3`, `0` (`1h 30m`) -> `1` sets `digitCount = 3`, `3` sets `digitCount = 4` (`00h 13m`), and `0` hits `if (digitCount >= 4) return this` (`QuickAlarmDuration.kt` line 20) and is **silently ignored**.
- **Why this feature triggers it constantly:** Today the sheet always opens at `Empty` (`digitCount = 0`). Once `defaultDurationMinutes` (`1..1439`) pre-fills on every sheet open, **every one-off custom entry begins by clearing or editing a seeded duration via Backspace**.
- **Replacement rule:** Add [`QuickAlarmDuration.kt`](../../../../app/src/main/java/com/elroi/lemurloop/domain/alarm/QuickAlarmDuration.kt) and [`QuickAlarmDurationTest.kt`](../../../../app/src/test/java/com/elroi/lemurloop/domain/alarm/QuickAlarmDurationTest.kt) to **Modify**. Either:
  1. Track `fromPresetOrSeed: Boolean = false` on `QuickAlarmDuration` so Backspace on a seeded/preset value clears straight to `Empty` (and/or add a Clear/Reset affordance or long-press Backspace), **and**
  2. Fix `backspace()` invariants unconditionally: if `nextPacked == 0`, return `Empty` (`digitCount = 0`); if `nextMinutes > 59` (which occurs whenever `hours % 10 in 6..9` shifts into the tens-of-minutes place), either clear to `Empty` or shift digits from the actual `HHMM` representation cleanly, so `QuickAlarmDuration` can never construct a state where `!isValid(hours, minutes)`. Lock `withPresetTotalMinutes(480).backspace()` and `withPresetTotalMinutes(30).backspace().backspace().appendDigit(1).appendDigit(3).appendDigit(0)` in `QuickAlarmDurationTest`.

---

### Finding 3 (High — Silent skip race): Async DataStore initial emission will silently skip `defaultDurationMinutes` on first sheet open

- **Codebase fact `[verified]`:** [`AlarmViewModel.kt`](../../../../app/src/main/java/com/elroi/lemurloop/ui/viewmodel/AlarmViewModel.kt) (lines 35–56) converts DataStore `Flow`s into `StateFlow`s via `.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), <default>)`. [`QuickAlarmBottomSheet.kt`](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/QuickAlarmBottomSheet.kt) (line 47) initializes `var duration by remember { mutableStateOf(QuickAlarmDuration.Empty) }`.
- **Concrete failure:** User configures `defaultDurationMinutes = 45` -> navigates to `AlarmListScreen` and taps Floating Action Button (FAB) -> Quick Alarm. On frame 1, before `quick_alarm_settings` DataStore completes its disk read, `quickAlarmSettings.value` is the initial `stateIn` fallback `QuickAlarmSettings(defaultDurationMinutes = 0)`. Unkeyed `remember` captures `00h 00m`; ~20 ms later DataStore emits `45`, which `remember` ignores, leaving the pad empty despite the user's setting (a silent skip that passes unit tests). Conversely, keying `remember(settings)` resets digits mid-entry if DataStore emits while the sheet is open.
- **Replacement rule:** Expose `quickAlarmSettings: StateFlow<QuickAlarmSettings?>` with initial value `null` (same pattern as `isOnboardingComplete` in [`MainScreen.kt`](../../../../app/src/main/java/com/elroi/lemurloop/ui/MainScreen.kt) lines 38–57, collected with `SharingStarted.Eagerly` in `AlarmViewModel`), and in `QuickAlarmBottomSheet` seed `duration` **exactly once** when the first non-null `QuickAlarmSettings` arrives (`LaunchedEffect(settings != null)` guarded by `var seeded by remember { mutableStateOf(false) }`, or render the sheet body only once `settings != null`). In `AlarmViewModel.createQuickAlarm`, always call `quickAlarmSettingsRepository.get()` (suspending) rather than reading a potentially unloaded `StateFlow.value`.

---

### Finding 4 (High — Dead field + Ring relation A leak): `QuickAlarmFactory` maps `briefingUserName -> Alarm.userName`, which has zero effect on Quick Alarms while `BriefingGenerator` reads general `AlarmDefaults.briefingUserName`

- **Codebase fact `[verified]`:** The plan locks *"Ring fields: only what `QuickAlarmFactory` maps today. Buddy/voice challenge stay hard-off."* [`QuickAlarmFactory.kt`](../../../../app/src/main/java/com/elroi/lemurloop/domain/alarm/QuickAlarmFactory.kt) (line 22) maps `userName = defaults.briefingUserName.trim().ifBlank { null }`. Searching every `.userName` and `briefingUserName` reference across `app/src` `[verified]` shows `Alarm.userName` is consumed **exclusively** by Buddy accountability SMS (`AlarmService.kt` line 320 -> `AccountabilityManager.kt` line 135) and `AlarmDetailScreen`'s `buddyUserName` (`AlarmDetailScreen.kt` line 285). Because Buddy SMS is hard-off (`buddyPhoneNumber = null`), `Alarm.userName` is dead data on Quick Alarms. Meanwhile, [`BriefingGenerator.kt`](../../../../app/src/main/java/com/elroi/lemurloop/domain/generator/BriefingGenerator.kt) (lines 90, 214) reads `val settings = settingsManager.alarmDefaultsFlow.first()` and passes `settings.briefingUserName` to `buildEnhancementPrompt(...)`, never reading `alarm.userName` (and [`WakeupCheckActivity.kt`](../../../../app/src/main/java/com/elroi/lemurloop/ui/activity/WakeupCheckActivity.kt) line 105 only runs when `voiceEnabled == true`, which is also hard-off).
- **Concrete failure:** Implementer follows the plan literally, adds `briefingUserName` to `QuickAlarmSettings` and `QuickAlarmSettingsScreen` -> user enters `"Captain"` on Quick Alarm settings while general Settings has `"Elroi"` -> Quick Alarm Cloud Artificial Intelligence (AI) briefing still greets `"Elroi"` from general `AlarmDefaults` and completely ignores `"Captain"`.
- **Replacement rule:** Resolve explicitly (see Open Question 1):
  - **Preferred (Option A — keep user name global):** Omit `briefingUserName` from `QuickAlarmSettings` and `QuickAlarmSettingsScreen`, set `userName = null` in `QuickAlarmFactory.create`, and document that global Aura Report content (`briefingIncludeWeather`, `briefingIncludeCalendar`, `briefingIncludeFact`, `briefingUserName`, and custom persona prompts in `BriefingGenerator.kt` lines 90–215) stays global while Quick Alarm owns `isBriefingEnabled`, `isTtsEnabled`, `briefingTimeoutSeconds`, and `aiPersona`.
  - **Alternative (Option B — per-profile greeting name):** Keep `briefingUserName` in `QuickAlarmSettings` **and** add [`BriefingGenerator.kt`](../../../../app/src/main/java/com/elroi/lemurloop/domain/generator/BriefingGenerator.kt) (lines 197, 214) to **Modify** so `generateFullBriefing(alarmId)` loads `val alarm = alarmId?.let { alarmRepository.getAlarmById(it) }` and uses `alarm?.userName ?: settings.briefingUserName`.

---

### Finding 5 (High — Control-set mismatch & runtime traps): `SettingsScreen` is missing four `QuickAlarmFactory` ring controls and carries `aiPersonaSurprise`, `"PULSE"`, `CAMERA` permission, and ringtone-picker bugs

- **Codebase fact `[verified]`:** The plan's **Out of scope** says *"duplicate ring controls on the new screen for v1"* ("Wake-Up Engine controls"), while **Locked decisions** says *"Ring fields: only what `QuickAlarmFactory` maps today."* Auditing [`SettingsScreen.kt`](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsScreen.kt) against [`QuickAlarmFactory.kt`](../../../../app/src/main/java/com/elroi/lemurloop/domain/alarm/QuickAlarmFactory.kt) (lines 20–44) and [`AlarmDetailScreen.kt`](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmDetailScreen.kt) reveals seven concrete discrepancies:
  1. **`isBriefingEnabled` is absent from `SettingsScreen.kt` `[verified]`:** Zero occurrences in `SettingsScreen.kt`; the switch exists only in `AlarmDetailScreen.kt` (line 1064) and `AlarmCreationWizard.kt` (line 602). Duplicating `SettingsScreen` gives users **no toggle to turn off morning briefings on Quick Alarms** (essential for short daytime naps or cooking alarms).
  2. **Smart Wakeup (`isSmartWakeupEnabled`, `wakeupCheckDelayMinutes`, `wakeupCheckTimeoutSeconds`) is absent from `SettingsScreen.kt` `[verified]`:** Zero occurrences in `SettingsScreen.kt`; controls exist only in `AlarmDetailScreen.kt` (lines 1003–1048) and `AlarmCreationWizard.kt` (lines 1625–1660).
  3. **Incompatible snooze-disable models `[verified]`:** `SettingsScreen.kt` (lines 778–794) uses `snoozeDurationMinutes == 0` (`valueRange = 0f..60f`) with no `isSnoozeEnabled` switch (and leaves `isEvasiveSnooze` visible when duration is `0` at line 816), whereas `AlarmDetailScreen.kt` (lines 752–779) uses an `isSnoozeEnabled` `Switch` plus `valueRange = 1f..60f`.
  4. **`aiPersonaSurprise` dead-boolean trap in `SettingsScreen.kt` `[verified]`:** `SettingsScreen.kt` (lines 443, 467) toggles `aiPersonaSurprise = true` without setting `aiPersona = "SURPRISE"`, which `QuickAlarmFactory.kt` (line 21, `aiPersona = defaults.aiPersona`) ignores (`QuickAlarmFactoryTest.kt` lines 36–37, 64 even codified this). `AlarmDetailScreen.kt` (line 1098) stores `"SURPRISE"` directly in `aiPersona`.
  5. **`"PULSE"` vs `"RAPID_PULSE"` vibration constant mismatch `[verified]`:** [`Alarm.kt`](../../../../app/src/main/java/com/elroi/lemurloop/domain/model/Alarm.kt) (line 50 comment) and [`QuickAlarmFactoryTest.kt`](../../../../app/src/test/java/com/elroi/lemurloop/domain/alarm/QuickAlarmFactoryTest.kt) (line 46) write `"PULSE"`, whereas `VibrationPatternGallery` ([`VibrationUIComponents.kt`](../../../../app/src/main/java/com/elroi/lemurloop/ui/components/VibrationUIComponents.kt) line 140) and `AlarmService.startVibration` (`AlarmService.kt` line 837) check `"RAPID_PULSE"`, `"HEARTBEAT"`, `"STACCATO"`, falling back to `"BASIC"` on `"PULSE"` (`TimerSettings.kt` line 11 explicitly notes: `"PULSE is not a real pattern and is never stored"`).
  6. **`smileToDismiss` over lockscreen without `CAMERA` permission dismisses with zero challenge `[verified]`:** `SettingsScreen.kt` (line 890) neither requests `Manifest.permission.CAMERA` (unlike [`AlarmCreationWizard.kt`](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmCreationWizard.kt) lines 1384–1392) nor enforces `mathDifficulty >= 1` when `smileFallbackMethod == "MATH"` (unlike `AlarmDetailScreen.kt` lines 950–954). Because Quick Alarms bypass `AlarmCreationWizard`, enabling `smileToDismiss` on `QuickAlarmSettingsScreen` without requesting `CAMERA` leaves `cameraPermissionGranted == false` when `AlarmActivity` launches over a locked screen (`AlarmActivity.kt` lines 160–163), and with `mathDifficulty == 0`, `onDismissPressed` (`AlarmActivity.kt` lines 285–291) skips both challenges and dismisses immediately.
  7. **`RingtoneManager.ACTION_RINGTONE_PICKER` "Silent" returns `null` Uniform Resource Identifier (URI) -> plays loud default alarm `[verified]`:** `SettingsScreen.kt` (lines 688–693) omits `putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)`. Selecting "Silent" in the Android picker returns `uri = null`, which `AlarmService.playRingtone` (`AlarmService.kt` lines 737–745) maps to `RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)`.
- **Replacement rule:** Specify the exact `QuickAlarmSettingsScreen` control contract in the plan (modeling `AlarmDetailScreen` where `SettingsScreen` is incomplete):
  - Include `isBriefingEnabled` switch (gating `isTtsEnabled`, `briefingTimeoutSeconds` `10..120`, and `aiPersona` selector with values `"COACH"`, `"COMEDIAN"`, `"ZEN"`, `"HYPEMAN"`, `"SURPRISE"` — no `aiPersonaSurprise` boolean).
  - Include `isSmartWakeupEnabled` switch + `wakeupCheckDelayMinutes` (`1..10`) and `wakeupCheckTimeoutSeconds` (`10..120`).
  - Use explicit `isSnoozeEnabled` switch + `snoozeDurationMinutes` slider (`1..60`), gating both duration and `isEvasiveSnooze` (`evasiveSnoozesBeforeMoving` `0..5`).
  - Reuse public `VibrationPatternGallery` (`"BASIC"`, `"RAPID_PULSE"`, `"HEARTBEAT"`, `"STACCATO"`) and `MathDifficultyChips`; normalize `"PULSE" -> "RAPID_PULSE"` in `QuickAlarmSettings.normalized()` and update `QuickAlarmFactoryTest` to use `"RAPID_PULSE"`.
  - Request `Manifest.permission.CAMERA` when toggling `smileToDismiss` ON (mirroring `AlarmCreationWizard.kt` lines 1384–1392) and enforce `if (smileToDismiss && smileFallbackMethod == "MATH" && mathDifficulty == 0) mathDifficulty = 1` in `normalized()` / ViewModel.
  - Pass `putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)` on `RingtoneManager.ACTION_RINGTONE_PICKER`.

---

### Finding 6 (High — Immediate-persist UX & DataStore schema traps): Text clamping, preset `Set` ordering, `0..1439` picker ergonomics, and non-atomic ViewModel writes

- **Codebase fact `[verified]`:** Neither [`TimerSettingsScreen.kt`](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerSettingsScreen.kt) nor [`StopwatchSettingsScreen.kt`](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchSettingsScreen.kt) has any text fields or `0..1439` minute inputs; [`StopwatchDetailScreen.kt`](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/stopwatch/StopwatchDetailScreen.kt) (lines 193–221) uses a modal `RenameStopwatchDialog` with local `remember { mutableStateOf(initial) }`. Meanwhile, [`TimerSettingsViewModel.kt`](../../../../app/src/main/java/com/elroi/lemurloop/ui/viewmodel/TimerSettingsViewModel.kt) (lines 65–69) writes via `viewModelScope.launch { repository.update(change(repository.get())) }`, reading outside `dataStore.edit`.
- **Concrete failures:**
  1. **Immediate-persist text clamping/trimming:** Routing `OutlinedTextField.onValueChange` directly through `repository.update(settings.normalized())` clamps a momentarily empty preset input (`""` when backspacing `"30"` to type `"45"`) to `1`, producing `"145"` and jumping the Input Method Editor (IME) cursor; trimming `defaultLabel` inside `normalized()` strips trailing spaces on every keystroke (`"Power "` -> `"Power"`), preventing multi-word labels.
  2. **Unusable `0..1439` slider:** A `Slider(0f..1439f)` compresses 1,440 steps into ~320 dp (~4.5 minutes per dp), making exact values like `30m` or `45m` impossible to select reliably.
  3. **Preferences DataStore `Set<String>` scrambles/collapses presets:** Preferences DataStore has no `List<Int>` key. Using `stringSetPreferencesKey` (like `WEEKEND_DAYS` in `SettingsManager.kt` lines 240, 509, 548) destroys slot order and collapses duplicate values (`[30, 30, 480]` becomes a 2-element set, which `normalized()` "forces to 3 presets" by appending a fallback).
  4. **Lost updates on rapid slider drags / paired writes:** With up to eight sliders on `QuickAlarmSettingsScreen`, `repository.update(change(repository.get()))` launches concurrent coroutines that read stale snapshots outside `dataStore.edit`.
- **Replacement rule:**
  1. Persist presets in `QuickAlarmSettingsRepositoryImpl` as **three explicit `intPreferencesKey`s** (`preset_0_minutes`, `preset_1_minutes`, `preset_2_minutes`, defaulting to `30`, `120`, `480`).
  2. Do **not** `.trim()` `defaultLabel` inside `QuickAlarmSettings.normalized()` (hold local text state in `QuickAlarmSettingsScreen` or commit trimmed text on focus loss / IME Done, and `.trim()` when resolving the label in `AlarmViewModel.createQuickAlarm`).
  3. Edit `defaultDurationMinutes` (`0..1439`, with an explicit "Empty pad (`0`)" clear action) and each of the three `presetMinutes` (`1..1439`) via tappable rows that open a modal duration-picker dialog (reusing `QuickAlarmDigitPad` wrapped in `CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr)` for Right-to-Left (RTL) Hebrew safety, per [`docs/RTL-LOCALIZATION.md`](../../../../docs/RTL-LOCALIZATION.md) line 18).
  4. Put atomic `suspend fun update(transform: (QuickAlarmSettings) -> QuickAlarmSettings)` on `QuickAlarmSettingsRepository` executing `read -> transform -> normalized -> write` inside a single `dataStore.edit { ... }` transaction, and clamp **all** ring fields in `normalized()` (`snoozeDurationMinutes in 1..60`, `crescendoDurationMinutes in 0..20`, `mathDifficulty in 0..3`, `mathProblemCount in 1..10`, `evasiveSnoozesBeforeMoving in 0..5`, `wakeupCheckDelayMinutes in 1..10`, `wakeupCheckTimeoutSeconds in 10..120`, `briefingTimeoutSeconds in 10..120`, `vibrationCrescendoStartGapSeconds in 1..60`, `smileFallbackMethod in {"NONE", "MATH"}`, `aiPersona in {"COACH", "COMEDIAN", "ZEN", "HYPEMAN", "SURPRISE"}`, `vibrationPattern in {"BASIC", "RAPID_PULSE", "HEARTBEAT", "STACCATO"}`).

---

### Finding 7 (Medium-High — Fresh-install parity defects): `mathProblemCount` (`1` vs `3`) mismatch and `defaultLabel` Hebrew localization regression

- **Codebase fact `[verified]`:**
  1. `AlarmDefaults()` constructor declares `val mathProblemCount: Int = 1` (`SettingsManager.kt` line 178; asserted in [`AlarmDefaultsTest.kt`](../../../../app/src/test/java/com/elroi/lemurloop/domain/manager/AlarmDefaultsTest.kt) line 25), **whereas** `SettingsManager.alarmDefaultsFlow` on an empty DataStore returns `mathProblemCount = preferences[DEFAULT_MATH_PROBLEM_COUNT] ?: 3` (`SettingsManager.kt` line 493). Today `AlarmViewModel.createQuickAlarm` reads `settingsManager.alarmDefaultsFlow.first()` (`AlarmViewModel.kt` line 92), so fresh-install Quick Alarms get `mathProblemCount = 3`, not `1`. All other 24 fields in `QuickAlarmFactory` match between `AlarmDefaults()` and unset `alarmDefaultsFlow` `[verified]`.
  2. Today `AlarmListScreen.kt` (line 382) passes `stringResource(R.string.quick_alarm_default_label)` (`"Quick alarm"` in [`values/strings.xml`](../../../../app/src/main/res/values/strings.xml) line 866; `"שעון מהיר"` in [`values-iw/strings.xml`](../../../../app/src/main/res/values-iw/strings.xml) line 864 and [`values-he/strings.xml`](../../../../app/src/main/res/values-he/strings.xml) line 864).
- **Concrete failure:** (1) Copying `AlarmDefaults()` constructor defaults sets `QuickAlarmSettings.mathProblemCount = 1`, silently changing fresh-install behavior from `3` problems to `1` when math is enabled. (2) Initializing `QuickAlarmSettings(defaultLabel = "Quick alarm")` instead of `""` makes `defaultLabel.trim()` non-blank on fresh installs, bypassing the UI string-resource fallback and creating English `"Quick alarm"` alarms in Hebrew locale (`"שעון מהיר"`).
- **Replacement rule:** Lock `QuickAlarmSettings()` constructor defaults to `defaultLabel = ""` (blank = resolve `R.string.quick_alarm_default_label` in UI / fallback) and `mathProblemCount = 3` (matching unset `SettingsManager.alarmDefaultsFlow`). Add a test in `QuickAlarmFactoryTest` asserting that `QuickAlarmFactory.create(time, label, QuickAlarmSettings())` equals the `Alarm` produced from unset `alarmDefaultsFlow` values across every field (except `id`).

---

### Finding 8 (Medium-High — Cross-alarm state leaks): Unkeyed 2-hour global briefing cache in `BriefingGenerator` and missing vibration load in `AlarmDetailScreen`

- **Codebase fact `[verified]`:**
  1. [`BriefingGenerator.kt`](../../../../app/src/main/java/com/elroi/lemurloop/domain/generator/BriefingGenerator.kt) (lines 44–48, 75–83) caches a single global `LAST_BRIEFING_SCRIPT` for 2 hours without recording which `aiPersona` generated it. When a Quick Alarm is scheduled for `<= 30` minutes (including the default `30m` preset), [`AndroidAlarmScheduler.kt`](../../../../app/src/main/java/com/elroi/lemurloop/data/scheduler/AndroidAlarmScheduler.kt) (lines 98–119) immediately triggers `briefingGenerator.refreshBriefing(alarm.id)` and enqueues `BriefingWorker`, overwriting `LAST_BRIEFING_SCRIPT` with the Quick Alarm's persona. Conversely, for a `> 30` minute Quick Alarm, if a regular alarm or Settings preview refreshed the cache within 2 hours after `BriefingWorker` ran (or if `BriefingWorker` was deferred), `generateBriefing(currentAlarmId)` returns the other persona's cached script.
  2. Tapping a created Quick Alarm in `AlarmListScreen` (`AlarmListScreen.kt` line 240) opens `AlarmDetailScreen(alarm.id)`. In [`AlarmDetailScreen.kt`](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmDetailScreen.kt), `vibrationPattern` and `vibrationCrescendoStartGapSeconds` initialize from `defaultSettings` (general `AlarmDefaults`, lines 138–139), and the `if (!alarmId.isNullOrBlank())` load block (lines 279–321) **omits `vibrationPattern = it.vibrationPattern` and `vibrationCrescendoStartGapSeconds = it.vibrationCrescendoStartGapSeconds`**.
- **Concrete failure:** (1) Setting a 30-minute `COMEDIAN` Quick Alarm at 06:40 overwrites the cached `ZEN` briefing pre-generated for a 07:00 regular morning alarm. (2) Opening a created Quick Alarm in `AlarmDetailScreen` to rename it and tapping the Checkmark FAB (`AlarmDetailScreen.kt` lines 495–496) silently overwrites its Quick Alarm `vibrationPattern` and `vibrationCrescendoStartGapSeconds` with general `AlarmDefaults`.
- **Replacement rule:** (1) Store `LAST_BRIEFING_PERSONA` in `SettingsManager.saveBriefingCache` and invalidate `getCachedBriefing()` in `BriefingGenerator` when the requested persona differs from the cached persona. (2) Load `vibrationPattern = it.vibrationPattern` and `vibrationCrescendoStartGapSeconds = it.vibrationCrescendoStartGapSeconds` at `AlarmDetailScreen.kt` line 320 (and pass missing fields in the bottom Save `copy(...)` at lines 1205–1233).

---

### Finding 9 (Medium — Wiring, localization, and test-lock gaps): Omitted `SettingsScreen.kt` and `HomeTabsTest.kt`, silent `= {}` nav callback, unguarded `descriptionRes`, preset localization, and narrow TDD verify command

- **Codebase fact `[verified]`:**
  1. **Missing `SettingsScreen.kt` in `Modify` and `"Help"` ambiguity:** [`HelpScreen.kt`](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/settings/HelpScreen.kt) (`Screen.Help`) renders static feature cards; Timer and Stopwatch sub-screens are rows inside the `"Help & System"` `ExpandableSection` of [`SettingsScreen.kt`](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsScreen.kt) (lines 1553–1581) plus `SettingsUiEvent.OpenSubScreen` (`SettingsScreen.kt` lines 312–320). Furthermore, all sub-screen callbacks on `SettingsScreen` declare `= {}` default lambdas (`SettingsScreen.kt` lines 99–104). Adding `onNavigateToQuickAlarmSettings: () -> Unit = {}` without wiring [`LemurLoopNavGraph.kt`](../../../../app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt) (lines 221–230) compiles and passes `SettingsSubScreenRoutesTest` while silently doing nothing on tap.
  2. **Missing `HomeTabsTest.kt` in `Modify`:** [`HomeTabsTest.kt`](../../../../app/src/test/java/com/elroi/lemurloop/ui/navigation/HomeTabsTest.kt) (lines 18–35) enumerates non-tab routes (`Screen.TimerSettings.route`, `Screen.StopwatchSettings.route`) to lock `showsHomeBar(route) == false`.
  3. **Silent fallback in `SettingsSearchLabels.descriptionRes`:** [`SettingsSubScreenRoutesTest.kt`](../../../../app/src/test/java/com/elroi/lemurloop/ui/screen/settings/SettingsSubScreenRoutesTest.kt) (lines 24–29) asserts `titleRes(item.id) != R.string.settings_screen_title` across `allItems`, **but never asserts `descriptionRes(item.id) != R.string.settings_search_hint`** ([`SettingsSearchLabels.kt`](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsSearchLabels.kt) line 90).
  4. **Dynamic preset label localization:** Today `strings.xml` (lines 867–869) and `values-iw/strings.xml` (lines 865–867) only have fixed strings (`30m`, `2h`, `8h` / `30 דק׳`, `2 ש׳`, `8 ש׳`). Reusing `quick_alarm_duration_hhmm` (`"%1$02dh %2$02dm"`) regresses fresh-install chips to `"00h 30m"`, `"02h 00m"`, `"08h 00m"`; hardcoding English `"h"`/`"m"` in Kotlin breaks Hebrew (`values-iw` / `values-he`).
  5. **Missing repository, ViewModel, and wipe tests, plus narrow Step 9 Test-Driven Development (TDD) command:** Timer has [`TimerSettingsRepositoryImplTest.kt`](../../../../app/src/test/java/com/elroi/lemurloop/data/repository/TimerSettingsRepositoryImplTest.kt), [`TimerSettingsViewModelTest.kt`](../../../../app/src/test/java/com/elroi/lemurloop/ui/viewmodel/TimerSettingsViewModelTest.kt), and [`TimerDataWiperTest.kt`](../../../../app/src/test/java/com/elroi/lemurloop/data/repository/TimerDataWiperTest.kt); Stopwatch has [`StopwatchDataWiperTest.kt`](../../../../app/src/test/java/com/elroi/lemurloop/data/repository/StopwatchDataWiperTest.kt). [`AppDataRepositoryImpl.kt`](../../../../app/src/main/java/com/elroi/lemurloop/data/repository/AppDataRepositoryImpl.kt) has **zero** unit tests today, and the plan creates only `QuickAlarmSettingsTest` + `QuickAlarmFactoryTest`, leaving DataStore persistence, `wipeAll()`, and `AlarmViewModel.createQuickAlarm` isolation untested on the Java Virtual Machine (JVM). Finally, Step 9 runs only `--tests "*QuickAlarm*"` and `*SettingsSubScreenRoutesTest*`, skipping [`HebrewResourceParityTest.kt`](../../../../app/src/test/java/com/elroi/lemurloop/HebrewResourceParityTest.kt) (`values-he` vs `values-iw` byte parity) and `HomeTabsTest`.
- **Replacement rule:**
  - Add `ui/screen/settings/SettingsScreen.kt` and `HomeTabsTest.kt` to **Modify**; declare `onNavigateToQuickAlarmSettings: () -> Unit` on `SettingsScreen` **without** `= {}` so omitting `LemurLoopNavGraph.kt` wiring fails compilation.
  - Extend `SettingsSubScreenRoutesTest` to assert `assertNotEquals(R.string.settings_search_hint, SettingsSearchLabels.descriptionRes(item.id))` for all items in `SettingsSearchRegistry.allItems`.
  - Add three parameterized string resources (`quick_alarm_preset_fmt_minutes`, `quick_alarm_preset_fmt_hours`, `quick_alarm_preset_fmt_hours_minutes`) in `values`, `values-iw`, and `values-he` so `30`/`120`/`480` render identically to today (`30m`, `2h`, `8h` / `30 דק׳`, `2 ש׳`, `8 ש׳`) and mixed values (`90` -> `1h 30m` / `1 ש׳ 30 דק׳`) localize cleanly.
  - Add `QuickAlarmSettingsRepositoryImplTest`, `AlarmViewModelQuickAlarmTest` (verifying `createQuickAlarm` never reads `SettingsManager.alarmDefaultsFlow` and applies trimmed label / fallback), and `AppDataRepositoryImplTest` (verifying `wipeAll()` calls `quickAlarmSettingsRepository.clear()`). Update Step 9 verification to `./gradlew :app:testDebugUnitTest` (matching Continuous Integration (CI)).

---

## Risks and Unknowns

1. **Scope growth from fixing shared alarm-pipeline bugs (Risk to my own recommendation):** Fixing Finding 1 (`AlarmService` on-device TTS persona), Finding 4 Option B (`BriefingGenerator` userName), and Finding 8 (`BriefingGenerator` persona cache and `AlarmDetailScreen` vibration load) touches shared alarm classes outside the brand-new `QuickAlarmSettings*` files. A mistake in `AlarmService` or `AlarmDetailScreen` could affect regular alarms. Mitigation: each shared-file fix is 2–6 lines with clear pure/JVM unit tests, or can be sequenced as a tiny prerequisite Pull Request (PR) before the Quick Alarm defaults PR.
2. **UI duplication maintenance burden:** Duplicating ~15 ring controls on `QuickAlarmSettingsScreen` without shared Wake-Up Engine section composables (locked out of scope for v1) creates ~300–400 lines of Compose UI that can drift from `AlarmDetailScreen` when future per-alarm options are added. Mitigation: update `docs/agents/ARCHITECTURE.md` ("Adding a per-alarm option") in the same PR so future options know whether Quick Alarm settings also needs updating.
3. **Discoverability under collapsed `"Help & System"`:** By design (`SettingsCompactionTest`), all sections in `SettingsScreen` start collapsed, and users looking for Quick Alarm defaults may look under `"Wake-Up Engine"` (next to `"Default Alarm Behavior"`) or inside `QuickAlarmBottomSheet` before expanding `"Help & System"`. Notice that both `TimerKeypadScreen` (`TimerKeypadScreen.kt` line 80) and `TimerScreen` / `StopwatchScreen` include a top-right gear `IconButton` directly on the feature surface in addition to the `"Help & System"` row and Settings search.
4. **No instrumented Compose UI test suite `[verified]`:** As noted in `AGENTS.md`, `app/src/androidTest` has no tests. Compose wiring (`QuickAlarmBottomSheet` seeding, `SettingsScreen` row navigation, `CAMERA` permission launcher, ringtone picker) cannot be proven by JVM unit tests alone and requires on-device Quality Assurance (QA) smoke verification, including Hebrew RTL (`values-iw`).

---

## What Would Need to Be True for Me to Be Wrong

1. **On Ring relation A leaks (Findings 1, 4, 8):** If the founder considers "separate ring profile" satisfied merely by `QuickAlarmFactory.create` not importing `AlarmDefaults` at creation time — even if on-device TTS speaks in the general `AlarmDefaults` persona voice, Cloud AI briefings use the general `briefingUserName` and cached persona script, and editing a Quick Alarm in `AlarmDetailScreen` overwrites its vibration pattern with general `AlarmDefaults` — then Findings 1, 4, and 8 shrink from blocking plan amendments to documented follow-up bugs (except removing a dead `briefingUserName` control from `QuickAlarmSettingsScreen`, which would still be required so the new screen does not ship a non-functional input).
2. **On `QuickAlarmDuration` Backspace (Finding 2):** If `QuickAlarmBottomSheet` replaced `QuickAlarmDuration.withPresetTotalMinutes` seeding with a separate non-keypad state or never used `QuickAlarmDuration` for seeded values, `00h 80m` would only affect presets with `hours % 10 in 6..9` (`480` = 8h) on Backspace rather than every sheet open. Even then, `480` is one of the three default presets today, so the bug is reproducible immediately upon tapping `8h` + Backspace.
3. **On missing `SettingsScreen` controls (Finding 5):** If the founder intended `QuickAlarmSettingsScreen` to expose only a stripped-down subset of ring controls (e.g., sound, vibrate, snooze) while keeping the remaining fields hardcoded in `QuickAlarmSettings`, then omitting `isBriefingEnabled` and `isSmartWakeupEnabled` from the UI would be intentional — **but** that contradicts the plan's own statement (`"Ring fields: only what QuickAlarmFactory maps today"` + `"duplicate ring controls on the new screen for v1"`), and leaving `isBriefingEnabled = true` hardcoded with no toggle on Quick Alarms would force morning briefings onto every quick nap/timer alarm.

---

## Open Questions for the Human

Only questions whose answers materially change the implementation:

1. **`briefingUserName` on Quick Alarms (Finding 4):** Today `QuickAlarmFactory` copies `briefingUserName` into `Alarm.userName`, which only Buddy SMS reads (hard-off here), while `BriefingGenerator` reads global `SettingsManager.briefingUserName`. Should we **(A) omit `briefingUserName` from `QuickAlarmSettings` / `QuickAlarmSettingsScreen`** (keep user name global alongside weather/calendar/fact/prompts), or **(B) keep it per-profile on `QuickAlarmSettingsScreen` and update `BriefingGenerator` to prefer `alarm.userName`**?
2. **Shortcut gear icon on `QuickAlarmBottomSheet` (Timer/Stopwatch pattern parity):** Both `TimerKeypadScreen` and `StopwatchScreen` have a gear icon on the feature surface itself that opens `TimerSettingsScreen` / `StopwatchSettingsScreen` directly, in addition to the Settings `"Help & System"` row and Settings search. Under Placement A, should `QuickAlarmBottomSheet`'s header row also include a small gear `IconButton` dismissing the sheet and navigating to `Screen.QuickAlarmSettings`, or strictly `"Help & System"` + Settings search only?
3. **Shared ring-pipeline fixes in the same PR vs prerequisite PR (Findings 1 & 8):** Should the small fixes in `AlarmService` (pass `alarm.aiPersona` to on-device `ttsManager.speak`), `BriefingGenerator` (persona-aware cache check), and `AlarmDetailScreen` (load `it.vibrationPattern` and `it.vibrationCrescendoStartGapSeconds` on edit) land inside `feature/quick-alarm-defaults` so Ring relation A holds end-to-end on delivery, or be split into a tiny `fix/*` PR first?
