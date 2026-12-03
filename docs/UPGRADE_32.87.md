# Local SmartTube 32.87 Update

Date: 2026-12-03

## Sources And Backups

- SmartTube upstream: `674aca9b36b4c58aa29d68006d00d98122a9120f`.
- MediaServiceCore upstream: `04c8dff1c433a31590953d3e667ab62cb978bb84`.
- Local MediaServiceCore merge: `54232ec2`.
- SharedModules remains at local `4dd54e9`, including upstream `3ba376d`,
  quiet HTTP logging, and the file-read stream closing fix.
- Pre-update root stash: `296cb478a041975b20bc47c8a3cc669aab90de96`.
- Pre-update MediaServiceCore stash: `83e25f86970acd4c690aad5c68a8831c53816db8`.
- Root snapshot before merge: `4ba915893`.

No changes were pushed to GitHub. The separate Electric Eel workspace was not changed.

## Merge Decisions

The complete SABR module now matches upstream/master at the revision above.
This deliberately replaces overlapping old experimental Electric Eel port code
with the author's integrated implementation, including its tests. The prior
implementation is preserved in the snapshot and stash.

Mix autoplay, Member, clock/weather, mobile FIT preferences, pointer dragging,
CX-1 navigation/focus, startup/stall monitoring, and decoder fallback remain.
The removed experimental Mix sidebar stays removed.

ScreensaverManager keeps the local rule that any active playback, including an
embedded preview, prevents clock activation. Upstream's muted-preview dimming
condition was not applied to the local clock implementation.

Legacy protocol recovery no longer intercepts PoToken errors ahead of upstream's
position-aware recovery. Other protocol and decoder recovery remain. New tests
check this separation, paused-buffering behavior, and the periodic error guard.

## Verification

- Common unit tests: 93 passed.
- App unit tests: 36 passed.
- SABR unit tests: 122 passed.
- Total: 251 passed, zero failures/errors.
- Offline ststableDebug build succeeded using the existing JDK 17/Gradle 7.5.
- Test processes used the existing JDK 11 via the 32.83 temporary init script.
- Stable certificate SHA-256:
  `dcc7ad2fbf1b647b3449a3d2a36aa814605a0d36f07dee88ba5898854e28a4b0`.
- TV at `192.168.0.127`: installed 32-bit ARM APK with `adb install -r` successfully.
- Installed package: `org.smarttube.stable`, version 32.87, code 2477.
- App launched after installation. Playback improvement still requires retesting
  the same video; installation success is not evidence the stall is resolved.

Before the update, media_session showed buffering at 4096 ms with no buffered
progress beyond that position, despite local recovery switching TV to TV_SAMSUNG.
Logs did not establish RAM exhaustion, a fatal codec failure, or HTTP 403.

APK relative path:
`smarttubetv/build/outputs/apk/ststable/debug/SmartTube_stable_32.87_armeabi-v7a.apk`.
