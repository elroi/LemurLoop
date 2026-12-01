# Lemur figurative digits — research round

**Status:** Stage 3 locked; Phase 1 art **cemented** in [`docs/design/lemur-figurative-digits/thumbnails/selected/`](../../../design/lemur-figurative-digits/thumbnails/selected/) (AM+PM marks, no M). Spec: [`LEMUR-FIGURATIVE-DIGITS-SPEC.md`](../../../design/lemur-figurative-digits/LEMUR-FIGURATIVE-DIGITS-SPEC.md). Lessons: [`LESSONS.md`](../../../design/lemur-figurative-digits/LESSONS.md). Phase 2 merged (PR #42). Phase 3 (alarm Layout A, Settings default still OFF) in progress on `feature/lemur-figurative-digits-phase3`.  
**Plan:** `.cursor/plans/lemur_figurative_digits_f33e0136.plan.md` (Composer; amended post-fan-out).

## Corpus

| File | Role |
|------|------|
| `tmp/task-lemur-figurative-digits.md` | Stage 1 task (embed plan — worktrees only see committed HEAD) |
| `*-s1-*.md` | Independent reviews (claude, codex, antigravity, cursor-muse) |
| `*-s2-meta-cursor.md` | Merge recommendation + founder gates |
| `alarm-layout-mockups.*` | Layout A vs B; **A locked** |

## Durable product locks

- Tiered mono functional + color delight; Approach C parked.
- Design-gate **before** Compose wiring.
- Alarm **Layout A**: big `HH:mm`, small `:ss`, **lemur AM/PM**.
- Runtime: Kotlin **`ImageVector`**; default **ON** after gate; fun-mode live color clocks = backlog.
- Glance gate: ≥90% per digit + confusion pairs; design-time redraw until pass.

## Repo gotchas this round verified (keep for Phase 2+)

- Stopwatch tab is `HomeDestination.Unavailable` — not a digit consumer.
- `TimerRingActivity` has no countdown digits.
- Graft point: `TimerDigits` (already LTR).
- `AlarmActivity`: `HH:mm:ss` + separate `" a"`; Gentle Wake = **window brightness**, not glyph opacity; evasive snooze uses `withFrameNanos`.
- Alarm `DateTimeFormatter` is not `Locale.US` (unlike `formatCountdown`) — map ASCII digits explicitly.
- Dark theme background is `LemurBlack`; tint functional glyphs by **theme role**, not literal black.
- `ColorFilter.tint` flattens layered opaque stripes — Tier A must be single-fill / cutouts.
- `isShrinkResources = true` — never dynamic `getIdentifier` for digit assets.
- No `androidTest` suite — TalkBack/layout checks stay manual until one exists.

## Process lesson

Fan-out on an **uncommitted** plan: put the full artifact text in `tmp/task-*.md` (isolated worktrees checkout baseline only). Exclude the plan’s author family from Stage 1 seats.
