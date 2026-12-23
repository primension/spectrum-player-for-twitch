package com.primension.primetime;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

/**
 * Gesture hint styled like the SPECTRUM hint bubble: solid dark background, accent border,
 * white + accent text (12.5sp bold sans-serif-medium) and an animated accent arrow.
 */
public class GestureHintView extends View {
    public enum Mode {
        SWIPE_UP,
        SWIPE_UP_FOLLOWING,
        SWIPE_UP_AGAIN_CHAT,
        SWIPE_UP_ROTATE,
        SWIPE_DOWN_PIP,
        DRAG_RESIZE,
        SWIPE_RIGHT,
        SWIPE_LEFT
    }

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint accentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arrowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bubble = new RectF();
    private final float density;
    private final float scaledDensity;
    private final float padH;
    private final float padV;
    private final float cornerRadius;
    private int accentColor = 0xFF9147FF;
    private Mode mode = Mode.SWIPE_UP;
    private String prefix = "Swipe up to show ";
    private String accentWord = "Chat";
    private float arrowOffset = 0f;
    private ValueAnimator pulseAnimator;

    public GestureHintView(Context context) {
        super(context);
        density = getResources().getDisplayMetrics().density;
        scaledDensity = getResources().getDisplayMetrics().scaledDensity;
        padH = dp(14.4f);
        padV = dp(8.4f);
        cornerRadius = dp(21.6f);
        float textSize = 15f * scaledDensity;
        fillPaint.setColor(0xFF0E0E10);
        fillPaint.setStyle(Paint.Style.FILL);
        borderPaint.setColor(accentColor);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(Math.max(dp(0.5f), dp(1.2f)));
        borderPaint.setAntiAlias(true);
        textPaint.setColor(Color.WHITE);
        textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        textPaint.setTextSize(textSize);
        textPaint.setAntiAlias(true);
        accentPaint.setColor(accentColor);
        accentPaint.setStyle(Paint.Style.FILL);
        accentPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        accentPaint.setTextSize(textSize);
        accentPaint.setAntiAlias(true);
        arrowPaint.setColor(accentColor);
        arrowPaint.setStyle(Paint.Style.STROKE);
        arrowPaint.setStrokeWidth(dp(2.64f));
        arrowPaint.setStrokeCap(Paint.Cap.ROUND);
        arrowPaint.setStrokeJoin(Paint.Join.ROUND);
        arrowPaint.setAntiAlias(true);
        applyModeText();
    }

    private float dp(float value) {
        return value * density;
    }

    public void setMode(Mode newMode) {
        mode = newMode == null ? Mode.SWIPE_UP : newMode;
        applyModeText();
        requestLayout();
        invalidate();
    }

    private void applyModeText() {
        switch (mode) {
            case SWIPE_UP_FOLLOWING:
                prefix = "Swipe up to show ";
                accentWord = "followed channels";
                break;
            case SWIPE_UP_AGAIN_CHAT:
                prefix = "Swipe up again to show ";
                accentWord = "Chat";
                break;
            case SWIPE_UP_ROTATE:
                prefix = "Swipe up to rotate between ";
                accentWord = "Following/Chat";
                break;
            case SWIPE_DOWN_PIP:
                prefix = "Swipe down to ";
                accentWord = "go back";
                break;
            case DRAG_RESIZE:
                prefix = "Drag to ";
                accentWord = "resize";
                break;
            case SWIPE_RIGHT:
                prefix = "Swipe right to ";
                accentWord = "hide chat";
                break;
            case SWIPE_LEFT:
                prefix = "Swipe left to show ";
                accentWord = "Chat/Following";
                break;
            case SWIPE_UP:
            default:
                prefix = "Swipe up to show ";
                accentWord = "Chat";
                break;
        }
    }

    public void setAccentColor(int color) {
        if (accentColor == color) {
            return;
        }
        accentColor = color;
        borderPaint.setColor(color);
        accentPaint.setColor(color);
        arrowPaint.setColor(color);
        invalidate();
    }

    public void startHintAnimation() {
        stopHintAnimation();
        arrowPaint.setAlpha(255);
        pulseAnimator = ValueAnimator.ofFloat(0f, 1f);
        pulseAnimator.setDuration(620L);
        pulseAnimator.setRepeatCount(ValueAnimator.INFINITE);
        pulseAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        pulseAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                float phase = (Float) animation.getAnimatedValue();
                float fade = (float) Math.sin(Math.PI * phase);
                if (mode == Mode.SWIPE_RIGHT || mode == Mode.SWIPE_DOWN_PIP) {
                    arrowOffset = -dp(3.6f) + phase * dp(7.2f);
                } else if (mode == Mode.DRAG_RESIZE) {
                    arrowOffset = (float) Math.sin(2.0 * Math.PI * phase) * dp(3.6f);
                } else {
                    // Up-pointing and left-pointing arrows glide in their pointing direction.
                    arrowOffset = dp(3.6f) - phase * dp(7.2f);
                }
                int alpha = Math.round(255f * (0.08f + 0.92f * fade));
                arrowPaint.setAlpha(Math.max(0, Math.min(255, alpha)));
                invalidate();
            }
        });
        pulseAnimator.start();
    }

    public void stopHintAnimation() {
        if (pulseAnimator != null) {
            try {
                pulseAnimator.cancel();
            } catch (Exception ignored) {
            }
            pulseAnimator = null;
        }
        arrowOffset = 0f;
        arrowPaint.setAlpha(255);
    }

    @Override
    protected void onDetachedFromWindow() {
        stopHintAnimation();
        super.onDetachedFromWindow();
    }

    private boolean isUpMode() {
        return mode == Mode.SWIPE_UP || mode == Mode.SWIPE_UP_FOLLOWING
                || mode == Mode.SWIPE_UP_AGAIN_CHAT || mode == Mode.SWIPE_UP_ROTATE;
    }

    private float arrowWidth() {
        switch (mode) {
            case DRAG_RESIZE:
                return dp(33.6f);
            case SWIPE_RIGHT:
            case SWIPE_LEFT:
                return dp(24f);
            default:
                return dp(16.8f);
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        float textW = textPaint.measureText(prefix + accentWord);
        float gap = dp(12f);
        Paint.FontMetrics fm = textPaint.getFontMetrics();
        float textH = fm.descent - fm.ascent;
        int width = Math.round(padH * 2f + textW + gap + arrowWidth());
        int height = Math.round(padV * 2f + textH);
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float radius = Math.min(cornerRadius, h / 2f);
        float inset = dp(0.75f);
        bubble.set(inset, inset, w - inset, h - inset);
        canvas.drawRoundRect(bubble, radius, radius, fillPaint);
        canvas.drawRoundRect(bubble, radius, radius, borderPaint);

        float cy = h / 2f;
        Paint.FontMetrics fm = textPaint.getFontMetrics();
        float baseline = cy - (fm.ascent + fm.descent) / 2f;
        float startX = padH;
        canvas.drawText(prefix, startX, baseline, textPaint);
        float prefixW = textPaint.measureText(prefix);
        canvas.drawText(accentWord, startX + prefixW, baseline, accentPaint);

        float textW = textPaint.measureText(prefix + accentWord);
        float ax = startX + textW + dp(12f);
        float aw = arrowWidth();
        float head = dp(7.2f);
        float half = dp(8.4f);
        if (isUpMode()) {
            float midX = ax + aw / 2f;
            float top = cy - half + arrowOffset;
            float bottom = cy + half + arrowOffset;
            canvas.drawLine(midX, top, midX, bottom, arrowPaint);
            canvas.drawLine(midX, top, midX - head, top + head, arrowPaint);
            canvas.drawLine(midX, top, midX + head, top + head, arrowPaint);
        } else if (mode == Mode.SWIPE_DOWN_PIP) {
            float midX = ax + aw / 2f;
            float top = cy - half + arrowOffset;
            float bottom = cy + half + arrowOffset;
            canvas.drawLine(midX, top, midX, bottom, arrowPaint);
            canvas.drawLine(midX, bottom, midX - head, bottom - head, arrowPaint);
            canvas.drawLine(midX, bottom, midX + head, bottom - head, arrowPaint);
        } else if (mode == Mode.DRAG_RESIZE) {
            float left = ax + dp(3.6f) + arrowOffset;
            float right = ax + aw - dp(3.6f) + arrowOffset;
            canvas.drawLine(left, cy, right, cy, arrowPaint);
            canvas.drawLine(left, cy, left + head, cy - head, arrowPaint);
            canvas.drawLine(left, cy, left + head, cy + head, arrowPaint);
            canvas.drawLine(right, cy, right - head, cy - head, arrowPaint);
            canvas.drawLine(right, cy, right - head, cy + head, arrowPaint);
        } else {
            float left = ax + dp(2.4f) + arrowOffset;
            float right = ax + aw - dp(2.4f) + arrowOffset;
            canvas.drawLine(left, cy, right, cy, arrowPaint);
            if (mode == Mode.SWIPE_RIGHT) {
                canvas.drawLine(right, cy, right - head, cy - head, arrowPaint);
                canvas.drawLine(right, cy, right - head, cy + head, arrowPaint);
            } else {
                canvas.drawLine(left, cy, left + head, cy - head, arrowPaint);
                canvas.drawLine(left, cy, left + head, cy + head, arrowPaint);
            }
        }
    }
}
