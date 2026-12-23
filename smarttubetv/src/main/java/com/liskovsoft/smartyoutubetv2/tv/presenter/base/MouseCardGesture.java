package com.liskovsoft.smartyoutubetv2.tv.presenter.base;

import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

/** Defers mouse menus until release so holding the button never prevents a drag. */
final class MouseCardGesture implements View.OnTouchListener {
    private boolean mPressed;
    private boolean mMoved;
    private float mX;
    private float mY;

    @Override
    public boolean onTouch(View view, MotionEvent event) {
        boolean mouse = (event.getSource() & InputDevice.SOURCE_MOUSE) == InputDevice.SOURCE_MOUSE
                || event.getToolType(0) == MotionEvent.TOOL_TYPE_MOUSE
                || (event.getButtonState() & MotionEvent.BUTTON_PRIMARY) != 0;
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            mPressed = mouse && (event.getButtonState() & MotionEvent.BUTTON_SECONDARY) == 0;
            mMoved = false;
            mX = event.getX();
            mY = event.getY();
        }
        if (!mPressed) {
            return false;
        }
        int slop = ViewConfiguration.get(view.getContext()).getScaledTouchSlop();
        if (Math.abs(event.getX() - mX) > slop || Math.abs(event.getY() - mY) > slop) {
            mMoved = true;
        }
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                view.setPressed(true);
                break;
            case MotionEvent.ACTION_UP:
                mPressed = false;
                view.setPressed(false);
                if (!mMoved) {
                    view.requestFocusFromTouch();
                    if (event.getEventTime() - event.getDownTime() >= ViewConfiguration.getLongPressTimeout()) {
                        view.performLongClick();
                    } else {
                        view.performClick();
                    }
                }
                break;
            case MotionEvent.ACTION_CANCEL:
                mPressed = false;
                view.setPressed(false);
                break;
        }
        return true;
    }
}
