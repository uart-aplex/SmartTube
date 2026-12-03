package com.liskovsoft.smartyoutubetv2.common.misc;

import org.junit.Test;
import static org.junit.Assert.*;

public class PlaybackStallMonitorTest {
    private PlaybackStallMonitor monitor() {
        PlaybackStallMonitor monitor = new PlaybackStallMonitor();
        monitor.begin("video");
        return monitor;
    }

    @Test public void frozenClockAtReportedPositionRecoversInTenSeconds() {
        PlaybackStallMonitor m = monitor();
        assertFalse(m.sample(0, 59_821, 600_000, true));
        assertFalse(m.sample(9_999, 59_821, 600_000, true));
        assertTrue(m.sample(10_000, 59_821, 600_000, true));
    }

    @Test public void advancingClockDoesNotRecover() {
        PlaybackStallMonitor m = monitor();
        for (int i = 0; i < 100; i++) assertFalse(m.sample(i * 500, 60_000 + i * 500, 600_000, true));
    }

    @Test public void pauseDoesNotCountTowardStall() {
        PlaybackStallMonitor m = monitor();
        m.sample(0, 60_000, 600_000, true);
        assertFalse(m.sample(30_000, 60_000, 600_000, false));
        assertFalse(m.sample(60_000, 60_000, 600_000, true));
        assertFalse(m.sample(69_999, 60_000, 600_000, true));
        assertTrue(m.sample(70_000, 60_000, 600_000, true));
    }

    @Test public void seekRestartsObservation() {
        PlaybackStallMonitor m = monitor();
        m.sample(0, 60_000, 600_000, true);
        m.resetObservation();
        assertFalse(m.sample(30_000, 20_000, 600_000, true));
        assertTrue(m.sample(40_000, 20_000, 600_000, true));
    }

    @Test public void nearEndUnknownDurationAndStartupAreExcluded() {
        PlaybackStallMonitor m = monitor();
        for (int i = 0; i < 3; i++) {
            assertFalse(m.sample(i * 20_000, 599_000, 600_000, true));
            assertFalse(m.sample(i * 20_000, 60_000, -1, true));
            assertFalse(m.sample(i * 20_000, 2_000, 600_000, true));
        }
    }

    @Test public void tinyClockJitterDoesNotHideAFreeze() {
        PlaybackStallMonitor m = monitor();
        m.sample(0, 60_000, 600_000, true);
        assertTrue(m.sample(10_000, 60_001, 600_000, true));
    }

    @Test public void slowPlaybackIsStillProgress() {
        PlaybackStallMonitor m = monitor();
        for (int i = 0; i < 100; i++) assertFalse(m.sample(i * 500, 60_000 + i * 125, 600_000, true));
    }

    @Test public void cooldownAndLimitSurviveReloadsButNotNewVideo() {
        PlaybackStallMonitor m = monitor();
        for (int i = 0; i < 3; i++) {
            long base = i * 30_000;
            m.begin("video");
            assertFalse(m.sample(base, 60_000, 600_000, true));
            assertTrue(m.sample(base + 10_000, 60_000, 600_000, true));
            m.begin("video");
            assertFalse(m.sample(base + 11_000, 60_000, 600_000, true));
        }
        m.begin("video");
        assertFalse(m.sample(100_000, 60_000, 600_000, true));
        assertFalse(m.sample(110_000, 60_000, 600_000, true));
        m.begin("another-video");
        assertFalse(m.sample(120_000, 60_000, 600_000, true));
        assertTrue(m.sample(130_000, 60_000, 600_000, true));
    }
}
