# Mixes Sidebar Section

## Behavior

- Adds a Mixes sidebar section (`MediaGroup.TYPE_MIXES = 23`). Traditional Chinese
  label: the same Mixes label used by YouTube.
- The existing sidebar settings support visibility, ordering and boot-section selection.
- Existing profiles receive the section once. Hiding it remains effective after
  reloading the profile; no other pinned sections or boot selection are replaced.
- Loads the WEB home feed using the existing authentication infrastructure, finds
  the Mixes chip, then follows the server-provided continuation token.
- Both legacy chip renderers and modern chip view models use existing parsers.
- Continuations retain WEB authentication and the Mixes section type, including
  empty-group continuation handling. They do not fall back to TV browse tokens.
- The dedicated section bypasses the global hide-Mixes filter; other sections
  continue to respect that preference.
- Existing Mix playback and all other local patches remain unchanged.

## Limits

YouTube controls whether an account receives a Mixes chip. This feature does not
invent a fixed Mixes URL or substitute ordinary recommendations when unavailable.
Anonymous or unsupported responses may produce an empty section. Chip labels are
matched for English, Traditional/Simplified Chinese, Japanese and Korean; other
localized labels may need adding if YouTube uses different wording.

## Validation

Regression tests cover sidebar defaults, one-time migration, visibility persistence,
boot-section preservation, global-filter isolation, localized title matching and
legacy/modern chip parsing.

- Built on the local 32.74 baseline on 2026-11-14.
- All 44 common tests passed, including 8 new Mixes sidebar/chip tests.
- Offline tests/build used the existing checked-in Gradle wrapper, JDK 17 and
  Java 11 test runtime. Gson is explicitly exposed to tests only.
- Package remains `org.smarttube.stable`, version 32.74 / 2464.
- Original signing certificate SHA-256 verified:
  `dcc7ad2fbf1b647b3449a3d2a36aa814605a0d36f07dee88ba5898854e28a4b0`.
- Internal-cache-only provider verified in the APK.
- APK: `smarttubetv/build/outputs/apk/ststable/debug/SmartTube_stable_32.74_universal.apk`.
- APK SHA-256: `F1C3AE5DF8C009C1D7D4B8B76AD0E20D662A84847D9FF306AB1C75523FEBB181`.
- This feature build replaces the APK output from the earlier 32.74 upgrade;
  its checksum differs from that historical build.

Live account content and device rendering remain to be verified. No device
installation or GitHub push is included in this change.
