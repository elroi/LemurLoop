---
agent: cursor-claude
model: claude-sonnet-5-5-high
stage: 1
task_id: quick-alarm-defaults
date: 2026-12-08
baseline_commit: 41ef240c8d5fd5517d954d789d4b60cb4a62a183
independence: confirmed
inputs_consulted:
  - tmp/.multi-agent-convergence-protocol.md
  - the task text and embedded ARTIFACT PLAN supplied in the prompt (the plan is not on the baseline commit)
  - app/src/main/java/com/elroi/lemurloop/domain/alarm/QuickAlarmFactory.kt
  - app/src/main/java/com/elroi/lemurloop/domain/alarm/QuickAlarmDuration.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/QuickAlarmBottomSheet.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmListScreen.kt (lines 120-150, 360-390)
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/AlarmViewModel.kt (lines 1-150)
  - app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsManager.kt (AlarmDefaults, alarmDefaultsFlow, saveAlarmDefaults, clearAll, key list)
  - app/src/main/java/com/elroi/lemurloop/domain/model/Alarm.kt
  - app/src/main/java/com/elroi/lemurloop/domain/generator/BriefingGenerator.kt (lines 28-215, 300-320)
  - app/src/main/java/com/elroi/lemurloop/service/AlarmService.kt (lines 180-345)
  - app/src/main/java/com/elroi/lemurloop/data/repository/TimerSettingsDataStore.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/TimerSettingsRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/TimerDataWiper.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/AppDataRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/domain/repository/TimerSettingsRepository.kt
  - app/src/main/java/com/elroi/lemurloop/di/AppModule.kt (Timer/Stopwatch/AppData providers)
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/TimerSettingsViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerSettingsScreen.kt (lines 1-90)
  - app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsSearchLabels.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsScreen.kt (lines 295-335, 1520-1600, grep hits)
  - app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsSearch.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/Screen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt (lines 90-235)
  - app/src/main/res/values/strings.xml, values-he/strings.xml, values-iw/strings.xml (quick_alarm_* rows only)
  - app/src/main/res/xml/backup_rules.xml, app/src/main/res/xml/data_extraction_rules.xml
  - app/src/test/java/com/elroi/lemurloop/domain/alarm/QuickAlarmFactoryTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/screen/settings/SettingsSubScreenRoutesTest.kt
  - app/src/test/java/com/elroi/lemurloop/data/repository/TimerDataWiperTest.kt (first 40 lines)
  - app/src/test/java/com/elroi/lemurloop/data/repository/TimerSettingsRepositoryImplTest.kt (first 45 lines)
  - docs/agents/ARCHITECTURE.md (the "Adding a per-alarm option" and "Creation-UI save builders" sections)
  - git log for QuickAlarmFactory.kt; app/build.gradle.kts (versionName only)
---

# Stage 1 review: Quick Alarm defaults implementation plan

## Recommendation

**Adopt with amendments.** The plan's skeleton is sound. Mirroring Timer packaging (domain model, repository interface, dedicated DataStore, screen, nav, search, wipe) matches the code at baseline `[verified]`. The product locks are mostly deliverable.

Three things must change before execution, because as written the plan does not deliver two of the founder's locks:

1. **"Fully separate ring profile" is not true at ring time.** Briefing content flags, the briefing script cache and the persona prompt text still read the general `AlarmDefaults`. The plan's field list never mentions this. See F1.
2. **"Fresh-install ring defaults match today's unset `AlarmDefaults` mapping" uses a wrong oracle.** `AlarmDefaults()` and the real unset behaviour disagree on `mathProblemCount` (1 vs 3). Existing users with customised defaults also lose their Quick Alarm behaviour silently. See F2.
3. **The Timer packaging the plan says to copy has a lost-update race, and the sheet seeding has a startup race.** Both cause wrong or ignored user input. See F3 and F4.

Everything else (F5 to F10) is a smaller gap with a concrete replacement rule.

Acronyms: ViewModel (VM), Text-to-Speech (TTS), read-modify-write (RMW), Pull Request (PR).

## Verified findings, ranked by severity

### F1 (High, unique risk): the ring profile is only partly separate, and the briefing cache can serve another alarm's persona

Quick Alarm briefing and persona behaviour at fire time is not carried by the `Alarm` row alone. What I checked:

- `BriefingGenerator.generateFullBriefing` reads `settingsManager.alarmDefaultsFlow.first()` and uses it for `briefingIncludeWeather`, `briefingIncludeCalendar`, `briefingIncludeFact` (lines 116, 153, 171), for `briefingUserName` in the cloud prompt (line 214), and for the persona prompt text `promptCoach/Comedian/Zen/Hypeman` (lines 313-318) `[verified]`. None of these are `Alarm` fields, and `QuickAlarmFactory` cannot pass them.
- `getCachedBriefing()` reads one global `last_briefing_script` and `last_briefing_time` and returns it when younger than 2 hours. It takes no `alarmId` and no persona `[verified]` (lines 74-82). `generateBriefing(alarmId)` returns that cached script before it looks at the alarm's persona override (lines 43-48) `[verified]`. I confirmed the key names and the write location in `SettingsManager` (lines 263-264, 463-464). I did not trace which caller writes the cache after generation `[unverified]`.
- `AlarmService` falls back to the global `aiPersona` only when the alarm row has none (line 341) `[verified]`. A Quick Alarm row always carries a persona, so that fallback is not the problem. The cache is.

Concrete failure:

| State | Event | Wrong outcome |
|---|---|---|
| General persona COACH. Quick Alarm profile persona ZEN, briefing on. | A normal alarm rings at 07:00 and caches a COACH script. A Quick Alarm rings at 07:30. | The Quick Alarm speaks the COACH script. The ZEN setting is silently ignored. |
| Quick Alarm profile has briefing weather off and general has it on. | Any Quick Alarm briefing. | Weather is still included. The Quick toggle for it, if added, does nothing. |

Today this is harmless because both alarms share one persona. Making persona and briefing separately configurable makes the shared cache reachable.

Amendments (replacement rules):

- Add a **field disposition table** to the plan with three buckets: `QuickAlarmSettings` owns it, global by design, or dropped. Put `briefingIncludeWeather/Calendar/Fact`, persona prompt text and the user name in "global by design". State it as a deliberate, documented exception to "never general `AlarmDefaults`". Do not add Quick toggles that would be silent no-ops.
- Either (a) key the briefing cache by persona (store the persona with the script, accept the cached script only when it matches the resolved persona), with a `BriefingGenerator` test, or (b) restrict Quick Alarm persona in v1 to "same as general" and say so. Option (a) is about ten lines plus one test. Option (b) contradicts the lock "fully separate", so I prefer (a).

### F2 (High): the fresh-install parity oracle is wrong, and upgraded users change behaviour

Verified facts:

- `data class AlarmDefaults` declares `mathProblemCount: Int = 1` (line 178). `alarmDefaultsFlow` falls back to `?: 3` when the key is unset (line 493). `Alarm.mathProblemCount` defaults to 1 `[verified]`.
- Today a fresh-install Quick Alarm row is built from the flow, so it stores `mathProblemCount = 3`. A plan test that says "`QuickAlarmSettings()` ring fields equal `AlarmDefaults()`" would assert 1 and pass, while shipped behaviour stores 3. The two diverge once the user opens that alarm and turns math on. The other mapped fields I compared agree between constructor defaults and flow fallbacks `[verified]`.
- `SettingsManager` needs a `Context`, so a JVM test cannot instantiate the flow. The only cheap oracle is the constructor, which is the wrong one. This is a silent false green.
- Upgrade path: a user who changed Default Alarm Behavior (snooze, sound, vibrate, math, evasive snooze) gets those values on Quick Alarms today (`createQuickAlarm` reads `alarmDefaultsFlow.first()`, line 92) `[verified]`. After the plan ships, Quick Alarms revert to factory values with no warning. The plan's "existing Quick Alarms feel unchanged" is only true for installs that never customised defaults. The lock names fresh installs, but the plan sentence over-promises.

Amendments:

- Set the `QuickAlarmSettings` ring default for `mathProblemCount` to 3, and pin the full default set in `QuickAlarmSettingsTest` as **literal expected values** copied from the `alarmDefaultsFlow` fallbacks, not from `AlarmDefaults()`. Add a comment pointing at the flow lines.
- Decide the upgrade behaviour explicitly (open question 1). If the answer is "seed once from current general defaults, then diverge", say how: a one-time seed on first read, guarded by a "seeded" key, with a test. That is a migration, not sharing, and keeps lock A intact.

### F3 (High): the sheet seeding races with the asynchronous settings load, and the seeded pad is awkward to edit

Verified facts:

- `AlarmViewModel` exposes settings as `stateIn(viewModelScope, WhileSubscribed(5000), AlarmDefaults())` (line 47). The plan says the sheet reads the repository via `AlarmViewModel`. If it copies this pattern, the first composition sees the initial value (defaults: duration 0, presets 30/120/480) and later recomposes with the stored value.
- `QuickAlarmBottomSheet` holds `duration` in `remember { mutableStateOf(...) }` (line 47). A seed computed from the first value is never re-applied. Failure: process start, user set default 45 min, opens the sheet first thing, sees an empty pad or old presets for that first open. This cannot be caught by JVM tests.
- `withPresetTotalMinutes` marks any non-zero value as a full four-digit fill (`digitCount = 4`, lines 41-51 of `QuickAlarmDuration.kt`). `appendDigit` refuses when `digitCount >= 4`, and `backspace` on `0030` yields `0003` `[verified by reading the code]`. A pre-filled default of 30 minutes means the user has to press backspace four times before typing a new value. Presets already behave like this, but now it is the default entry state for everyone who sets a default.

Amendments:

- Load before show: call the repository's suspend `get()` in the FAB handler, then open the sheet with the loaded `QuickAlarmSettings` as a plain parameter. Or hold a nullable `loaded` state and do not render the pad until it is non-null. Do not seed from a `stateIn` initial value. Add a ViewModel test that a cold load yields the stored value on first read.
- Add `QuickAlarmDuration.seeded(total)` (name is mine) with a "replace on next digit" flag: the first digit starts a fresh entry, backspace clears the whole seed, and the displayed value stays as the seed until then. Cover it in `QuickAlarmDurationTest`. This is a domain-level change, so it fits the plan's TDD order.

### F4 (Medium-High): "copy Timer packaging" copies a lost-update race, and per-keystroke persistence breaks text fields

Verified: `TimerSettingsViewModel.update` runs `viewModelScope.launch { repository.update(change(repository.get())) }` (lines 65-69). `get()` and `update()` are separate suspensions around a `DataStore.data.first()` and an `edit`. Two quick calls can interleave as A.get, B.get, A.update, B.update, and B overwrites A's change with a stale copy.

For Timer this affects discrete toggles. For the Quick screen it affects the **label text field and three preset fields**, which are edited keystroke by keystroke ("immediate persist" in the plan). Failure: typing "Nap" quickly can drop a character or reorder. Clamping in `normalized()` on every write also makes typing impossible. Clearing the preset field to retype writes `1`, and the field snaps back.

Amendments:

- The repository's update API must be one atomic transform: `update(transform: (QuickAlarmSettings) -> QuickAlarmSettings)` implemented inside a single `dataStore.edit` (read the current preferences, apply, write). The ViewModel exposes per-field setters that call it. Do not copy the `get()` then `update(copy)` pattern.
- Text fields keep their own local `TextFieldValue` state. They commit on focus loss, on IME Done, or after a debounce, and `normalized()` runs only at commit. Presets use a numeric field with an explicit error state for out-of-range input rather than silent clamping.
- Add a repository test with two concurrent updates to different fields where both must survive. `TimerSettingsRepositoryImplTest` shows `PreferenceDataStoreFactory` works under JVM `[verified]`, so this is cheap.

### F5 (Medium): navigation wiring has a silent-skip path the planned tests do not cover

Verified: `SettingsScreen` declares `onNavigateToTimerSettings: () -> Unit = {}` and `onNavigateToStopwatchSettings: () -> Unit = {}` (lines 103-104). A new `onNavigateToQuickAlarmSettings` copied in that style compiles, and omitting it in `LemurLoopNavGraph` (around line 228) makes the row and the search result do nothing. `SettingsSubScreenRoutesTest` only asserts that registry routes map to the enum (`settingsSubScreen(route)` not null); it does not see the nav graph or the callback. The enum `when` in `SettingsScreen` (lines 311-319) is compile-checked, which helps.

Amendments:

- Declare the new callback with **no default value** so forgetting it is a compile error. Say so in the plan.
- Add to `SettingsSubScreenRoutesTest` the same pair of asserts the test already uses for Timer/Stopwatch (`quick_alarm_settings` in the route list, unique title and description). Also add the new items to the uniqueness test pattern used for the timer voice-cue items.
- Naming: the plan says "Help row". In code, "Help" is the Settings section id `"HELP"` (titled "Help & System" in the registry). `Screen.Help` is a separate route. State "Settings, Help & System section" in the plan to avoid mis-wiring `Screen.Help`.

### F6 (Medium): `userName` and some mapped fields do not belong in a ring profile

Verified: `QuickAlarmFactory` maps `userName = defaults.briefingUserName...`. In `AlarmService`, `alarm.userName` is read only inside the buddy-accountability branch (lines 315-321), which Quick Alarm never enters because buddy is hard-off. The briefing uses the global name directly (F1). So the mapped `userName` is dead data for Quick Alarms, and giving the Quick profile its own name field would be nonsense UX.

Amendment: the plan's "ring fields: only what `QuickAlarmFactory` maps today" is too loose. Replace it with the disposition table from F1 and list each of the roughly 27 mapped fields as own / global / dropped. For `userName`, either keep reading the global identity or set null, and document the choice. Note that the plan also has to duplicate roughly 27 controls "for v1" on one new screen; see F9 on phasing.

### F7 (Medium): test and verification gaps against the plan's own "silent-skip locks"

Verified:

- No test references `AppDataRepositoryImpl` or `wipeAll` `[verified by grep across app/src/test]`. Step 8 has no red test. `TimerDataWiperTest` shows the expected pattern (recording fakes).
- The planned verify command `--tests "*QuickAlarm*"` does not run `HebrewResourceParityTest`, which requires `values-he` and `values-iw` to match, nor the wipe test. The plan adds strings to all three locales, so that gate matters.
- The existing `QuickAlarmFactoryTest` asserts field by field. Retargeting it to `QuickAlarmSettings` with a fixture that leaves any field at its default would pass for an unmapped field.
- There is no repository or ViewModel test in the plan, although Timer has both (`TimerSettingsRepositoryImplTest`, `TimerSettingsViewModelTest`).

Amendments:

- Factory test: build the expected result as a full `Alarm(...)` and compare with `assertEquals` after copying the random `id`. Use a fixture where every ring field differs from its default. Data class equality then catches both an unmapped field and a future `Alarm` field.
- Add `QuickAlarmSettingsRepositoryImplTest` (defaults, round trip, normalise-on-write, concurrent updates), `QuickAlarmSettingsViewModelTest`, and a wipe test for `AppDataRepositoryImpl` using recording fakes.
- Change the per-phase gate to the full `./gradlew :app:testDebugUnitTest`, not the two filtered commands. Keep the filtered commands for the inner loop only.
- `AppDataRepositoryImpl` has an `@Inject` constructor and is also built by hand in `AppModule.provideAppDataRepository` (line 327) `[verified]`. Adding a dependency means editing both; the compiler catches a miss, but say so in the plan.

### F8 (Medium-Low): preset and label details are underspecified

- `normalized()` "forces exactly 3 presets" does not say what happens with a list of 2 or 5. Also unspecified: duplicates, ordering, and whether a missing slot falls back to its own default (30/120/480) or the whole list does. Preferences cannot store an int list, so decide the encoding. I recommend three int keys with per-slot fallback.
- Existing strings `quick_alarm_preset_30m`, `_2h`, `_8h` exist in all three locales `[verified]` and become unused if presets are dynamic. Replace them with one formatter that covers 90 as "1h 30m" and 1439 as "23h 59m", with Hebrew abbreviations, and delete the old strings in all three files together.
- The sheet today takes `quickLabel` from `stringResource(quick_alarm_default_label)` in `AlarmListScreen` (line 381) `[verified]`. The app switches locale at runtime. Rule: store an empty label to mean "use the localised fallback" and never persist the resolved resource string. Persisting it would freeze English after a locale switch.
- Add a label length cap. The label shows in the alarm list and notifications.
- `QuickAlarmFactory` keeps `require(label.isNotBlank())`. The ViewModel must trim and fall back before calling it, or a whitespace-only stored label crashes `createQuickAlarm` in `viewModelScope` with no handler. The plan mentions the fallback but should add a test for the whitespace-only case.

### F9 (Medium-Low): scope and process

- The plan is one deliverable with 9 steps and roughly 27 duplicated ring controls. `SettingsScreen` is already very large (per `AGENTS.md`). Suggest two PRs: PR 1 is the store, sheet UX (label, default duration, presets) and screen with those fields; PR 2 is the ring profile. The sheet-UX value ships earlier and F1 and F2 can be resolved before the ring profile lands.
- The post-delivery section lacks the "show locally and wait for founder OK before commit" gate that this user's UI rules require for user-visible changes.
- Sound picker: if the Quick screen reuses the general Settings picker (`RingtoneManager`, `SettingsScreen` line 691) no persistable grants are involved. If it copies Timer's `OpenDocument` flow it needs a grant release in the wipe path, as `TimerDataWiper` does. State which one.

### F10 (Low): search and backup notes

- Settings search matches only the English registry strings (`SettingsViewModel` line 840 passes the static registry to `searchSettings`) `[verified]`. A Hebrew query will not find the new item. This applies to every existing item, so it is not a plan defect, but the plan's "discoverable via search" claim should read "English search". Put "quick alarm" in both title and description so the item matches, because `searchSettings` matches title, description and section.
- `backup_rules.xml` and `data_extraction_rules.xml` include only `sharedpref` and `database` `[verified]`. DataStore files are not included, same as `user_settings` and the Timer store. After a restore, alarms return but the Quick profile resets. This matches existing behaviour, so no change is required; note it.

## Reasoning

I weighted unique risk first. F1 and F2 are the findings I expect fewest other reviewers to find, because both require reading beyond the files the task points to: `BriefingGenerator` for F1, and the `alarmDefaultsFlow` fallback lines against the data class defaults for F2. Both defeat a stated lock, not just a mechanism. F3 and F4 are mechanism defects that cause wrong user-visible behaviour on the common path (opening the sheet, typing a label). F5 to F10 are completeness gaps with a concrete rule each.

What the plan gets right, all `[verified]`:

- The `QuickAlarmFactory` mapping list matches the plan's claim, and buddy and voice-challenge fields are left at `Alarm` defaults in the factory and asserted in the existing test.
- `MAX_TOTAL_MINUTES` is 1439, which matches the plan's `1..1439` clamp.
- A dedicated DataStore delegate per store is the existing pattern (`timerSettingsDataStore`).
- `settingsManager.clearAll()` clears only `user_settings`, so an explicit wipe hook for the new store is required, as the plan says.

## Risks and unknowns (including to my own recommendation)

- F1 depends on the briefing cache being written after generation. I verified the read side and the keys but did not trace the write caller. If the cache were never written for alarm-triggered briefings, F1's cache half would not occur. The global-flag half (weather, calendar, fact) stands regardless.
- F3's race depends on how the plan's ViewModel exposes state. If the sheet already used a suspend `get()`, only the editing-awkwardness half would apply. The plan text leaves this open.
- F2's upgrade concern depends on whether Quick Alarm has shipped to real users. The `QuickAlarmFactory` history shows one commit, "Add Alarms FAB speed-dial with Quick Alarm and Reminder stub." I did not determine whether it reached a release `[unverified]`. `app/build.gradle.kts` says `versionName = "1.0.4"`.
- I did not run the test suite or the app. All findings are from reading code.
- Dispositions in F1 and F6 change the product's meaning of "fully separate". They sit at the edge of the locks, and I flag them as questions rather than overturning anything.

## What would make me wrong

- If the founder's intent for "fully separate" covers only the fields the factory writes to the `Alarm` row, then F1's flag half is not a defect, just a documentation gap. The cache half would still be real, but only matters if persona is separately configurable.
- If Quick Alarm has never shipped, F2's upgrade half is moot and only the `mathProblemCount` oracle error remains. That error is small in runtime effect (math difficulty defaults to off), but the false-green test pattern is the reason to fix it.
- If the team accepts four backspaces on a seeded pad (F3), that is a UX preference, not a bug. The cold-start race is the part I would defend.
- If DataStore edits are serialised in practice for the Timer screen because users never produce overlapping calls, F4 is theoretical there. It is not theoretical for text fields.
- The strongest counter-argument to my "two PRs" suggestion is that shipping a half-configured Quick Alarm area looks unfinished. The founder owns that trade-off.

## Open questions for the human

1. Has Quick Alarm shipped in a release build? If yes, should the new store be seeded once from the current Default Alarm Behavior values on upgrade (preserves behaviour, still separate afterwards), or start at factory values with a release note?
2. Persona for Quick Alarm: is a separate persona required in v1? If yes, the briefing cache needs a persona key (F1 option a). If no, drop the persona picker from the Quick screen.
3. Are the briefing content toggles, persona prompt text and user name "global by design" for Quick Alarms? If the founder wants them separate too, that needs per-alarm fields (Room migration, extras, receiver and service changes per `ARCHITECTURE.md`), which is far larger than this plan.
4. One PR or two (F9)?
5. Should a pre-filled default allow typing a fresh number directly (replace-on-first-digit), or keep the current preset behaviour?
