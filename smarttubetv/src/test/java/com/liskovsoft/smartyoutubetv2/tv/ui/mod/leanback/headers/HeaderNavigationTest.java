package com.liskovsoft.smartyoutubetv2.tv.ui.mod.leanback.headers;

import android.app.Application;
import android.content.pm.PackageManager;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.View;
import androidx.fragment.app.FragmentActivity;
import androidx.leanback.widget.ArrayObjectAdapter;
import androidx.leanback.widget.HeaderItem;
import androidx.leanback.widget.PageRow;
import com.liskovsoft.smartyoutubetv2.tv.presenter.IconHeaderItemPresenter;
import androidx.leanback.widget.VerticalGridView;
import com.liskovsoft.smartyoutubetv2.tv.R;
import java.util.concurrent.TimeUnit;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = com.liskovsoft.smartyoutubetv2.tv.BuildConfig.ROBOLECTRIC_SDK,
        manifest = Config.NONE, application = Application.class)
public class HeaderNavigationTest {
    private ActivityController<FragmentActivity> controller;
    private VerticalGridView grid;

    @Before
    public void setup() {
        Shadows.shadowOf(RuntimeEnvironment.getApplication().getPackageManager())
                .setSystemFeature(PackageManager.FEATURE_TOUCHSCREEN, true);
        controller = Robolectric.buildActivity(FragmentActivity.class);
        FragmentActivity activity = controller.get();
        activity.setTheme(R.style.App_Theme_Leanback_Browse);
        controller.setup();
        ExtendedHeadersSupportFragment fragment = new ExtendedHeadersSupportFragment();
        ArrayObjectAdapter rows = new ArrayObjectAdapter(new IconHeaderItemPresenter(R.drawable.icon_home, null));
        for (int i = 0; i < 20; i++) rows.add(new PageRow(new HeaderItem(i, "Section " + i)));
        fragment.setAdapter(rows);
        activity.getSupportFragmentManager().beginTransaction()
                .add(android.R.id.content, fragment).commitNow();
        grid = fragment.getVerticalGridView();
        fragment.setAlignment(80);
        assertEquals(80, grid.getPaddingTop());
        grid.measure(View.MeasureSpec.makeMeasureSpec(500, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(300, View.MeasureSpec.EXACTLY));
        grid.layout(0, 0, 500, 300);
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(1, TimeUnit.SECONDS);
    }

    @After
    public void cleanup() { controller.pause().stop().destroy(); }

    @Test
    public void upTargetsExactlyPreviousHeaderAfterListWasScrolled() {
        grid.setSelectedPosition(15);
        grid.layout(0, 0, 500, 300);
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(1, TimeUnit.SECONDS);
        View current = grid.getLayoutManager().findViewByPosition(15);
        assertNotNull(current);
        assertTrue(current.requestFocusFromTouch());
        assertTrue(grid.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_UP)));
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(1, TimeUnit.SECONDS);
        assertEquals(14, grid.getSelectedPosition());
        assertNotNull(grid.getLayoutManager().findViewByPosition(14));
        View selected = grid.getLayoutManager().findViewByPosition(14);
        assertTrue(selected.getTop() >= grid.getPaddingTop());
        assertTrue(selected.getBottom() <= grid.getHeight());
    }

    @Test
    public void repeatedUpCanReachFirstHeader() {
        grid.setSelectedPosition(3);
        for (int i = 0; i < 3; i++) {
            grid.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_UP));
            Shadows.shadowOf(Looper.getMainLooper()).idleFor(1, TimeUnit.SECONDS);
        }
        assertEquals(0, grid.getSelectedPosition());
        assertNotNull(grid.getLayoutManager().findViewByPosition(0));
        View selected = grid.getLayoutManager().findViewByPosition(0);
        assertTrue(selected.getTop() >= grid.getPaddingTop());
        assertTrue(selected.getBottom() <= grid.getHeight());
    }

    @Test
    public void okAndHorizontalNavigationKeepExistingHandling() {
        assertFalse(ExtendedHeadersSupportFragment.navigateHeader(grid,
                new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_CENTER)));
        assertFalse(ExtendedHeadersSupportFragment.navigateHeader(grid,
                new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_RIGHT)));
    }
}
