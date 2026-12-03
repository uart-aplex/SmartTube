package com.liskovsoft.smartyoutubetv2.common.app.presenters.service;

import com.liskovsoft.mediaserviceinterfaces.data.MediaGroup;
import com.liskovsoft.sharedutils.helpers.Helpers;
import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video;
import com.liskovsoft.smartyoutubetv2.common.prefs.AppPrefs;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import java.lang.reflect.Field;
import java.util.Arrays;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class RemovedMixesSidebarTest {
    @Test
    public void removesRetiredSectionAndResetsItsBootTarget() throws Exception {
        SidebarService sidebar = restore(23);
        assertFalse(sidebar.isSectionPinned(23));
        assertFalse(sidebar.getDefaultSections().containsValue(23));
        assertTrue(sidebar.isSectionPinned(MediaGroup.TYPE_MUSIC));
        assertEquals(MediaGroup.TYPE_HOME, sidebar.getBootSectionId());
        sidebar.onProfileChanged();
        assertFalse(sidebar.isSectionPinned(23));
    }

    @Test
    public void preservesExistingBootTarget() throws Exception {
        assertEquals(MediaGroup.TYPE_MUSIC, restore(MediaGroup.TYPE_MUSIC).getBootSectionId());
    }

    private SidebarService restore(int bootSection) throws Exception {
        Field instance = SidebarService.class.getDeclaredField("sInstance");
        instance.setAccessible(true);
        instance.set(null, null);
        Video mixes = new Video();
        mixes.sectionId = 23;
        Video music = new Video();
        music.sectionId = MediaGroup.TYPE_MUSIC;
        AppPrefs.instance(RuntimeEnvironment.getApplication()).setSidebarData(
                Helpers.mergeData(Arrays.asList(mixes, music), bootSection, true, true));
        return SidebarService.instance(RuntimeEnvironment.getApplication());
    }
}
