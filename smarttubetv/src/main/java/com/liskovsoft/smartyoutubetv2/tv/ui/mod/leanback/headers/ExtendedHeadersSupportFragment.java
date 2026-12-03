package com.liskovsoft.smartyoutubetv2.tv.ui.mod.leanback.headers;

import android.view.KeyEvent;
import android.os.Bundle;
import android.graphics.Rect;
import android.view.View;
import android.view.View.OnLayoutChangeListener;
import androidx.leanback.app.HeadersSupportFragment;
import androidx.leanback.widget.ItemBridgeAdapter;
import androidx.leanback.widget.Row;
import androidx.leanback.widget.RowHeaderPresenter;
import androidx.leanback.widget.BaseGridView;
import androidx.leanback.widget.VerticalGridView;
import androidx.recyclerview.widget.RecyclerView;
import com.liskovsoft.sharedutils.helpers.Helpers;
import com.liskovsoft.sharedutils.helpers.KeyHelpers;
import com.liskovsoft.sharedutils.mylogger.Log;

public class ExtendedHeadersSupportFragment extends HeadersSupportFragment {
    public interface OnHeaderLongPressedListener {
        /**
         * Called when a header item has been long pressed.
         *
         * @param viewHolder Row ViewHolder object corresponding to the selected Header.
         * @param row Row object corresponding to the selected Header.
         */
        void onHeaderLongPressed(RowHeaderPresenter.ViewHolder viewHolder, Row row);
    }

    private OnHeaderLongPressedListener mOnHeaderLongPressedListener;

    public ExtendedHeadersSupportFragment() {
        Helpers.setField(this, "mAdapterListener", mCustomAdapterListener);
    }

    public void setOnHeaderLongPressedListener(OnHeaderLongPressedListener listener) {
        mOnHeaderLongPressedListener = listener;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (Helpers.isTouchSupported(requireContext())) {
            VerticalGridView grid = getVerticalGridView();
            grid.setOnKeyInterceptListener(event -> navigateHeader(grid, event));
        }
    }

    @Override
    public void setAlignment(int windowAlignOffsetTop) {
        super.setAlignment(windowAlignOffsetTop);
        VerticalGridView grid = getVerticalGridView();
        if (grid != null && Helpers.isTouchSupported(requireContext())) {
            // Non-aligned pointer navigation must not put headers behind the title/search area.
            grid.setPadding(grid.getPaddingLeft(), Math.max(0, windowAlignOffsetTop),
                    grid.getPaddingRight(), grid.getPaddingBottom());
            grid.setClipToPadding(true);
        }
    }

    static boolean navigateHeader(VerticalGridView grid, KeyEvent event) {
        int code = event.getKeyCode();
        if (code != KeyEvent.KEYCODE_DPAD_UP && code != KeyEvent.KEYCODE_DPAD_DOWN) {
            return false;
        }
        if (event.getAction() != KeyEvent.ACTION_DOWN || grid.getAdapter() == null) {
            return true;
        }
        int count = grid.getAdapter().getItemCount();
        if (count == 0) return true;
        int current = Math.max(0, grid.getSelectedPosition());
        View focused = grid.findFocus();
        RecyclerView.ViewHolder focusedHolder = focused != null ? grid.findContainingViewHolder(focused) : null;
        if (focusedHolder != null && focusedHolder.getAdapterPosition() != RecyclerView.NO_POSITION) {
            current = focusedHolder.getAdapterPosition();
        }
        int target = Math.max(0, Math.min(count - 1, current + (code == KeyEvent.KEYCODE_DPAD_UP ? -1 : 1)));
        Log.d("HeaderNavigation", "key=%s selected=%s focused=%s target=%s count=%s",
                code, grid.getSelectedPosition(), current, target, count);
        View child = grid.getLayoutManager().findViewByPosition(target);
        Rect visible = new Rect();
        if (child != null && child.getGlobalVisibleRect(visible) && visible.height() >= child.getHeight() - 2) {
            grid.setFocusScrollStrategy(BaseGridView.FOCUS_SCROLL_ITEM);
            grid.setSelectedPosition(target);
            child.requestFocusFromTouch();
        } else {
            // Offscreen header rows must be materialized/scrolled, not skipped by FocusFinder.
            grid.setFocusScrollStrategy(BaseGridView.FOCUS_SCROLL_ALIGNED);
            grid.setSelectedPosition(target, holder -> {
                if (holder != null) holder.itemView.requestFocusFromTouch();
            });
        }
        return true;
    }

    private final ItemBridgeAdapter.AdapterListener mCustomAdapterListener =
            new ItemBridgeAdapter.AdapterListener() {
                @Override
                public void onCreate(final ItemBridgeAdapter.ViewHolder viewHolder) {
                    ItemBridgeAdapter.Wrapper wrapper = (ItemBridgeAdapter.Wrapper) Helpers.getField(ExtendedHeadersSupportFragment.this, "mWrapper");
                    OnLayoutChangeListener layoutChangeListener = (OnLayoutChangeListener) Helpers.getField(ExtendedHeadersSupportFragment.this, "sLayoutChangeListener");

                    View headerView = viewHolder.getViewHolder().view;
                    // Remote digitizer input enters touch mode before its DPAD translation.
                    headerView.setFocusableInTouchMode(true);
                    headerView.setOnClickListener(v -> {
                        OnHeaderClickedListener onHeaderClickedListener =
                                (OnHeaderClickedListener) Helpers.getField(ExtendedHeadersSupportFragment.this, "mOnHeaderClickedListener");
                        if (onHeaderClickedListener != null) {
                            onHeaderClickedListener.onHeaderClicked(
                                    (RowHeaderPresenter.ViewHolder) viewHolder.getViewHolder(),
                                    (Row) viewHolder.getItem());
                        }
                    });

                    // NEW CODE
                    headerView.setOnLongClickListener(v -> {
                        if (mOnHeaderLongPressedListener != null) {
                            mOnHeaderLongPressedListener.onHeaderLongPressed(
                                    (RowHeaderPresenter.ViewHolder) viewHolder.getViewHolder(),
                                    (Row) viewHolder.getItem());
                            return true; // don't provoke single click event
                        }

                        return false; // work as usual
                    });

                    // NEW CODE
                    headerView.setOnKeyListener((v, keyCode, event) -> {
                        if (mOnHeaderLongPressedListener != null) {
                            if (KeyHelpers.isMenuKey(keyCode)) {
                                if (event.getAction() == KeyEvent.ACTION_DOWN) {
                                    mOnHeaderLongPressedListener.onHeaderLongPressed(
                                            (RowHeaderPresenter.ViewHolder) viewHolder.getViewHolder(),
                                            (Row) viewHolder.getItem());
                                }
                            }
                        }

                        return false; // enable navigation events
                    });

                    if (wrapper != null) {
                        viewHolder.itemView.addOnLayoutChangeListener(layoutChangeListener);
                    } else {
                        headerView.addOnLayoutChangeListener(layoutChangeListener);
                    }
                }

            };
}
