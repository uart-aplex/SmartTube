package com.liskovsoft.smartyoutubetv2.common.app.presenters.service;

import com.google.gson.Gson;
import com.liskovsoft.youtubeapi.browse.v2.MixesFilter;
import com.liskovsoft.youtubeapi.browse.v2.gen.BrowseHelperKt;
import com.liskovsoft.youtubeapi.browse.v2.gen.BrowseResult;
import com.liskovsoft.youtubeapi.browse.v2.gen.ChipItemWrapper;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class MixesChipTest {
    @Test
    public void selectsLocalizedLegacyChip() {
        String chips = legacy("Music", "music") + "," + legacy("\u5408\u8f2f", "mixes-token");
        ChipItemWrapper chip = MixesFilter.findChip(home("feedFilterChipBarRenderer", "contents", chips));
        assertEquals("mixes-token", BrowseHelperKt.getContinuationToken(chip));
    }

    @Test
    public void selectsModernViewModelChip() {
        String chip = "{\"chipViewModel\":{\"text\":\"Mixes\",\"tapCommand\":{\"innertubeCommand\":{"
                + "\"continuationCommand\":{\"token\":\"modern-mixes\"}}}}}";
        ChipItemWrapper result = MixesFilter.findChip(home("chipBarViewModel", "chips", chip));
        assertEquals("modern-mixes", BrowseHelperKt.getContinuationToken(result));
    }

    @Test
    public void doesNotUseUnrelatedOrTokenlessChip() {
        assertNull(MixesFilter.findChip(null));
        assertNull(MixesFilter.findChip(home("feedFilterChipBarRenderer", "contents",
                legacy("Mixes", "") + "," + legacy("Music", "not-mixes"))));
    }

    private static String legacy(String title, String token) {
        return "{\"chipCloudChipRenderer\":{\"text\":{\"simpleText\":\"" + title
                + "\"},\"navigationEndpoint\":{\"continuationCommand\":{\"token\":\"" + token + "\"}}}}";
    }

    private static BrowseResult home(String renderer, String itemsKey, String chips) {
        String json = "{\"contents\":{\"twoColumnBrowseResultsRenderer\":{\"tabs\":[{\"tabRenderer\":{"
                + "\"content\":{\"richGridRenderer\":{\"header\":{\"" + renderer + "\":{\"" + itemsKey
                + "\":[" + chips + "]}}}}}}]}}}";
        return new Gson().fromJson(json, BrowseResult.class);
    }
}
