package com.primension.primetime;

import android.content.Context;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.widget.ScrollView;

/**
 * ScrollView that reports a pull-down gesture when already at the top so the landing page can
 * show a refresh indicator and reload its current tab.
 */
public class PullRefreshScrollView extends ScrollView {
    public interface OnPullRefreshListener {
        void onPullProgress(float progress, boolean ready);

        void onPullCancel();

        void onRefresh();
    }

    private final float triggerPx;
    private final float touchSlop;
    private OnPullRefreshListener listener;
    private float downY;
    private boolean tracking;
    private boolean ready;

    public PullRefreshScrollView(Context context) {
        super(context);
        triggerPx = 56f * context.getResources().getDisplayMetrics().density;
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        setOverScrollMode(OVER_SCROLL_NEVER);
    }

    public void setOnPullRefreshListener(OnPullRefreshListener listener) {
        this.listener = listener;
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        int action = ev.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            downY = ev.getY();
            tracking = getScrollY() <= 0;
            ready = false;
        } else if (tracking) {
            float dy = ev.getY() - downY;
            if (getScrollY() > 0) {
                tracking = false;
                ready = false;
                if (listener != null) {
                    listener.onPullCancel();
                }
            } else if (action == MotionEvent.ACTION_MOVE) {
                if (dy > touchSlop) {
                    float progress = Math.max(0f,
                            Math.min(1f, (dy - touchSlop) / Math.max(1f, triggerPx - touchSlop)));
                    ready = dy >= triggerPx;
                    if (listener != null) {
                        listener.onPullProgress(progress, ready);
                    }
                }
            } else if (action == MotionEvent.ACTION_UP) {
                tracking = false;
                boolean fire = ready && dy >= triggerPx;
                ready = false;
                if (fire) {
                    if (listener != null) {
                        listener.onRefresh();
                    }
                } else if (listener != null) {
                    listener.onPullCancel();
                }
            } else if (action == MotionEvent.ACTION_CANCEL) {
                tracking = false;
                ready = false;
                if (listener != null) {
                    listener.onPullCancel();
                }
            }
        }
        return super.dispatchTouchEvent(ev);
    }
}
