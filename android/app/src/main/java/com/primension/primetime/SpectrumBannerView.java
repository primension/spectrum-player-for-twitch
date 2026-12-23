package com.primension.primetime;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

/** Animated purple-gradient banner with the Spectrum Player - for Twitch.tv text. */
public class SpectrumBannerView extends View {
    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint subtitlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix shaderMatrix = new Matrix();
    private final Path bannerPath = new Path();
    private final float[] radii = new float[8];
    private LinearGradient gradient;
    private ValueAnimator animator;
    private float phase = 0f;
    private final float cornerRadius;
    private boolean roundedTop = false;
    private boolean squareCorners = false;
    private boolean showText = true;
    private int accentColor = 0xFF9147FF;

    public SpectrumBannerView(Context context) {
        super(context);
        cornerRadius = UiKit.dp(context, 20f);
        bgPaint.setStyle(Paint.Style.FILL);
        titlePaint.setColor(0xFFFFFFFF);
        titlePaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        subtitlePaint.setColor(0xE6FFFFFF);
        subtitlePaint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        setLayerType(View.LAYER_TYPE_HARDWARE, null);
    }

    public void setAccentColor(int color) {
        accentColor = color;
        rebuildGradient();
        invalidate();
    }

    private static int mixColor(int from, int to, float amount) {
        float t = Math.max(0f, Math.min(1f, amount));
        int r = Math.round(android.graphics.Color.red(from)
                + (android.graphics.Color.red(to) - android.graphics.Color.red(from)) * t);
        int g = Math.round(android.graphics.Color.green(from)
                + (android.graphics.Color.green(to) - android.graphics.Color.green(from)) * t);
        int b = Math.round(android.graphics.Color.blue(from)
                + (android.graphics.Color.blue(to) - android.graphics.Color.blue(from)) * t);
        return android.graphics.Color.rgb(r, g, b);
    }

    private void rebuildGradient() {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        int light = UiKit.lightenColor(accentColor, 0.56f);
        int mid = UiKit.lightenColor(accentColor, 0.28f);
        int dark = mixColor(accentColor, 0xFF000000, 0.28f);
        int darker = mixColor(accentColor, 0xFF000000, 0.48f);
        int[] colors = new int[] { light, mid, dark, darker, mid, light };
        float[] positions = new float[] { 0f, 0.16f, 0.34f, 0.54f, 0.76f, 1f };
        gradient = new LinearGradient(0f, 0f, w, h, colors, positions, Shader.TileMode.CLAMP);
        bgPaint.setShader(gradient);
        applyPhase();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w <= 0 || h <= 0) {
            return;
        }
        rebuildGradient();
        float density = getResources().getDisplayMetrics().scaledDensity;
        titlePaint.setTextSize(30f * density);
        subtitlePaint.setTextSize(12.5f * density);
    }

    private void applyPhase() {
        if (gradient == null) {
            return;
        }
        float w = Math.max(1f, getWidth());
        float shift = (phase - 0.5f) * w * 0.55f;
        shaderMatrix.setTranslate(shift, 0f);
        gradient.setLocalMatrix(shaderMatrix);
        invalidate();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (animator == null) {
            animator = ValueAnimator.ofFloat(0f, 1f);
            animator.setDuration(5200L);
            animator.setRepeatMode(ValueAnimator.REVERSE);
            animator.setRepeatCount(ValueAnimator.INFINITE);
            animator.setInterpolator(new AccelerateDecelerateInterpolator());
            animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    phase = (Float) animation.getAnimatedValue();
                    applyPhase();
                }
            });
            animator.start();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
    }

    public void setRoundedTop(boolean value) {
        roundedTop = value;
        invalidate();
    }

    public void setSquareCorners(boolean value) {
        squareCorners = value;
        invalidate();
    }

    public void setShowText(boolean value) {
        showText = value;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        bannerPath.reset();
        if (squareCorners) {
            radii[0] = 0f; radii[1] = 0f; radii[2] = 0f; radii[3] = 0f;
            radii[4] = 0f; radii[5] = 0f; radii[6] = 0f; radii[7] = 0f;
        } else if (roundedTop) {
            radii[0] = cornerRadius; radii[1] = cornerRadius;
            radii[2] = cornerRadius; radii[3] = cornerRadius;
            radii[4] = 0f; radii[5] = 0f; radii[6] = 0f; radii[7] = 0f;
        } else {
            radii[0] = 0f; radii[1] = 0f; radii[2] = 0f; radii[3] = 0f;
            radii[4] = cornerRadius; radii[5] = cornerRadius;
            radii[6] = cornerRadius; radii[7] = cornerRadius;
        }
        bannerPath.addRoundRect(0f, 0f, w, h, radii, Path.Direction.CW);
        canvas.drawPath(bannerPath, bgPaint);

        if (showText) {
            float density = getResources().getDisplayMetrics().density;
            float textX = 16f * density;
            float cy = h / 2f;
            float titleY = cy - 2f * density;
            canvas.drawText("Spectrum Player", textX, titleY, titlePaint);
            canvas.drawText("- for Twitch.tv", textX, titleY + 20f * density, subtitlePaint);
        }
    }
}
