package com.primension.primetime;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

/**
 * Rounded-top footer background with an accent outline along the upper half. The top corner
 * radius is always the full 18dp (never tied to the opacity slider). The outline uses the same
 * fade-to-dark style as the other accents: full accent colour on the rounded top edge, fading
 * out down the open vertical ends. Border opacity can still be configured (portrait/landing
 * footers use 1.0; landscape footers follow the opacity slider).
 */
public class PortraitFooterBackgroundDrawable extends Drawable {
    private static final int FILL_COLOR = 0xFF0E0E10;
    private static final int BORDER_COLOR = 0xFF9147FF;

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float baseRadius;
    private final Path fillPath = new Path();
    private final Path borderPath = new Path();
    private final RectF rect = new RectF();
    private final float[] fillRadii = new float[8];
    private final float[] borderRadii = new float[8];
    private int accentColor = BORDER_COLOR;
    private float borderOpacity = 1f;
    private boolean roundBottomCorners = false;

    public PortraitFooterBackgroundDrawable(Context context) {
        this(context, BORDER_COLOR, 1f);
    }

    public PortraitFooterBackgroundDrawable(Context context, int accentColor) {
        this(context, accentColor, 1f);
    }

    public PortraitFooterBackgroundDrawable(Context context, int accentColor, float borderOpacity) {
        baseRadius = UiKit.dp(context, 18f);
        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setColor(FILL_COLOR);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(Math.max(1f, UiKit.dp(context, 1f)));
        setTheme(accentColor, borderOpacity, 1f);
    }

    public PortraitFooterBackgroundDrawable(Context context, int accentColor,
                                            float borderOpacity, float cornerScale) {
        this(context, accentColor, borderOpacity);
    }

    public void setAccentColor(int accentColor) {
        setTheme(accentColor, borderOpacity, 1f);
    }

    public void setRoundBottomCorners(boolean value) {
        if (roundBottomCorners != value) {
            roundBottomCorners = value;
            invalidateSelf();
        }
    }

    public void setTheme(int accentColor, float borderOpacity, float cornerScale) {
        this.accentColor = accentColor;
        this.borderOpacity = Math.max(0f, Math.min(1f, borderOpacity));
        borderPaint.setColor(Color.argb(Math.round(255f * this.borderOpacity),
                Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor)));
        invalidateSelf();
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        float w = b.width();
        float h = b.height();
        if (w <= 0f || h <= 0f) {
            return;
        }
        // Footer top corners always keep the full rounded radius. Floating footers also round
        // both bottom corners.
        float r = Math.min(baseRadius, Math.min(w, h) / 2f);
        float bottomR = roundBottomCorners ? r : 0f;
        fillRadii[0] = r; fillRadii[1] = r; fillRadii[2] = r; fillRadii[3] = r;
        fillRadii[4] = bottomR; fillRadii[5] = bottomR; fillRadii[6] = bottomR; fillRadii[7] = bottomR;
        fillPath.reset();
        rect.set(b.left, b.top, b.right, b.bottom);
        fillPath.addRoundRect(rect, fillRadii, Path.Direction.CW);
        canvas.drawPath(fillPath, fillPaint);

        if (borderOpacity <= 0.001f) {
            return;
        }
        // Outline only on the upper half; same fade-to-dark/open-end style as the other borders.
        int borderAlpha = Math.round(255f * borderOpacity);
        int cr = Color.red(accentColor);
        int cg = Color.green(accentColor);
        int cb = Color.blue(accentColor);
        float fadeStart = b.top + r * 0.35f;
        float fadeEnd = b.top + h * 0.5f;
        borderPaint.setShader(new LinearGradient(0f, fadeStart, 0f, fadeEnd,
                new int[] { Color.argb(borderAlpha, cr, cg, cb), Color.argb(0, cr, cg, cb) },
                new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
        canvas.save();
        canvas.clipRect(b.left, b.top, b.right, b.top + h / 2f);
        float inset = borderPaint.getStrokeWidth() / 2f;
        float ir = Math.max(0f, r - inset);
        borderRadii[0] = ir; borderRadii[1] = ir; borderRadii[2] = ir; borderRadii[3] = ir;
        borderRadii[4] = roundBottomCorners ? ir : 0f;
        borderRadii[5] = roundBottomCorners ? ir : 0f;
        borderRadii[6] = roundBottomCorners ? ir : 0f;
        borderRadii[7] = roundBottomCorners ? ir : 0f;
        borderPath.reset();
        rect.set(b.left + inset, b.top + inset, b.right - inset, b.bottom - inset);
        borderPath.addRoundRect(rect, borderRadii, Path.Direction.CW);
        canvas.drawPath(borderPath, borderPaint);
        canvas.restore();
    }

    @Override
    public void setAlpha(int alpha) {
        fillPaint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        fillPaint.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
