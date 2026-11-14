package com.liskovsoft.smartyoutubetv2.common.app.presenters.service;

import com.liskovsoft.mediaserviceinterfaces.data.MediaGroup;
import com.liskovsoft.sharedutils.helpers.Helpers;
import com.liskovsoft.sharedutils.prefs.GlobalPreferences;
import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video;
import com.liskovsoft.smartyoutubetv2.common.prefs.AppPrefs;
import com.liskovsoft.youtubeapi.browse.v2.MixesFilter;
import com.liskovsoft.youtubeapi.common.models.impl.mediagroup.MediaGroupOptions;
import com.liskovsoft.youtubeapi.service.internal.MediaServiceData;

import org.junit.Test;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class MixesSidebarTest {
    @Before
    public void resetSidebarProfile() throws Exception {
        Field instance = SidebarService.class.getDeclaredField("sInstance");
        instance.setAccessible(true);
        instance.set(null, null);
        AppPrefs.instance(RuntimeEnvironment.getApplication()).setSidebarData(
                Helpers.mergeData(new ArrayList<Video>(), MediaGroup.TYPE_HOME, true, false));
    }

    @Test
    public void newProfilesShowMixes() {
        SidebarService sidebar = SidebarService.instance(RuntimeEnvironment.getApplication());
        assertTrue(sidebar.isSectionPinned(MediaGroup.TYPE_MIXES));
        assertTrue(sidebar.getDefaultSections().containsValue(MediaGroup.TYPE_MIXES));
    }

    @Test
    public void userCanHideMixesWithoutItReturningOnRestore() {
        SidebarService sidebar = SidebarService.instance(RuntimeEnvironment.getApplication());
        sidebar.enableSection(MediaGroup.TYPE_MIXES, false);
        sidebar.onProfileChanged();
        assertFalse(sidebar.isSectionPinned(MediaGroup.TYPE_MIXES));
    }

    @Test
    public void legacySidebarAddsMixesOnceAndPreservesBootSection() {
        SidebarService sidebar = SidebarService.instance(RuntimeEnvironment.getApplication());
        List<Video> oldItems = new ArrayList<>(sidebar.getPinnedItems());
        oldItems.removeIf(item -> item.sectionId == MediaGroup.TYPE_MIXES);
        AppPrefs.instance(RuntimeEnvironment.getApplication()).setSidebarData(
                Helpers.mergeData(oldItems, MediaGroup.TYPE_MUSIC, true));
        sidebar.onProfileChanged();
        assertTrue(sidebar.isSectionPinned(MediaGroup.TYPE_MIXES));
        assertEquals(MediaGroup.TYPE_MUSIC, sidebar.getBootSectionId());
        sidebar.onProfileChanged();
        assertEquals(1, sidebar.getPinnedItems().stream()
                .filter(item -> item.sectionId == MediaGroup.TYPE_MIXES).count());
    }

    @Test
    public void dedicatedSectionIgnoresGlobalHideMixesFilter() {
        GlobalPreferences.instance(RuntimeEnvironment.getApplication());
        MediaServiceData data = MediaServiceData.instance();
        boolean hidden = data.isContentHidden(MediaServiceData.CONTENT_MIXES);
        try {
            data.setContentHidden(MediaServiceData.CONTENT_MIXES, true);
            assertFalse(MediaGroupOptions.Companion.create(MediaGroup.TYPE_MIXES, null).getRemoveMixes());
            assertTrue(MediaGroupOptions.Companion.create(MediaGroup.TYPE_HOME, null).getRemoveMixes());
        } finally {
            data.setContentHidden(MediaServiceData.CONTENT_MIXES, hidden);
        }
    }

    @Test
    public void matchesLocalizedMixesChipButNotMusicOrAlbums() {
        assertTrue(MixesFilter.matchesTitle("  MIXES  "));
        assertTrue(MixesFilter.matchesTitle("\u5408\u8f2f"));
        assertTrue(MixesFilter.matchesTitle("\u5408\u8f91"));
        assertFalse(MixesFilter.matchesTitle(null));
        assertFalse(MixesFilter.matchesTitle("Music"));
        assertFalse(MixesFilter.matchesTitle("Albums"));
        assertFalse(MixesFilter.matchesTitle("My favorite mixes"));
    }
}
