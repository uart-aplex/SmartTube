package com.liskovsoft.smartyoutubetv2.common.misc;

import java.util.Objects;

/** Detects a frozen playback clock even when the engine still reports PLAYING. */
public final class PlaybackStallMonitor {
    private static final long STALL_MS = 10_000;
    private static final long COOLDOWN_MS = 15_000;
    private static final long END_MARGIN_MS = 1_500;
    private String videoId;
    private long progressPosition = -1;
    private long progressAt;
    private long cooldownUntil;
    private int attempts;

    public void begin(String id) {
        if (!Objects.equals(videoId, id)) {
            videoId = id;
            attempts = 0;
            cooldownUntil = 0;
        }
        resetObservation();
    }

    public void resetObservation() {
        progressPosition = -1;
    }

    public boolean sample(long now, long position, long duration, boolean playWhenReady) {
        if (!playWhenReady || position <= 10_000 || duration <= 0
                || duration - position <= END_MARGIN_MS || now < cooldownUntil) {
            resetObservation();
            return false;
        }
        if (progressPosition < 0 || position < progressPosition - 1_000
                || position - progressPosition >= 200) {
            progressPosition = position;
            progressAt = now;
            return false;
        }
        if (attempts < 3 && now - progressAt >= STALL_MS) {
            attempts++;
            cooldownUntil = now + COOLDOWN_MS;
            resetObservation();
            return true;
        }
        return false;
    }
}
