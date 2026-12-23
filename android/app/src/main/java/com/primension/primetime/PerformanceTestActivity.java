package com.primension.primetime;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.PixelCopy;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * In-app TestUFO 60 FPS video performance test. Uses the same Android WebView rendering engine
 * as the Twitch player, with an optional lightweight blurred background behind the 16:9 test
 * viewport plus controls for blur engine, blur strength, capture rate and background zoom.
 */
public class PerformanceTestActivity extends Activity {
    // TestUFO "Video Game Motion" single 60 FPS animation (no refresh-rate split comparison).
    private static final String TEST_URL =
            "https://testufo.com/framerates-versus#framerate=60&compare=off&photo=dota2-bg.jpg";

    private static final String PREF_RADIUS = "perf_test_blur_radius";
    private static final String PREF_FPS = "perf_test_capture_fps";
    private static final String PREF_ZOOM = "perf_test_zoom";

    private WebView testWebView;
    private ImageView blurBackdrop;
    private FrameLayout stage;
    private Switch blurSwitch;
    private TextView applyButton;
    private android.graphics.drawable.Drawable applyNormalBg;
    private android.graphics.drawable.Drawable applyAppliedBg;
    private boolean applyApplied = false;
    private TextView blurValueLabel;
    private TextView rateValueLabel;
    private TextView zoomValueLabel;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Paint scalePaint = new Paint(Paint.FILTER_BITMAP_FLAG);

    private Bitmap captureBitmap;
    private Bitmap lowBitmap;
    private boolean blurEnabled = true;
    private boolean captureInFlight = false;

    private int blurRadiusDp = 20;
    private int captureFps = 60;
    private int zoomPercent = 200;

    private final Runnable captureRunnable = new Runnable() {
        @Override
        public void run() {
            if (!blurEnabled || testWebView == null || captureInFlight) {
                return;
            }
            int w = testWebView.getWidth();
            int h = testWebView.getHeight();
            if (w <= 0 || h <= 0) {
                handler.postDelayed(this, 160L);
                return;
            }
            float density = Math.max(0.1f, getResources().getDisplayMetrics().density);
            int maxCropW = Math.max(96, Math.min(w, Math.round(200f * density)));
            float zoom = Math.max(1f, zoomPercent / 100f);
            int cropW = Math.max(80, Math.min(maxCropW, Math.round(maxCropW / zoom)));
            int cropH = Math.max(1, Math.min(h, Math.round(cropW * h / (float) w)));
            if (cropW > w) {
                cropW = w;
                cropH = Math.max(1, Math.min(h, Math.round(cropW * h / (float) w)));
            }
            if (captureBitmap == null || captureBitmap.getWidth() != cropW
                    || captureBitmap.getHeight() != cropH) {
                recycleCaptureBitmap();
                try {
                    captureBitmap = Bitmap.createBitmap(cropW, cropH, Bitmap.Config.ARGB_8888);
                } catch (Exception e) {
                    captureBitmap = null;
                    handler.postDelayed(this, 260L);
                    return;
                }
            }
            captureInFlight = true;
            final int targetW = cropW;
            final int targetH = cropH;
            try {
                int[] loc = new int[2];
                testWebView.getLocationInWindow(loc);
                int left = loc[0] + Math.max(0, (w - targetW) / 2);
                int top = loc[1] + Math.max(0, (h - targetH) / 2);
                Rect srcRect = new Rect(left, top, left + targetW, top + targetH);
                PixelCopy.request(getWindow(), srcRect, captureBitmap,
                        new PixelCopy.OnPixelCopyFinishedListener() {
                            @Override
                            public void onPixelCopyFinished(int copyResult) {
                                captureInFlight = false;
                                if (copyResult == PixelCopy.SUCCESS && blurEnabled) {
                                    drawBlurredBackdrop(captureBitmap);
                                }
                                if (blurEnabled && !isFinishing() && !isDestroyed()) {
                                    int fps = Math.max(2, Math.min(60, captureFps));
                                    handler.postDelayed(captureRunnable, Math.max(16L, 1000L / fps));
                                }
                            }
                        }, handler);
            } catch (Exception e) {
                captureInFlight = false;
                handler.postDelayed(this, 220L);
            }
        }
    };

    private void recycleCaptureBitmap() {
        if (captureBitmap != null) {
            try {
                captureBitmap.recycle();
            } catch (Exception ignored) {
            }
            captureBitmap = null;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences prefs = getSharedPreferences("ptp", MODE_PRIVATE);
        MainActivity.migrateBlurDefaults(prefs);
        blurRadiusDp = Math.max(0, Math.min(36, prefs.getInt(PREF_RADIUS, 20)));
        captureFps = Math.max(2, Math.min(60, prefs.getInt(PREF_FPS, 60)));
        zoomPercent = Math.max(100, Math.min(200, prefs.getInt(PREF_ZOOM, 200)));
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                | WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(buildContent());
        hideSystemBars();
        testWebView.loadUrl(TEST_URL);
    }

    private int accentColor() {
        int hue = getSharedPreferences("ptp", MODE_PRIVATE)
                .getInt("accent_hue", PaletteColorSliderView.DEFAULT_HUE_TENTHS);
        return UiKit.paletteColorForHue(hue / 10f);
    }

    private View buildContent() {
        final int accent = accentColor();
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setBackgroundColor(0xFF0E0E10);
        topBar.setPadding(UiKit.dpi(this, 8), UiKit.dpi(this, 6), UiKit.dpi(this, 10), UiKit.dpi(this, 4));

        TextView close = new TextView(this);
        close.setText("Close");
        close.setTextColor(Color.WHITE);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        close.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.BOLD));
        close.setPadding(UiKit.dpi(this, 12), UiKit.dpi(this, 8), UiKit.dpi(this, 12), UiKit.dpi(this, 8));
        close.setClickable(true);
        close.setFocusable(true);
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        topBar.addView(close, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView title = new TextView(this);
        title.setText("TestUFO 60 FPS video test");
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        title.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.BOLD));
        title.setGravity(Gravity.CENTER);
        title.setSingleLine(true);
        topBar.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView blurLabel = new TextView(this);
        blurLabel.setText("Blurred background");
        blurLabel.setTextColor(0xFFE8E8EE);
        blurLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        topBar.addView(blurLabel, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        blurSwitch = new Switch(this);
        blurSwitch.setChecked(true);
        int[][] states = new int[][] {
                new int[] { android.R.attr.state_checked },
                new int[] { -android.R.attr.state_checked }
        };
        blurSwitch.setThumbTintList(new ColorStateList(states, new int[] { accent, 0xFF8A8A99 }));
        blurSwitch.setTrackTintList(new ColorStateList(states, new int[] { accent, 0xFF2A2A35 }));
        blurSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setBlurEnabled(isChecked);
            }
        });
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        swLp.leftMargin = UiKit.dpi(this, 8);
        topBar.addView(blurSwitch, swLp);
        root.addView(topBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        controls.setBackgroundColor(0xFF0E0E10);
        controls.setPadding(UiKit.dpi(this, 10), 0, UiKit.dpi(this, 10), UiKit.dpi(this, 4));

        applyButton = new TextView(this);
        applyButton.setText("Apply to stream");
        applyButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        applyButton.setTypeface(android.graphics.Typeface.create("sans-serif-medium",
                android.graphics.Typeface.BOLD));
        applyButton.setTextColor(Color.WHITE);
        applyButton.setGravity(Gravity.CENTER);
        applyButton.setSingleLine(true);
        applyButton.setPadding(UiKit.dpi(this, 12), UiKit.dpi(this, 7),
                UiKit.dpi(this, 12), UiKit.dpi(this, 7));
        applyNormalBg = UiKit.roundBg(accent, 9f, 0, 0, this);
        applyAppliedBg = UiKit.roundBg(0xFF2E9E5B, 9f, 0, 0, this);
        applyButton.setBackground(applyNormalBg);
        applyButton.setClickable(true);
        applyButton.setFocusable(true);
        applyButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getSharedPreferences("ptp", MODE_PRIVATE).edit()
                        .putInt("stream_blur_radius", blurRadiusDp)
                        .putInt("stream_blur_fps", captureFps)
                        .putInt("stream_blur_zoom", zoomPercent)
                        .remove("stream_blur_engine")
                        .apply();
                applyApplied = true;
                applyButton.setText("Applied \u2713");
                applyButton.setBackground(applyAppliedBg);
                Toast.makeText(PerformanceTestActivity.this,
                        "Applied to stream: Blur " + blurRadiusDp + ", " + captureFps
                                + " fps, " + String.format(Locale.US, "%.2fx", zoomPercent / 100f),
                        Toast.LENGTH_LONG).show();
            }
        });
        controls.addView(applyButton, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Blur strength control.
        LinearLayout blurBox = makeControlColumn();
        blurValueLabel = addControlLabel(blurBox, "");
        SeekBar blurSeek = addControlSeek(blurBox, 36, blurRadiusDp, accent);
        updateBlurLabel();
        blurSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                blurRadiusDp = Math.max(0, Math.min(36, progress));
                updateBlurLabel();
                applyBlurSettings();
                markApplyDirty();
                getSharedPreferences("ptp", MODE_PRIVATE).edit()
                        .putInt(PREF_RADIUS, blurRadiusDp).apply();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        controls.addView(blurBox);

        // Capture rate control (2-60 fps).
        LinearLayout rateBox = makeControlColumn();
        rateValueLabel = addControlLabel(rateBox, "");
        SeekBar rateSeek = addControlSeek(rateBox, 58, captureFps - 2, accent);
        updateRateLabel();
        rateSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                captureFps = Math.max(2, Math.min(60, progress + 2));
                updateRateLabel();
                markApplyDirty();
                getSharedPreferences("ptp", MODE_PRIVATE).edit()
                        .putInt(PREF_FPS, captureFps).apply();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        controls.addView(rateBox);

        // Background zoom control (1.00x-2.00x).
        LinearLayout zoomBox = makeControlColumn();
        zoomValueLabel = addControlLabel(zoomBox, "");
        SeekBar zoomSeek = addControlSeek(zoomBox, 100, zoomPercent - 100, accent);
        updateZoomLabel();
        zoomSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                zoomPercent = Math.max(100, Math.min(200, progress + 100));
                updateZoomLabel();
                markApplyDirty();
                getSharedPreferences("ptp", MODE_PRIVATE).edit()
                        .putInt(PREF_ZOOM, zoomPercent).apply();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        controls.addView(zoomBox);

        root.addView(controls, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        stage = new FrameLayout(this);
        stage.setBackgroundColor(Color.BLACK);
        root.addView(stage, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        blurBackdrop = new ImageView(this);
        blurBackdrop.setScaleType(ImageView.ScaleType.CENTER_CROP);
        blurBackdrop.setBackgroundColor(Color.BLACK);
        stage.addView(blurBackdrop, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        testWebView = new WebView(this);
        configureWebView();
        stage.addView(testWebView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER));
        stage.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                       int oldLeft, int oldTop, int oldRight, int oldBottom) {
                layoutTestViewport(right - left, bottom - top);
            }
        });

        applyBlurSettings();
        return root;
    }

    private LinearLayout makeControlColumn() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.leftMargin = UiKit.dpi(this, 14);
        box.setLayoutParams(lp);
        return box;
    }

    private TextView addControlLabel(LinearLayout box, String text) {
        TextView label = new TextView(this);
        label.setText(text);
        label.setTextColor(0xFFE8E8EE);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        label.setTypeface(android.graphics.Typeface.create("sans-serif-medium",
                android.graphics.Typeface.BOLD));
        box.addView(label, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return label;
    }

    private SeekBar addControlSeek(LinearLayout box, int max, int progress, int accent) {
        SeekBar seek = new SeekBar(this);
        seek.setMax(Math.max(1, max));
        seek.setProgress(Math.max(0, Math.min(max, progress)));
        seek.setProgressTintList(ColorStateList.valueOf(accent));
        seek.setProgressBackgroundTintList(ColorStateList.valueOf(0xFF2A2A35));
        seek.setThumbTintList(ColorStateList.valueOf(accent));
        box.addView(seek, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return seek;
    }

    private void markApplyDirty() {
        if (!applyApplied) {
            return;
        }
        applyApplied = false;
        if (applyButton != null) {
            applyButton.setText("Apply to stream");
            applyButton.setBackground(applyNormalBg);
        }
    }

    private void updateBlurLabel() {
        if (blurValueLabel != null) {
            blurValueLabel.setText("Blur: " + blurRadiusDp);
        }
    }

    private void updateRateLabel() {
        if (rateValueLabel != null) {
            rateValueLabel.setText("Rate: " + captureFps + " fps");
        }
    }

    private void updateZoomLabel() {
        if (zoomValueLabel != null) {
            zoomValueLabel.setText(String.format(Locale.US, "Zoom: %.2fx", zoomPercent / 100f));
        }
    }

    private void configureWebView() {
        WebSettings s = testWebView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setSaveFormData(false);
        s.setSafeBrowsingEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        s.setTextZoom(100);
        try {
            String ua = s.getUserAgentString();
            Matcher m = Pattern.compile("Chrome/(\\d+)").matcher(ua == null ? "" : ua);
            if (m.find()) {
                s.setUserAgentString("Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
                        + "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/" + m.group(1)
                        + ".0.0.0 Safari/537.36");
            }
        } catch (Exception ignored) {
        }
        testWebView.setBackgroundColor(Color.BLACK);
        testWebView.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        testWebView.setWebChromeClient(new WebChromeClient());
        testWebView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String scheme = uri != null && uri.getScheme() != null
                        ? uri.getScheme().toLowerCase(Locale.US) : "";
                String host = uri != null && uri.getHost() != null
                        ? uri.getHost().toLowerCase(Locale.US) : "";
                return !("https".equals(scheme)
                        && (host.equals("testufo.com") || host.endsWith(".testufo.com")));
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                injectCleanPageStyle(view);
                if (blurEnabled) {
                    startBlurCapture();
                }
            }
        });
    }

    private void injectCleanPageStyle(WebView view) {
        String js = "(function(){try{"
                + "var s=document.getElementById('ptp-test-style');"
                + "if(!s){s=document.createElement('style');s.id='ptp-test-style';"
                + "(document.head||document.documentElement).appendChild(s);}"
                + "s.textContent='header,footer,nav,#ufo-screen-selector,.description,#description,.intro{display:none!important;}"
                + "html,body{margin:0!important;padding:0!important;background:#000!important;overflow:hidden!important;}';"
                + "}catch(e){}})();";
        try {
            view.evaluateJavascript(js, null);
        } catch (Exception ignored) {
        }
    }

    private void layoutTestViewport(int stageW, int stageH) {
        if (stageW <= 0 || stageH <= 0 || testWebView == null) {
            return;
        }
        int vw;
        int vh;
        if (stageW * 9 > stageH * 16) {
            vh = stageH;
            vw = Math.round(stageH * 16f / 9f);
        } else {
            vw = stageW;
            vh = Math.round(stageW * 9f / 16f);
        }
        ViewGroup.LayoutParams raw = testWebView.getLayoutParams();
        if (raw instanceof FrameLayout.LayoutParams) {
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) raw;
            if (lp.width != vw || lp.height != vh) {
                lp.width = vw;
                lp.height = vh;
                lp.gravity = Gravity.CENTER;
                testWebView.setLayoutParams(lp);
            }
        }
    }

    private void applyBlurSettings() {
        if (blurBackdrop == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 31) {
            if (blurEnabled && blurRadiusDp > 0) {
                float sigma = blurRadiusDp * getResources().getDisplayMetrics().density;
                try {
                    blurBackdrop.setRenderEffect(
                            RenderEffect.createBlurEffect(sigma, sigma, Shader.TileMode.CLAMP));
                } catch (Exception ignored) {
                    blurBackdrop.setRenderEffect(null);
                }
            } else {
                blurBackdrop.setRenderEffect(null);
            }
        }
    }

    private void setBlurEnabled(boolean enabled) {
        blurEnabled = enabled;
        applyBlurSettings();
        if (enabled) {
            if (blurBackdrop != null) {
                blurBackdrop.setVisibility(View.VISIBLE);
            }
            startBlurCapture();
        } else {
            handler.removeCallbacks(captureRunnable);
            if (blurBackdrop != null) {
                blurBackdrop.setImageDrawable(null);
            }
        }
    }

    private void startBlurCapture() {
        if (!blurEnabled || testWebView == null) {
            return;
        }
        handler.removeCallbacks(captureRunnable);
        handler.postDelayed(captureRunnable, 120L);
    }

    private void drawBlurredBackdrop(Bitmap source) {
        if (source == null || blurBackdrop == null) {
            return;
        }
        int lowW = 200;
        float aspect = source.getHeight() / (float) Math.max(1, source.getWidth());
        int lowH = Math.max(1, Math.round(lowW * aspect));
        if (lowBitmap == null || lowBitmap.getWidth() != lowW || lowBitmap.getHeight() != lowH) {
            if (lowBitmap != null) {
                try {
                    lowBitmap.recycle();
                } catch (Exception ignored) {
                }
            }
            lowBitmap = Bitmap.createBitmap(lowW, lowH, Bitmap.Config.ARGB_8888);
        }
        try {
            Canvas c = new Canvas(lowBitmap);
            c.drawColor(Color.BLACK);
            c.drawBitmap(source, new Rect(0, 0, source.getWidth(), source.getHeight()),
                    new Rect(0, 0, lowW, lowH), scalePaint);
            blurBackdrop.setImageBitmap(lowBitmap);
            blurBackdrop.invalidate();
        } catch (Exception ignored) {
        }
    }

    private void hideSystemBars() {
        Window window = getWindow();
        window.setStatusBarColor(Color.BLACK);
        window.setNavigationBarColor(Color.BLACK);
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false);
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.systemBars());
                controller.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            View decor = window.getDecorView();
            decor.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        }
    }

    @Override
    protected void onPause() {
        if (testWebView != null) {
            testWebView.onPause();
        }
        handler.removeCallbacks(captureRunnable);
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideSystemBars();
        if (testWebView != null) {
            testWebView.onResume();
        }
        if (blurEnabled) {
            startBlurCapture();
        }
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        recycleCaptureBitmap();
        if (lowBitmap != null) {
            try {
                lowBitmap.recycle();
            } catch (Exception ignored) {
            }
            lowBitmap = null;
        }
        if (testWebView != null) {
            try {
                testWebView.stopLoading();
                testWebView.loadUrl("about:blank");
                testWebView.destroy();
            } catch (Exception ignored) {
            }
            testWebView = null;
        }
        super.onDestroy();
    }
}
