# SmartTube 33.01-captions: recovery and subtitle handoff

**2026-12-23 | uart-aplex/SmartTube | source checkpoint, not an APK release**

A workspace restore can replace both the local checkout and its chat history.
Use this document and the Git tag below to recover the tested source. This is
the SmartTube fork, not the separate Electric Eel project. An APK version
number alone is not enough to identify the build.

**Use Stable with `-PstableLocalCaptions=true` for the ONN.** The user wants
YouTube's own multilingual translations first. Never force English as input or
override the user's subtitle selection in Stable. The older
`snapshot-33.01-translate-20261223` is the separate test-app checkpoint,
not the current ONN build.

## Recover without overwriting local work

In PowerShell, use a **new, empty destination**. Keep the restored checkout
intact until you have reviewed its changes, including changes in submodules.
Do not reset it or force-push an older copy of master.

```powershell
git clone --branch snapshot-33.01-stable-captions-20261223 --recurse-submodules https://github.com/uart-aplex/SmartTube.git SmartTube-3301-recovered
Set-Location SmartTube-3301-recovered
git status --short --branch
git submodule status --recursive
git diff --exit-code d81c258e57282809ad77b668f69897ca0ce33766 HEAD -- . ':(exclude)README.md' ':(exclude)docs'
git switch -c resume/33.01-translate
```

The tag starts in detached HEAD; the last command creates a local work branch.
The diff should be empty. Submodule status should have no leading `-`, `+`
or `U`. Use the pinned revisions, not `git submodule update --remote`.
For later work, compare `git log --oneline HEAD..origin/master` first.
If master has advanced, review the newer work before integrating changes.

| Repository or path | Revision at this checkpoint |
| --- | --- |
| SmartTube upstream base (33.01, code 2491) | `03e17e30a205fd6abb7cbfd99131d5191c22b0f8` |
| SmartTube before this change | `382ea764df412f48f66e92269a1de1bc9d2f5d10` |
| API 17 and lint fixes | `6c012f71a590e51f354fe8d385b25f4658c0826c` |
| First combined Translate Test build | `e5531d77641b97268ab2fde302e6e988c7136452` |
| ONN daily Stable build | `d81c258e57282809ad77b668f69897ca0ce33766` |
| [MediaServiceCore](https://github.com/uart-aplex/MediaServiceCore/commit/70b7d6e9e3eeb238efb7ee547cc7ca45690d1705) | `70b7d6e9e3eeb238efb7ee547cc7ca45690d1705` |
| SharedModules | `2ca58524238d59cf28e687e0fee879451db0688f` |
| MediaServiceCore/SharedModules (upstream) | `4307bd0c20928bd4c0820c7a45fbfb73ee92a248` |

For future pushes, check **each** remote URL, not just the remote name.
On the original machine, MediaServiceCore's personal remote was `uart`;
its `origin` pointed to upstream. Fresh clones can differ. Push changed
dependencies to the personal forks first (MediaServiceCore branch
`mix-bugfix-members-badge`, SharedModules branch `master`), then commit
their gitlinks in `uart-aplex/SmartTube` and push its `master`.

## Which APK to build

| Gradle task | Package | Behavior |
| --- | --- | --- |
| `:smarttubetv:assembleStstableDebug -PstableLocalCaptions=true` | `org.smarttube.stable` | ONN daily app, 33.01-captions, API 29+, ML Kit fallback, no forced selection |
| `:smarttubetv:assembleStstableDebug` | `org.smarttube.stable` | Legacy-compatible build, API 17+, no ML Kit fallback |
| `:smarttubetv:assembleSttranslateDebug` | `org.smarttube.translate` | SmartTube Translate Test, Android 10+ (API 29+), installed alongside Stable on ONN |

Use JDK 17 and the installed Android SDK. Set `JAVA_HOME` and `ANDROID_HOME`
for the current machine. Do not copy a stale `local.properties` from another
computer. Use the checked-in wrapper JAR directly because this revision's
Windows batch script removes the project Gradle cache at startup.

```powershell
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
$wrapper = @('-classpath', 'gradle/wrapper/gradle-wrapper.jar', 'org.gradle.wrapper.GradleWrapperMain')
& "$env:JAVA_HOME/bin/java.exe" @wrapper :smarttubetv:assembleStstableDebug -PstableLocalCaptions=true --offline
```

If dependencies are missing on a fresh machine, rerun without `--offline`.
ONN output: `smarttubetv/build/outputs/apk/ststable/debug/SmartTube_stable_33.01-captions_armeabi-v7a.apk`.
Both Stable builds share the same package and output directory. Check the
`-captions` suffix before installing: building without the flag and updating
over the daily app silently removes the backup translator.
The ONN tested here used `armeabi-v7a`. Verify the device, ABI, package and
signing certificate before updating. The original signing key must be retained
privately; a new debug key cannot update a differently signed installation.
No keystore, credentials, device configuration or APK is part of this handoff.
The GitHub workflow named "Build Debug APK" actually checks and assembles
**stbetaRelease**; it does not produce either caption-enabled build.

## What changed

- Both MediaServiceCore caption paths avoid synthesizing a translation for
  an already available language code. Keep distinct Chinese variants. The
  existing source selection avoids auto-dub transcripts where possible.
- DASH and SABR carry the subtitle language code separately from the localized
  title. Stable with the flag and Translate Test share `src/localCaptions`.
  Only the test app attempts automatic Chinese selection during startup after
  playback reaches 5 seconds. In Stable, use the existing subtitle menu.
  Selecting an original track is not a request to translate it.
- On eligible Chinese YouTube WebVTT translations (`zh-Hant`, `zh-Hans`, `zh`),
  both builds first use the normal playback network path. On HTTP 429 or
  an empty body it removes only `tlang` and requests the source captions with
  the same player transport and headers. No repeated translation requests.
- ML Kit Translate 17.0.3 uses the source language from `lang`. Models are
  downloaded on demand. Translation runs on the device, not a PC or cloud LLM.
  Traditional Chinese uses Android ICU conversion. A background worker looks
  ahead up to 60 cues or 60 seconds. The cache is in memory; pending or
  unsupported translations leave the original cue visible. No speech-to-text
  is provided for videos without source captions.
- The approach was informed by [Electric Eel #214](https://github.com/cygnusx-1-org/electriceel/commit/c82e433e961f3cf192b4875037c55d94c5b0470e).
  That patch concerns second subtitles. SmartTube's primary subtitles already
  used the player transport. The local fallback is our own experiment, not
  a direct port of that second-subtitle feature or a fix for YouTube rate limits.
- Separate lint fixes keep mouse detection and sidebar cleanup compatible
  with API 17 and declare the existing network-state permission in common.

## Evidence and next steps

On the ONN 4K Pro (Android 14), [the test video](https://youtu.be/ED6JkuGzneI)
returned 117,291 bytes of English captions. Earlier requests for both Chinese
variants returned HTTP 429 with zero bytes. The earlier English-only prototype
displayed local translations during 4K playback. In the first combined build,
fallback retrieved the original track but saved English settings overrode
selection. The final test build delayed selection; YouTube then returned
138,231 bytes for `zh-Hant`, and Traditional Chinese appeared on screen.
That successful run did not exercise ML Kit fallback.

**Stable device check:** on a second English video, the installed 33.01
without fallback received HTTP 429 for both Chinese choices. Updated Stable
in place with the matching signature and verified version 33.01-captions.
The existing Traditional Chinese selection was restored. YouTube again
returned 429. This time the original English file loaded (93,447 bytes,
559 cues), the on-device model became ready after about 32 seconds, and
translated Traditional Chinese cues were visible on screen. The test app's
model is not shared with Stable. This is recovery from rate limiting, not
a server-side fix. Expect original text during model setup or a cache miss.

The caption-enabled Stable and Translate Test APKs compiled. Stable with the
flag passed common 98, smarttubetv 40 and SABR 144 tests (282 total). The
40 app tests also passed separately on unflagged Stable and Translate Test.
Robolectric uses API 30 for caption-enabled builds and 28 for legacy Stable.
Gradle used JDK 17 with a Java 11
test executable for this project's Robolectric version. The four
`CaptionFallbackTest` cases exercise URL eligibility and preservation, not
model quality or the complete fallback pipeline.

1. In Stable, verify Japanese and Korean source captions with both
   Chinese targets, then manually select the original and confirm it stays
   untranslated. Check seeking, switching videos and captions off.
2. The empty-body case still needs device verification. Check only filtered
   `TrackErrorFixer` and `LocalCaptions` events. Never publish raw logs,
   cookies, signed URLs or tokens. Avoid repeated requests to induce 429.
3. Keep the startup selection experiment out of Stable. If adding a user
   switch, preserve the standard language choices and legacy build.
4. Preserve Mix autoplay with global autoplay off, member badges, idle-only
   clock/weather, AI BOX startup workaround, mobile FIT and remote/drag fixes,
   quiet HTTP logging, playback recovery and the Home AI-channel filter.
   Do not restore the removed Mix sidebar experiment.
