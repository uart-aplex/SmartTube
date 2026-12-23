package com.liskovsoft.smartyoutubetv2.tv.ui.widgets.layout;

import android.app.Application;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Rect;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import androidx.leanback.widget.BaseGridView;
import androidx.leanback.widget.VerticalGridView;
import androidx.leanback.widget.HorizontalGridView;
import androidx.recyclerview.widget.RecyclerView;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = com.liskovsoft.smartyoutubetv2.tv.BuildConfig.ROBOLECTRIC_SDK,
        manifest = Config.NONE, application = Application.class)
public class GridPointerInputTest {
    @Test
    public void originalMouseSourceReachesCardDispatchUnchanged() {
        VerticalGridView grid = new VerticalGridView(RuntimeEnvironment.getApplication());
        int[] count = {0};
        grid.setOnTouchInterceptListener(e -> {
            assertEquals(InputDevice.SOURCE_MOUSE, e.getSource());
            assertEquals(MotionEvent.TOOL_TYPE_MOUSE, e.getToolType(0));
            count[0]++;
            return true;
        });
        for (int action : new int[]{MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE, MotionEvent.ACTION_UP}) {
            MotionEvent event = mouse(action, action == MotionEvent.ACTION_UP ? 0 : MotionEvent.BUTTON_PRIMARY);
            grid.dispatchTouchEvent(event);
            assertEquals(InputDevice.SOURCE_MOUSE, event.getSource());
            event.recycle();
        }
        assertEquals(3, count[0]);
    }

    @Test
    public void rightMouseButtonIsNotConverted() {
        VerticalGridView grid = new VerticalGridView(RuntimeEnvironment.getApplication());
        grid.setOnTouchInterceptListener(e -> {
            assertEquals(InputDevice.SOURCE_MOUSE, e.getSource());
            return true;
        });
        MotionEvent event = mouse(MotionEvent.ACTION_DOWN, MotionEvent.BUTTON_SECONDARY);
        grid.dispatchTouchEvent(event);
        event.recycle();
    }

    @Test
    public void directionKeysRestoreFocusAfterPointerUse() {
        TestGrid grid = new TestGrid(RuntimeEnvironment.getApplication());
        for (int key : new int[]{KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN,
                KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT}) {
            grid.setFocusScrollStrategy(BaseGridView.FOCUS_SCROLL_PAGE);
            grid.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, key));
            assertEquals(BaseGridView.FOCUS_SCROLL_ALIGNED, grid.getFocusScrollStrategy());
        }
        assertEquals(4, grid.target.requests);
    }

    @Test
    public void touchDevicesOnlyScrollWhenFocusedCardReachesEdge() {
        Shadows.shadowOf(RuntimeEnvironment.getApplication().getPackageManager())
                .setSystemFeature(PackageManager.FEATURE_TOUCHSCREEN, true);
        TestGrid grid = new TestGrid(RuntimeEnvironment.getApplication());
        grid.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_DOWN));
        assertEquals(BaseGridView.FOCUS_SCROLL_ITEM, grid.getFocusScrollStrategy());
    }

    @Test
    public void rightKeySelectsAdjacentVisibleCardWithoutPaging() {
        Shadows.shadowOf(RuntimeEnvironment.getApplication().getPackageManager())
                .setSystemFeature(PackageManager.FEATURE_TOUCHSCREEN, true);
        HorizontalGridView grid = new HorizontalGridView(RuntimeEnvironment.getApplication());
        grid.setFocusScrollStrategy(BaseGridView.FOCUS_SCROLL_ITEM);
        grid.setAdapter(new RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            @Override public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int type) {
                View card = new View(parent.getContext());
                RecyclerView.LayoutParams params = grid.getLayoutManager().generateDefaultLayoutParams();
                params.width = params.height = 100;
                card.setLayoutParams(params);
                card.setFocusableInTouchMode(true);
                return new RecyclerView.ViewHolder(card) {};
            }
            @Override public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {}
            @Override public int getItemCount() { return 20; }
        });
        grid.measure(View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(150, View.MeasureSpec.EXACTLY));
        grid.layout(0, 0, 400, 150);
        View first = grid.getLayoutManager().findViewByPosition(0);
        assertNotNull(first);
        assertTrue(first.requestFocusFromTouch());
        int left = first.getLeft();
        assertTrue(grid.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_RIGHT)));
        assertEquals(grid.getLayoutManager().findViewByPosition(1), grid.findFocus());
        assertEquals(left, first.getLeft());
    }

    @Test
    public void otherKeysDoNotRestorePointerFocus() {
        TestGrid grid = new TestGrid(RuntimeEnvironment.getApplication());
        grid.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK));
        assertEquals(0, grid.target.requests);
    }

    private static MotionEvent mouse(int action, int buttons) {
        MotionEvent.PointerProperties p = new MotionEvent.PointerProperties();
        p.id = 0;
        p.toolType = MotionEvent.TOOL_TYPE_MOUSE;
        MotionEvent.PointerCoords c = new MotionEvent.PointerCoords();
        c.x = c.y = 20;
        return MotionEvent.obtain(100, 150, action, 1, new MotionEvent.PointerProperties[]{p},
                new MotionEvent.PointerCoords[]{c}, 0, buttons, 1, 1, 0, 0, InputDevice.SOURCE_MOUSE, 0);
    }

    private static class FocusView extends View {
        int requests;
        FocusView(Context context) { super(context); }
        @Override public boolean requestFocus(int direction, Rect rect) { requests++; return true; }
    }

    private static class TestGrid extends VerticalGridView {
        final FocusView target;
        TestGrid(Context context) { super(context); target = new FocusView(context); }
        @Override public boolean isInTouchMode() { return true; }
        @Override public View findFocus() { return target; }
    }
}
