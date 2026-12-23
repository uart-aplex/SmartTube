package com.liskovsoft.smartyoutubetv2.tv.presenter.base;

import android.app.Application;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import androidx.leanback.widget.VerticalGridView;
import androidx.recyclerview.widget.RecyclerView;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = com.liskovsoft.smartyoutubetv2.tv.BuildConfig.ROBOLECTRIC_SDK,
        manifest = Config.NONE, application = Application.class)
public class MouseCardGestureTest {
    private View view;
    private MouseCardGesture gesture;
    private int clicks;
    private int menus;

    @Before
    public void setup() {
        view = new View(RuntimeEnvironment.getApplication());
        view.layout(0, 0, 200, 200);
        view.setOnClickListener(v -> clicks++);
        view.setOnLongClickListener(v -> { menus++; return true; });
        gesture = new MouseCardGesture();
    }

    @Test
    public void shortClickStillOpensVideo() {
        send(MotionEvent.ACTION_DOWN, 0, 20, InputDevice.SOURCE_MOUSE, MotionEvent.BUTTON_PRIMARY);
        send(MotionEvent.ACTION_UP, 50, 20, InputDevice.SOURCE_MOUSE, 0);
        assertEquals(1, clicks);
        assertEquals(0, menus);
        assertFalse(view.isPressed());
    }

    @Test
    public void stationaryHoldOpensMenuOnlyOnRelease() {
        send(MotionEvent.ACTION_DOWN, 0, 20, InputDevice.SOURCE_MOUSE, MotionEvent.BUTTON_PRIMARY);
        assertEquals(0, menus);
        send(MotionEvent.ACTION_UP, ViewConfiguration.getLongPressTimeout() + 100, 20, InputDevice.SOURCE_MOUSE, 0);
        assertEquals(1, menus);
        assertEquals(0, clicks);
    }

    @Test
    public void dragAfterLongHoldDoesNotOpenMenuOrVideo() {
        send(MotionEvent.ACTION_DOWN, 0, 20, InputDevice.SOURCE_MOUSE, MotionEvent.BUTTON_PRIMARY);
        send(MotionEvent.ACTION_MOVE, 2000, 100, InputDevice.SOURCE_MOUSE, MotionEvent.BUTTON_PRIMARY);
        send(MotionEvent.ACTION_UP, 2100, 20, InputDevice.SOURCE_MOUSE, 0);
        assertEquals(0, menus);
        assertEquals(0, clicks);
    }

    @Test
    public void cancellationClearsPressedStateAndDoesNotClick() {
        send(MotionEvent.ACTION_DOWN, 0, 20, InputDevice.SOURCE_MOUSE, MotionEvent.BUTTON_PRIMARY);
        send(MotionEvent.ACTION_CANCEL, 100, 20, InputDevice.SOURCE_MOUSE, 0);
        assertFalse(view.isPressed());
        assertEquals(0, menus);
        assertEquals(0, clicks);
    }

    @Test
    public void normalizedMouseStillUsesMouseGesture() {
        assertTrue(send(MotionEvent.ACTION_DOWN, 0, 20, InputDevice.SOURCE_TOUCHSCREEN, MotionEvent.BUTTON_PRIMARY));
        send(MotionEvent.ACTION_UP, 50, 20, InputDevice.SOURCE_TOUCHSCREEN, 0);
        assertEquals(1, clicks);
    }

    @Test
    public void rightButtonUsesExistingContextHandling() {
        assertFalse(send(MotionEvent.ACTION_DOWN, 0, 20, InputDevice.SOURCE_MOUSE, MotionEvent.BUTTON_SECONDARY));
    }

    @Test
    public void injectedMouseWithoutButtonStateStillDefersMenu() {
        assertTrue(send(MotionEvent.ACTION_DOWN, 0, 20, InputDevice.SOURCE_MOUSE, 0));
        send(MotionEvent.ACTION_UP, 2000, 20, InputDevice.SOURCE_MOUSE, 0);
        assertEquals(1, menus);
    }

    @Test
    public void realGridInterceptsMouseDragWithoutOpeningCard() {
        VerticalGridView grid = new VerticalGridView(RuntimeEnvironment.getApplication());
        grid.setAdapter(new RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            @Override public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int type) {
                View card = new View(parent.getContext());
                RecyclerView.LayoutParams params = ((RecyclerView) parent).getLayoutManager().generateDefaultLayoutParams();
                params.width = 200;
                params.height = 150;
                card.setLayoutParams(params);
                card.setFocusable(true);
                card.setFocusableInTouchMode(true);
                card.setOnTouchListener(new MouseCardGesture());
                card.setOnClickListener(v -> clicks++);
                card.setOnLongClickListener(v -> { menus++; return true; });
                return new RecyclerView.ViewHolder(card) {};
            }
            @Override public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {}
            @Override public int getItemCount() { return 30; }
        });
        grid.measure(View.MeasureSpec.makeMeasureSpec(200, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY));
        grid.layout(0, 0, 200, 400);
        assertTrue(grid.getChildCount() > 0);
        gridMouse(grid, MotionEvent.ACTION_DOWN, 0, 120);
        gridMouse(grid, MotionEvent.ACTION_MOVE, 1500, 120);
        gridMouse(grid, MotionEvent.ACTION_MOVE, 1600, 30);
        assertEquals(RecyclerView.SCROLL_STATE_DRAGGING, grid.getScrollState());
        gridMouse(grid, MotionEvent.ACTION_UP, 1700, 30);
        assertEquals(0, menus);
        assertEquals(0, clicks);
    }

    private void gridMouse(VerticalGridView grid, int action, long elapsed, float y) {
        MotionEvent event = MotionEvent.obtain(100, 100 + elapsed, action, 20, y, 0);
        event.setSource(InputDevice.SOURCE_MOUSE);
        try { grid.dispatchTouchEvent(event); } finally { event.recycle(); }
    }

    private boolean send(int action, long elapsed, float x, int source, int buttons) {
        MotionEvent.PointerProperties pointer = new MotionEvent.PointerProperties();
        pointer.id = 0;
        pointer.toolType = MotionEvent.TOOL_TYPE_MOUSE;
        MotionEvent.PointerCoords coords = new MotionEvent.PointerCoords();
        coords.x = x;
        coords.y = 20;
        MotionEvent event = MotionEvent.obtain(100, 100 + elapsed, action, 1,
                new MotionEvent.PointerProperties[]{pointer}, new MotionEvent.PointerCoords[]{coords},
                0, buttons, 1, 1, 0, 0, source, 0);
        try { return gesture.onTouch(view, event); } finally { event.recycle(); }
    }
}
