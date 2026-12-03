package com.liskovsoft.smartyoutubetv2.common.app.models.playback.controllers;

import android.content.Context;
import com.google.android.exoplayer2.C;
import com.google.android.exoplayer2.Format;
import com.google.android.exoplayer2.mediacodec.MediaCodecRenderer.DecoderErrorException;
import com.google.android.exoplayer2.util.MimeTypes;
import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.listener.PlayerEventListener;
import com.liskovsoft.smartyoutubetv2.common.app.views.PlaybackView;
import com.liskovsoft.smartyoutubetv2.common.exoplayer.selector.FormatItem;
import com.liskovsoft.smartyoutubetv2.common.prefs.PlayerData;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import java.lang.reflect.Proxy;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class DecoderRecoveryTest {
    @Test
    public void repeatsUseTemporaryAvcAndLeaveSavedPreferencesAlone() {
        Host host = new Host();
        PlayerData data = PlayerData.instance(host.getContext());
        FormatItem saved = data.getFormat(FormatItem.TYPE_VIDEO);
        host.fail(C.TRACK_TYPE_VIDEO, video());
        assertNull(data.getTempVideoFormat());
        host.fail(C.TRACK_TYPE_VIDEO, video());
        assertEquals(1080, data.getTempVideoFormat().getHeight());
        assertSame(saved, data.getFormat(FormatItem.TYPE_VIDEO));
        assertEquals(2, host.loader.restarts);
        assertEquals(0, host.loader.reloads);

        data.setTempVideoFormat(null); // VideoStateController clears it before onNewVideo.
        host.onNewVideo(host.video);
        assertEquals(1080, data.getTempVideoFormat().getHeight());
        data.setTempVideoFormat(null);
        host.video.videoId = "another-video";
        host.onNewVideo(host.video);
        host.fail(C.TRACK_TYPE_VIDEO, video());
        assertNull(data.getTempVideoFormat());
        host.onFinish();
    }

    @Test
    public void repeatsUseTemporaryAacAndKeepAudioLanguageAndPreference() {
        Host host = new Host();
        PlayerData data = PlayerData.instance(host.getContext());
        FormatItem saved = data.getFormat(FormatItem.TYPE_AUDIO);
        Format opus = Format.createAudioSampleFormat("251", MimeTypes.AUDIO_OPUS, "opus",
                -1, -1, 2, 48_000, null, null, 0, "en");
        host.fail(C.TRACK_TYPE_AUDIO, opus);
        assertNull(data.getTempAudioFormat());
        host.fail(C.TRACK_TYPE_AUDIO, opus);
        assertEquals("mp4a", data.getTempAudioFormat().getTrack().format.codecs);
        assertEquals("en", data.getTempAudioFormat().getLanguage());
        assertSame(saved, data.getFormat(FormatItem.TYPE_AUDIO));
        data.setTempAudioFormat(null);
        host.onNewVideo(host.video);
        assertEquals("mp4a", data.getTempAudioFormat().getTrack().format.codecs);
        data.setTempAudioFormat(null);
        host.onFinish();
    }

    private static Format video() {
        return Format.createVideoSampleFormat("401", MimeTypes.VIDEO_AV1, "av01.0.09M.08",
                -1, -1, 3840, 2160, 24, null, null);
    }

    private static class Loader extends VideoLoaderController {
        int restarts;
        int reloads;
        @Override public void restartEngine() { restarts++; }
        @Override public void reloadVideo() { reloads++; }
    }

    private static class Host extends ErrorFixerController {
        final Video video = new Video();
        final Loader loader = new Loader();
        final PlaybackView player = (PlaybackView) Proxy.newProxyInstance(
                PlaybackView.class.getClassLoader(), new Class<?>[]{PlaybackView.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getDurationMs")) return 60_000L;
                    if (method.getName().equals("getPositionMs")) return 5_000L;
                    if (method.getReturnType() == boolean.class) return false;
                    return null;
                });

        Host() {
            video.videoId = "decoder-test";
            PlayerData data = PlayerData.instance(getContext());
            data.setTempVideoFormat(null);
            data.setTempAudioFormat(null);
            onInit();
            onNewVideo(video);
        }
        void fail(int track, Format format) {
            onEngineError(PlayerEventListener.ERROR_TYPE_UNEXPECTED, -1,
                    new DecoderErrorException(track, "test.decoder", format, null, new IllegalStateException()));
        }
        @Override protected <T extends PlayerEventListener> T getController(Class<T> type) { return type.cast(loader); }
        @Override protected boolean isEmbedPlayer() { return false; }
        @Override public Context getContext() { return RuntimeEnvironment.getApplication(); }
        @Override public Video getVideo() { return video; }
        @Override public PlaybackView getPlayer() { return player; }
    }
}
