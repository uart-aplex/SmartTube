package com.liskovsoft.smartyoutubetv2.tv.ui.common.keyhandler;

import android.app.Application;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import androidx.fragment.app.FragmentActivity;
import androidx.leanback.widget.ArrayObjectAdapter;
import androidx.leanback.widget.HeaderItem;
import androidx.leanback.widget.ItemBridgeAdapter;
import androidx.leanback.widget.Row;
import androidx.leanback.widget.RowHeaderPresenter;
import androidx.leanback.widget.VerticalGridView;
import com.liskovsoft.smartyoutubetv2.tv.R;
import com.liskovsoft.smartyoutubetv2.tv.ui.mod.leanback.headers.ExtendedHeadersSupportFragment;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Robolectric;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = com.liskovsoft.smartyoutubetv2.tv.BuildConfig.ROBOLECTRIC_SDK,
        manifest = Config.NONE, application = Application.class)
public class Cx1SwipeNavigationTest {
    private final List<Integer> touches = new ArrayList<>();
    private final List<Integer> keys = new ArrayList<>();
    private final Cx1SwipeNavigation adapter = new Cx1SwipeNavigation(30, e -> true);

    @Test
    public void upwardSwipeProducesOneDownKeyAndNoScrollingMoves() {
        swipe(100, 500, 100, 100);
        assertEquals(Arrays.asList(KeyEvent.KEYCODE_DPAD_DOWN), keys);
        assertTrue(touches.isEmpty());
    }

    @Test
    public void downwardSwipeProducesUpKey() {
        swipe(100, 100, 100, 500);
        assertEquals(Arrays.asList(KeyEvent.KEYCODE_DPAD_UP), keys);
    }

    @Test
    public void leftSwipeProducesRightKey() {
        swipe(500, 100, 100, 100);
        assertEquals(Arrays.asList(KeyEvent.KEYCODE_DPAD_RIGHT), keys);
    }

    @Test
    public void rightSwipeProducesLeftKey() {
        swipe(100, 100, 500, 100);
        assertEquals(Arrays.asList(KeyEvent.KEYCODE_DPAD_LEFT), keys);
    }

    @Test
    public void remoteTapAndSmallJitterActivateFocusedItemWithoutTouchingScreen() {
        send(adapter, MotionEvent.ACTION_DOWN, 100, 100);
        send(adapter, MotionEvent.ACTION_MOVE, 102, 103);
        send(adapter, MotionEvent.ACTION_UP, 103, 104);
        assertEquals(Arrays.asList(KeyEvent.KEYCODE_DPAD_CENTER), keys);
        assertTrue(touches.isEmpty());
    }

    @Test
    public void cancelledSwipeDoesNotNavigate() {
        send(adapter, MotionEvent.ACTION_DOWN, 100, 500);
        send(adapter, MotionEvent.ACTION_MOVE, 100, 100);
        send(adapter, MotionEvent.ACTION_CANCEL, 100, 100);
        assertTrue(keys.isEmpty());
        assertTrue(touches.isEmpty());
    }

    @Test
    public void cancelledTapDoesNotActivateFocusedItem() {
        send(adapter, MotionEvent.ACTION_DOWN, 100, 100);
        send(adapter, MotionEvent.ACTION_CANCEL, 100, 100);
        assertTrue(keys.isEmpty());
        assertTrue(touches.isEmpty());
    }

    @Test
    public void remoteOkKeepsSidebarFocusAndInvokesSelectedHeader() {
        ActivityController<FragmentActivity> controller = Robolectric.buildActivity(FragmentActivity.class);
        FragmentActivity activity = controller.get();
        activity.setTheme(R.style.App_Theme_Leanback_Browse);
        controller.setup();
        try {
            ExtendedHeadersSupportFragment fragment = new ExtendedHeadersSupportFragment();
            ArrayObjectAdapter rows = new ArrayObjectAdapter(new RowHeaderPresenter());
            rows.add(new Row(new HeaderItem(1, "Home")));
            fragment.setAdapter(rows);
            int[] clicks = {0};
            fragment.setOnHeaderClickedListener((holder, row) -> clicks[0]++);
            activity.getSupportFragmentManager().beginTransaction()
                    .add(android.R.id.content, fragment).commitNow();
            VerticalGridView grid = fragment.getVerticalGridView();
            grid.measure(View.MeasureSpec.makeMeasureSpec(500, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY));
            grid.layout(0, 0, 500, 800);
            ItemBridgeAdapter.ViewHolder holder = (ItemBridgeAdapter.ViewHolder) grid.findViewHolderForAdapterPosition(0);
            assertNotNull(holder);
            View header = holder.getViewHolder().view;
            assertTrue(header.isFocusableInTouchMode());
            assertTrue(header.requestFocusFromTouch());
            Cx1SwipeNavigation.KeyDispatcher activate = code -> {
                assertTrue(header.hasFocus());
                header.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, code));
                header.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, code));
            };
            MotionEvent down = MotionEvent.obtain(100, 100, MotionEvent.ACTION_DOWN, 900, 900, 0);
            MotionEvent up = MotionEvent.obtain(100, 150, MotionEvent.ACTION_UP, 900, 900, 0);
            try {
                adapter.dispatch(down, e -> { fail("Remote coordinates must not reach the UI"); return false; }, activate);
                adapter.dispatch(up, e -> { fail("Remote coordinates must not reach the UI"); return false; }, activate);
            } finally {
                down.recycle();
                up.recycle();
            }
            assertEquals(1, clicks[0]);
        } finally {
            controller.pause().stop().destroy();
        }
    }

    @Test
    public void ordinaryInputIsPassedThroughWithoutTranslation() {
        Cx1SwipeNavigation normal = new Cx1SwipeNavigation(30, e -> false);
        send(normal, MotionEvent.ACTION_DOWN, 100, 500);
        send(normal, MotionEvent.ACTION_MOVE, 100, 100);
        send(normal, MotionEvent.ACTION_UP, 100, 100);
        assertTrue(keys.isEmpty());
        assertEquals(Arrays.asList(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE, MotionEvent.ACTION_UP), touches);
    }

    @Test
    public void deviceGuardIncludesCx1DigitizerButNotMouseOrOtherTouchscreens() {
        assertTrue(Cx1SwipeNavigation.isRemotePointer(InputDevice.SOURCE_TOUCHSCREEN, "CX-1"));
        assertTrue(Cx1SwipeNavigation.isRemotePointer(InputDevice.SOURCE_STYLUS, "CX-1 Consumer Control"));
        assertFalse(Cx1SwipeNavigation.isRemotePointer(InputDevice.SOURCE_MOUSE, "CX-1 Mouse"));
        assertFalse(Cx1SwipeNavigation.isRemotePointer(InputDevice.SOURCE_TOUCHSCREEN, "ILITEK_TDDI"));
        assertFalse(Cx1SwipeNavigation.isRemotePointer(InputDevice.SOURCE_KEYBOARD, "CX-1 Keyboard"));
        assertFalse(Cx1SwipeNavigation.isRemotePointer(InputDevice.SOURCE_TOUCHSCREEN, "CX-10"));
    }

    private void swipe(float x1, float y1, float x2, float y2) {
        send(adapter, MotionEvent.ACTION_DOWN, x1, y1);
        send(adapter, MotionEvent.ACTION_MOVE, (x1 + x2) / 2, (y1 + y2) / 2);
        send(adapter, MotionEvent.ACTION_MOVE, x2, y2);
        send(adapter, MotionEvent.ACTION_UP, x2, y2);
    }

    private void send(Cx1SwipeNavigation target, int action, float x, float y) {
        MotionEvent event = MotionEvent.obtain(100, 200, action, x, y, 0);
        try {
            assertTrue(target.dispatch(event, e -> { touches.add(e.getActionMasked()); return true; }, keys::add));
            assertEquals(action, event.getActionMasked());
        } finally {
            event.recycle();
        }
    }
}
