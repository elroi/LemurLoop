---
agent: cursor
model: Composer (Cursor agent router; plan author grok-4.7, not a Stage 1 seat)
stage: 2
task_id: quick-alarm-defaults
date: 2026-12-08
baseline_commit: 41ef240c8d5fd5517d954d789d4b60cb4a62a183
independence: confirmed
inputs_consulted:
  - docs/product/research/quick-alarm-defaults/quick-alarm-defaults-s1-cursor-claude.md
  - docs/product/research/quick-alarm-defaults/quick-alarm-defaults-s1-cursor-gemini.md
  - docs/product/research/quick-alarm-defaults/artifact-plan.md
  - tmp/task-quick-alarm-defaults.md
  - app/src/main/java/com/elroi/lemurloop/domain/alarm/QuickAlarmDuration.kt
  - app/src/main/java/com/elroi/lemurloop/domain/alarm/QuickAlarmFactory.kt
  - app/src/main/java/com/elroi/lemurloop/domain/generator/BriefingGenerator.kt
  - app/src/main/java/com/elroi/lemurloop/domain/manager/SettingsManager.kt
  - app/src/main/java/com/elroi/lemurloop/domain/manager/TextToSpeechManager.kt
  - app/src/main/java/com/elroi/lemurloop/service/AlarmService.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/alarm/AlarmDetailScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/screen/settings/SettingsScreen.kt
  - app/src/main/java/com/elroi/lemurloop/ui/viewmodel/TimerSettingsViewModel.kt
  - verify.sh output for this task_id
---

# Stage 2 meta-analysis — quick-alarm-defaults

Scorecard weighting (locked before Stage 1): unique risk found (×3), verified severity of defects/gaps (×2), actionable amendments (×1). Completeness and artifact quality used as secondary axes.

## 1. Provenance

**2 files, 2 independent voices.** `verify.sh` clean after a hygiene fix of Claude’s frontmatter (inline comment on `independence:` tripped the parser; claim remained `confirmed`). Distinct SHA-1 hashes. No peer citations in `inputs_consulted`. Models: Claude Sonnet 5.5 High, Gemini 4 Carbon High.

**Self-disclosure:** I authored the plan under review (`artifact-plan.md` / grok-4.7 CreatePlan). I did **not** sit Stage 1. Conflict of interest is on the artifact, not a derived Stage 1 voice. Convergence below is from the two seats; my role is verification and gate framing.

## 2. Where the other passes beat mine

1. **Gemini F2 — `QuickAlarmDuration.backspace` after seed/preset.** My plan never listed `QuickAlarmDuration.kt` under Modify. Simulated: `withPresetTotalMinutes(480).backspace()` → `00h 80m`; `30` + two backspaces leaves `digitCount = 2` so typing `1h 30m` silently drops the last `0`. Once default duration pre-fills, this is the common path. **Plan change:** add duration keypad fixes + tests before or with sheet seeding.
2. **Gemini F1 — on-device TTS ignores `Alarm.aiPersona`.** My plan treated factory mapping as “separate enough.” `AlarmService` calls `ttsManager.speak(...)` without persona; `TextToSpeechManager` falls back to general `AlarmDefaults.aiPersona`. **Plan change:** either fix `AlarmService` in-scope or document on-device voice as global-by-design for v1.
3. **Claude F1 / Gemini F8 — unkeyed briefing cache.** Verified: `getCachedBriefing()` returns any fresh script with no persona/alarm key; write path exists (`saveBriefingCache`). Separate Quick persona makes cross-alarm script steal real. **Plan change:** persona-keyed cache (or drop separate Quick persona in v1).
4. **Both — sheet seed race + Timer RMW.** My plan said “via AlarmViewModel” without forbidding `stateIn` initial seed into `remember`. Atomic `dataStore.edit` transform and load-before-show / nullable settings are required amendments.
5. **Gemini F5 — do not clone incomplete SettingsScreen ring UI.** Missing `isBriefingEnabled` / smart wakeup on SettingsScreen; snooze `0` vs `isSnoozeEnabled`; `aiPersonaSurprise` trap; `"PULSE"` vs `"RAPID_PULSE"`; smile+CAMERA; ringtone Silent→loud. **Plan change:** control contract modeled on `AlarmDetailScreen` / wizard, not Wake-Up Engine alone.
6. **Claude F2 / Gemini F7 — `mathProblemCount` oracle `1` vs flow `?: 3`.** Pin literals from flow fallbacks; `defaultLabel = ""`.
7. **Gemini F8 — AlarmDetail vibration load omit.** Edit+save of a Quick Alarm can overwrite vibration with general defaults. Adjacent bug; include in same PR or tiny `fix/*` prerequisite.

## 3. Convergence (settled unless a gate overturns)

| Settled finding | Voices | Meta verdict |
|---|---|---|
| Skeleton (Timer-style DataStore + screen + nav + search + wipe) is the right packaging | 2/2 | **CONFIRMED** against Timer/Stopwatch code |
| **Adopt with amendments** — do not execute artifact as written | 2/2 | **CONFIRMED** |
| Fresh-install ring defaults must use flow fallbacks (`mathProblemCount = 3`), not `AlarmDefaults()` ctor | 2/2 | **CONFIRMED** (`SettingsManager` 178 vs 493) |
| `defaultLabel` ship default must be `""` (localized resource fallback) | Gemini explicit; Claude F8 | **CONFIRMED** |
| Sheet must not seed from `stateIn` initial value into unkeyed `remember` | 2/2 | **CONFIRMED** pattern risk |
| Repository update must be atomic transform inside `dataStore.edit`; text fields commit on focus-loss/debounce | 2/2 | **CONFIRMED** (`TimerSettingsViewModel` get-then-update) |
| Briefing weather/calendar/fact/prompts/userName still read general `AlarmDefaults` — factory cannot carry them | 2/2 | **CONFIRMED** (`BriefingGenerator`) |
| Unkeyed 2h briefing cache can serve wrong persona | 2/2 | **CONFIRMED** (read + write) |
| Nav callback must not default to `{}`; Help means Settings section `"HELP"`, not `Screen.Help` | 2/2 | **CONFIRMED** |
| Presets: three int keys (not string set); localized format strings | 2/2 | **CONFIRMED** |
| Tests: repo/VM/wipe + full unit suite / Hebrew parity; factory equality fixture | 2/2 | **CONFIRMED** as plan gaps |

## 4. Divergence → founder gates

### Gate G1 — Meaning of “fully separate” ring (highest product stakes)

| Option | Who leans | Notes |
|---|---|---|
| **A. Creation-row separate only** | Soften lock | Factory ignores `AlarmDefaults`; briefing content flags, prompts, on-device TTS voice, cache stay global. Document disposition table. |
| **B. End-to-end separate for v1** | Gemini F1/F8; Claude F1 option a | Persona-keyed cache + pass `alarm.aiPersona` into on-device `speak` + omit dead/global fields from Quick UI (or wire BriefingGenerator). |

**Meta recommendation:** Prefer **A for content flags/prompts/userName** (global by design) **plus B for persona voice + cache** if Quick keeps its own `aiPersona` picker. If G2 picks “no separate persona,” A alone is enough.

### Gate G2 — Separate Quick Alarm persona in v1?

- **Yes** → mandatory persona-keyed briefing cache + AlarmService TTS persona pass (Gemini F1).
- **No** → drop persona picker from Quick settings; aiPersona copies general at create time or a fixed default; cache risk shrinks.

**Meta recommendation:** **Yes** only if founder wants daytime Quick alarms with a different voice than morning; otherwise **No** reduces scope.

### Gate G3 — Upgrade / existing users

- **Seed once** from current `alarmDefaultsFlow` on first Quick settings read (Claude open Q1).
- **Factory fresh** + release note (behavior change for anyone who customized Default Alarm Behavior).

**Meta recommendation:** **Seed once** if Quick Alarm already reached users; else factory fresh is fine. (Ship status still founder-known.)

### Gate G4 — PR shape

- **One PR** vs **PR1 sheet UX + store, PR2 ring profile** (Claude F9).
- Shared pipeline fixes (TTS, cache, AlarmDetail vibration): **same feature branch** vs **tiny `fix/*` first** (Gemini Q3).

**Meta recommendation:** **Two PRs** for product surface (sheet then ring); put **TTS + cache + AlarmDetail vibration** in a thin `fix/*` prerequisite or at the start of PR2 so ring separation is honest.

### Gate G5 — Seeded pad editing

- **Replace-on-first-digit / clear-seed on backspace** (Claude F3; Gemini F2 option 1).
- **Keep preset-style four-digit fill** + still fix invalid `00h 80m` / digitCount=0 invariants.

**Meta recommendation:** Fix invariants always; prefer **clear-to-Empty on backspace from seed/preset**.

### Gate G6 — Sheet gear shortcut

- Gear on `QuickAlarmBottomSheet` → Quick settings (Timer/Stopwatch parity) vs Help+search only (Gemini Q2).

**Meta recommendation:** **Add gear** — discoverability under collapsed Help & System is weak.

### Gate G7 — `briefingUserName` on Quick screen

- **Omit** (global) vs **keep + wire BriefingGenerator** (Gemini Q1 / Claude F6).

**Meta recommendation:** **Omit** — dead on Quick today; wiring BriefingGenerator is larger than this feature.

## 5. Defects in the artifacts

- Plan file map omitted `SettingsScreen.kt`, `QuickAlarmDuration.kt`, `HomeTabsTest`, shared `AlarmService` / `BriefingGenerator` / `AlarmDetailScreen` when claiming fully separate ring.
- “Help row” naming can mis-wire to `Screen.Help`.
- Step 9 filtered Gradle commands miss Hebrew parity and wipe coverage.
- Claude frontmatter had an inline comment (hygiene-fixed before this meta).

## 6. Scorecard

| Axis (weight) | cursor-claude | cursor-gemini |
|---|---|---|
| Unique risk found (×3) | High (cache + upgrade seed + RMW for text) | Higher (duration backspace math, TTS persona, SettingsScreen control audit, AlarmDetail vibration) |
| Correctness (×2) | Strong; cache write was `[unverified]` then confirmed here | Strong; claims re-checked |
| Completeness (×2) | Strong on disposition/phasing | Stronger on UI control contract and localization formatters |
| Actionability (×1) | Concrete replacement rules | Concrete replacement rules + more Modify paths |
| Artifact quality (×1) | Good after hygiene | Good; larger, denser |

**Shape:** Gemini edges unique-risk and control-contract completeness; Claude edges upgrade/disposition framing and PR phasing. Neither is disposable.

## 7. Recommendation

**Merge with attribution** — not a single winner.

| Source | Fold into amended plan |
|---|---|
| Both | Timer packaging; atomic DataStore update; load-before-show / nullable settings; mathProblemCount=3; blank label; three int preset keys; no `={}` nav callback; wipe + repo/VM tests; full unit suite gate |
| Gemini | `QuickAlarmDuration` seed/backspace fixes + tests; AlarmService TTS persona; SettingsScreen≠control template (use AlarmDetail/wizard patterns); AlarmDetail vibration load; ringtone Silent guard; smile+CAMERA; RAPID_PULSE normalize; localized preset format strings; HomeTabsTest |
| Claude | Field disposition table (own / global / dropped); upgrade seed gate; replace-on-seed editing; two-PR phasing; AppModule dual construction note |

**Do not start Stage 4 until Gates G1–G7 are answered.** Then amend the plan (Review integration round) and build phase one only.

## 8. Suggested defaults if founder wants one click

If the founder accepts meta defaults without re-litigating:

- G1: global content flags/prompts/name; separate persona voice + cache if G2=Yes  
- G2: **No** separate Quick persona in v1 (smaller)  
- G3: factory fresh unless Quick already shipped → then seed once  
- G4: PR1 sheet UX+store; PR2 ring; thin fix PR or PR2-start for TTS/cache/detail vibration  
- G5: clear-to-Empty on backspace from seed  
- G6: sheet gear **yes**  
- G7: omit briefingUserName from Quick settings  


## Stage 3 (2026-12-08)

Founder accepted meta defaults (G1–G7). Plan amended; Stage 4 starts at PR0 only.
