# SmartTube 33.01: recovery and subtitle handoff

**2026-12-23 | uart-aplex/SmartTube | source checkpoint, not an APK release**

A workspace restore can replace both the local checkout and its chat history.
Use this document and the Git tag below to recover the tested source. This is
the SmartTube fork, not the separate Electric Eel project. An APK version
number alone is not enough to identify the build.

## Recover without overwriting local work

In PowerShell, use a **new, empty destination**. Keep the restored checkout
intact until you have reviewed its changes, including changes in submodules.
Do not reset it or force-push an older copy of master.

```powershell
git clone --branch snapshot-33.01-translate-20261223 --recurse-submodules https://github.com/uart-aplex/SmartTube.git SmartTube-3301-recovered
Set-Location SmartTube-3301-recovered
git status --short --branch
git submodule status --recursive
git diff --exit-code e5531d77641b97268ab2fde302e6e988c7136452 HEAD -- . ':(exclude)README.md' ':(exclude)docs'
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
| Last code commit before this handoff | `e5531d77641b97268ab2fde302e6e988c7136452` |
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
| `:smarttubetv:assembleStstableDebug` | `org.smarttube.stable` | Regular fork, no ML Kit fallback |
| `:smarttubetv:assembleSttranslateDebug` | `org.smarttube.translate` | SmartTube Translate Test, Android 10+ (API 29+), installed alongside Stable on ONN |

Use JDK 17 and the installed Android SDK. Set `JAVA_HOME` and `ANDROID_HOME`
for the current machine. Do not copy a stale `local.properties` from another
computer. Use the checked-in wrapper JAR directly because this revision's
Windows batch script removes the project Gradle cache at startup.

```powershell
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
$wrapper = @('-classpath', 'gradle/wrapper/gradle-wrapper.jar', 'org.gradle.wrapper.GradleWrapperMain')
& "$env:JAVA_HOME/bin/java.exe" @wrapper :smarttubetv:assembleSttranslateDebug :smarttubetv:assembleStstableDebug --offline
```

If dependencies are missing on a fresh machine, rerun without `--offline`.
Outputs: `smarttubetv/build/outputs/apk/{sttranslate,ststable}/debug/`.
The ONN tested here used `armeabi-v7a`. Verify the device, ABI, package and
signing certificate before updating. The original signing key must be retained
privately; a new debug key cannot update a differently signed installation.
No keystore, credentials, device configuration or APK is part of this handoff.
The GitHub workflow named "Build Debug APK" actually checks and assembles
**stbetaRelease**; it does not produce Translate Test.

## What changed

- Both MediaServiceCore caption paths avoid synthesizing a translation for
  an already available language code. Keep distinct Chinese variants. The
  existing source selection avoids auto-dub transcripts where possible.
- DASH and SABR carry the subtitle language code separately from the localized
  title. Only the test flavor registers a translator. It makes a one-time
  Chinese selection attempt during startup after playback reaches 5 seconds.
  On later videos select Chinese manually if necessary. Selecting an original
  track is not a request to translate it.
- On eligible Chinese YouTube WebVTT translations (`zh-Hant`, `zh-Hans`, `zh`),
  the test flavor first uses the normal playback network path. On HTTP 429 or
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
**That successful run did not exercise ML Kit fallback.** Do not treat one
success as proof that 429 is resolved.

Both debug builds compiled. The local Stable debug unit tests passed: common
98, smarttubetv 40, SABR 144 (282 total). Gradle used JDK 17 with a Java 11
test executable for this project's Robolectric version. The four
`CaptionFallbackTest` cases exercise URL eligibility and preservation, not
model quality or the complete fallback pipeline.

1. In Translate Test, verify Japanese and Korean source captions with both
   Chinese targets, then manually select the original and confirm it stays
   untranslated. Check seeking, switching videos and captions off.
2. On the next natural 429 or empty response, confirm the final build shows
   translated cues after loading the original. Check only filtered
   `TrackErrorFixer` and `LocalCaptions` events. Never publish raw logs,
   cookies, signed URLs or tokens. Avoid repeated requests to induce 429.
3. Before considering Stable integration, replace the startup experiment with
   an explicit user setting and keep Stable's older Android compatibility.
4. Preserve Mix autoplay with global autoplay off, member badges, idle-only
   clock/weather, AI BOX startup workaround, mobile FIT and remote/drag fixes,
   quiet HTTP logging, playback recovery and the Home AI-channel filter.
   Do not restore the removed Mix sidebar experiment.
