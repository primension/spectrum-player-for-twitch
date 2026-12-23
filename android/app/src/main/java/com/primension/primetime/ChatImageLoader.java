package com.primension.primetime;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;

import com.caverock.androidsvg.SVG;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/** Small async image cache for Twitch / BTTV / FFZ badges and Twitch / 7TV / BTTV / FFZ emotes. */
final class ChatImageLoader {
    interface Listener {
        void onImageLoaded();
    }

    private final OkHttpClient http = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build();
    private final ExecutorService pool = Executors.newFixedThreadPool(3);
    private final Handler main = new Handler(Looper.getMainLooper());
    private final LruCache<String, Bitmap> cache;
    private final LruCache<String, GifDrawable> gifCache = new LruCache<String, GifDrawable>(96);
    private final Set<String> loading = Collections.synchronizedSet(new HashSet<String>());
    private Listener listener;
    private boolean notifyPending = false;
    private final Runnable dispatchLoaded = new Runnable() {
        @Override
        public void run() {
            notifyPending = false;
            Listener l = listener;
            if (l != null) {
                l.onImageLoaded();
            }
        }
    };

    ChatImageLoader() {
        int maxKb = (int) Math.min(24 * 1024, Runtime.getRuntime().maxMemory() / 1024 / 10);
        cache = new LruCache<String, Bitmap>(Math.max(4 * 1024, maxKb)) {
            @Override
            protected int sizeOf(String key, Bitmap value) {
                return Math.max(1, value.getByteCount() / 1024);
            }
        };
    }

    void setListener(Listener l) {
        listener = l;
    }

    Bitmap get(String url, int heightPx) {
        if (url == null || url.isEmpty()) {
            return null;
        }
        Bitmap b = cache.get(key(url, heightPx));
        return (b != null && !b.isRecycled()) ? b : null;
    }

    GifDrawable getGif(String url, int heightPx) {
        if (url == null || url.isEmpty()) {
            return null;
        }
        synchronized (gifCache) {
            return gifCache.get(key(url, heightPx));
        }
    }

    void load(String url, int heightPx) {
        if (url == null || url.isEmpty() || heightPx <= 0) {
            return;
        }
        final String k = key(url, heightPx);
        Bitmap cached = cache.get(k);
        if (cached != null && !cached.isRecycled()) {
            return;
        }
        if (getGif(url, heightPx) != null) {
            return;
        }
        if (!loading.add(k)) {
            return;
        }
        final String targetUrl = url;
        final int targetHeight = heightPx;
        try {
        pool.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
                } catch (Exception ignored) {
                }
                Bitmap decoded = null;
                boolean gifLoaded = false;
                try {
                    Request request = new Request.Builder()
                            .url(targetUrl)
                            .header("User-Agent", "SpectrumPlayerForTwitch-Android")
                            .build();
                    try (Response response = http.newCall(request).execute()) {
                        if (response.isSuccessful() && response.body() != null) {
                            byte[] data = response.body().bytes();
                            if (data.length > 0) {
                                boolean isGif = data.length > 5
                                        && data[0] == 'G' && data[1] == 'I' && data[2] == 'F';
                                if (isGif) {
                                    GifDrawable gd = GifDrawable.decode(data, targetHeight);
                                    if (gd != null) {
                                        synchronized (gifCache) {
                                            gifCache.put(k, gd);
                                        }
                                        gifLoaded = true;
                                    }
                                }
                                if (!gifLoaded) {
                                    decoded = BitmapFactory.decodeByteArray(data, 0, data.length);
                                    if (decoded == null) {
                                        decoded = decodeSvg(new ByteArrayInputStream(data));
                                    }
                                }
                            }
                        }
                    }
                } catch (Exception ignored) {
                }
                if (decoded != null) {
                    try {
                        int srcH = decoded.getHeight();
                        int srcW = decoded.getWidth();
                        if (srcH > 0 && srcW > 0 && srcH != targetHeight) {
                            int targetWidth = Math.max(1, Math.round(srcW * (targetHeight / (float) srcH)));
                            Bitmap scaled = Bitmap.createScaledBitmap(decoded, targetWidth, targetHeight, true);
                            if (scaled != decoded) {
                                decoded.recycle();
                            }
                            decoded = scaled;
                        }
                        Bitmap old = cache.put(k, decoded);
                        if (old != null && old != decoded && !old.isRecycled()) {
                            old.recycle();
                        }
                    } catch (Exception ignored) {
                    }
                }
                loading.remove(k);
                if (decoded != null || gifLoaded) {
                    // Coalesce bursts of decoded images into one UI refresh so loading many
                    // emotes does not flood the main thread and stutter the video.
                    main.post(new Runnable() {
                        @Override
                        public void run() {
                            if (notifyPending) {
                                return;
                            }
                            notifyPending = true;
                            main.postDelayed(dispatchLoaded, 90L);
                        }
                    });
                }
            }
        });
        } catch (RuntimeException e) {
            loading.remove(k);
        }
    }

    void trimMemory() {
        cache.evictAll();
        synchronized (gifCache) {
            gifCache.evictAll();
        }
    }

    void shutdown() {
        listener = null;
        main.removeCallbacks(dispatchLoaded);
        pool.shutdownNow();
    }

    private static Bitmap decodeSvg(InputStream in) {
        try {
            SVG svg = SVG.getFromInputStream(in);
            float w = svg.getDocumentWidth();
            float h = svg.getDocumentHeight();
            if (!(w > 0f)) {
                w = 24f;
            }
            if (!(h > 0f)) {
                h = 24f;
            }
            float scale = 72f / Math.max(w, h);
            int bw = Math.max(1, Math.round(w * scale));
            int bh = Math.max(1, Math.round(h * scale));
            Bitmap bitmap = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            canvas.scale(bw / w, bh / h);
            svg.renderToCanvas(canvas);
            return bitmap;
        } catch (Exception e) {
            return null;
        }
    }

    private static String key(String url, int heightPx) {
        return url + "@" + heightPx;
    }
}
