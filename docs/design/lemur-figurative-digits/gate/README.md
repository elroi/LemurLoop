# D1 glance gate

1. Open [`glance-gate.html`](glance-gate.html) in a browser (file URL is fine).
2. Use mode **mixed**, ≥60 trials, for a human battery.
3. Or regenerate assets:

```bash
# from repo root (or this folder's parents as needed)
python3 thumbnails/v1/generate_glyphs.py   # if cwd is …/lemur-figurative-digits
python3 gate/run_d1_agent_gate.py --prepare --compositions
```

Results: `d1-summary.json`. Spec: [`../LEMUR-FIGURATIVE-DIGITS-SPEC.md`](../LEMUR-FIGURATIVE-DIGITS-SPEC.md).
