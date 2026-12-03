# TV Codec Reclaim Incident (2026-11-15)

## Device And App

- TV: MiTV_MOEU0 / ladybird at 192.168.0.230.
- Installed stable package: org.smarttube.stable, version 32.74 / 2464.
- No APK installation, persistent settings change, data clear, or TV reboot was performed.

## Observed Failure

Playback repeatedly reported MediaCodec errors. Logs explicitly contained
`Released by resource manager`, codec reclaim operations, and attempts to use
already released codecs. Flush/stop during renderer teardown also threw.

- Video: 3840x2160, 24 fps, AV1, format 401, approximately 26.8 Mbps;
  decoder c2.mtk.av1.decoder.
- Audio: Opus, stereo, 48 kHz, format 251; decoder c2.android.opus.decoder.
- Both video and audio codec instances were reclaimed during repeated recovery.
- Local in-place decoder recovery exhausted its three attempts and the app
  repeatedly retried playback. The displayed codec name was CodecNameUnknown.
- Before restart: MemAvailable 573532 KiB, SwapFree 7616 KiB of 614396 KiB swap;
  app PSS approximately 189 MB, swap PSS approximately 47 MB.

The resource-manager messages establish reclamation, not its underlying trigger.
Low swap headroom alone does not establish that insufficient physical RAM caused
the incident. No evidence in the inspected failure path identified HTTP 403.

Android documentation says a reclaimed codec has reached a terminal state and
must be released:
https://developer.android.com/reference/android/media/MediaCodec.CodecException#ERROR_RECLAIMED

## Recovery Test

With explicit user approval, force-stopped only SmartTube and relaunched its
SplashActivity. The process changed from PID 17002 to 15866. The user replayed
the same video and confirmed the picture returned.

Logs confirmed the same AV1 4K video and Opus audio formats, with no corresponding
codec-error/recovery messages during the follow-up observation. SmartTube's media
session reported PLAYING with no error. After restart, MemAvailable was 530796 KiB
and SwapFree was 96476 KiB. No quality downgrade was applied.

This is a successful workaround, not a proven permanent fix. Recurrence should be
captured before restarting: inspect codec/resource-manager events and test whether
full player teardown can recover without an app restart. Avoid globally forcing
software decoding or overwriting the user's saved format preset without evidence.

## Separate Diagnostic Issue

The local MediaCodecRenderer declares a codecName field for error messages, but
initCodec uses a shadowing local variable rather than assigning the field. This
explains the unhelpful CodecNameUnknown message; it does not explain reclamation.
No renderer code was changed during this incident investigation.
