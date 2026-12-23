package com.primension.primetime;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

/**
 * Draws the black mask at the seam between the landscape video area and the overlay panel:
 * it cuts rounded corners out of the visible video box (right side) and provides black backing
 * behind the panel's rounded left corners.
 */
public class PanelSeamMaskView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path topRect = new Path();
    private final Path topCircle = new Path();
    private final Path topCut = new Path();
    private final Path bottomRect = new Path();
    private final Path bottomCircle = new Path();
    private final Path bottomCut = new Path();
    private float seamX = -1f;
    private float topY = 0f;
    private float bottomY = 0f;
    private float cornerRadius = 0f;
    private boolean seamEnabled = false;

    public PanelSeamMaskView(Context context) {
        super(context);
        init();
    }

    public PanelSeamMaskView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public PanelSeamMaskView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paint.setColor(Color.BLACK);
        paint.setStyle(Paint.Style.FILL);
        setWillNotDraw(false);
        setClickable(false);
        setFocusable(false);
    }

    public void setGeometry(float seamX, float topY, float bottomY, float cornerRadius) {
        this.seamX = seamX;
        this.topY = topY;
        this.bottomY = bottomY;
        this.cornerRadius = cornerRadius;
        this.seamEnabled = true;
        invalidate();
    }

    public void clearGeometry() {
        this.seamEnabled = false;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!seamEnabled || cornerRadius <= 0f || bottomY <= topY || seamX < 0f) {
            return;
        }
        float r = Math.min(cornerRadius, (bottomY - topY) * 0.5f);
        if (r <= 0f) {
            return;
        }

        // Video box right corners: corner rectangle minus the quarter circle that stays visible.
        topRect.reset();
        topRect.addRect(seamX - r, topY, seamX, topY + r, Path.Direction.CW);
        topCircle.reset();
        topCircle.addCircle(seamX - r, topY + r, r, Path.Direction.CW);
        topCut.reset();
        topCut.op(topRect, topCircle, Path.Op.DIFFERENCE);
        canvas.drawPath(topCut, paint);

        bottomRect.reset();
        bottomRect.addRect(seamX - r, bottomY - r, seamX, bottomY, Path.Direction.CW);
        bottomCircle.reset();
        bottomCircle.addCircle(seamX - r, bottomY - r, r, Path.Direction.CW);
        bottomCut.reset();
        bottomCut.op(bottomRect, bottomCircle, Path.Op.DIFFERENCE);
        canvas.drawPath(bottomCut, paint);

        // Panel left corners: black backing visible through the rounded-away corner areas.
        canvas.drawRect(seamX, topY, seamX + r, topY + r, paint);
        canvas.drawRect(seamX, bottomY - r, seamX + r, bottomY, paint);
    }
}
