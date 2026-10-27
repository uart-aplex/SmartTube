# Local 32.68 Stable Upgrade

## Source Snapshot (2026-10-27)

- Baseline: `93af7fd4a` (local 32.67 with caption fixes).
- Official stable tag: `32.68s`, commit `94553dd7151e8a911926ef2c9e3ef30fca007b48`.
- MediaServiceCore stable pin: `b83ff1db5cdd8de097bd811eafd907b344b27e87`.
- MediaServiceCore local merge: `4dfc0f815e876defaa5f8187bd2130d811ab0429`.
- SharedModules stable pin: `d4f09b11133036d90826baf012e120d06486ae73`.
- SharedModules retains local quiet-HTTP merge `78be1a9f2`.

This update deliberately follows the stable release tag, not current master.
Post-release SABR live experiments, client API renaming and later remote-control
initialization changes are excluded.

## Included Changes

- Lazy WorkManager initialization and optional-task direct-boot protection.
- DNS recovery changes from the stable release, including app restart after
  a DNS configuration change.
- Null video ID protection and MStar hardware-decoder classification.
- Existing subtitle-source and SABR recovery fixes remain included.

## Preserved Local Patches

- All three Mix fixes, including CLOSE/PAUSE playlist continuation.
- Member metadata/UI support.
- Quiet HTTP body/profiler interceptors, including debug builds.
- Fast startup loop/stall detection and confirmed playback-client persistence.
- Black clock/date/weather screensaver, movement, key dismissal and playback guard.
- Internal-cache-only update provider for the AI BOX startup ANR workaround.
- Stable package ID and original local signing certificate.

## Validation

- Offline common unit tests and stable-debug APK build succeeded with JDK 11
  and the existing SDK/wrapper.
- All 31 common tests passed: 3 SafeWorkManager, 2 SABR recovery, 4 Mix,
  10 screensaver, 11 startup playback and 1 update-provider.
- SafeWorkManager tests cover missing-context cancellation and direct-boot error
  classification, not a real device boot or full worker execution.
- APK package verified as `org.smarttube.stable`, version 32.68 / 2458.
- Original signing certificate matched; internal-cache-only provider verified.
- Packaged manifest has no WorkManagerInitializer metadata, as required for
  lazy initialization. MainApplication implements Configuration.Provider.
- Universal APK SHA-256:
  `92EC121330BA0E1CDDD48DBC85A581A78491425B01970467CAE22D4B6C0BF030`.

Real-device playback and startup validation remain required.
No GitHub push or device installation is included in this local-only update.
