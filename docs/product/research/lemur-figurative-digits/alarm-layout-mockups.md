# Alarm ringing — layout mockups (gate D2)

Placeholder comparison for **seconds hierarchy**. AM/PM are figurative in both (founder lock). Not final lemur art.

Generated stills (Cursor assets):

- Layout A: `/Users/elroi/.cursor/projects/Users-elroi-Developer-LemurLoop/assets/lemur-alarm-layout-a-big-hhmm.jpg`
- Layout B: `/Users/elroi/.cursor/projects/Users-elroi-Developer-LemurLoop/assets/lemur-alarm-layout-b-equal-hms.jpg`

Interactive HTML (dim / cream toggles): [alarm-layout-mockups.html](alarm-layout-mockups.html) — open in a browser.

## Layout A — Big `HH:mm`, small `:ss` + lemur period

```
┌─────────────────────┐
│                     │
│   [0][7] : [0][5]   │  ← large figurative digits
│      :[4][2]  [A][M]│  ← smaller seconds + lemur AM/PM
│       Alarm         │
└─────────────────────┘
```

- Pros: hour/minute counters stay large enough for half-awake glance; fits narrow phones with AM/PM glyphs.
- Cons: changes today’s equal-weight `HH:mm:ss` look; seconds feel secondary.

## Layout B — Equal `HH:mm:ss` + lemur period

```
┌─────────────────────┐
│                     │
│ [0][7]:[0][5]:[4][2] [A][M] │  ← six equal figurative digits
│       Alarm         │
└─────────────────────┘
```

- Pros: matches current alarm clock hierarchy; one glyph size to design/test.
- Cons: six slots + AM/PM crush width; each silhouette smaller → harder glance test (especially 4/5/8).

## How to decide

1. View the two stills at phone distance (arm’s length), ideally on a dim screen.
2. Prefer A if “what time is it?” (hour:minute) is the wake job.
3. Prefer B if parity with today’s full equal clock matters more than glyph size.

**Locked 2026-11-30: Layout A** (big `HH:mm`, small `:ss`, lemur AM/PM).
