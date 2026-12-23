package com.liskovsoft.smartyoutubetv2.tv;

import android.app.Application;
import android.net.Uri;
import com.google.android.exoplayer2.C;
import com.google.android.exoplayer2.source.chunk.CaptionFallback;
import java.util.Collections;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = com.liskovsoft.smartyoutubetv2.tv.BuildConfig.ROBOLECTRIC_SDK,
        manifest = Config.NONE, application = Application.class)
public class CaptionFallbackTest {
    private static final String BASE = "https://www.youtube.com/api/timedtext?";

    @Test public void retriesOnlyTranslatedChineseTwice() {
        Uri translated = Uri.parse(BASE + "lang=ja&tlang=zh-Hant");
        assertEquals(5000, CaptionFallback.retryDelayMs(translated, 1, Collections.emptyMap()));
        assertEquals(15000, CaptionFallback.retryDelayMs(translated, 2, Collections.emptyMap()));
        assertEquals(C.TIME_UNSET, CaptionFallback.retryDelayMs(translated, 3, Collections.emptyMap()));
        assertEquals(C.TIME_UNSET, CaptionFallback.retryDelayMs(
                CaptionFallback.original(translated), 1, Collections.emptyMap()));
    }

    @Test public void respectsServerBackoff() {
        Uri translated = Uri.parse(BASE + "lang=ko&tlang=zh-Hant");
        assertEquals(25000, CaptionFallback.retryDelayMs(translated, 1,
                Collections.singletonMap("retry-after", Collections.singletonList("25"))));
        for (String value : new String[]{"120", "Wed, 21 Oct 2037 07:28:00 GMT"}) {
            assertEquals(C.TIME_UNSET, CaptionFallback.retryDelayMs(translated, 1,
                    Collections.singletonMap("Retry-After", Collections.singletonList(value))));
        }
    }

    @Test public void preservesOriginalLanguageAndEncoding() {
        Uri source = Uri.parse(BASE + "lang=ja&x=a%2Bb%20c&tlang=zh-Hant&x=d&fmt=vtt");
        assertTrue(CaptionFallback.supports(source));
        assertEquals(BASE + "lang=ja&x=a%2Bb%20c&x=d&fmt=vtt", CaptionFallback.original(source).toString());
        assertFalse(CaptionFallback.supports(CaptionFallback.original(source)));
    }

    @Test public void supportsBothChineseTargets() {
        assertTrue(CaptionFallback.supports(Uri.parse(BASE + "lang=ko&tlang=zh-Hans")));
        assertTrue(CaptionFallback.supports(Uri.parse(BASE + "lang=fr-CA&tlang=zh-Hant")));
    }

    @Test public void originalOrNonChineseTrackIsUntouched() {
        assertFalse(CaptionFallback.supports(Uri.parse(BASE + "lang=en")));
        assertFalse(CaptionFallback.supports(Uri.parse(BASE + "lang=ja&tlang=en")));
        assertFalse(CaptionFallback.supports(Uri.parse(BASE + "lang=ko&tlang=zh&tlang=en")));
    }

    @Test public void refusesUnrelatedRequests() {
        assertFalse(CaptionFallback.supports(Uri.parse("https://notyoutube.com/api/timedtext?lang=en&tlang=zh")));
        assertFalse(CaptionFallback.supports(Uri.parse("https://youtube.com/watch?lang=en&tlang=zh")));
        assertFalse(CaptionFallback.supports(Uri.parse(BASE + "tlang=zh")));
    }
}
