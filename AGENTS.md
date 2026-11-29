# AGENTS.md

Shared instructions for every AI coding agent on this repo: Cursor, Claude Code, Codex and Antigravity. Claude Code loads this file through `CLAUDE.md`. Keep it under 12,000 characters (Antigravity's per-file limit).

LemurLoop is a single-module Android alarm clock app (`:app`, package `com.elroi.lemurloop`) in Kotlin + Jetpack Compose, with Hilt, Room, DataStore and WorkManager. Full project rules live in [RULE.md](RULE.md) and [.cursor/rules/](.cursor/rules/); the essentials are summarized below.

## Commands

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:testDebugUnitTest --tests "com.elroi.lemurloop.domain.chat.LemurChatParserTest"
./gradlew :app:testDebugUnitTest --tests "*LemurChatParserTest.parseModelOutput*"
./gradlew :app:assembleDebug
./gradlew :app:installDebug
./gradlew :app:lintDebug
```

CI runs the first command.

- **JDK:** Gradle 8.5 accepts Java 17–21 only. Never set `org.gradle.java.home` to Android Studio's bundled JBR (it may be Java 25, even when labeled `jbr-21` — trust `java -version`). If `java` is not on `PATH`, set `JAVA_HOME` to a real JDK 17 or 21. CI (`.github/workflows/unit-tests.yml`) uses Temurin 17 and strips `org.gradle.java.home` from `gradle.properties`.
- Tests are JVM-only under `app/src/test`; there is no `androidTest` suite. Naming: `functionUnderTest_condition_expectedResult`. Prefer fakes over mocks.

## Local setup (gitignored, not in a fresh clone)

- `local.properties`: `GEMINI_API_KEY`, `CLOUD_TTS_API_KEY` — injected into `BuildConfig.DEV_*` for **debug builds only** (release stays empty). Keys can also be pasted in Settings → Intelligence → API Credentials. A new git worktree does not contain this file. Symlink it from the primary checkout, or Gradle fails with `SDK location not found`. The first Gradle run in that worktree needs network; `--offline` cannot resolve plugins until a networked run has succeeded.
- `app/src/google-services.json`: optional. The Google Services plugin is applied only when this file exists, so builds and CI work without it. Its `package_name` must be `com.elroi.lemurloop` (the legacy `com.elroi.alarmpal` client alone won't initialize). Gemini chat and Cloud Text-to-Speech (TTS) do not need Firebase.
- `.signing.properties` + `lemurloop.jks`: release signing.
- **Google Play developer verification:** `com.elroi.lemurloop` and its signing key are registered (verified March 2026, for the 2026-09-30 deadline). The Android developer verification page, showing Registered, is the source of truth. Console inbox items do not auto-dismiss. Register separately only for APKs outside Play.
- Gemini and Cloud TTS use **separate keys, often in separate Google Cloud projects**. A TTS 403 `BILLING_DISABLED` names the project number that actually received the call — compare it to the billed project. The "AI Voice ok" chip in Intelligence Health mirrors the AI Brain status and does not prove TTS works. See [docs/GOOGLE-GEMINI-AND-TTS-API-KEYS.md](docs/GOOGLE-GEMINI-AND-TTS-API-KEYS.md).

## Architecture

Layers under `app/src/main/java/com/elroi/lemurloop/`:

- `domain` defines models, repository interfaces (`domain/repository`, `domain/scheduler`) and business logic; `data` implements those interfaces (Room DAOs/entities, `AndroidAlarmScheduler`, `GoogleCloudTtsEngine`).
- `ui` ViewModels should depend on `domain` only. `service` / `receiver` depend on `domain`, never on `ui`. `di/AppModule.kt` is wiring only.
- Known exception: many `domain/manager/*` classes are Android-aware (`SettingsManager` owns DataStore directly; `GeminiManager`, `TextToSpeechManager`, `CalendarManager` use platform APIs). [docs/REFACTORING_PLAN.md](docs/REFACTORING_PLAN.md) tracks moving persistence into `data`; parts of that plan (the wipe and diagnostic-log repositories) are already done, so check the code before trusting the exceptions list in RULE.md.

### Alarm firing pipeline (spans several files)

1. `AndroidAlarmScheduler` sets the exact system alarm, packing every alarm option into Intent extras, and enqueues `BriefingWorker` (WorkManager) to pre-generate the spoken briefing ahead of time.
2. `receiver/AlarmReceiver` copies those extras into an intent for `service/AlarmService` (foreground service: sound, vibration crescendo, briefing TTS) and reschedules repeating alarms. `BootReceiver` restores alarms after reboot.
3. `AlarmService` launches `ui/activity/AlarmActivity` (math / smile-to-dismiss, snooze). **Evasive snooze** is on-screen only: past `evasiveSnoozesBeforeMoving`, the button drifts 50 dp/s faster per extra snooze. Dismissal schedules `WakeupCheckReceiver` → `WakeupCheckActivity`; `onDestroy` schedules it too, so the check still runs when the briefing ends.

**Adding a per-alarm option** touches all of: `domain/model/Alarm`, `data/local/entity/AlarmEntity` + a new Room migration, the extra constant in `service/AlarmIntentExtras`, `AndroidAlarmScheduler` (put), `AlarmReceiver` (forward — easy to miss), and `AlarmService`/`AlarmActivity` (read). Mismatched extra keys fail silently (see BUG-2 in [known_bugs.md](known_bugs.md)); `AlarmServiceExtrasTest` pins the key constants but does not check that every hop forwards them.

**Creation-UI save builders are a common miss.** `AlarmDetailScreen` builds an `Alarm` in three places (the checkmark FAB `copy(...)`, and the Save button's `copy(...) ?: Alarm(...)`) plus the load block and `AlarmStateSnapshot`; `AlarmCreationWizard` has one in `handleNext()`. A `copy()` omitting a field silently keeps the stored value (the FAB once dropped `isVoiceChallengeEnabled`, so checkmark saves wrote the old value), so grep every `copy(`/`Alarm(` in both screens when adding one. No Robolectric test guards them.

**Voice challenge** ("answer out loud") answers the **math** dismissal by speech: runs only when `mathDifficulty > 0` + English locale + `RECORD_AUDIO`; toggle in the Dismissal section (decoupled from Smart Wakeup). One shared loop in `ui/activity/VoiceChallengeUi.kt` (`runSpokenMathLoop`/`toSpokenWords`/`VoicePhase`) used by both `WakeupCheckActivity` and `AlarmActivity` — don't fork it. The flag reaches the wake-up check (scheduler→`WakeupCheckReceiver`→activity), the firing alarm (`AlarmService`→`AlarmActivity` intent) and the Detail preview intent. At the firing alarm the ring is ducked while speaking/listening (`AlarmService` DUCK/UNDUCK actions driven by `VoicePhase.needsRingDucked()`) and the prompt speaks on the alarm stream (`speakAndAwait`→`USAGE_ALARM`; `speak()` keeps the briefing on media). Gotcha: the challenge must use a `voice_challenge_*` utterance id — only `briefing_utterance` may fire `TextToSpeechManager.onSpeechCompleted`, or speaking the question trips the briefing-complete path and self-dismisses the alarm.

### Database

Room `AppDatabase` (currently version 28, `exportSchema = false`). Migrations are `MIGRATION_x_y` vals in `data/local/AppDatabase.kt`, registered in `di/AppModule.kt` `addMigrations(...)`. Bump the version, add the migration, and register it — all three. Trust this version number only after checking the `@Database` annotation; the line has gone stale before. Two branches each adding a migration can collide on the same number (timer cues and voice challenge both used 27, crashing on-device with an identity-hash mismatch); on merge, renumber one to the next free version rather than redefining the taken one.

### Timers

Not alarm rows; no `AlarmService`. Spec: [docs/superpowers/specs/2026-11-12-timer-design.md](docs/superpowers/specs/2026-11-12-timer-design.md). Device QA: [docs/agents/MANUAL-DEVICE-QA.md](docs/agents/MANUAL-DEVICE-QA.md).

### Briefing (spoken wake-up summary)

`domain/generator/BriefingGenerator` gathers weather + calendar and asks `GeminiManager` for the script, falling back to on-device `LocalLLMManager` (MediaPipe; model fetched by `ModelDownloader`) and to `BriefingScriptBuilder` templates. Playback goes through `TextToSpeechManager`, using `GoogleCloudTtsEngine` persona voices when enabled and a valid key exists, otherwise the Android on-device TTS.

### Lemur chat (conversational alarm creation)

`LemurChatViewModel` streams Gemini replies using prompts from `domain/chat/LemurChatPrompts`; `LemurChatParser` extracts visible text plus an `AlarmProposal` block from model output (with a repair turn on malformed output). The alarm draft lives in the singleton `domain/creation/AlarmCreationSessionStore`, shared across three creation entry points — Chat (`LemurChatScreen`), Wizard (`AlarmCreationWizard`) and Detailed (`AlarmDetailScreen`) — all reached from `NewAlarmBottomSheet`. Chat transcripts stay in the ViewModel. Design history: [.cursor/plans/](.cursor/plans/).

### Buddy accountability

`domain/manager/AccountabilityManager` sends SMS (opt-in via 4-digit code handled by `SmsOptInReceiver`). Lifecycle texts (alarm saved, schedule changed, dismissed, overslept) come from `domain/buddy` (`AlarmBuddyLifecycleNotifier`, `BuddySmsTemplates`, `BuddyAlarmMaterialChange`). SMS failures run off the main thread — post any UI feedback to the main looper.

### Feature status

- **Sleep tracking is not implemented yet.** `SleepTrackingService` and a placeholder start/stop `SleepTrackingScreen` exist, but the README's feature list overstates it.
- BUG-2, BUG-4, BUG-5 in [known_bugs.md](known_bugs.md) are fixed in code but still await manual device verification.

## UI conventions

- One public `XxxScreen` Composable per screen; state in a ViewModel. New screens: a single `StateFlow<UiState>` + events. `SettingsViewModel` and the alarm list still use multiple `StateFlow`s (acceptable until refactored).
- Routes are centralized in `ui/navigation/Screen.kt` + `LemurLoopNavGraph.kt`.
- `HomeTabRoute` takes more than one `@Composable () -> Unit` slot (`timer`, `alarmList`). Always pass them **named**. A trailing lambda binds to the last parameter and can leave Alarms blank while Timer still works (`homeTabBody` + `HomeTabsTest`).
- `MainScreen` locks the start route for the session. After onboarding finishes, that route can still be onboarding, so a tab switch must pop to `alarm_list`, not the graph start.
- Navigation Compose 2.5.1, from `hilt-navigation-compose` 1.2.0, runs `popUpTo` before `launchSingleTop`. Re-tapping a destination that is not the root pops and restores unless the click returns without navigating.
- Finishing onboarding replay pops back to the existing alarm list.
- `MainScreen` consumes the scaffold padding. Tab scaffolds set `contentWindowInsets` to zero. `targetSdk` is 35, and the app does not call `enableEdgeToEdge`.
- `androidx.ui.test.junit4` is declared for instrumented tests, and `app/src/androidTest` has no tests. A unit test cannot prove a composable is wired.
- `HebrewResourceParityTest` requires `values-he` and `values-iw` to stay identical.
- `SettingsScreen`, `AlarmDetailScreen` and `AlarmCreationWizard` are very large files — read the relevant section rather than the whole file.
- **Settings search** is the registry in `domain/manager/SettingsSearch.kt`. A new item needs a `SettingSearchItem`, a title, and a description in `SettingsSearchLabels`. A sub-screen also needs a `settingsSubScreen` branch; a new section name needs a section branch. A registry row alone shows as the generic Settings label and does nothing. `SettingsSubScreenRoutesTest` locks the title and the route.
- Version info on About comes from `BuildConfig` (`VERSION_SUFFIX`, `BUILD_DATE`) / PackageManager — don't hardcode it.

## Localization (English / Hebrew, RTL)

Strings live in `res/values`, `res/values-iw` and `res/values-he` — add new strings to all three. The app switches locale per-application at runtime. Follow [docs/HEBREW-TRANSLATION-GLOSSARY.md](docs/HEBREW-TRANSLATION-GLOSSARY.md) for alarm-clock terminology and [docs/RTL-LOCALIZATION.md](docs/RTL-LOCALIZATION.md) for layout rules.

## Workflow (from .cursor/rules)

- Work on a `feature/*` or `fix/*` branch, never directly on `main`; changes land via PR.
- TDD by default: add or adjust a failing test before production code, and add a regression test for every bug fix. Say so explicitly when skipping (e.g. pure UI tweaks).
- When writing a plan, review it from the maintainer, product/UX, reliability and QA/testability perspectives and fold that feedback into the plan before presenting it.
- Dependency versions go in the version catalog (`gradle/libs.versions.toml`), not inline.
- Describe what a feature does from the code, not from README or docs, which have been wrong before.

## Multiple agents, one repo

- Several agents may be live in the same clone. Run `git status` and `git worktree list` before switching. A handoff can name a branch this checkout has already left; leave the checkout there and add a worktree. If there is uncommitted work you didn't make, use a worktree instead of switching. Stage explicit paths only.
- Create branches from the remote base: `git checkout -b <name> origin/main`.
- A receiver or service added only so an intent has a component name is not the finished feature. The handoff has to say what still will not happen.

## Shared memory — where lessons go

Every agent reads the repo; no agent reads another tool's private memory. When you learn something worth keeping, write it into the committed file below in the same change, not only into Cursor rules in your home folder, Claude memory or chat.

| Kind of lesson | Where |
|---|---|
| Durable fact or rule about this code (architecture, gotchas, conventions) | This file (keep it short) or a linked doc in `docs/` |
| Coding rules Cursor enforces | `RULE.md` and `.cursor/rules/*.mdc` — update this file's summary if they change |
| Open threads: work handed to another chat, pending decisions, unverified fixes | [docs/agents/OPEN-THREADS.md](docs/agents/OPEN-THREADS.md), dated; remove entries when resolved |
| Known bugs | [known_bugs.md](known_bugs.md) |

Before starting work that sounds like an open thread, check `OPEN-THREADS.md`, `git log` and `gh pr list --state all` to see whether it's already done.
