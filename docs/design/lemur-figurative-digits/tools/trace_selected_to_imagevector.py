#!/usr/bin/env python3
"""Trace thumbnails/selected/*.jpg → Compose ImageVector Kotlin (potrace).

Requires: Pillow, potrace on PATH.
Run from repo root or this tools/ directory.
"""
from __future__ import annotations

import re
import subprocess
import tempfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[4]  # …/LemurLoop
SELECTED = Path(__file__).resolve().parents[1] / "thumbnails" / "selected"
OUT_DIR = ROOT / "app/src/main/java/com/elroi/lemurloop/ui/lemurdigits"

GLYPHS = [
    ("digit-0.jpg", "LemurDigit0", 60, 100, "Digit0"),
    ("digit-1.jpg", "LemurDigit1", 60, 100, "Digit1"),
    ("digit-2.jpg", "LemurDigit2", 60, 100, "Digit2"),
    ("digit-3.jpg", "LemurDigit3", 60, 100, "Digit3"),
    ("digit-4.jpg", "LemurDigit4", 60, 100, "Digit4"),
    ("digit-5.jpg", "LemurDigit5", 60, 100, "Digit5"),
    ("digit-6.jpg", "LemurDigit6", 60, 100, "Digit6"),
    ("digit-7.jpg", "LemurDigit7", 60, 100, "Digit7"),
    ("digit-8.jpg", "LemurDigit8", 60, 100, "Digit8"),
    ("digit-9.jpg", "LemurDigit9", 60, 100, "Digit9"),
    ("colon.jpg", "LemurColon", 30, 100, "Colon"),
    ("mark-am.jpg", "LemurPeriodAm", 48, 100, "PeriodAm"),
    ("mark-pm.jpg", "LemurPeriodPm", 48, 100, "PeriodPm"),
]

CMD_ARGS = {
    "M": 2, "m": 2, "L": 2, "l": 2, "H": 1, "h": 1, "V": 1, "v": 1,
    "C": 6, "c": 6, "S": 4, "s": 4, "Q": 4, "q": 4, "T": 2, "t": 2,
    "A": 7, "a": 7, "Z": 0, "z": 0,
}


def tokenize_path(d: str):
    tokens = re.findall(
        r"[MmZzLlHhVvCcSsQqTtAa]|[+-]?(?:\d+\.?\d*|\.\d+)(?:[eE][+-]?\d+)?", d
    )
    i = 0
    cmd = "M"
    while i < len(tokens):
        t = tokens[i]
        if t in CMD_ARGS:
            cmd = t
            i += 1
        elif cmd in ("M", "m"):
            cmd = "L" if cmd == "M" else "l"
        n = CMD_ARGS[cmd]
        if n == 0:
            yield cmd, []
            continue
        while i + n <= len(tokens) and tokens[i] not in CMD_ARGS:
            nums = [float(tokens[i + k]) for k in range(n)]
            i += n
            yield cmd, nums
            if cmd == "M":
                cmd = "L"
            elif cmd == "m":
                cmd = "l"


def svg_path_to_ops(d: str, sx: float, sy: float, flip_v_base: float):
    ops = []
    cx = cy = 0.0
    startx = starty = 0.0
    last_cx = last_cy = 0.0

    def to_vp(px, py):
        x = px * 0.1
        y = flip_v_base - py * 0.1
        return x * sx, y * sy

    def move(x, y):
        nonlocal cx, cy, startx, starty
        cx, cy = x, y
        startx, starty = x, y
        vx, vy = to_vp(x, y)
        ops.append(("moveTo", vx, vy))

    def line(x, y):
        nonlocal cx, cy
        cx, cy = x, y
        vx, vy = to_vp(x, y)
        ops.append(("lineTo", vx, vy))

    def cubic(x1, y1, x2, y2, x, y):
        nonlocal cx, cy, last_cx, last_cy
        last_cx, last_cy = x2, y2
        cx, cy = x, y
        a, b, c = to_vp(x1, y1), to_vp(x2, y2), to_vp(x, y)
        ops.append(("cubicTo", a[0], a[1], b[0], b[1], c[0], c[1]))

    for cmd, nums in tokenize_path(d):
        if cmd == "M":
            move(*nums)
        elif cmd == "m":
            move(cx + nums[0], cy + nums[1])
        elif cmd == "L":
            line(*nums)
        elif cmd == "l":
            line(cx + nums[0], cy + nums[1])
        elif cmd == "H":
            line(nums[0], cy)
        elif cmd == "h":
            line(cx + nums[0], cy)
        elif cmd == "V":
            line(cx, nums[0])
        elif cmd == "v":
            line(cx, cy + nums[0])
        elif cmd == "C":
            cubic(*nums)
        elif cmd == "c":
            x1, y1, x2, y2, x, y = nums
            cubic(cx + x1, cy + y1, cx + x2, cy + y2, cx + x, cy + y)
        elif cmd == "S":
            x2, y2, x, y = nums
            cubic(2 * cx - last_cx, 2 * cy - last_cy, x2, y2, x, y)
        elif cmd == "s":
            dx2, dy2, dx, dy = nums
            cubic(2 * cx - last_cx, 2 * cy - last_cy, cx + dx2, cy + dy2, cx + dx, cy + dy)
        elif cmd in ("Z", "z"):
            cx, cy = startx, starty
            ops.append(("close",))
        else:
            raise NotImplementedError(cmd)
    return ops


def fmt(n: float) -> str:
    s = f"{n:.3f}".rstrip("0").rstrip(".")
    if s == "-0":
        s = "0"
    return s + "f"


def ops_to_kotlin(ops):
    lines = []
    for op in ops:
        if op[0] == "moveTo":
            lines.append(f"                moveTo({fmt(op[1])}, {fmt(op[2])})")
        elif op[0] == "lineTo":
            lines.append(f"                lineTo({fmt(op[1])}, {fmt(op[2])})")
        elif op[0] == "cubicTo":
            lines.append(
                "                curveTo("
                f"{fmt(op[1])}, {fmt(op[2])}, {fmt(op[3])}, {fmt(op[4])}, {fmt(op[5])}, {fmt(op[6])})"
            )
        elif op[0] == "close":
            lines.append("                close()")
    return "\n".join(lines)


def trace_jpg(jpg: Path, vw: float, vh: float):
    im = Image.open(jpg).convert("L")
    w, h = im.size
    bw = im.point(lambda p: 0 if p < 140 else 255, mode="1")
    with tempfile.TemporaryDirectory() as td:
        pbm = Path(td) / "g.pbm"
        svg = Path(td) / "g.svg"
        bw.save(pbm)
        subprocess.check_call(
            ["potrace", str(pbm), "-s", "-o", str(svg), "--flat", "-a", "0.8", "-t", "4", "-O", "0.3"]
        )
        svg_text = svg.read_text()
    m = re.search(
        r"translate\(0(?:\.0+)?,\s*([0-9.]+)\)\s*scale\(0\.1(?:00000)?,\s*-0\.1",
        svg_text,
    )
    flip_v_base = float(m.group(1)) if m else float(
        re.search(r'viewBox="0 0 ([0-9.]+) ([0-9.]+)"', svg_text).group(2)
    )
    path_ds = re.findall(r'<path d="([^"]+)"', svg_text)
    sx, sy = vw / w, vh / h
    ops = []
    for d in path_ds:
        ops.extend(svg_path_to_ops(d, sx, sy, flip_v_base))
    return ops


def main():
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    index_entries = []
    for jpg_name, kotlin_name, vw, vh, kind in GLYPHS:
        jpg = SELECTED / jpg_name
        print("tracing", jpg_name)
        ops = trace_jpg(jpg, vw, vh)
        body = ops_to_kotlin(ops)
        (OUT_DIR / f"{kotlin_name}.kt").write_text(
            f'''package com.elroi.lemurloop.ui.lemurdigits

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Traced from docs/design/lemur-figurative-digits/thumbnails/selected/{jpg_name}
 * (potrace; viewBox {vw}×{vh}). Regenerable via tools/trace_selected_to_imagevector.py
 */
private var _{kotlin_name}: ImageVector? = null

val {kotlin_name}: ImageVector
    get() {{
        if (_{kotlin_name} != null) {{
            return _{kotlin_name}!!
        }}
        _{kotlin_name} = ImageVector.Builder(
            name = "{kotlin_name}",
            defaultWidth = {vw}.dp,
            defaultHeight = {vh}.dp,
            viewportWidth = {vw}f,
            viewportHeight = {vh}f
        ).apply {{
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.EvenOdd
            ) {{
{body}
            }}
        }}.build()
        return _{kotlin_name}!!
    }}
'''
        )
        index_entries.append((kind, kotlin_name))
    (OUT_DIR / "LemurGlyphImageVectors.kt").write_text(
        "package com.elroi.lemurloop.ui.lemurdigits\n\n"
        "import androidx.compose.ui.graphics.vector.ImageVector\n"
        "import com.elroi.lemurloop.domain.lemurdigits.LemurGlyphKind\n\n"
        "fun LemurGlyphKind.toImageVector(): ImageVector = when (this) {\n"
        + "\n".join(f"    LemurGlyphKind.{k} -> {n}" for k, n in index_entries)
        + "\n}\n"
    )
    print("done →", OUT_DIR)


if __name__ == "__main__":
    main()
