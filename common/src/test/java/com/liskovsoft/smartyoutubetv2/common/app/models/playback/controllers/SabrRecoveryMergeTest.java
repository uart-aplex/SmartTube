package com.liskovsoft.smartyoutubetv2.common.app.models.playback.controllers;

import android.content.Context;

import com.google.android.exoplayer2.C;
import com.google.android.exoplayer2.source.sabr.parser.exceptions.SabrBackoffError;
import com.google.android.exoplayer2.source.sabr.parser.exceptions.SabrReloadPlayerError;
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
        Method recovery = ErrorFixerController.class.getDeclaredMethod("applySabrBackoffAction", Throwable.class);
        recovery.setAccessible(true);
        IOException error = new IOException(new SabrBackoffError(20_000));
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
        final PlaybackView player = (PlaybackView) Proxy.newProxyInstance(
                PlaybackView.class.getClassLoader(), new Class<?>[]{PlaybackView.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getDurationMs")) return 60_000L;
                    if (method.getName().equals("getPositionMs")) return 0L;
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
