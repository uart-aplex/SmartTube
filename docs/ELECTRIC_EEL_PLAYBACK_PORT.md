# Electric Eel Playback Trial

## Baseline And Scope

- Date: 2026-11-16 (Asia/Taipei).
- Local SmartTube baseline: 32.74, root `ecbd8eb83`, with existing uncommitted sidebar removal and input fixes retained.
- Reference: [Electric Eel 32.70.4](https://github.com/cygnusx-1-org/electriceel/tree/32.70.4), commit `8032bc66167580d340813a403082967177dcafdb`.
- This is a selective playback port, not a fork merge or an upstream 32.76 upgrade.
- Existing Mix autoplay, Member, clock/weather, startup recovery, quiet HTTP, AI BOX startup, and pointer/CX-1 patches remain.

## Included

1. Stop a SABR initialization response at the end of its initialization segment. Do not read and discard the following media segment before requesting it again. Give the first media chunk a finite duration while segment timing is still unknown.
2. Use the fork's Googlevideo fallback construction (`r{fvip}---{mn[1]}`), replacing guessed alternate host names. DASH retries progress from the given host to the alternate and, for GET only, the redirector. SABR POST requests never go to the redirector.
3. Share failed-network memory between DASH and SABR. Do not mark a CDN as failed while Android reports no validated network. Give DASH media reads the same 4-second timeout already used for SABR.
4. Preserve SABR protocol error type/action/status. Fail the transport retry loop, fetch a fresh player response once, then switch client on recurrence. Rejected or missing PoTokens also reach client recovery rather than being ignored until playback stalls.
5. Preserve decoder track/format/name after in-place recovery is exhausted. The first unrecoverable decoder failure restarts the engine; repeated failures on the same video temporarily select AVC (up to 1080p, or smaller for an already-failing AVC format) or AAC in the audio language. Saved format preferences are not overwritten. A source reload reapplies the fallback for that video; another video returns to the saved preference.

The local live-stream timing/wait behavior and caption GET path were deliberately retained. Java functional interfaces requiring newer Android versions were avoided, and the validated-network API is guarded on Android below 6.

## Not Included

- Electric Eel skins, account changes, update mechanism, diagnostics upload, or verbose HTTP logging.
- Its MediaServiceCore warm-up/prefetch implementation and SABR redirect connection prewarming.
- Its partial-response sample deduplication and broader live-stream rewrite.
- Changes after the reference release, including the November 16 all-host retry change.

This trial does not prove that all playback issues are fixed, nor that the TV's codec resource reclamation has been eliminated. Decoder fallback can reduce picture quality for the affected video.

## Test APK

- App name: `SmartTube Playback Test`.
- Application ID: `org.smarttube.playbacktest`.
- Version: `32.74-eel1` (versionCode `2464`).
- Universal APK: `smarttubetv/build/outputs/apk/stplaybacktest/debug/SmartTube_playbacktest_32.74-eel1_universal.apk`.
- Uses the existing local debug signing key. Verified SHA-256 certificate: `dcc7ad2fbf1b647b3449a3d2a36aa814605a0d36f07dee88ba5898854e28a4b0`.
- Parallel installation preserves the stable app and Input Test. The new package has its own settings/login. No credentials are copied automatically.

## Build And Verification

Use the checked-in Gradle wrapper with the existing JDK/SDK. Tasks:

```powershell
.\gradlew.bat :common:testStstableDebugUnitTest :smarttubetv:testStstableDebugUnitTest :exoplayer-library-sabr:testStstableDebugUnitTest :smarttubetv:assembleStplaybacktestDebug --offline
```

On this computer tests use the installed JDK 11 via the temporary init script `C:\Users\uartc\AppData\Local\Temp\smarttube-eel-tests.gradle`; Gradle runs on JDK 17. The local-only SDK path was corrected for this computer. Offline mode initially lacked `auto-value:1.6` for ExoPlayer test utilities; one online run fetched the missing test dependencies, then the build returned to offline mode.

- 151 tests passed: common 74, app 28, SABR 49; zero failures/errors.
- Coverage includes init early termination versus complete media reads, PoToken rejection versus pending/OK, CDN signatures/host fallback/offline/cancellation/HTTP error handling, temporary codec fallback and saved preferences, existing Mix autoplay, clock conditions, and pointer/CX-1 navigation.
- APK build and signing verification passed.
- No connected ADB devices or discovered wireless debugging services were available during the build. No installation or real-device playback claim has been made.

## Device Comparison

Use the same device, account, network, video, quality, subtitles, and network engine in both packages. Compare first launch and subsequent opens; include both DASH and SABR where available, plus 4K AV1, 1080p AVC, subtitle toggling, resume/seeking, and Mix with continuous playback disabled. Watch the first 15 seconds and then at least two minutes.

The previously reported sample is `https://www.youtube.com/watch?v=_xG3Pd0HmdA`. For the MiTV incident, retest the same 4K AV1 + Opus video after a clean app start. Inspect short error/recovery logs and time-to-first-frame; do not enable full HTTP body logging. Check for `eel-playback-v1`, CDN fallback, decoder reinitialization, and `Fixing stalled client` events. A working picture after fallback is a recovery result, not evidence that system resource reclamation was fixed.

## Eel2: Frozen Playback Clock On LEAP-S1

The installed `32.74-eel1` failed the user's first-video test on LEAP-S1 (32-bit Android). Video `kqqraGvoqVs` stopped around 59,821 ms. SABR video requests repeatedly named 62,125 ms and a 2,000 ms backoff; the media session stayed PLAYING with 65,625 ms buffered. No 403 or decoder-reclamation error appeared in the captured window.

A short JDWP inspection confirmed that the main thread was idle, the playback monitor kept sampling the unchanged position, and `isPlaying()` still returned true. The existing startup monitor intentionally limited recovery to positions within the first 10 seconds. Therefore its healthy-looking engine state plus later position left this freeze unhandled. This does not establish why SABR stopped delivering useful media.

`32.74-eel2` adds a separate 10-second playback-clock watchdog for VOD beyond the startup window. It preserves the existing startup loop detector. It resets observations on pause/seek, excludes unknown duration and the final 1.5 seconds, preserves cooldown/three-attempt limits across same-video reloads, and uses the existing immediate client switch with `pendingPosMs` to resume from the stuck position. It does not rely on `isPlaying()` to detect a freeze.

159 tests passed (common 82, app 28, SABR 49), including eight new watchdog cases. Build: `SmartTube_playbacktest_32.74-eel2_armeabi-v7a.apk`. The original stable app is unchanged. Universal and ARM update attempts initially failed with `INSTALL_FAILED_INSUFFICIENT_STORAGE`; `/data` had about 283-313 MB free. User-authorized `pm trim-caches 768M` did not free enough space. No app data was cleared.

The user subsequently requested removal of Google Play Games (`com.google.android.play.games`). Its update was uninstalled, then its preinstalled base was removed for user 0 (the read-only ROM copy remains). Available space increased to about 618 MB. The ARM `eel2` APK then installed successfully with `adb install -r`; installed version `32.74-eel2` was verified. Playback Test login/settings and the original stable app were retained. A command to reopen the sample video was blocked by execution policy, so real-video verification awaits the user's manual playback.

## Eel2 Follow-Up And Unmodified Fork Control

The user reported a brief black buffering screen that recovered, followed by another persistent freeze. The later captured video was `MYaj7BSS30s` (not the earlier sample). Media session: PLAYING, position 59,831 ms, buffered 65,600 ms. SABR video requests repeated 61,600 ms with 2,000 ms backoff (request numbers already above 1,470).

JDWP confirmed the new watchdog's `attempts` was 3: its bounded recoveries had run and were exhausted, not silently disabled. Loaded client: `WEB_SAFARI`. On the active SABR stream, the processor's protection status was `ATTESTATION_PENDING`, and a token was present (only presence was checked; its value was not printed). This is evidence to investigate attestation, not proof that every stall has the same cause. Raising the retry limit alone is not a root fix. Debugger breakpoints were removed, the VM resumed, and the forwarding port removed.

The user approved an unmodified fork control. Installed `ElectricEel_stable_32.70.4_armeabi-v7a.apk` from the fork's GitHub release; SHA-256 matched its published digest `04962d24c41ef09ac998df1329ad0be0d931c343a4bdfe6e27d4e6be8c302e66`. Package: `org.cygnusx1.electriceel.stable`, version 32.70.4. Stable SmartTube and Playback Test were preserved. Remote video launch was blocked by execution policy; the user was asked to start Electric Eel and the same video manually. No successful control-playback result has yet been established.

## Unmodified Fork Control Result

The user manually opened Electric Eel 32.70.4 and reported playback started. The captured TV screenshot omitted the video layer (black with clock), but the user confirmed visible moving video on the TV; the screenshot is therefore not treated as a playback failure.

At the former stall point the user observed approximately a one-second held picture and a single spinner, followed immediately by continued playback, without the black-screen transition seen in the local trial. The captured fork SABR requests progressed from about 28-30 seconds to 100-150 seconds, then 160-203 seconds for video and 160-200 seconds for audio, with `backoffTimeMs=0` in those later requests. The process remained `23759` during observation, and its audio track was active. No matching persistent 60-second request loop appeared in the inspected window.

This establishes a successful passage of the reproduced stall point for the unmodified fork on this device/video, with a brief interruption still present. It does not establish universally stall-free playback, nor exactly matched account, quality, client, network engine, or subtitle settings. Media-session position fields were stale between events, so the report distinguishes request timestamps from exact playback position. The first selective port plus a clock watchdog was insufficient; follow-up comparison should include the fork's MediaServiceCore/token handling and remaining SABR response processing, not merely increase retry limits.

## Attribution

Adapted from the GPL-licensed Electric Eel fork and its ExoPlayer modules. Relevant source history:

- [Googlevideo fallback](https://github.com/cygnusx-1-org/electriceel/commit/79ceafaef4c7384c02d740d921694f11e21b1909)
- [SABR protocol error propagation](https://github.com/cygnusx-1-org/electriceel/commit/3554e52f81bbc61397c5497c720e2ecc88f32510)
- [Reference SABR extractor](https://github.com/cygnusx-1-org/electriceel/blob/32.70.4/exoplayer-amzn-2.10.6/library/sabr/src/main/java/com/google/android/exoplayer2/source/sabr/parser/misc/SabrExtractorInput.java)
- [Reference decoder fallback](https://github.com/cygnusx-1-org/electriceel/blob/32.70.4/common/src/main/java/com/liskovsoft/smartyoutubetv2/common/exoplayer/errors/DecoderErrorFallback.java)
