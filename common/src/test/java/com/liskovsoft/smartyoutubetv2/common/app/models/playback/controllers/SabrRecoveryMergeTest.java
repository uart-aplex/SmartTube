package com.liskovsoft.smartyoutubetv2.common.app.models.playback.controllers;

import android.content.Context;

import com.google.android.exoplayer2.C;
import com.google.android.exoplayer2.source.sabr.parser.exceptions.SabrBackoffError;
import com.google.android.exoplayer2.source.sabr.parser.exceptions.SabrReloadPlayerError;
import com.google.android.exoplayer2.source.sabr.parser.exceptions.SabrProtocolError;
import com.google.android.exoplayer2.source.sabr.parser.exceptions.PoTokenError;
import com.google.android.exoplayer2.source.sabr.parser.parts.PoTokenStatusSabrPart.PoTokenStatus;
import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.listener.PlayerEventListener;
import com.liskovsoft.smartyoutubetv2.common.app.views.PlaybackView;
import com.liskovsoft.smartyoutubetv2.common.exoplayer.errors.SabrDefaultLoadErrorHandlingPolicy;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class SabrRecoveryMergeTest {
    @Test
    public void tickleChecksErrorsOnlyWhenPlaybackShouldRunButIsNotPlaying() {
        HostController controller = new HostController();
        controller.playWhenReady = false;
        controller.onTickle();
        assertEquals(0, controller.errorQueries);
        controller.playWhenReady = true;
        controller.playing = true;
        controller.onTickle();
        assertEquals(0, controller.errorQueries);
        controller.playing = false;
        controller.onTickle();
        assertEquals(1, controller.errorQueries);
    }

    @Test
    public void tokenFailureIsNotInterceptedByLegacyProtocolRecovery() throws Exception {
        HostController controller = new HostController();
        Method recovery = ErrorFixerController.class.getDeclaredMethod("applySabrProtocolAction", Throwable.class);
        recovery.setAccessible(true);
        assertFalse((Boolean) recovery.invoke(controller, new PoTokenError(PoTokenStatus.PENDING)));
        assertFalse((Boolean) recovery.invoke(controller, new IOException(new PoTokenError(PoTokenStatus.PENDING))));
        assertEquals(0, controller.loader.reloads);
    }

    @Test
    public void pausedVideoDoesNotRecoverOnLongBuffering() {
        HostController controller = new HostController();
        controller.positionMs = 58_000L;
        controller.playWhenReady = false;
        controller.onInit();
        controller.onLongBuffering();
        assertEquals(0, controller.ends);
        assertEquals(0, controller.loader.reloads);
        controller.onFinish();
    }

    @Test
    public void bufferingNearVideoEndFinishesInsteadOfReloading() {
        HostController controller = new HostController();
        controller.positionMs = 58_000L;
        controller.onInit();
        controller.onLongBuffering();
        assertEquals(1, controller.ends);
        assertEquals(0, controller.loader.reloads);
        controller.onFinish();
    }

    @Test
    public void sourceErrorNearVideoEndFinishesBeforeSabrRecovery() {
        HostController controller = new HostController();
        controller.positionMs = 58_000L;
        controller.onInit();
        controller.onEngineError(PlayerEventListener.ERROR_TYPE_SOURCE,
                PlayerEventListener.RENDERER_INDEX_UNKNOWN,
                new IOException(new SabrBackoffError(20_000)));
        assertEquals(1, controller.ends);
        assertEquals(0, controller.loader.reloads);
        controller.onFinish();
    }

    @Test
    public void videoEndDetectionExcludesBoundaryLiveAndUnknownDuration() throws Exception {
        HostController controller = new HostController();
        Method nearEnd = ErrorFixerController.class.getDeclaredMethod("isVideoNearEnd");
        nearEnd.setAccessible(true);
        controller.positionMs = 57_000L;
        assertFalse((Boolean) nearEnd.invoke(controller));
        controller.positionMs = 57_001L;
        assertTrue((Boolean) nearEnd.invoke(controller));
        controller.video.isLive = true;
        assertFalse((Boolean) nearEnd.invoke(controller));
        controller.video.isLive = false;
        controller.video.isLiveEnd = true;
        assertFalse((Boolean) nearEnd.invoke(controller));
        controller.video.isLiveEnd = false;
        controller.durationMs = 0;
        controller.positionMs = 0;
        assertFalse((Boolean) nearEnd.invoke(controller));
    }

    @Test
    public void backoffUsesSabrRecoveryBeforeGenericStartupErrors() throws Exception {
        HostController controller = new HostController();
        controller.onInit();
        controller.onNewVideo(controller.video);
        controller.onEngineError(PlayerEventListener.ERROR_TYPE_SOURCE,
                PlayerEventListener.RENDERER_INDEX_UNKNOWN,
                new IOException(new SabrBackoffError(20_000)));
        assertEquals(1, controller.loader.reloads);
        Field monitorField = ErrorFixerController.class.getDeclaredField("mStartupMonitor");
        monitorField.setAccessible(true);
        Object monitor = monitorField.get(controller);
        Field errorsField = monitor.getClass().getDeclaredField("sourceErrors");
        errorsField.setAccessible(true);
        assertEquals(0, errorsField.getInt(monitor));
        controller.onFinish();
    }

    @Test
    public void repeatedSabrBackoffStopsAfterOneReload() throws Exception {
        HostController controller = new HostController();
        controller.onInit();
        controller.onNewVideo(controller.video);
        Method recovery = ErrorFixerController.class.getDeclaredMethod("applySabrErrorAction", Throwable.class);
        recovery.setAccessible(true);
        SabrBackoffError error = new SabrBackoffError(20_000);
        assertTrue((Boolean) recovery.invoke(controller, error));
        assertFalse((Boolean) recovery.invoke(controller, error));
        assertEquals(1, controller.loader.reloads);
        controller.onFinish();
    }

    @Test
    public void sabrControlSignalsEscapeTheTransportRetryLoop() {
        SabrDefaultLoadErrorHandlingPolicy policy = new SabrDefaultLoadErrorHandlingPolicy();
        assertEquals(C.TIME_UNSET, policy.getRetryDelayMsFor(C.DATA_TYPE_MEDIA, 0,
                new IOException(new SabrBackoffError(20_000)), 1));
        assertEquals(C.TIME_UNSET, policy.getRetryDelayMsFor(C.DATA_TYPE_MEDIA, 0,
                new IOException(new SabrReloadPlayerError("test-token")), 1));
        assertEquals(C.TIME_UNSET, policy.getRetryDelayMsFor(C.DATA_TYPE_MEDIA, 0,
                new IOException(new SabrProtocolError("sabr.malformed_config", 2, 400)), 1));
        assertEquals(C.TIME_UNSET, policy.getRetryDelayMsFor(C.DATA_TYPE_MEDIA, 0,
                new IOException(new PoTokenError(PoTokenStatus.PENDING)), 1));
    }

    private static class RecordingLoader extends VideoLoaderController {
        int reloads;

        @Override
        public void reloadVideo() {
            reloads++;
        }
    }

    private static class HostController extends ErrorFixerController {
        final Video video = new Video();
        final RecordingLoader loader = new RecordingLoader();
        long positionMs;
        long durationMs = 60_000L;
        boolean playWhenReady = true;
        boolean playing;
        int errorQueries;
        int ends;
        final PlayerEventListener main = (PlayerEventListener) Proxy.newProxyInstance(
                PlayerEventListener.class.getClassLoader(), new Class<?>[]{PlayerEventListener.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("onPlayEnd")) ends++;
                    if (method.getReturnType() == boolean.class) return false;
                    return null;
                });
        final PlaybackView player = (PlaybackView) Proxy.newProxyInstance(
                PlaybackView.class.getClassLoader(), new Class<?>[]{PlaybackView.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getDurationMs")) return durationMs;
                    if (method.getName().equals("getPositionMs")) return positionMs;
                    if (method.getName().equals("getPlayWhenReady")) return playWhenReady;
                    if (method.getName().equals("isPlaying")) return playing;
                    if (method.getName().equals("getUnthrownError")) errorQueries++;
                    if (method.getReturnType() == boolean.class) return false;
                    return null;
                });

        HostController() {
            video.videoId = "sabr-recovery-test";
        }

        @Override
        protected <T extends PlayerEventListener> T getController(Class<T> clazz) {
            return clazz.cast(loader);
        }

        @Override
        protected PlayerEventListener getMainController() {
            return main;
        }

        @Override
        protected boolean isEmbedPlayer() {
            return false;
        }

        @Override
        public Context getContext() {
            return RuntimeEnvironment.getApplication();
        }

        @Override
        public Video getVideo() {
            return video;
        }

        @Override
        public PlaybackView getPlayer() {
            return player;
        }
    }
}
