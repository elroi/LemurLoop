---
agent: cursor-kimi
model: kimi-k3-max
stage: 1
task_id: xtreme-stopwatch-plan
date: 2026-11-30
baseline_commit: b499b3bb87532c36f97492d81aa8eafeb883f338
independence: confirmed
inputs_consulted:
  - tmp/.multi-agent-convergence-protocol.md (the staged protocol file)
  - app/src/main/java/com/elroi/lemurloop/data/local/AppDatabase.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/Converters.kt
  - app/src/main/java/com/elroi/lemurloop/di/AppModule.kt (grep excerpt: addMigrations, TimerDataWiper/AppDataRepository providers)
  - app/src/main/java/com/elroi/lemurloop/receiver/BootReceiver.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerSchedulePlan.kt (grep excerpt: TimerClockEvents)
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerBootReconciler.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/CountdownTimer.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerRingSession.kt / TimerRingPorts.kt / TimerVoiceCueNotification.kt (grep excerpts: notification IDs)
  - app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsSearch.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/TimerDataWiper.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/AppDataRepositoryImpl.kt (grep excerpt)
  - app/src/main/java/com/elroi/lemurloop/data/repository/TimerSettingsRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/service/AlarmService.kt / TimerRingService.kt / TimerVoiceCueService.kt / SleepTrackingService.kt (grep excerpts: startForeground, channels, IDs)
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/HomeTab.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/Screen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/TimerViewModel.kt (excerpt: 250 ms tick)
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerControls.kt (KeepTimerScreenOn, TimerDigits)
  - app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsSearchLabels.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsScreen.kt (grep excerpt: OpenSubScreen wiring)
  - app/src/test/java/com/elroi/lemurloop/ui/navigation/HomeTabsTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/screen/settings/SettingsSubScreenRoutesTest.kt
  - app/src/main/AndroidManifest.xml
  - app/src/main/res/xml/backup_rules.xml
  - gradle/libs.versions.toml (grep: no kotlinx-serialization/gson/moshi, no Robolectric)
  - docs/agents/ARCHITECTURE.md (grep excerpt: Database section)
  - docs/HEBREW-TRANSLATION-GLOSSARY.md (grep: Stopwatch entry)
  - AGENTS.md (workspace rules)
  - NOTE: grep result listings surfaced the *paths* of docs/product/research/timer-voice-cues/timer-voice-cues-s1-*.md (a different task). Contents were never opened; no file matching *-s1-* for this task exists yet and none was read.
---

# Stage 1 pass: Xtreme-style Stopwatch plan review

## Recommendation

**Adopt with amendments.** The plan's architecture is faithful to verified repository patterns (pure-domain transitions + thin reconciler, per-feature DataStore settings, per-feature data wiper, single-row Room persistence, named `HomeTabRoute` slots), and every factual claim I could check in the design/plan about the codebase is accurate. But the plan ships four soft or missing locks that will be improvised at execution time — the most serious being that the chosen foreground service (FGS) type `dataSync` collides with the locked "sticky while Running **or Paused**" behavior on Android 15 devices: the plan never accounts for the `dataSync` time budget, and Paused burns it for free. None of the amendments changes the product locks; they lock mechanisms the plan left open.

## Reasoning — what I verified in the baseline

All `[verified]` items were checked against commit `b499b3b` (the checked-out HEAD; tree clean except `tmp/`).

| Claim in design/plan | Verdict |
|---|---|
| `AppDatabase` is version 28; timer table added at 25→26; migrations are vals in `AppDatabase.kt` | [verified] `version = 28`, `MIGRATION_6_7` … `MIGRATION_27_28` all present |
| Register migration "in all three places" | [verified — partially wrong] Only **two** code places exist: the `MIGRATION_x_y` val in `AppDatabase.kt` and `addMigrations(...)` in `di/AppModule.kt`. Grep of `app/src/test` finds **no** migration test helper. ARCHITECTURE.md's "all three" means *bump + add + register*, not three registration sites. Harmless, but an executor will hunt for a third site that doesn't exist. |
| Stopwatch tab is currently an "Unavailable" shell | [verified] `HomeTab.kt:40` maps the Stopwatch tab to `HomeDestination.Unavailable`; nav graph passes `alarmList = {}`; `FeatureUnavailableScreen` renders |
| `HomeTabRoute` uses named slots; trailing-lambda hazard | [verified] `LemurLoopNavGraph.kt:215-231` — slots `timer`, `alarmList` (alarmList is last *by design*, comment at line 220). Design's "named `stopwatch` slot" instruction is correct and necessary. |
| `HomeTabsTest` pins destinations and must be updated | [verified] `HomeTabsTest.kt:44` asserts `HomeDestination.Unavailable` for index 2 and `homeTabs.size == 4` |
| Notification IDs 111 / timer ring / finished / voice cue / sleep must not be collided | [verified] In use: `111` (AlarmService), `221` timer ring, `220` timer finished, `222` timer voice cue, `2` (SleepTrackingService `startForeground(2, …)`). Design's exclusion list is accurate but **never picks an ID** — see F8. |
| FGS type `dataSync` already permitted | [verified] `AndroidManifest.xml:14` `FOREGROUND_SERVICE_DATA_SYNC`; precedent: `SleepTrackingService` is `foregroundServiceType="dataSync"` (line 124). Alarm/timer services use `mediaPlayback`. |
| Wipe path sits next to `TimerDataWiper` | [verified] `TimerDataWiper.wipe()` cancels/schedules/clears timers+settings; `AppDataRepositoryImpl.wipeAll()` calls it. Extending it (or adding a sibling `StopwatchDataWiper`) matches the pattern. |
| Settings search needs registry + labels + sub-screen branch | [verified, and incomplete in the plan] Full chain in code: `SettingSearchItem` in `SettingsSearchRegistry.allItems` → `SettingsSearchLabels.titleRes/descriptionRes` → `SettingsSubScreen` enum entry → `settingsSubScreen(route)` branch → `SettingsScreen` `OpenSubScreen` `when` branch + a new `onNavigateTo…` callback param → nav-graph route. `SettingsSubScreenRoutesTest.everySubScreenRoute_isHandled` fails on `null` from `settingsSubScreen`. The plan's file map names only the registry/labels/test — the enum, the `SettingsScreen` callback, and the event-branch wiring are unlisted (F6). |
| Timer settings as DataStore precedent, not on `SettingsManager` | [verified] `TimerSettingsRepositoryImpl` wraps a preferences DataStore with `keep_screen_on` defaulting to `true` — the design's `stopwatch_settings` mirrors it exactly. |
| Keep-screen-on and LTR digits have in-repo precedents | [verified] `TimerControls.kt`: `KeepTimerScreenOn(enabled)` composable (zero-size `AndroidView` with `keepScreenOn = true`) and `TimerDigits` forcing `LayoutDirection.Ltr`. The plan never names them; both should be reused/generalized rather than reinvented (F10). |
| Glossary already has Stopwatch = סטופר | [verified] `docs/HEBREW-TRANSLATION-GLOSSARY.md:17` |
| Do not extend `CountdownTimer` | [verified sound] `CountdownTimer` is countdown-shaped (`endsAtEpochMillis`, `pausedRemainingMillis`, wall-clock). The design's monotonic `elapsedRealtime` session is a genuinely different time model; a separate package is right. |
| Timer tick is 250 ms | [verified] `TimerViewModel.kt:69` `delay(250)` — relevant to F4. |
| No boot-count infra exists today | [verified] grep for `bootCount|BOOT_COMPLETED` in `app/src/main` finds only `BootReceiver` (BOOT_COMPLETED/TIME_SET) and `TimerClockEvents`. The design's `bootCount` field has no existing source — see F2. |
| No JSON serializer on the classpath | [verified] `gradle/libs.versions.toml` has no kotlinx-serialization/gson/moshi; `Converters.kt` only handles `LocalDateTime`. Relevant to F3. |
| No Robolectric | [verified] catalog has JUnit/androidx-junit/espresso/mockk only. "Unit-test repository where JVM-friendly" (Task 2) in practice means pure-domain tests only — Room DAO code cannot be JVM-tested today. |
| Backup includes the database | [verified] `backup_rules.xml` includes `domain="database" path="."` — a session row can be restored onto another device/install. Amplifies F2. |
| `BootReceiver` fires on BOOT_COMPLETED **and** TIME_SET | [verified] manifest intent-filter + `TimerClockEvents.reconciles()` returns true for both. Stopwatch clear must hang off the `restoreAlarms`-style BOOT_COMPLETED-only branch, never the timer branch — see F11. |

## Findings (ordered by severity)

### F1 — HIGH: `dataSync` FGS × "sticky while Paused" collides with the Android 15 `dataSync` time budget `[unverified — platform behavior, not repo-checkable]`

`targetSdk` is 35 (per AGENTS.md). On Android 15, `dataSync` foreground services are subject to a per-24-hour runtime budget (≈6 hours), after which the system calls `Service.onTimeout` and stops the service. The design keeps the FGS alive for the *entire* Running-or-Paused session — including hours paused in the shade. Concrete failure: user starts the stopwatch at 09:00, pauses for long stretches, accumulates >6 h of FGS uptime by evening → system kills the service → the ongoing notification disappears while the session is still "Running", silently breaking the locked sticky-notification guarantee with no designed handling (`onTimeout` is not mentioned anywhere in design or plan). Neither the design's Risks nor the plan's hardening list mentions the budget — "Play FGS policy if `dataSync` is challenged" is a different, store-review concern.

Amendment options (pick one, lock it):
- **(a)** Keep FGS only while **Running**; while Paused, stop the FGS and post a *plain* ongoing notification (NotificationManager persists those across process death — it is FGS notifications that are removed when the process dies). Budget exposure drops to actual running hours. This is a mechanism tweak, not a product-lock change: the shade still shows the sticky Paused notification.
- **(b)** Keep the lock as-is and implement `onTimeout` → persist session, re-post notification as non-FGS, and document the >6 h/day degradation. Weaker.
- Also note: a stopwatch arguably needs no FGS at all (elapsed time is computed lazily from `elapsedRealtime`; the shade chronometer is system-rendered) — Approach 1's "dedicated FGS" is a lock, so I do not push this, but (a) captures most of the benefit within the lock.

### F2 — HIGH: `bootCount` has no specified source, and the fallback math fails exactly when uptime is short `[repo facts verified; platform reliability unverified]`

The design stores `bootCount` on the session and clears on mismatch, but no boot-count mechanism exists in the repo and neither document says where the value comes from. The usual source (`Settings.Global.BOOT_COUNT`) is not part of the documented SDK surface and behaves inconsistently across OEMs (can be absent/zero). This matters because the naive fallback — "stored `runStartedElapsedRealtime` ≤ current `elapsedRealtime()` ⇒ same boot" — is wrong for short uptimes. Concrete failure: device booted 60 s ago, stopwatch started at t=30 s, reboot, process-start reconcile at t=120 s → stored 30 000 ≤ 120 000 looks "valid" → session restored with 90 s of phantom elapsed time from the previous boot. Backup/restore (`backup_rules.xml` includes the database) creates the same shape across devices. Amendment: lock (1) the boot-count source, (2) the policy when it is unreadable (recommend: treat as "unknown" → rely on `BOOT_COMPLETED` clear only, and *also* store a wall-clock timestamp to detect absurd restores), and (3) the rule that an unreadable boot count never *keeps* a Running session across a suspected reboot.

### F3 — MEDIUM: "Laps stored as JSON string or TypeConverter list" — no serializer exists; soft optionality `[verified]`

No serialization library is on the classpath and the repo rule is that new dependencies go through the version catalog deliberately. Hand-rolled delimited encoding of laps is fragile; adding kotlinx-serialization for one column is heavy. With a hard cap of 200 laps, the clean Room shape is a child table `stopwatch_lap` (`sessionId` fixed 1, `lapNumber`, `splitMillis`, `totalMillis`, ordered query). Amendment: replace the JSON column with the child table, *or* explicitly add `kotlinx-serialization-json` to `libs.versions.toml` — but lock one. (This also affects the migration SQL, which the plan leaves to the executor.)

### F4 — MEDIUM: tick rate is soft optionality, and both offered values break the centisecond display `[verified]`

Plan Task 4: "tick ~100ms while Running (or 250ms if matching timer)". Timer ticks at 250 ms `[verified TimerViewModel.kt:69]`. At a 100 ms tick the displayed time advances in 0.10 s steps, so the 1/100 s ones digit is frozen at 0; at 250 ms both centisecond digits stutter. A stopwatch whose last digit never changes reads as broken — this is the feature's centerpiece. Amendment: lock the tick at ~30–33 ms (or Choreographer frame-sync) *only while the tab is visible and phase is Running*; no tick when Paused/Idle/backgrounded (shade chronometer needs no app-side ticking).

### F5 — MEDIUM: process-death restore of the sticky notification has no specified mechanism `[verified as absence]`

The design locks "survive process death" and the smoke list includes "kill while Running → restore", but neither document says *who* re-posts the notification: `START_STICKY` + null-intent rebuild from Room? An `Application.onCreate` reconcile that restarts the FGS when the session is Running/Paused and the boot matches? The design's boot/process-start line only covers the *clear* path. Concrete failure if left soft: implementer returns `START_NOT_STICKY`; process death while Running removes the FGS notification (system behavior) and nothing re-posts it until the user reopens the app — the locked guarantee fails in exactly the scenario the smoke test names. Amendment: lock the restart strategy and the null-intent rebuild path in the plan, plus a unit test for the rebuild decision (pure function of persisted session + boot state).

### F6 — MEDIUM-LOW: settings sub-screen wiring checklist is incomplete `[verified]`

Per the verified chain above, `stopwatch_settings` requires six coordinated edits (registry → labels ×2 → `SettingsSubScreen` enum → `settingsSubScreen` branch → `SettingsScreen` `OpenSubScreen` branch + new callback → nav route), plus label strings ×3 locales. The plan's file map lists only registry/labels/test. `SettingsSubScreenRoutesTest` will catch a missing branch, but the `SettingsScreen` callback plumbing is a silent miss until manual QA. Amendment: paste the six-step checklist into Task 4.

### F7 — LOW: "register the migration in all three places" mis-specifies the repo `[verified]`

Two code places exist (val + `addMigrations`); no test helper lists migrations. Reword to "bump to 29, add `MIGRATION_28_29`, register in `AppModule.addMigrations`" so the executor doesn't search for a phantom third site.

### F8 — LOW: notification ID never chosen `[verified]`

Occupied: 2, 111, 220, 221, 222. The plan should lock a concrete constant (e.g. `230`) colocated with a `StopwatchNotification` object in `domain/stopwatch`, mirroring `TimerRingNotification`/`TimerFinishedNotification`. Ad-hoc ID picking at execution time is how collisions happen.

### F9 — LOW: content-tap → Stopwatch tab has no specified mechanism `[verified]`

The app has **no** nav deep-link infrastructure (`navDeepLink` grep: none); external entry points today are activity intents with extras (AlarmActivity/WakeupCheck pattern). Meanwhile AGENTS.md notes `MainScreen` locks the start route for the session. The plan should specify: `PendingIntent` → `MainActivity` with an explicit extra (e.g. `EXTRA_OPEN_TAB=stopwatch`) handled at the screen level, and what happens when the activity is already running on another tab.

### F10 — LOW: reuse precedents unnamed `[verified]`

`KeepTimerScreenOn` and `TimerDigits` (LTR-forcing) already implement two of the design's requirements. Task 4 should say "reuse/generalize from `ui/screen/timer/TimerControls.kt`" — otherwise a second copy of each appears and drifts.

### F11 — LOW: stopwatch clear must not ride the timer reconcile branch `[verified]`

`BootReceiver` routes BOOT_COMPLETED to alarm restore and BOOT_COMPLETED-or-TIME_SET to `TimerBootReconciler`. The stopwatch clear belongs on the BOOT_COMPLETED-only path; hooking it into `TimerClockEvents.reconciles` would wipe a live session on every time-zone/time-set change (monotonic model is immune to wall-clock changes — that is the point of it). Plan Task 5 says the right thing ("on BOOT_COMPLETED"); make the branch placement explicit. Cosmetic corollary: the shade chronometer's `setWhen` base is wall-clock, so TIME_SET shifts the *displayed* elapsed even though the session model is correct — optional rebuild on TIME_SET, or accept.

## Risks and unknowns (including risks to my recommendation)

- **F1 rests on Android platform behavior I cannot verify from this repo.** If the `dataSync` budget does not apply as documented (or the app later drops to a different FGS type), F1 degrades to "document `onTimeout` anyway". It is cheap to hedge regardless.
- **`dataSync` semantics:** a stopwatch syncs nothing; Play's FGS-type declaration review could challenge it (the plan already parks this under hardening). A `specialUse` or no-FGS design would avoid it but conflicts with the Approach 1 lock — flagged, not pushed.
- **Battery:** a 30 ms UI tick is display-only and cheap, but combined with keep-screen-on default-on, long Running sessions with the tab visible will drain; acceptable per lock, worth a settings-screen note. `[unverified — judgement]`
- **Single-row upsert** has no precedent in the repo (timer is multi-row); trivial, but the DAO should be `@Upsert` with fixed id 1 and the entity should enforce the cap at the transition layer, not the DAO. `[verified as absence — no single-row table today]`
- My recommendation assumes the executor treats the plan as binding; if the team already plans to lock F1–F5 details during implementation, the amendments are routine rather than blocking.

## What would need to be true for me to be wrong

- **On "adopt with amendments" rather than "adopt":** the plan is a deliberate sketch and the team locks mechanism details in execution as a matter of course. The repo's own rules ("lock soft optionality before handoff") argue otherwise, which is why I rate the amendments binding.
- **On F1:** Android's `dataSync` budget is more lenient than documented, or LemurLoop's realistic sessions never accumulate ~6 h/day of FGS uptime (plausible for a morning-routine app; less plausible for a general stopwatch users will time cooking/workouts/naps with — and Paused counts).
- **On F2:** `Settings.Global.BOOT_COUNT` (or an equivalent) turns out to be uniformly readable on all target devices; then the finding shrinks to "write down the source".
- **On F4:** the founder accepts a tenths-of-a-second-effective display (100 ms tick) and the "1/100 s" lock is about formatting, not update smoothness. The spec text ("Digits show total elapsed to 1/100 s") reads as a display-fidelity promise to me.

## Open questions for the human (answers change the work)

1. **F1 fork:** keep the FGS for the whole Running-or-Paused session and accept Android 15 budget exhaustion (with `onTimeout` handling), or hold the FGS only while Running and use a plain ongoing notification while Paused? The second keeps the product lock intact on the shade and removes most budget/policy exposure; it is the amendment I recommend.
2. **F2 fallback:** when boot count is unreadable, should a suspected-reboot session be cleared (safe, may lose a legitimate session on weird devices) or kept (may restore phantom elapsed time)? I recommend clear-with-wall-clock-sanity-check, but it is a product call about which failure is worse.
3. **F3 storage:** child table `stopwatch_lap` (my recommendation, zero new deps) vs adding kotlinx-serialization to the catalog for a JSON column?
4. **F9 entry:** is a notification content tap that lands on the Stopwatch tab required to work when the app process is cold-started by the tap (deep-link-like), or is reusing the running task enough? Affects whether `MainActivity` needs new intent handling.
