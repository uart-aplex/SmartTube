# Local 32.60 Upgrade

## Sources

- Local baseline: `79ef9afe9` (32.56 with AI BOX startup workaround).
- SmartTube upstream: `91afea4aecd921c68c6dd7f1598d5462eb93dccd`.
- MediaServiceCore upstream: `324f21463a7a2d7288d28c2a1a2eed2e46d24699`.
- MediaServiceCore local merge: `0ef209fa`, retained by local branch
  `fix/smarttube-32.60-local`.
- SharedModules remains at `47f7186`, including quiet HTTP diagnostics.
- Version: 32.60, version code 2450. This uses upstream development sources,
  not a newly released official stable APK.

## Mix Autoplay

Upstream merged commit `ad1418b1c4cc45d6235002756bf36aaa24066997`
(issue #5588). For unshuffled RD playlists, it prefers an in-Mix next item
over a section recommendation when both items share the playlist ID.
The upstream regression test verifies that selection rule.

This addresses leaving the Mix, but does not prove every first-video-only
failure is fixed. The local MediaServiceCore next-item extraction and member
metadata patches remain necessary until separately verified against upstream.
The local general playlist next-item priority is also preserved.

## Other Upstream Changes

- TV client nsig and poToken handling; TV client re-enabled.
- Force-client-switch flow corrected.
- Innertube subtitle URLs include the required token/client parameters.
- On unexpected subtitle-related NPE, disable subtitles and restart the engine.
  This is a recovery measure, not a guarantee that CC always works.
- The experimental seamless-AFR change was reverted upstream and is not enabled.

## Preserved Local Behavior

- Mix next-item extraction and playlist autoplay priority.
- Member metadata and UI handling.
- Quiet HTTP body/profiler logging in debug builds.
- Startup repeat/stall recovery and confirmed-client persistence.
- Clock/date/weather screensaver, black background, movement and key dismissal.
- Screensaver playback guard.
- Internal-cache-only update provider to avoid the AI BOX startup storage wait.
- Original stable package ID and signing certificate for in-place installation.

## Validation

Verified locally on 2026-10-07 with the existing Gradle wrapper, JDK 11 and SDK:

- Offline common unit tests and stable-debug APK build: successful.
- All 26 tests passed: 4 next-item/Mix, 10 screensaver, 11 startup recovery,
  and 1 update-provider startup test.
- APK package: `org.smarttube.stable`, version 32.60 / 2450.
- APK signing certificate matches the original local debug certificate.
- Packaged provider_paths contains only internal cache-path.
- Universal APK SHA-256:
  `A3DB0FD193E225D178824AD9D4083E80C9DCE37645BABACE4D2897FF0617EDBA`.

The upstream Mix issue #5588 is closed as completed. Source inspection and
regression tests confirm the selection rule, not end-to-end playback for every
YouTube Mix. Real-device Mix, CC, cold-start and sustained playback validation
remains required. No device installation or GitHub push was performed.
