package com.primension.primetime;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Movie;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;

/** Draws an animated GIF by rendering the current frame of a decoded Movie into a bitmap. */
public class GifDrawable extends Drawable {
    private final Movie movie;
    private final int intrinsicWidth;
    private final int intrinsicHeight;
    private final int durationMs;
    private final long startMs;
    private final Bitmap frame;
    private final Canvas frameCanvas;
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);

    private GifDrawable(Movie movie, int targetHeight) {
        this.movie = movie;
        int mw = Math.max(1, movie.width());
        int mh = Math.max(1, movie.height());
        intrinsicHeight = Math.max(1, targetHeight);
        intrinsicWidth = Math.max(1, Math.round(mw * (intrinsicHeight / (float) mh)));
        durationMs = movie.duration() > 0 ? movie.duration() : 1000;
        frame = Bitmap.createBitmap(intrinsicWidth, intrinsicHeight, Bitmap.Config.ARGB_8888);
        frameCanvas = new Canvas(frame);
        startMs = SystemClock.uptimeMillis();
        setBounds(0, 0, intrinsicWidth, intrinsicHeight);
    }

    public static GifDrawable decode(byte[] data, int targetHeight) {
        if (data == null || data.length == 0 || targetHeight <= 0) {
            return null;
        }
        try {
            Movie movie = Movie.decodeByteArray(data, 0, data.length);
            if (movie == null || movie.width() <= 0 || movie.height() <= 0) {
                return null;
            }
            return new GifDrawable(movie, targetHeight);
        } catch (Exception ignored) {
            return null;
        }
    }

    @Override
    public int getIntrinsicWidth() {
        return intrinsicWidth;
    }

    @Override
    public int getIntrinsicHeight() {
        return intrinsicHeight;
    }

    @Override
    public void draw(Canvas canvas) {
        try {
            Rect bounds = getBounds();
            int drawW = bounds.width() > 0 ? bounds.width() : intrinsicWidth;
            int drawH = bounds.height() > 0 ? bounds.height() : intrinsicHeight;
            int time = (int) ((SystemClock.uptimeMillis() - startMs) % durationMs);
            frameCanvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR);
            frameCanvas.save();
            frameCanvas.scale(intrinsicWidth / (float) movie.width(),
                    intrinsicHeight / (float) movie.height());
            movie.setTime(time);
            movie.draw(frameCanvas, 0, 0);
            frameCanvas.restore();
            canvas.save();
            canvas.translate(bounds.left, bounds.top);
            if (drawW == frame.getWidth() && drawH == frame.getHeight()) {
                canvas.drawBitmap(frame, 0f, 0f, paint);
            } else {
                canvas.drawBitmap(frame, null, new Rect(0, 0, drawW, drawH), paint);
            }
            canvas.restore();
        } catch (Exception ignored) {
        }
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        paint.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
