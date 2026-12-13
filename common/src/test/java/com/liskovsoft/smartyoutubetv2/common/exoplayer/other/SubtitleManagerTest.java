package com.liskovsoft.smartyoutubetv2.common.exoplayer.other;

import com.google.android.exoplayer2.text.Cue;
import org.junit.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;

public class SubtitleManagerTest {
    @Test public void trailingWhitespaceDoesNotHideCaptions() {
        List<Cue> result = SubtitleManager.forceCenterAlignment(
                Arrays.asList(new Cue("translated line "), new Cue("next line\n")));
        assertEquals(2, result.size());
        assertEquals("translated line ", result.get(0).text.toString());
        assertEquals("next line\n", result.get(1).text.toString());
    }

    @Test public void repeatedWordsAndMultilineCaptionsRemainIntact() {
        List<Cue> result = SubtitleManager.forceCenterAlignment(Arrays.asList(
                new Cue("yes"), new Cue("yes"), new Cue("yes\nnext")));
        assertEquals("yes", result.get(1).text.toString());
        assertEquals("yes\nnext", result.get(2).text.toString());
    }

    @Test public void emptyCueListClearsCaptions() {
        assertTrue(SubtitleManager.forceCenterAlignment(Collections.emptyList()).isEmpty());
    }
}
