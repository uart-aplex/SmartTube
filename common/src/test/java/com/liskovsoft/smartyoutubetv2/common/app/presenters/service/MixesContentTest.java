package com.liskovsoft.smartyoutubetv2.common.app.presenters.service;

import com.google.gson.Gson;
import com.liskovsoft.mediaserviceinterfaces.data.MediaGroup;
import com.liskovsoft.sharedutils.prefs.GlobalPreferences;
import com.liskovsoft.youtubeapi.browse.v2.gen.BrowseResult;
import com.liskovsoft.youtubeapi.common.models.impl.mediagroup.BrowseMediaGroup;
import com.liskovsoft.youtubeapi.common.models.impl.mediagroup.MediaGroupOptions;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class MixesContentTest {
    @Before
    public void initPreferences() {
        GlobalPreferences.instance(RuntimeEnvironment.getApplication());
    }

    @Test
    public void mixesSectionKeepsOnlyRadioPlaylists() {
        MediaGroup group = group(MediaGroup.TYPE_MIXES, video("first", "RDmix") + ","
                + video("ordinary", null) + "," + video("playlist", "PLnormal"));
        assertEquals(1, group.getMediaItems().size());
        assertEquals("RDmix", group.getMediaItems().get(0).getPlaylistId());
    }

    @Test
    public void homeSectionStillIncludesOrdinaryVideos() {
        assertEquals(2, group(MediaGroup.TYPE_HOME,
                video("ordinary", null) + "," + video("playlist", "PLnormal")).getMediaItems().size());
    }

    @Test
    public void noMixesProducesEmptyGroupInsteadOfRecommendations() {
        assertTrue(group(MediaGroup.TYPE_MIXES, video("ordinary", null)).isEmpty());
    }

    private static MediaGroup group(int type, String items) {
        String json = "{\"contents\":{\"twoColumnBrowseResultsRenderer\":{\"tabs\":[{\"tabRenderer\":{"
                + "\"content\":{\"richGridRenderer\":{\"contents\":[" + items + "]}}}}]}}}";
        BrowseResult result = new Gson().fromJson(json, BrowseResult.class);
        return new BrowseMediaGroup(result, MediaGroupOptions.Companion.create(type, null), null);
    }

    private static String video(String id, String playlist) {
        return "{\"richItemRenderer\":{\"content\":{\"videoRenderer\":{\"videoId\":\"" + id
                + "\",\"title\":{\"simpleText\":\"test\"},\"navigationEndpoint\":{\"watchEndpoint\":{\"videoId\":\""
                + id + "\"" + (playlist != null ? ",\"playlistId\":\"" + playlist + "\"" : "") + "}}}}}}";
    }
}
