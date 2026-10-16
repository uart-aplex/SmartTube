# Local 32.67 Upgrade

## Source Snapshot (2026-10-16)

- Local baseline: `23ea5ef29` (32.60).
- SmartTube upstream: `e2436a44f1b134eb593f5b677ae0417d914cc4d7`.
- MediaServiceCore upstream: `7f36935513f55ba3f76f40427b339146a5b52f13`.
- MediaServiceCore local merge: `541c3e2171ea101319edb97e7255765a277091f0`.
- SharedModules upstream: `890f94fcda4b3b11eeea161b7ceb06e27ac0bfe9`.
- SharedModules local merge: `053ebc202b35c948446671efc8fada0d2140aed7`.
- Version 32.67 / 2457, built from upstream development sources with local patches.

## Playback Changes

- SABR ReloadPlayerResponse now causes a fresh player request with the supplied
  reload token instead of repeatedly loading initialization chunks.
- Long server backoff responses propagate to recovery. The current upstream
  implementation reloads the video; it does not simply sleep for backoffMs.
- SABR media reads time out after 4 seconds, allowing alternate-CDN selection.
- Failed CDN networks are avoided in-process for 30 minutes where alternatives exist.
- A failed seek keeps its target across retries, avoiding an unintended restart at zero.
- Engine errors reset the buffering detector.
- PoToken thread-safety and playback-format cache race fixes are included.

## Merge Decisions

SABR reload/backoff handling runs before the local generic startup source-error
counter. Explicit server control responses must not be mistaken for repeated
startup transport failures. Position-loop/stall monitoring, confirmed-client
persistence and the local beta-only 403 recovery remain in place.

All local Mix fixes are retained, including WatchNext renderer selection and
CLOSE/PAUSE playlist continuation, which upstream has not fully adopted.
Member support, quiet HTTP interceptors, clock/weather with playback guard,
and the internal-cache-only update provider remain unchanged.

The stable package ID and original local debug signing key are retained.
This is not a newly published official stable release. Neither automatic device
installation nor GitHub publication is part of this local update.

## Validation

- Offline `:common:testStstableDebugUnitTest` and
  `:smarttubetv:assembleStstableDebug`: successful.
- All 28 common tests passed: 2 SABR recovery integration/error-policy,
  4 Mix selection, 10 screensaver, 11 startup playback and 1 update-provider.
- All 9 upstream SabrCdnSelectorTest cases passed using JDK 11 javac/JUnitCore
  against the original source files and existing cached JUnit/annotation jars.
- The Gradle SABR test task could not run offline because its testutils dependency
  needs uncached auto-value 1.6. The standalone run above covers only the CDN
  selector tests, not the entire SABR Gradle test suite. No new dependencies
  were downloaded and no testutils/build configuration was changed.
- Packaged APK verified as `org.smarttube.stable`, 32.67 / 2457.
- Signature matches the original local certificate; internal-cache-only update
  provider verified in the packaged APK.
- Universal APK SHA-256:
  `759CFB0578707D321A5A1A257BBE074EB8AEAAFA6D9D7BC8FBC5BE8C9E7B1727`.

Real-device startup, Mix, CC and sustained playback tests remain required.
No device installation or GitHub push was performed in this update.
