# SmartTube 32.93 Local Reintegration

Date: 2026-12-11

## Reason And Scope

CodexShuttle restored the company's older workspace over this computer's newer
workspace. The current source was 32.87 even though a TV still had a locally
built 32.93 installed. Logs from the earlier 32.93 build remain in the user's
temporary directory. This is a fresh upstream reintegration, not a claim to have
recovered every change from that earlier build byte-for-byte.

Only the SmartTube workspace was updated. CodexShuttle and the separate Electric
Eel workspace were not modified. No APK was installed and nothing was pushed.

## Revisions And Backup

- Previous root: `38d9e40ad7bad00c5e2ee609e666ec204e7612c5`.
- Upstream SmartTube: `0fa4c75120950ba951684ee9ba6b02895e449f4e` (32.93).
- Upstream-pinned MediaServiceCore: `7ceb22357baf9eb55b8ef1ed8f5475db473e6929`.
- Local MediaServiceCore merge: `3752e7ec389d1113b0d0522616ec7806c704197b`.
- SharedModules remains `4dd54e969af800f98dbe94800ab251eef1e22431`, including
  upstream `3ba376d`, quiet HTTP logging and closed file-read streams.
- Root and both direct submodules each have the backup branch
  `backup/pre-32.93-reintegration-20261211` at their pre-update revision.

MediaServiceCore/master already had an additional `ee5956fe` warm-up change when
checked. This build deliberately follows the main repository's pinned revision,
not an unreferenced dependency head.

## Merge Decisions

- Keep Mix autoplay, Member metadata, idle clock/weather, startup ANR fixes,
  quiet HTTP logging, mobile FIT migration and pointer/CX-1 navigation patches.
- Keep startup/stall observation and decoder fallback, together with the existing
  targeted SABR protocol recovery.
- Use upstream's unified SABR reload/backoff/PoToken error action and shared retry
  budget. Update tests for the new PoTokenError type and renamed recovery method.
- Remove the legacy regular-video forced-SABR preference and its unused helpers.
  Restore upstream's DASH-first selection when adaptive DASH formats are usable,
  with SABR remaining available through the normal upstream selection path.
- Keep successful-client persistence with the upstream token changes.
- Preserve the local clock rule that active playback prevents activation.

Included upstream changes cover TV/Web PoToken generation and caching, JS runtime
warm-up/reuse, earlier player-cache warm-up and cached subtitle language lists.

## Verification

- Common unit tests: 93 passed.
- App unit tests: 36 passed.
- SABR unit tests: 122 passed.
- Focused MediaServiceCore tests: 28 passed across ConnectionErrorsTest,
  AuthHeaderTest, PoTokenFailureTest and KeptTokensTest (not the entire API suite).
- Total: 279 passed, zero failures/errors.
- ststableDebug and stinputtestDebug built successfully offline.
- Stable package: `org.smarttube.stable`, version 32.93, versionCode 2483.
- Signing certificate SHA-256:
  `dcc7ad2fbf1b647b3449a3d2a36aa814605a0d36f07dee88ba5898854e28a4b0`.
- APK SHA-256:
  `f10b70dc74f95f51ea26714d358e888bb9c096666e94f5ecbc6a3518b05e5281`.
- Existing home JDK 17, test JRE 11, Android SDK and Gradle 7.5 were reused.
- Ignored local.properties now points to this machine's `E:/work/tools/android-sdk`.
- No hardware playback validation; test/build success does not establish a fix
  for the TV's HTTP 403 or stalled playback.

## Deliverables

Dated universal APK:
`E:/APP/outputs/SmartTube-32.93-reintegrated-20261211/SmartTube_stable_32.93_reintegrated_20261211.apk`

Standard APK outputs remain under:
`smarttubetv/build/outputs/apk/ststable/debug/`
and `smarttubetv/build/outputs/apk/stinputtest/debug/`.

Build log:
`C:/Users/UART/AppData/Local/Temp/smarttube-3293-reintegrate-20261211.log`

Token test log:
`C:/Users/UART/AppData/Local/Temp/smarttube-3293-reintegrate-token-tests.log`
