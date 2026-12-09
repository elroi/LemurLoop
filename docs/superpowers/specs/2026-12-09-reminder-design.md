# Reminders (Alarm Clock Xtreme–shaped)

**Date:** 2026-12-09  
**Status:** Locked for Stage 4. Binding product + schedule + presentation contracts before PR1 production code.  
**Slug:** composer  
**Source locks:** brainstorm + Stage 3 founder accept of meta recommendations (`artifact-design.md`, amended plan `reminder_feature_acx_10f84454`).

LemurLoop gains a Reminder product separate from wake-up Alarms. Pattern matches Timer / Stopwatch: own `domain/reminder` package, Room table, scheduler, and ring path. Do **not** extend `Alarm` / `AlarmService`.

## Locked product (v1)

- Near–Alarm Clock Xtreme (ACX) parity in one multi-PR effort; unlimited reminders; **no** free cap; **no** Premium / GET MORE / billing chrome.
- Entry: Alarms FAB → Reminders list (replace `ReminderStub`). **No** More bottom tab.
- Priority Low / Medium / High (presentation matrix below).
- Icons: small fixed set (star, heart, envelope, bell, checklist); no custom image picker.
- Six repeat modes (schedule-semantics table below).
- Active from + Active till (nullable = Unlimited).
- Sound picker for Medium/High; Low uses channel default only. Vibrate toggle. `isSoundEnabled` allows vibrate-only.
- Dismiss-only — **no** snooze.
- Never request or opportunistically use `SYSTEM_ALERT_WINDOW` for reminders.

## Domain model

Room table `reminders` on `AppDatabase` **30 → 31** (`MIGRATION_30_31`, registered on the annotation list, `AppModule.addMigrations`, and the migration endpoint unit test).

| Field | Notes |
|---|---|
| `id` | Room `AUTOINCREMENT` `Long` |
| `title` | Trimmed; blank allowed (list may show a default label later) |
| `iconId` | Fixed enum / string id from the small set |
| `isEnabled` | Scheduler ignores disabled rows |
| `priority` | `LOW` \| `MEDIUM` \| `HIGH` |
| `soundUri` | Nullable; honored for Medium/High only |
| `isSoundEnabled` | When false, audio path is silent; vibrate may still run |
| `isVibrate` | Vibrate on fire when true |
| `repeatMode` | See schedule table |
| `timeOfDay` | Minutes from midnight or `LocalTime`; used by NONE / ANNUAL / MONTHLY / WEEKLY / EVERY_N_HOURS |
| `daysOfWeek` | ISO-8601 1=Monday … 7=Sunday; WEEKLY only |
| `dayOfMonth` | 1–31; MONTHLY / ANNUAL |
| `monthOfYear` | 1–12; ANNUAL |
| `intervalHours` | 1–24; EVERY_N_HOURS |
| `nHoursAnchorEpochMillis` | Frozen phase origin for EVERY_N_HOURS (set/reset on save/edit) |
| `dailyTimes` | Sorted, de-duplicated list of times; SEVERAL_TIMES_A_DAY; non-empty required to schedule |
| `activeFromEpochMillis` | Nullable start of window (inclusive); date or instant stored as epoch millis at local start-of-day or exact instant — calculator treats as inclusive lower bound on occurrence instant |
| `activeTillEpochMillis` | Nullable end of window (**inclusive**); occurrence at exactly `activeTill` is allowed |
| `createdAt` / `updatedAt` | Epoch millis |

Layers: domain model + `ReminderRepository` + pure `ReminderOccurrenceCalculator`; data entity/DAO/mapper; `ReminderScheduler` (PR2). No shared `AlarmEntity`.

`ReminderDataWiper` cancels scheduled alarms (when scheduler exists) then `deleteAll`, and is wired into **both** `AppDataRepositoryImpl` construction sites in `AppModule` (Hilt `@Inject` constructor + `@Provides`).

## Schedule-semantics table

Pure function: `calculateNextOccurrence(reminder, now): Instant?`.  
**Strictly after `now`** (occurrence must be `> now`). Null ⇒ nothing to schedule (disable if NONE or past window).

| Mode | Next occurrence | Edge / invalid | Missed while off (reconciler, PR2+) |
|---|---|---|---|
| `NONE` | Next future `timeOfDay` on a calendar day inside the active window (today if still future, else tomorrow, …). After a successful fire, persist `isEnabled = false`. | Empty/missing `timeOfDay` ⇒ null. | **Fire-late-once** if the due instant was missed; if lateness **> 60s**, quiet “missed” notice (no loud ring). |
| `WEEKLY` | Soonest future `timeOfDay` on a selected ISO day-of-week inside the window. | Empty `daysOfWeek` ⇒ null (do not invent “every day”). | **Skip** to next future slot (no catch-up burst). |
| `MONTHLY` | Soonest future date with `dayOfMonth` at `timeOfDay` inside the window. | If that day does not exist in a month (e.g. 31 in February), **skip** that month (do **not** clamp to last day). | **Skip** to next valid future slot. |
| `ANNUAL` | Soonest future `monthOfYear`+`dayOfMonth` at `timeOfDay`. | Feb 29 in non-leap years: **skip** that year (do not clamp to Feb 28). | **Skip** to next valid future slot. |
| `EVERY_N_HOURS` | `nHoursAnchorEpochMillis + k * intervalHours` for smallest integer `k ≥ 0` with result `> now` and inside the active window. | `intervalHours` outside 1–24 or missing anchor ⇒ null. **Edit/save resets** `nHoursAnchorEpochMillis` to `activeFrom`’s calendar date at `timeOfDay` when `activeFrom` is set; otherwise to “save-time local date + `timeOfDay`”. No overnight quiet window in v1. | **Fire-late-once**; if lateness **> 60s**, quiet “missed” notice. |
| `SEVERAL_TIMES_A_DAY` | Soonest future entry from `dailyTimes` on any calendar day (every day). **No** weekday-chip combo. | Empty `dailyTimes` ⇒ null. Duplicates ignored via de-dupe. | **Skip** to next future slot among remaining times / next days. |

### Active window

- Null `activeFrom` / `activeTill` = Unlimited on that side.
- Occurrence instant `t` must satisfy `t ≥ activeFrom` (if set) and `t ≤ activeTill` (if set).
- If no occurrence exists inside the window, return null (and disable when the mode cannot produce a later fire).

### Calculator ignore rules

Mode-irrelevant fields are ignored by the calculator (WEEKLY must not consult `dayOfMonth`, etc.). Editor save (PR4) clears stale fields on mode switch; calculator tests still lock ignore behavior.

## Presentation matrix

| Device / capability | Low | Medium | High |
|---|---|---|---|
| Screen locked / idle | Shade notification | Notification + `fullScreenIntent` → bottom-banner `ReminderAlertActivity` | Notification + FSI → `ReminderFullscreenActivity` |
| Unlocked / in use | Shade notification | **Heads-up + tap** opens bottom-banner Activity; **no** opportunistic overlay | **Heads-up + tap** opens fullscreen Activity; **no** opportunistic overlay |
| Notifications denied | No shade; editor/list show “won’t alert” warning; save still allowed | Same | Same |
| FSI / full-screen intent denied | N/A (Low does not use FSI) | Heads-up / shade + tap only; never draw-over | Same |
| Exact-alarm denied | Scheduler uses inexact fallback (below) for all priorities | Same | Same |

Simultaneous fire: a reminder **must not** preempt an active wake-up alarm ring or timer ring session. Reminder presentation waits or stays notification-only until that ring ends (PR3 lock).

## Audio and vibration

| Priority | Sound | Vibration | Ownership |
|---|---|---|---|
| Low | **Channel-default only**; ignore per-reminder `soundUri` | Channel / `isVibrate` as implemented for Low channel | Notification only (no ring service required for Low) |
| Medium / High | Custom `soundUri` when set and `isSoundEnabled`; else a sensible notification/alarm-adjacent default for that path. Ringtone picker prefers **notification-type** (`TYPE_NOTIFICATION`), not `TYPE_ALARM`, so Low/channel defaults do not pierce silent mode like wake-up alarms. | `isVibrate` | Short **one-shot** via small `ReminderRingService`; stop on dismiss / swipe / Activity finish. **Not** alarm-length looping. |
| Any + `isSoundEnabled = false` | No audio | Vibrate-only allowed when `isVibrate` | Same owners |

## Scheduling (AlarmManager)

Pure `reminderScheduleMode(canScheduleExactAlarms: Boolean)`:

- Prefer `setExactAndAllowWhileIdle` when exact alarms are allowed.
- Else inexact `setAndAllowWhileIdle` (or equivalent fallback used elsewhere for non–alarm-clock schedules).
- **Never** `setAlarmClock` — including High. Reminders must not claim the system next-alarm slot.

PendingIntent identity: component + action + data URI `lemurloop://reminder/<id>`; extras carry **id only**; receiver loads the row from Room (stale-broadcast safe). Cancel uses the same spec as schedule.

Notification ids: reserved constants outside `{2, 111, 220, 221, 222, 223}`; shade/missed posts use a **per-reminder tag** so multiple Lows coexist. JVM uniqueness test locks the set.

Reschedule **before** presenting. Insert-then-schedule only after Room returns the generated id. `ReminderReconciler` on `BOOT_COMPLETED`, `TIME_SET`, and app start; per-row try/catch; **never** start the ring service from reconcile.

## Screens and navigation (PR4)

- Routes: `reminders`, separate `reminder_new` / `reminder_edit/{id}` **or** non-null `Long` with `defaultValue = -1L` — **never** nullable `LongType`.
- Replace stub; remove `onNavigateToReminder = {}`; update `HomeTabsTest`.
- List + editor + About Priority; icon row; repeat sub-editors; Active from/till; vibrate; `isSoundEnabled`; won’t-alert badge when notifications denied.
- Strings in `values` / `values-he` / `values-iw` (he↔iw identical).

## Delivery slices

1. **PR1** — Spec (this file) + domain models + occurrence calculator tests + Room 31 + repository/Hilt + `ReminderDataWiper` + intents/notification id constants. No AlarmManager fire path.
2. **PR2** — Scheduler, receiver (manifest), reconciler, Low notification + tap, Room-seed smoke.
3. **PR3** — Medium/High Activities, `ReminderRingService`, capability matrix, simultaneous-fire guard.
4. **PR4** — List/editor UI, FAB, i18n, nav tests, ViewModel save round-trip.
5. **PR5** — ARCHITECTURE + AGENTS Room version, device smoke checklist.

## Out of scope

Snooze; More tab; overlay permission; billing/cap; alarm challenges / briefing / Buddy on reminders; Sleep-tab replacement; Low custom ringtone URI; overnight quiet window for N-hours; weekday chips on several-times-a-day.

## Verification

```bash
./gradlew :app:testDebugUnitTest --tests "*Reminder*"
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```
