# Local SmartTube 32.81 Update

Date: 2026-11-22

## Source Update

- SmartTube upstream: `711ce2f97f590e8a56bffb8c9eb8df79554dce11` (32.81 source).
- MediaServiceCore upstream: `3c733fefd1991cf62d3b0ae4054250bba793b993`.
- SharedModules upstream: `e12618a07ada786d5b731b2d668efe1383992547`.
- Local root merge: `68aec7ca0`.
- Local MediaServiceCore merge: `a45cb841cec136640899069b755945313799d95c`.
- Local SharedModules merge: `6292ad3e234590126424fed5c7604dc73dc19700`.

The MediaServiceCore conflict was resolved by retaining both successful-client
restoration and upstream signed-client checking. Its nested SharedModules now
matches the upstream dependency revision.

Mix autoplay, Member, idle clock/weather, startup ANR, quiet HTTP logging,
mobile pointer/CX-1 navigation, and existing experimental playback changes remain.
The previously requested removal of the experimental Mix sidebar remains in place.
No changes were pushed, and the separate Electric Eel workspace was not modified.

Pre-update backups remain available as Git stashes:

- Root: `22477e2eb12afd4418ee80fc6d37402a6c136b76`.
- MediaServiceCore: `b0b3387f1cb9a050976c422920db86580ff9b544`.

## Mobile Video Framing

The existing FIT layout already preserves the decoded video's aspect ratio.
Width-fill, zoom, or forced aspect preferences can instead crop a 16:9 video on
a wider phone display. The physical device's original cause is not yet proven.

PlayerData now performs a one-time, per-profile migration on touchscreen,
non-TV devices: FIT resize, default zoom, and original video aspect ratio.
The marker is `mobile_video_fit_v1`. Later manual framing choices are respected.
TV preferences and unrelated playback settings are unchanged.

Expected result: a 16:9 video on a 21:9 display has black side bars rather than
missing top/bottom content. Actual video is not stretched to 16:9.

## Verification

- Common unit tests: 87 passed.
- App unit tests: 36 passed.
- SABR unit tests: 49 passed.
- Total: 172 passed, zero failures/errors.
- Added five preference migration tests and eight aspect-fit viewport tests.
- Updated the existing client-recovery test for upstream's new client order.
- Stable and Input Test debug APKs built successfully offline.
- Stable package: `org.smarttube.stable`, version 32.81, code 2471.
- Stable signing certificate SHA-256:
  `dcc7ad2fbf1b647b3449a3d2a36aa814605a0d36f07dee88ba5898854e28a4b0`.
- No device was connected; no installation or physical-phone framing validation.

APK outputs, relative to the repository root:

- `smarttubetv/build/outputs/apk/ststable/debug/SmartTube_stable_32.81_universal.apk`
- `smarttubetv/build/outputs/apk/stinputtest/debug/SmartTube_inputtest_32.81_universal.apk`

Home-computer build used JDK `E:\work\tools\jdk-17`, SDK
`E:\work\tools\android-sdk`, and the checked-in Gradle 7.5 wrapper.
Robolectric tests used the existing JRE 11 test runtime via a temporary Gradle
init script. Machine-specific local.properties remains ignored.
