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

## Follow-up Update (2026-10-17)

- SmartTube upstream: `e68ca7b4c9886917434d323cf697944d43e8802f`.
- MediaServiceCore upstream: `7c2451ea9aaff623d53ef1fceaf863a9cfe16cf5`.
- MediaServiceCore local merge: `d426966aabb9cc9ec9f0255cdbd5655e75b03158`.
- SharedModules upstream: `d4f09b11133036d90826baf012e120d06486ae73`.
- SharedModules local merge: `78be1a9f27cf1479cf0299a47e79f4a1c59c8938`.
- Avoid selecting auto-dub transcripts as translation sources; handle empty
  caption/translation lists. These are not AI translation changes.
- Upstream OkHttp proxy setup restored; quiet HTTP diagnostics remain disabled.
- Version remains 32.67 / 2457. Use the source snapshot and APK hash to distinguish
  this rebuild from the October 16 build.

Current machine paths differ from the office setup: SDK is
`E:/work/tools/android-sdk`, compiler JVM is `E:/work/tools/jdk-17`, and unit
tests use `E:/work/tools/jre-11-tests/jdk-11.0.32.1+1-jre/bin/java.exe`.
An untracked temporary Gradle init script sets `Test.executable` to Java 11;
the checked-in wrapper, plugins and dependency versions remain unchanged.
`local.properties` is ignored and contains only the current SDK location.

- Offline App tests and APK build succeeded; all 28 common tests passed again.
- APK signature matches the original certificate; package and internal-cache-only
  provider verified in the built APK.
- Rebuilt universal APK SHA-256:
  `9A02AED55841F9FF9B8222225A37F114785A37D7881E668BBDCD7D4FB79B062B`.
- In-place installation on the requested Xiaomi MiTV_MOEU0 succeeded without
  clearing app data. Installed version confirmed as 32.67 / 2457.
- Cold process launch reached BrowseActivity in 7654 ms; no ANR since boot.
- Video playback, Mix, CC and long-duration stability have not been verified
  during this installation. No device reboot or GitHub push was performed.
