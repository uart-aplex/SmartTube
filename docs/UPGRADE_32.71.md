# Local 32.71 Stable Upgrade

## Source Snapshot (2026-11-08)

- Previous local baseline: `1979f240388a20a01b91ee3e207c3202927fd068` (32.68).
- Official release: `32.71s`; version 32.71 / 2461.
- MediaServiceCore upstream pin: `4010903f075bbef0721bf6789b0d7707e9155726`.
- MediaServiceCore local merge: `f0a76647`.
- SharedModules upstream pin: `5b6b5d1d3ba670e3f89edef1d1394a7562251f2c`.
- SharedModules local merge: `726e7380` (quiet HTTP diagnostics retained).

This update follows the official stable release, not unreleased 32.72 master.

## Included Changes

- Live-stream hotfix: experimental SABR live formats are preference-controlled.
- Optional live-edge catch-up setting and experimental DIAL discovery.
- Cached Rx thread pool restored upstream to avoid running network work on the
  calling UI thread when a bounded pool is full.
- Long-buffering DNS recovery only changes DNS at position zero.
- The unreliable PoToken attestation exception propagation was reverted upstream;
  temporary verification failures are not treated as definitive playback errors.

## Preserved Local Patches

- Mix next-item priority, playlist endpoint selection and CLOSE/PAUSE continuation.
- Member metadata and UI support.
- Quiet HTTP interceptors in debug builds.
- Fast startup loop/stall recovery and successful-client persistence by enum name.
  Persistence now uses the renamed upstream CLIENT_LIST/mNextClient API.
- Black clock/date/weather screensaver and active-playback guard.
- Internal-cache-only update provider for the AI BOX startup ANR workaround.
- Existing stable package and original debug signing certificate.
- Traditional Chinese custom strings retained alongside upstream translations.

These changes do not establish that every 403, startup loop or device ANR is fixed.

## Validation

- Offline build succeeded using the existing JDK 17, Gradle 7.5 and Android SDK;
  Robolectric tests ran under the existing Java 11 test runtime.
- All 35 common tests passed: 4 client persistence, 2 SABR recovery, 4 Mix,
  3 SafeWorkManager, 10 screensaver, 11 startup playback and 1 update-provider.
- APK package: `org.smarttube.stable`, version 32.71 / 2461.
- Original signing certificate SHA-256:
  `dcc7ad2fbf1b647b3449a3d2a36aa814605a0d36f07dee88ba5898854e28a4b0`.
- Internal-cache-only provider verified; packaged manifest contains no
  WorkManagerInitializer metadata.
- Universal APK SHA-256:
  `77F34D2D42FC54947B35E680350BF3791BCBB69B6D2468B13D2FCDA7CA8F317A`.
- Xiaomi MiTV_MOEU0 at `192.168.0.230`: replacement installation succeeded
  without clearing app data; installed version confirmed as 32.71 / 2461.
- Cold launch completed in 9.257 seconds; screenshot confirmed populated home
  screen. No ANR/crash events were found in the inspected recent event log.
- Automated launch of the supplied video URL was blocked by execution policy.
  Real playback, Mix continuation, CC and extended stability remain unverified
  on the device and require manual testing. This was not a TV reboot test.

No GitHub push is included in this local update.
