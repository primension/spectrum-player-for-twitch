package com.primension.primetime;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.View;

/**
 * Colour slider showing the full hue-wheel palette row: the left and right ends are both
 * #FF4747 and the middle covers every hue with channels mapped between 0x47 and 0xFF
 * (so the brightest RGB channel is always 255). Hue 264 is the default #9147FF.
 */
public class PaletteColorSliderView extends View {
    public interface Listener {
        void onHueChanged(int hueTenths);
    }

    /** Progress is stored in tenths of a degree (0..3600) for smooth, exact palette steps. */
    public static final int MAX_HUE_TENTHS = 3600;
    public static final int DEFAULT_HUE_TENTHS = 2640;

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trackEdgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbOuterPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbInnerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF trackRect = new RectF();
    private final float trackHeight;
    private final float thumbRadius;
    private final float sidePadding;

    private int progress = DEFAULT_HUE_TENTHS;
    private int accentColor = 0xFF9147FF;
    private Listener listener;

    public PaletteColorSliderView(Context context) {
        super(context);
        trackHeight = UiKit.dp(context, 14f);
        thumbRadius = UiKit.dp(context, 11f);
        sidePadding = thumbRadius + UiKit.dp(context, 2f);
        trackEdgePaint.setStyle(Paint.Style.STROKE);
        trackEdgePaint.setStrokeWidth(Math.max(1f, UiKit.dp(context, 1f)));
        trackEdgePaint.setColor(0x40FFFFFF);
        thumbShadowPaint.setColor(0x66000000);
        thumbOuterPaint.setColor(0xFFFFFFFF);
        thumbInnerPaint.setColor(accentColor);
        setClickable(true);
        setFocusable(true);
        setContentDescription("Accent color palette");
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void setAccentColor(int color) {
        accentColor = color;
        thumbInnerPaint.setColor(color);
        invalidate();
    }

    public int getProgress() {
        return progress;
    }

    public void setProgress(int hueTenths) {
        int clamped = Math.max(0, Math.min(MAX_HUE_TENTHS, hueTenths));
        progress = clamped;
        accentColor = UiKit.paletteColorForHue(clamped / 10f);
        thumbInnerPaint.setColor(accentColor);
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        float cy = h / 2f;
        trackRect.set(sidePadding, cy - trackHeight / 2f, Math.max(sidePadding + 1f, w - sidePadding), cy + trackHeight / 2f);
        int stops = 24;
        int[] colors = new int[stops + 1];
        for (int i = 0; i <= stops; i++) {
            colors[i] = UiKit.paletteColorForHue(i * (360f / stops));
        }
        trackPaint.setShader(new LinearGradient(trackRect.left, 0f, trackRect.right, 0f,
                colors, null, Shader.TileMode.CLAMP));
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int height = UiKit.dpi(this.getContext(), 42f);
        int heightMode = MeasureSpec.getMode(heightMeasureSpec);
        if (heightMode == MeasureSpec.EXACTLY) {
            height = MeasureSpec.getSize(heightMeasureSpec);
        } else if (heightMode == MeasureSpec.AT_MOST) {
            height = Math.min(height, MeasureSpec.getSize(heightMeasureSpec));
        }
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float radius = trackHeight / 2f;
        canvas.drawRoundRect(trackRect, radius, radius, trackPaint);
        canvas.drawRoundRect(trackRect, radius, radius, trackEdgePaint);

        float t = progress / (float) MAX_HUE_TENTHS;
        float cx = trackRect.left + trackRect.width() * t;
        float cy = getHeight() / 2f;
        canvas.drawCircle(cx, cy + UiKit.dp(getContext(), 1.5f), thumbRadius + UiKit.dp(getContext(), 2f), thumbShadowPaint);
        canvas.drawCircle(cx, cy, thumbRadius, thumbOuterPaint);
        canvas.drawCircle(cx, cy, thumbRadius * 0.64f, thumbInnerPaint);
    }

    private void updateFromTouch(float x) {
        float width = Math.max(1f, trackRect.width());
        float t = Math.max(0f, Math.min(1f, (x - trackRect.left) / width));
        int hueTenths = Math.round(t * MAX_HUE_TENTHS);
        if (hueTenths == progress) {
            return;
        }
        progress = hueTenths;
        accentColor = UiKit.paletteColorForHue(hueTenths / 10f);
        thumbInnerPaint.setColor(accentColor);
        invalidate();
        if (listener != null) {
            listener.onHueChanged(hueTenths);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!isEnabled()) {
            return super.onTouchEvent(event);
        }
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                updateFromTouch(event.getX());
                return true;
            case MotionEvent.ACTION_MOVE:
                updateFromTouch(event.getX());
                return true;
            case MotionEvent.ACTION_UP:
                updateFromTouch(event.getX());
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
                performClick();
                return true;
            case MotionEvent.ACTION_CANCEL:
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}
