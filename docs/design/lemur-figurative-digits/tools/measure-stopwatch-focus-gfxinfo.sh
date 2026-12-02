#!/usr/bin/env bash
# Measure stopwatch detail focus frame cost via adb dumpsys gfxinfo.
# Prefer this over Macrobenchmark: the app has no androidTest / benchmark module.
#
# Usage (device already on stopwatch detail, session Running, figurative ON or OFF set):
#   SERIAL=RFCY105E1AJ OUT_DIR=../../../../tmp/stopwatch-figurative-perf LABEL=hybrid_on \
#     ./measure-stopwatch-focus-gfxinfo.sh
#
# What it collects: total frames, janky frames, percentile frame times (ms),
# and a raw gfxinfo dump. Plain-language gates are documented in NOTES.md.

set -euo pipefail

PKG="${PKG:-com.elroi.lemurloop}"
SERIAL="${SERIAL:-}"
LABEL="${LABEL:-run}"
SECONDS_COLLECT="${SECONDS_COLLECT:-12}"
OUT_DIR="${OUT_DIR:-.}"

ADB=(adb)
if [[ -n "$SERIAL" ]]; then
  ADB=(adb -s "$SERIAL")
fi

mkdir -p "$OUT_DIR"
RAW="$OUT_DIR/${LABEL}-gfxinfo.txt"
SUMMARY="$OUT_DIR/${LABEL}-summary.txt"

echo "Resetting gfxinfo counters for $PKG …"
"${ADB[@]}" shell dumpsys gfxinfo "$PKG" reset >/dev/null

echo "Collecting ${SECONDS_COLLECT}s while UI ticks (~delay(16) ≈ 60 Hz) …"
sleep "$SECONDS_COLLECT"

echo "Dumping gfxinfo → $RAW"
"${ADB[@]}" shell dumpsys gfxinfo "$PKG" >"$RAW"

python3 - "$RAW" "$SUMMARY" "$LABEL" <<'PY'
import re, sys
from pathlib import Path

raw_path, summary_path, label = sys.argv[1], sys.argv[2], sys.argv[3]
text = Path(raw_path).read_text(errors="replace")

def first_int(patterns):
    for pat in patterns:
        m = re.search(pat, text, re.I | re.M)
        if m:
            return int(m.group(1))
    return None

def first_float(patterns):
    for pat in patterns:
        m = re.search(pat, text, re.I | re.M)
        if m:
            return float(m.group(1))
    return None

total = first_int([
    r"Total frames rendered:\s*(\d+)",
    r"Frames rendered:\s*(\d+)",
])
janky = first_int([
    r"Janky frames:\s*(\d+)\s*\(([\d.]+)%\)",
    r"Janky frames:\s*(\d+)",
])
janky_pct = None
m = re.search(r"Janky frames:\s*(\d+)\s*\(([\d.]+)%\)", text, re.I)
if m:
    janky = int(m.group(1))
    janky_pct = float(m.group(2))

p50 = first_float([r"50th percentile:\s*([\d.]+)\s*ms"])
p90 = first_float([r"90th percentile:\s*([\d.]+)\s*ms"])
p95 = first_float([r"95th percentile:\s*([\d.]+)\s*ms"])
p99 = first_float([r"99th percentile:\s*([\d.]+)\s*ms"])

# Compose / HWUI sometimes emits "Percentile" tables differently — also scrape Histogram.
missed_vsync = first_int([r"Number Missed Vsync:\s*(\d+)"])
high_input = first_int([r"Number High input latency:\s*(\d+)"])
slow_ui = first_int([r"Number Slow UI thread:\s*(\d+)"])
slow_draw = first_int([r"Number Slow draw:\s*(\d+)"])

lines = [
    f"label={label}",
    f"total_frames={total}",
    f"janky_frames={janky}",
    f"janky_pct={janky_pct}",
    f"p50_ms={p50}",
    f"p90_ms={p90}",
    f"p95_ms={p95}",
    f"p99_ms={p99}",
    f"missed_vsync={missed_vsync}",
    f"high_input_latency={high_input}",
    f"slow_ui_thread={slow_ui}",
    f"slow_draw={slow_draw}",
]
Path(summary_path).write_text("\n".join(lines) + "\n")
print("\n".join(lines))
PY

echo "Wrote $SUMMARY"
