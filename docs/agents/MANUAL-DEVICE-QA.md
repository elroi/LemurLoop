# Manual device QA

Gotchas from walking checklists on a real phone. Keep this short; product rules stay in specs.

## Wireless debugging: empty device list

Run this from Terminal.app. Do not reconnect by hand, and do not `adb kill-server`. Restarting the adb server does not fix a Wi-Fi block on that daemon.

```bash
tools/adb-wireless.sh
tools/adb-wireless.sh --self-test
```

The script finds the current connect port with `dns-sd` (multicast DNS). `adb mdns` can stay empty while the phone is still advertising. It opens that port itself, then connects. If `adb connect` says `No route to host` or `Operation not permitted` while that raw connection already works, the script relays the phone port to `127.0.0.1` with `/usr/bin/python3` and points adb at the relay. It does not restart the adb server. If the phone does not answer ping, it leaves both adb and any relay alone. The port changes when wireless debugging restarts, including after airplane mode.

When more than one phone is advertising, set `ADB_WIRELESS_SERIAL`. If the script says the phone refused this Mac, open Developer options → Wireless debugging → Pair device with pairing code, then run the script again. The device row must say `device`. It may show `ip:port` rather than the USB serial.

Seen 2026-12-17 from Terminal.app on the Samsung SM-S928B: ping and the port succeeded, `adb connect` said `No route to host`, and a new adb server started from that same Terminal still said `No route to host`. A localhost relay connected. `adb mdns` can stay empty the whole time.

## After reboot

- Wireless debugging often drops across reboot. Wait for unlock, then run `tools/adb-wireless.sh` from Terminal before treating “no device” as a product failure.
- Timer (and alarm) restore runs on `BOOT_COMPLETED`, which is after first unlock — not at the wall-clock end time while the lock screen is still up.
- Overdue lateness is measured at reconcile after unlock. A “+10s” unlock that actually lands after 60s correctly takes the quiet finished path.

## Evidence before calling a failure

- Check `adb shell cat /proc/uptime`, notification `when`, and timer `createdAt` / duration before trusting recollection of a reboot or a shade notification.
- A “Timer finished” notification can be hours old and still sitting in the shade.
- **Blank tab ≠ empty data.** If the screenshot or a11y dump shows only the bottom home bar (no title, Settings gear, or FAB), that is missing chrome / wrong content slot — not “no rows.” An empty alarm list still shows the LemurLoop title, Settings, and Add.

## Timers: overdue lock (intentional)

- Less than 60 seconds late → ring (re-arm at `now`).
- 60 seconds late or more → pause at original length + finished notification.
- That window is a LemurLoop product lock from the Stage 3 gate answer. It is **not** a measured Alarm Clock Xtreme constant (Stage 2: neither 60s nor 10m was evidence).

## UI automation on a personal phone

- Confirm LemurLoop is the resumed activity before each tap. Other apps (e.g. Duolingo) stealing focus make misses look like product bugs.
- **PIN / biometric lock blocks UIAutomator.** `wm dismiss-keyguard` is not enough when a PIN is set. Stop and ask the founder to unlock; do not guess the PIN.
- **USB + wireless debugging** can both show the same SM-S928B (`adb devices` → two serials). The wireless script prints the `ANDROID_SERIAL` value to export. Set that (or `adb -s`) every session or dumps/taps fail with “more than one device.”
- **Figurative digit size (Compact/Default/Large):** Settings → **Help & System**, then scroll to the segmented control. Settings search can find the figurative titles but does not expose the size chips.
- **Figurative clamp / fontScale QA:** Edit Alarm → **Preview**; compare the time-row `content-desc` bounds in px across size steps (and at `font_scale` > 1). Large≈Default under width clamp is expected on ~384 dp Preview — see figurative `LESSONS.md` / SPEC device checklist.
- **SM-S928B screenshot density.** `screencap` is 1080×2340 at about 450 dpi, not 3×. 16 dp is 45 px.
- **Plain timer or stopwatch numbers.** Read `is_figurative_lemur_digits_enabled` in `files/datastore/user_settings.preferences_pb` before calling the row broken. The size step can still be `large` while that flag is false. When it is on, the digit row is a `content-desc` under the name, and the stopwatch centiseconds are their own text node.

## Timer voice cues

Optional spoken progress on countdown timers only. **Half-asleep checkbox script:** [TIMER-VOICE-CUES-HALF-ASLEEP-QA.md](TIMER-VOICE-CUES-HALF-ASLEEP-QA.md).

If screen-off last-10 fails on API 34/35 after honest proof, stop and ask before cutting scope.

## Full English briefing: Surprise persona and playback health

Use synthetic inputs: English locale, Surprise Me on, weather/calendar/fun fact off, Read Aloud on, and Cloud Text-to-Speech (TTS) on with a verified key. Before every automated tap, require LemurLoop to be the resumed activity. Keep the phone's secure lock intact.

1. Open Settings → Morning Experience → Preview Full Briefing. Record the character title, wait until speech finishes, and verify Intelligence Health shows Artificial Intelligence (AI) Voice → Cloud. A generated script or synthesized file before audible completion is not a pass.
2. Create a one-shot alarm a few minutes ahead with briefing and Read Aloud enabled. Lock the phone and confirm keyguard/dozing. When the alarm raises the full-screen activity, dismiss it normally. Record the character title, mapped cloud speaker, whether the full briefing audibly finished, and the final AI Voice status. The title and speaker must represent the same concrete persona.
3. Create a second one-shot alarm. Leave Cloud TTS enabled, but block the app's network while preserving the Android Debug Bridge (adb) transport; record and restore the original network setting immediately after the run. Lock the phone, dismiss the alarm normally, and verify the same prepared character is used by Android on-device TTS, the briefing audibly finishes, and AI Voice shows On-device.
4. For a forced dual-engine failure, verify AI Voice shows Failed. This can be locked by the Java Virtual Machine (JVM) regression when deliberately breaking both engines on a personal phone would be intrusive.

Evidence for each alarm: scheduled/fired wall time, keyguard state, character title, expected cloud speaker or on-device engine, final AI Voice status, and whether the briefing finished. Do not count a transient `AlarmActivity` focus change, successful synthesis, or an earlier briefing's health value as playback evidence.

For the app-only offline step on the Samsung SM-S928B, first let `BriefingWorker` finish and record the prepared persona. Read the original policy with `cmd connectivity get-chain3-enabled` and `cmd connectivity get-package-networking-enabled com.elroi.lemurloop`. When the original state is `chain:disabled` and `allow`, use:

```bash
adb shell cmd connectivity set-package-networking-enabled false com.elroi.lemurloop
adb shell cmd connectivity set-chain3-enabled true
```

Prove the isolation before locking: shell netcat (`nc`) to `texttospeech.googleapis.com:443` should remain reachable, while the same command through `run-as com.elroi.lemurloop` should fail with a Domain Name System (DNS) error. Do not use the global Hypertext Transfer Protocol (HTTP) proxy as the offline simulation: `HttpURLConnection` may ignore it, and the command can leave separate proxy keys behind. Restore the recorded policy immediately after success, failure, or interruption; for the original state above:

```bash
adb shell cmd connectivity set-package-networking-enabled true com.elroi.lemurloop
adb shell cmd connectivity set-chain3-enabled false
```

On Samsung, the secure Personal Identification Number (PIN) bouncer may own `mCurrentFocus` even while LemurLoop's `AlarmActivity` is top-resumed. Do not automate a tap in that state. Ask the user to unlock, then require both the top-resumed activity and focused window to be LemurLoop's alarm before tapping Dismiss.
