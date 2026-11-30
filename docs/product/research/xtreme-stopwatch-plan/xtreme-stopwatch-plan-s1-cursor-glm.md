---
agent: cursor-glm
model: glm-5.2-high
stage: 1
task_id: xtreme-stopwatch-plan
date: 2026-11-30
baseline_commit: b499b3bb87532c36f97492d81aa8eafeb883f338
independence: confirmed
inputs_consulted:
  - tmp/.multi-agent-convergence-protocol.md
  - app/src/main/AndroidManifest.xml
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/HomeTab.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/Screen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt
  - app/src/main/java/com/elroi/lemurloop/data/local/AppDatabase.kt
  - app/src/main/java/com/elroi/lemurloop/di/AppModule.kt
  - app/src/main/java/com/elroi/lemurloop/receiver/BootReceiver.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/TimerDataWiper.kt
  - app/src/main/java/com/elroi/lemurloop/data/repository/AppDataRepositoryImpl.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerRingPorts.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerRingSession.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerVoiceCueNotification.kt
  - app/src/main/java/com/elroi/lemurloop/domain/timer/TimerBootReconciler.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/TimerViewModel.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerControls.kt
  - app/src/main/java/com/elroi/lemurloop/service/TimerRingService.kt
  - app/src/main/java/com/elroi/lemurloop/service/SleepTrackingService.kt
  - app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsSearch.kt
  - app/src/test/java/com/elroi/lemurloop/ui/navigation/HomeTabsTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/timer/TimerRingSessionTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/timer/TimerBootReconcilerTest.kt
  - app/src/test/java/com/elroi/lemurloop/domain/timer/TimerVoiceCueNotificationTest.kt
  - app/src/main/java/com/elroi/lemurloop/service/AlarmService.kt (NOTIFICATION_ID constant only)
  - git log (baseline commit confirmation)
  - Ripgrep codebase searches for notification ids, bootCount, Chronometer, keepScreenOn, migrations
note_on_independence: |
  Two `rg` searches over the whole workspace incidentally surfaced a handful of lines from
  `docs/product/research/timer-voice-cues/timer-voice-cues-s1-*.md` (a DIFFERENT task_id) in
  their result snippets. I did not open those files. The snippets seen were about
  `TimerSettings.keepScreenOn` default and timer wake-lock behavior — not material to this
  stopwatch review, and not cited below. Flagging transparently per the independence rule.
---

# Stage 1 review — Xtreme-style Stopwatch implementation plan

## Recommendation

**Adopt with amendments.** The plan is well-structured, mirrors the existing `domain/timer`
patterns correctly, and its file map matches the checked-in codebase. But it carries one
mechanism-level risk that the spec mis-classifies as "hardening later" when it is closer to
a launch gate, plus three concrete ambiguities that will become silent skips at execution
time if not locked now. None of these reopen the product locks; they challenge the
**mechanism**, which is in scope.

The single most important amendment: **the dedicated Foreground Service (FGS) may be
unnecessary for the locked behavior, and its `dataSync` type is a Play-policy launch risk
the plan defers.** Lock the notification/FGS decision before execution.

## Reasoning (verified against baseline `b499b3b`)

### What the plan gets right

- **Room version is 28** and the migration chain ends at `MIGRATION_27_28`
  ([AppDatabase.kt:191](../../../../app/src/main/java/com/elroi/lemurloop/data/local/AppDatabase.kt) `[verified]`;
  [AppModule.kt:33-55](../../../../app/src/main/java/com/elroi/lemurloop/di/AppModule.kt) `[verified]`).
  Bumping to 29 + `MIGRATION_28_29` is consistent with the established pattern (the
  `MIGRATION_27_28` comment even documents the "colliding-migration-number lesson").
- **`dataSync` FGS permission is declared** in the manifest
  ([AndroidManifest.xml:13](../../../../app/src/main/AndroidManifest.xml) `[verified]`),
  and `SleepTrackingService` already uses `foregroundServiceType="dataSync"` as a precedent
  ([AndroidManifest.xml:122](../../../../app/src/main/AndroidManifest.xml) `[verified]`).
- **`HomeTabRoute` uses named `timer` / `alarmList` slots** with a comment explicitly warning
  against trailing-lambda binding
  ([LemurLoopNavGraph.kt:216-232](../../../../app/src/main/java/com/elroi/lemurloop/ui/navigation/LemurLoopNavGraph.kt) `[verified]`).
  Adding a named `stopwatch` slot is the correct, discipline-matching move.
- **Notification id collision set is correctly enumerated.** Verified in-use ids: alarm
  `111` ([AlarmService.kt:915](../../../../app/src/main/java/com/elroi/lemurloop/service/AlarmService.kt) `[verified]`),
  sleep `2` ([SleepTrackingService.kt:53](../../../../app/src/main/java/com/elroi/lemurloop/service/SleepTrackingService.kt) `[verified]`),
  timer finished `220` ([TimerRingPorts.kt:21](../../../../app/src/main/java/com/elroi/lemurloop/domain/timer/TimerRingPorts.kt) `[verified]`),
  timer ring `221` ([TimerRingSession.kt:82](../../../../app/src/main/java/com/elroi/lemurloop/domain/timer/TimerRingSession.kt) `[verified]`),
  timer voice cue `222` ([TimerVoiceCueNotification.kt:4](../../../../app/src/main/java/com/elroi/lemurloop/domain/timer/TimerVoiceCueNotification.kt) `[verified]`).
  The plan's "must not be 111 / timer ring / timer finished / timer voice cue / sleep" matches exactly.
- **`TimerTransitions` is a pure `object` returning `TimerEdit.Applied`/`Refused`**
  ([TimerTransitionsTest.kt](../../../../app/src/test/java/com/elroi/lemurloop/domain/timer/TimerTransitionsTest.kt) `[verified]`).
  The proposed `StopwatchTransitions` mirrors this; TDD Task 1 is well-scoped.
- **`TimerBootReconciler` exists** as the reconcile-on-boot precedent
  ([TimerBootReconciler.kt](../../../../app/src/main/java/com/elroi/lemurloop/domain/timer/TimerBootReconciler.kt) `[verified]`),
  and `BootReceiver` already routes `BOOT_COMPLETED` + `TIME_SET` and calls it
  ([BootReceiver.kt:28-58](../../../../app/src/main/java/com/elroi/lemurloop/receiver/BootReceiver.kt) `[verified]`).
- **Wipe path is correctly identified.** `AppDataRepositoryImpl.wipeAll()` calls
  `timerDataWiper.wipe()` then clears alarms/sleep/settings
  ([AppDataRepositoryImpl.kt:13-18](../../../../app/src/main/java/com/elroi/lemurloop/data/repository/AppDataRepositoryImpl.kt) `[verified]`);
  `TimerDataWiper` is the right sibling to mirror
  ([TimerDataWiper.kt](../../../../app/src/main/java/com/elroi/lemurloop/data/repository/TimerDataWiper.kt) `[verified]`).
- **Settings search registry is straightforward to extend** — `SettingSearchItem`,
  `SettingsSearchRegistry.allItems`, `SettingsSearchLabels`, `settingsSubScreen(route)`
  ([SettingsSearch.kt:10-50](../../../../app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsSearch.kt) `[verified]`),
  and `SettingsSubScreenRoutesTest` enforces every sub-screen route resolves with a
  non-generic title. The plan names all of these.
- **`Screen.Stopwatch` already exists** as route `"stopwatch"`
  ([Screen.kt:7](../../../../app/src/main/java/com/elroi/lemurloop/ui/navigation/Screen.kt) `[verified]`),
  and the tab is already at `homeTabs[2]` with `Icons.Filled.AvTimer`, currently mapped to
  `HomeDestination.Unavailable`
  ([HomeTab.kt:38-42](../../../../app/src/main/java/com/elroi/lemurloop/ui/navigation/HomeTab.kt) `[verified]`).
  So the work is enum + mapping changes, not new routes/tabs.

## Findings (verified severity)

### F1 — FGS may be unnecessary, and `dataSync` is a Play-policy launch risk the plan defers [HIGH]

This is my strongest finding and it is a **mechanism** challenge (in scope), not a
product-lock challenge. The locked behavior is: *sticky ongoing notification while Running
or Paused; survive leave-app and process death; clear to Idle on reboot.* None of that
requires a foreground service:

- **Timekeeping survives without the process.** Elapsed time is
  `accumulatedMillis + (nowElapsedRealtime - runStartedElapsedRealtime)`. `elapsedRealtime`
  is monotonic and survives the app being backgrounded; on return the ViewModel recomputes
  the display from the persisted `accumulatedMillis` + `runStarted`. The spec already relies
  on this property for "survive process death." So accurate time does not need a live process.
- **The notification can tick without the process.** A `Chronometer` `RemoteViews` in the
  notification is ticked by the system, not the app process. The spec itself says
  "Running: chronometer-style elapsed" — i.e. it already anticipates a chronometer view.
  The Paused notification is static (frozen time), so it needs no process either.
- **Laps only happen on user tap**, which requires the app foreground. There is no
  background work to keep alive.

So the FGS's only job would be to keep the app process alive to refresh notification *text*
that a `Chronometer` view already renders. That is a poor cost/benefit, and it lands in a
Play-policy trap: `dataSync` is for "syncing data from the network or with another device"
([unverified] — based on Android 14 FGS-type documentation, not checked live); a stopwatch
does not sync data. `SleepTrackingService` using `dataSync` is a weaker precedent than it
looks — sleep tracking genuinely collects sensor data, which is closer to the `dataSync`
intent than a stopwatch is. Google Play has been tightening `dataSync` enforcement on
Android 14+ ([unverified] — Play policy trend, not checked live).

The spec currently defers this: *"Hardening later: Play FGS policy if `dataSync` is
challenged."* That is a **soft optionality on a launch gate**: if Play rejects `dataSync`
for a stopwatch, the sticky-notification-while-backgrounded feature is blocked, and the
fix is architectural (switch to `specialUse` + declaration, or drop the FGS). That is not
"hardening"; it is a design decision that should be locked before execution. Per the
`throwaway-prototypes` / `three-layer-plan-lock` discipline, soft optionality on a
load-bearing choice is execution debt.

**Concrete failure:** Ship with `dataSync` FGS → Play review flags the FGS type as not
matching a stopwatch use case → feature blocked in production until the team re-architects
the notification path, re-tests boot/reboot behavior, and re-submits.

**Amendment (lock one):**
- **(A) Preferred — drop the FGS.** Use a plain ongoing notification (`NotificationManager.notify`
  with `setOngoing(true)`), a `Chronometer` `RemoteViews` for the Running state, static text
  for Paused, cancel on Reset. Keep time via `elapsedRealtime` deltas recomputed on return.
  This fully delivers the locked product behavior and removes the Play-policy risk. The
  `StopwatchSessionService` becomes either a no-op or a thin `IntentService`-style update
  helper, not an FGS.
- **(B) If a FGS is truly required** (e.g. product decides the shade must show fresh
  hundredths while backgrounded, which a `Chronometer` view already does anyway), lock the
  type as a launch gate: use `specialUse` with a manifest `<property>` declaration and a
  Play-review contingency, OR accept that `dataSync` may be rejected and pre-stage the
  no-FGS fallback. Do not leave it as "hardening later."

Either way, the plan's Task 3 ("StopwatchSessionService sticky notification + controller")
must be rewritten to specify the notification mechanism (`Chronometer` RemoteViews vs.
service-updated text) and the FGS decision, not just "FGS `dataSync`."

### F2 — Boot-count mechanism is greenfield and unspecified [MEDIUM]

The spec says `StopwatchSession` carries `bootCount` and reconciliation triggers on
"boot-count mismatch." But there is **no boot-count tracking anywhere in the codebase**
[verified] — `rg bootCount|BOOT_COUNT` returns nothing in `app/src/main`. `TimerBootReconciler`
uses epoch-millis, not a boot counter
([TimerBootReconciler.kt:13](../../../../app/src/main/java/com/elroi/lemurloop/domain/timer/TimerBootReconciler.kt) `[verified]`).
The plan's Task 2 says "boot/reconcile helper: boot-count mismatch or explicit clear → Idle"
without specifying HOW boot count is obtained or persisted.

The spec even contradicts itself: it says both "After reboot, `elapsedRealtime` restarts;
stored run-start values are invalid" (which is a complete, sufficient reboot detector) AND
"boot-count mismatch" (which implies a persisted counter). These are two different mechanisms.

**Concrete failure:** Implementer picks a persisted boot counter, has to invent where to
store it (DataStore? a file? incremented in `BootReceiver`?), and must handle the race
where `BootReceiver` runs before the stopwatch DAO is opened — vs. the simpler detector
that needs no persistence at all.

**Amendment (lock one):**
- **(A) Preferred — drop `bootCount`, use the elapsedRealtime check.** On process start /
  `BOOT_COMPLETED`, if `runStartedElapsedRealtime != null` and
  `runStartedElapsedRealtime > SystemClock.elapsedRealtime()`, a reboot occurred → clear to
  Idle. No persisted counter, no new storage, no race. This is a one-line predicate and it
  is testable with injected longs (which the spec already provisions via `StopwatchClock`).
- **(B) If a persisted counter is preferred**, the plan must specify the storage
  (DataStore key), the writer (bump on `BOOT_COMPLETED` in `BootReceiver`), and the
  first-run default. Remove the "or" between the two.

### F3 — Tick rate for a 1/100s display is soft and the fallback degrades the locked UX [MEDIUM]

The plan says "tick ~100ms while Running (or 250ms if matching timer)." The timer uses a
250ms tick because it displays seconds
([TimerViewModel.kt:65-70](../../../../app/src/main/java/com/elroi/lemurloop/ui/viewmodel/TimerViewModel.kt) `[verified]`).
A stopwatch displaying 1/100s with a 250ms tick makes the hundredths digit jump by 25 each
update — visibly choppy and inconsistent with the locked "digits show total elapsed to
1/100 s." The "or 250ms if matching timer" option is a silent fallback that degrades the
very UX the spec locked.

**Concrete failure:** Implementer matches the timer's 250ms tick (path of least
resistance) → the hundredths field stutters → the spec's 1/100s promise looks broken in
device QA, and there is no failing test for it.

**Amendment:** Lock the tick at ≤100ms (50–100ms). Better: specify that the hundredths
display is driven by a `Chronometer` view (system-ticked, see F1) so the ViewModel tick only
refreshes laps and the seconds boundary, not the hundredths. Remove the "or 250ms" option.
Add a JVM test asserting the tick interval constant is ≤100ms so a future "match the timer"
change is caught.

### F4 — Existing `KeepTimerScreenOn` and `TimerDigits` (LTR) helpers are not referenced [LOW]

The codebase already has the exact primitives the spec needs:

- `KeepTimerScreenOn(enabled: Boolean)` — a 0dp `AndroidView` with `keepScreenOn = true`
  ([TimerControls.kt:21-30](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerControls.kt) `[verified]`).
  This is the keep-screen-on mechanism the spec describes ("only while the Stopwatch tab
  is visible and phase is Running").
- `TimerDigits` — wraps text in `CompositionLocalProvider(LocalLayoutDirection provides
  LayoutDirection.Ltr)` for LTR digits in Hebrew
  ([TimerControls.kt:32-38](../../../../app/src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerControls.kt) `[verified]`).

The plan/spec describe both behaviors but name neither helper. Risk: the implementer
reinvents a second `keepScreenOn` View or a second LTR wrapper, and the two drift.

**Amendment:** Task 4 should explicitly reuse `KeepTimerScreenOn` (or extract a shared
`KeepScreenOn` to a common file if the name feels timer-specific) and the `TimerDigits`
LTR pattern (or extract a shared `LtrDigits`). State which file the shared helper moves to
if extracted, so the timer is not left calling a stopwatch-named function.

### F5 — "Register migration in all three places" — only two places exist [LOW]

The spec says register in "all three places (database annotation/list, `AppModule` builder,
any test helpers that list migrations)." Verified: only two places exist —
`@Database(version=...)` on `AppDatabase` and `addMigrations(...)` in `AppModule`
([AppDatabase.kt:191](../../../../app/src/main/java/com/elroi/lemurloop/data/local/AppDatabase.kt) `[verified]`;
[AppModule.kt:33](../../../../app/src/main/java/com/elroi/lemurloop/di/AppModule.kt) `[verified]`).
`rg` for `databaseBuilder|inMemoryDatabaseBuilder` outside `AppModule` returns nothing
[verified]. The spec's "any test helpers that list migrations" is correctly hedged
(conditional), but the plan's Task 2 says "register ×3," which is imprecise and could send
an implementer looking for a non-existent third site.

**Amendment:** Task 2 should say "register in both existing places (`@Database` version +
`AppModule.addMigrations`); add a third only if a test helper that lists migrations is
introduced in this change."

## Risks and unknowns

- **F1 is the load-bearing risk.** If the team has already committed (socially or in another
  doc) to a FGS-based stopwatch, amending to no-FGS is a small political cost but a large
  reliability/Play-policy win. If I am wrong about the Play policy (see below), amendment A
  is still strictly better on power and complexity, so the downside of adopting it is low.
- **`Chronometer` RemoteViews is a new notification technique in this repo** — no existing
  `RemoteViews`/`Chronometer` usage [verified]. The implementer must learn it; the device-QA
  must verify the chronometer ticks while backgrounded and stops on pause/reset. This is a
  testable, bounded new surface, not a deep risk.
- **`HomeTabsTest` currently locks `homeTabs[2].destination == Unavailable` and
  `homeTabBody(Unavailable) == Unavailable`**
  ([HomeTabsTest.kt:38-50,89](../../../../app/src/test/java/com/elroi/lemurloop/ui/navigation/HomeTabsTest.kt) `[verified]`).
  The plan correctly lists updating this test, and `homeTabs.size == 4` stays valid because
  the tab already exists at index 2 — no new tab is added. Low risk, but the plan should call
  out the exact assertions that flip (`Unavailable → Stopwatch` in two places) so the test
  edit is mechanical, not exploratory.
- **Hebrew/RTL parity test (`HebrewResourceParityTest`) requires `values-he` and `values-iw`
  to stay identical** (per AGENTS.md). Adding stopwatch strings to all three locales is in
  the plan; the risk is forgetting `values-iw` vs `values-he` divergence. Already covered by
  the locked test, so low risk if the test is run.

## What I would need to be wrong

The strongest argument against my position (F1) is:

1. **Google Play explicitly permits `dataSync` for stopwatch/timer apps**, OR the team has
   prior shipped experience that `dataSync` passes review for non-data-sync use cases in
   this app's category. I have not verified the current Play FGS-type policy document
   `[unverified]`. If `dataSync` is in fact tolerated for stopwatch FGS, the policy risk in
   F1 shrinks to zero, and the only remaining argument for amendment A is power/complexity
   (still real, but not a launch gate).
2. **The locked "sticky notification while Running or Paused" is interpreted to require
   the notification text to be updated by the app process (not a `Chronometer` view)** — e.g.
   the product wants custom lap-aware content the system chronometer cannot render. In that
   case a FGS or a periodic `AlarmManager`-driven notification refresh is genuinely needed.
   Even then, `dataSync` is the wrong type; `specialUse` or a periodic job would be better.
   So even if this argument defeats amendment A's "drop the FGS," it does not rescue
   `dataSync`; it just moves the amendment from A to B.

Either way, F1's core claim — that the plan must lock the FGS/notification decision now
instead of deferring it as "hardening later" — survives both counterarguments.

For F2, I would be wrong if `elapsedRealtime` does NOT reset to a small value on reboot in
some OEM/kernel configurations, making the "stored run-start > current elapsedRealtime"
check unreliable. I believe `elapsedRealtime` is specified to reset on boot
`[unverified]` — worth a one-line confirmation against the Android docs before locking F2-A.

## Open questions for the human

1. **Does the shade notification need to show fresh hundredths while the app is fully
   backgrounded, or is a system-ticked `Chronometer` RemoteView acceptable?** This single
   answer determines whether a FGS is needed at all (F1). If `Chronometer` is acceptable →
   amendment A (no FGS) is strictly better.
2. **Is the team willing to ship without a FGS** (plain ongoing notification + `Chronometer`
   RemoteView + `elapsedRealtime` recompute on return), removing the Play `dataSync` risk
   entirely? Or is a FGS a hard requirement from product (in which case lock `specialUse`
   vs `dataSync` as a launch gate)?
3. **Boot detection: persist a boot counter, or use the "stored run-start > current
   elapsedRealtime" check?** (F2) I recommend the latter; it needs no new storage and no
   `BootReceiver` write race.
4. **Should `KeepTimerScreenOn` / `TimerDigits` be extracted to a shared file** (e.g.
   `ui/common/KeepScreenOn.kt`, `ui/common/LtrDigits.kt`) and reused by both timer and
   stopwatch, or copied?** (F4) Extracting is cleaner but touches the timer file; copying
   is faster but creates drift risk.

## Summary table

| ID | Severity | Type | Amendment |
|---|---|---|---|
| F1 | HIGH | Mechanism / launch gate | Drop FGS (use `Chronometer` RemoteView) OR lock FGS type as a launch gate; rewrite Task 3 |
| F2 | MEDIUM | Unspecified mechanism | Lock one boot-detection method (prefer elapsedRealtime check, drop `bootCount`) |
| F3 | MEDIUM | Soft UX optionality | Lock tick ≤100ms (or drive 1/100s via Chronometer view); remove "or 250ms" |
| F4 | LOW | Reinvention risk | Reuse `KeepTimerScreenOn` + `TimerDigits` LTR pattern; state extraction target |
| F5 | LOW | Imprecise checklist | Say "both existing places," not "×3" |

**Verdict: adopt with amendments.** The plan is executable after F1–F3 are locked; F4–F5
are tidy-ups. No product lock needs reopening.

