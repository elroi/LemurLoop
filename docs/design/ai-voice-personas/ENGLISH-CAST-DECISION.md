# English cast decision

The app owner selected one speaker per character after the neutral and character auditions. The selections resolve to four distinct Google Cloud Text-to-Speech (TTS) Chirp 3 High Definition (HD) speakers. The delivery settings below are the ones used for the character audition.

| Persona | Stored identifier | Selected clip | Provider speaker | Speaking rate | Runner-up clip |
|---|---|---|---|---:|---|
| No-Nonsense Coach | `COACH` | `7A141C` | `en-US-Chirp3-HD-Orus` | 1.05× | `21214A` |
| Dry Best Friend | `COMEDIAN` | `088AC6` | `en-US-Chirp3-HD-Aoede` | 1.00× | `04911C` |
| Calm Oddball | `ZEN` | `C6902A` | `en-US-Chirp3-HD-Iapetus` | 0.92× | `5224B3` |
| Excited Teammate | `HYPEMAN` | `C7A1AB` | `en-US-Chirp3-HD-Fenrir` | 1.12× | `1B2B0F` |

Pitch used the provider default for all four. The local audition archive preserves the shortlist, scripts, recordings, and manifest with the settings, clip identities, and hashes. The listener supplied selections. Scores and reasons were unspecified.

## Full-cast comparison

The app owner approved the lineup after the full-cast comparison. It used the same neutral briefing for all four speakers, with default pace and matched listening levels. Playback order was Dry Best Friend, Excited Teammate, Calm Oddball, then No-Nonsense Coach.

The first app integration binds the four speakers to the existing English persona identifiers and updates preview copy, caching, and playback fallback. The approved cast does not determine how to generate the longer persona scripts, resolve Surprise across a complete briefing, or prepare cloud audio before ring time. Hebrew persona writing and voice casting remain deferred.

## Android smoke test

On 2026-12-16 the Samsung SM-S928B ran the verified local voice build. The app accepted a valid speech-only key. All four picker previews created the expected versioned audio file and started playback. The app owner also confirmed the previews sounded good with cloud speech both enabled and disabled.

- The 12:55 cloud Quick Alarm rang, dismissed, played the briefing through Android's media player, and finished naturally.
- The 12:59 Quick Alarm with cloud speech off rang, dismissed, and reached the on-device speech engine's start and completion callbacks.

Both one-time alarms disabled themselves. The test temporarily excluded calendar, weather, and daily facts, then restored the original options and expired the test briefing cache.
