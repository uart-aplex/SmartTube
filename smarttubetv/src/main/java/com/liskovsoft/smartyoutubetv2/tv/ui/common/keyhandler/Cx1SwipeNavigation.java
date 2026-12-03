package com.liskovsoft.smartyoutubetv2.tv.ui.common.keyhandler;

import android.content.Context;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.ViewConfiguration;

/** CX-1 buttons can report digitizer swipes/taps instead of DPAD keys. */
public final class Cx1SwipeNavigation {
    public interface TouchDispatcher { boolean dispatch(MotionEvent event); }
    public interface KeyDispatcher { void dispatch(int keyCode); }
    interface DeviceMatcher { boolean matches(MotionEvent event); }

    private final int mSlop;
    private final DeviceMatcher mMatcher;
    private boolean mTracking;
    private boolean mSwipeDetected;
    private int mDeviceId;
    private float mX;
    private float mY;
    private int mKeyCode;

    public Cx1SwipeNavigation(Context context) {
        this(Math.max(ViewConfiguration.get(context).getScaledTouchSlop() * 2,
                (int) (24 * context.getResources().getDisplayMetrics().density)), event -> {
            InputDevice device = event.getDevice();
            return device != null && isRemotePointer(event.getSource(), device.getName());
        });
    }

    Cx1SwipeNavigation(int slop, DeviceMatcher matcher) {
        mSlop = slop;
        mMatcher = matcher;
    }

    static boolean isRemotePointer(int source, String name) {
        return name != null && (name.equals("CX-1") || name.startsWith("CX-1 "))
                && (source & InputDevice.SOURCE_CLASS_POINTER) != 0
                && (source & InputDevice.SOURCE_MOUSE) != InputDevice.SOURCE_MOUSE;
    }

    public boolean dispatch(MotionEvent event, TouchDispatcher touch, KeyDispatcher key) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            mTracking = mMatcher.matches(event);
            mSwipeDetected = false;
            mKeyCode = KeyEvent.KEYCODE_DPAD_CENTER;
            mDeviceId = event.getDeviceId();
            mX = event.getX();
            mY = event.getY();
        }
        if (!mTracking || event.getDeviceId() != mDeviceId) {
            return touch.dispatch(event);
        }
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_MOVE:
            case MotionEvent.ACTION_UP:
                float dx = event.getX() - mX;
                float dy = event.getY() - mY;
                if (!mSwipeDetected && Math.max(Math.abs(dx), Math.abs(dy)) > mSlop) {
                    mKeyCode = Math.abs(dx) > Math.abs(dy)
                            ? (dx < 0 ? KeyEvent.KEYCODE_DPAD_RIGHT : KeyEvent.KEYCODE_DPAD_LEFT)
                            : (dy < 0 ? KeyEvent.KEYCODE_DPAD_DOWN : KeyEvent.KEYCODE_DPAD_UP);
                    mSwipeDetected = true;
                }
                if (event.getActionMasked() == MotionEvent.ACTION_UP) {
                    mTracking = false;
                    key.dispatch(mKeyCode);
                    return true;
                }
                // Do not touch an arbitrary screen coordinate before activating the focused item.
                return true;
            case MotionEvent.ACTION_CANCEL:
                mTracking = false;
                return true;
            default:
                return true;
        }
    }
}
