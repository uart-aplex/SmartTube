# Local SmartTube 32.83 Update

Date: 2026-11-25

## Source Revisions

- SmartTube upstream: `b6a1c8221fa395f91786d29202454b864df2a91e`.
- MediaServiceCore upstream: `09a1e13d2aeb7fb5f275c0d1f434cd56775da66a`.
- SharedModules upstream: `3ba376dd50714984705314680d9a28a24c06a96d`.
- Root upstream merge: `163d420f64d5744c1a1c90d42645328839832713`.
- Root dependency follow-up: `e71b05dc6`.
- Local MediaServiceCore merge: `64a0668463308883effe011d61e4e818c118b90b`.
- Local SharedModules: `4dd54e969af800f98dbe94800ab251eef1e22431`.

Both direct dependencies and MediaServiceCore's nested SharedModules were updated.
Pre-update work was restored from retained stashes, not discarded:

- Root: `f0e9a82e3d359ae932af18d83fb1c61487d659f2`.
- MediaServiceCore: `bd967a5d74fc902e26be322f8377d2dae55725b3`.

## Included Upstream Changes

- 32.82: player script download failures throw instead of caching invalid or
  incomplete extractor state; player download retries increased to three.
- 32.83: buffering/errors within the final three seconds of a regular video
  finish playback instead of reloading the watched video from zero.
- Skip unnecessary shared-storage permission checks on Android versions newer
  than API 23, avoiding potentially blocking startup I/O on the main thread.
- Write settings through a synced temporary file before replacing the original.
- Locale-independent client/proxy name parsing and updated player script URLs.

These changes do not prove that all startup loops, stalls, or device ANRs are
resolved. Physical-device regression testing is still required.

## Preserved Local Behavior

Mix autoplay, Member, idle clock/weather, quiet HTTP logging, startup/stall
recovery, successful-client persistence, mobile FIT framing, pointer dragging,
CX-1 focus/navigation, and existing experimental playback patches remain.
The removed experimental Mix sidebar stays removed. The separate Electric Eel
workspace was not changed. No changes were pushed to GitHub.

The ErrorFixerController merge retains the upstream near-end guard before local
decoder/SABR/startup recovery. Three regression tests cover end buffering, end
source errors, and the duration/live/boundary exclusions.

## Local File Read Follow-up

The new upstream FileHelpersTest initially failed on Windows: getFileContents
left its FileInputStream open, preventing replacement of the destination on the
second write. A scoped try-with-resources fix closes the read stream. The
upstream atomic-write tests then passed without changing their assertions.

## Verification And Artifacts

- Common tests: 90 passed.
- App tests: 36 passed.
- SABR tests: 49 passed.
- SharedModules FileHelpersTest: 2 passed (focused selection, not the full suite).
- Total: 177 passed, zero failures/errors.
- Offline builds: ststableDebug and stinputtestDebug succeeded.
- Stable package: `org.smarttube.stable`; version 32.83, versionCode 2473.
- Stable certificate SHA-256:
  `dcc7ad2fbf1b647b3449a3d2a36aa814605a0d36f07dee88ba5898854e28a4b0`.
- No ADB device was connected; no installation or hardware playback validation.

APK paths relative to the repository:

- `smarttubetv/build/outputs/apk/ststable/debug/SmartTube_stable_32.83_universal.apk`
- `smarttubetv/build/outputs/apk/stinputtest/debug/SmartTube_inputtest_32.83_universal.apk`

Office build uses the existing Temurin JDK 17, Android SDK under the user profile,
and checked-in Gradle 7.5 wrapper JAR. Tests use the existing JDK 11 runtime via
`C:/Users/uartc/AppData/Local/Temp/smarttube-3283-tests.gradle`. The ignored
local.properties was corrected from the other computer's SDK path. No toolchain
or dependency upgrades were needed.
