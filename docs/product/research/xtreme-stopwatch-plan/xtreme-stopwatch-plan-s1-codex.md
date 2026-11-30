---
agent: codex
model: gpt-5
stage: 1
task_id: xtreme-stopwatch-plan
date: 2026-11-30
baseline_commit: b499b3bb87532c36f97492d81aa8eafeb883f338
independence: confirmed
inputs_consulted:
  - User-provided task, including embedded ARTIFACT DESIGN and ARTIFACT PLAN
  - User-provided AGENTS.md instructions for this worktree
  - tmp/.multi-agent-convergence-protocol.md
  - Git metadata at the baseline commit via git status, git rev-parse, and git worktree list
  - Repository-wide path and symbol searches under app/src/main, app/src/test, and docs/agents using rg
  - app/build.gradle.kts
  - app/src/main/AndroidManifest.xml
  - app/src/main/java/com/elroi/lemurloop/MainActivity.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/AppDatabase.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/dao/TimerDao.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/entity/TimerEntity.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/AppDataRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/TimerDataWiper.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/TimerRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/TimerSettingsDataStore.kt
  - app/src/main/java/com/elroi/lemurloop/data/scheduler/AndroidTimerScheduler.kt
  - app/src/main/java/com/elroi/lemurloop/di/AppModule.kt
  - app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsSearch.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerAlarmIntents.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerBootReconciler.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerListController.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerTransitions.kt
  - app/src/main/java/com/elroi/lemurloop/receiver/BootReceiver.kt
  - app/src/main/java/com/elroi/lemurloop/service/SleepTrackingService.kt
  - app/src/main/java/com/elroi/lemurloop/service/TimerRingService.kt
  - app/src/main/java/com/elroi/lemurloop/ui/MainScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/HomeTab.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/Screen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsSearchLabels.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerControls.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/TimerViewModel.kt
  - app/src/main/res/xml/backup_rules.xml
  - app/src/main/res/xml/data_extraction_rules.xml
  - app/src/test/java/com/elroi/lemurloop/data/repository/TimerDataWiperTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/timer/TimerAlarmIntentsTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/timer/TimerBootReconcilerTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/timer/TimerTransitionsTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/navigation/HomeTabsTest.kt
  - app/src/test/java/com/elroi/lemurloop/ui/screen/settings/SettingsSubScreenRoutesTest.kt
  - docs/agents/ARCHITECTURE.md
  - docs/agents/OPEN-THREADS.md
  - https://developer.android.com/develop/background-work/services/fgs/timeout
  - https://developer.android.com/develop/background-work/services/fgs/service-types
  - https://developer.android.com/reference/android/content/pm/ServiceInfo
  - https://developer.android.com/about/versions/14/changes/fgs-types-required
  - https://developer.android.com/develop/background-work/services/fgs/launch
  - https://developer.android.com/develop/ui/compose/notifications/notification-permission
  - https://developer.android.com/develop/background-work/services/fgs/handle-user-stopping
---

# Recommendation

**Adopt with blocking amendments.** The product shape and separate stopwatch domain are sound, but implementation must not begin from this plan unchanged. The proposed `dataSync` foreground service (FGS) cannot uphold an uncapped Running-or-Paused sticky session on this app's Android 15 target, and the proposed 100–250 ms user-interface tick does not deliver the locked 1/100-second display. Process restoration, notification routing, permission denial, command serialization, database migration proof, and backup/restore invalidation also need explicit designs and tests.

The foreground-service type is a feasibility gate, not “hardening later.” Resolve it before the Room migration or user interface work. Subject to that gate and the amendments below, I would keep the locked product decisions and Approach 1.

## Reasoning and verified findings

### 1. `dataSync` is a blocking platform mismatch

**Severity: critical.**

- [verified] The baseline targets Android 15, Application Programming Interface (API) level 35, in `app/build.gradle.kts`.
- [verified] The baseline manifest already declares `FOREGROUND_SERVICE_DATA_SYNC`, and the artifact mandates `foregroundServiceType="dataSync"` for the new service.
- [verified] Android's official [foreground-service type documentation](https://developer.android.com/develop/background-work/services/fgs/service-types) defines `dataSync` for upload/download, backup/restore, import/export, fetch, local file processing, and device/cloud transfer—not elapsed-time tracking. Android 14 and later require the declared type to match an intended use case.
- [verified] For apps targeting API level 35 or later, Android limits all `dataSync` foreground services in the app to six background hours per 24 hours. At exhaustion, the service receives `Service.onTimeout`; failure to stop promptly causes a `RemoteServiceException`, and another `dataSync` start can throw `ForegroundServiceStartNotAllowedException` until the app returns to the foreground. The behavior and test controls are specified in Android's [foreground-service timeout documentation](https://developer.android.com/develop/background-work/services/fgs/timeout).

Concrete failure: start a stopwatch, background the app, and leave it Running or Paused for more than six hours. The foreground service must stop or crash, its sticky notification disappears, and a subsequent background start can be refused. That directly violates the uncapped Running-or-Paused notification lock. Paused time consumes the same budget even though no timing work is occurring.

**Required replacement rule:** add a platform-feasibility gate (Task 0). Reject `dataSync`. Evaluate `specialUse` for an elapsed stopwatch, including `FOREGROUND_SERVICE_SPECIAL_USE`, a service-level `android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE`, the matching `ServiceCompat.startForeground` type, and the Google Play declaration/review implications. Android's [`ServiceInfo` reference](https://developer.android.com/reference/android/content/pm/ServiceInfo) documents `specialUse` for cases that fit no other type and cannot use jobs, but warns that it may be restricted. If that route is not acceptable for distribution, explicitly reopen only the dedicated-FGS mechanism; do not mislabel stopwatch work as data synchronization. Add a shortened-timeout device test if any time-limited type remains.

### 2. The display cadence contradicts the locked precision

**Severity: high.**

- [verified] The design requires total elapsed time displayed to 1/100 second.
- [verified] The screen-wiring task (Task 4) proposes ticking at approximately 100 ms, or 250 ms “if matching timer.”
- [verified] The baseline timer ViewModel updates its clock every 250 ms, but that is a countdown pattern, not evidence that it is suitable for stopwatch hundredths.

Concrete failure: at a 250 ms cadence the visible hundredths jump by about 25; at 100 ms they jump by about 10. The stored elapsed value may be accurate when eventually sampled, but the presented stopwatch is visibly stale and does not behave like the locked reference.

**Required replacement rule:** define display acceptance separately from timekeeping. Continue to derive truth from `elapsedRealtime`; never persist ticks. While the Stopwatch tab is visible and Running, sample once per rendered frame (for example, `withFrameMillis`) or on a documented approximately 10–16 ms cadence. Stop the display loop when Paused, not visible, or not lifecycle-started. Add formatter boundary tests (`00:00.00`, `00:00.99`, minute/hour rollover) and a testable cadence/lifecycle rule. State a maximum visual staleness of one display frame rather than claiming that a 100–250 ms loop displays hundredths faithfully.

### 3. “Content tap opens Stopwatch” lacks the required application routing

**Severity: high.**

- [verified] `Screen.Stopwatch` and the home-tab shell already exist, but Stopwatch currently maps to `HomeDestination.Unavailable`.
- [verified] `MainActivity` recognizes only the timer-tab intent and increments `openTimerNonce`; `MainScreen` reacts only to that nonce and navigates to `Screen.Timer`.
- [verified] The plan's file map and session foreground-service task (Task 3) say only “content intent → Stopwatch tab”; they do not name changes to `MainActivity` or `MainScreen`, nor cold-start and `onNewIntent` behavior.

Concrete failure: a content `PendingIntent` can launch or foreground `MainActivity`, yet the navigation graph remains on the current/start destination because no stopwatch request reaches `MainScreen`.

**Required replacement rule:** add an explicit, unit-tested Stopwatch intent contract with a unique action/data Uniform Resource Identifier (URI) and immutable `PendingIntent`; handle it in both `MainActivity.onCreate` and `onNewIntent`; pass a stopwatch navigation event/nonce into `MainScreen`; and navigate to `Screen.Stopwatch` after onboarding state is ready. Test cold start, warm existing activity, repeated taps, and a request received while onboarding is incomplete. Add `MainActivity.kt` and `MainScreen.kt` to the file map.

### 4. Process-death restoration is promised but not designed end to end

**Severity: high.**

- [verified] The artifact says the session survives process death and that a process-start reconcile will occur, but it does not identify an owner, startup order, service restart result, or null-intent behavior.
- [verified] The baseline `TimerRingService` demonstrates the relevant pattern: call foreground promotion before asynchronous work and return `START_STICKY`.
- [verified] Android requires foreground promotion promptly after `startForegroundService`; the plan simultaneously requires reading Room to know which accurate Running/Paused notification to show.

Concrete failure: Android kills and recreates the service with a null intent. If it waits for Room before promotion, it risks the foreground-start deadline; if it promotes from absent in-memory state and has no hydration path, it can show the wrong phase/time; if it returns non-sticky, the notification is lost until the app is opened.

**Required replacement rule:** specify one startup protocol. On every service start, immediately create the channel and promote with a safe “restoring stopwatch” placeholder; in a supervised input/output scope, load the single row, validate boot identity, then update the notification for Running/Paused or stop foreground and self for Idle/missing/invalid state. Define `START_STICKY` null-intent behavior and idempotency. Make the same reconcile gate run before a ViewModel publishes restored state. Device-test a system process kill (`am kill`, not force-stop), swipe-away, service recreation, and cold app reopen. Separately document that force-stop/Android 13 Task Manager stop removes the notification and is not survivable by an FGS; decide whether persistence on the next explicit open is sufficient.

### 5. Two command sources require serialized read-modify-write

**Severity: high.**

- [verified] The product requires transitions from both the screen and notification actions.
- [verified] The plan describes a controller but does not make it application-scoped, serialize commands, define notification-action dispatch, or state persistence/side-effect ordering.
- [verified] The baseline timer controller performs repository read-modify-write calls without a concurrency primitive; copying that pattern would not establish single-session serialization.

Concrete failure: the screen issues Pause while the notification issues Lap. Both read Running; Pause writes Paused, then Lap writes its stale Running copy with a new lap, silently resuming the stopwatch. Two near-simultaneous Lap actions can also lose one accepted lap or make cap behavior dependent on last-writer wins.

**Required replacement rule:** make one Hilt application-scoped command processor the only mutation path for both ViewModel and service actions. Guard the full “read current row → validate/reconcile → pure transition → persist → reconcile service notification” operation with a `Mutex` (and a Room transaction where multiple statements are used). Define failure semantics: persistence is the source of truth; side-effect failure is returned and repaired by reconciliation rather than silently diverging. Add concurrent Pause/Lap, Resume/Reset, double-Lap, and 199-to-200 cap tests.

### 6. Notification permission can make the locked sticky shade invisible

**Severity: high product gap.**

- [verified] The manifest declares `POST_NOTIFICATIONS`, and onboarding requests it, but a user can deny or later revoke it; no baseline Stopwatch-specific gate exists.
- [verified] On Android 13 and later, a denied notification permission hides foreground-service notices from the notification drawer, leaving only the Active apps/Task Manager notice. An FGS may start without the permission, but that does not deliver the locked sticky shade. Android documents this explicitly under [notification runtime permission](https://developer.android.com/develop/ui/compose/notifications/notification-permission).

Concrete failure: the user denied notifications during onboarding, taps Play, and receives no stopwatch notification or shade controls even though the service runs.

**Required replacement rule:** make notification permission/channel availability a first-use precondition or define an explicit degraded mode. If the sticky shade is truly binding, Play must request permission with rationale and must not enter Running until granted; after permanent denial, route to app notification settings with clear explanation. Also handle a user-disabled `stopwatch_session` channel. Add denial, revoke, and disabled-channel manual cases. This requires a founder answer below because “run without the sticky notification” changes the locked product.

### 7. The migration has no proof path

**Severity: high reliability gap.**

- [verified] `AppDatabase` is version 28 with `exportSchema = false`; migrations are defined in `AppDatabase.kt` and registered in `AppModule.kt`.
- [verified] There is no `app/src/androidTest` suite and the repository search found no Room migration test helper or alternate database builder.
- [verified] Continuous integration runs only `:app:testDebugUnitTest`; the plan repeats that command and gives no upgrade test.

Concrete failure: `MIGRATION_28_29` creates columns/types/nullability that do not match the new entity. Fresh installs pass, unit tests pass, but existing version-28 users crash when Room validates the upgraded schema.

**Required replacement rule:** include a real version-28-to-29 migration test using Room's migration test infrastructure or an equivalent on-device seeded database, and make that test run in a named verification lane. Validate the fixed primary key, phase representation, nullable start time, boot identity, and laps serialization. Add an upgrade device smoke; a fresh-install smoke is not a substitute. Change “register ×3” into an exact checklist: define migration Structured Query Language (SQL), add the entity and Data Access Object (DAO), bump the `@Database` version, register the migration in the production builder, and update every actual test builder (none exists at baseline).

### 8. Boot count alone does not protect restored monotonic timestamps

**Severity: medium-high.**

- [verified] Both backup rule files include the entire database and shared-preference domains. The proposed Room row and Preferences DataStore are therefore eligible for cloud backup/device transfer under the current rules.
- [verified] The artifact stores only `bootCount` as the validity marker for `runStartedElapsedRealtime`.

Concrete failure: a Running row is restored to another device whose current boot count happens to equal the stored integer. Reconcile accepts a monotonic timestamp from a different boot/device, producing an arbitrary elapsed value and starting a sticky notification instead of clearing to Idle.

**Required replacement rule:** pair boot count with a non-backed-up installation/runtime token stored under `noBackupFilesDir` (store the token in the session row and require equality), or move the transient stopwatch session to storage explicitly excluded from backup while retaining Room. On token absence/mismatch, malformed JavaScript Object Notation (JSON), impossible phase fields, negative deltas, or future `runStartedElapsedRealtime`, atomically reset to Idle. Add restore/mismatch/corruption tests. The keep-screen setting may remain backed up; the active monotonic session must not be trusted across device restore.

### 9. Boot clear and wipe need ordered, failure-isolated integration

**Severity: medium-high.**

- [verified] `BootReceiver` currently handles alarm restoration and timer reconciliation inside one broad `try`; one exception prevents later work in that block.
- [verified] The receiver also receives `TIME_SET`; Stopwatch must clear only for `BOOT_COMPLETED`, while a boot-count mismatch can clear on any process start.
- [verified] `AppDataRepositoryImpl.wipeAll` explicitly invokes `TimerDataWiper`, deletes alarm/sleep rows, and clears `SettingsManager`; Stopwatch will not join wipe merely by adding a DAO or Hilt provider.

Concrete failures: alarm restoration throws before the appended stopwatch clear, leaving a persisted Running row after reboot; or wipe deletes the row but fails to stop the service first, leaving a sticky notification whose state no longer exists.

**Required replacement rule:** give stopwatch boot clearing its own guarded step, execute it before nonessential rescheduling, and test that an alarm/timer failure cannot suppress it. On wipe, order operations as stop/demote service and cancel notification → delete session → clear stopwatch settings. Explicitly modify and test `AppDataRepositoryImpl`, its provider signature, and the new wiper. Require idempotency for missing row/service and partial retry.

### 10. The remaining contracts should be made exact, not left as prose

**Severity: medium.**

- [verified] Existing fixed notification identifiers found at baseline are sleep `2`, alarm `111`, timer finished `220`, timer ring `221`, and timer voice cue `222`.
- [verified] The plan prohibits collisions but chooses no Stopwatch identifier and adds no collision test.
- [verified] The design says “low/default” channel importance, which leaves two materially different channel behaviors open.
- [verified] The transition tests listed in the domain model and transitions task (Task 1) are not an exhaustive phase/command matrix. They omit invalid Pause/Play/Reset cases and do not require multiple-lap split math across pause/resume.

**Required replacement rules:**

1. Allocate one named Stopwatch notification identifier (for example, `223`) and lock it against `{2, 111, 220, 221, 222}` in a unit test. Choose `IMPORTANCE_LOW`, no sound, no vibration, public/private lock-screen visibility explicitly, and document that channel importance is not mutable after creation.
2. Define PendingIntent request codes and distinct actions for Pause, Lap, Resume, Reset, and content tap; use immutable intents and reject unknown actions.
3. Test the complete phase/command matrix, all session invariants, first and subsequent split calculation, lap ordering, pause/resume across several segments, cap at exactly 200, monotonic-clock anomalies, and JSON round-trip/corruption.
4. For the keep-screen-on behavior, reuse or generalize the baseline zero-size View technique only while the Stopwatch destination is composed, Running, and the setting is true; add disposal/visibility acceptance checks so navigation cannot leave the flag held.

## What is already directionally correct

- [verified] A separate `domain/stopwatch`, repository, Room row, settings repository, and service avoids contaminating `CountdownTimer` and matches the locked architecture.
- [verified] The baseline Stopwatch home route and tab already exist as an unavailable shell, so converting its destination/body and adding a named slot is the correct seam.
- [verified] The plan correctly calls out the named `HomeTabRoute` slot, all three string directories, settings-search routing/labels, boot clearing, wipe integration, and the current database version.
- [verified] The monotonic formula, persist-on-transition model, and “Idle means zero with no laps” invariant are appropriate once boot/restore validation is strengthened.

## Risks and unknowns

- `specialUse` is a platform mechanism, not a guarantee of Google Play acceptance. A policy rejection could force a narrower notification/service design even though the domain and persistence plan remain usable. [verified platform capability; unverified Play acceptance for this specific app]
- The plan does not state whether a stopwatch may run for days. I assumed no duration cap because none is specified and Alarm Clock Xtreme-style stopwatches commonly outlive six hours. [unverified product assumption]
- Exact notification chronometer behavior across original-equipment-manufacturer skins still needs device proof. The persisted elapsed calculation must remain authoritative even if the shade rendering varies. [unverified device behavior]
- No tests were executed in this review. Verification was source/artifact inspection at the exact baseline commit plus official Android documentation; implementation does not exist at the baseline.

## What would need to be true for me to be wrong

The strongest case against my blocking recommendation would require all of the following:

1. `dataSync` stopwatch usage is accepted as an intended platform and distribution use case, and the product imposes a less-than-six-background-hour bound or another foreground interaction reliably resets the budget. Official Android documentation currently contradicts both premises.
2. “Display to 1/100 s” means formatting a stale value only a few times per second, rather than visually updating with stopwatch-like hundredths. That interpretation would remove the literal cadence contradiction but weaken the locked reference experience.
3. An application-scoped startup/router/command serializer and migration test harness exists outside every searched baseline path and will be automatically used by the new feature. No such mechanism was found in the checked-in code.
4. Process death intentionally excludes service recreation, notification continuity, force-stop, and Task Manager stop, meaning only “the row is still there next time the user opens the app.” If so, the product language and smoke test should be narrowed before implementation.

## Open questions for the human

1. **Foreground-service feasibility:** Is a Google Play-reviewed `specialUse` FGS acceptable? If not, the dedicated-FGS mechanism must be reopened because `dataSync` is not a safe shipping substitute.
2. **Notification denial:** Must Play be blocked until notification permission/channel access is available, or may the stopwatch run in a disclosed no-shade degraded mode? The latter changes a locked behavior.
3. **Process death boundary:** Does “survive process death” require the sticky notification/service to reappear after a system kill, or only accurate restoration on next explicit app open? Force-stop and Android Task Manager stop should be explicitly excluded or separately specified.
4. **Precision acceptance:** Is one-render-frame visual staleness acceptable for “1/100 s,” or is an every-10-ms update specifically required? This changes the user-interface loop and battery budget, not the monotonic time model.
5. **Backup/device transfer:** Should an active session always clear on restore to a new device? I recommend yes because monotonic timestamps are device/boot-local.

## Minimum amended execution order

1. Resolve FGS type/distribution feasibility and notification-denial product behavior.
2. Freeze invariants, boot/restore token, serialized command protocol, service startup protocol, and exact notification intent/identifier contracts.
3. Write the exhaustive pure transition/concurrency/reconcile tests.
4. Implement Room version 29 plus a version-28 upgrade test that actually runs.
5. Implement service/action routing and prove process recreation before building the screen.
6. Wire cold/warm content-tap navigation, then the Stopwatch tab/settings/search/localization.
7. Verify frame-cadence display, keep-screen lifecycle, Hebrew right-to-left layout with left-to-right digits, permission denial, six-hour/type behavior, process kill, reboot, device restore mismatch, and wipe ordering on device.
