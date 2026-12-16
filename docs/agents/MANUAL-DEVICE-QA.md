# Manual device QA

Gotchas from walking checklists on a real phone. Keep this short; product rules stay in specs.

## Wireless debugging: empty device list

Check three things, in order, before calling the phone flaky or the build broken. Seen 2026-12-10 on the Samsung SM-S928B: multicast DNS (mDNS) stayed empty, and the phone still connected once the right server and port were used.

1. **One server.** `Address already in use` from `adb start-server` means something already listens on `127.0.0.1:5037`. Run `lsof -nP -iTCP:5037 -sTCP:LISTEN` and read that process's working directory before stopping it. Another chat's `adb fork-server` is machine-wide, including after launchd adopts it. Leave exactly one server.
2. **The server opens the LAN socket.** Clients only talk to `127.0.0.1:5037`. If ping and a raw TCP connect to the phone's wireless-debugging port succeed, and `adb connect` fails immediately with `Operation not permitted` or `No route to host`, that server cannot open the local network. Stop it and start one server from a shell that can already open that port. A sandboxed shell can print the same words for a different reason; when an unsandboxed TCP connect already reached the phone, restart the server. Seen 2026-12-13 on the SM-S928B: ping and the port succeeded, `adb connect` said `No route to host`, and a new server connected.
3. **The phone's connect port.** `adb mdns services` can stay empty while the phone is reachable. Read the connect `IP:port` from Developer options → Wireless debugging. The pairing dialog has a different port and a 6-digit code; ask for those only when connect fails for a protocol reason. A phone that was paired earlier can `adb connect` straight to `device`. Run `adb devices -l` again a few seconds later. The row must say `device`. It may show `ip:port` rather than the USB serial. The port changes when wireless debugging restarts, including after airplane mode. If that address does not answer ping, the phone is not there. Restarting adb does not find it.

## After reboot

- Wireless debugging often drops across reboot. Wait for unlock, then follow [Wireless debugging: empty device list](#wireless-debugging-empty-device-list) before treating “no device” as a product failure.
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
- **USB + wireless debugging** can both show the same SM-S928B (`adb devices` → two serials). Set `ANDROID_SERIAL=…` (or `adb -s`) every session or dumps/taps fail with “more than one device.”
- **Figurative digit size (Compact/Default/Large):** Settings → **Help & System**, then scroll to the segmented control. Settings search can find the figurative titles but does not expose the size chips.
- **Figurative clamp / fontScale QA:** Edit Alarm → **Preview**; compare the time-row `content-desc` bounds in px across size steps (and at `font_scale` > 1). Large≈Default under width clamp is expected on ~384 dp Preview — see figurative `LESSONS.md` / SPEC device checklist.
- **SM-S928B screenshot density.** `screencap` is 1080×2340 at about 450 dpi, not 3×. 16 dp is 45 px.
- **Plain timer or stopwatch numbers.** Read `is_figurative_lemur_digits_enabled` in `files/datastore/user_settings.preferences_pb` before calling the row broken. The size step can still be `large` while that flag is false. When it is on, the digit row is a `content-desc` under the name, and the stopwatch centiseconds are their own text node.

## Timer voice cues

Optional spoken progress on countdown timers only. **Half-asleep checkbox script:** [TIMER-VOICE-CUES-HALF-ASLEEP-QA.md](TIMER-VOICE-CUES-HALF-ASLEEP-QA.md).

If screen-off last-10 fails on API 34/35 after honest proof, stop and ask before cutting scope.
