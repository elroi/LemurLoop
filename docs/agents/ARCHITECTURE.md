# Architecture (subsystem details)

Deep reference for LemurLoop's subsystems, split out of [AGENTS.md](../../AGENTS.md) to keep that file under Antigravity's 12,000-character per-file limit. AGENTS.md carries the layer rules and a short pointer to each subsystem below; the load-bearing pipelines, gotchas, and "when you add X, touch all of Y" checklists live here. Every AI coding agent on this repo (Cursor, Claude Code, Codex, Antigravity) reads this file — read the relevant section before touching that subsystem.

Layers under `app/src/main/java/com/elroi/lemurloop/` and the known Android-aware exceptions are in [AGENTS.md](../../AGENTS.md) under **## Architecture**; this file assumes them.

## Alarm firing pipeline (spans several files)

1. `AndroidAlarmScheduler` sets the exact system alarm, packing every alarm option into Intent extras, and enqueues `BriefingWorker` (WorkManager) to pre-generate the spoken briefing ahead of time.
2. `receiver/AlarmReceiver` copies those extras into an intent for `service/AlarmService` (foreground service: sound, vibration crescendo, briefing TTS) and reschedules repeating alarms. `BootReceiver` restores alarms after reboot.
3. `AlarmService` launches `ui/activity/AlarmActivity` (math / smile-to-dismiss, snooze). **Evasive snooze** is on-screen only: past `evasiveSnoozesBeforeMoving`, the button drifts 50 dp/s faster per extra snooze. Dismissal schedules `WakeupCheckReceiver` → `WakeupCheckActivity`; `onDestroy` schedules it too, so the check still runs when the briefing ends.

### Device smoke — firing an alarm via Room (not adb)

`AlarmService` / `AlarmReceiver` are not reliably startable from `adb` (non-exported; `BOOT_COMPLETED` denied from the shell). Prefer: update the Room alarm row → delete `alarm_pal_db-wal` and `alarm_pal_db-shm` (or force-stop and replace the main DB without a stale WAL) → launch the app → **toggle enable** so the ViewModel schedules. Do not assume a raw DB push alone is what the UI/scheduler sees.

**Layout / figurative digits smoke (2026-12-01):** for ringing-UI checks, use Edit Alarm → **Preview** (launches `AlarmActivity`) rather than shell-starting the service. When automating Settings vs alarm detail, do not confuse top-right **Save** with **Delete** — a mis-tap can wipe the Room alarm row; if that happens, restore from a pre-QA DB pull and clear WAL/SHM before relaunch.

### Adding a per-alarm option

Touches all of: `domain/model/Alarm`, `data/local/entity/AlarmEntity` + a new Room migration, the extra constant in `service/AlarmIntentExtras`, `AndroidAlarmScheduler` (put), `AlarmReceiver` (forward — easy to miss), and `AlarmService`/`AlarmActivity` (read). Mismatched extra keys fail silently (see BUG-2 in [known_bugs.md](../../known_bugs.md)); `AlarmServiceExtrasTest` pins the key constants but does not check that every hop forwards them.

Also consider **Quick Alarm create-time defaults**: if the option is mapped in `QuickAlarmFactory` / owned by `QuickAlarmSettings`, update `QuickAlarmSettings` (+ DataStore keys) and the ring section of `QuickAlarmSettingsScreen` (AlarmDetail/wizard contract — not Settings Wake-Up). Buddy / voice challenge stay hard-off on Quick; `briefingUserName` and persona picker are omitted (G2/G7).

### Creation-UI save builders are a common miss

`AlarmDetailScreen` saves through `AlarmEditorSave` in the top bar. A blank label is stored as null. An existing disabled alarm stays off; a new alarm starts on. Trash shows only when `currentAlarm != null`, so New Alarm (`alarmId` `""`) has no trash. List Undo is `AlarmListUndo`: it inserts the same id, reschedules when the alarm is enabled, and does not call `AlarmBuddyLifecycleNotifier.onAlarmSaved`.

A `copy()` that omits a field still keeps the stored value. Grep `copy(`/`Alarm(` in `AlarmDetailScreen` and `AlarmCreationWizard` when adding a field. `AlarmDetailVibrationLoadTest` and `StopwatchFigurativeHybridSurfacesTest` assert source substrings.

List delete is a swipe from either side, then a snackbar Undo. A second swipe replaces that Undo. Timer add stops at 20 timers inside `TimerViewModel`. Stopwatch Undo of the last row restores the session, then plain-deletes an untouched idle seed (null label, Idle, zero accumulated, no run start, no laps). List bottom padding is 88 dp. Review notes: [list-chrome-consistency](../product/research/list-chrome-consistency/).

### Voice challenge

"Answer out loud" answers the **math** dismissal by speech: runs only when `mathDifficulty > 0` + English locale + `RECORD_AUDIO`; toggle in the Dismissal section (decoupled from Smart Wakeup). One shared loop in `ui/activity/VoiceChallengeUi.kt` (`runSpokenMathLoop`/`toSpokenWords`/`VoicePhase`) used by both `WakeupCheckActivity` and `AlarmActivity` — don't fork it. The flag reaches the wake-up check (scheduler→`WakeupCheckReceiver`→activity), the firing alarm (`AlarmService`→`AlarmActivity` intent) and the Detail preview intent. At the firing alarm the ring is ducked while speaking/listening (`AlarmService` DUCK/UNDUCK actions driven by `VoicePhase.needsRingDucked()`) and the prompt speaks on the alarm stream (`speakAndAwait`→`USAGE_ALARM`; `speak()` keeps the briefing on media). Gotcha: the challenge must use a `voice_challenge_*` utterance id — only `briefing_utterance` may fire `TextToSpeechManager.onSpeechCompleted`, or speaking the question trips the briefing-complete path and self-dismisses the alarm.

## Database

Room `AppDatabase` (currently version 32, `exportSchema = false`). `MIGRATION_30_31` creates the `reminders` table; `MIGRATION_31_32` adds `lastScheduledEpochMillis`. Migrations are `MIGRATION_x_y` vals in `data/local/AppDatabase.kt`, registered in `di/AppModule.kt` `addMigrations(...)`. Bump the version, add the migration, and register it — all three. Trust this version number only after checking the `@Database` annotation; the line has gone stale before. Two branches each adding a migration can collide on the same number (timer cues and voice challenge both used 27, crashing on-device with an identity-hash mismatch); on merge, renumber one to the next free version rather than redefining the taken one.

## Reminders

Not alarm rows. No `AlarmService`, and the scheduler never calls `setAlarmClock`. Spec: [docs/superpowers/specs/2026-12-09-reminder-design.md](../superpowers/specs/2026-12-09-reminder-design.md).

**Save and arm.** Editor save runs `ReminderEditorSave.prepare`, then `ReminderArming.saveAndArm`. Prepare clears repeat fields the current mode does not use and resets the every-N-hours anchor. The occurrence calculator ignores leftover fields either way. Room upsert runs first; `AndroidReminderScheduler.schedule` runs only after Room returns the id. If the reminder is disabled, or there is no next occurrence, arming cancels the trigger and clears `lastScheduledEpochMillis`.

**Scheduler.** `setExactAndAllowWhileIdle` when exact alarms are allowed, otherwise `setAndAllowWhileIdle`. The PendingIntent targets `ReminderReceiver` with data `lemurloop://reminder/<id>`. Extras carry the id only; the receiver loads the row.

**Receiver.** `ReminderReceiver` is not exported. On fire, `ReminderFireHandler` reschedules first (a one-shot is disabled) and then presents. `ReminderReconciler` runs on boot, time change, and app start, and does not start the ring service.

**Surfaces.** `ReminderAlertPlanner`: Low is a shade notification (`presentLow`; channel-default sound, and a per-reminder `soundUri` is ignored). Medium is the banner activity (`ReminderAlertActivity`). High is the fullscreen activity (`ReminderFullscreenActivity`). Medium and High play a short one-shot through `ReminderRingService` (not exported, and not an alarm-length loop). When that one-shot ends, the leftover notification stays a heads-up (`lingerAfterCue`). `reminder_alert_quiet` is only the competing alarm/timer launch, not the end of a normal cue. While LemurLoop's own UI is in front, the system does not peek that heads-up, so Medium opens the banner activity in that case only. Notifications off means no surface. An alarm or timer already ringing means shade only, with no audio.

**List and editor.** Routes in `Screen.kt`: `reminders`, `reminder_new`, `reminder_edit/{id}` with a non-null `Long`, and `reminder_about_priority`. Entry is the Reminders tab add button. The Alarms speed dial creates alarms only. The list is ordered by `createdAtEpochMillis` descending.

### Device smoke (list and editor)

`ReminderReceiver`, `ReminderRingService`, `ReminderAlertActivity`, and `ReminderFullscreenActivity` are **non-exported**. Do not start them from `adb`.

1. Open the Reminders tab. The title is Reminders. The add button opens a new reminder.
2. **Add reminder** → set a title → change **Repeat** (for example Weekly) → **Save reminder**.
3. The new row is at the top. If the list restored a lower scroll position, scroll up. The summary matches the mode you saved.
4. Open that row. Edit reminder still shows the title and the repeat mode.
5. **About priority**, then **Back**. Back returns to the editor. Low is shade, Medium is a banner, High is fullscreen.
6. If notifications are already off, the list and the editor show "Won't alert — notifications are off". Do not turn notifications off just to see that line.
7. If a Low row titled **Probe** is in the list, leave it.

**Seen (SM-S928B, 2026-12-10, `installDebug` of `85f6f71`):** steps 1–5 with title DocsWalk and Repeat Weekly. The row read "Weekly at 9:00 AM". Notifications were granted, so the won't-alert line was absent. Probe stayed ("Once at 5:10 PM"). Samsung still mutes notification-stream playback while the app is backgrounded; leave that alone. This walk does not fire a reminder.

**Seen (SM-S928B, 2026-12-13):** Locked High. A High once-reminder fired while the keyguard was locked, and `ReminderFullscreenActivity` showed over the lock screen. The founder confirmed the full-screen alert. Record the focused window while that activity is still resumed. A screenshot after it closes shows the lock screen. A UI dump on the lock screen can tap the activity closed and then dismiss the keyguard.

## Timers

Not alarm rows; no `AlarmService`. Spec: [docs/superpowers/specs/2026-11-12-timer-design.md](../superpowers/specs/2026-11-12-timer-design.md). Device QA: [docs/agents/MANUAL-DEVICE-QA.md](MANUAL-DEVICE-QA.md).

**Device smoke (timer ring / figurative):** `TimerRingActivity` and `TimerRingService` are **non-exported** — `adb shell am start` / `start-foreground-service` from the shell is denied (same class of failure as `AlarmService` / `AlarmReceiver`). Prefer: force-stop → push a Room `timers` row with `phase=Ringing` (and a label) into `alarm_pal_db` → delete `alarm_pal_db-wal` and `alarm_pal_db-shm` → launch the app → open the **Timer** tab so the ring UI can surface. Do not temporarily set `android:exported="true"` for smoke. Evidence pattern: primary `tmp/timer-ring-figurative/` (2026-12-03 SM-S928B).

## Stopwatch

Multi-row elapsed stopwatches on the Stopwatch home tab (list + thin detail). Specs: [docs/superpowers/specs/2026-12-01-multi-stopwatch-design.md](../superpowers/specs/2026-12-01-multi-stopwatch-design.md) (gates A1–D1); V1 singleton history in [2026-11-30-stopwatch-design.md](../superpowers/specs/2026-11-30-stopwatch-design.md).

- Domain: `domain/stopwatch` (`StopwatchTransitions` preserve `id`+`label`, id-scoped `StopwatchController` Mutex singleton, pure `StopwatchShadePolicy`). Do **not** extend `CountdownTimer`.
- Persistence: Room `stopwatch_session` multi-row (`id` AUTOINCREMENT, nullable `label`, `ORDER BY id ASC` — no `sortOrder`); laps in one `TEXT` column via `StopwatchLapCodec`. Always ≥1 row: `ensureSeeded` / `deleteAndReseedIfLast` / wipe+boot `replaceAllWithIdleSeed` (Gate **D1**). DataStore `stopwatch_settings` (`keepScreenOn` default true).
- Shade (shared notification id **223** / channel `stopwatch_session`): FGS if **any** Running (`StopwatchSessionService`, type **`specialUse`**, never `dataSync`, prefer `START_NOT_STICKY`); plain ongoing if only Paused; cancel if all Idle. Actions + live chronometer only when **exactly one** non-idle (target id via data URI `lemurloop://stopwatch/action/{pause|resume|lap|reset}/{id}`). Gate **B1:** ≥2 non-idle → status-only **counts + labels** (no multi elapsed). Soft restore on next app/tab open — no background self-revive.
- Boot (G3): `BOOT_COMPLETED` → `StopwatchBootClearCoordinator` clears when `BOOT_COUNT` changes (or first handle within ~2 min uptime) via `replaceAllWithIdleSeed` (one idle unnamed); same-boot / long-uptime redelivery after force-stop skips clear so Soft restore survives; `TIME_SET` → refresh Running notification `when` only (never clear). Monotonic invalid `runStarted > now` → Idle on read/reconcile for that row.
- **Boot action string gotcha:** do **not** use `Intent.ACTION_TIME_SET` — that symbol is unresolved on this SDK. Match timers: `TimerClockEvents.TIME_SET` (`"android.intent.action.TIME_SET"`), which is what `BootReceiver`’s manifest filter already listens for.
- UI: `HomeDestination.Stopwatch` list with inline transport controls + Add; Gate **A1** detail route `stopwatch/{stopwatchId}` for rename / full laps / delete (missing id pops to list); deep link / notif content → list tab, not a specific id. Shared frame tick while tab visible and **any** Running; keep-screen-on = setting ∧ any Running. Deep link mirrors Timer (`StopwatchIntents` + MainActivity nonce + MainScreen).

### Device smoke (multi)

1. Two Running → B1 shade (counts+labels, no actions); pause one → single non-idle keeps actions + chronometer if Running.
2. Kill app while Running → reopen Soft-restores those rows + shade; same-boot `BOOT_COMPLETED` after force-stop must **not** wipe.
3. Reboot → one idle unnamed seed; change device time while any Running → sessions stay, chronometer `when` refreshes.
4. Settings wipe → one idle unnamed card (D1).
5. Deny `POST_NOTIFICATIONS` → in-app still works (degraded shade).
6. Hebrew locale → digits LTR; keep-screen-on toggle off while any Running → screen can sleep.

**Device smoke lessons** (SM-S928B, 2026-11-30):

- JVM green does not prove Soft restore. After `am force-stop`, probe Room `stopwatch_session` **and** `BootReceiver` logcat before trusting Idle UI.
- Soft failure signature: DB still `Running`, reopen shows Idle/`Start`, log `Restoring scheduled work for …BOOT_COMPLETED` then clear. Fix path is `StopwatchBootClearCoordinator` (not “Room lost the row”).
- `StopwatchActionReceiver` is `exported=false` — shell `am broadcast` of pause/resume does nothing; drive controls from UI (or notification actions).
- Wall-clock change: use `adb shell cmd alarm set-time <epochMs>` (disable `auto_time` first). Shell cannot send protected `TIME_SET`.
- Wireless ADB often drops across reboot; reconnect before judging reboot → Idle.
- Denied `POST_NOTIFICATIONS`: in-app must still run; FGS shade may still appear — “degraded” mainly means no plain **Paused** ongoing.

## Briefing (spoken wake-up summary)

`domain/generator/BriefingGenerator` gathers weather, calendar, and fact inputs. For English, `EnglishBriefing` builds the factual lines locally. Gemini can supply the opening and closing through a two-line contract. Missing or malformed responses use the character's built-in lines, which rotate by local date. The English Gemini request excludes the assembled briefing facts and recipient name. Other languages use their existing draft and enhancement path. Playback uses `GoogleCloudTtsEngine` persona voices when cloud speech is enabled and a valid key exists. The fallback is Android on-device Text-to-Speech (TTS) through `TextToSpeechManager`.

**English cloud voices.** `CloudPersonaVoiceConfig` maps the four stable persona identifiers to distinct Google Cloud TTS speakers. English audition profiles pass the selected speaking rate and omit pitch to use the speaker's default. The preview cache key includes the effective speaker, profile version, language, rate, pitch, and sample text. Resolve the profile once before computing the key and requesting audio so that a random Surprise choice cannot put another speaker's audio under that key. The app uses the Cloud Text-to-Speech key in Settings. See the [cast decision and device results](../design/ai-voice-personas/ENGLISH-CAST-DECISION.md).

**One persona per full briefing.** `BriefingGenerator.prepareBriefing` returns a `PreparedBriefing` containing the script and one concrete persona. Surprise is resolved once while the request snapshot is created; the prepared persona is saved beside the cached script and reused for cloud synthesis, cloud playback, and Android on-device fallback. Never resolve Surprise again inside `CloudPersonaVoiceConfig` or a playback engine. `BriefingWorker` refreshes the prepared briefing for an upcoming occurrence, so a later occurrence can choose again; `AlarmService` consumes that refreshed cache for the matching script and voice. Fixed per-alarm and global personas remain fixed. The Settings full-briefing preview deliberately refreshes its prepared briefing, while a cache hit must return the cached persona with the cached script.

**Voice playback health.** Intelligence Health's Artificial Intelligence (AI) Voice entry is independent from AI Brain and represents the latest *full briefing playback attempt*, not script generation or audio synthesis. `FullBriefingPlayback` starts a run as pending, reports Cloud only after the cloud player completes, reports On-device only after Android Text-to-Speech (TTS) calls `onDone`, and reports Failed when neither engine completes. Both `AlarmService` dismissal and the Settings full-briefing preview use this runner. A run identifier prevents an older completion from overwriting a newer run. Short voice auditions, cached/synthesized files, and writing success do not change playback health.

**Verified alarm paths (SM-S928B, 2026-12-21–22).** A locked online one-shot reused its prepared Surprise choice, Calm Oddball (`ZEN`), through cloud playback and finished with AI Voice → Cloud. A later locked occurrence made a fresh Surprise choice, No-Nonsense Coach (`COACH`); after preparation, LemurLoop alone was denied network access while Cloud TTS remained enabled. Cloud synthesis failed with `UnknownHostException`, Android on-device TTS applied `en-gb-x-gba-local` with the Coach rate and pitch, `onDone` completed, and AI Voice changed to On-device while AI Brain remained `ok`. Both full-briefing runners reached their completion callback and stopped naturally. The local evidence is worktree-only under `tmp/english-briefing-qa/`; preserve it before any worktree teardown.

**Briefing inputs and cache.** The alarm row can override the persona. `BriefingGenerator` still reads the global `AlarmDefaults` for fact selections, greeting name, and prompt customization. The briefing cache has one slot. English entries require a versioned key tied to the same request snapshot, including the day, alarm, persona, calendar permission, and content settings. A calendar lookup without permission yields unavailable in English. Keep the rendered date and key in the same snapshot to prevent a pre-generated script from the previous day being reused after midnight.

**Weather city and calendar access.** Morning Experience exposes a manual weather city and optional device location. Automatic lookup uses a recent Android location fix when available, then falls back to the saved city. An empty city with no device fix produces a setup message. Use the resolved city in the English briefing cache key so a cached forecast cannot appear under a different city or temperature unit. The calendar inclusion switch records the user's preference. Android calendar permission is checked independently and can be restored via the link beside the switch.

**`AlarmDefaults()` ≠ unset `alarmDefaultsFlow`:** data-class default `mathProblemCount = 1`, flow fallback `?: 3`. Tests that assert against the constructor are a silent false green; pin **literal flow fallbacks** as the oracle.

## Quick Alarm

FAB speed-dial → `QuickAlarmBottomSheet` (duration only today) → `AlarmViewModel.createQuickAlarm` → `QuickAlarmFactory` → insert/schedule. Buddy and voice challenge stay hard-off.

**Defaults work:** plan + fan-out corpus under [docs/product/research/quick-alarm-defaults/](../product/research/quick-alarm-defaults/). Gates locked 2026-12-08: dedicated DataStore (not `SettingsManager`); sheet UX + separate create-time ring profile; no Quick persona picker in v1; factory-fresh defaults. PR0 (#68), PR1 (#69), and PR2 (ring UI on `QuickAlarmSettingsScreen`) shipped.

**Gotchas when adding Quick defaults / seeding the pad:**
- Do **not** clone Settings Wake-Up as the ring control template — it omits briefing/smart-wakeup and has snooze/`aiPersonaSurprise`/`PULSE`/Silent traps. Prefer **AlarmDetail / wizard**.
- Timer-style `repository.get()` then `update(copy)` races; text fields need atomic `dataStore.edit` transforms + commit-on-blur (not normalize-on-keystroke).
- Seeding `QuickAlarmDuration` via presets/`withPresetTotalMinutes` activates backspace bugs (`00h 80m`, bad `digitCount`). Prefill plans must Modify `QuickAlarmDuration` + tests (clear-to-Empty from seed).
- Settings: Help & System section id `"HELP"` ≠ `Screen.Help`; sub-screen nav lambdas must not default to `{}` (silent no-op); search needs title **and** description label branches.
- `AlarmDetailScreen` edit load must assign `vibrationPattern` / `vibrationCrescendoStartGapSeconds` from the row (`AlarmDetailVibrationLoadTest`); omit → Save overwrites with general defaults (PR0 hygiene).
- On-device briefing `ttsManager.speak` must pass alarm persona via `resolveOnDeviceTtsPersona()` (`AlarmServiceOnDeviceTtsPersonaTest`); one-arg speak falls back to general AlarmDefaults (PR0).

## Lemur chat (conversational alarm creation)

`LemurChatViewModel` streams Gemini replies using prompts from `domain/chat/LemurChatPrompts`; `LemurChatParser` extracts visible text plus an `AlarmProposal` block from model output (with a repair turn on malformed output). The alarm draft lives in the singleton `domain/creation/AlarmCreationSessionStore`, shared across three creation entry points — Chat (`LemurChatScreen`), Wizard (`AlarmCreationWizard`) and Detailed (`AlarmDetailScreen`) — all reached from `NewAlarmBottomSheet`. Chat transcripts stay in the ViewModel. Design history: [.cursor/plans/](../../.cursor/plans/).

## Buddy accountability

`domain/manager/AccountabilityManager` sends SMS (opt-in via 4-digit code handled by `SmsOptInReceiver`). Lifecycle texts (alarm saved, schedule changed, dismissed, overslept) come from `domain/buddy` (`AlarmBuddyLifecycleNotifier`, `BuddySmsTemplates`, `BuddyAlarmMaterialChange`). SMS send goes through injectable `SmsSender`; failures post Toast via `MainThreadPoster` (production: main looper) — see BUG-5 in [known_bugs.md](../../known_bugs.md) and `AccountabilityManagerTest`.

## Feature status

- **Sleep tracking is not implemented yet.** `SleepTrackingService` and a placeholder start/stop `SleepTrackingScreen` exist, but the README's feature list overstates it.
- BUG-2 and BUG-4 in [known_bugs.md](../../known_bugs.md) are device-verified (2026-11-30). BUG-5 Toast-on-exception catch is JVM-locked via `SmsSender`/`MainThreadPoster` + `AccountabilityManagerTest` (2026-12-01).
