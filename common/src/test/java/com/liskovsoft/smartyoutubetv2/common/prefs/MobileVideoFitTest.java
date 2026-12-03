package com.liskovsoft.smartyoutubetv2.common.prefs;

import android.content.Context;
import android.content.pm.PackageManager;
import com.liskovsoft.sharedutils.helpers.Helpers;
import org.junit.Test;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class MobileVideoFitTest {
    @Before public void resetPreferenceContext() throws Exception {
        clearInstance();
        Field instance = AppPrefs.class.getDeclaredField("sInstance");
        instance.setAccessible(true);
        instance.set(null, null);
    }

    @Test public void mobileMigratesCropZoomAndForcedAspectWithoutChangingPlaybackMode() throws Exception {
        PlayerData player = restore(true, false, null);
        assertEquals(PlayerData.RESIZE_MODE_DEFAULT, player.getResizeMode());
        assertEquals(-1, player.getZoomPercents());
        assertEquals(PlayerData.ASPECT_RATIO_DEFAULT, player.getAspectRatio(), 0);
        assertEquals(PlayerData.PLAYBACK_MODE_PAUSE, player.getPlaybackMode());
        assertEquals("true", prefs().getProfileData("mobile_video_fit_v1"));
    }

    @Test public void tvWithTouchscreenKeepsExistingFraming() throws Exception {
        PlayerData player = restore(true, true, null);
        assertEquals(PlayerData.RESIZE_MODE_FIT_WIDTH, player.getResizeMode());
        assertEquals(130, player.getZoomPercents());
        assertEquals(PlayerData.ASPECT_RATIO_16_9, player.getAspectRatio(), 0);
        assertEquals("false", prefs().getProfileData("mobile_video_fit_v1"));
    }

    @Test public void tvWithoutTouchscreenKeepsExistingFraming() throws Exception {
        assertEquals(130, restore(false, false, null).getZoomPercents());
    }

    @Test public void manualChoicesAfterMigrationAreNotOverwritten() throws Exception {
        PlayerData player = restore(true, false, "true");
        assertEquals(PlayerData.RESIZE_MODE_FIT_WIDTH, player.getResizeMode());
        assertEquals(130, player.getZoomPercents());
        assertEquals(PlayerData.ASPECT_RATIO_16_9, player.getAspectRatio(), 0);
    }

    @Test public void migratedFitSurvivesReload() throws Exception {
        PlayerData player = restore(true, false, null);
        clearInstance();
        player = PlayerData.instance(context());
        assertEquals(PlayerData.RESIZE_MODE_DEFAULT, player.getResizeMode());
        assertEquals(-1, player.getZoomPercents());
        assertEquals(PlayerData.ASPECT_RATIO_DEFAULT, player.getAspectRatio(), 0);
    }

    private PlayerData restore(boolean touch, boolean tv, String migrated) throws Exception {
        Shadows.shadowOf(context().getPackageManager()).setSystemFeature(PackageManager.FEATURE_TOUCHSCREEN, touch);
        Shadows.shadowOf(context().getPackageManager()).setSystemFeature(PackageManager.FEATURE_TELEVISION, tv);
        Shadows.shadowOf(context().getPackageManager()).setSystemFeature(PackageManager.FEATURE_LEANBACK, tv);
        Object[] values = new Object[63];
        values[14] = PlayerData.RESIZE_MODE_FIT_WIDTH;
        values[30] = PlayerData.ASPECT_RATIO_16_9;
        values[50] = 130;
        values[51] = PlayerData.PLAYBACK_MODE_PAUSE;
        prefs().setProfileData("video_player_data", Helpers.mergeData(values));
        prefs().setProfileData("mobile_video_fit_v1", migrated != null ? migrated : "false");
        clearInstance();
        return PlayerData.instance(context());
    }

    private static Context context() { return RuntimeEnvironment.getApplication(); }
    private static AppPrefs prefs() { return AppPrefs.instance(context()); }
    private static void clearInstance() throws Exception {
        Field instance = PlayerData.class.getDeclaredField("sInstance");
        instance.setAccessible(true);
        instance.set(null, null);
    }
}
