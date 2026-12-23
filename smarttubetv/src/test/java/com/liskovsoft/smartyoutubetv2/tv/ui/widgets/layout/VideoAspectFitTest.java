package com.liskovsoft.smartyoutubetv2.tv.ui.widgets.layout;

import android.app.Application;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import com.google.android.exoplayer2.ui.AspectRatioFrameLayout;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = com.liskovsoft.smartyoutubetv2.tv.BuildConfig.ROBOLECTRIC_SDK,
        manifest = Config.NONE, application = Application.class)
public class VideoAspectFitTest {
    @Test public void sixteenNineVideoFitsTwentyOneNinePhone() { assertFit(2520, 1080, 16f / 9, 1920, 1080); }
    @Test public void sixteenNineVideoFitsTwentyNinePhone() { assertFit(2400, 1080, 16f / 9, 1920, 1080); }
    @Test public void ultrawideVideoFitsSixteenNineDisplay() { assertFit(1920, 1080, 21f / 9, 1920, 822); }
    @Test public void fourThreeVideoFitsUltrawidePhone() { assertFit(2520, 1080, 4f / 3, 1440, 1080); }
    @Test public void portraitVideoFitsLandscapePhone() { assertFit(2520, 1080, 9f / 16, 607, 1080); }
    @Test public void landscapeVideoFitsPortraitPhone() { assertFit(1080, 2520, 16f / 9, 1080, 607); }
    @Test public void standardTvFramingIsUnchanged() { assertFit(1920, 1080, 16f / 9, 1920, 1080); }

    @Test public void rotationRemeasuresAgainstNewViewport() {
        FrameLayout viewport = viewport(16f / 9);
        measure(viewport, 1080, 2520);
        assertEquals(1080, viewport.getChildAt(0).getWidth());
        measure(viewport, 2520, 1080);
        assertEquals(1920, viewport.getChildAt(0).getWidth());
        assertEquals(1080, viewport.getChildAt(0).getHeight());
    }

    private static void assertFit(int width, int height, float aspect, int expectedWidth, int expectedHeight) {
        FrameLayout viewport = viewport(aspect);
        measure(viewport, width, height);
        View video = viewport.getChildAt(0);
        assertEquals(expectedWidth, video.getWidth());
        assertEquals(expectedHeight, video.getHeight());
        assertTrue(video.getLeft() >= 0 && video.getTop() >= 0);
        assertTrue(video.getRight() <= width && video.getBottom() <= height);
        assertEquals(aspect, video.getWidth() / (float) video.getHeight(), 0.005f);
    }

    private static FrameLayout viewport(float aspect) {
        FrameLayout viewport = new FrameLayout(RuntimeEnvironment.getApplication());
        AspectRatioFrameLayout video = new AspectRatioFrameLayout(viewport.getContext());
        video.setAspectRatio(aspect);
        video.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FIT);
        video.setZoom(-1);
        viewport.addView(video, new FrameLayout.LayoutParams(-1, -1, Gravity.CENTER));
        return viewport;
    }

    private static void measure(FrameLayout viewport, int width, int height) {
        viewport.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        viewport.layout(0, 0, width, height);
    }
}
