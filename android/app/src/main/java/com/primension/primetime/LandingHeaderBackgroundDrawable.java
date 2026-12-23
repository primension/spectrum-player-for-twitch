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
 * Landing header background styled like the landing footer but mirrored: solid #0E0E10 fill,
 * square top corners, rounded bottom corners and an accent border on the lower half that fades
 * upward and follows the app accent color slider.
 */
public class LandingHeaderBackgroundDrawable extends Drawable {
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

    public LandingHeaderBackgroundDrawable(Context context, int accentColor) {
        baseRadius = UiKit.dp(context, 18f);
        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setColor(FILL_COLOR);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(Math.max(1f, UiKit.dp(context, 1f)));
        setAccentColor(accentColor);
    }

    public void setAccentColor(int accentColor) {
        this.accentColor = accentColor;
        borderPaint.setColor(accentColor);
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
        float r = Math.min(baseRadius, Math.min(w, h) / 2f);
        // Square top corners; rounded bottom corners only.
        fillRadii[0] = 0f; fillRadii[1] = 0f; fillRadii[2] = 0f; fillRadii[3] = 0f;
        fillRadii[4] = r; fillRadii[5] = r; fillRadii[6] = r; fillRadii[7] = r;
        fillPath.reset();
        rect.set(b.left, b.top, b.right, b.bottom);
        fillPath.addRoundRect(rect, fillRadii, Path.Direction.CW);
        canvas.drawPath(fillPath, fillPaint);

        int cr = Color.red(accentColor);
        int cg = Color.green(accentColor);
        int cb = Color.blue(accentColor);
        float fadeStart = b.top + h * 0.5f;
        float fadeEnd = b.bottom - r * 0.35f;
        borderPaint.setShader(new LinearGradient(0f, fadeStart, 0f, fadeEnd,
                new int[] { Color.argb(0, cr, cg, cb), Color.argb(255, cr, cg, cb) },
                new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
        canvas.save();
        canvas.clipRect(b.left, b.top + h / 2f, b.right, b.bottom);
        float inset = borderPaint.getStrokeWidth() / 2f;
        float ir = Math.max(0f, r - inset);
        borderRadii[0] = 0f; borderRadii[1] = 0f; borderRadii[2] = 0f; borderRadii[3] = 0f;
        borderRadii[4] = ir; borderRadii[5] = ir; borderRadii[6] = ir; borderRadii[7] = ir;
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
