package com.liskovsoft.smartyoutubetv2.common.app.models.playback.controllers;

import com.liskovsoft.sharedutils.prefs.GlobalPreferences;
import com.liskovsoft.youtubeapi.common.helpers.AppClient;
import com.liskovsoft.youtubeapi.service.internal.FormatInfoWrapper;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class PlaybackClientPersistenceTest {
    private FormatInfoWrapper service;

    @Before
    public void setUp() throws Exception {
        GlobalPreferences.instance(RuntimeEnvironment.getApplication());
        service = FormatInfoWrapper.INSTANCE;
        clear();
        set("mPlaybackVideoId", "test-video");
        set("mPlaybackClient", AppClient.TV.name());
    }

    @After
    public void clear() throws Exception {
        GlobalPreferences.context().getSharedPreferences("successful_playback_client", 0)
                .edit().clear().commit();
        set("mNextClient", null);
        set("mActualClient", null);
    }

    @Test
    public void confirmedClientUsesRenamedUpstreamFields() {
        service.confirmPlaybackClient("test-video", AppClient.TV.name());
        assertEquals(AppClient.TV.name(), GlobalPreferences.context()
                .getSharedPreferences("successful_playback_client", 0).getString("client", null));
        assertEquals(AppClient.TV, FormatInfoWrapper.getActualClient());
    }

    @Test
    public void staleVideoCannotConfirmClient() {
        service.confirmPlaybackClient("previous-video", AppClient.TV.name());
        assertNull(GlobalPreferences.context().getSharedPreferences("successful_playback_client", 0)
                .getString("client", null));
    }

    @Test
    public void savedClientRestoresByName() throws Exception {
        GlobalPreferences.context().getSharedPreferences("successful_playback_client", 0)
                .edit().putString("client", AppClient.VISIONOS.name()).commit();
        Method restore = FormatInfoWrapper.class.getDeclaredMethod("restoreSuccessfulClient");
        restore.setAccessible(true);
        restore.invoke(service);
        assertEquals(AppClient.VISIONOS, FormatInfoWrapper.getActualClient());
    }

    @Test
    public void forcedRecoveryForgetsFailedSavedClient() throws Exception {
        service.confirmPlaybackClient("test-video", AppClient.TV.name());
        set("mActualClient", AppClient.TV);
        service.switchNextClient(true);
        assertEquals(AppClient.TV_SAMSUNG, FormatInfoWrapper.getActualClient());
        assertNull(GlobalPreferences.context().getSharedPreferences("successful_playback_client", 0)
                .getString("client", null));
    }

    private void set(String name, Object value) throws Exception {
        if (value instanceof AppClient) {
            Field clientsField = FormatInfoWrapper.class.getDeclaredField("CLIENT_LIST");
            clientsField.setAccessible(true);
            for (Object pair : (Object[]) clientsField.get(null)) {
                if (((kotlin.Pair<?, ?>) pair).getFirst() == value) {
                    value = pair;
                    break;
                }
            }
        }
        Field field = FormatInfoWrapper.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(service, value);
    }
}
