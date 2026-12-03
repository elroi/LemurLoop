# Timer ring — layout mockups (product lock)

Interactive HTML (shipped `selected/` art, dim / cream / clamp toggles):
[timer-ring-mockups.html](timer-ring-mockups.html) — open in a browser
(`file://…` or `http://127.0.0.1:8765/product/research/lemur-figurative-digits/timer-ring-mockups.html` if docs are served).

**Code fact:** `TimerRingActivity` is label + Dismiss only today. Ringing remaining is `0` → `formatCountdown` → `00:00:00` (same string focus/list already show).

| Option | Digits | Size | Notes |
|--------|--------|------|--------|
| **0 — Today** | none | — | Status quo |
| **A — Proposed** | figurative `00:00:00` | `TimerFocus` 72.sp + width clamp; **narrow colon** | Recommended lock (founder: colon much narrower than digit) |
| **B — OFF** | plain Text `00:00:00` | Material companion | Figurative settings OFF / parse fail |
| **C — Alarm scale** | figurative `00:00:00` | 118.sp intent | Clamps hard on phone width; often ≈ A |
| **D — Short** | figurative `00:00` | `TimerFocus` | Invents ring-only format; not recommended |

## Colon width (founder amendment)

`colon.jpg` is the **same pixel box** as digits (864×1152). The first mock used `width: auto`, so colons looked digit-wide. Compose already uses `LemurGlyphMetrics.COLON_VIEWPORT_WIDTH = 30` (half of digit 60).

HTML control: **Ship half (30)** · **Narrow (12)** (default) · **Ultra (8)**.

Locking **Narrow (12)** (or Ultra) for product means changing `COLON_VIEWPORT_WIDTH` (global figurative — alarm / timer / stopwatch), not a ring-only CSS hack. Confirm which advance before implementation.

## How to decide

1. Open the HTML at arm’s length; leave **Width-clamped** on (ship-like).
2. Prefer **A** if the ring should match focus/list zeros and reuse existing role.
3. Compare colon advances; pick **30 / 12 / 8** for the lock.
4. Prefer **0** only if you revoke the “add digit surface” OK.
5. Prefer **D** only if ring should intentionally diverge from `HH:MM:SS`.
6. Prefer **C** only if you want a new larger role after seeing clamp still shrinks it.

**Not mocked:** overtime `+…` (no domain; `+` breaks glyph parse), wall-clock time, stopwatch list figurative.
