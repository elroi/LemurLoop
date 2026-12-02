# Stopwatch focus gfxinfo measure

Reproducible ~60 Hz cost check for figurative hybrid stopwatch **detail** vs plain Text. The app has no Macrobenchmark / `androidTest` suite; use device `dumpsys gfxinfo`.

## Commands

With the stopwatch detail already **Running** and figurative ON or OFF set (Default size):

```bash
SERIAL=RFCY105E1AJ \
OUT_DIR=/path/to/evidence \
LABEL=hybrid_on_default \
SECONDS_COLLECT=15 \
./measure-stopwatch-focus-gfxinfo.sh
```

- `dumpsys gfxinfo <pkg> reset` clears counters, then sleeps, then dumps.
- Parser writes `$OUT_DIR/$LABEL-summary.txt` plus the raw dump.

## Pass / fail

| Gate | Pass when |
|------|-----------|
| Tick budget | Hybrid **p99 ≤ 16.67 ms** |
| Relative | Hybrid p99 within **≈2 ms** of plain OFF |
| Vsync | Missed vsync = 0 |

Ignore raw **janky %** on a 120 Hz panel as a sole fail signal (deadline ≈8.3 ms while the UI only ticks ≈60 Hz).

## 2026-12-02 result (SM-S928B)

Keep hybrid as-is — see SPEC Execution and primary `tmp/stopwatch-figurative-perf/NOTES.md`.
