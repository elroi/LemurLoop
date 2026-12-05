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

- `local.properties`: `GEMINI_API_KEY`, `CLOUD_TTS_API_KEY` — injected into `BuildConfig.DEV_*` for **debug builds only** (release stays empty). Keys can also be pasted in Settings → Intelligence → API Credentials. A new git worktree does not contain this file — **copy** it from the primary checkout (`cp`, never `ln -s`). Symlinking can destroy the primary file if `cd` into the worktree fails and `ln -sf … local.properties` runs in the wrong directory (self-symlink). Guard: `test -d "$WT" && test -f "$SRC" && test ! -L "$SRC"` then `cp "$SRC" "$WT/local.properties"`; after, `test ! -L local.properties` and expect a few hundred bytes (not ~40). Without it, Gradle fails with `SDK location not found`. The first Gradle run in that worktree needs network; `--offline` cannot resolve plugins until a networked run has succeeded.
- `app/src/google-services.json`: optional. The Google Services plugin is applied only when this file exists, so builds and CI work without it. Its `package_name` must be `com.elroi.lemurloop` (the legacy `com.elroi.alarmpal` client alone won't initialize). Gemini chat and Cloud Text-to-Speech (TTS) do not need Firebase.
- `.signing.properties` + `lemurloop.jks`: release signing.
- **Google Play developer verification:** `com.elroi.lemurloop` and its signing key are registered (verified March 2026, for the 2026-09-30 deadline). The Android developer verification page, showing Registered, is the source of truth. Console inbox items do not auto-dismiss. Register separately only for APKs outside Play.
- Gemini and Cloud TTS use **separate keys, often in separate Google Cloud projects**. A TTS 403 `BILLING_DISABLED` names the project number that actually received the call — compare it to the billed project. The "AI Voice ok" chip in Intelligence Health mirrors the AI Brain status and does not prove TTS works. See [docs/GOOGLE-GEMINI-AND-TTS-API-KEYS.md](docs/GOOGLE-GEMINI-AND-TTS-API-KEYS.md).

## Architecture

Layers under `app/src/main/java/com/elroi/lemurloop/`:

- `domain` defines models, repository interfaces (`domain/repository`, `domain/scheduler`) and business logic; `data` implements those interfaces (Room DAOs/entities, `AndroidAlarmScheduler`, `GoogleCloudTtsEngine`).
- `ui` ViewModels should depend on `domain` only. `service` / `receiver` depend on `domain`, never on `ui`. `di/AppModule.kt` is wiring only.
- Known exception: many `domain/manager/*` classes are Android-aware (`SettingsManager` owns DataStore directly; `GeminiManager`, `TextToSpeechManager`, `CalendarManager` use platform APIs). [docs/REFACTORING_PLAN.md](docs/REFACTORING_PLAN.md) tracks moving persistence into `data`; parts of that plan (the wipe and diagnostic-log repositories) are already done, so check the code before trusting the exceptions list in RULE.md.

Subsystem pipelines, per-subsystem gotchas, and the "when you add X, touch all of Y" checklists live in **[docs/agents/ARCHITECTURE.md](docs/agents/ARCHITECTURE.md)** — read the relevant section there before touching that subsystem. It covers:

- **Alarm firing pipeline** — scheduler → receiver → service → activity; evasive snooze; the wake-up check.
- **Adding a per-alarm option** — the files every option touches (mismatched extra keys fail silently, BUG-2).
- **Creation-UI save builders** — the `copy(...)`/`Alarm(...)` sites that silently keep stored values when a field is dropped.
- **Voice challenge** ("answer out loud") — shared `VoiceChallengeUi.kt` loop, ring ducking, and the `voice_challenge_*` vs `briefing_utterance` self-dismiss gotcha.
- **Database** — Room `AppDatabase` (version 29); bump + add migration + register all three; the colliding-migration-number lesson.
- **Timers**, **Stopwatch**, **Briefing**, **Lemur chat**, **Buddy accountability**, and **Feature status** (sleep tracking is not implemented; BUG-2 and BUG-4 device-verified 2026-11-30; BUG-5 Toast-on-exception catch JVM-locked 2026-12-01 — see [known_bugs.md](known_bugs.md)). Stopwatch Soft restore must survive same-boot `BOOT_COMPLETED` redelivery after force-stop — see [ARCHITECTURE.md](docs/agents/ARCHITECTURE.md) Stopwatch (G3 + Device smoke lessons). For on-device alarm fires, prefer Room row + clear WAL/SHM + UI toggle-enable over adb-starting `AlarmService`/`AlarmReceiver` — see [ARCHITECTURE.md](docs/agents/ARCHITECTURE.md) Alarm firing (Device smoke).
- **Figurative lemur digits:** Phase 1–3 merged (PRs #41–#43). Art cemented in [docs/design/lemur-figurative-digits/thumbnails/selected/](docs/design/lemur-figurative-digits/thumbnails/selected/) (`LOCKED.md`). Period = **AM + PM marks only** (no M). Alarm Layout A Default baselines **118.sp / 54.sp**; Settings Compact/Default/Large size step + flag **default ON** (founder accept 2026-12-02; `FigurativeDigitsConfig.DEFAULT_ENABLED`). Cute faces muddy at ~64.sp — use `FigurativeDigitSizes` roles + typed dp clamp (LESSONS “Size scale”). Figurative ON → alarm + timer **focus/list**; timer **keypad creation** (hero, digit keys, presets) stays plain Text. Stopwatch `.cc` Option 2 shipped + ~60 Hz measured keep-as-is (detail hybrid `StopwatchFocus`; **list hybrid** reuses `TimerList` 40.sp — founder OK 2026-12-05; laps/shade plain; SPEC). Human D1 closed 2026-12-02. Fork 2 parked (`thumbnails/fork2/`). **Do not judge product art from `gate/glance-gate.html` / `thumbnails/v1`** (old SVG; not shipped). `TimerRingActivity` ring digits grafted (founder OK 2026-12-03): static `00:00:00` via `TimerDigits` + `TimerFocus`. No separate negative/dark glyph set — mono + tint (LESSONS). Timer-ring smoke: Room `Ringing` + clear WAL/SHM + open Timer tab — not `am start` (non-exported) — [ARCHITECTURE.md](docs/agents/ARCHITECTURE.md) Timers. Lessons: [LESSONS.md](docs/design/lemur-figurative-digits/LESSONS.md). Research: [figurative-digit-sizes](docs/product/research/figurative-digit-sizes/), [lemur-figurative-digits](docs/product/research/lemur-figurative-digits/README.md). Alarm smoke: Preview; Edit **Delete** ≠ Settings **Save** — [ARCHITECTURE.md](docs/agents/ARCHITECTURE.md). No unpicked drafts without OK.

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
- After `git worktree add`, **copy** (do not symlink) `local.properties` into the new tree — see Local setup.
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
