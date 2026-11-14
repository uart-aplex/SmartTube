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
- WEB chip continuations retain WEB authentication. If the WEB chip is absent
  or produces no Mix items, the TV home feed is used as a fallback, filtering
  strictly to Mix-marked items or RD playlists. Ordinary videos are excluded.
- TV fallback checks at most three section-list pages, stopping on repeated keys.
  Empty-group continuations preserve the original WEB/TV protocol.
- The dedicated section bypasses the global hide-Mixes filter; other sections
  continue to respect that preference.
- Existing Mix playback and all other local patches remain unchanged.

## Limits

YouTube controls whether an account receives a Mixes chip. This feature does not
invent a fixed Mixes URL or substitute ordinary recommendations when unavailable.
An account without any returned Mix items may still produce an empty section. Chip labels are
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

Live account content and device rendering were not verified for the initial
feature build. Device installation and verification are recorded in the follow-up
below. No GitHub push is included.

## AI BOX Empty-Section Follow-up (2026-11-14)

- The first installed build returned an empty result for Mixes while other
  categories worked. This narrows the issue to the new feed path, not a general
  network/account outage. The first build did not have response-stage diagnostics.
- Added bounded TV fallback and strict Mix-only filtering for initial pages and
  continuations. The WEB home-filter approach remains preferred when usable.
- Added lightweight counts for WEB home/chips/match and TV groups/items; no
  response bodies, authentication headers or continuation tokens are logged.
- All 47 common tests passed, including three new content-filter tests proving
  ordinary videos are excluded from Mixes without changing the Home section.
- Corrected APK SHA-256:
  `176E60B46C28386BB608B6173EC7FB9478559191A2E4B2C1681B62690CB0BB5B`.
- Original signing certificate verified; replacement installation on AI BOX
  succeeded and cold launch completed in 1.953 seconds without clearing data.
- Device diagnostics confirmed `WEB home=false chips=0 matched=false`; the WEB
  home response was empty, rather than only a label-matching failure.
- TV fallback found one nonempty group with five Mixes on the second scanned page.
  A fresh AI BOX screenshot confirmed the Mixes category displays Mix-badged cards
  instead of the empty-content warning. No ordinary videos were substituted.
- Playback and automatic next-video behavior were not retested in this follow-up.
- No GitHub push was performed.
