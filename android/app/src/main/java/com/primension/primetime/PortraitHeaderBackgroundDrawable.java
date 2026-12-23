package com.primension.primetime;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/**
 * Top header counterpart to the portrait footer: solid #0D0D0F fill with rounded bottom
 * corners and a 1dp Twitch-purple outline drawn only on the lower half of the header.
 */
public class PortraitHeaderBackgroundDrawable extends Drawable {
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float radius;
    private final Path fillPath = new Path();
    private final Path borderPath = new Path();
    private int accentColor = 0xFF9147FF;

    public PortraitHeaderBackgroundDrawable(Context context) {
        this(context, 0xFF9147FF);
    }

    public PortraitHeaderBackgroundDrawable(Context context, int accentColor) {
        radius = UiKit.dp(context, 18f);
        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setColor(0xFF0D0D0F);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(Math.max(1f, UiKit.dp(context, 1f)));
        this.accentColor = accentColor;
        borderPaint.setColor(accentColor);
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
        float r = Math.min(radius, Math.min(w, h) / 2f);
        fillPath.reset();
        fillPath.addRect(new RectF(b.left, b.top, b.right, b.bottom), Path.Direction.CW);
        canvas.drawPath(fillPath, fillPaint);

        // Outline on the lower half only, with rounded bottom corners.
        canvas.save();
        canvas.clipRect(b.left, b.top + h / 2f, b.right, b.bottom);
        float inset = borderPaint.getStrokeWidth() / 2f;
        float ir = Math.max(0f, r - inset);
        float[] borderRadii = new float[] { 0f, 0f, 0f, 0f, ir, ir, ir, ir };
        borderPath.reset();
        borderPath.addRoundRect(new RectF(b.left + inset, b.top + inset,
                b.right - inset, b.bottom - inset), borderRadii, Path.Direction.CW);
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
