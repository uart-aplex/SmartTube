# Subtitle Cue Preservation Test

## Report

On the ONN TV, English captions were continuous but Chinese translated captions
appeared intermittently. Current video: `3xkUIU4c41k`.

## Change

`SubtitleManager` previously suppressed any cue ending in a space or newline,
and removed text matching a previous cue. These heuristics can suppress valid
translated captions. Preserve decoder-provided text, including whitespace,
repeated phrases and multiple lines, while retaining centered text placement.
Bitmap cues pass through unchanged. Playback and subtitle download logic are
unchanged.

## Verification

Regression tests cover trailing whitespace, repeated text, multiline text and
empty cue lists. Device comparison is still required to establish whether this
fix resolves the reported Chinese-caption gaps. It does not establish that
YouTube's translation response itself is complete.

## Device Follow-up

The cue-only build did not restore Traditional Chinese on the ONN. A diagnostic
build then recorded repeated HTTP 429 responses with zero bytes for the English
to `zh-Hant` timed-text request, followed by a fatal player error.

The player now ends the affected external subtitle stream on HTTP 429 instead
of retrying it or propagating the error to audio/video. Audio and video request
handling is unchanged. This prevents one failure mode; it does not restore
translations while the server continues to return HTTP 429.
