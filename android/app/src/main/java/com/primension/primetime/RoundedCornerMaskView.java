package com.primension.primetime;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

/**
 * Masks the top corners of the portrait video with the current portrait header color and draws
 * a purple border that fades out on the open lower ends of the side lines. The corner radius
 * scales with the border opacity, so the video corners become square at 0%.
 */
public class RoundedCornerMaskView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path maskPath = new Path();
    private final Path borderPath = new Path();
    private final RectF borderRect = new RectF();
    private final float[] radii = new float[8];
    private final float[] borderRadii = new float[8];
    private final float baseRadius;
    private final float strokeWidth;
    private float borderOpacity = 1f;
    private int accentColor = 0xFF9147FF;
    private int lastGradientColor = 0;
    private int lastGradientAlpha = -1;
    private float lastGradientTop = -1f;
    private float lastGradientEnd = -1f;

    public RoundedCornerMaskView(Context context) {
        super(context);
        baseRadius = UiKit.dp(context, 18f);
        strokeWidth = Math.max(1f, UiKit.dp(context, 1f));
        paint.setColor(0xFF000000);
        paint.setStyle(Paint.Style.FILL);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(strokeWidth);
        borderPaint.setColor(accentColor);
        setLayerType(View.LAYER_TYPE_HARDWARE, null);
    }

    public void setTheme(int maskColor, float borderOpacity) {
        setTheme(maskColor, borderOpacity, accentColor);
    }

    public void setTheme(int maskColor, float borderOpacity, int accentColor) {
        this.borderOpacity = Math.max(0f, Math.min(1f, borderOpacity));
        this.accentColor = accentColor;
        paint.setColor(maskColor);
        borderPaint.setColor(accentColor);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0 || borderOpacity <= 0.001f) {
            // At 0% the video top corners are square: no mask and no border.
            return;
        }
        float radius = baseRadius * borderOpacity;
        // Mask only the top corners with the current header/background color.
        maskPath.reset();
        maskPath.setFillType(Path.FillType.EVEN_ODD);
        maskPath.addRect(0f, 0f, w, h, Path.Direction.CW);
        radii[0] = radius; radii[1] = radius; radii[2] = radius; radii[3] = radius;
        radii[4] = 0f; radii[5] = 0f; radii[6] = 0f; radii[7] = 0f;
        maskPath.addRoundRect(0f, 0f, w, h, radii, Path.Direction.CW);
        canvas.drawPath(maskPath, paint);

        // Purple border around the rounded top edge, fading out down the side lines.
        int borderAlpha = Math.round(255f * borderOpacity);
        float fadeStart = radius * 0.35f;
        float fadeEnd = Math.min(h * 0.5f, radius * 2.2f);
        if (accentColor != lastGradientColor || borderAlpha != lastGradientAlpha
                || fadeStart != lastGradientTop || fadeEnd != lastGradientEnd) {
            int cr = Color.red(accentColor);
            int cg = Color.green(accentColor);
            int cb = Color.blue(accentColor);
            borderPaint.setShader(new LinearGradient(0f, fadeStart, 0f, fadeEnd,
                    new int[] { Color.argb(borderAlpha, cr, cg, cb), Color.argb(0, cr, cg, cb) },
                    new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
            lastGradientColor = accentColor;
            lastGradientAlpha = borderAlpha;
            lastGradientTop = fadeStart;
            lastGradientEnd = fadeEnd;
        }
        float inset = strokeWidth;
        float ir = Math.max(0f, radius - inset);
        borderRadii[0] = ir; borderRadii[1] = ir; borderRadii[2] = ir; borderRadii[3] = ir;
        borderRadii[4] = 0f; borderRadii[5] = 0f; borderRadii[6] = 0f; borderRadii[7] = 0f;
        borderRect.set(inset, inset, w - inset, h - inset);
        borderPath.reset();
        borderPath.addRoundRect(borderRect, borderRadii, Path.Direction.CW);
        canvas.save();
        canvas.clipRect(0f, 0f, w, fadeEnd);
        canvas.drawPath(borderPath, borderPaint);
        canvas.restore();
    }
}
