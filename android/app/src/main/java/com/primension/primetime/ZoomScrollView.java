package com.primension.primetime;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.widget.ScrollView;

/**
 * ScrollView that recognises a two-finger pinch and reports incremental scale factors while
 * suppressing scrolling for the duration of the pinch.
 */
public class ZoomScrollView extends ScrollView {
    public interface ZoomListener {
        void onZoom(float scaleFactor);

        void onZoomEnd();
    }

    private ScaleGestureDetector scaleDetector;
    private ZoomListener zoomListener;
    private boolean zooming = false;

    public ZoomScrollView(Context context) {
        super(context);
        init(context);
    }

    public ZoomScrollView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        scaleDetector = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScaleBegin(ScaleGestureDetector detector) {
                zooming = true;
                return true;
            }

            @Override
            public boolean onScale(ScaleGestureDetector detector) {
                if (zoomListener != null) {
                    zoomListener.onZoom(detector.getScaleFactor());
                }
                return true;
            }

            @Override
            public void onScaleEnd(ScaleGestureDetector detector) {
                if (zoomListener != null) {
                    zoomListener.onZoomEnd();
                }
            }
        });
        scaleDetector.setQuickScaleEnabled(false);
    }

    public void setZoomListener(ZoomListener listener) {
        zoomListener = listener;
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        scaleDetector.onTouchEvent(ev);
        return super.dispatchTouchEvent(ev);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        if (zooming || ev.getPointerCount() > 1) {
            return true;
        }
        return super.onInterceptTouchEvent(ev);
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        if (zooming || ev.getPointerCount() > 1) {
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                zooming = false;
            }
            return true;
        }
        return super.onTouchEvent(ev);
    }
}
