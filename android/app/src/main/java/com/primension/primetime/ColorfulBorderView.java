package com.primension.primetime;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;

/**
 * Wrap-content FrameLayout that draws a dark rounded bubble with a rotating multicolour border
 * around its children while speech recognition is active.
 */
public class ColorfulBorderView extends FrameLayout {
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix gradientMatrix = new Matrix();
    private SweepGradient gradient;
    private ValueAnimator animator;
    private float angle = 0f;
    private float radius;
    private float strokeWidth;
    private boolean animating = false;
    private boolean borderOnly = false;
    private int accentColor = 0xFF9146FF;

    public ColorfulBorderView(Context context) {
        super(context);
        setWillNotDraw(false);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        fillPaint.setStyle(Paint.Style.FILL);
        strokeWidth = UiKit.dp(context, 2.4f);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(strokeWidth);
        borderPaint.setStrokeJoin(Paint.Join.ROUND);
        borderPaint.setStrokeCap(Paint.Cap.ROUND);
        applyAccentColor();
        radius = UiKit.dp(context, 30f);
    }

    public void setAccentColor(int color) {
        accentColor = color;
        applyAccentColor();
        if (getWidth() > 0 && getHeight() > 0) {
            rebuildGradient(getWidth(), getHeight());
        }
        invalidate();
    }

    private void applyAccentColor() {
        int glow = android.graphics.Color.argb(0xAA,
                android.graphics.Color.red(accentColor),
                android.graphics.Color.green(accentColor),
                android.graphics.Color.blue(accentColor));
        borderPaint.setShadowLayer(UiKit.dp(getContext(), 9f), 0f, 0f, glow);
    }

    private void rebuildGradient(int w, int h) {
        // Light-to-accent rotating border derived from the current accent colour.
        int light = UiKit.lightenColor(accentColor, 0.72f);
        int midLight = UiKit.lightenColor(accentColor, 0.45f);
        int medium = UiKit.lightenColor(accentColor, 0.22f);
        int[] colors = new int[] { light, midLight, medium, accentColor, medium, light };
        float[] positions = new float[] { 0f, 0.18f, 0.40f, 0.62f, 0.82f, 1f };
        gradient = new SweepGradient(w / 2f, h / 2f, colors, positions);
        borderPaint.setShader(gradient);
        applyRotation();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w <= 0 || h <= 0) {
            return;
        }
        rebuildGradient(w, h);
        // Same frosted gradient colors as the landing navigation bar.
        fillPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                new int[] { 0xA62C2C34, 0x8C18181D }, null, Shader.TileMode.CLAMP));
        applyRotation();
    }

    private void applyRotation() {
        if (gradient == null) {
            return;
        }
        gradientMatrix.setRotate(angle, getWidth() / 2f, getHeight() / 2f);
        gradient.setLocalMatrix(gradientMatrix);
        invalidate();
    }

    /** When true, the background drawable provides the fill and this view only draws the border. */
    public void setBorderOnly(boolean value) {
        borderOnly = value;
        invalidate();
    }

    public void setAnimating(boolean value) {
        if (animating == value) {
            return;
        }
        animating = value;
        if (value) {
            if (animator == null) {
                animator = ValueAnimator.ofFloat(0f, 360f);
                animator.setDuration(1700L);
                animator.setRepeatCount(ValueAnimator.INFINITE);
                animator.setInterpolator(new LinearInterpolator());
                animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                    @Override
                    public void onAnimationUpdate(ValueAnimator animation) {
                        angle = (Float) animation.getAnimatedValue();
                        applyRotation();
                    }
                });
            }
            animator.start();
        } else {
            if (animator != null) {
                animator.cancel();
            }
            angle = 0f;
            applyRotation();
        }
    }

    private void drawBubble(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        float r = Math.min(radius, Math.min(w, h) / 2f);
        if (!borderOnly) {
            canvas.drawRoundRect(0f, 0f, w, h, r, r, fillPaint);
        }
        float inset = strokeWidth / 2f;
        float innerR = Math.max(0f, r - inset);
        canvas.drawRoundRect(inset, inset, w - inset, h - inset, innerR, innerR, borderPaint);
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        drawBubble(canvas);
        super.dispatchDraw(canvas);
    }
}
