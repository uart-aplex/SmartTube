package com.liskovsoft.smartyoutubetv2.common.misc;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AiChannelFilterTest {
    private static final String CHANNEL_ID = "UCabcdefghijklmnopqrstuv";

    @Test
    public void parsesBlocklistWithoutTreatingNamesAsHandles() throws Exception {
        Set<String> channels = parseFixture();
        assertEquals(2, channels.size());
        assertTrue(AiChannelFilter.matches(channels, CHANNEL_ID, null, null));
        assertFalse(AiChannelFilter.matches(channels, CHANNEL_ID.toUpperCase(java.util.Locale.ROOT), null, null));
        assertFalse(AiChannelFilter.matches(channels, null, null, "Example"));
        assertFalse(AiChannelFilter.matches(channels, null, null, null));
    }

    @Test
    public void matchesCanonicalHandlesCaseInsensitivelyAndExactly() throws Exception {
        Set<String> channels = parseFixture();
        assertTrue(AiChannelFilter.matches(channels, null, "/@eXample", "Different name"));
        assertTrue(AiChannelFilter.matches(channels, null, null, "@Example"));
        assertFalse(AiChannelFilter.matches(channels, null, "/@example-extra", "@Example"));
    }

    private Set<String> parseFixture() throws Exception {
        String data = "! AiSList metadata\r\n @Example \r\n@example\n" + CHANNEL_ID
                + "\n\nDisplay name\nhttps://example.com/@Example\n";
        return AiChannelFilter.parse(new ByteArrayInputStream(data.getBytes("UTF-8")));
    }
}
