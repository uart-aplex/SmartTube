# Local 32.74 Upgrade

## Source Snapshot (2026-11-13)

- Previous baseline: `7775a75cb89adeb4127cb2c96027311914a3affc` (local 32.71).
- Upstream release tag: `32.74` (Beta), commit `ab04c75fa1ea19604cfb8a3dc6d5dfb719f0ec53`,
  version 32.74 / 2464.
- MediaServiceCore upstream pin: `b3d561f53cedca04d642b6e7f914f19b4536ce69`.
- MediaServiceCore local merge: `983a3e8b`.
- SharedModules local pin unchanged: `726e7380ea3de74c9b0f4b4afa34cc2e30c12cc3`.

The ststable build flavor preserves the installed local package ID. It does not
make this Beta upstream baseline an official stable release.

## Included Changes

- Authentication checking and playback nonce generation occur for each client
  attempt, matching the upstream PoToken attestation hotfix.
- Client switching now belongs to FormatInfoWrapper rather than VideoInfoService.
- Unplayable videos can return an error result instead of an empty result.
- One SABR-specific reload attempt before falling back to other error handling.
- Restricted-video allowance is updated per video according to child mode.
- Mix visibility filtering, Shorts detection and dialog layout updates.

## Preserved Local Patches

- Mix next-item priority, playlist endpoint selection and CLOSE/PAUSE continuation.
- Member metadata, badges and UI.
- Quiet HTTP diagnostics, including Debug builds.
- Startup loop/stall monitoring and successful-client persistence by enum name.
  Persistence and loaded-client tracking moved to FormatInfoWrapper, covering both
  Innertube and legacy providers without a second nonce reset in VideoInfoService.
- Clock/date/weather screensaver and active-playback guard, including embedded
  playback. Upstream's embed exception must not show the clock over playing video.
- Internal-cache-only update provider and lazy WorkManager startup behavior.
- Original package ID and signing key for replacement installation.

The client persistence tests now target FormatInfoWrapper. SABR tests cover the
new single-reload limit as well as recovery precedence over generic source errors.

## Validation

- Offline Gradle build and all 36 common unit tests passed using the existing
  JDK 11 and Android SDK. No toolchain downloads or cache clearing were needed.
- Tests: 4 migrated client persistence, 3 SABR recovery, 4 Mix priority,
  3 SafeWorkManager, 10 screensaver, 11 startup monitor and 1 update-provider.
- APK: `smarttubetv/build/outputs/apk/ststable/debug/SmartTube_stable_32.74_universal.apk`.
- Package verified as `org.smarttube.stable`, version 32.74 / 2464.
- Signing certificate SHA-256 matches the original local key:
  `dcc7ad2fbf1b647b3449a3d2a36aa814605a0d36f07dee88ba5898854e28a4b0`.
- Internal-cache-only provider and absence of eager WorkManagerInitializer
  metadata verified in the packaged APK.
- APK SHA-256: `0CF9CFF7F8278CC3AD463923A8D0F72A9696D34CF8A77FC62B3FBFEF310C44AE`.
- Real-device playback, captions, Mix continuation and long-term stability have
  not been tested for this APK. Passing unit tests does not prove all stalls,
  403 errors or device-specific ANRs are resolved.

No device installation or GitHub push is included in this update.
