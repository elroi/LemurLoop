# D1 glance gate

**Art provenance (read first):** this harness loads glyphs from [`../thumbnails/v1/`](../thumbnails/v1/) (old geometric SVG). That is **not** what LemurLoop shows. Product digits are cemented cute art in [`../thumbnails/selected/`](../thumbnails/selected/) → Kotlin `ImageVector`. Do **not** taste-fail or “drop” figurative from screenshots of this page. Human D1 was **closed 2026-12-02** (founder; product cute art accepted). Reopen a human battery only after rewiring the harness to `selected/` (or equivalent) and an explicit ask. Lessons: [`../LESSONS.md`](../LESSONS.md).

1. Open [`glance-gate.html`](glance-gate.html) in a browser (file URL is fine).
2. Use mode **mixed**, ≥60 trials, for a human battery (only if reopened + rewired).
3. Or regenerate assets:

```bash
# from repo root (or this folder's parents as needed)
python3 thumbnails/v1/generate_glyphs.py   # if cwd is …/lemur-figurative-digits
python3 gate/run_d1_agent_gate.py --prepare --compositions
```

Results: `d1-summary.json`. Spec: [`../LEMUR-FIGURATIVE-DIGITS-SPEC.md`](../LEMUR-FIGURATIVE-DIGITS-SPEC.md).
