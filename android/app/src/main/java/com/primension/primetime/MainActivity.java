package com.primension.primetime;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.PictureInPictureParams;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.res.ColorStateList;
import android.database.ContentObserver;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.text.Editable;
import android.text.InputType;
import android.text.Layout;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextWatcher;
import android.text.style.DynamicDrawableSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.ImageSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.text.style.URLSpan;
import android.util.Rational;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.HorizontalScrollView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Space;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.json.JSONObject;

/**
 * Spectrum Player for Twitch - fullscreen Android Twitch viewer.
 * Landscape immersive WebView player with native CHAT / FOLLOWING overlays and a compact type box.
 */
public class MainActivity extends Activity implements ChatClient.Listener {
    private static final String PREFS = "ptp";
    private static final String PREF_CHANNEL = "channel";
    private static final String PREF_ACTIVE_PANEL = "activepanel";
    private static final String PREF_ROUNDED_SPLIT = "roundedsplit";
    private static final String PREF_ENABLE_7TV = "enable7tv";
    private static final String PREF_ENABLE_BTTV = "enablebttv";
    private static final String PREF_ENABLE_FFZ = "enableffz";
    private static final String PREF_CHAT_TEXT_SIZE = "chattextsize";
    private static final String PREF_CHAT_READABLE_COLORS = "chatreadablecolors";
    private static final String PREF_CHAT_ANIMATED_EMOTES = "chatanimatedemotes";
    private static final String PREF_CHAT_ANIMATED_GIFS = "chatanimatedgifs";
    private static final String PREF_CHAT_SHOW_GIFS = "chatshowgifsinchat";
    private static final String PREF_CHAT_MEDIA_SIZE = "chat_media_size";
    private static final String PREF_RECENT_EMOTES = "recentemotes";
    private static final String PREF_BACKGROUND_PLAY = "background_play";
    private static final String PREF_PIP_LINKS = "pip_links";
    private static final String PREF_PIP_ON_MINIMIZE = "pip_on_minimize";
    private static final String PREF_WIFI_ONLY_VIDEO = "wifi_only_video";
    private static final String PREF_DISABLE_MOBILE_VIDEO = "disable_mobile_video";
    private static final String PREF_SHOW_FPS_COUNTER = "show_fps_counter";
    private static final String PREF_BLUR_BACKGROUND = "blur_background";
    private static final String PREF_HINTS_ENABLED = "show_hints";
    private static final String PREF_PORTRAIT_CHROME_OPACITY = "portrait_chrome_opacity";
    private static final String PREF_ACCENT_HUE = "accent_hue";
    private static final String PREF_LOCAL_FOLLOWS = "local_followed_channels";
    private static final String PREF_LOCAL_UNFOLLOWS = "local_unfollowed_channels";
    private static final String PREF_LOCAL_NOTIFY = "local_notify_channels";
    private static final int MAX_RECENT_EMOTES = 24;
    private static final float LANDSCAPE_FOOTER_HEIGHT_DP = 70f;
    // Landscape footer is moved down 35dp (another 20% after the previous 21dp offset), leaving
    // 35dp visible above the bottom edge.
    private static final float LANDSCAPE_FOOTER_OFFSET_DP = 35f;
    private static final float LANDSCAPE_FOOTER_VISIBLE_DP =
            LANDSCAPE_FOOTER_HEIGHT_DP - LANDSCAPE_FOOTER_OFFSET_DP;
    // Landscape chat view uses a slightly tighter floating footer so SPECTRUM is easier to press.
    private static final float LANDSCAPE_CHAT_FOOTER_HEIGHT_DP = 50f;
    private static final float LANDSCAPE_CHAT_FOOTER_MARGIN_DP = 10f;
    private static final int REQ_SPEECH_PERMISSION = 7021;
    private static final int LANDING_STREAM_LIMIT = 30;
    private static final String PREF_OAUTH_TOKEN = "oauth_token";
    private static final String PREF_OAUTH_REFRESH = "oauth_refresh";
    private static final String PREF_OAUTH_LOGIN = "oauth_login";
    private static final String PREF_OAUTH_DISPLAY = "oauth_display";
    private static final String PREF_OAUTH_USER_ID = "oauth_user_id";
    private static final String PREF_OAUTH_EXPIRES_AT = "oauth_expires_at";
    private static final String STATE_DEVICE_ACTIVE = "device_login_active";
    private static final String STATE_DEVICE_CODE = "device_login_code";
    private static final String STATE_DEVICE_USER = "device_login_user";
    private static final String STATE_DEVICE_URI = "device_login_uri";
    private static final String STATE_DEVICE_INTERVAL = "device_login_interval";
    private static final String STATE_DEVICE_DEADLINE = "device_login_deadline";
    private static final String DEFAULT_CHANNEL = "summit1g";
    private static final String PLAYER_URL_PREFIX = "https://player.twitch.tv/?channel=";
    private static final String PLAYER_VIDEO_PREFIX = "https://player.twitch.tv/?video=";
    private static final String PLAYER_URL_SUFFIX = "&enableExtensions=false&muted=false&parent=twitch.tv&player=popout&quality=auto&volume=1";
    private static final String LOGIN_URL = "https://www.twitch.tv/login";
    private static final int MIN_DESKTOP_CHROME_MAJOR = 159;
    private static final int COLOR_TEXT = 0xFFF2F2F5;
    private static final int COLOR_MUTED = 0xFF9999A8;
    private static final int COLOR_ROW_ACTIVE = 0xFF16142B;
    // Landing palette / tokens copied from Twitch m.twitch.tv (dark theme).
    private static final int LANDING_BG = 0xFF0E0E10;
    private static final int LANDING_CARD = 0xFF18181B;
    private static final int LANDING_CARD_ALT = 0xFF1F1F23;
    private static final int LANDING_TEXT = 0xFFEFEFF1;
    private static final int LANDING_MUTED = 0xFFADADB8;
    private static final int LANDING_BORDER = 0xFF2F2F35;
    private static final int PORTRAIT_BG = 0xFF0D0D0F;
    private static final String PREF_RECENT_WATCHED = "recent_watched";
    private static final int MAX_CHAT_ROWS = 180;
    private static final int CHAT_BADGE_HEIGHT_DP = 33;
    private static final int CHAT_EMOTE_HEIGHT_DP = 34;
    private static final float DEFAULT_CHAT_TEXT_SIZE_SP = 12.8f;
    private static final float MIN_CHAT_TEXT_SIZE_SP = 9f;
    private static final float MAX_CHAT_TEXT_SIZE_SP = 24f;
    private static final float HEADER_LIVE_SIZE_SP = 11f;
    private static final float PORTRAIT_HEADER_BASE_TEXT_SP = 24f;
    private static final float PORTRAIT_HEADER_MIN_TEXT_SP = 14f;
    private static final float PORTRAIT_HEADER_MAX_TEXT_SP = 32f;
    private static final float VIDEO_PINCH_IN_THRESHOLD = 1.10f;
    private static final float VIDEO_PINCH_OUT_THRESHOLD = 0.90f;

    private FrameLayout root;
    private WebView webView;
    private View outsideCloser;
    private FrameLayout landingPage;
    private PullRefreshScrollView landingScroll;
    private boolean landingRefreshing = false;
    private Runnable landingRefreshHideRunnable;
    private LinearLayout landingList;
    private TextView landingPageTitle;
    private LinearLayout landingControlsBox;
    private TextView landingTabFollowing;
    private TextView landingTabLiveChannels;
    private View landingSearchBox;
    private EditText landingSearchInput;
    private LinearLayout landingSubHeaderRow;
    private TextView landingSubHeaderText;
    private ImageButton landingSortButton;
    private int landingSortMode = 0;
    private LinearLayout landingTopMenus;
    private int landingHomeTab = 0;
    private int landingBrowseTab = 0;
    private int landingActivityTab = 0;
    private List<FollowsClient.Category> landingCategories = new ArrayList<>();
    private boolean landingCategoriesLoading = false;
    private int landingCategoriesSeq = 0;
    private List<FollowsClient.Clip> landingClips = new ArrayList<>();
    private boolean landingClipsLoading = false;
    private int landingClipsSeq = 0;
    private final List<String> recentWatchedLogins = new ArrayList<>();
    private int landingLiveNowFilter = 1;
    private int landingLiveChannelsFilter = 0;
    private int landingBrowseLiveFilter = 1;
    private int landingCategoriesFilter = 1;
    private int landingClipsFilter = 0;
    private String landingCategoryFilter = "";
    private boolean landingOfflineExpanded = false;
    private boolean landingSearchMode = false;
    private EditText landingUserSearchInput;
    private LinearLayout landingUserSearchResultsBox;
    private String landingUserSearchQuery = "";
    private List<FollowsClient.Channel> landingUserSearchResults = new ArrayList<>();
    private boolean landingUserSearchLoading = false;
    private int landingUserSearchSeq = 0;
    private Runnable landingUserSearchRunnable;
    private LinearLayout landingContent;
    private BackdropView navBlurImage;
    private Bitmap navBlurBitmap;
    private boolean navBlurScheduled = false;
    private BackdropView compactBarBlur;
    private BackdropView followingBarBlur;
    private Bitmap compactBarBlurBitmap;
    private Bitmap followingBarBlurBitmap;
    private boolean compactInputBlurInFlight = false;
    private boolean followingInputBlurInFlight = false;
    private boolean inputBlurScheduled = false;
    private final Runnable inputBlurUpdater = new Runnable() {
        @Override
        public void run() {
            inputBlurScheduled = false;
            updateInputBarBlurBackdrops();
        }
    };
    private LinearLayout bottomNav;
    private final View[] navItems = new View[5];
    private final ImageView[] navIcons = new ImageView[5];
    private final Runnable navBlurUpdater = new Runnable() {
        @Override
        public void run() {
            navBlurScheduled = false;
            updateNavBlurBackdrop();
        }
    };
    private List<FollowsClient.Shelf> landingShelves = new ArrayList<>();
    private boolean landingShelvesLoading = false;
    private boolean landingShelvesError = false;
    private int landingShelvesSeq = 0;
    private String landingShelfDetailTitle = "";
    private FollowsClient.Shelf landingShelfDetailShelf = null;
    private boolean landingShelfDetailLoading = false;
    private int landingShelfDetailSeq = 0;
    private int landingClipsGameIndex = 0;
    private boolean landingClipsExhausted = false;
    private boolean landingResetScroll = false;
    private List<FollowsClient.Category> landingFollowedCategories = new ArrayList<>();
    private boolean landingFollowedCategoriesLoading = false;
    private int landingFollowedCategoriesSeq = 0;
    private List<FollowsClient.Channel> landingCategoryStreams = new ArrayList<>();
    private boolean landingCategoryStreamsLoading = false;
    private int landingCategoryStreamsSeq = 0;
    private FrameLayout clipOverlayPage;
    private WebView clipWebView;
    private TextView clipOverlayTitle;
    private boolean clipOverlayOpen = false;
    private int followsAutoRetry = 0;
    private FrameLayout settingsPage;
    private LinearLayout settingsContent;
    private boolean settingsPageOpen = false;
    private View portraitPreviewFrame;
    private View landscapePreviewFrame;
    private final List<View> settingsDividerViews = new ArrayList<>();
    private View landingHeader;
    private TextView landingHeaderLogo;
    private TextView landingHeaderSubtitle;
    private View portraitPreviewHeader;
    private View portraitPreviewChatBox;
    private View portraitPreviewMiddleBar;
    private View portraitPreviewFooter;
    private RoundedCornerMaskView portraitPreviewVideoMask;
    private TextView portraitPreviewChatTitle;
    private TextView portraitPreviewSubscribePill;
    private TextView portraitPreviewWatching;
    private TextView portraitPreviewAccentChatLine;
    private TextView portraitPreviewSpectrum;
    private View landscapePreviewPanel;
    private View landscapePreviewHeader;
    private View landscapePreviewFooter;
    private View landscapePreviewActiveRow;
    private View landscapePreviewActiveBar;
    private TextView landscapePreviewLive;
    private TextView landscapePreviewSpectrum;
    private final List<View> landscapePreviewDots = new ArrayList<>();
    private RoundedCornerMaskView videoCornerMask;
    private View compactBarDivider;
    private View followingInputBarDivider;
    private View portraitFooter;
    private View landingFooter;
    private TextView portraitFooterTextView;
    private TextView landingFooterTextView;
    private final List<View> landscapeFooters = new ArrayList<>();
    private final List<TextView> landscapeFooterTextViews = new ArrayList<>();
    private View portraitHeader;
    private boolean portraitChatInputOpen = false;
    private TextView spectrumHint;
    private String spectrumHintShownKey = "";
    private String spectrumHintPendingKey = "";
    private Runnable spectrumHintShowTask;
    private String spectrumHintDueKey = "";
    private long spectrumHintDueAtMs = 0L;
    private String lastSentVideoTitle;
    private String lastSentPanelWidthCss;
    private boolean landingMode = true;
    private boolean pipMode = false;
    private boolean pipRequested = false;
    private boolean inAppPipMode = false;
    private boolean inAppPipAnimating = false;
    private int inAppPipAnimId = 0;
    private View inAppPipBorder;
    private TextView inAppPipClose;
    private float inAppPipCustomLeft = -1f;
    private float inAppPipCustomTop = -1f;
    private boolean pipDragTracking = false;
    private boolean pipDragMoved = false;
    private float pipDragStartRawX = 0f;
    private float pipDragStartRawY = 0f;
    private float pipDragStartLeft = 0f;
    private float pipDragStartTop = 0f;
    private int landingSection = 0;
    private List<FollowsClient.Channel> landingLiveStreams = new ArrayList<>();
    private boolean landingLiveLoading = false;
    private String landingLiveError = null;
    private int landingLiveSeq = 0;
    private List<FollowsClient.Channel> landingSearchResults = new ArrayList<>();
    private String landingSearchDoneQuery = "";
    private boolean landingSearchLoading = false;
    private int landingSearchSeq = 0;
    private Runnable landingSearchRunnable;
    private LinearLayout chatInputBox;
    private LinearLayout followingInputBox;
    private View followingInputBar;
    private TextView chatBackButton;
    private TextView followingBackButton;
    private TextView chatPausedButton;
    private ColorfulBorderView chatPausedContainer;
    private final List<View> streamActionRows = new ArrayList<>();
    private final List<TextView> streamFollowButtons = new ArrayList<>();
    private final List<TextView> streamNotifyButtons = new ArrayList<>();
    private final List<TextView> streamSubscribeButtons = new ArrayList<>();
    private final List<TextView> streamUptimeTexts = new ArrayList<>();
    private final List<TextView> landscapeFollowButtons = new ArrayList<>();
    private final List<TextView> landscapeNotifyButtons = new ArrayList<>();
    private final List<TextView> landscapeSubscribeButtons = new ArrayList<>();
    private final List<TextView> landscapeUptimeTexts = new ArrayList<>();
    private long streamStartedAtMs = 0L;
    private String streamBroadcasterId = "";
    private FrameLayout videoBlockedOverlay;
    private TextView videoBlockedTitle;
    private TextView videoBlockedSubtitle;
    private TextView videoBlockedSettingsButton;
    private boolean videoNetworkBlocked = false;
    private boolean backgroundPlayEnabled = true;
    private boolean pipOnLinkEnabled = true;
    private boolean pipOnMinimizeEnabled = true;
    private int lastPipRatioW = -1;
    private int lastPipRatioH = -1;
    private boolean lastPipAutoEnabled = false;
    private boolean hasPipParams = false;
    private boolean wifiOnlyVideo = false;
    private boolean disableMobileVideo = false;
    private volatile boolean nativeShowFpsCounter = false;
    private volatile boolean nativeBlurBackground = true;
    private boolean hintsEnabled = true;
    private int portraitChromeOpacityPercent = 100;
    private int accentHueTenths = PaletteColorSliderView.DEFAULT_HUE_TENTHS;
    private int accentColor = 0xFF9147FF;
    private int accentColorSoft = 0xFFA970FF;
    private boolean followingAccentDirty = false;
    private PaletteColorSliderView portraitColorSlider;
    private TextView portraitColorHexView;
    private final List<Switch> accentSettingSwitches = new ArrayList<>();
    private final List<SeekBar> accentSettingSeekBars = new ArrayList<>();
    private final List<TextView> accentSettingTextViews = new ArrayList<>();
    private volatile boolean appInBackground = false;
    private boolean playbackServiceStarted = false;
    private ConnectivityManager.NetworkCallback networkCallback;
    private final Set<String> localFollowedChannels = new HashSet<>();
    private final Set<String> localUnfollowedChannels = new HashSet<>();
    private final Set<String> localNotifyChannels = new HashSet<>();
    private final Set<String> twitchFollowedLogins = new HashSet<>();
    private SpeechRecognizer speechRecognizer;
    private FrameLayout speechContainer;
    private ColorfulBorderView speechBorderView;
    private TextView speechOverlay;
    private TextView speechSendButton;
    private TextView speechUndoButton;
    private String speechResultText = "";
    private boolean speechListening = false;
    private boolean speechLongPressDown = false;
    private boolean speechLongPressTriggered = false;
    private boolean speechPermissionPending = false;
    private boolean speechGuardPreArmed = false;
    private Runnable speechLongPressRunnable;
    private Runnable speechPreArmRunnable;
    private float speechDownX = 0f;
    private float speechDownY = 0f;
    private boolean speechGestureConsuming = false;
    private boolean speechFingerDown = false;
    private long speechDownTime = 0L;
    private FrameLayout followingPanel;
    private FrameLayout chatPanel;
    private LinearLayout chatHeader;
    private View chatHeaderDivider;
    private TextView chatTitle;
    private TextView chatCategory;
    private LinearLayout chatLandscapeActions;
    private TextView chatLandscapeTimer;
    private TextView landscapeVideoTimer;
    private LinearLayout followingHeader;
    private View followingHeaderDivider;
    private TextView followingTitle;
    private ImageButton followingRefresh;
    private LinearLayout followingLandscapeActions;
    private TextView followingLandscapeTimer;
    private View panelResizeGrip;
    private GestureHintView panelDragHint;
    private GestureHintView dragSwipeRightHint;
    private Runnable chatHintSequenceTask;
    private int chatHintSequenceId = 0;
    private boolean panelDragHintShown = false;
    private GestureHintView landscapeSwipeHint;
    private Runnable landscapeSwipeHintHideTask;
    private String landscapeHintContext = "";
    private boolean landscapeFollowingHintShown = false;
    private boolean landscapeFullscreenHintShown = false;
    private GestureHintView portraitSwipeHint;
    private Runnable portraitSwipeHintHideTask;
    private boolean portraitChatSwipeHintShown = false;
    private boolean portraitFollowingSwipeHintShown = false;
    private boolean portraitPipSwipeHintShown = false;
    // Cogwheel position reported by the player page (Android px) so hints can sit above it.
    private int gearLeftPx = -1;
    private int gearTopPx = -1;
    private int gearRightPx = -1;
    private int gearBottomPx = -1;
    private PanelSeamMaskView seamMask;
    private TextView followingLive;
    private TextView followingCategory;
    private ScrollView followingScroll;
    private LinearLayout followingList;
    private LinearLayout followingState;
    private TextView followingStateText;
    private TextView followingLoginButton;
    private LinearLayout followingFooter;
    private View followingFooterDivider;
    private TextView watchOtherButton;
    private TextView chatLive;
    private ZoomScrollView chatScroll;
    private LinearLayout chatList;
    private TextView chatPlaceholder;
    private LinearLayout compactBar;
    private EditText compactInput;
    private ImageButton emoteButton;
    private ImageButton chatMenuButton;
    private EditText followingChannelInput;
    private LinearLayout emotePickerPanel;
    private EditText emoteSearchInput;
    private ScrollView emotePickerScroll;
    private LinearLayout emotePickerContent;
    private final Map<String, String> emoteCategories = new HashMap<>();
    private final List<ImageView> emotePickerImageViews = new ArrayList<>();
    private final Set<String> expandedEmoteSections = new HashSet<>();
    private boolean visibleEmoteLoadScheduled = false;
    private final Runnable visibleEmoteLoadRunnable = new Runnable() {
        @Override
        public void run() {
            visibleEmoteLoadScheduled = false;
            if (!emotePickerOpen || emotePickerScroll == null || emotePickerContent == null
                    || imageLoader == null) {
                return;
            }
            int imgH = UiKit.dpi(MainActivity.this, 36);
            Rect visible = new Rect();
            for (int i = 0; i < emotePickerImageViews.size(); i++) {
                ImageView iv = emotePickerImageViews.get(i);
                if (iv == null || iv.getDrawable() != null || !iv.isShown()) {
                    continue;
                }
                if (!iv.getLocalVisibleRect(visible)) {
                    continue;
                }
                Object tag = iv.getTag();
                if (!(tag instanceof String)) {
                    continue;
                }
                String raw = (String) tag;
                int nl = raw.indexOf('\n');
                if (nl < 0) {
                    continue;
                }
                String url = raw.substring(nl + 1);
                if (!url.isEmpty() && imageLoader.get(url, imgH) == null) {
                    imageLoader.load(url, imgH);
                }
            }
        }
    };
    private String emotePickerQuery = "";
    private HorizontalScrollView emoteSuggestionsScroll;
    private LinearLayout emoteSuggestions;
    private LinearLayout pillBar;
    private TextView loginBar;
    private LinearLayout errorOverlay;
    private TextView errorDetail;
    private TextView retryButton;
    private PillView chatPill;
    private PillView followingPill;

    private ChatClient chatClient;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService io = Executors.newFixedThreadPool(4);
    private final List<ChatClient.ChatMessage> chatMessages = new ArrayList<>();
    private final List<ChatClient.ChatMessage> pendingChatRows = new ArrayList<>();

    private String cleanupJs = "";
    private String currentChannel = DEFAULT_CHANNEL;
    private String activeDisplayName = DEFAULT_CHANNEL;
    private String activeCategory = "";
    private String activeTitle = "";
    private String activeVodId = null;
    private boolean activeLive = false;
    private Long activeViewers = null;

    private boolean chatOpen = false;
    private boolean followingOpen = false;
    private boolean loginMode = false;
    private boolean loginFinishScheduled = false;
    private Runnable pendingLoginFinish;
    private Runnable loginPollTask;
    private String preLoginAuthToken;
    private String defaultUserAgent = "";
    private String desktopUserAgent = "";
    private String loginUserAgent = "";
    private boolean loggedIn = false;
    private String lastAuthToken = null;
    private boolean deviceLoginActive = false;
    private boolean devicePolling = false;
    private DeviceAuthClient.DeviceCode pendingDeviceCode;
    private AlertDialog deviceLoginDialog;
    private Dialog authDialog;
    private WebView authWebView;
    private String authDialogUrl = "";
    private Runnable devicePollTask;
    private long deviceLoginDeadlineMs = 0L;
    private boolean oauthRefreshing = false;
    private boolean chatConnected = false;
    private boolean chatAutoScroll = true;
    private boolean chatPausedByUser = false;
    private boolean followsLoading = false;
    private int followsSeq = 0;
    private int lastRootWidth = 0;
    private int lastRootHeight = 0;
    private int imeInsetPx = 0;
    private volatile boolean landscape = true;
    private boolean hasAppliedOrientation = false;
    private boolean lastAppliedLandscape = true;
    // 0 = Chat/Following panel visible, 1 = fit video in natural aspect ratio with black bars,
    // 2 = maximized video covering the whole screen.
    private int hiddenMode = 0;
    private volatile boolean autoRotateEnabled = true;
    private int manualOrientation = 0;
    private ContentObserver rotationObserver;
    private float swipeStartX = 0f;
    private float swipeStartY = 0f;
    private long swipeStartTime = 0L;
    private boolean swipeTracking = false;
    private boolean swipeStartInPanel = false;
    private boolean swipeGestureConsuming = false;
    private boolean swipeControlsHidden = false;
    private boolean performanceTestRunning = false;
    private ScaleGestureDetector videoScaleDetector;
    private boolean videoPinchTracking = false;
    private boolean videoPinchConsuming = false;
    private boolean videoPinchTriggered = false;
    private float videoPinchProgress = 1f;
    private boolean roundedSplitEnabled = true;
    private boolean enable7tv = true;
    private boolean enableBttv = true;
    private boolean enableFfz = true;
    private boolean emotePickerOpen = false;
    private boolean chatReadableColors = true;
    private boolean chatAnimatedEmotes = true;
    private boolean chatAnimatedGifs = true;
    private boolean chatShowGifsInChat = true;
    private int chatMediaSizePercent = 100;
    private float chatTextSizeSp = DEFAULT_CHAT_TEXT_SIZE_SP;
    private String chatLiveBase = "LIVE";
    private String followingLiveBase = "LIVE";
    private int panelWidthPx = 0;
    private int panelMarginEndPx = 0;
    private int panelTopMarginPx = 0;
    private int panelBottomMarginPx = 0;
    // Per-panel dragged widths (dp) for the current stream only; reset when changing stream.
    private int chatPanelWidthDp = 0;
    private int followingPanelWidthDp = 0;
    private FollowsClient.FollowsResult followsResult;

    private ChatImageLoader imageLoader;
    private final Set<TextView> chatGifRows = java.util.Collections.newSetFromMap(
            new java.util.WeakHashMap<TextView, Boolean>());
    private boolean chatGifTickerPosted = false;
    private boolean chatRowsImageDirty = false;
    private final Runnable chatGifTicker = new Runnable() {
        @Override
        public void run() {
            chatGifTickerPosted = false;
            if (isFinishing() || isDestroyed()) {
                return;
            }
            // Skip GIF row invalidation while the chat panel is hidden/backgrounded so it
            // cannot steal frames from video playback.
            if (landingMode || loginMode || pipMode || settingsPageOpen || hiddenMode != 0
                    || !chatOpen || appInBackground || chatPanel == null
                    || chatPanel.getVisibility() != View.VISIBLE) {
                return;
            }
            boolean any = false;
            java.util.Iterator<TextView> it = chatGifRows.iterator();
            while (it.hasNext()) {
                TextView tv = it.next();
                if (tv == null || tv.getParent() == null) {
                    it.remove();
                    continue;
                }
                tv.invalidate();
                any = true;
            }
            if (any) {
                ensureChatGifTicker();
            }
        }
    };
    private final Map<String, String> badgeUrls = new HashMap<>();
    private final Map<String, String> emoteUrls = new HashMap<>();
    private final Map<String, String> bttvBadgeUrls = new HashMap<>();
    private final Map<String, String> ffzBadgeUrls = new HashMap<>();
    private final List<String> emotePickerCodes = new ArrayList<>();
    private final List<String> filteredEmotePickerCodes = new ArrayList<>();
    private final List<String> recentEmoteCodes = new ArrayList<>();
    private BaseAdapter emotePickerAdapter;
    private String replyTargetLogin = null;
    private String replyParentId = null;
    private int assetsSeq = 0;
    private int suggestionTokenStart = -1;

    private static final class EmoteRange {
        int start;
        int end;
        String id;
    }

    private static final class RemoteImageTag {
        final String url;
        final int heightPx;

        RemoteImageTag(String url, int heightPx) {
            this.url = url;
            this.heightPx = heightPx;
        }
    }

    private static final class ChatLinkSpan extends URLSpan {
        ChatLinkSpan(String url) {
            super(url);
        }

        @Override
        public void updateDrawState(TextPaint ds) {
            super.updateDrawState(ds);
            ds.setColor(0xFF7CC4FF);
            ds.setUnderlineText(true);
        }
    }

    private static final class ChatUserSpan extends URLSpan {
        ChatUserSpan(String login) {
            super("twitch-user://" + login);
        }

        @Override
        public void updateDrawState(TextPaint ds) {
            // Keep the chat username's existing colour and bold styling.
        }
    }

    private final Runnable statusTicker = new Runnable() {
        @Override
        public void run() {
            if (!appInBackground && !landingMode) {
                refreshStreamStatus();
            }
            mainHandler.postDelayed(this, 30000L);
        }
    };

    private final Runnable uptimeTicker = new Runnable() {
        @Override
        public void run() {
            if (!appInBackground && !landingMode && !pipMode) {
                updateStreamUptimeLabel();
                if (!landscape && !settingsPageOpen
                        && compactBar != null && compactBar.getVisibility() == View.VISIBLE
                        && compactBarBlur != null && compactBarBlur.getVisibility() == View.VISIBLE) {
                    scheduleInputBlurUpdate();
                }
            }
            mainHandler.postDelayed(this, 1000L);
        }
    };

    private final Runnable followsTicker = new Runnable() {
        @Override
        public void run() {
            if (!appInBackground) {
                FollowsClient.Auth auth = readAuth();
                if (auth.isLoggedIn()) {
                    loadFollows(auth);
                }
                if (landingMode) {
                    loadLandingLiveStreams(auth);
                    loadLandingShelves(auth);
                    loadLandingCategories(auth);
                }
            }
            mainHandler.postDelayed(this, 300000L);
        }
    };

    private final Runnable immersiveKeeper = new Runnable() {
        @Override
        public void run() {
            if (imeInsetPx > 0 || isSpeechUiActive()) {
                hideSystemBarsNow();
                mainHandler.postDelayed(this, 100L);
            }
        }
    };

    private int spectrumHintStage = 0;
    private final Runnable spectrumHintFadeOut = new Runnable() {
        @Override
        public void run() {
            if (spectrumHint == null) {
                return;
            }
            final int finishedStage = spectrumHintStage;
            spectrumHint.animate().cancel();
            spectrumHint.animate().alpha(0f).setDuration(500L).withEndAction(new Runnable() {
                @Override
                public void run() {
                    if (spectrumHint != null) {
                        spectrumHint.setVisibility(View.GONE);
                    }
                    if (finishedStage == 1) {
                        spectrumHintStage = 0;
                        mainHandler.removeCallbacks(spectrumHintSecondStage);
                        mainHandler.postDelayed(spectrumHintSecondStage, 3000L);
                    } else {
                        spectrumHintStage = 0;
                    }
                }
            }).start();
        }
    };
    private final Runnable spectrumHintSecondStage = new Runnable() {
        @Override
        public void run() {
            if (spectrumHint == null || landingMode || loginMode || pipMode || inAppPipMode
                    || settingsPageOpen || hiddenMode != 0 || portraitChatInputOpen) {
                return;
            }
            if (landscape && !(chatOpen && !followingOpen)) {
                return;
            }
            if (isAnyGestureHintVisible()) {
                mainHandler.removeCallbacks(this);
                mainHandler.postDelayed(this, 250L);
                return;
            }
            showSpectrumHintStage(2);
        }
    };

    private boolean imeObservedVisible = false;
    private final Runnable imeWatchRunnable = new Runnable() {
        @Override
        public void run() {
            if (!portraitChatInputOpen) {
                return;
            }
            int ime = currentImeInsetPx();
            if (ime > 0) {
                imeObservedVisible = true;
            } else if (imeObservedVisible) {
                hidePortraitChatInput();
                return;
            }
            mainHandler.postDelayed(this, 150L);
        }
    };

    private int currentImeInsetPx() {
        try {
            if (Build.VERSION.SDK_INT >= 30 && root != null) {
                WindowInsets wi = root.getRootWindowInsets();
                if (wi != null) {
                    int ime = wi.getInsets(WindowInsets.Type.ime()).bottom;
                    if (ime > 0) {
                        return ime;
                    }
                }
            }
        } catch (Exception ignored) {
        }
        try {
            if (root != null) {
                Rect r = new Rect();
                root.getWindowVisibleDisplayFrame(r);
                int diff = root.getHeight() - r.bottom;
                if (diff > Math.max(1, root.getHeight()) * 0.12f) {
                    return diff;
                }
            }
        } catch (Exception ignored) {
        }
        return 0;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_main);
        enterImmersive();
        setupRotationPolicy();
        bindViews();
        cleanupJs = readRawResource(R.raw.player_cleanup);
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        migrateBlurDefaults(prefs);
        String saved = UiKit.sanitizeChannel(prefs.getString(PREF_CHANNEL, DEFAULT_CHANNEL));
        currentChannel = saved.isEmpty() ? DEFAULT_CHANNEL : saved;
        activeDisplayName = currentChannel;
        // Panel widths are per-panel and per-stream (in-memory, reset on stream change).
        chatPanelWidthDp = 0;
        followingPanelWidthDp = 0;
        // Show the drag hint again on every app launch (per-process flag only).
        panelDragHintShown = false;
        landscapeHintContext = "";
        landscapeFollowingHintShown = false;
        landscapeFullscreenHintShown = false;
        portraitChatSwipeHintShown = false;
        portraitFollowingSwipeHintShown = false;
        portraitPipSwipeHintShown = false;
        inAppPipMode = false;
        roundedSplitEnabled = prefs.getBoolean(PREF_ROUNDED_SPLIT, true);
        enable7tv = prefs.getBoolean(PREF_ENABLE_7TV, true);
        enableBttv = prefs.getBoolean(PREF_ENABLE_BTTV, true);
        enableFfz = prefs.getBoolean(PREF_ENABLE_FFZ, true);
        chatReadableColors = prefs.getBoolean(PREF_CHAT_READABLE_COLORS, true);
        chatAnimatedEmotes = prefs.getBoolean(PREF_CHAT_ANIMATED_EMOTES, true);
        chatAnimatedGifs = prefs.getBoolean(PREF_CHAT_ANIMATED_GIFS, true);
        chatShowGifsInChat = prefs.getBoolean(PREF_CHAT_SHOW_GIFS, true);
        chatMediaSizePercent = Math.max(50, Math.min(200,
                prefs.getInt(PREF_CHAT_MEDIA_SIZE, 100)));
        backgroundPlayEnabled = prefs.getBoolean(PREF_BACKGROUND_PLAY, true);
        pipOnLinkEnabled = prefs.getBoolean(PREF_PIP_LINKS, true);
        pipOnMinimizeEnabled = prefs.getBoolean(PREF_PIP_ON_MINIMIZE, true);
        wifiOnlyVideo = prefs.getBoolean(PREF_WIFI_ONLY_VIDEO, false);
        disableMobileVideo = prefs.getBoolean(PREF_DISABLE_MOBILE_VIDEO, false);
        nativeShowFpsCounter = false;
        nativeBlurBackground = prefs.getBoolean(PREF_BLUR_BACKGROUND, true);
        hintsEnabled = prefs.getBoolean(PREF_HINTS_ENABLED, true);
        portraitChromeOpacityPercent = Math.max(0, Math.min(100,
                prefs.getInt(PREF_PORTRAIT_CHROME_OPACITY, 100)));
        accentHueTenths = Math.max(0, Math.min(PaletteColorSliderView.MAX_HUE_TENTHS,
                prefs.getInt(PREF_ACCENT_HUE, PaletteColorSliderView.DEFAULT_HUE_TENTHS)));
        accentColor = UiKit.paletteColorForHue(accentHueTenths / 10f);
        accentColorSoft = UiKit.lightenColor(accentColor, 0.34f);
        loadChannelSet(prefs.getString(PREF_LOCAL_FOLLOWS, ""), localFollowedChannels);
        loadChannelSet(prefs.getString(PREF_LOCAL_UNFOLLOWS, ""), localUnfollowedChannels);
        loadChannelSet(prefs.getString(PREF_LOCAL_NOTIFY, ""), localNotifyChannels);
        loadRecentWatched(prefs.getString(PREF_RECENT_WATCHED, ""));
        recentEmoteCodes.clear();
        String recentRaw = prefs.getString(PREF_RECENT_EMOTES, "");
        if (recentRaw != null && !recentRaw.isEmpty()) {
            for (String code : recentRaw.split("\n")) {
                String c = code.trim();
                if (!c.isEmpty() && !recentEmoteCodes.contains(c) && recentEmoteCodes.size() < MAX_RECENT_EMOTES) {
                    recentEmoteCodes.add(c);
                }
            }
        }
        chatTextSizeSp = prefs.getFloat(PREF_CHAT_TEXT_SIZE, DEFAULT_CHAT_TEXT_SIZE_SP);
        if (chatTextSizeSp < MIN_CHAT_TEXT_SIZE_SP) {
            chatTextSizeSp = MIN_CHAT_TEXT_SIZE_SP;
        } else if (chatTextSizeSp > MAX_CHAT_TEXT_SIZE_SP) {
            chatTextSizeSp = MAX_CHAT_TEXT_SIZE_SP;
        }
        // Orientation defaults: portrait always starts with Chat, landscape starts with Following.
        boolean startLandscape = getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        landscape = startLandscape;
        boolean startFollowing = startLandscape;
        chatOpen = !startFollowing;
        followingOpen = startFollowing;
        saveActivePanel(startFollowing ? "following" : "chat");

        imageLoader = new ChatImageLoader();
        imageLoader.setListener(new ChatImageLoader.Listener() {
            @Override
            public void onImageLoaded() {
                if (isChatFeedVisible()) {
                    chatRowsImageDirty = false;
                    renderAllChatRows();
                } else {
                    chatRowsImageDirty = true;
                }
                refreshEmoteSuggestionImages();
                refreshEmotePickerImages();
                refreshLandingImages();
            }
        });

        setupPills();
        setupPanels();
        setupFollowingBar();
        setupResizeGrip();
        setupCompactBar();
        setupVideoPinch();
        setupLayoutMetrics();
        setupWebView();
        setupLandingPage();
        setupSettingsPage();
        setupClipOverlayPage();
        setupVideoCornerMask();
        setupInAppPipCloseButton();
        setupPortraitStreamBar();
        setupLandscapeFooters();
        setupSpectrumHint();
        applyPortraitChromeTheme();
        setupSpeechOverlay();
        applyAccentTheme();
        setupNetworkMonitor();

        FollowsClient.Auth initialAuth = readAuth();
        loggedIn = initialAuth.isLoggedIn();
        lastAuthToken = initialAuth.token;
        if (initialAuth.isLoggedIn()) {
            setAuthCookies(initialAuth.token, initialAuth.accountLogin);
        }
        updateFollowingFooter();
        chatClient = new ChatClient(this);
        chatPlaceholder.setText("Connecting to chat...");
        chatList.addView(chatPlaceholder);
        updateCompactHint();

        showLandingPage();
        mainHandler.postDelayed(statusTicker, 30000L);
        mainHandler.postDelayed(uptimeTicker, 1000L);
        mainHandler.postDelayed(followsTicker, 300000L);
        restorePendingDeviceLogin(savedInstanceState);
    }

    private void restorePendingDeviceLogin(Bundle savedInstanceState) {
        if (savedInstanceState == null || !savedInstanceState.getBoolean(STATE_DEVICE_ACTIVE, false)) {
            return;
        }
        long deadline = savedInstanceState.getLong(STATE_DEVICE_DEADLINE, 0L);
        if (deadline <= System.currentTimeMillis()) {
            return;
        }
        String deviceCode = savedInstanceState.getString(STATE_DEVICE_CODE, "");
        String userCode = savedInstanceState.getString(STATE_DEVICE_USER, "");
        if (deviceCode == null || deviceCode.isEmpty() || userCode == null || userCode.isEmpty()) {
            return;
        }
        DeviceAuthClient.DeviceCode code = new DeviceAuthClient.DeviceCode();
        code.deviceCode = deviceCode;
        code.userCode = userCode;
        code.verificationUri = savedInstanceState.getString(STATE_DEVICE_URI, "https://www.twitch.tv/activate");
        code.interval = Math.max(1, savedInstanceState.getInt(STATE_DEVICE_INTERVAL, 5));
        code.expiresIn = Math.max(1L, (deadline - System.currentTimeMillis()) / 1000L);
        deviceLoginActive = true;
        showDeviceCodeDialog(code);
    }

    // ---------------- view binding & setup ----------------
    private void bindViews() {
        root = findViewById(R.id.root);
        webView = findViewById(R.id.webView);
        outsideCloser = findViewById(R.id.outsideCloser);
        videoBlockedOverlay = findViewById(R.id.videoBlockedOverlay);
        videoBlockedTitle = findViewById(R.id.videoBlockedTitle);
        videoBlockedSubtitle = findViewById(R.id.videoBlockedSubtitle);
        videoBlockedSettingsButton = findViewById(R.id.videoBlockedSettingsButton);
        if (videoBlockedSettingsButton != null) {
            videoBlockedSettingsButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showSettingsPage();
                }
            });
        }
        seamMask = findViewById(R.id.panelSeamMask);
        if (seamMask != null) {
            seamMask.setVisibility(View.GONE);
        }
        followingPanel = findViewById(R.id.followingPanel);
        followingHeader = findViewById(R.id.followingHeader);
        followingHeaderDivider = findViewById(R.id.followingHeaderDivider);
        followingTitle = findViewById(R.id.followingTitle);
        followingLandscapeActions = findViewById(R.id.followingActions);
        followingLandscapeTimer = findViewById(R.id.followingLandscapeTimer);
        followingLive = findViewById(R.id.followingLive);
        followingCategory = findViewById(R.id.followingCategory);
        followingScroll = findViewById(R.id.followingScroll);
        followingList = findViewById(R.id.followingList);
        followingState = findViewById(R.id.followingState);
        followingStateText = findViewById(R.id.followingStateText);
        followingLoginButton = findViewById(R.id.followingLoginButton);
        followingFooter = findViewById(R.id.followingFooter);
        followingFooterDivider = findViewById(R.id.followingFooterDivider);
        watchOtherButton = findViewById(R.id.watchOtherButton);
        followingChannelInput = findViewById(R.id.followingChannelInput);
        chatPanel = findViewById(R.id.chatPanel);
        chatHeader = findViewById(R.id.chatHeader);
        chatHeaderDivider = findViewById(R.id.chatHeaderDivider);
        chatTitle = findViewById(R.id.chatTitle);
        chatLive = findViewById(R.id.chatLive);
        if (chatLive != null) {
            chatLive.setClickable(true);
            chatLive.setFocusable(true);
            chatLive.setContentDescription("Channel information, videos and home page");
            chatLive.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showStreamerChannelDialog(currentChannel);
                }
            });
        }
        chatCategory = findViewById(R.id.chatCategory);
        chatLandscapeActions = findViewById(R.id.chatActions);
        chatLandscapeTimer = findViewById(R.id.chatLandscapeTimer);
        chatScroll = findViewById(R.id.chatScroll);
        chatList = findViewById(R.id.chatList);
        compactBar = findViewById(R.id.compactBar);
        compactBarDivider = findViewById(R.id.compactBarDivider);
        chatInputBox = findViewById(R.id.chatInputBox);
        chatBackButton = findViewById(R.id.chatBackButton);
        compactInput = findViewById(R.id.compactInput);
        emoteButton = findViewById(R.id.emoteButton);
        chatMenuButton = findViewById(R.id.chatMenuButton);
        followingInputBar = findViewById(R.id.followingInputBar);
        followingInputBarDivider = findViewById(R.id.followingInputBarDivider);
        followingInputBox = findViewById(R.id.followingInputBox);
        followingBackButton = findViewById(R.id.followingBackButton);
        reparentFloatingInputBars();
        if (chatBackButton != null) {
            chatBackButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showLandingPage();
                }
            });
        }
        if (followingBackButton != null) {
            followingBackButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showLandingPage();
                }
            });
        }
        emotePickerPanel = findViewById(R.id.emotePickerPanel);
        emoteSearchInput = findViewById(R.id.emoteSearchInput);
        emotePickerScroll = findViewById(R.id.emotePickerScroll);
        emotePickerContent = findViewById(R.id.emotePickerContent);
        emoteSuggestionsScroll = findViewById(R.id.emoteSuggestionsScroll);
        if (emoteSuggestionsScroll != null) {
            emoteSuggestionsScroll.setClipToOutline(true);
        }
        emoteSuggestions = findViewById(R.id.emoteSuggestions);
        pillBar = findViewById(R.id.pillBar);
        loginBar = findViewById(R.id.loginBar);
        errorOverlay = findViewById(R.id.errorOverlay);
        errorDetail = findViewById(R.id.errorDetail);
        retryButton = findViewById(R.id.retryButton);
    }

    private String readRawResource(int resId) {
        try (InputStream is = getResources().openRawResource(resId);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = is.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "";
        }
    }

    private void setupRotationPolicy() {
        autoRotateEnabled = Settings.System.getInt(getContentResolver(), Settings.System.ACCELEROMETER_ROTATION, 0) == 1;
        applyRequestedOrientation();
        if (rotationObserver == null) {
            rotationObserver = new ContentObserver(mainHandler) {
                @Override
                public void onChange(boolean selfChange) {
                    updateAutoRotatePolicy();
                }
            };
            try {
                getContentResolver().registerContentObserver(
                        Settings.System.getUriFor(Settings.System.ACCELEROMETER_ROTATION), false, rotationObserver);
            } catch (Exception ignored) {
            }
        }
    }

    private void updateAutoRotatePolicy() {
        boolean auto = Settings.System.getInt(getContentResolver(), Settings.System.ACCELEROMETER_ROTATION, 0) == 1;
        if (auto != autoRotateEnabled) {
            autoRotateEnabled = auto;
            manualOrientation = 0;
            applyRequestedOrientation();
        }
    }

    private boolean isSpeechUiActive() {
        return speechListening || (speechContainer != null && speechContainer.getVisibility() == View.VISIBLE);
    }

    private boolean isSpeechAllowedNow() {
        if (landingMode || loginMode || pipMode || settingsPageOpen) {
            return false;
        }
        if (errorOverlay != null && errorOverlay.getVisibility() == View.VISIBLE) {
            return false;
        }
        if (landscape) {
            return true;
        }
        // Portrait: enabled in the player view for both Chat and Following panels.
        return hiddenMode == 0;
    }

    private void applyRequestedOrientation() {
        try {
            if (landingMode) {
                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
            } else if (isSpeechUiActive()) {
                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LOCKED);
            } else if (autoRotateEnabled) {
                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_FULL_USER);
            } else if (manualOrientation == 1) {
                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
            } else if (manualOrientation == 2) {
                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
            } else {
                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LOCKED);
            }
        } catch (Exception ignored) {
        }
    }

    private void rotateScreen() {
        if (autoRotateEnabled) {
            return;
        }
        boolean isLandscapeNow = getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        manualOrientation = isLandscapeNow ? 1 : 2;
        applyRequestedOrientation();
    }

    private void setupPills() {
        chatPill = new PillView(this);
        chatPill.configure("CHAT", 112);
        followingPill = new PillView(this);
        followingPill.configure("FOLLOWING", 132);
        int pillWidth = UiKit.dpi(this, 44);
        pillBar.addView(chatPill, new LinearLayout.LayoutParams(pillWidth, UiKit.dpi(this, 112)));
        Space gap = new Space(this);
        pillBar.addView(gap, new LinearLayout.LayoutParams(pillWidth, UiKit.dpi(this, 8)));
        pillBar.addView(followingPill, new LinearLayout.LayoutParams(pillWidth, UiKit.dpi(this, 132)));
        chatPill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleChat();
            }
        });
        followingPill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleFollowing();
            }
        });
    }

    private void setupPanels() {
        if (chatScroll != null) {
            chatScroll.setBackgroundColor(Color.TRANSPARENT);
        }
        if (chatList != null) {
            chatList.setBackgroundColor(Color.TRANSPARENT);
        }
        outsideCloser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                closePanels();
            }
        });
        chatPlaceholder = new TextView(this);
        chatPlaceholder.setTextColor(COLOR_MUTED);
        chatPlaceholder.setTextSize(TypedValue.COMPLEX_UNIT_SP, chatTextSizeSp);
        chatPlaceholder.setPadding(UiKit.dpi(this, 16), UiKit.dpi(this, 14), UiKit.dpi(this, 16), UiKit.dpi(this, 14));
        chatPlaceholder.setText("Connecting to chat...");

        chatPausedContainer = new ColorfulBorderView(this);
        chatPausedContainer.setBorderOnly(true);
        chatPausedContainer.setAccentColor(accentColor);
        // Same style as the speech-to-text bubble: solid theme background and accent border.
        chatPausedContainer.setBackground(UiKit.roundBg(0xFF0E0E10, 30f, 0, 0, this));
        chatPausedContainer.setElevation(UiKit.dp(this, 6));
        chatPausedContainer.setClickable(true);
        chatPausedContainer.setFocusable(true);
        chatPausedContainer.setVisibility(View.GONE);
        chatPausedButton = new TextView(this);
        chatPausedButton.setText("Chat paused");
        chatPausedButton.setTextColor(Color.WHITE);
        chatPausedButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        chatPausedButton.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        chatPausedButton.setGravity(Gravity.CENTER);
        chatPausedButton.setPadding(UiKit.dpi(this, 16), UiKit.dpi(this, 8), UiKit.dpi(this, 16), UiKit.dpi(this, 8));
        chatPausedButton.setBackgroundColor(Color.TRANSPARENT);
        chatPausedButton.setClickable(false);
        chatPausedButton.setFocusable(false);
        chatPausedContainer.addView(chatPausedButton, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        FrameLayout.LayoutParams cpbLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        cpbLp.bottomMargin = UiKit.dpi(this, 72);
        chatPanel.addView(chatPausedContainer, cpbLp);
        chatPausedContainer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resumeChatAndFlushPending();
            }
        });

        if (chatScroll != null) {
            chatScroll.setZoomListener(new ZoomScrollView.ZoomListener() {
                @Override
                public void onZoom(float scaleFactor) {
                    float next = chatTextSizeSp * scaleFactor;
                    setChatTextSize(next, false);
                }

                @Override
                public void onZoomEnd() {
                    saveChatTextSize();
                }
            });
        }

        chatScroll.setOnScrollChangeListener(new View.OnScrollChangeListener() {
            @Override
            public void onScrollChange(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                if (chatScroll.getChildCount() > 0) {
                    View child = chatScroll.getChildAt(0);
                    int viewport = chatScroll.getHeight() - chatScroll.getPaddingTop() - chatScroll.getPaddingBottom();
                    int max = Math.max(0, child.getHeight() - viewport);
                    boolean nearBottom = scrollY >= max - UiKit.dpi(MainActivity.this, 56);
                    if (nearBottom) {
                        if (chatPausedByUser && !pendingChatRows.isEmpty()) {
                            mainHandler.post(new Runnable() {
                                @Override
                                public void run() {
                                    if (chatPausedByUser) {
                                        resumeChatAndFlushPending();
                                    }
                                }
                            });
                        } else if (!chatPausedByUser) {
                            chatAutoScroll = true;
                        }
                    } else if (chatPausedByUser || scrollY < oldScrollY) {
                        chatPausedByUser = true;
                        chatAutoScroll = false;
                    }
                    updateChatPausedButton();
                }
                scheduleInputBlurUpdate();
            }
        });

        if (followingScroll != null) {
            followingScroll.setOnScrollChangeListener(new View.OnScrollChangeListener() {
                @Override
                public void onScrollChange(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                    scheduleInputBlurUpdate();
                }
            });
        }

        followingLoginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (loginMode) {
                    return;
                }
                FollowsClient.Auth auth = readAuth();
                if (auth.isLoggedIn()) {
                    loggedIn = true;
                    loadFollows(auth);
                } else {
                    startDeviceLogin();
                }
            }
        });
        watchOtherButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showChannelDialog();
            }
        });
        loginBar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finishLogin();
            }
        });
        retryButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                errorOverlay.setVisibility(View.GONE);
                if (loginMode) {
                    webView.getSettings().setUserAgentString(loginUserAgent);
                    webView.loadUrl(LOGIN_URL);
                } else {
                    loadPlayerUrl();
                }
            }
        });
    }

    private void setupFollowingBar() {
        if (followingChannelInput == null) {
            return;
        }
        followingChannelInput.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_GO
                        || actionId == EditorInfo.IME_ACTION_DONE
                        || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                        && event.getAction() == KeyEvent.ACTION_DOWN)) {
                    submitFollowingChannel();
                    return true;
                }
                return false;
            }
        });
        followingChannelInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (s.length() == 0 && followingChannelInput.hasFocus()) {
                    followingChannelInput.clearFocus();
                    UiKit.hideKeyboard(MainActivity.this, followingChannelInput);
                }
            }
        });
    }

    private void submitFollowingChannel() {
        if (loginMode || followingChannelInput == null) {
            return;
        }
        String ch = UiKit.sanitizeChannel(followingChannelInput.getText().toString());
        if (ch.isEmpty()) {
            Toast.makeText(this, "Enter a valid Twitch channel name.", Toast.LENGTH_SHORT).show();
            return;
        }
        followingChannelInput.setText("");
        followingChannelInput.clearFocus();
        UiKit.hideKeyboard(this, followingChannelInput);
        loadChannel(ch, true);
    }

    private BackdropView createInputBlurView() {
        BackdropView v = new BackdropView(this);
        v.setBackground(UiKit.roundBg(0xFF000000, 30f, 0, 0, this));
        v.setClipToOutline(true);
        v.setVisibility(View.GONE);
        if (Build.VERSION.SDK_INT >= 31) {
            v.setRenderEffect(RenderEffect.createBlurEffect(24f, 24f, Shader.TileMode.CLAMP));
        }
        return v;
    }

    private void reparentFloatingInputBars() {
        // Move the input bars out of the vertical content column so they can float above the
        // chat / following list as frosted pills in portrait mode, with a blurred backdrop behind.
        if (compactBar != null) {
            ViewGroup oldParent = (ViewGroup) compactBar.getParent();
            if (oldParent != null && oldParent != chatPanel) {
                oldParent.removeView(compactBar);
                if (chatPanel instanceof FrameLayout) {
                    compactBarBlur = createInputBlurView();
                    FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dpi(this, 66),
                            Gravity.BOTTOM | Gravity.START);
                    chatPanel.addView(compactBarBlur, blp);
                }
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        Gravity.BOTTOM | Gravity.START);
                chatPanel.addView(compactBar, lp);
                compactBar.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                    @Override
                    public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                               int oldLeft, int oldTop, int oldRight, int oldBottom) {
                        scheduleInputBlurUpdate();
                    }
                });
            }
        }
        if (followingInputBar != null) {
            ViewGroup oldParent = (ViewGroup) followingInputBar.getParent();
            if (oldParent != null && oldParent != followingPanel) {
                oldParent.removeView(followingInputBar);
                if (followingPanel instanceof FrameLayout) {
                    followingBarBlur = createInputBlurView();
                    FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dpi(this, 66),
                            Gravity.BOTTOM | Gravity.START);
                    followingPanel.addView(followingBarBlur, blp);
                }
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        Gravity.BOTTOM | Gravity.START);
                followingPanel.addView(followingInputBar, lp);
                followingInputBar.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                    @Override
                    public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                               int oldLeft, int oldTop, int oldRight, int oldBottom) {
                        scheduleInputBlurUpdate();
                    }
                });
            }
        }
    }

    private void scheduleInputBlurUpdate() {
        if (inputBlurScheduled || root == null) {
            return;
        }
        inputBlurScheduled = true;
        root.postOnAnimation(inputBlurUpdater);
    }

    private void updateInputBarBlurBackdrops() {
        if (landingMode || pipMode || settingsPageOpen) {
            return;
        }
        if (landscape) {
            if (compactBar != null && compactBarBlur != null
                    && compactBar.getVisibility() == View.VISIBLE
                    && compactBarBlur.getVisibility() == View.VISIBLE) {
                updateLandscapeInputBarBlur();
            }
            return;
        }
        View compactPanel = (compactBar != null && compactBar.getParent() instanceof View)
                ? (View) compactBar.getParent() : chatPanel;
        updateOneInputBarBlur(compactPanel, compactBar, compactBarBlur, true);
        updateOneInputBarBlur(followingPanel, followingInputBar, followingBarBlur, false);
    }

    private void updateLandscapeInputBarBlur() {
        if (compactBar == null || compactBarBlur == null || root == null) {
            return;
        }
        View panel = (chatOpen && !followingOpen) ? chatPanel : followingPanel;
        if (panel == null || panel.getVisibility() != View.VISIBLE) {
            panel = chatOpen ? chatPanel : followingPanel;
        }
        if (panel == null || panel.getVisibility() != View.VISIBLE) {
            return;
        }
        int w = compactBar.getWidth();
        int h = compactBar.getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        try {
            Bitmap target = compactBarBlurBitmap;
            if (target == null || target.getWidth() != w || target.getHeight() != h) {
                target = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
                compactBarBlurBitmap = target;
            }
            Canvas c = new Canvas(target);
            c.drawColor(Color.BLACK);
            int dx = compactBar.getLeft() - panel.getLeft();
            int dy = compactBar.getTop() - panel.getTop();
            c.save();
            c.translate(-dx, -dy);
            panel.draw(c);
            c.restore();
            if (Build.VERSION.SDK_INT >= 31) {
                compactBarBlur.setBackdropBitmap(target);
            } else {
                int sw = Math.max(1, w / 10);
                int sh = Math.max(1, h / 10);
                Bitmap small = Bitmap.createScaledBitmap(target, sw, sh, true);
                Bitmap blurred = Bitmap.createScaledBitmap(small, w, h, true);
                compactBarBlur.setBackdropBitmap(blurred);
            }
        } catch (Exception ignored) {
        }
    }

    private void setCompactBarRootParent(boolean useRoot) {
        if (compactBar == null || compactBarBlur == null || root == null || chatPanel == null) {
            return;
        }
        ViewGroup target = useRoot ? root : chatPanel;
        ViewGroup currentParent = compactBar.getParent() instanceof ViewGroup
                ? (ViewGroup) compactBar.getParent() : null;
        if (currentParent == target) {
            if (useRoot) {
                compactBarBlur.setElevation(UiKit.dp(this, 39));
                compactBar.setElevation(UiKit.dp(this, 40));
            }
            return;
        }
        if (currentParent != null) {
            currentParent.removeView(compactBar);
        }
        ViewGroup blurParent = compactBarBlur.getParent() instanceof ViewGroup
                ? (ViewGroup) compactBarBlur.getParent() : null;
        if (blurParent != null) {
            blurParent.removeView(compactBarBlur);
        }
        FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dpi(this, 66),
                Gravity.BOTTOM | Gravity.START);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.START);
        target.addView(compactBarBlur, blp);
        target.addView(compactBar, lp);
        if (useRoot) {
            compactBarBlur.setElevation(UiKit.dp(this, 39));
            compactBar.setElevation(UiKit.dp(this, 40));
        } else {
            compactBarBlur.setElevation(0f);
        }
    }

    private void updateOneInputBarBlur(View panel, View bar, BackdropView blur, boolean compact) {
        if (panel == null || bar == null || blur == null) {
            return;
        }
        if (blur.getVisibility() != View.VISIBLE) {
            return;
        }
        if (panel.getVisibility() != View.VISIBLE || bar.getVisibility() != View.VISIBLE) {
            return;
        }
        int w = bar.getWidth();
        int h = bar.getHeight();
        if (w <= 0 || h <= 0 || !(panel instanceof ViewGroup)) {
            return;
        }
        try {
            Bitmap target = compact ? compactBarBlurBitmap : followingBarBlurBitmap;
            if (target == null || target.getWidth() != w || target.getHeight() != h) {
                target = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
                if (compact) {
                    compactBarBlurBitmap = target;
                } else {
                    followingBarBlurBitmap = target;
                }
            }
            Canvas c = new Canvas(target);
            c.drawColor(Color.BLACK);
            int barLeft = bar.getLeft();
            int barTop = bar.getTop();
            ViewGroup group = (ViewGroup) panel;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child == bar || child == blur || child.getVisibility() != View.VISIBLE) {
                    continue;
                }
                try {
                    c.save();
                    c.translate(child.getLeft() - barLeft, child.getTop() - barTop);
                    child.draw(c);
                    c.restore();
                } catch (Exception ignoredChild) {
                    try {
                        c.restore();
                    } catch (Exception ignoredRestore) {
                    }
                }
            }
            if (Build.VERSION.SDK_INT >= 31) {
                blur.setBackdropBitmap(target);
            } else {
                int sw = Math.max(1, w / 10);
                int sh = Math.max(1, h / 10);
                Bitmap small = Bitmap.createScaledBitmap(target, sw, sh, true);
                Bitmap blurred = Bitmap.createScaledBitmap(small, w, h, true);
                blur.setBackdropBitmap(blurred);
            }
            if (blur.getVisibility() != View.VISIBLE) {
                blur.setVisibility(View.VISIBLE);
            }
        } catch (Exception ignored) {
        }
    }

    private int portraitFooterHeightPx() {
        if (portraitFooter == null || landscape || landingMode || settingsPageOpen
                || loginMode || pipMode || hiddenMode != 0 || imeInsetPx > 0) {
            return 0;
        }
        // Footer is shifted 14dp down, so panels meet its translated top edge.
        return UiKit.dpi(this, 56);
    }

    private int portraitHeaderHeightPx() {
        if (portraitHeader == null || landscape || landingMode || settingsPageOpen
                || loginMode || pipMode || hiddenMode != 0) {
            return 0;
        }
        return UiKit.dpi(this, 70);
    }

    private static void setViewPaddingTop(View view, int topPx) {
        if (view == null) {
            return;
        }
        if (view.getPaddingTop() != topPx) {
            view.setPadding(view.getPaddingLeft(), topPx, view.getPaddingRight(), view.getPaddingBottom());
        }
    }

    private boolean isSpectrumActionEnabled() {
        return !landingMode && !loginMode && !pipMode && hiddenMode == 0 && !settingsPageOpen
                && chatOpen && !followingOpen;
    }

    private void togglePortraitChatInput() {
        if (!isSpectrumActionEnabled()) {
            return;
        }
        if (portraitChatInputOpen) {
            hidePortraitChatInput();
        } else {
            openPortraitChatInput();
        }
    }

    private void handleFooterBack() {
        boolean handled = false;
        if (emotePickerOpen) {
            hideEmotePicker();
            handled = true;
        }
        if (portraitChatInputOpen) {
            hidePortraitChatInput();
            handled = true;
        } else if (compactInput != null && compactInput.hasFocus()) {
            compactInput.clearFocus();
            UiKit.hideKeyboard(this, compactInput);
            applyFloatingInputBars(landscape);
            handled = true;
        }
        if (handled) {
            return;
        }
        showLandingPage();
    }

    private void openPortraitChatInput() {
        if (landingMode || loginMode || pipMode || hiddenMode != 0) {
            return;
        }
        portraitChatInputOpen = true;
        imeObservedVisible = false;
        mainHandler.removeCallbacks(imeWatchRunnable);
        hideSpectrumHint();
        applyFloatingInputBars(landscape);
        if (compactBar != null) {
            compactBar.setVisibility(View.VISIBLE);
            compactBar.bringToFront();
        }
        if (compactBarBlur != null) {
            compactBarBlur.setVisibility(View.VISIBLE);
        }
        scheduleInputBlurUpdate();
        if (compactInput != null) {
            compactInput.setTextColor(Color.WHITE);
            compactInput.setHintTextColor(0xFF7C7C88);
            compactInput.requestFocus();
            UiKit.showKeyboard(compactInput);
        }
        scrollChatToBottom();
        if (chatScroll != null) {
            chatScroll.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (portraitChatInputOpen) {
                        scrollChatToBottom();
                    }
                }
            }, 120L);
        }
        mainHandler.postDelayed(imeWatchRunnable, 200L);
    }

    private void attachSpectrumSpeechHold(final TextView tv) {
        if (tv == null) {
            return;
        }
        tv.setOnTouchListener(new View.OnTouchListener() {
            private boolean down = false;
            private boolean triggered = false;
            private float downX = 0f;
            private float downY = 0f;
            private final Runnable holdRunnable = new Runnable() {
                @Override
                public void run() {
                    if (!down || triggered || !isSpeechAllowedNow() || !isSpectrumActionEnabled()) {
                        return;
                    }
                    triggered = true;
                    speechLongPressTriggered = true;
                    speechFingerDown = true;
                    startSpeechListening();
                }
            };

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (!isSpectrumActionEnabled()) {
                    down = false;
                    triggered = false;
                    mainHandler.removeCallbacks(holdRunnable);
                    v.setPressed(false);
                    return false;
                }
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        down = true;
                        triggered = false;
                        downX = event.getRawX();
                        downY = event.getRawY();
                        mainHandler.removeCallbacks(holdRunnable);
                        mainHandler.postDelayed(holdRunnable, 450L);
                        v.setPressed(true);
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        if (down && !triggered) {
                            if (Math.hypot(event.getRawX() - downX, event.getRawY() - downY)
                                    > UiKit.dpi(MainActivity.this, 24)) {
                                down = false;
                                mainHandler.removeCallbacks(holdRunnable);
                                v.setPressed(false);
                            }
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        mainHandler.removeCallbacks(holdRunnable);
                        v.setPressed(false);
                        if (triggered) {
                            triggered = false;
                            speechFingerDown = false;
                            stopSpeechListening();
                        } else if (down) {
                            v.performClick();
                        }
                        down = false;
                        return true;
                    case MotionEvent.ACTION_CANCEL:
                        mainHandler.removeCallbacks(holdRunnable);
                        v.setPressed(false);
                        if (triggered) {
                            triggered = false;
                            speechFingerDown = false;
                            stopSpeechListening();
                        }
                        down = false;
                        return true;
                    default:
                        return false;
                }
            }
        });
    }

    private int landscapeFooterVisibleHeightPx() {
        if (chatOpen && !followingOpen) {
            return UiKit.dpi(this, LANDSCAPE_CHAT_FOOTER_HEIGHT_DP
                    + LANDSCAPE_CHAT_FOOTER_MARGIN_DP);
        }
        return 0;
    }

    private void layoutLandscapeChatInput() {
        if (compactBar == null) {
            return;
        }
        int side = UiKit.dpi(this, 4);
        int bottomGap = UiKit.dpi(this, 14);
        int panelW = panelWidthPx > 0 ? panelWidthPx
                : defaultLandscapePanelWidth(lastRootWidth, lastRootHeight, false);
        int width = Math.max(UiKit.dpi(this, 120), panelW - side * 2);
        int footerVisible = landscapeFooterVisibleHeightPx();
        int bottom = imeInsetPx + footerVisible + bottomGap;
        FrameLayout.LayoutParams lp;
        if (compactBar.getLayoutParams() instanceof FrameLayout.LayoutParams) {
            lp = (FrameLayout.LayoutParams) compactBar.getLayoutParams();
        } else {
            lp = new FrameLayout.LayoutParams(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        lp.width = width;
        lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        lp.gravity = Gravity.BOTTOM | Gravity.END;
        lp.leftMargin = 0;
        lp.rightMargin = side;
        lp.topMargin = 0;
        lp.bottomMargin = bottom;
        compactBar.setLayoutParams(lp);
        if (compactBarBlur != null) {
            FrameLayout.LayoutParams blp;
            if (compactBarBlur.getLayoutParams() instanceof FrameLayout.LayoutParams) {
                blp = (FrameLayout.LayoutParams) compactBarBlur.getLayoutParams();
            } else {
                blp = new FrameLayout.LayoutParams(width, UiKit.dpi(this, 66));
            }
            blp.width = width;
            blp.height = UiKit.dpi(this, 66);
            blp.gravity = Gravity.BOTTOM | Gravity.END;
            blp.leftMargin = 0;
            blp.rightMargin = side;
            blp.topMargin = 0;
            blp.bottomMargin = bottom;
            compactBarBlur.setLayoutParams(blp);
        }
    }

    private void hidePortraitChatInput() {
        if (!portraitChatInputOpen) {
            return;
        }
        portraitChatInputOpen = false;
        imeObservedVisible = false;
        mainHandler.removeCallbacks(imeWatchRunnable);
        if (compactInput != null) {
            compactInput.clearFocus();
            UiKit.hideKeyboard(this, compactInput);
        }
        if (compactBar != null) {
            compactBar.setVisibility(View.GONE);
        }
        if (compactBarBlur != null) {
            compactBarBlur.setVisibility(View.GONE);
        }
        applyFloatingInputBars(landscape);
    }

    private void applyFloatingInputBars(boolean isLandscape) {
        int sideMargin = UiKit.dpi(this, 4);
        int bottomGap = UiKit.dpi(this, 14);
        int bottomMargin = bottomGap + imeInsetPx + portraitFooterHeightPx();
        if (isLandscape) {
            // Landscape keeps both docked input boxes hidden; tapping SPECTRUM opens the same
            // floating portait-style chat input pill above the footer.
            if (portraitChatInputOpen) {
                setCompactBarRootParent(true);
                layoutLandscapeChatInput();
                int landBottom = imeInsetPx + landscapeFooterVisibleHeightPx() + bottomGap;
                applyFloatingInputBar(compactBar, compactBarDivider, compactBarBlur,
                        false, sideMargin, landBottom);
                if (chatInputBox != null) chatInputBox.setBackground(null);
                if (compactInput != null) {
                    compactInput.setTextColor(Color.WHITE);
                    compactInput.setHintTextColor(0xFF7C7C88);
                }
                if (emoteButton != null) emoteButton.setVisibility(View.VISIBLE);
                if (compactBar != null) {
                    compactBar.setBackground(UiKit.roundBg(0xCC0D0D0F, 30f, 0, 0, this));
                    compactBar.setElevation(UiKit.dp(this, 40));
                    compactBar.setClipToOutline(true);
                    compactBar.setVisibility(View.VISIBLE);
                    compactBar.bringToFront();
                }
                if (compactBarBlur != null) {
                    compactBarBlur.setVisibility(View.VISIBLE);
                }
                scheduleInputBlurUpdate();
            } else {
                setCompactBarRootParent(false);
                if (compactBar != null) compactBar.setVisibility(View.GONE);
                if (compactBarBlur != null) compactBarBlur.setVisibility(View.GONE);
            }
            if (followingInputBar != null) followingInputBar.setVisibility(View.GONE);
            if (followingBarBlur != null) followingBarBlur.setVisibility(View.GONE);
            setLandscapeFootersVisible(true);
        } else if (portraitChatInputOpen) {
            setLandscapeFootersVisible(false);
            // Opened from pressing SPECTRUM: borderless frosted box matching the chat background.
            setCompactBarRootParent(true);
            applyFloatingInputBar(compactBar, compactBarDivider, compactBarBlur, false, sideMargin, bottomMargin);
            if (compactBar != null) {
                compactBar.setBackground(UiKit.roundBg(0xCC0D0D0F, 30f, 0, 0, this));
                compactBar.setElevation(UiKit.dp(this, 40));
                compactBar.setClipToOutline(true);
            }
            if (followingInputBar != null) followingInputBar.setVisibility(View.GONE);
            if (followingBarBlur != null) followingBarBlur.setVisibility(View.GONE);
            boolean show = compactBar != null && !landingMode && !loginMode && !pipMode
                    && hiddenMode == 0 && chatOpen;
            if (compactBar != null) {
                compactBar.setVisibility(show ? View.VISIBLE : View.GONE);
            }
            if (compactBarBlur != null) {
                compactBarBlur.setVisibility(show ? View.VISIBLE : View.GONE);
            }
            scheduleInputBlurUpdate();
        } else {
            // Portrait default: chat input box hidden until SPECTRUM is pressed.
            setLandscapeFootersVisible(false);
            setCompactBarRootParent(false);
            if (compactBar != null) compactBar.setVisibility(View.GONE);
            if (compactBarBlur != null) compactBarBlur.setVisibility(View.GONE);
            if (followingInputBar != null) followingInputBar.setVisibility(View.GONE);
            if (followingBarBlur != null) followingBarBlur.setVisibility(View.GONE);
        }
        float landscapeExtra = portraitChatInputOpen ? 66f + 14f : 0f;
        int landscapeReserve = UiKit.dpi(this, LANDSCAPE_CHAT_FOOTER_HEIGHT_DP
                + LANDSCAPE_CHAT_FOOTER_MARGIN_DP + 6f + landscapeExtra);
        int chatReserve = isLandscape ? landscapeReserve
                : UiKit.dpi(this, portraitChatInputOpen ? 80 : 12);
        int followingReserve = 0;
        boolean chatReserveChanged = false;
        if (chatScroll != null) {
            if (chatScroll.getPaddingBottom() != chatReserve) {
                chatScroll.setPadding(chatScroll.getPaddingLeft(), chatScroll.getPaddingTop(),
                        chatScroll.getPaddingRight(), chatReserve);
                chatReserveChanged = true;
            }
        }
        if (chatReserveChanged && chatOpen && !loginMode && !landingMode) {
            // Immediately push messages up when the input box opens (not after the next message).
            scrollChatToBottom();
        }
        if (followingScroll != null) {
            if (followingScroll.getPaddingBottom() != followingReserve) {
                followingScroll.setPadding(followingScroll.getPaddingLeft(), followingScroll.getPaddingTop(),
                        followingScroll.getPaddingRight(), followingReserve);
            }
        }
        setBottomMargin(emotePickerPanel, chatReserve);
        setBottomMargin(emoteSuggestionsScroll, chatReserve);
    }

    private void applyFloatingInputBar(View bar, View divider, BackdropView blur, boolean isLandscape,
                                       int sideMargin, int bottomMargin) {
        if (bar == null) {
            return;
        }
        ViewGroup.LayoutParams raw = bar.getLayoutParams();
        if (raw instanceof FrameLayout.LayoutParams) {
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) raw;
            if (lp.leftMargin != sideMargin || lp.rightMargin != sideMargin
                    || lp.bottomMargin != bottomMargin || lp.topMargin != 0) {
                lp.leftMargin = sideMargin;
                lp.rightMargin = sideMargin;
                lp.bottomMargin = bottomMargin;
                lp.topMargin = 0;
                bar.setLayoutParams(lp);
            }
        }
        if (blur != null) {
            ViewGroup.LayoutParams braw = blur.getLayoutParams();
            if (braw instanceof FrameLayout.LayoutParams) {
                FrameLayout.LayoutParams blp = (FrameLayout.LayoutParams) braw;
                int bh = UiKit.dpi(this, 66);
                if (blp.height != bh || blp.leftMargin != sideMargin || blp.rightMargin != sideMargin
                        || blp.bottomMargin != bottomMargin || blp.topMargin != 0) {
                    blp.height = bh;
                    blp.leftMargin = sideMargin;
                    blp.rightMargin = sideMargin;
                    blp.bottomMargin = bottomMargin;
                    blp.topMargin = 0;
                    blur.setLayoutParams(blp);
                }
            }
            if (isLandscape) {
                blur.setVisibility(View.GONE);
            } else if (bar.getVisibility() == View.VISIBLE) {
                blur.setVisibility(View.VISIBLE);
            }
        }
        if (divider != null) {
            divider.setVisibility(View.GONE);
        }
        if (isLandscape) {
            bar.setBackground(newLandscapeFooterBackground());
            bar.setElevation(0f);
            bar.setClipToOutline(false);
        } else {
            // Portrait: same frosted pill gradient, 30dp corners and blurred backdrop as the nav bar.
            bar.setBackgroundResource(R.drawable.bg_frosted_nav);
            bar.setElevation(UiKit.dp(this, 40));
            bar.setClipToOutline(true);
            bar.bringToFront();
            if (blur != null) {
                blur.setVisibility(View.VISIBLE);
            }
        }
    }

    private void setBottomMargin(View view, int marginPx) {
        if (view == null) {
            return;
        }
        ViewGroup.LayoutParams raw = view.getLayoutParams();
        if (raw instanceof LinearLayout.LayoutParams) {
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) raw;
            if (lp.bottomMargin != marginPx) {
                lp.bottomMargin = marginPx;
                view.setLayoutParams(lp);
            }
        } else if (raw instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) raw;
            if (lp.bottomMargin != marginPx) {
                lp.bottomMargin = marginPx;
                view.setLayoutParams(lp);
            }
        }
    }

    private void setupCompactBar() {
        compactInput.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEND
                        || actionId == EditorInfo.IME_ACTION_DONE
                        || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN)) {
                    attemptSendChat();
                    return true;
                }
                return false;
            }
        });
        compactInput.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!chatClient.isAuthenticated()) {
                    Toast.makeText(MainActivity.this, "Log in with Twitch to send chat messages.", Toast.LENGTH_SHORT).show();
                }
            }
        });
        compactInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (emotePickerOpen) {
                    hideEmotePicker();
                }
                if (s.length() == 0) {
                    clearReplyTarget();
                    if (compactInput.hasFocus()) {
                        compactInput.clearFocus();
                        UiKit.hideKeyboard(MainActivity.this, compactInput);
                    }
                    if (portraitChatInputOpen) {
                        hidePortraitChatInput();
                    }
                }
                updateEmoteSuggestions();
            }
        });
        if (emoteButton != null) {
            emoteButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Hide the keyboard and chat input box so the emote picker has room.
                    if (portraitChatInputOpen) {
                        hidePortraitChatInput();
                    } else if (compactInput != null && compactInput.hasFocus()) {
                        compactInput.clearFocus();
                        UiKit.hideKeyboard(MainActivity.this, compactInput);
                        applyFloatingInputBars(landscape);
                    }
                    toggleEmotePicker();
                }
            });
        }
        if (chatMenuButton != null) {
            chatMenuButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showChatSettingsDialog();
                }
            });
        }
        setupEmotePicker();
        if (compactBar != null) {
            compactBar.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                           int oldLeft, int oldTop, int oldRight, int oldBottom) {
                    updateChatPausedButton();
                }
            });
        }
    }

    private void setupEmotePicker() {
        if (emotePickerContent == null || emotePickerPanel == null) {
            return;
        }
        if (emotePickerScroll != null) {
            emotePickerScroll.setOnScrollChangeListener(new View.OnScrollChangeListener() {
                @Override
                public void onScrollChange(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                    scheduleVisibleEmotePickerLoad();
                }
            });
        }
        if (emoteSearchInput != null) {
            emoteSearchInput.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    filterEmotePickerCodes(s == null ? "" : s.toString());
                }
            });
            emoteSearchInput.setOnEditorActionListener(new TextView.OnEditorActionListener() {
                @Override
                public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                    if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                        UiKit.hideKeyboard(MainActivity.this, emoteSearchInput);
                        return true;
                    }
                    return false;
                }
            });
        }
    }

    private void toggleEmotePicker() {
        if (emotePickerOpen) {
            hideEmotePicker();
        } else {
            showEmotePicker();
        }
    }

    private void showEmotePicker() {
        if (emotePickerContent == null || emotePickerPanel == null || emoteButton == null) {
            return;
        }
        if (emoteUrls.isEmpty()) {
            Toast.makeText(this, "No 7TV, BetterTTV or FrankerFaceZ emotes available.", Toast.LENGTH_SHORT).show();
            return;
        }
        emotePickerOpen = true;
        emotePickerQuery = "";
        expandedEmoteSections.clear();
        expandedEmoteSections.add("LAST USED");
        if (emoteSearchInput != null && emoteSearchInput.getText().length() > 0) {
            emoteSearchInput.setText("");
        }
        rebuildEmotePickerCodes();
        if (emotePickerCodes.isEmpty()) {
            emotePickerOpen = false;
            Toast.makeText(this, "No 7TV, BetterTTV or FrankerFaceZ emotes available.", Toast.LENGTH_SHORT).show();
            return;
        }
        suggestionTokenStart = -1;
        emoteSuggestions.removeAllViews();
        emoteSuggestionsScroll.setVisibility(View.GONE);
        if (emotePickerScroll != null) {
            emotePickerScroll.scrollTo(0, 0);
        }
        emotePickerPanel.setVisibility(View.VISIBLE);
        emoteButton.setSelected(true);
        updateChatPausedButton();
        scheduleVisibleEmotePickerLoad();
    }

    private void hideEmotePicker() {
        emotePickerOpen = false;
        mainHandler.removeCallbacks(visibleEmoteLoadRunnable);
        visibleEmoteLoadScheduled = false;
        if (emotePickerPanel != null) {
            emotePickerPanel.setVisibility(View.GONE);
        }
        if (emoteSearchInput != null && emoteSearchInput.hasFocus()) {
            emoteSearchInput.clearFocus();
            UiKit.hideKeyboard(this, emoteSearchInput);
        }
        if (emoteButton != null) {
            emoteButton.setSelected(false);
        }
        updateChatPausedButton();
    }

    private void rebuildEmotePickerCodes() {
        emotePickerCodes.clear();
        for (String code : emoteUrls.keySet()) {
            if (code != null && !code.isEmpty()) {
                emotePickerCodes.add(code);
            }
        }
        Collections.sort(emotePickerCodes, String.CASE_INSENSITIVE_ORDER);
        filterEmotePickerCodes(emoteSearchInput == null ? "" : emoteSearchInput.getText().toString());
    }

    private void filterEmotePickerCodes(String query) {
        emotePickerQuery = query == null ? "" : query.trim().toLowerCase(Locale.US);
        renderEmotePicker();
    }

    private String emoteCategoryFor(String code) {
        String cat = emoteCategories.get(code);
        if (cat != null && !cat.isEmpty()) {
            return cat;
        }
        String url = emoteUrls.get(code);
        if (url != null) {
            String lower = url.toLowerCase(Locale.US);
            if (lower.contains("7tv")) {
                return "7TV";
            }
            if (lower.contains("betterttv")) {
                return "BTTV";
            }
            if (lower.contains("frankerfacez")) {
                return "FFZ";
            }
        }
        return "OTHER";
    }

    private void renderEmotePicker() {
        if (emotePickerContent == null) {
            return;
        }
        emotePickerContent.removeAllViews();
        emotePickerImageViews.clear();
        String q = emotePickerQuery == null ? "" : emotePickerQuery;
        List<String> lastUsed = new ArrayList<>();
        for (String code : recentEmoteCodes) {
            String url = emoteUrls.get(code);
            if (url == null || url.isEmpty()) {
                continue;
            }
            if (!q.isEmpty() && !code.toLowerCase(Locale.US).contains(q)) {
                continue;
            }
            lastUsed.add(code);
        }
        List<String> currentStreamer = new ArrayList<>();
        List<String> sevenTv = new ArrayList<>();
        List<String> bttv = new ArrayList<>();
        List<String> ffz = new ArrayList<>();
        List<String> other = new ArrayList<>();
        for (String code : emotePickerCodes) {
            if (q.isEmpty() || code.toLowerCase(Locale.US).contains(q)) {
                String cat = emoteCategoryFor(code);
                if ("CURRENT STREAMER".equals(cat)) {
                    currentStreamer.add(code);
                } else if ("7TV".equals(cat)) {
                    sevenTv.add(code);
                } else if ("BTTV".equals(cat)) {
                    bttv.add(code);
                } else if ("FFZ".equals(cat)) {
                    ffz.add(code);
                } else {
                    other.add(code);
                }
            }
        }
        boolean searching = !q.isEmpty();
        addEmotePickerSection("LAST USED", lastUsed,
                searching || expandedEmoteSections.contains("LAST USED"));
        addEmotePickerSection("CURRENT STREAMER", currentStreamer,
                searching || expandedEmoteSections.contains("CURRENT STREAMER"));
        addEmotePickerSection("7TV", sevenTv, searching || expandedEmoteSections.contains("7TV"));
        addEmotePickerSection("BTTV", bttv, searching || expandedEmoteSections.contains("BTTV"));
        addEmotePickerSection("FFZ", ffz, searching || expandedEmoteSections.contains("FFZ"));
        addEmotePickerSection("OTHER", other, searching || expandedEmoteSections.contains("OTHER"));
        scheduleVisibleEmotePickerLoad();
    }

    private void addEmotePickerSection(final String title, final List<String> codes, boolean expanded) {
        if (emotePickerContent == null || codes == null || codes.isEmpty()) {
            return;
        }
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(UiKit.dpi(this, 4), UiKit.dpi(this, 7), UiKit.dpi(this, 6), UiKit.dpi(this, 5));
        header.setClickable(true);
        header.setFocusable(true);
        header.setContentDescription((expanded ? "Collapse " : "Expand ") + title);

        TextView label = new TextView(this);
        label.setText(title);
        label.setTextColor(accentColor);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        label.setLetterSpacing(0.08f);
        header.addView(label, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView count = new TextView(this);
        count.setText(String.valueOf(codes.size()));
        count.setTextColor(COLOR_MUTED);
        count.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        LinearLayout.LayoutParams countLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        countLp.leftMargin = UiKit.dpi(this, 7);
        header.addView(count, countLp);

        Space spacer = new Space(this);
        header.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

        final TextView arrow = new TextView(this);
        arrow.setText(expanded ? "▾" : "▸");
        arrow.setTextColor(accentColor);
        arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        arrow.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        arrow.setGravity(Gravity.CENTER);
        header.addView(arrow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        headerLp.topMargin = UiKit.dpi(this, emotePickerContent.getChildCount() == 0 ? 0 : 4);
        emotePickerContent.addView(header, headerLp);

        final LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setVisibility(expanded ? View.VISIBLE : View.GONE);
        LinearLayout.LayoutParams bodyLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bodyLp.bottomMargin = UiKit.dpi(this, 2);
        emotePickerContent.addView(body, bodyLp);
        if (expanded) {
            populateEmotePickerSectionBody(body, codes);
        }
        header.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean willExpand = body.getVisibility() != View.VISIBLE;
                header.setContentDescription((willExpand ? "Collapse " : "Expand ") + title);
                if (willExpand) {
                    expandedEmoteSections.add(title);
                    body.setVisibility(View.VISIBLE);
                    if (body.getChildCount() == 0) {
                        populateEmotePickerSectionBody(body, codes);
                    }
                    arrow.setText("▾");
                    scheduleVisibleEmotePickerLoad();
                } else {
                    expandedEmoteSections.remove(title);
                    arrow.setText("▸");
                    body.setVisibility(View.GONE);
                }
            }
        });
    }

    private void populateEmotePickerSectionBody(LinearLayout body, List<String> codes) {
        if (body == null || codes == null || codes.isEmpty()) {
            return;
        }
        int contentW = emotePickerContent.getWidth();
        if (contentW <= 0 && chatPanel != null) {
            contentW = chatPanel.getWidth();
        }
        if (contentW <= 0) {
            contentW = lastRootWidth > 0 ? lastRootWidth : getResources().getDisplayMetrics().widthPixels;
        }
        int cellTarget = Math.max(1, UiKit.dpi(this, 44));
        int columns = Math.max(4, Math.min(8, Math.round((contentW - UiKit.dpi(this, 12)) / (float) cellTarget)));
        int cellH = UiKit.dpi(this, 40);
        int imgH = UiKit.dpi(this, 36);
        int pad = UiKit.dpi(this, 2);
        for (int start = 0; start < codes.size(); start += columns) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rowLp.bottomMargin = UiKit.dpi(this, 2);
            for (int col = 0; col < columns; col++) {
                int idx = start + col;
                if (idx >= codes.size()) {
                    Space space = new Space(this);
                    row.addView(space, new LinearLayout.LayoutParams(0, cellH, 1f));
                    continue;
                }
                final String code = codes.get(idx);
                String url = emoteUrls.get(code);
                ImageView iv = new ImageView(this);
                iv.setLayoutParams(new LinearLayout.LayoutParams(0, cellH, 1f));
                iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                iv.setPadding(pad, pad, pad, pad);
                iv.setContentDescription(code);
                iv.setTag(code + "\n" + (url == null ? "" : url));
                if (url != null && !url.isEmpty()) {
                    Bitmap cached = imageLoader != null ? imageLoader.get(url, imgH) : null;
                    if (cached != null) {
                        iv.setImageBitmap(cached);
                    }
                }
                iv.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        hideEmotePicker();
                        insertEmoteAtCursor(code);
                        // Bring back the chat input box and keyboard after picking an emote.
                        openPortraitChatInput();
                    }
                });
                emotePickerImageViews.add(iv);
                row.addView(iv);
            }
            body.addView(row, rowLp);
        }
    }

    private void scheduleVisibleEmotePickerLoad() {
        if (visibleEmoteLoadScheduled || !emotePickerOpen) {
            return;
        }
        visibleEmoteLoadScheduled = true;
        mainHandler.postDelayed(visibleEmoteLoadRunnable, 70L);
    }

    private void recordRecentEmote(String code) {
        if (code == null || code.trim().isEmpty()) {
            return;
        }
        String value = code.trim();
        recentEmoteCodes.remove(value);
        recentEmoteCodes.add(0, value);
        while (recentEmoteCodes.size() > MAX_RECENT_EMOTES) {
            recentEmoteCodes.remove(recentEmoteCodes.size() - 1);
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < recentEmoteCodes.size(); i++) {
            if (i > 0) {
                sb.append('\n');
            }
            sb.append(recentEmoteCodes.get(i));
        }
        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                .putString(PREF_RECENT_EMOTES, sb.toString())
                .apply();
    }

    private void refreshEmotePickerImages() {
        if (!emotePickerOpen || emotePickerContent == null || imageLoader == null) {
            return;
        }
        int imgH = UiKit.dpi(this, 36);
        for (int i = 0; i < emotePickerImageViews.size(); i++) {
            ImageView iv = emotePickerImageViews.get(i);
            if (iv == null || iv.getDrawable() != null) {
                continue;
            }
            Object tag = iv.getTag();
            if (!(tag instanceof String)) {
                continue;
            }
            String raw = (String) tag;
            int nl = raw.indexOf('\n');
            if (nl < 0) {
                continue;
            }
            Bitmap bitmap = imageLoader.get(raw.substring(nl + 1), imgH);
            if (bitmap != null) {
                iv.setImageBitmap(bitmap);
            }
        }
    }

    private void insertEmoteAtCursor(String code) {
        if (compactInput == null || code == null) {
            return;
        }
        Editable editable = compactInput.getText();
        int start = compactInput.getSelectionStart();
        int end = compactInput.getSelectionEnd();
        if (start < 0 || end < 0) {
            start = editable.length();
            end = editable.length();
        }
        if (end < start) {
            int tmp = start;
            start = end;
            end = tmp;
        }
        recordRecentEmote(code);
        String insert = code + " ";
        editable.replace(start, end, insert);
        compactInput.setSelection(start + insert.length());
    }

    private void updateEmoteSuggestions() {
        if (emoteSuggestions == null || emoteSuggestionsScroll == null || compactInput == null) {
            return;
        }
        if (emotePickerOpen) {
            suggestionTokenStart = -1;
            emoteSuggestions.removeAllViews();
            emoteSuggestionsScroll.setVisibility(View.GONE);
            return;
        }
        String text = compactInput.getText().toString();
        int end = text.length();
        int start = end;
        while (start > 0 && !Character.isWhitespace(text.charAt(start - 1))) {
            start--;
        }
        String token = text.substring(start);
        if (token.isEmpty() || emoteUrls.isEmpty()) {
            suggestionTokenStart = -1;
            emoteSuggestions.removeAllViews();
            emoteSuggestionsScroll.setVisibility(View.GONE);
            return;
        }
        String lower = token.toLowerCase(Locale.US);
        List<String> prefix = new ArrayList<>();
        List<String> contains = new ArrayList<>();
        for (String code : emoteUrls.keySet()) {
            if (code == null || code.isEmpty()) {
                continue;
            }
            String cl = code.toLowerCase(Locale.US);
            if (cl.startsWith(lower)) {
                prefix.add(code);
            } else if (cl.contains(lower)) {
                contains.add(code);
            }
        }
        Collections.sort(prefix, String.CASE_INSENSITIVE_ORDER);
        Collections.sort(contains, String.CASE_INSENSITIVE_ORDER);
        List<String> matches = new ArrayList<>();
        for (String c : prefix) {
            if (matches.size() >= 24) {
                break;
            }
            matches.add(c);
        }
        for (String c : contains) {
            if (matches.size() >= 24) {
                break;
            }
            matches.add(c);
        }
        if (matches.isEmpty()) {
            suggestionTokenStart = -1;
            emoteSuggestions.removeAllViews();
            emoteSuggestionsScroll.setVisibility(View.GONE);
            return;
        }
        suggestionTokenStart = start;
        emoteSuggestions.removeAllViews();
        int imgH = UiKit.dpi(this, 26);
        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        row2.setGravity(Gravity.CENTER_VERTICAL);
        int perRow = Math.max(1, (matches.size() + 1) / 2);
        int added = 0;
        for (final String code : matches) {
            final String url = emoteUrls.get(code);
            if (url == null || url.isEmpty()) {
                continue;
            }
            ImageView iv = new ImageView(this);
            iv.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, imgH));
            iv.setAdjustViewBounds(true);
            iv.setPadding(UiKit.dpi(this, 4), UiKit.dpi(this, 2), UiKit.dpi(this, 4), UiKit.dpi(this, 2));
            iv.setContentDescription(code);
            iv.setTag(code + "\n" + url);
            Bitmap cached = imageLoader.get(url, imgH);
            if (cached != null) {
                iv.setImageBitmap(cached);
            } else {
                imageLoader.load(url, imgH);
            }
            iv.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    insertEmoteSuggestion(code);
                }
            });
            if (added < perRow) {
                row1.addView(iv);
            } else {
                row2.addView(iv);
            }
            added++;
        }
        if (row1.getChildCount() > 0) {
            emoteSuggestions.addView(row1);
        }
        if (row2.getChildCount() > 0) {
            emoteSuggestions.addView(row2);
        }
        if (emoteSuggestions.getChildCount() == 0) {
            emoteSuggestionsScroll.setVisibility(View.GONE);
            return;
        }
        emoteSuggestionsScroll.setVisibility(View.VISIBLE);
    }

    private void refreshEmoteSuggestionImages() {
        if (emoteSuggestions == null || imageLoader == null || emoteSuggestions.getChildCount() == 0) {
            return;
        }
        int imgH = UiKit.dpi(this, 26);
        for (int r = 0; r < emoteSuggestions.getChildCount(); r++) {
            View row = emoteSuggestions.getChildAt(r);
            if (!(row instanceof LinearLayout)) {
                continue;
            }
            LinearLayout line = (LinearLayout) row;
            for (int i = 0; i < line.getChildCount(); i++) {
                View child = line.getChildAt(i);
                if (!(child instanceof ImageView)) {
                    continue;
                }
                Object tag = child.getTag();
                if (!(tag instanceof String)) {
                    continue;
                }
                String raw = (String) tag;
                int nl = raw.indexOf('\n');
                if (nl < 0) {
                    continue;
                }
                ImageView iv = (ImageView) child;
                if (iv.getDrawable() != null) {
                    continue;
                }
                Bitmap bitmap = imageLoader.get(raw.substring(nl + 1), imgH);
                if (bitmap != null) {
                    iv.setImageBitmap(bitmap);
                }
            }
        }
    }

    private void insertEmoteSuggestion(String code) {
        if (compactInput == null || code == null) {
            return;
        }
        Editable editable = compactInput.getText();
        int start = suggestionTokenStart;
        if (start < 0 || start > editable.length()) {
            start = editable.length();
        }
        recordRecentEmote(code);
        editable.replace(start, editable.length(), code + " ");
        compactInput.setSelection(editable.length());
        updateEmoteSuggestions();
    }

    private void setupSwipeGestures() {
        attachSwipeGesture(chatHeader, -1);
        attachSwipeGesture(followingHeader, 1);
    }

    // Vertical swipe on a panel header: swipe up on Chat switches to Following, swipe down on
    // Following switches back to Chat.
    private void attachSwipeGesture(View target, final int direction) {
        if (target == null) {
            return;
        }
        final float[] startX = new float[1];
        final float[] startY = new float[1];
        final long[] startTime = new long[1];
        target.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        startX[0] = e.getRawX();
                        startY[0] = e.getRawY();
                        startTime[0] = System.currentTimeMillis();
                        return true;
                    case MotionEvent.ACTION_UP: {
                        float dx = e.getRawX() - startX[0];
                        float dy = e.getRawY() - startY[0];
                        long dt = System.currentTimeMillis() - startTime[0];
                        float threshold = UiKit.dpi(MainActivity.this, 36);
                        if (dt < 900L && Math.abs(dy) >= threshold && Math.abs(dy) > Math.abs(dx) * 1.2f) {
                            if (direction < 0 && dy < 0) {
                                switchPanels();
                            } else if (direction > 0 && dy > 0) {
                                switchPanels();
                            }
                        }
                        return true;
                    }
                    default:
                        return true;
                }
            }
        });
    }

    private void setupVideoPinch() {
        videoScaleDetector = new ScaleGestureDetector(this, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScaleBegin(ScaleGestureDetector detector) {
                if (!videoPinchTracking) {
                    return false;
                }
                videoPinchProgress = 1f;
                videoPinchTriggered = false;
                return true;
            }

            @Override
            public boolean onScale(ScaleGestureDetector detector) {
                if (!videoPinchTracking || videoPinchTriggered) {
                    return true;
                }
                videoPinchProgress *= detector.getScaleFactor();
                if (videoPinchProgress >= VIDEO_PINCH_IN_THRESHOLD) {
                    videoPinchTriggered = true;
                    // Zoom in is only enabled in fullscreen (blurred bars) and switches to stretched view.
                    if (hiddenMode == 1) {
                        maximizeVideo();
                    }
                } else if (videoPinchProgress <= VIDEO_PINCH_OUT_THRESHOLD) {
                    videoPinchTriggered = true;
                    // Zoom out is only enabled in stretched view and switches back to fullscreen.
                    if (hiddenMode == 2) {
                        fitVideo();
                    }
                }
                return true;
            }
        });
        videoScaleDetector.setQuickScaleEnabled(false);
    }

    private void setupResizeGrip() {
        panelResizeGrip = new View(this);
        panelResizeGrip.setBackgroundResource(R.drawable.bg_resize_grip);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(1, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.TOP | Gravity.END);
        root.addView(panelResizeGrip, lp);
        panelResizeGrip.setVisibility(View.GONE);
        panelResizeGrip.setElevation(UiKit.dpi(this, 24));
        panelResizeGrip.setOnTouchListener(new View.OnTouchListener() {
            float downX;
            int startWidth;
            boolean dragFollowing;
            @Override
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        hidePanelDragHint();
                        downX = e.getRawX();
                        startWidth = panelWidthPx;
                        dragFollowing = followingOpen && !chatOpen;
                        return true;
                    case MotionEvent.ACTION_MOVE: {
                        int dx = Math.round(e.getRawX() - downX);
                        int desired = startWidth - dx;
                        int clamped = clampLandscapePanelWidth(desired, lastRootWidth, lastRootHeight);
                        if (clamped != panelWidthPx && lastRootWidth > 0 && lastRootHeight > 0) {
                            panelWidthPx = clamped;
                            int dp = Math.max(1, Math.round(clamped / getResources().getDisplayMetrics().density));
                            if (dragFollowing) {
                                followingPanelWidthDp = dp;
                            } else {
                                chatPanelWidthDp = dp;
                            }
                            applyMetrics(lastRootWidth, lastRootHeight);
                        }
                        return true;
                    }
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        return true;
                    default:
                        return false;
                }
            }
        });
        panelDragHint = createGestureHint(GestureHintView.Mode.DRAG_RESIZE);
        dragSwipeRightHint = createGestureHint(GestureHintView.Mode.SWIPE_RIGHT);
        landscapeSwipeHint = createGestureHint(GestureHintView.Mode.SWIPE_UP_ROTATE);
        portraitSwipeHint = createGestureHint(GestureHintView.Mode.SWIPE_UP_FOLLOWING);
    }

    private GestureHintView createGestureHint(GestureHintView.Mode mode) {
        GestureHintView view = new GestureHintView(this);
        view.setMode(mode);
        view.setVisibility(View.GONE);
        view.setAccentColor(accentColor);
        view.setClickable(false);
        view.setFocusable(false);
        view.setElevation(UiKit.dp(this, 48));
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        root.addView(view, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return view;
    }

    private int minimumLandscapePanelWidth(int widthPx, int heightPx) {
        if (widthPx <= 0) {
            return UiKit.dpi(this, 140);
        }
        int h = heightPx > 0 ? heightPx : Math.round(widthPx * 9f / 16f);
        int videoContentW = Math.min(widthPx, Math.round(h * 16f / 9f));
        int strip = Math.max(0, widthPx - videoContentW);
        return Math.max(UiKit.dpi(this, 140), strip);
    }

    private int defaultLandscapePanelWidth(int widthPx, int heightPx, boolean followingPanel) {
        // Following defaults fully dragged to the right (minimum allowed width).
        if (followingPanel) {
            return minimumLandscapePanelWidth(widthPx, heightPx);
        }
        // Chat default matches the screenshot baseline plus another 1.5 cm of width.
        int base = Math.min(UiKit.dpi(this, 252), Math.round(widthPx * 0.31f));
        return base + physicalPxForCm(1.5f);
    }

    private int physicalPxForCm(float cm) {
        float xdpi = getResources().getDisplayMetrics().xdpi;
        if (!(xdpi > 0f)) {
            xdpi = 160f * getResources().getDisplayMetrics().density;
        }
        return Math.round(cm / 2.54f * xdpi);
    }

    private int clampLandscapePanelWidth(int desired, int widthPx, int heightPx) {
        if (widthPx <= 0) {
            return Math.max(1, desired);
        }
        int minW = minimumLandscapePanelWidth(widthPx, heightPx);
        int maxW = Math.max(minW, widthPx - UiKit.dpi(this, 96));
        return Math.max(minW, Math.min(maxW, desired));
    }

    private void setupLayoutMetrics() {
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                int ime;
                if (Build.VERSION.SDK_INT >= 30) {
                    ime = insets.getInsets(WindowInsets.Type.ime()).bottom;
                } else {
                    ime = insets.getSystemWindowInsetBottom();
                }
                applyImeInset(ime);
                if (Build.VERSION.SDK_INT >= 30) {
                    return WindowInsets.CONSUMED;
                }
                return insets.consumeSystemWindowInsets();
            }
        });
        root.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int left, int top, int right, int bottom, int oldLeft, int oldTop, int oldRight, int oldBottom) {
                int w = right - left;
                int h = bottom - top;
                if (w > 0 && h > 0 && (w != lastRootWidth || h != lastRootHeight)) {
                    lastRootWidth = w;
                    lastRootHeight = h;
                    applyMetrics(w, h);
                }
            }
        });
        root.post(new Runnable() {
            @Override
            public void run() {
                int w = root.getWidth();
                int h = root.getHeight();
                if (w > 0 && h > 0 && (w != lastRootWidth || h != lastRootHeight)) {
                    lastRootWidth = w;
                    lastRootHeight = h;
                    applyMetrics(w, h);
                }
                root.requestApplyInsets();
            }
        });
    }

    private void applyImeInset(int imePx) {
        if (imePx == imeInsetPx) {
            return;
        }
        boolean wasImeOpen = imeInsetPx > 0;
        imeInsetPx = Math.max(0, imePx);
        if (wasImeOpen && imeInsetPx == 0 && portraitChatInputOpen) {
            portraitChatInputOpen = false;
            imeObservedVisible = false;
            mainHandler.removeCallbacks(imeWatchRunnable);
            if (compactInput != null) {
                compactInput.clearFocus();
            }
        }
        if (lastRootWidth > 0 && lastRootHeight > 0) {
            applyMetrics(lastRootWidth, lastRootHeight);
        }
        if (imeInsetPx > 0 && portraitChatInputOpen && chatOpen) {
            scrollChatToBottom();
        }
        if (imeInsetPx > 0 || isSpeechUiActive()) {
            // Gboard/some OEM keyboards (and speech recognition) can reveal the status bar;
            // keep the system bars hidden while the keyboard or speech UI is active.
            hideSystemBarsNow();
            startImmersiveKeeper();
        } else {
            stopImmersiveKeeper();
            enterImmersive();
        }
    }

    private void applyMetrics(int widthPx, int heightPx) {
        if (heightPx <= 0) {
            heightPx = Math.max(1, root.getHeight());
        }
        landscape = widthPx > heightPx;
        updatePipParams();
        if (inAppPipMode) {
            layoutInAppPip(widthPx, heightPx);
            return;
        }
        updateVideoCornerMask(0, 0);
        if (pipMode) {
            if (landingMode) {
                if (landingPage != null) {
                    landingPage.setVisibility(View.VISIBLE);
                }
                return;
            }
            if (webView != null) {
                FrameLayout.LayoutParams wlp = (FrameLayout.LayoutParams) webView.getLayoutParams();
                wlp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                wlp.height = ViewGroup.LayoutParams.MATCH_PARENT;
                wlp.gravity = Gravity.TOP | Gravity.START;
                wlp.topMargin = 0;
                wlp.bottomMargin = 0;
                webView.setLayoutParams(wlp);
            }
            hideBarsForPip();
            hideLandscapeSwipeHint();
            hidePortraitSwipeHint();
                return;
        }
        // Landscape keeps the 24sp header titles; portrait fits them to the largest size that
        // still fits the existing title space without moving the action buttons or other rows.
        float headerTitleSp = 24f;
        if (chatTitle != null) {
            chatTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, headerTitleSp);
        }
        if (followingTitle != null) {
            followingTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, headerTitleSp);
        }
        if (chatLive != null) {
            chatLive.setTextSize(TypedValue.COMPLEX_UNIT_SP, HEADER_LIVE_SIZE_SP);
        }
        if (followingLive != null) {
            followingLive.setTextSize(TypedValue.COMPLEX_UNIT_SP, HEADER_LIVE_SIZE_SP);
        }
        applyHeaderTitles(landscape);
        boolean orientationChanged = !hasAppliedOrientation || lastAppliedLandscape != landscape;
        if (orientationChanged) {
            rebuildStreamHeader(chatHeader, chatCategory, chatTitle, chatLive,
                    chatLandscapeActions, chatLandscapeTimer, landscape);
            rebuildStreamHeader(followingHeader, followingCategory, followingTitle, followingLive,
                    followingLandscapeActions, followingLandscapeTimer, landscape);
            resetVideoPaneButtonsJs();
        }
        int fitWidth = widthPx;
        if (landscape) {
            boolean fitFollowing = orientationChanged ? landscape : (followingOpen && !chatOpen);
            int defaultW = defaultLandscapePanelWidth(widthPx, heightPx, fitFollowing);
            int savedDp = fitFollowing ? followingPanelWidthDp : chatPanelWidthDp;
            if (savedDp > 0) {
                defaultW = UiKit.dpi(this, savedDp);
            }
            fitWidth = clampLandscapePanelWidth(defaultW, widthPx, heightPx);
        }
        fitHeaderTitles(fitWidth, landscape);
        // The three-dot chat settings menu is enabled only in portrait mode.
        if (chatMenuButton != null) {
            chatMenuButton.setVisibility(landscape ? View.GONE : View.VISIBLE);
        }
        if (followingRefresh != null) {
            followingRefresh.setVisibility(landscape ? View.GONE : View.VISIBLE);
        }
        applyLiveLabels();
        updateHeaderCategoryLabels();
        applyInputBarMetrics(landscape);
        hasAppliedOrientation = true;
        lastAppliedLandscape = landscape;
        if (portraitFooter != null) {
            portraitFooter.setVisibility(View.GONE);
        }
        if (portraitHeader != null) {
            portraitHeader.setVisibility(View.GONE);
        }
        // Extra upper spacing inside the text chat box; Following keeps its 6dp top/bottom spacing.
        int listPad = UiKit.dpi(this, 6);
        int chatListPad = UiKit.dpi(this, 14);
        setViewPaddingTop(chatList, chatListPad);
        if (followingList != null
                && (followingList.getPaddingTop() != listPad || followingList.getPaddingBottom() != listPad)) {
            followingList.setPadding(followingList.getPaddingLeft(), listPad,
                    followingList.getPaddingRight(), listPad);
        }
        if (orientationChanged || (!landscape && hiddenMode != 0)) {
            // Portrait defaults to Chat; landscape defaults to Following. Rotating resets hidden
            // fullscreen/zoomed modes back to the orientation's default panel.
            hiddenMode = 0;
            boolean showFollowing = landscape;
            chatOpen = !showFollowing;
            followingOpen = showFollowing;
            saveActivePanel(showFollowing ? "following" : "chat");
            if (!chatOpen && compactInput != null) {
                compactInput.clearFocus();
                UiKit.hideKeyboard(this, compactInput);
            }
            boolean showPlayerPanels = !landingMode && !pipMode;
            if (chatPanel != null) {
                chatPanel.setVisibility(showPlayerPanels && chatOpen ? View.VISIBLE : View.GONE);
            }
            if (followingPanel != null) {
                followingPanel.setVisibility(showPlayerPanels && followingOpen ? View.VISIBLE : View.GONE);
            }
            if (compactBar != null) {
                // Landscape has no chat input box; only portrait shows it after tapping SPECTRUM.
                compactBar.setVisibility(showPlayerPanels && !landscape && chatOpen
                        && portraitChatInputOpen ? View.VISIBLE : View.GONE);
            }
            if (compactBarBlur != null) {
                compactBarBlur.setVisibility(showPlayerPanels && chatOpen && !landscape
                        && portraitChatInputOpen ? View.VISIBLE : View.GONE);
            }
            if (!chatOpen) {
                hideEmotePicker();
            }
            updateFollowingFooter();
            updateMaximizedMode();
        }
        if (loginMode) {
            setPortraitStreamBarVisible(false);
            setVideoBlockedOverlayLayout(widthPx, heightPx, false, 0);
            FrameLayout.LayoutParams wlp = (FrameLayout.LayoutParams) webView.getLayoutParams();
            wlp.width = ViewGroup.LayoutParams.MATCH_PARENT;
            wlp.height = ViewGroup.LayoutParams.MATCH_PARENT;
            wlp.gravity = Gravity.TOP | Gravity.START;
            wlp.topMargin = 0;
            wlp.bottomMargin = 0;
            webView.setLayoutParams(wlp);
            updateResizeGrip();
            updatePanelSeamMask();
            hideLandscapeSwipeHint();
            hidePortraitSwipeHint();
                return;
        }
        if (hiddenMode != 0) {
            // Fit / maximized mode: the WebView covers the whole screen in both orientations.
            setPortraitStreamBarVisible(false);
            setVideoBlockedOverlayLayout(widthPx, heightPx, false, 0);
            FrameLayout.LayoutParams wlp = (FrameLayout.LayoutParams) webView.getLayoutParams();
            wlp.width = ViewGroup.LayoutParams.MATCH_PARENT;
            wlp.height = ViewGroup.LayoutParams.MATCH_PARENT;
            wlp.gravity = Gravity.TOP | Gravity.START;
            wlp.topMargin = 0;
            wlp.bottomMargin = 0;
            webView.setLayoutParams(wlp);
            updateResizeGrip();
            updatePanelSeamMask();
            updatePlayerPanelWidth();
            hidePortraitSwipeHint();
            if (hiddenMode == 1) {
                updateLandscapeSwipeHint(orientationChanged);
            } else {
                hideLandscapeSwipeHint();
                landscapeHintContext = "";
            }
                return;
        }
        if (landscape) {
            // Landscape: fullscreen video with a full-height overlay panel flush to the right edge.
            setPortraitStreamBarVisible(false);
            setVideoBlockedOverlayLayout(widthPx, heightPx, false, 0);
            FrameLayout.LayoutParams wlp = (FrameLayout.LayoutParams) webView.getLayoutParams();
            wlp.width = ViewGroup.LayoutParams.MATCH_PARENT;
            wlp.height = ViewGroup.LayoutParams.MATCH_PARENT;
            wlp.gravity = Gravity.TOP | Gravity.START;
            wlp.topMargin = 0;
            wlp.bottomMargin = 0;
            webView.setLayoutParams(wlp);

            boolean followingPanelActive = followingOpen && !chatOpen;
            int defaultW = defaultLandscapePanelWidth(widthPx, heightPx, followingPanelActive);
            int savedPanelDp = followingPanelActive ? followingPanelWidthDp : chatPanelWidthDp;
            if (savedPanelDp > 0) {
                defaultW = UiKit.dpi(this, savedPanelDp);
            }
            int panelWidth = clampLandscapePanelWidth(defaultW, widthPx, heightPx);
            panelWidthPx = panelWidth;
            panelMarginEndPx = 0;
            panelTopMarginPx = 0;
            panelBottomMarginPx = imeInsetPx;

            FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) followingPanel.getLayoutParams();
            flp.width = panelWidth;
            flp.height = ViewGroup.LayoutParams.MATCH_PARENT;
            flp.gravity = Gravity.TOP | Gravity.END;
            flp.topMargin = 0;
            flp.rightMargin = 0;
            flp.bottomMargin = imeInsetPx;
            followingPanel.setLayoutParams(flp);
            FrameLayout.LayoutParams clp = (FrameLayout.LayoutParams) chatPanel.getLayoutParams();
            clp.width = panelWidth;
            clp.height = ViewGroup.LayoutParams.MATCH_PARENT;
            clp.gravity = Gravity.TOP | Gravity.END;
            clp.topMargin = 0;
            clp.rightMargin = 0;
            clp.bottomMargin = imeInsetPx;
            chatPanel.setLayoutParams(clp);

            chatPanel.setBackground(makePanelBackground(roundedSplitEnabled));
            followingPanel.setBackground(makePanelBackground(roundedSplitEnabled));
            chatPanel.setClipToOutline(roundedSplitEnabled);
            followingPanel.setClipToOutline(roundedSplitEnabled);
            chatHeader.setBackground(newPortraitMiddleBarBackground());
            followingHeader.setBackground(newPortraitMiddleBarBackground());
            chatHeader.setVisibility(View.VISIBLE);
            chatHeaderDivider.setVisibility(View.GONE);
            followingHeader.setVisibility(View.VISIBLE);
            followingHeaderDivider.setVisibility(View.GONE);
        } else {
            // Portrait: optional Spectrum header, then 16:9 video, then the active panel.
            int headerHeight = portraitHeaderHeightPx();
            if (portraitHeader != null) {
                portraitHeader.setVisibility(headerHeight > 0 ? View.VISIBLE : View.GONE);
            }
            int videoHeight = Math.max(UiKit.dpi(this, 120),
                    Math.min(heightPx - headerHeight, Math.round(widthPx * 9f / 16f)));
            int videoTop = headerHeight;
            int panelGap = 0;
            FrameLayout.LayoutParams wlp = (FrameLayout.LayoutParams) webView.getLayoutParams();
            wlp.width = ViewGroup.LayoutParams.MATCH_PARENT;
            wlp.height = videoHeight;
            wlp.gravity = Gravity.TOP | Gravity.START;
            wlp.topMargin = videoTop;
            wlp.bottomMargin = 0;
            webView.setLayoutParams(wlp);
            setVideoBlockedOverlayLayout(widthPx, heightPx, true, videoHeight);

            int portraitFooterHeight = portraitFooterHeightPx();
            if (portraitFooter != null) {
                portraitFooter.setVisibility(portraitFooterHeight > 0 ? View.VISIBLE : View.GONE);
            }
            panelWidthPx = widthPx;
            panelMarginEndPx = 0;
            panelTopMarginPx = videoTop + videoHeight + panelGap;
            panelBottomMarginPx = imeInsetPx + portraitFooterHeight;
            updateVideoCornerMask(videoTop, videoHeight);

            FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) followingPanel.getLayoutParams();
            flp.width = ViewGroup.LayoutParams.MATCH_PARENT;
            flp.height = ViewGroup.LayoutParams.MATCH_PARENT;
            flp.gravity = Gravity.TOP | Gravity.START;
            flp.topMargin = panelTopMarginPx;
            flp.leftMargin = 0;
            flp.rightMargin = 0;
            flp.bottomMargin = imeInsetPx + portraitFooterHeight;
            followingPanel.setLayoutParams(flp);
            FrameLayout.LayoutParams clp = (FrameLayout.LayoutParams) chatPanel.getLayoutParams();
            clp.width = ViewGroup.LayoutParams.MATCH_PARENT;
            clp.height = ViewGroup.LayoutParams.MATCH_PARENT;
            clp.gravity = Gravity.TOP | Gravity.START;
            clp.topMargin = panelTopMarginPx;
            clp.leftMargin = 0;
            clp.rightMargin = 0;
            clp.bottomMargin = imeInsetPx + portraitFooterHeight;
            chatPanel.setLayoutParams(clp);

            // Portrait: flat chat box with square corners, colored by the portrait opacity
            // setting (black at 100%, #0E0E10 at 0%). Middle bars always fill with #0E0E10.
            chatPanel.setBackgroundColor(portraitChromeFillColor());
            followingPanel.setBackgroundColor(portraitChromeFillColor());
            chatPanel.setClipToOutline(false);
            followingPanel.setClipToOutline(false);
            chatHeader.setBackground(newPortraitMiddleBarBackground());
            followingHeader.setBackground(newPortraitMiddleBarBackground());
            chatHeader.setVisibility(View.VISIBLE);
            chatHeaderDivider.setVisibility(View.GONE);
            followingHeader.setVisibility(View.VISIBLE);
            followingHeaderDivider.setVisibility(View.GONE);
        }

        updateResizeGrip();
        updatePanelSeamMask();
        updatePlayerPanelWidth();
        int panelWidthForTitle = landscape ? panelWidthPx : widthPx;
        int maxTitleWidth = Math.max(UiKit.dpi(this, 80), Math.round(panelWidthForTitle * 0.65f));
        if (chatCategory != null) {
            chatCategory.setMaxWidth(maxTitleWidth);
        }
        if (followingCategory != null) {
            followingCategory.setMaxWidth(maxTitleWidth);
        }
        updatePortraitStreamBar();
        updateChatPausedButton();
        updateSpeechContainerPosition();
        updateLandscapeSwipeHint(orientationChanged);
        updatePortraitSwipeHint();
        maybeShowSpectrumHint();
    }

    private void applyHeaderTitles(boolean isLandscape) {
        if (chatTitle != null) {
            // Both orientations use the same LIVE CHAT style: LIVE in the accent colour, CHAT white.
            SpannableString title = new SpannableString("LIVE CHAT");
            title.setSpan(new ForegroundColorSpan(accentColor), 0, 4, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            title.setSpan(new ForegroundColorSpan(Color.WHITE), 4, title.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            chatTitle.setText(title);
        }
        if (followingTitle != null) {
            if (isLandscape) {
                followingTitle.setText("FOLLOWING");
                followingTitle.setTextColor(COLOR_TEXT);
            } else {
                SpannableString title = new SpannableString("FOLLOWED CHANNELS");
                title.setSpan(new ForegroundColorSpan(accentColor), 0, 8, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                title.setSpan(new ForegroundColorSpan(Color.WHITE), 8, title.length(),
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                followingTitle.setText(title);
            }
        }
    }

    private static void detachFromParent(View view) {
        if (view == null) {
            return;
        }
        ViewParent parent = view.getParent();
        if (parent instanceof ViewGroup) {
            ((ViewGroup) parent).removeView(view);
        }
    }

    private void rebuildStreamHeader(LinearLayout header, TextView category, TextView title,
                                     TextView live, LinearLayout actions, TextView timer,
                                     boolean isLandscape) {
        if (header == null || category == null || title == null) {
            return;
        }
        detachFromParent(category);
        detachFromParent(title);
        detachFromParent(live);
        detachFromParent(actions);
        detachFromParent(timer);
        header.removeAllViews();
        if (isLandscape) {
            header.setBackground(newPortraitMiddleBarBackground());
            header.setPadding(header.getPaddingLeft(), header.getPaddingTop(),
                    header.getPaddingRight(), UiKit.dpi(this, 8));
            // Landscape uses the same heading-first order as portrait: title on top, watch/live
            // counter directly underneath.
            LinearLayout titleRow = new LinearLayout(this);
            titleRow.setOrientation(LinearLayout.HORIZONTAL);
            titleRow.setGravity(Gravity.CENTER_VERTICAL);
            title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            title.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            titleRow.addView(title);
            if (actions != null) {
                actions.setLayoutParams(new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                actions.setGravity(Gravity.END);
                actions.setTranslationX(0f);
                actions.setTranslationY(0f);
                titleRow.addView(actions);
            }
            header.addView(titleRow, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            if (live != null) {
                LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                llp.topMargin = UiKit.dpi(this, 2);
                live.setLayoutParams(llp);
                live.setGravity(Gravity.START);
                header.addView(live);
            }
            return;
        }

        // Portrait design: heading + action buttons on the top row, watching count below,
        // stream title left + uptime counter right on the bottom row.
        header.setBackground(newPortraitMiddleBarBackground());
        header.setClipToOutline(false);
        header.setPadding(header.getPaddingLeft(), header.getPaddingTop(),
                header.getPaddingRight(), UiKit.dpi(this, 8));
        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        title.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        topRow.addView(title);
        if (actions != null) {
            actions.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            actions.setGravity(Gravity.END);
            // Original centered position in the middle bar.
            actions.setTranslationX(0f);
            actions.setTranslationY(0f);
            topRow.addView(actions);
        }
        header.addView(topRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (live != null) {
            LinearLayout.LayoutParams liveLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            liveLp.topMargin = UiKit.dpi(this, 1);
            live.setLayoutParams(liveLp);
            live.setGravity(Gravity.START);
            header.addView(live);
        }

        LinearLayout bottomRow = new LinearLayout(this);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);
        bottomRow.setGravity(Gravity.END | Gravity.BOTTOM);
        category.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        category.setGravity(Gravity.START | Gravity.BOTTOM);
        bottomRow.addView(category);
        if (timer != null) {
            LinearLayout.LayoutParams timerLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            timerLp.leftMargin = UiKit.dpi(this, 8);
            timerLp.topMargin = UiKit.dpi(this, 2);
            timer.setLayoutParams(timerLp);
            timer.setGravity(Gravity.END | Gravity.BOTTOM);
            bottomRow.addView(timer);
        }
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = UiKit.dpi(this, 1);
        header.addView(bottomRow, rowLp);
    }

    private float measurePortraitHeaderMaxSize(TextView title, LinearLayout actions,
                                               int innerWidthPx, boolean isLandscape) {
        if (title == null) {
            return PORTRAIT_HEADER_MAX_TEXT_SP;
        }
        ViewParent parent = title.getParent();
        LinearLayout topRow = parent instanceof LinearLayout ? (LinearLayout) parent : null;
        int unspecified = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        int actionsWidth = 0;
        int actionsHeight = 0;
        // Landscape header actions are hidden; only portrait reserves pill width.
        if (!isLandscape && actions != null) {
            actions.measure(unspecified, unspecified);
            actionsWidth = actions.getMeasuredWidth();
            actionsHeight = actions.getMeasuredHeight();
        }
        int availableWidth = Math.max(1, innerWidthPx - actionsWidth);

        // Measure the current 24sp title and the action row so the title row can keep its exact
        // height while the title itself grows. Nothing outside the title is moved or resized.
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, PORTRAIT_HEADER_BASE_TEXT_SP);
        title.setIncludeFontPadding(true);
        title.setLetterSpacing(0.02f);
        title.setSingleLine(false);
        title.measure(View.MeasureSpec.makeMeasureSpec(availableWidth, View.MeasureSpec.EXACTLY), unspecified);
        int baseTitleHeight = title.getMeasuredHeight();
        int rowHeight = Math.max(baseTitleHeight, actionsHeight);
        if (rowHeight <= 0) {
            rowHeight = UiKit.dpi(this, 32);
        }
        ViewGroup.LayoutParams titleLp = title.getLayoutParams();
        if (titleLp != null) {
            titleLp.height = rowHeight;
            title.setLayoutParams(titleLp);
        }
        if (topRow != null) {
            ViewGroup.LayoutParams rowLp = topRow.getLayoutParams();
            if (rowLp != null) {
                rowLp.height = rowHeight;
                topRow.setLayoutParams(rowLp);
            }
        }

        // Fit the title on one line inside its existing width and fixed row height. Tracking is
        // tightened to 0 so the type can reach the largest possible size without touching pills.
        title.setIncludeFontPadding(false);
        title.setLetterSpacing(0f);
        title.setSingleLine(true);
        title.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        String text = title.getText() == null ? "" : title.getText().toString();
        float maxWidth = Math.max(1f, availableWidth - UiKit.dp(this, 0.5f));
        float maxHeight = Math.max(1f, rowHeight - UiKit.dp(this, 0.5f));
        float chosenSp = PORTRAIT_HEADER_MIN_TEXT_SP;
        for (float sp = PORTRAIT_HEADER_MAX_TEXT_SP;
             sp >= PORTRAIT_HEADER_MIN_TEXT_SP - 0.001f; sp -= 0.5f) {
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
            Paint.FontMetrics fm = title.getPaint().getFontMetrics();
            float textHeight = fm.descent - fm.ascent;
            float textWidth = title.getPaint().measureText(text);
            if (textWidth <= maxWidth && textHeight <= maxHeight) {
                chosenSp = sp;
                break;
            }
        }
        return chosenSp;
    }

    private void fitHeaderTitles(int widthPx, boolean isLandscape) {
        if (chatTitle == null || followingTitle == null) {
            return;
        }
        int innerWidth = widthPx;
        if (chatHeader != null) {
            innerWidth -= chatHeader.getPaddingLeft() + chatHeader.getPaddingRight();
        }
        if (innerWidth <= 0) {
            innerWidth = Math.max(1, lastRootWidth - UiKit.dpi(this, 30));
        }
        float chatMax = measurePortraitHeaderMaxSize(chatTitle, chatLandscapeActions, innerWidth, isLandscape);
        float followingMax = measurePortraitHeaderMaxSize(followingTitle, followingLandscapeActions, innerWidth, isLandscape);
        float chosenSp = Math.min(chatMax, followingMax);
        chosenSp = Math.max(PORTRAIT_HEADER_MIN_TEXT_SP,
                Math.min(PORTRAIT_HEADER_MAX_TEXT_SP, chosenSp));
        chatTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, chosenSp);
        followingTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, chosenSp);
    }

    private void applyInputBarMetrics(boolean isLandscape) {
        // Landscape uses the exact same input-box size as portrait (including the floating pill).
        float scale = 1.22f;
        int h = Math.round(UiKit.dp(this, 38f * scale));
        int margin = UiKit.dpi(this, 10);
        int marginStart = margin;
        int marginTop = margin;
        int marginEnd = 0;
        float sp = 14f * scale;
        int icon = Math.round(UiKit.dp(this, 28f * scale));
        int startPad = Math.round(UiKit.dp(this, 10f * scale));
        // Chat text sits further right inside the input box (14dp box padding).
        styleInputBox(chatInputBox, h, marginStart, marginTop, marginEnd,
                UiKit.dpi(this, 14), Math.round(UiKit.dp(this, 6f * scale)));
        styleInputBox(followingInputBox, h, marginStart, marginTop, marginEnd,
                startPad, Math.round(UiKit.dp(this, 10f * scale)));
        if (!isLandscape) {
            // Portrait chat input: borderless inside the frosted box; icons restored.
            if (chatInputBox != null) chatInputBox.setBackground(null);
            if (followingInputBox != null) followingInputBox.setBackground(null);
            if (chatBackButton != null) chatBackButton.setBackground(null);
            if (followingBackButton != null) followingBackButton.setBackground(null);
            if (compactInput != null) {
                compactInput.setTextColor(Color.WHITE);
                compactInput.setHintTextColor(0xFF7C7C88);
            }
            if (emoteButton != null) emoteButton.setVisibility(View.VISIBLE);
        } else {
            if (chatInputBox != null) chatInputBox.setBackground(newAccentInputBackground());
            if (followingInputBox != null) followingInputBox.setBackground(newAccentInputBackground());
            if (chatBackButton != null) chatBackButton.setBackground(newAccentInputBackground());
            if (followingBackButton != null) followingBackButton.setBackground(newAccentInputBackground());
            if (compactInput != null) {
                compactInput.setTextColor(COLOR_TEXT);
                compactInput.setHintTextColor(0xFF7C7C88);
            }
            if (emoteButton != null) emoteButton.setVisibility(View.VISIBLE);
        }
        if (compactInput != null) {
            compactInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        }
        if (followingChannelInput != null) {
            followingChannelInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        }
        sizeInputIcon(emoteButton, icon);
        sizeInputIcon(chatMenuButton, icon);
        styleHomeButton(chatBackButton, View.GONE, scale, h, margin);
        styleHomeButton(followingBackButton, isLandscape ? View.GONE : View.VISIBLE, scale, h, margin);
        if (emotePickerPanel != null) {
            int pickerH = UiKit.dpi(this, isLandscape ? 212 : 300);
            ViewGroup.LayoutParams elp = emotePickerPanel.getLayoutParams();
            if (elp != null && elp.height != pickerH) {
                elp.height = pickerH;
                emotePickerPanel.setLayoutParams(elp);
            }
        }
        applyFloatingInputBars(isLandscape);
    }

    private void styleHomeButton(TextView btn, int visibility, float scale, int heightPx, int marginPx) {
        if (btn == null) {
            return;
        }
        btn.setVisibility(visibility);
        ViewGroup.LayoutParams raw = btn.getLayoutParams();
        if (raw instanceof LinearLayout.LayoutParams) {
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) raw;
            int wantLeft = Math.round(UiKit.dp(this, 8f * scale));
            if (lp.height != heightPx || lp.leftMargin != wantLeft
                    || lp.topMargin != marginPx || lp.rightMargin != marginPx
                    || lp.bottomMargin != marginPx) {
                lp.width = ViewGroup.LayoutParams.WRAP_CONTENT;
                lp.height = heightPx;
                lp.leftMargin = wantLeft;
                lp.topMargin = marginPx;
                lp.rightMargin = marginPx;
                lp.bottomMargin = marginPx;
                btn.setLayoutParams(lp);
            }
        }
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f * scale);
        int padH = Math.round(UiKit.dp(this, 12f * scale));
        btn.setPadding(padH, 0, padH, 0);
        btn.setMinWidth(Math.round(UiKit.dp(this, 64f * scale)));
    }

    private void styleInputBox(View box, int heightPx, int marginStart, int marginTop, int marginEnd,
                               int padStart, int padEnd) {
        if (box == null) {
            return;
        }
        ViewGroup.LayoutParams raw = box.getLayoutParams();
        if (raw instanceof LinearLayout.LayoutParams) {
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) raw;
            if (lp.height != heightPx || lp.leftMargin != marginStart || lp.rightMargin != marginEnd
                    || lp.topMargin != marginTop || lp.bottomMargin != marginTop
                    || lp.width != 0 || lp.weight != 1f) {
                lp.width = 0;
                lp.weight = 1f;
                lp.height = heightPx;
                lp.leftMargin = marginStart;
                lp.topMargin = marginTop;
                lp.rightMargin = marginEnd;
                lp.bottomMargin = marginTop;
                box.setLayoutParams(lp);
            }
        }
        if (box.getPaddingLeft() != padStart || box.getPaddingRight() != padEnd) {
            box.setPadding(padStart, 0, padEnd, 0);
        }
    }

    private void sizeInputIcon(View iconView, int sizePx) {
        if (iconView == null) {
            return;
        }
        ViewGroup.LayoutParams raw = iconView.getLayoutParams();
        if (raw instanceof LinearLayout.LayoutParams) {
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) raw;
            if (lp.width != sizePx || lp.height != sizePx) {
                lp.width = sizePx;
                lp.height = sizePx;
                iconView.setLayoutParams(lp);
            }
        }
    }

    private void updateChatPausedButton() {
        if (chatPausedButton == null || chatPausedContainer == null) {
            return;
        }
        boolean show = chatPausedByUser && chatOpen && hiddenMode == 0 && !loginMode
                && !landingMode && !pipMode && !settingsPageOpen;
        if (!show) {
            if (chatPausedContainer.getVisibility() != View.GONE) {
                chatPausedContainer.setVisibility(View.GONE);
            }
            return;
        }
        int bottom = UiKit.dpi(this, 12);
        if (compactBar != null && compactBar.getVisibility() == View.VISIBLE) {
            int barH = compactBar.getHeight();
            if (barH <= 0) {
                barH = UiKit.dpi(this, 58);
            }
            int barBottomMargin = 0;
            ViewGroup.LayoutParams rawBarLp = compactBar.getLayoutParams();
            if (rawBarLp instanceof ViewGroup.MarginLayoutParams) {
                barBottomMargin = ((ViewGroup.MarginLayoutParams) rawBarLp).bottomMargin;
            }
            bottom += barH + barBottomMargin;
        }
        if (emotePickerOpen && emotePickerPanel != null && emotePickerPanel.getVisibility() == View.VISIBLE) {
            bottom += emotePickerPanel.getHeight();
        }
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) chatPausedContainer.getLayoutParams();
        if (lp != null && lp.bottomMargin != bottom) {
            lp.bottomMargin = bottom;
            chatPausedContainer.setLayoutParams(lp);
        }
        if (chatPausedContainer.getVisibility() != View.VISIBLE) {
            chatPausedContainer.setVisibility(View.VISIBLE);
        }
        chatPausedContainer.bringToFront();
    }

    private void setPortraitStreamBarVisible(boolean visible) {
        int vis = visible ? View.VISIBLE : View.GONE;
        if (chatLandscapeActions != null) {
            chatLandscapeActions.setVisibility(vis);
        }
        if (followingLandscapeActions != null) {
            followingLandscapeActions.setVisibility(vis);
        }
        if (chatLandscapeTimer != null) {
            chatLandscapeTimer.setVisibility(vis);
        }
        if (followingLandscapeTimer != null) {
            followingLandscapeTimer.setVisibility(vis);
        }
        if (landscapeVideoTimer != null) {
            landscapeVideoTimer.setVisibility(vis);
        }
    }

    private void setVideoBlockedOverlayLayout(int widthPx, int heightPx, boolean portraitVideo, int videoHeight) {
        if (videoBlockedOverlay == null) {
            return;
        }
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) videoBlockedOverlay.getLayoutParams();
        if (lp != null) {
            lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
            lp.height = portraitVideo ? videoHeight : ViewGroup.LayoutParams.MATCH_PARENT;
            lp.gravity = Gravity.TOP | Gravity.START;
            lp.topMargin = 0;
            lp.bottomMargin = 0;
            videoBlockedOverlay.setLayoutParams(lp);
        }
        videoBlockedOverlay.setVisibility(videoNetworkBlocked && !landingMode && !loginMode && !pipMode
                ? View.VISIBLE : View.GONE);
    }

    private void updatePortraitStreamBar() {
        boolean active = !loginMode && !landingMode && hiddenMode == 0 && !pipMode
                && (errorOverlay == null || errorOverlay.getVisibility() != View.VISIBLE);
        boolean showButtons = active && !landscape;
        if (chatLandscapeActions != null) {
            chatLandscapeActions.setVisibility(showButtons ? View.VISIBLE : View.GONE);
        }
        // Following view shows only its Follow/Unfollow button in portrait.
        if (followingLandscapeActions != null) {
            followingLandscapeActions.setVisibility(showButtons ? View.VISIBLE : View.GONE);
        }
        boolean showHeaderTimer = active && !landscape;
        if (chatLandscapeTimer != null) {
            chatLandscapeTimer.setVisibility(showHeaderTimer ? View.VISIBLE : View.GONE);
        }
        if (followingLandscapeTimer != null) {
            followingLandscapeTimer.setVisibility(showHeaderTimer ? View.VISIBLE : View.GONE);
        }
        boolean showVideoTimer = !loginMode && !landingMode && !pipMode && landscape
                && (errorOverlay == null || errorOverlay.getVisibility() != View.VISIBLE);
        if (landscapeVideoTimer != null) {
            landscapeVideoTimer.setVisibility(showVideoTimer ? View.VISIBLE : View.GONE);
        }
        boolean spectrumEnabled = active && chatOpen && !followingOpen;
        if (portraitFooterTextView != null) {
            portraitFooterTextView.setEnabled(spectrumEnabled);
            portraitFooterTextView.setClickable(spectrumEnabled);
            portraitFooterTextView.setFocusable(spectrumEnabled);
            portraitFooterTextView.setAlpha(spectrumEnabled ? 1f : 0.45f);
        }
        if (!active) {
            return;
        }
        if (showButtons) {
            String ch = currentChannel == null ? "" : currentChannel.toLowerCase(Locale.US);
            boolean following = isChannelFollowed(ch);
            boolean notifying = localNotifyChannels.contains(ch);
            int heartTint = following ? accentColorSoft : Color.WHITE;
            int bellTint = notifying ? accentColorSoft : Color.WHITE;
            for (int i = 0; i < streamFollowButtons.size(); i++) {
                TextView btn = streamFollowButtons.get(i);
                btn.setText(following ? "Unfollow" : "Follow");
                styleStreamButton(btn, R.drawable.ic_heart, false, heartTint, false);
            }
            for (int i = 0; i < streamNotifyButtons.size(); i++) {
                TextView btn = streamNotifyButtons.get(i);
                btn.setText("Notify");
                styleStreamButton(btn, R.drawable.ic_bell, false, bellTint, false);
            }
            for (int i = 0; i < streamSubscribeButtons.size(); i++) {
                TextView btn = streamSubscribeButtons.get(i);
                styleStreamButton(btn, 0, true, Color.WHITE, false);
            }
        }
        updateStreamUptimeLabel();
    }

    private void styleStreamButton(TextView btn, int iconRes, boolean primary, int iconTint, boolean compact) {
        btn.setTextColor(Color.WHITE);
        // Match the landing page pill buttons (Following / Discover / Clips).
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, compact ? 8f : 14f);
        int padH = UiKit.dpi(this, compact ? 4 : 15);
        int padV = UiKit.dpi(this, compact ? 0 : 8);
        btn.setPadding(padH, padV, padH, padV);
        // Inactive action buttons use the #1F1F23 dark-gray surface; Subscribe is purple.
        btn.setBackground(UiKit.roundBg(primary ? accentColor : LANDING_CARD_ALT, 18f, 0, 0, this));
        if (iconRes != 0) {
            try {
                Drawable d = getResources().getDrawable(iconRes, getTheme());
                int size = UiKit.dpi(this, compact ? 9 : 15);
                d.setBounds(0, 0, size, size);
                btn.setCompoundDrawables(d, null, null, null);
                btn.setCompoundDrawablePadding(UiKit.dpi(this, compact ? 2 : 4));
                btn.setCompoundDrawableTintList(ColorStateList.valueOf(iconTint));
            } catch (Exception ignored) {
            }
        }
        ViewGroup.LayoutParams raw = btn.getLayoutParams();
        if (raw instanceof LinearLayout.LayoutParams) {
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) raw;
            lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            lp.leftMargin = UiKit.dpi(this, compact ? 2 : 6);
            btn.setLayoutParams(lp);
        }
    }

    private CharSequence buildUptimeDisplay(String text, boolean live) {
        if (!live) {
            return text;
        }
        SpannableStringBuilder sb = new SpannableStringBuilder(text);
        if (text.startsWith("LIVE")) {
            sb.setSpan(new ForegroundColorSpan(accentColor), 0, 4, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            if (text.length() > 4) {
                sb.setSpan(new ForegroundColorSpan(Color.WHITE), 4, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        return sb;
    }

    private void updateStreamUptimeLabel() {
        String text;
        boolean live;
        if (activeLive && streamStartedAtMs > 0L) {
            long elapsedSec = Math.max(0L, (System.currentTimeMillis() - streamStartedAtMs) / 1000L);
            long h = elapsedSec / 3600L;
            long m = (elapsedSec % 3600L) / 60L;
            long s = elapsedSec % 60L;
            text = String.format(Locale.US, "LIVE %d:%02d:%02d", h, m, s);
            live = true;
        } else {
            live = activeLive;
            text = activeLive ? "LIVE --:--" : "OFFLINE";
        }
        CharSequence display = buildUptimeDisplay(text, live);
        for (int i = 0; i < streamUptimeTexts.size(); i++) {
            TextView tv = streamUptimeTexts.get(i);
            tv.setText(display);
            tv.setTextColor(live ? Color.WHITE : COLOR_MUTED);
        }
        for (int i = 0; i < landscapeUptimeTexts.size(); i++) {
            TextView tv = landscapeUptimeTexts.get(i);
            tv.setText(display);
            tv.setTextColor(live ? Color.WHITE : COLOR_MUTED);
        }
        if (landscapeVideoTimer != null) {
            landscapeVideoTimer.setText(display);
            landscapeVideoTimer.setTextColor(live ? Color.WHITE : COLOR_MUTED);
        }
        if (!landingMode && webView != null) {
            try {
                String js = "(function(){try{if(window.__ptpSetVideoUptime){window.__ptpSetVideoUptime("
                        + JSONObject.quote(text) + ");}}catch(e){}})();";
                webView.evaluateJavascript(js, null);
            } catch (Exception ignored) {
            }
        }
    }

    private static long parseStreamStartTime(String iso) {
        if (iso == null || iso.trim().isEmpty()) {
            return 0L;
        }
        String s = iso.trim();
        String[] patterns = new String[] {
                "yyyy-MM-dd'T'HH:mm:ss'Z'",
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                "yyyy-MM-dd'T'HH:mm:ssXXX"
        };
        for (String pattern : patterns) {
            try {
                SimpleDateFormat f = new SimpleDateFormat(pattern, Locale.US);
                f.setTimeZone(TimeZone.getTimeZone("UTC"));
                Date d = f.parse(s);
                if (d != null) {
                    return d.getTime();
                }
            } catch (Exception ignored) {
            }
        }
        return 0L;
    }

    private void loadChannelSet(String raw, Set<String> target) {
        target.clear();
        if (raw == null || raw.isEmpty()) {
            return;
        }
        for (String part : raw.split("\n")) {
            String v = UiKit.sanitizeChannel(part);
            if (!v.isEmpty()) {
                target.add(v);
            }
        }
    }

    private void saveChannelSet(String key, Set<String> values) {
        StringBuilder sb = new StringBuilder();
        for (String v : values) {
            if (v != null && !v.isEmpty()) {
                if (sb.length() > 0) {
                    sb.append('\n');
                }
                sb.append(v);
            }
        }
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(key, sb.toString()).apply();
    }

    private void updatePanelSeamMask() {
        if (seamMask == null) {
            return;
        }
        boolean show = landscape && hiddenMode == 0 && (chatOpen || followingOpen)
                && roundedSplitEnabled && !loginMode && panelWidthPx > 0
                && lastRootWidth > 0 && lastRootHeight > 0;
        if (!show) {
            seamMask.clearGeometry();
            seamMask.setVisibility(View.GONE);
            return;
        }
        float seamX = lastRootWidth - panelMarginEndPx - panelWidthPx;
        float top = panelTopMarginPx;
        float bottom = lastRootHeight - panelBottomMarginPx;
        seamMask.setGeometry(seamX, top, bottom, UiKit.dpi(this, 16));
        seamMask.setVisibility(View.VISIBLE);
    }

    private void setRoundedSplitEnabled(boolean enabled) {
        roundedSplitEnabled = enabled;
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(PREF_ROUNDED_SPLIT, enabled).apply();
        if (lastRootWidth > 0 && lastRootHeight > 0) {
            applyMetrics(lastRootWidth, lastRootHeight);
        }
    }

    // Preference-backed integration toggles for 7TV / BetterTTV / FrankerFaceZ (wired for the
    // future settings UI). Disabling an integration removes its emotes and badges immediately.
    private void setSevenTvEnabled(boolean enabled) {
        if (enable7tv == enabled) {
            return;
        }
        enable7tv = enabled;
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(PREF_ENABLE_7TV, enabled).apply();
        onIntegrationTogglesChanged();
    }

    private void setBttvEnabled(boolean enabled) {
        if (enableBttv == enabled) {
            return;
        }
        enableBttv = enabled;
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(PREF_ENABLE_BTTV, enabled).apply();
        onIntegrationTogglesChanged();
    }

    private void setFfzEnabled(boolean enabled) {
        if (enableFfz == enabled) {
            return;
        }
        enableFfz = enabled;
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(PREF_ENABLE_FFZ, enabled).apply();
        onIntegrationTogglesChanged();
    }

    private void onIntegrationTogglesChanged() {
        emoteUrls.clear();
        emoteCategories.clear();
        bttvBadgeUrls.clear();
        ffzBadgeUrls.clear();
        emotePickerCodes.clear();
        hideEmotePicker();
        renderAllChatRows();
        updateEmoteSuggestions();
        if (!landingMode) {
            loadChannelAssets(currentChannel);
        }
    }

    private void syncIntegrationPrefs() {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        boolean seven = prefs.getBoolean(PREF_ENABLE_7TV, true);
        boolean bttv = prefs.getBoolean(PREF_ENABLE_BTTV, true);
        boolean ffz = prefs.getBoolean(PREF_ENABLE_FFZ, true);
        if (seven != enable7tv || bttv != enableBttv || ffz != enableFfz) {
            enable7tv = seven;
            enableBttv = bttv;
            enableFfz = ffz;
            onIntegrationTogglesChanged();
        }
    }

    private void updateResizeGrip() {
        if (panelResizeGrip == null) {
            return;
        }
        boolean show = landscape && (chatOpen || followingOpen) && panelWidthPx > 0 && lastRootWidth > 0;
        if (!show) {
            panelResizeGrip.setVisibility(View.GONE);
            hidePanelDragHint();
            return;
        }
        // Wider invisible touch target (64dp) while the drawn grip line stays centered and thin.
        int gripW = UiKit.dpi(this, 64);
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) panelResizeGrip.getLayoutParams();
        lp.width = gripW;
        lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
        lp.gravity = Gravity.TOP | Gravity.END;
        lp.rightMargin = panelMarginEndPx + panelWidthPx - gripW / 2;
        lp.topMargin = panelTopMarginPx;
        lp.bottomMargin = panelBottomMarginPx + imeInsetPx;
        panelResizeGrip.setLayoutParams(lp);
        panelResizeGrip.setVisibility(View.VISIBLE);
        panelResizeGrip.bringToFront();
        updatePanelDragHint();
    }

    private RectF getLandscapeVideoContentRect() {
        int w = lastRootWidth > 0 ? lastRootWidth : (root != null ? root.getWidth() : 0);
        int h = lastRootHeight > 0 ? lastRootHeight : (root != null ? root.getHeight() : 0);
        if (w <= 0 || h <= 0) {
            return new RectF();
        }
        int vw;
        int vh;
        if (w * 9 > h * 16) {
            vh = h;
            vw = Math.round(h * 16f / 9f);
        } else {
            vw = w;
            vh = Math.round(w * 9f / 16f);
        }
        float left = (w - vw) / 2f;
        float top = (h - vh) / 2f;
        return new RectF(left, top, left + vw, top + vh);
    }

    private void positionGestureHint(GestureHintView hint) {
        if (hint == null) {
            return;
        }
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) hint.getLayoutParams();
        if (lp != null) {
            lp.width = ViewGroup.LayoutParams.WRAP_CONTENT;
            lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            lp.gravity = Gravity.END | Gravity.BOTTOM;
            lp.leftMargin = 0;
            lp.topMargin = 0;
            int w = lastRootWidth > 0 ? lastRootWidth : (root != null ? root.getWidth() : 0);
            int h = lastRootHeight > 0 ? lastRootHeight : (root != null ? root.getHeight() : 0);
            RectF videoRect = getLandscapeVideoContentRect();
            int edge = UiKit.dpi(this, 14);
            if (w > 0 && h > 0 && videoRect.width() > 0 && videoRect.height() > 0) {
                if (hiddenMode == 1) {
                    // Fullscreen: stay over the actual 16:9 video, never on the blurred bars.
                    lp.rightMargin = Math.round(w - videoRect.right) + edge;
                    lp.bottomMargin = Math.round(h - videoRect.bottom) + edge;
                } else {
                    // Panel modes: always anchored next to the draggable seam, even when the panel
                    // is resized to a new width.
                    lp.rightMargin = panelMarginEndPx + panelWidthPx + UiKit.dpi(this, 14);
                    lp.bottomMargin = Math.max(edge, Math.round(h - videoRect.bottom) + edge);
                }
            } else {
                lp.rightMargin = hiddenMode == 1
                        ? UiKit.dpi(this, 24)
                        : panelMarginEndPx + panelWidthPx + UiKit.dpi(this, 14);
                lp.bottomMargin = UiKit.dpi(this, 24);
            }
            hint.setLayoutParams(lp);
        }
        hint.setTranslationX(0f);
        hint.setTranslationY(0f);
        hint.setAccentColor(accentColor);
    }

    private void updatePanelDragHint() {
        if (panelDragHint == null) {
            return;
        }
        boolean canShow = hintsEnabled && landscape && hiddenMode == 0 && !landingMode && !loginMode
                && !settingsPageOpen && !pipMode && (chatOpen || followingOpen)
                && panelWidthPx > 0 && lastRootWidth > 0 && lastRootHeight > 0;
        if (!canShow) {
            hidePanelDragHint();
            return;
        }
        positionGestureHint(panelDragHint);
        positionGestureHint(dragSwipeRightHint);
    }

    private boolean canShowChatGestureHints() {
        return hintsEnabled && landscape && hiddenMode == 0 && !landingMode && !loginMode
                && !settingsPageOpen && !pipMode && chatOpen && !followingOpen
                && panelWidthPx > 0 && lastRootWidth > 0 && lastRootHeight > 0;
    }

    private void hideGestureHint(GestureHintView hint) {
        if (hint == null) {
            return;
        }
        hint.animate().cancel();
        hint.stopHintAnimation();
        hint.setAlpha(1f);
        if (hint.getVisibility() != View.GONE) {
            hint.setVisibility(View.GONE);
        }
    }

    private static boolean isHintVisible(View hint) {
        return hint != null && hint.getVisibility() == View.VISIBLE && hint.getAlpha() > 0.02f;
    }

    private boolean isAnyGestureHintVisible() {
        return isHintVisible(panelDragHint) || isHintVisible(dragSwipeRightHint)
                || isHintVisible(landscapeSwipeHint) || isHintVisible(portraitSwipeHint);
    }

    private void hidePanelDragHint() {
        chatHintSequenceId++;
        if (chatHintSequenceTask != null) {
            mainHandler.removeCallbacks(chatHintSequenceTask);
            chatHintSequenceTask = null;
        }
        hideGestureHint(panelDragHint);
        hideGestureHint(dragSwipeRightHint);
    }

    private void showPanelDragHintForChat() {
        if (panelDragHint == null || panelDragHintShown || !hintsEnabled) {
            return;
        }
        if (!canShowChatGestureHints()) {
            return;
        }
        panelDragHintShown = true;
        chatHintSequenceId++;
        final int seq = chatHintSequenceId;
        hideGestureHint(panelDragHint);
        hideGestureHint(dragSwipeRightHint);
        showChatGestureHintStep(0, seq);
    }

    private void showChatGestureHintStep(final int step, final int seq) {
        if (seq != chatHintSequenceId || !canShowChatGestureHints()) {
            return;
        }
        final GestureHintView view = step == 0 ? panelDragHint : dragSwipeRightHint;
        if (view == null) {
            return;
        }
        hidePortraitSwipeHint();
        hideLandscapeSwipeHint();
        hideSpectrumHintForGesture();
        positionGestureHint(view);
        view.animate().cancel();
        view.setAlpha(0f);
        view.setVisibility(View.VISIBLE);
        view.bringToFront();
        view.animate().alpha(1f).setDuration(220L).start();
        view.startHintAnimation();
        if (chatHintSequenceTask != null) {
            mainHandler.removeCallbacks(chatHintSequenceTask);
        }
        chatHintSequenceTask = new Runnable() {
            @Override
            public void run() {
                chatHintSequenceTask = null;
                if (seq != chatHintSequenceId) {
                    return;
                }
                view.stopHintAnimation();
                view.animate().alpha(0f).setDuration(300L)
                        .withEndAction(new Runnable() {
                            @Override
                            public void run() {
                                view.setVisibility(View.GONE);
                                view.setAlpha(1f);
                                if (seq != chatHintSequenceId) {
                                    return;
                                }
                                if (step < 1) {
                                    final int nextStep = step + 1;
                                    mainHandler.postDelayed(new Runnable() {
                                        @Override
                                        public void run() {
                                            showChatGestureHintStep(nextStep, seq);
                                        }
                                    }, 160L);
                                } else {
                                    maybeShowSpectrumHint();
                                }
                            }
                        }).start();
            }
        };
        mainHandler.postDelayed(chatHintSequenceTask, 3000L);
    }

    private void updateLandscapeSwipeHint(boolean orientationChanged) {
        if (landscapeSwipeHint == null) {
            return;
        }
        boolean valid = landscape && !landingMode && !loginMode && !pipMode && !inAppPipMode
                && !inAppPipAnimating && !settingsPageOpen && hiddenMode <= 1;
        if (!valid) {
            hideLandscapeSwipeHint();
            landscapeHintContext = "";
            return;
        }
        String context;
        if (hiddenMode == 1) {
            context = "fullscreen";
        } else if (followingOpen && !chatOpen) {
            context = "following";
        } else if (chatOpen && !followingOpen) {
            context = "chat";
        } else {
            context = "";
        }
        if (!hintsEnabled) {
            hideLandscapeSwipeHint();
            return;
        }
        boolean contextChanged = !context.equals(landscapeHintContext);
        if (contextChanged) {
            hideLandscapeSwipeHint();
            landscapeHintContext = context;
            if (!"chat".equals(context)) {
                hidePanelDragHint();
            }
        }
        positionGestureHint(landscapeSwipeHint);
        if (!contextChanged) {
            return;
        }
        if ("fullscreen".equals(context)) {
            if (landscapeFullscreenHintShown) {
                return;
            }
            landscapeFullscreenHintShown = true;
            showLandscapeSwipeHint(GestureHintView.Mode.SWIPE_LEFT);
        } else if ("following".equals(context)) {
            if (landscapeFollowingHintShown) {
                return;
            }
            landscapeFollowingHintShown = true;
            showLandscapeSwipeHint(GestureHintView.Mode.SWIPE_UP_ROTATE);
        }
    }

    private void showLandscapeSwipeHint(GestureHintView.Mode mode) {
        if (landscapeSwipeHint == null) {
            return;
        }
        hidePortraitSwipeHint();
        hidePanelDragHint();
        hideSpectrumHintForGesture();
        hideLandscapeSwipeHint();
        landscapeSwipeHint.setMode(mode);
        positionGestureHint(landscapeSwipeHint);
        landscapeSwipeHint.animate().cancel();
        landscapeSwipeHint.setAlpha(0f);
        landscapeSwipeHint.setVisibility(View.VISIBLE);
        landscapeSwipeHint.bringToFront();
        landscapeSwipeHint.animate().alpha(1f).setDuration(220L).start();
        landscapeSwipeHint.startHintAnimation();
        landscapeSwipeHintHideTask = new Runnable() {
            @Override
            public void run() {
                landscapeSwipeHintHideTask = null;
                if (landscapeSwipeHint == null) {
                    return;
                }
                landscapeSwipeHint.stopHintAnimation();
                landscapeSwipeHint.animate().alpha(0f).setDuration(300L)
                        .withEndAction(new Runnable() {
                            @Override
                            public void run() {
                                if (landscapeSwipeHint != null) {
                                    landscapeSwipeHint.setVisibility(View.GONE);
                                    landscapeSwipeHint.setAlpha(1f);
                                }
                                maybeShowSpectrumHint();
                            }
                        }).start();
            }
        };
        mainHandler.postDelayed(landscapeSwipeHintHideTask, 3000L);
    }

    private void hideLandscapeSwipeHint() {
        if (landscapeSwipeHintHideTask != null) {
            mainHandler.removeCallbacks(landscapeSwipeHintHideTask);
            landscapeSwipeHintHideTask = null;
        }
        if (landscapeSwipeHint != null) {
            landscapeSwipeHint.animate().cancel();
            landscapeSwipeHint.stopHintAnimation();
            landscapeSwipeHint.setAlpha(1f);
            if (landscapeSwipeHint.getVisibility() != View.GONE) {
                landscapeSwipeHint.setVisibility(View.GONE);
            }
        }
    }

    private void hidePortraitSwipeHint() {
        if (portraitSwipeHintHideTask != null) {
            mainHandler.removeCallbacks(portraitSwipeHintHideTask);
            portraitSwipeHintHideTask = null;
        }
        if (portraitSwipeHint != null) {
            portraitSwipeHint.animate().cancel();
            portraitSwipeHint.stopHintAnimation();
            portraitSwipeHint.setAlpha(1f);
            if (portraitSwipeHint.getVisibility() != View.GONE) {
                portraitSwipeHint.setVisibility(View.GONE);
            }
        }
    }

    private void positionPortraitSwipeHint(GestureHintView hint) {
        if (hint == null) {
            return;
        }
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) hint.getLayoutParams();
        if (lp != null) {
            lp.width = ViewGroup.LayoutParams.WRAP_CONTENT;
            lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            lp.gravity = Gravity.END | Gravity.BOTTOM;
            lp.leftMargin = 0;
            lp.topMargin = 0;
            lp.rightMargin = UiKit.dpi(this, 12);
            if (lastRootHeight > 0 && panelTopMarginPx > 0) {
                // Bottom-right corner inside the portrait video render box.
                lp.bottomMargin = Math.max(UiKit.dpi(this, 10),
                        lastRootHeight - panelTopMarginPx + UiKit.dpi(this, 10));
            } else {
                lp.bottomMargin = UiKit.dpi(this, 150);
            }
            hint.setLayoutParams(lp);
        }
        hint.setTranslationX(0f);
        hint.setTranslationY(0f);
        hint.setAccentColor(accentColor);
    }

    private boolean canShowPortraitSwipeHint() {
        return hintsEnabled && !landscape && hiddenMode == 0 && !landingMode && !loginMode
                && !pipMode && !inAppPipMode && !inAppPipAnimating && !settingsPageOpen
                && !portraitChatInputOpen && (chatOpen != followingOpen)
                && lastRootHeight > 0 && panelTopMarginPx > 0;
    }

    private void updatePortraitSwipeHint() {
        if (portraitSwipeHint == null) {
            return;
        }
        if (!canShowPortraitSwipeHint()) {
            hidePortraitSwipeHint();
            return;
        }
        positionPortraitSwipeHint(portraitSwipeHint);
        boolean followingActive = followingOpen && !chatOpen;
        if (followingActive) {
            if (portraitFollowingSwipeHintShown) {
                return;
            }
            showPortraitSwipeHint(true);
        } else {
            if (portraitChatSwipeHintShown) {
                return;
            }
            showPortraitSwipeHint(false);
        }
    }

    private void showPortraitSwipeHint(boolean followingPanelActive) {
        if (portraitSwipeHint == null) {
            return;
        }
        hidePortraitSwipeHint();
        hideLandscapeSwipeHint();
        hidePanelDragHint();
        hideSpectrumHintForGesture();
        if (followingPanelActive) {
            portraitFollowingSwipeHintShown = true;
            portraitSwipeHint.setMode(GestureHintView.Mode.SWIPE_UP_AGAIN_CHAT);
        } else {
            portraitChatSwipeHintShown = true;
            portraitSwipeHint.setMode(GestureHintView.Mode.SWIPE_UP_FOLLOWING);
        }
        positionPortraitSwipeHint(portraitSwipeHint);
        portraitSwipeHint.animate().cancel();
        portraitSwipeHint.setAlpha(0f);
        portraitSwipeHint.setVisibility(View.VISIBLE);
        portraitSwipeHint.bringToFront();
        portraitSwipeHint.animate().alpha(1f).setDuration(220L).start();
        portraitSwipeHint.startHintAnimation();
        portraitSwipeHintHideTask = new Runnable() {
            @Override
            public void run() {
                portraitSwipeHintHideTask = null;
                if (portraitSwipeHint == null) {
                    return;
                }
                portraitSwipeHint.stopHintAnimation();
                portraitSwipeHint.animate().alpha(0f).setDuration(300L)
                        .withEndAction(new Runnable() {
                            @Override
                            public void run() {
                                if (portraitSwipeHint != null) {
                                    portraitSwipeHint.setVisibility(View.GONE);
                                    portraitSwipeHint.setAlpha(1f);
                                }
                                if (!portraitPipSwipeHintShown && canShowPortraitPipHint()) {
                                    showPortraitPipSwipeHintIfNeeded();
                                } else {
                                    maybeShowSpectrumHint();
                                }
                            }
                        }).start();
            }
        };
        mainHandler.postDelayed(portraitSwipeHintHideTask, 3000L);
    }

    private boolean canShowPortraitPipHint() {
        return hintsEnabled && !landscape && !landingMode && !loginMode && !pipMode
                && !inAppPipMode && !inAppPipAnimating && !settingsPageOpen && hiddenMode == 0
                && !portraitChatInputOpen && lastRootHeight > 0 && panelTopMarginPx > 0;
    }

    private void showPortraitPipSwipeHintIfNeeded() {
        if (portraitPipSwipeHintShown || !canShowPortraitPipHint() || portraitSwipeHint == null) {
            maybeShowSpectrumHint();
            return;
        }
        portraitPipSwipeHintShown = true;
        hidePortraitSwipeHint();
        hideLandscapeSwipeHint();
        hidePanelDragHint();
        hideSpectrumHintForGesture();
        portraitSwipeHint.setMode(GestureHintView.Mode.SWIPE_DOWN_PIP);
        positionPortraitSwipeHint(portraitSwipeHint);
        portraitSwipeHint.animate().cancel();
        portraitSwipeHint.setAlpha(0f);
        portraitSwipeHint.setVisibility(View.VISIBLE);
        portraitSwipeHint.bringToFront();
        portraitSwipeHint.animate().alpha(1f).setDuration(220L).start();
        portraitSwipeHint.startHintAnimation();
        portraitSwipeHintHideTask = new Runnable() {
            @Override
            public void run() {
                portraitSwipeHintHideTask = null;
                if (portraitSwipeHint == null) {
                    return;
                }
                portraitSwipeHint.stopHintAnimation();
                portraitSwipeHint.animate().alpha(0f).setDuration(300L)
                        .withEndAction(new Runnable() {
                            @Override
                            public void run() {
                                if (portraitSwipeHint != null) {
                                    portraitSwipeHint.setVisibility(View.GONE);
                                    portraitSwipeHint.setAlpha(1f);
                                }
                                maybeShowSpectrumHint();
                            }
                        }).start();
            }
        };
        mainHandler.postDelayed(portraitSwipeHintHideTask, 3000L);
    }

    private void updatePlayerPanelWidth() {
        if (webView == null || loginMode) {
            return;
        }
        float density = Math.max(0.1f, getResources().getDisplayMetrics().density);
        int px = (landscape && (chatOpen || followingOpen)) ? panelWidthPx : 0;
        String css = String.format(Locale.US, "%.1f", px / density);
        if (css.equals(lastSentPanelWidthCss)) {
            return;
        }
        lastSentPanelWidthCss = css;
        String js = "(function(){try{if(document.documentElement){document.documentElement.style.setProperty('--ptp-panel-width','" + css + "px');}}catch(e){}})();";
        try {
            webView.evaluateJavascript(js, null);
        } catch (Exception ignored) {
        }
    }

    // ---------------- immersive fullscreen ----------------
    private void enterImmersive() {
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        window.getDecorView().setBackgroundColor(Color.BLACK);
        window.setStatusBarColor(Color.BLACK);
        window.setNavigationBarColor(Color.BLACK);
        if (Build.VERSION.SDK_INT >= 29) {
            window.setStatusBarContrastEnforced(false);
            window.setNavigationBarContrastEnforced(false);
        }
        if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams lp = window.getAttributes();
            if (Build.VERSION.SDK_INT >= 30) {
                lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
            } else {
                lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            }
            window.setAttributes(lp);
        }
        hideSystemBarsNow();
    }

    private void hideSystemBarsNow() {
        try {
            Window window = getWindow();
            window.getDecorView().setBackgroundColor(Color.BLACK);
            window.addFlags(WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                    | WindowManager.LayoutParams.FLAG_FULLSCREEN);
            window.setStatusBarColor(Color.BLACK);
            window.setNavigationBarColor(Color.BLACK);
            if (Build.VERSION.SDK_INT >= 29) {
                window.setStatusBarContrastEnforced(false);
                window.setNavigationBarContrastEnforced(false);
            }
            if (Build.VERSION.SDK_INT >= 30) {
                window.setDecorFitsSystemWindows(false);
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) {
                    controller.setSystemBarsAppearance(0,
                            WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                                    | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
                    controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                    controller.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                }
            }
            window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        } catch (Exception ignored) {
        }
    }

    private void startImmersiveKeeper() {
        mainHandler.removeCallbacks(immersiveKeeper);
        mainHandler.post(immersiveKeeper);
    }

    private void stopImmersiveKeeper() {
        mainHandler.removeCallbacks(immersiveKeeper);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            enterImmersive();
        }
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        enterImmersive();
        root.post(new Runnable() {
            @Override
            public void run() {
                int w = root.getWidth();
                int h = root.getHeight();
                if (w > 0 && h > 0) {
                    lastRootWidth = w;
                    lastRootHeight = h;
                    applyMetrics(w, h);
                }
            }
        });
    }

    private final class PanelBridge {
        @JavascriptInterface
        public boolean getShowFpsCounter() {
            return false;
        }

        @JavascriptInterface
        public boolean isBackgroundPlayEnabled() {
            return backgroundPlayEnabled;
        }

        @JavascriptInterface
        public boolean isAppInBackground() {
            return appInBackground;
        }

        @JavascriptInterface
        public void setShowFpsCounter(boolean enabled) {
            nativeShowFpsCounter = false;
        }

        @JavascriptInterface
        public boolean getBlurBackgroundEnabled() {
            return nativeBlurBackground;
        }

        @JavascriptInterface
        public void setBlurBackgroundEnabled(boolean enabled) {
            nativeBlurBackground = enabled;
            getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                    .putBoolean(PREF_BLUR_BACKGROUND, enabled).apply();
        }

        @JavascriptInterface
        public void switchPanel() {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    switchPanels();
                }
            });
        }

        @JavascriptInterface
        public void openChat() {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (hiddenMode == 0 && chatOpen) {
                        fitVideo();
                    } else {
                        openChatPanel();
                    }
                }
            });
        }

        @JavascriptInterface
        public void openFollowing() {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (hiddenMode == 0 && followingOpen) {
                        fitVideo();
                    } else {
                        openFollowingPanel();
                    }
                }
            });
        }

        @JavascriptInterface
        public void toggleMaximize() {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    toggleMaximized();
                }
            });
        }

        @JavascriptInterface
        public void fitVideo() {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    toggleFit();
                }
            });
        }

        @JavascriptInterface
        public void rotateScreen() {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    MainActivity.this.rotateScreen();
                }
            });
        }

        @JavascriptInterface
        public boolean isAutoRotateEnabled() {
            return autoRotateEnabled;
        }

        @JavascriptInterface
        public boolean isLandscape() {
            return landscape;
        }

        @JavascriptInterface
        public void setGearRect(final float left, final float top, final float width, final float height) {
            final float density = Math.max(0.1f, getResources().getDisplayMetrics().density);
            final int l = Math.round(left * density);
            final int t = Math.round(top * density);
            final int r = Math.round((left + width) * density);
            final int b = Math.round((top + height) * density);
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (l == gearLeftPx && t == gearTopPx && r == gearRightPx && b == gearBottomPx) {
                        return;
                    }
                    gearLeftPx = l;
                    gearTopPx = t;
                    gearRightPx = r;
                    gearBottomPx = b;
                    if (panelDragHint != null && panelDragHint.getVisibility() == View.VISIBLE) {
                        updatePanelDragHint();
                    }
                    if (landscapeSwipeHint != null && landscapeSwipeHint.getVisibility() == View.VISIBLE) {
                        updateLandscapeSwipeHint(false);
                    }
                }
            });
        }

        @JavascriptInterface
        public void startLogin() {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    startDeviceLogin();
                }
            });
        }

        @JavascriptInterface
        public void debugLogin() {
            if ((getApplicationInfo().flags & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) == 0) {
                return;
            }
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    startDeviceLogin();
                }
            });
        }

        @JavascriptInterface
        public String debugInfo() {
            if ((getApplicationInfo().flags & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) == 0) {
                return "";
            }
            return "default=" + defaultUserAgent + "\ndesktop=" + desktopUserAgent + "\nlogin=" + loginUserAgent + "\nloginMode=" + loginMode + "\ndeviceLoginActive=" + deviceLoginActive;
        }
    }

    // ---------------- portrait stream action bar ----------------
    private void setupPortraitStreamBar() {
        FrameLayout header = new FrameLayout(this);
        header.setBackgroundColor(portraitChromeFillColor());
        header.setVisibility(View.GONE);
        FrameLayout.LayoutParams headerLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dpi(this, 70),
                Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        root.addView(header, headerLp);
        portraitHeader = header;

        FrameLayout footer = new FrameLayout(this);
        footer.setBackground(new PortraitFooterBackgroundDrawable(this, accentColor, 1f));
        TextView footerText = new TextView(this);
        footerText.setText(buildSpectrumText());
        portraitFooterTextView = footerText;
        footerText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f);
        footerText.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        footerText.setClickable(true);
        footerText.setFocusable(true);
        footerText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                togglePortraitChatInput();
            }
        });
        attachSpectrumSpeechHold(footerText);
        FrameLayout.LayoutParams ftlp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        ftlp.topMargin = UiKit.dpi(this, 6);
        ftlp.rightMargin = UiKit.dpi(this, 16);
        footer.addView(footerText, ftlp);
        ImageView footerBack = new ImageView(this);
        footerBack.setImageResource(R.drawable.ic_back);
        footerBack.setColorFilter(LANDING_TEXT);
        footerBack.setBackgroundResource(android.R.color.transparent);
        footerBack.setPadding(UiKit.dpi(this, 10), UiKit.dpi(this, 10),
                UiKit.dpi(this, 10), UiKit.dpi(this, 10));
        footerBack.setClickable(true);
        footerBack.setFocusable(true);
        footerBack.setContentDescription("Back");
        footerBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleFooterBack();
            }
        });
        FrameLayout.LayoutParams fblp = new FrameLayout.LayoutParams(
                UiKit.dpi(this, 44), UiKit.dpi(this, 44),
                Gravity.TOP | Gravity.START);
        fblp.leftMargin = UiKit.dpi(this, 12);
        footer.addView(footerBack, fblp);
        footer.setTranslationY(UiKit.dp(this, 14f));
        footer.setVisibility(View.GONE);
        FrameLayout.LayoutParams footerLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dpi(this, 70),
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        root.addView(footer, footerLp);
        portraitFooter = footer;
        streamFollowButtons.clear();
        streamNotifyButtons.clear();
        streamSubscribeButtons.clear();
        streamUptimeTexts.clear();
        addTextActions(chatLandscapeActions, true);
        addTextActions(followingLandscapeActions, false);
        if (chatLandscapeTimer != null) {
            streamUptimeTexts.add(chatLandscapeTimer);
        }
        if (followingLandscapeTimer != null) {
            streamUptimeTexts.add(followingLandscapeTimer);
        }
        updatePortraitStreamBar();
    }

    private View buildSpectrumFooter(boolean floating) {
        FrameLayout footer = new FrameLayout(this);
        PortraitFooterBackgroundDrawable bg =
                new PortraitFooterBackgroundDrawable(this, accentColor, 1f);
        bg.setRoundBottomCorners(floating);
        footer.setBackground(bg);
        if (!floating) {
            // Following footer sits lower so only 35dp remains visible.
            footer.setTranslationY(UiKit.dp(this, LANDSCAPE_FOOTER_OFFSET_DP));
        }

        TextView footerText = new TextView(this);
        footerText.setText(buildSpectrumText());
        // 30% larger than the previous landscape SPECTRUM size (16.8sp * 1.3 = 21.84sp).
        footerText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21.84f);
        footerText.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        footerText.setGravity(Gravity.CENTER_VERTICAL | Gravity.END);
        footerText.setPadding(UiKit.dpi(this, 6), UiKit.dpi(this, 4),
                UiKit.dpi(this, 6), UiKit.dpi(this, 4));
        footerText.setClickable(true);
        footerText.setFocusable(true);
        footerText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                togglePortraitChatInput();
            }
        });
        attachSpectrumSpeechHold(footerText);
        FrameLayout.LayoutParams ftlp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                floating ? (Gravity.CENTER_VERTICAL | Gravity.END) : (Gravity.TOP | Gravity.END));
        ftlp.topMargin = 0;
        ftlp.rightMargin = UiKit.dpi(this, 4);
        footer.addView(footerText, ftlp);
        landscapeFooterTextViews.add(footerText);

        ImageView footerBack = new ImageView(this);
        footerBack.setImageResource(R.drawable.ic_back);
        footerBack.setColorFilter(LANDING_TEXT);
        footerBack.setBackgroundResource(android.R.color.transparent);
        footerBack.setPadding(UiKit.dpi(this, 10), UiKit.dpi(this, 10),
                UiKit.dpi(this, 10), UiKit.dpi(this, 10));
        footerBack.setClickable(true);
        footerBack.setFocusable(true);
        footerBack.setContentDescription("Back");
        footerBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleFooterBack();
            }
        });
        FrameLayout.LayoutParams fblp = new FrameLayout.LayoutParams(
                UiKit.dpi(this, 44), UiKit.dpi(this, 44),
                floating ? (Gravity.CENTER_VERTICAL | Gravity.START) : (Gravity.TOP | Gravity.START));
        fblp.leftMargin = UiKit.dpi(this, 12);
        footer.addView(footerBack, fblp);
        return footer;
    }

    private void setupSpectrumHint() {
        if (root == null) {
            return;
        }
        spectrumHint = new TextView(this);
        spectrumHint.setVisibility(View.GONE);
        spectrumHint.setAlpha(0f);
        spectrumHint.setClickable(false);
        spectrumHint.setFocusable(false);
        spectrumHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        spectrumHint.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        spectrumHint.setPadding(UiKit.dpi(this, 14), UiKit.dpi(this, 8),
                UiKit.dpi(this, 14), UiKit.dpi(this, 8));
        spectrumHint.setGravity(Gravity.CENTER);
        spectrumHint.setElevation(UiKit.dp(this, 48));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.END);
        root.addView(spectrumHint, lp);
        updateSpectrumHintTheme();
    }

    private void updateSpectrumHintTheme() {
        if (spectrumHint == null) {
            return;
        }
        spectrumHint.setBackground(UiKit.roundBg(0xFF0E0E10, 22f, accentColor, 1.2f, this));
        String raw = spectrumHintStage == 2
                ? "Hold SPECTRUM to activate Speech-to-Text"
                : "Tap SPECTRUM to open chat";
        SpannableStringBuilder text = new SpannableStringBuilder(raw);
        int start = raw.indexOf("SPECTRUM");
        if (start >= 0) {
            text.setSpan(new ForegroundColorSpan(accentColor), start, start + 8,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            text.setSpan(new ForegroundColorSpan(Color.WHITE), 0, start,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            text.setSpan(new ForegroundColorSpan(Color.WHITE), start + 8, text.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        spectrumHint.setText(text);
    }

    private void positionSpectrumHint() {
        if (spectrumHint == null) {
            return;
        }
        ViewGroup.LayoutParams raw = spectrumHint.getLayoutParams();
        if (!(raw instanceof FrameLayout.LayoutParams)) {
            return;
        }
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) raw;
        lp.gravity = Gravity.BOTTOM | Gravity.END;
        lp.rightMargin = UiKit.dpi(this, 18);
        float bottomDp = landscape
                ? (LANDSCAPE_CHAT_FOOTER_HEIGHT_DP + LANDSCAPE_CHAT_FOOTER_MARGIN_DP + 12f)
                : 56f + 14f;
        lp.bottomMargin = UiKit.dpi(this, bottomDp);
        spectrumHint.setLayoutParams(lp);
    }

    private void cancelSpectrumHintShowTask() {
        if (spectrumHintShowTask != null) {
            mainHandler.removeCallbacks(spectrumHintShowTask);
            spectrumHintShowTask = null;
        }
        spectrumHintPendingKey = "";
    }

    private void hideSpectrumHintForGesture() {
        cancelSpectrumHintShowTask();
        if (spectrumHint == null) {
            return;
        }
        mainHandler.removeCallbacks(spectrumHintFadeOut);
        mainHandler.removeCallbacks(spectrumHintSecondStage);
        spectrumHintStage = 0;
        spectrumHint.animate().cancel();
        spectrumHint.setAlpha(0f);
        spectrumHint.setVisibility(View.GONE);
    }

    private void hideSpectrumHint() {
        spectrumHintDueKey = "";
        spectrumHintDueAtMs = 0L;
        hideSpectrumHintForGesture();
    }

    private void showSpectrumHintStage(int stage) {
        if (spectrumHint == null) {
            return;
        }
        if (isAnyGestureHintVisible()) {
            return;
        }
        spectrumHintStage = stage;
        updateSpectrumHintTheme();
        positionSpectrumHint();
        mainHandler.removeCallbacks(spectrumHintFadeOut);
        mainHandler.removeCallbacks(spectrumHintSecondStage);
        spectrumHint.animate().cancel();
        spectrumHint.setVisibility(View.VISIBLE);
        spectrumHint.setAlpha(0f);
        spectrumHint.bringToFront();
        spectrumHint.animate().alpha(1f).setDuration(280L).start();
        mainHandler.postDelayed(spectrumHintFadeOut, stage == 2 ? 3800L : 3200L);
    }

    private void showSpectrumHint() {
        showSpectrumHintStage(1);
    }

    private void maybeShowSpectrumHint() {
        if (spectrumHint == null) {
            return;
        }
        if (!hintsEnabled) {
            hideSpectrumHint();
            return;
        }
        boolean playerVisible = !landingMode && !loginMode && !pipMode && !inAppPipMode
                && !inAppPipAnimating && !settingsPageOpen && hiddenMode == 0 && !portraitChatInputOpen;
        boolean footerVisible = playerVisible && chatOpen && !followingOpen;
        if (!footerVisible) {
            hideSpectrumHint();
            return;
        }
        final String key = (currentChannel == null ? "" : currentChannel)
                + "|" + (landscape ? "L" : "P");
        if (key.equals(spectrumHintShownKey)) {
            return;
        }
        long now = SystemClock.uptimeMillis();
        if (!key.equals(spectrumHintDueKey)) {
            spectrumHintDueKey = key;
            spectrumHintDueAtMs = now + 3000L;
        }
        if (key.equals(spectrumHintPendingKey) && spectrumHintShowTask != null) {
            return;
        }
        cancelSpectrumHintShowTask();
        spectrumHintPendingKey = key;
        final String pendingKey = key;
        final Runnable task = new Runnable() {
            @Override
            public void run() {
                if (spectrumHintShowTask != this) {
                    return;
                }
                if (spectrumHint == null) {
                    spectrumHintShowTask = null;
                    spectrumHintPendingKey = "";
                    return;
                }
                if (!hintsEnabled) {
                    hideSpectrumHint();
                    return;
                }
                boolean visible = !landingMode && !loginMode && !pipMode && !inAppPipMode
                        && !inAppPipAnimating && !settingsPageOpen && hiddenMode == 0
                        && !portraitChatInputOpen && chatOpen && !followingOpen;
                if (!visible) {
                    spectrumHintShowTask = null;
                    spectrumHintPendingKey = "";
                    return;
                }
                String currentKey = (currentChannel == null ? "" : currentChannel)
                        + "|" + (landscape ? "L" : "P");
                if (!pendingKey.equals(currentKey)) {
                    spectrumHintShowTask = null;
                    spectrumHintPendingKey = "";
                    maybeShowSpectrumHint();
                    return;
                }
                if (pendingKey.equals(spectrumHintShownKey)) {
                    spectrumHintShowTask = null;
                    spectrumHintPendingKey = "";
                    return;
                }
                if (isAnyGestureHintVisible()) {
                    mainHandler.removeCallbacks(this);
                    mainHandler.postDelayed(this, 180L);
                    return;
                }
                if (!landscape && hintsEnabled && !portraitPipSwipeHintShown
                        && canShowPortraitPipHint()) {
                    // Portrait: play all gesture hints before the SPECTRUM chat hints.
                    showPortraitPipSwipeHintIfNeeded();
                    return;
                }
                spectrumHintShowTask = null;
                spectrumHintPendingKey = "";
                spectrumHintShownKey = pendingKey;
                showSpectrumHint();
            }
        };
        spectrumHintShowTask = task;
        long delay = Math.max(0L, spectrumHintDueAtMs - SystemClock.uptimeMillis());
        mainHandler.postDelayed(task, delay);
    }

    private void setupLandscapeFooters() {
        landscapeFooters.clear();
        landscapeFooterTextViews.clear();
        int m = UiKit.dpi(this, LANDSCAPE_CHAT_FOOTER_MARGIN_DP);
        if (chatPanel != null) {
            // Both landscape panels use the same floating footer so SPECTRUM is easy to press.
            View footer = buildSpectrumFooter(true);
            FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    UiKit.dpi(this, LANDSCAPE_CHAT_FOOTER_HEIGHT_DP), Gravity.BOTTOM);
            clp.leftMargin = m;
            clp.rightMargin = m;
            clp.bottomMargin = m;
            chatPanel.addView(footer, clp);
            landscapeFooters.add(footer);
        }
    }

    private void addTextActions(LinearLayout container, boolean includeNotifySubscribe) {
        if (container == null) {
            return;
        }
        TextView follow = makeStreamBarButton(R.drawable.ic_heart, "Follow", false);
        container.addView(follow);
        streamFollowButtons.add(follow);
        follow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleStreamFollowClick();
            }
        });
        if (!includeNotifySubscribe) {
            // Following view only gets the Follow/Unfollow button.
            return;
        }
        TextView notify = makeStreamBarButton(R.drawable.ic_bell, "Notify", false);
        TextView subscribe = makeStreamBarButton(0, "Subscribe", true);
        container.addView(notify);
        container.addView(subscribe);
        streamNotifyButtons.add(notify);
        streamSubscribeButtons.add(subscribe);
        notify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleStreamNotifyClick();
            }
        });
        subscribe.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleStreamSubscribeClick();
            }
        });
    }

    private boolean isChannelFollowed(String ch) {
        if (ch == null || ch.isEmpty()) {
            return false;
        }
        if (localFollowedChannels.contains(ch)) {
            return true;
        }
        return twitchFollowedLogins.contains(ch) && !localUnfollowedChannels.contains(ch);
    }

    private void handleStreamFollowClick() {
        String ch = currentChannel == null ? "" : currentChannel.toLowerCase(Locale.US);
        if (ch.isEmpty()) {
            return;
        }
        if (isChannelFollowed(ch)) {
            localFollowedChannels.remove(ch);
            if (twitchFollowedLogins.contains(ch)) {
                localUnfollowedChannels.add(ch);
            }
            Toast.makeText(this, "Unfollowed " + ch, Toast.LENGTH_SHORT).show();
        } else {
            localUnfollowedChannels.remove(ch);
            localFollowedChannels.add(ch);
            Toast.makeText(this, "Following " + ch, Toast.LENGTH_SHORT).show();
        }
        saveChannelSet(PREF_LOCAL_FOLLOWS, localFollowedChannels);
        saveChannelSet(PREF_LOCAL_UNFOLLOWS, localUnfollowedChannels);
        updatePortraitStreamBar();
    }

    private void handleStreamNotifyClick() {
        String ch = currentChannel == null ? "" : currentChannel.toLowerCase(Locale.US);
        if (ch.isEmpty()) {
            return;
        }
        if (localNotifyChannels.contains(ch)) {
            localNotifyChannels.remove(ch);
            Toast.makeText(this, "Notifications off for " + ch, Toast.LENGTH_SHORT).show();
        } else {
            localNotifyChannels.add(ch);
            Toast.makeText(this, "Notifications on for " + ch, Toast.LENGTH_SHORT).show();
        }
        saveChannelSet(PREF_LOCAL_NOTIFY, localNotifyChannels);
        updatePortraitStreamBar();
    }

    private void handleStreamSubscribeClick() {
        String ch = currentChannel == null ? "" : currentChannel.toLowerCase(Locale.US);
        if (ch.isEmpty()) {
            return;
        }
        openSubscribeInBrowser(ch);
    }

    private void openSubscribeInBrowser(final String channel) {
        final String subsUrl = "https://www.twitch.tv/subs/" + channel;
        // Launch the browser first so Android allows the foreground activity start; the app
        // automatically moves to the background behind the browser (no PiP).
        openUrlInDefaultBrowser(subsUrl, "No browser available.");
    }

    private void loadTwitchFollowedLogins() {
        final FollowsClient.Auth auth = readAuth();
        if (auth == null || !auth.isLoggedIn()) {
            return;
        }
        io.execute(new Runnable() {
            @Override
            public void run() {
                final Set<String> logins = FollowsClient.fetchFollowedLogins(auth);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        if (logins != null && !logins.isEmpty()) {
                            twitchFollowedLogins.clear();
                            twitchFollowedLogins.addAll(logins);
                            updatePortraitStreamBar();
                            if (landingMode) {
                                renderLandingPage();
                            }
                        }
                    }
                });
            }
        });
    }

    private void addStreamActionRow(LinearLayout header) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL | Gravity.END);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = UiKit.dpi(this, 4);
        row.setLayoutParams(rlp);
        row.setVisibility(View.GONE);

        TextView follow = makeStreamBarButton(R.drawable.ic_heart, "Follow", false);
        TextView notify = makeStreamBarButton(R.drawable.ic_bell, "Notify", false);
        TextView subscribe = makeStreamBarButton(0, "Subscribe", true);
        TextView uptime = new TextView(this);
        uptime.setText("LIVE --:--");
        uptime.setTextColor(COLOR_MUTED);
        uptime.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        uptime.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        LinearLayout.LayoutParams ulp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ulp.leftMargin = UiKit.dpi(this, 7);
        uptime.setLayoutParams(ulp);

        row.addView(follow);
        row.addView(notify);
        row.addView(subscribe);
        row.addView(uptime);
        header.addView(row);
        streamActionRows.add(row);
        streamFollowButtons.add(follow);
        streamNotifyButtons.add(notify);
        streamSubscribeButtons.add(subscribe);
        streamUptimeTexts.add(uptime);

        follow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleStreamFollowClick();
            }
        });
        notify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleStreamNotifyClick();
            }
        });
        subscribe.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleStreamSubscribeClick();
            }
        });
    }

    private TextView makeStreamBarButton(int iconRes, String label, boolean primary) {
        TextView btn = new TextView(this);
        btn.setText(label);
        // Same pill size as the landing page top buttons.
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        btn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        btn.setGravity(Gravity.CENTER);
        btn.setSingleLine(true);
        btn.setClickable(true);
        btn.setFocusable(true);
        btn.setPadding(UiKit.dpi(this, 15), UiKit.dpi(this, 8), UiKit.dpi(this, 15), UiKit.dpi(this, 8));
        if (primary) {
            btn.setTextColor(Color.WHITE);
            btn.setBackground(UiKit.roundBg(accentColor, 18f, 0, 0, this));
        } else {
            btn.setTextColor(LANDING_TEXT);
            btn.setBackground(UiKit.roundBg(LANDING_CARD_ALT, 18f, 0, 0, this));
        }
        if (iconRes != 0) {
            try {
                Drawable d = getResources().getDrawable(iconRes, getTheme());
                int size = UiKit.dpi(this, 15);
                d.setBounds(0, 0, size, size);
                btn.setCompoundDrawables(d, null, null, null);
                btn.setCompoundDrawablePadding(UiKit.dpi(this, 4));
            } catch (Exception ignored) {
            }
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = UiKit.dpi(this, 6);
        btn.setLayoutParams(lp);
        return btn;
    }

    // ---------------- landing page ----------------
    private void setupLandingPage() {
        landingPage = new FrameLayout(this);
        landingPage.setBackgroundColor(LANDING_BG);
        landingPage.setClickable(true);
        landingPage.setVisibility(View.GONE);
        landingPage.setElevation(UiKit.dp(this, 24));
        root.addView(landingPage, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setBackgroundColor(LANDING_BG);
        landingContent = content;
        landingPage.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Static landing header in the same style as the landing footer (solid #0E0E10 fill,
        // accent border linked to the color slider, matching rounded corners).
        FrameLayout header = new FrameLayout(this);
        header.setBackground(new LandingHeaderBackgroundDrawable(this, accentColor));
        LinearLayout headerContent = new LinearLayout(this);
        headerContent.setOrientation(LinearLayout.VERTICAL);
        headerContent.setGravity(Gravity.CENTER_HORIZONTAL);
        headerContent.setPadding(UiKit.dpi(this, 14), UiKit.dpi(this, 64),
                UiKit.dpi(this, 14), 0);
        final TextView logo = new TextView(this);
        landingHeaderLogo = logo;
        logo.setText(buildLandingLogoText());
        logo.setGravity(Gravity.CENTER);
        logo.setSingleLine(true);
        logo.setIncludeFontPadding(false);
        logo.setLetterSpacing(0f);
        logo.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        logo.setPadding(0, 0, 0, 0);
        logo.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                       int oldLeft, int oldTop, int oldRight, int oldBottom) {
                fitLandingHeaderLogo(logo, right - left, bottom - top);
            }
        });
        // Fixed height enough for the largest logo text size; wrap_content can keep a stale
        // height after changing text size during layout and clip the glyphs.
        headerContent.addView(logo, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dpi(this, 54)));
        TextView subtitle = new TextView(this);
        landingHeaderSubtitle = subtitle;
        subtitle.setText(buildLandingSubtitleText());
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        subtitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        subtitle.setLetterSpacing(0.03f);
        subtitle.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        subtitle.setSingleLine(true);
        subtitle.setIncludeFontPadding(false);
        subtitle.setPadding(0, 0, 0, 0);
        LinearLayout.LayoutParams subtitleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subtitleLp.topMargin = 0;
        subtitleLp.bottomMargin = 0;
        headerContent.addView(subtitle, subtitleLp);
        // Pull only the subtitle closer to the logo without changing the logo position.
        subtitle.setTranslationY(-UiKit.dp(this, 9f));
        header.addView(headerContent, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        landingHeader = header;
        LinearLayout.LayoutParams bannerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dpi(this, 140));
        bannerLp.bottomMargin = UiKit.dpi(this, 12);
        content.addView(header, bannerLp);

        landingTopMenus = new LinearLayout(this);
        landingTopMenus.setOrientation(LinearLayout.HORIZONTAL);
        landingTopMenus.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        landingTopMenus.setPadding(UiKit.dpi(this, 12), UiKit.dpi(this, 2),
                UiKit.dpi(this, 12), UiKit.dpi(this, 8));
        content.addView(landingTopMenus, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        landingScroll = new PullRefreshScrollView(this);
        landingScroll.setBackgroundColor(LANDING_BG);
        landingScroll.setClipToPadding(false);
        landingScroll.setPadding(0, 0, 0, UiKit.dpi(this, 152));
        content.addView(landingScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        landingList = new LinearLayout(this);
        landingList.setBackgroundColor(LANDING_BG);
        landingList.setOrientation(LinearLayout.VERTICAL);
        landingList.setPadding(0, 0, 0, UiKit.dpi(this, 8));
        landingScroll.addView(landingList, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        bottomNav = new LinearLayout(this);
        bottomNav.setOrientation(LinearLayout.HORIZONTAL);
        bottomNav.setGravity(Gravity.CENTER_VERTICAL);
        // Default frosted pill: translucent gradient, rounded, no border.
        bottomNav.setBackgroundResource(R.drawable.bg_frosted_nav);
        bottomNav.setElevation(UiKit.dp(this, 40));
        bottomNav.setPadding(UiKit.dpi(this, 8), UiKit.dpi(this, 6), UiKit.dpi(this, 8), UiKit.dpi(this, 6));
        FrameLayout.LayoutParams navLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dpi(this, 66),
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        navLp.leftMargin = UiKit.dpi(this, 14);
        navLp.rightMargin = UiKit.dpi(this, 14);
        navLp.bottomMargin = UiKit.dpi(this, 70);

        // Blurred backdrop snapshot behind the frosted nav pill.
        navBlurImage = new BackdropView(this);
        navBlurImage.setBackground(UiKit.roundBg(0xFF000000, 30f, 0, 0, this));
        navBlurImage.setClipToOutline(true);
        navBlurImage.setElevation(UiKit.dp(this, 39));
        if (Build.VERSION.SDK_INT >= 31) {
            navBlurImage.setRenderEffect(RenderEffect.createBlurEffect(24f, 24f, Shader.TileMode.CLAMP));
        }
        navBlurImage.setVisibility(View.INVISIBLE);
        FrameLayout.LayoutParams blurLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dpi(this, 66),
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        blurLp.leftMargin = UiKit.dpi(this, 14);
        blurLp.rightMargin = UiKit.dpi(this, 14);
        blurLp.bottomMargin = UiKit.dpi(this, 70);
        landingPage.addView(navBlurImage, blurLp);
        landingPage.addView(bottomNav, navLp);

        // Landing page Spectrum footer (same style as portrait footer, without the back arrow).
        FrameLayout landingFooter = new FrameLayout(this);
        landingFooter.setBackground(new PortraitFooterBackgroundDrawable(this, accentColor, 1f));
        TextView landingFooterText = new TextView(this);
        landingFooterText.setText(buildSpectrumText());
        landingFooterTextView = landingFooterText;
        landingFooterText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f);
        landingFooterText.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        FrameLayout.LayoutParams lftlp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        lftlp.topMargin = UiKit.dpi(this, 6);
        lftlp.rightMargin = UiKit.dpi(this, 16);
        landingFooter.addView(landingFooterText, lftlp);
        landingFooter.setTranslationY(UiKit.dp(this, 14f));
        FrameLayout.LayoutParams landingFooterLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dpi(this, 70),
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        landingPage.addView(landingFooter, landingFooterLp);
        this.landingFooter = landingFooter;
        setupLandingPullRefresh();

        landingScroll.getViewTreeObserver().addOnScrollChangedListener(new ViewTreeObserver.OnScrollChangedListener() {
            @Override
            public void onScrollChanged() {
                scheduleNavBlurUpdate();
                if (landingMode && landingSection == 0 && landingHomeTab == 2
                        && !landingClipsLoading && !landingClipsExhausted) {
                    View child = landingScroll.getChildAt(0);
                    if (child != null && child.getHeight() > 0
                            && landingScroll.getScrollY() + landingScroll.getHeight()
                            >= child.getHeight() - UiKit.dpi(MainActivity.this, 280)) {
                        loadLandingClips(readAuth(), true);
                    }
                }
            }
        });
        landingPage.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                       int oldLeft, int oldTop, int oldRight, int oldBottom) {
                scheduleNavBlurUpdate();
            }
        });

        int[] icons = new int[] { R.drawable.ic_following, R.drawable.ic_search, R.drawable.ic_bell,
                R.drawable.ic_person, R.drawable.ic_settings };
        String[] labels = new String[] { "Home", "Browse", "Activity", "Profile", "Settings" };
        for (int i = 0; i < 5; i++) {
            final int index = i;
            FrameLayout item = new FrameLayout(this);
            item.setClickable(true);
            item.setFocusable(true);
            item.setContentDescription(labels[i]);
            ImageView icon = new ImageView(this);
            icon.setImageResource(icons[i]);
            FrameLayout.LayoutParams ilp = new FrameLayout.LayoutParams(
                    UiKit.dpi(this, 26), UiKit.dpi(this, 26), Gravity.CENTER);
            item.addView(icon, ilp);
            LinearLayout.LayoutParams itemLp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            bottomNav.addView(item, itemLp);
            navItems[i] = item;
            navIcons[i] = icon;
            item.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (index == 4) {
                        showSettingsPage();
                    } else {
                        selectLandingSection(index);
                    }
                }
            });
        }
        updateBottomNav();
        landingPageTitle = null;
        landingControlsBox = null;
        landingTabFollowing = null;
        landingTabLiveChannels = null;
        landingSearchBox = null;
        landingSearchInput = null;
        landingSubHeaderRow = null;
        landingSubHeaderText = null;
        landingSortButton = null;
    }

    private void setupLandingPullRefresh() {
        if (landingScroll == null) {
            return;
        }
        landingScroll.setOnPullRefreshListener(new PullRefreshScrollView.OnPullRefreshListener() {
            @Override
            public void onPullProgress(float progress, boolean ready) {
            }

            @Override
            public void onPullCancel() {
            }

            @Override
            public void onRefresh() {
                startLandingRefresh();
            }
        });
    }

    private void animateLandingRefreshBounce() {
        if (landingList == null) {
            return;
        }
        landingList.animate().cancel();
        landingList.setTranslationY(0f);
        final int offset = UiKit.dpi(this, 56);
        landingList.animate()
                .translationY(offset)
                .setDuration(95L)
                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        if (landingList == null) {
                            return;
                        }
                        landingList.animate()
                                .translationY(0f)
                                .setDuration(170L)
                                .setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator())
                                .start();
                    }
                })
                .start();
    }

    private void startLandingRefresh() {
        if (landingRefreshing) {
            return;
        }
        landingRefreshing = true;
        animateLandingRefreshBounce();
        refreshLandingCurrentTab();
        if (landingRefreshHideRunnable != null) {
            mainHandler.removeCallbacks(landingRefreshHideRunnable);
        }
        landingRefreshHideRunnable = new Runnable() {
            @Override
            public void run() {
                landingRefreshHideRunnable = null;
                landingRefreshing = false;
            }
        };
        mainHandler.postDelayed(landingRefreshHideRunnable, 500L);
    }

    private void refreshLandingCurrentTab() {
        FollowsClient.Auth auth = readAuth();
        loggedIn = auth.isLoggedIn();
        lastAuthToken = auth.token;
        if (landingSection == 0) {
            if (landingHomeTab == 0) {
                loadFollows(auth);
                loadLandingFollowedCategories(auth);
            } else if (landingHomeTab == 1) {
                if (landingLiveChannelsFilter == 0) {
                    loadLandingShelves(auth);
                } else {
                    loadLandingLiveStreams(auth);
                }
            } else {
                loadLandingClips(auth);
            }
        } else if (landingSection == 1) {
            if (landingBrowseTab == 0) {
                loadLandingCategories(auth);
            } else if (landingCategoryFilter != null && !landingCategoryFilter.isEmpty()) {
                loadLandingCategoryStreams(auth, landingCategoryFilter);
            } else {
                loadLandingLiveStreams(auth);
            }
        } else if (landingSection == 2) {
            loadFollows(auth);
        } else {
            loadFollows(auth);
            loadTwitchFollowedLogins();
            renderLandingPage();
        }
    }

    private void selectLandingSection(int section) {
        landingSection = section;
        landingResetScroll = true;
        if (section == 1) {
            landingSearchMode = false;
            landingUserSearchQuery = "";
            landingUserSearchResults = new ArrayList<>();
        }
        ensureLandingTabDataLoaded();
        renderLandingPage();
    }

    private void selectLandingTopTab(int index) {
        landingResetScroll = true;
        if (landingSection == 0) {
            if (landingHomeTab != index || index == 1) {
                landingShelfDetailTitle = "";
                landingShelfDetailShelf = null;
            }
            landingHomeTab = index;
        } else if (landingSection == 1) {
            landingBrowseTab = index;
            landingSearchMode = false;
            landingUserSearchQuery = "";
            landingUserSearchResults = new ArrayList<>();
            if (index == 0) {
                landingCategoryFilter = "";
                landingCategoryStreams = new ArrayList<>();
            } else if (landingCategoryFilter != null && !landingCategoryFilter.isEmpty()
                    && landingCategoryStreams.isEmpty() && !landingCategoryStreamsLoading) {
                loadLandingCategoryStreams(readAuth(), landingCategoryFilter);
            }
        } else if (landingSection == 2) {
            landingActivityTab = index;
        }
        ensureLandingTabDataLoaded();
        renderLandingPage();
    }

    private void ensureLandingTabDataLoaded() {
        FollowsClient.Auth auth = readAuth();
        if (landingSection == 0) {
            if (landingHomeTab == 0 && landingFollowedCategories.isEmpty()
                    && !landingFollowedCategoriesLoading && auth.isLoggedIn()) {
                loadLandingFollowedCategories(auth);
            }
            if (landingHomeTab == 1) {
                if (landingShelves.isEmpty() && !landingShelvesLoading) {
                    loadLandingShelves(auth);
                }
                if (landingLiveStreams.isEmpty() && !landingLiveLoading) {
                    loadLandingLiveStreams(auth);
                }
            }
            if (landingHomeTab == 2 && landingClips.isEmpty() && !landingClipsLoading) {
                loadLandingClips(auth);
            }
        } else if (landingSection == 1) {
            if (landingBrowseTab == 0) {
                if (landingCategories.isEmpty() && !landingCategoriesLoading) {
                    loadLandingCategories(auth);
                }
                if (landingShelves.isEmpty() && !landingShelvesLoading) {
                    loadLandingShelves(auth);
                }
            }
            if (landingBrowseTab == 1) {
                if (landingCategoryFilter != null && !landingCategoryFilter.isEmpty()) {
                    if (landingCategoryStreams.isEmpty() && !landingCategoryStreamsLoading) {
                        loadLandingCategoryStreams(auth, landingCategoryFilter);
                    }
                } else if (landingLiveStreams.isEmpty() && !landingLiveLoading) {
                    loadLandingLiveStreams(auth);
                }
            }
        }
    }

    private List<FollowsClient.Channel> sortLandingChannels(List<FollowsClient.Channel> src) {
        List<FollowsClient.Channel> out = new ArrayList<>(src);
        if (landingSortMode == 1) {
            Collections.sort(out, new Comparator<FollowsClient.Channel>() {
                @Override
                public int compare(FollowsClient.Channel a, FollowsClient.Channel b) {
                    return Long.compare(b.viewers, a.viewers);
                }
            });
        } else if (landingSortMode == 2) {
            Collections.sort(out, new Comparator<FollowsClient.Channel>() {
                @Override
                public int compare(FollowsClient.Channel a, FollowsClient.Channel b) {
                    String na = a.displayName == null ? "" : a.displayName;
                    String nb = b.displayName == null ? "" : b.displayName;
                    return na.compareToIgnoreCase(nb);
                }
            });
        }
        return out;
    }

    private void updateBottomNav() {
        for (int i = 0; i < 5; i++) {
            if (navItems[i] == null || navIcons[i] == null) {
                continue;
            }
            boolean selected = i < 4 && i == landingSection;
            // No icon boxes: only the icon tint changes to Twitch purple when active.
            navItems[i].setBackgroundColor(Color.TRANSPARENT);
            navIcons[i].setColorFilter(selected ? accentColor : LANDING_TEXT);
        }
    }

    private void scheduleNavBlurUpdate() {
        if (landingPage == null || !landingMode || navBlurScheduled) {
            return;
        }
        navBlurScheduled = true;
        landingPage.postOnAnimation(navBlurUpdater);
    }

    private void updateNavBlurBackdrop() {
        if (!landingMode || landingContent == null || bottomNav == null || navBlurImage == null) {
            return;
        }
        int w = bottomNav.getWidth();
        int h = bottomNav.getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        try {
            int[] navLoc = new int[2];
            int[] contentLoc = new int[2];
            bottomNav.getLocationInWindow(navLoc);
            landingContent.getLocationInWindow(contentLoc);
            int left = navLoc[0] - contentLoc[0];
            int top = navLoc[1] - contentLoc[1];
            if (navBlurBitmap == null || navBlurBitmap.getWidth() != w || navBlurBitmap.getHeight() != h) {
                navBlurBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            }
            Canvas c = new Canvas(navBlurBitmap);
            c.drawColor(LANDING_BG);
            c.save();
            c.translate(-left, -top);
            landingContent.draw(c);
            c.restore();
            if (Build.VERSION.SDK_INT >= 31) {
                navBlurImage.setBackdropBitmap(navBlurBitmap);
            } else {
                int sw = Math.max(1, w / 10);
                int sh = Math.max(1, h / 10);
                Bitmap small = Bitmap.createScaledBitmap(navBlurBitmap, sw, sh, true);
                Bitmap blurred = Bitmap.createScaledBitmap(small, w, h, true);
                navBlurImage.setBackdropBitmap(blurred);
            }
            navBlurImage.setVisibility(View.VISIBLE);
        } catch (Exception ignored) {
        }
    }

    private void showLandingPage() {
        clearInAppPipVisuals();
        landingMode = true;
        portraitChatInputOpen = false;
        spectrumHintShownKey = "";
        hideSpectrumHint();
        hidePanelDragHint();
        hideLandscapeSwipeHint();
        hidePortraitSwipeHint();
        settingsPageOpen = false;
        if (settingsPage != null) {
            settingsPage.setVisibility(View.GONE);
        }
        if (landingPage != null) {
            landingPage.setVisibility(View.VISIBLE);
            landingPage.bringToFront();
        }
        if (portraitFooter != null) {
            portraitFooter.setVisibility(View.GONE);
        }
        if (portraitHeader != null) {
            portraitHeader.setVisibility(View.GONE);
        }
        updateVideoCornerMask(0, 0);
        scheduleNavBlurUpdate();
        hideSpeechOverlay();
        chatAutoScroll = true;
        chatPausedByUser = false;
        pendingChatRows.clear();
        updateChatPausedButton();
        setPortraitStreamBarVisible(false);
        if (videoBlockedOverlay != null) {
            videoBlockedOverlay.setVisibility(View.GONE);
        }
        if (chatPanel != null) {
            chatPanel.setVisibility(View.GONE);
        }
        if (followingPanel != null) {
            followingPanel.setVisibility(View.GONE);
        }
        if (compactBar != null) {
            compactBar.setVisibility(View.GONE);
        }
        if (compactBarBlur != null) {
            compactBarBlur.setVisibility(View.GONE);
        }
        if (outsideCloser != null) {
            outsideCloser.setVisibility(View.GONE);
        }
        if (loginBar != null) {
            loginBar.setVisibility(View.GONE);
        }
        if (errorOverlay != null) {
            errorOverlay.setVisibility(View.GONE);
        }
        if (chatClient != null) {
            chatClient.close();
        }
        stopPlaybackService();
        manualOrientation = 1;
        try {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        } catch (Exception ignored) {
        }
        try {
            if (webView != null) {
                webView.stopLoading();
                webView.onPause();
                webView.loadUrl("about:blank");
            }
        } catch (Exception ignored) {
        }
        FollowsClient.Auth auth = readAuth();
        loggedIn = auth.isLoggedIn();
        lastAuthToken = auth.token;
        renderLandingPage();
        loadFollows(auth);
        loadLandingLiveStreams(auth);
        loadLandingCategories(auth);
        loadLandingClips(auth);
        loadLandingShelves(auth);
        loadLandingFollowedCategories(auth);
        loadTwitchFollowedLogins();
        updatePipParams();
    }

    private void loadRecentWatched(String raw) {
        recentWatchedLogins.clear();
        if (raw == null || raw.isEmpty()) {
            return;
        }
        String[] parts = raw.split(",");
        for (int i = 0; i < parts.length && recentWatchedLogins.size() < 20; i++) {
            String login = UiKit.sanitizeChannel(parts[i]);
            if (!login.isEmpty() && !recentWatchedLogins.contains(login)) {
                recentWatchedLogins.add(login);
            }
        }
    }

    private void recordRecentWatched(String login) {
        String ch = UiKit.sanitizeChannel(login);
        if (ch.isEmpty()) {
            return;
        }
        recentWatchedLogins.remove(ch);
        recentWatchedLogins.add(0, ch);
        while (recentWatchedLogins.size() > 20) {
            recentWatchedLogins.remove(recentWatchedLogins.size() - 1);
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < recentWatchedLogins.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(recentWatchedLogins.get(i));
        }
        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                .putString(PREF_RECENT_WATCHED, sb.toString()).apply();
    }

    private void loadLandingLiveStreams(final FollowsClient.Auth auth) {
        landingLiveLoading = true;
        landingLiveError = null;
        final int seq = ++landingLiveSeq;
        if (landingMode && (landingSection == 1 || (landingSection == 0 && landingHomeTab == 1))) {
            renderLandingPage();
        }
        io.execute(new Runnable() {
            @Override
            public void run() {
                final List<FollowsClient.Channel> list = FollowsClient.fetchLiveStreams(auth, LANDING_STREAM_LIMIT);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing() || isDestroyed() || seq != landingLiveSeq) {
                            return;
                        }
                        landingLiveLoading = false;
                        if (list == null || list.isEmpty()) {
                            landingLiveError = "Couldn't load live channels.";
                        } else {
                            landingLiveStreams = list;
                            landingLiveError = null;
                        }
                        if (landingMode && (landingSection == 1
                                || (landingSection == 0 && landingHomeTab == 1))) {
                            renderLandingPage();
                        }
                    }
                });
            }
        });
    }

    private void renderLandingPage() {
        if (landingPage == null || landingList == null) {
            return;
        }
        final int savedScrollY = (!landingResetScroll && landingScroll != null)
                ? landingScroll.getScrollY() : 0;
        if (landingResetScroll) {
            landingResetScroll = false;
            if (landingScroll != null) {
                landingScroll.scrollTo(0, 0);
            }
        }
        updateBottomNav();
        renderLandingTopMenus();
        landingList.removeAllViews();
        if (landingSection == 0) {
            renderLandingHome();
        } else if (landingSection == 1) {
            renderLandingBrowse();
        } else if (landingSection == 2) {
            renderLandingActivityFeed();
        } else {
            renderLandingProfileLanding();
        }
        if (savedScrollY > 0 && landingScroll != null) {
            landingScroll.post(new Runnable() {
                @Override
                public void run() {
                    if (landingScroll != null) {
                        landingScroll.scrollTo(0, savedScrollY);
                    }
                }
            });
        }
        scheduleNavBlurUpdate();
    }

    private void renderLandingTopMenus() {
        if (landingTopMenus == null) {
            return;
        }
        landingTopMenus.removeAllViews();
        if (landingSection == 3) {
            landingTopMenus.setVisibility(View.GONE);
            return;
        }
        landingTopMenus.setVisibility(View.VISIBLE);
        String[] tabs;
        int selected;
        if (landingSection == 0) {
            tabs = new String[] { "Following", "Discover", "Clips" };
            selected = landingHomeTab;
        } else if (landingSection == 1) {
            tabs = new String[] { "Categories", "Live Channels" };
            selected = landingSearchMode ? -1 : landingBrowseTab;
        } else {
            tabs = new String[] { "Notifications", "Whispers", "Shouts" };
            selected = landingActivityTab;
        }
        for (int i = 0; i < tabs.length; i++) {
            final int index = i;
            TextView tv = new TextView(this);
            tv.setText(tabs[i]);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            tv.setSingleLine(true);
            tv.setPadding(UiKit.dpi(this, 15), UiKit.dpi(this, 8), UiKit.dpi(this, 15), UiKit.dpi(this, 8));
            tv.setTextColor(i == selected ? Color.WHITE : LANDING_TEXT);
            if (i == selected) {
                tv.setBackground(UiKit.roundBg(accentColor, 18f, 0, 0, this));
            } else {
                tv.setBackground(UiKit.roundBg(LANDING_CARD, 18f, 0, 0, this));
            }
            tv.setClickable(true);
            tv.setFocusable(true);
            tv.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectLandingTopTab(index);
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = UiKit.dpi(this, 8);
            landingTopMenus.addView(tv, lp);
        }
        if (landingSection == 1) {
            // Dedicated Search button beside the Browse tabs (channels only).
            TextView search = new TextView(this);
            search.setText("Search");
            search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            search.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            search.setSingleLine(true);
            search.setPadding(UiKit.dpi(this, 15), UiKit.dpi(this, 8), UiKit.dpi(this, 15), UiKit.dpi(this, 8));
            search.setTextColor(landingSearchMode ? Color.WHITE : LANDING_TEXT);
            search.setBackground(UiKit.roundBg(landingSearchMode ? accentColor : LANDING_CARD,
                    18f, 0, 0, this));
            search.setClickable(true);
            search.setFocusable(true);
            search.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    landingBrowseTab = 1;
                    landingSearchMode = !landingSearchMode;
                    landingUserSearchQuery = "";
                    landingUserSearchResults = new ArrayList<>();
                    landingUserSearchLoading = false;
                    landingUserSearchSeq++;
                    if (landingUserSearchRunnable != null) {
                        mainHandler.removeCallbacks(landingUserSearchRunnable);
                    }
                    landingResetScroll = true;
                    ensureLandingTabDataLoaded();
                    renderLandingPage();
                }
            });
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.rightMargin = UiKit.dpi(this, 8);
            landingTopMenus.addView(search, slp);
        }
    }

    private interface LandingFilterListener {
        void onSelect(int index);
    }

    private void addLandingHeaderWithFilter(String title, final String[] options, int selected,
                                            final LandingFilterListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(UiKit.dpi(this, 16), UiKit.dpi(this, 12), UiKit.dpi(this, 12), UiKit.dpi(this, 5));
        TextView header = new TextView(this);
        applyLandingHeadSubject(header, title);
        header.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(header);
        final ImageButton filterBtn = new ImageButton(this);
        filterBtn.setImageResource(R.drawable.ic_sort);
        filterBtn.setColorFilter(selected == 0 ? LANDING_TEXT : accentColor);
        filterBtn.setBackgroundResource(android.R.color.transparent);
        filterBtn.setContentDescription("Filter");
        filterBtn.setPadding(UiKit.dpi(this, 6), UiKit.dpi(this, 6), UiKit.dpi(this, 6), UiKit.dpi(this, 6));
        filterBtn.setClickable(true);
        filterBtn.setFocusable(true);
        filterBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PopupMenu popup = new PopupMenu(MainActivity.this, filterBtn);
                for (int i = 0; i < options.length; i++) {
                    popup.getMenu().add(0, i, i, options[i]);
                }
                popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                    @Override
                    public boolean onMenuItemClick(MenuItem item) {
                        listener.onSelect(item.getItemId());
                        return true;
                    }
                });
                popup.show();
            }
        });
        row.addView(filterBtn, new LinearLayout.LayoutParams(UiKit.dpi(this, 32), UiKit.dpi(this, 32)));
        landingList.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void addLandingHeaderWithFilterSearch(String title, final String[] options, int selected,
                                                  final LandingFilterListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(UiKit.dpi(this, 16), UiKit.dpi(this, 12), UiKit.dpi(this, 12), UiKit.dpi(this, 5));
        TextView header = new TextView(this);
        header.setText(title);
        header.setTextColor(LANDING_TEXT);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
        header.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        header.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(header);
        final TextView searchBtn = new TextView(this);
        searchBtn.setText("Search");
        searchBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        searchBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        searchBtn.setTextColor(landingSearchMode ? LANDING_BG : LANDING_TEXT);
        searchBtn.setBackground(landingSearchMode
                ? UiKit.roundBg(LANDING_TEXT, 14f, 0, 0, this)
                : UiKit.roundBg(LANDING_CARD, 14f, 0, 0, this));
        searchBtn.setPadding(UiKit.dpi(this, 12), UiKit.dpi(this, 6), UiKit.dpi(this, 12), UiKit.dpi(this, 6));
        searchBtn.setClickable(true);
        searchBtn.setFocusable(true);
        searchBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                landingSearchMode = !landingSearchMode;
                landingUserSearchQuery = "";
                landingUserSearchResults = new ArrayList<>();
                landingUserSearchLoading = false;
                landingUserSearchSeq++;
                if (landingUserSearchRunnable != null) {
                    mainHandler.removeCallbacks(landingUserSearchRunnable);
                }
                renderLandingPage();
            }
        });
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.rightMargin = UiKit.dpi(this, 8);
        row.addView(searchBtn, slp);
        final ImageButton filterBtn = new ImageButton(this);
        filterBtn.setImageResource(R.drawable.ic_sort);
        filterBtn.setColorFilter(selected == 0 ? LANDING_TEXT : accentColor);
        filterBtn.setBackgroundResource(android.R.color.transparent);
        filterBtn.setContentDescription("Filter");
        filterBtn.setPadding(UiKit.dpi(this, 6), UiKit.dpi(this, 6), UiKit.dpi(this, 6), UiKit.dpi(this, 6));
        filterBtn.setClickable(true);
        filterBtn.setFocusable(true);
        filterBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PopupMenu popup = new PopupMenu(MainActivity.this, filterBtn);
                for (int i = 0; i < options.length; i++) {
                    popup.getMenu().add(0, i, i, options[i]);
                }
                popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                    @Override
                    public boolean onMenuItemClick(MenuItem item) {
                        listener.onSelect(item.getItemId());
                        return true;
                    }
                });
                popup.show();
            }
        });
        row.addView(filterBtn, new LinearLayout.LayoutParams(UiKit.dpi(this, 32), UiKit.dpi(this, 32)));
        landingList.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void addLandingFilterRow(String[] options, int selected, final LandingFilterListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(UiKit.dpi(this, 12), UiKit.dpi(this, 2), UiKit.dpi(this, 12), UiKit.dpi(this, 6));
        for (int i = 0; i < options.length; i++) {
            final int index = i;
            TextView tv = new TextView(this);
            tv.setText(options[i]);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            tv.setSingleLine(true);
            tv.setPadding(UiKit.dpi(this, 12), UiKit.dpi(this, 6), UiKit.dpi(this, 12), UiKit.dpi(this, 6));
            if (i == selected) {
                tv.setTextColor(LANDING_BG);
                tv.setBackground(UiKit.roundBg(LANDING_TEXT, 14f, 0, 0, this));
            } else {
                tv.setTextColor(LANDING_TEXT);
                tv.setBackground(UiKit.roundBg(LANDING_CARD, 14f, 0, 0, this));
            }
            tv.setClickable(true);
            tv.setFocusable(true);
            tv.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    listener.onSelect(index);
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = UiKit.dpi(this, 8);
            row.addView(tv, lp);
        }
        landingList.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void applyLandingHeadSubject(TextView tv, String title) {
        tv.setTextColor(LANDING_TEXT);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        if (title == null) {
            tv.setText("");
            return;
        }
        String trimmed = title.trim();
        int firstSpace = trimmed.indexOf(' ');
        if (firstSpace > 0) {
            SpannableString span = new SpannableString(trimmed);
            span.setSpan(new ForegroundColorSpan(accentColor), 0, firstSpace,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            tv.setText(span);
        } else {
            // One-word headings stay white.
            tv.setText(trimmed);
        }
    }

    private void landingHeader(String title) {
        TextView tv = new TextView(this);
        applyLandingHeadSubject(tv, title);
        tv.setPadding(UiKit.dpi(this, 16), UiKit.dpi(this, 12), UiKit.dpi(this, 16), UiKit.dpi(this, 5));
        landingList.addView(tv);
    }

    private void addLandingExpandableHeader(String title, boolean expanded, View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(UiKit.dpi(this, 16), UiKit.dpi(this, 12), UiKit.dpi(this, 16), UiKit.dpi(this, 5));
        row.setClickable(true);
        row.setFocusable(true);
        TextView tv = new TextView(this);
        applyLandingHeadSubject(tv, title);
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(tv);
        TextView arrow = new TextView(this);
        arrow.setText(expanded ? "\u25BE" : "\u25B8");
        arrow.setTextColor(LANDING_TEXT);
        arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        row.addView(arrow);
        row.setOnClickListener(onClick);
        landingList.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void landingEmpty(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(LANDING_MUTED);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        tv.setPadding(UiKit.dpi(this, 16), UiKit.dpi(this, 4), UiKit.dpi(this, 16), UiKit.dpi(this, 12));
        landingList.addView(tv);
    }

    private void renderLandingHome() {
        if (landingHomeTab == 0) {
            renderLandingHomeFollowing();
        } else if (landingHomeTab == 1) {
            renderLandingHomeLive();
        } else {
            renderLandingHomeClips();
        }
    }

    private void renderLandingHomeFollowing() {
        if (!loggedIn) {
            landingList.addView(buildLandingState("Log in with Twitch to see channels you follow.",
                    "Log in with Twitch", new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            startDeviceLogin();
                        }
                    }));
            return;
        }
        List<FollowsClient.Channel> all = followsResult != null && followsResult.channels != null
                ? new ArrayList<>(followsResult.channels) : new ArrayList<FollowsClient.Channel>();
        if (followsLoading && all.isEmpty()) {
            landingList.addView(buildLandingState("Loading followed channels...", null, null));
            return;
        }
        if (followsResult != null && followsResult.error != null && all.isEmpty()) {
            landingList.addView(buildLandingState("Couldn't load followed channels.\n" + followsResult.error,
                    "Try again", new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            loadFollows(readAuth());
                        }
                    }));
            return;
        }
        if (all.isEmpty()) {
            landingList.addView(buildLandingState("No followed channels yet.",
                    "Refresh", new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            loadFollows(readAuth());
                        }
                    }));
            return;
        }
        List<FollowsClient.Channel> live = new ArrayList<>();
        List<FollowsClient.Channel> offline = new ArrayList<>();
        Map<String, FollowsClient.Channel> byLogin = new HashMap<>();
        for (int i = 0; i < all.size(); i++) {
            FollowsClient.Channel ch = all.get(i);
            if (ch.login == null || ch.login.isEmpty()) {
                continue;
            }
            String login = ch.login.toLowerCase(Locale.US);
            byLogin.put(login, ch);
            if (ch.live) {
                live.add(ch);
            } else {
                offline.add(ch);
            }
        }

        final List<FollowsClient.Channel> liveForSort = new ArrayList<>(live);
        addLandingHeaderWithFilter("Live Now",
                new String[] { "Recommended For You", "Viewers (High to Low)" }, landingLiveNowFilter,
                new LandingFilterListener() {
                    @Override
                    public void onSelect(int index) {
                        landingLiveNowFilter = index;
                        renderLandingPage();
                    }
                });
        if (liveForSort.isEmpty()) {
            landingEmpty("No followed channels are live right now.");
        } else {
            if (landingLiveNowFilter == 1) {
                Collections.sort(liveForSort, new Comparator<FollowsClient.Channel>() {
                    @Override
                    public int compare(FollowsClient.Channel a, FollowsClient.Channel b) {
                        return Long.compare(b.viewers, a.viewers);
                    }
                });
            } else {
                Collections.sort(liveForSort, new Comparator<FollowsClient.Channel>() {
                    @Override
                    public int compare(FollowsClient.Channel a, FollowsClient.Channel b) {
                        return Integer.compare(a.order, b.order);
                    }
                });
            }
            for (int i = 0; i < liveForSort.size(); i++) {
                landingList.addView(buildLandingStreamRow(liveForSort.get(i)));
            }
        }

        landingHeader("Followed Categories");
        if (landingFollowedCategoriesLoading && landingFollowedCategories.isEmpty()) {
            landingEmpty("Loading followed categories...");
        } else if (landingFollowedCategories.isEmpty()) {
            landingEmpty("No followed categories yet.");
        } else {
            HorizontalScrollView hs = new HorizontalScrollView(this);
            hs.setHorizontalScrollBarEnabled(false);
            LinearLayout cards = new LinearLayout(this);
            cards.setOrientation(LinearLayout.HORIZONTAL);
            cards.setPadding(0, UiKit.dpi(this, 2), 0, UiKit.dpi(this, 6));
            for (int i = 0; i < landingFollowedCategories.size(); i++) {
                cards.addView(buildFollowingCategoryCard(landingFollowedCategories.get(i)));
            }
            hs.addView(cards, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout.LayoutParams hslp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hslp.leftMargin = UiKit.dpi(this, 16);
            hslp.rightMargin = UiKit.dpi(this, 16);
            landingList.addView(hs, hslp);
        }

        landingHeader("Continue Watching");
        List<FollowsClient.Channel> cont = new ArrayList<>();
        HashSet<String> contSeen = new HashSet<>();
        for (int i = 0; i < recentWatchedLogins.size(); i++) {
            String login = recentWatchedLogins.get(i);
            FollowsClient.Channel ch = byLogin.get(login);
            if (ch != null && ch.live && contSeen.add(login)) {
                cont.add(ch);
            }
        }
        if (cont.isEmpty()) {
            landingEmpty("Nothing to continue watching yet.");
        } else {
            for (int i = 0; i < cont.size(); i++) {
                landingList.addView(buildLandingStreamRow(cont.get(i)));
            }
        }

        final int offlineCount = offline.size();
        addLandingExpandableHeader("Offline Channels" + (offlineCount > 0 ? " (" + offlineCount + ")" : ""),
                landingOfflineExpanded, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        landingOfflineExpanded = !landingOfflineExpanded;
                        renderLandingPage();
                    }
                });
        if (landingOfflineExpanded) {
            if (offline.isEmpty()) {
                landingEmpty("No offline followed channels.");
            } else {
                for (int i = 0; i < offline.size(); i++) {
                    landingList.addView(buildLandingOfflineRow(offline.get(i)));
                }
            }
        }
    }

    private List<FollowsClient.Channel> recommendedLiveChannels() {
        LinkedHashMap<String, FollowsClient.Channel> ordered = new LinkedHashMap<>();
        String catFilter = landingCategoryFilter == null ? "" : landingCategoryFilter.trim();
        // Recommended For You: Twitch front-page shelf ordering first.
        for (int s = 0; s < landingShelves.size(); s++) {
            List<FollowsClient.Channel> shelfChannels = landingShelves.get(s).channels;
            for (int i = 0; i < shelfChannels.size(); i++) {
                FollowsClient.Channel ch = shelfChannels.get(i);
                if (ch.login == null) {
                    continue;
                }
                String login = ch.login.toLowerCase(Locale.US);
                if (ordered.containsKey(login) || isChannelFollowed(login)) {
                    continue;
                }
                if (!catFilter.isEmpty()) {
                    String game = ch.gameName == null ? "" : ch.gameName.trim();
                    if (!game.equalsIgnoreCase(catFilter)) {
                        continue;
                    }
                }
                ordered.put(login, ch);
            }
        }
        for (int i = 0; i < landingLiveStreams.size(); i++) {
            FollowsClient.Channel ch = landingLiveStreams.get(i);
            if (ch.login == null) {
                continue;
            }
            String login = ch.login.toLowerCase(Locale.US);
            if (ordered.containsKey(login) || isChannelFollowed(login)) {
                continue;
            }
            if (!catFilter.isEmpty()) {
                String game = ch.gameName == null ? "" : ch.gameName.trim();
                if (!game.equalsIgnoreCase(catFilter)) {
                    continue;
                }
            }
            ordered.put(login, ch);
        }
        return new ArrayList<>(ordered.values());
    }

    private List<FollowsClient.Channel> sortLandingChannelList(List<FollowsClient.Channel> src, int filter) {
        List<FollowsClient.Channel> out = new ArrayList<>(src);
        if (filter == 1) {
            Collections.sort(out, new Comparator<FollowsClient.Channel>() {
                @Override
                public int compare(FollowsClient.Channel a, FollowsClient.Channel b) {
                    return Long.compare(b.viewers, a.viewers);
                }
            });
        } else if (filter == 2) {
            Collections.sort(out, new Comparator<FollowsClient.Channel>() {
                @Override
                public int compare(FollowsClient.Channel a, FollowsClient.Channel b) {
                    String sa = a.startedAt == null ? "" : a.startedAt;
                    String sb = b.startedAt == null ? "" : b.startedAt;
                    int c = sb.compareTo(sa);
                    if (c != 0) {
                        return c;
                    }
                    return Long.compare(b.viewers, a.viewers);
                }
            });
        }
        return out;
    }

    private void addCategoryFilterChip() {
        if (landingCategoryFilter == null || landingCategoryFilter.isEmpty()) {
            return;
        }
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(UiKit.dpi(this, 12), UiKit.dpi(this, 2), UiKit.dpi(this, 12), UiKit.dpi(this, 6));
        TextView chip = new TextView(this);
        chip.setText(landingCategoryFilter + "  \u2715");
        chip.setTextColor(Color.WHITE);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        chip.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        chip.setPadding(UiKit.dpi(this, 12), UiKit.dpi(this, 6), UiKit.dpi(this, 12), UiKit.dpi(this, 6));
        chip.setBackground(UiKit.roundBg(accentColor, 14f, 0, 0, this));
        chip.setClickable(true);
        chip.setFocusable(true);
        chip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                landingCategoryFilter = "";
                landingCategoryStreams = new ArrayList<>();
                landingCategoryStreamsSeq++;
                landingCategoryStreamsLoading = false;
                renderLandingPage();
            }
        });
        row.addView(chip);
        landingList.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void renderLandingHomeLive() {
        addLandingHeaderWithFilter("For You",
                new String[] { "Recommended For You", "Viewers (High to Low)", "Recently Started" },
                landingLiveChannelsFilter, new LandingFilterListener() {
                    @Override
                    public void onSelect(int index) {
                        landingLiveChannelsFilter = index;
                        if (index != 0) {
                            landingShelfDetailTitle = "";
                            landingShelfDetailShelf = null;
                        }
                        landingResetScroll = true;
                        renderLandingPage();
                    }
                });
        if (landingLiveChannelsFilter == 0) {
            if (!landingShelfDetailTitle.isEmpty()) {
                renderLandingShelfDetail();
                return;
            }
            if (landingShelvesLoading && landingShelves.isEmpty()) {
                landingEmpty("Loading recommendations...");
                return;
            }
            if (landingShelves.isEmpty()) {
                landingList.addView(buildLandingState("No recommendations available right now.", "Try again",
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                loadLandingShelves(readAuth());
                            }
                        }));
                return;
            }
            for (int s = 0; s < landingShelves.size(); s++) {
                FollowsClient.Shelf shelf = landingShelves.get(s);
                if (shelf.title != null && !shelf.title.isEmpty()) {
                    addLandingShelfHeader(shelf);
                }
                if (shelf.categoryShelf) {
                    renderShelfCategories(shelf);
                } else {
                    renderShelfChannels(shelf);
                }
            }
            return;
        }
        if (landingLiveLoading && landingLiveStreams.isEmpty()) {
            landingEmpty("Loading live channels...");
            return;
        }
        if (landingLiveError != null && landingLiveStreams.isEmpty()) {
            landingList.addView(buildLandingState(landingLiveError, "Try again",
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            loadLandingLiveStreams(readAuth());
                        }
                    }));
            return;
        }
        List<FollowsClient.Channel> recommended = sortLandingChannelList(
                recommendedLiveChannels(), landingLiveChannelsFilter);
        if (recommended.isEmpty()) {
            landingEmpty("No live channels available right now.");
        } else {
            for (int i = 0; i < recommended.size(); i++) {
                landingList.addView(buildLandingStreamRow(recommended.get(i)));
            }
        }
    }

    private void addLandingShelfHeader(final FollowsClient.Shelf shelf) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(UiKit.dpi(this, 16), UiKit.dpi(this, 10), UiKit.dpi(this, 16), UiKit.dpi(this, 5));
        TextView title = new TextView(this);
        title.setText(shelf.title);
        title.setTextColor(LANDING_TEXT);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(title);
        TextView more = new TextView(this);
        more.setText("More");
        more.setTextColor(accentColor);
        more.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        more.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        more.setPadding(UiKit.dpi(this, 12), UiKit.dpi(this, 6), UiKit.dpi(this, 12), UiKit.dpi(this, 6));
        more.setBackground(UiKit.roundBg(LANDING_CARD, 14f, 0, 0, this));
        more.setClickable(true);
        more.setFocusable(true);
        more.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openLandingShelfDetail(shelf);
            }
        });
        row.addView(more, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        landingList.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void openLandingShelfDetail(final FollowsClient.Shelf shelf) {
        if (shelf == null || shelf.title == null) {
            return;
        }
        landingShelfDetailTitle = shelf.title;
        landingShelfDetailShelf = shelf;
        landingShelfDetailLoading = true;
        landingResetScroll = true;
        final int seq = ++landingShelfDetailSeq;
        renderLandingPage();
        final String title = shelf.title;
        final FollowsClient.Auth auth = readAuth();
        io.execute(new Runnable() {
            @Override
            public void run() {
                final FollowsClient.Shelf more = FollowsClient.fetchShelfMore(auth, title, 40);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing() || isDestroyed() || seq != landingShelfDetailSeq
                                || !title.equals(landingShelfDetailTitle)) {
                            return;
                        }
                        landingShelfDetailLoading = false;
                        if (more != null && (!more.categories.isEmpty() || !more.channels.isEmpty())) {
                            landingShelfDetailShelf = more;
                        }
                        if (landingMode && landingSection == 0 && landingHomeTab == 1
                                && landingLiveChannelsFilter == 0) {
                            renderLandingPage();
                        }
                    }
                });
            }
        });
    }

    private void renderLandingShelfDetail() {
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(UiKit.dpi(this, 12), UiKit.dpi(this, 6), UiKit.dpi(this, 16), UiKit.dpi(this, 4));
        TextView back = new TextView(this);
        back.setText("\u2190 Back");
        back.setTextColor(accentColor);
        back.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        back.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        back.setPadding(UiKit.dpi(this, 10), UiKit.dpi(this, 8), UiKit.dpi(this, 10), UiKit.dpi(this, 8));
        back.setBackground(UiKit.roundBg(LANDING_CARD, 14f, 0, 0, this));
        back.setClickable(true);
        back.setFocusable(true);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                landingShelfDetailSeq++;
                landingShelfDetailTitle = "";
                landingShelfDetailShelf = null;
                landingShelfDetailLoading = false;
                landingResetScroll = true;
                renderLandingPage();
            }
        });
        top.addView(back);
        TextView title = new TextView(this);
        title.setText(landingShelfDetailTitle);
        title.setTextColor(LANDING_TEXT);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.leftMargin = UiKit.dpi(this, 10);
        top.addView(title, tlp);
        landingList.addView(top, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        FollowsClient.Shelf shelf = landingShelfDetailShelf;
        if (shelf == null || (shelf.categories.isEmpty() && shelf.channels.isEmpty())) {
            landingEmpty(landingShelfDetailLoading ? "Loading..." : "Nothing available for this shelf.");
            return;
        }
        if (shelf.categoryShelf) {
            for (int i = 0; i < shelf.categories.size(); i++) {
                landingList.addView(buildLandingCategoryRow(shelf.categories.get(i)));
            }
        } else {
            for (int i = 0; i < shelf.channels.size(); i++) {
                landingList.addView(buildLandingStreamRow(shelf.channels.get(i)));
            }
        }
        if (landingShelfDetailLoading) {
            TextView loading = new TextView(this);
            loading.setText("Loading more...");
            loading.setTextColor(LANDING_MUTED);
            loading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            loading.setGravity(Gravity.CENTER);
            loading.setPadding(UiKit.dpi(this, 16), UiKit.dpi(this, 12), UiKit.dpi(this, 16), UiKit.dpi(this, 16));
            landingList.addView(loading);
        }
    }

    private View buildLandingCategoryRow(final FollowsClient.Category cat) {
        final String catName = cat.displayName == null || cat.displayName.isEmpty() ? cat.name : cat.displayName;
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(UiKit.dpi(this, 14), UiKit.dpi(this, 6), UiKit.dpi(this, 14), UiKit.dpi(this, 6));
        row.setClickable(true);
        row.setFocusable(true);
        int artW = UiKit.dpi(this, 52);
        int artH = UiKit.dpi(this, 68);
        FrameLayout artWrap = new FrameLayout(this);
        artWrap.setBackground(UiKit.roundBg(LANDING_CARD_ALT, 6f, 0, 0, this));
        artWrap.setClipToOutline(true);
        ImageView art = new ImageView(this);
        art.setScaleType(ImageView.ScaleType.CENTER_CROP);
        artWrap.addView(art, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (cat.boxArtUrl != null && !cat.boxArtUrl.isEmpty()) {
            bindRemoteImage(art, cat.boxArtUrl, artH);
        }
        LinearLayout.LayoutParams alr = new LinearLayout.LayoutParams(artW, artH);
        alr.rightMargin = UiKit.dpi(this, 12);
        row.addView(artWrap, alr);
        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        TextView name = new TextView(this);
        name.setText(catName);
        name.setTextColor(LANDING_TEXT);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        name.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        name.setSingleLine(true);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        info.addView(name);
        if (cat.viewers > 0L) {
            TextView viewers = new TextView(this);
            viewers.setText(UiKit.formatViewers(cat.viewers) + " viewers");
            viewers.setTextColor(LANDING_MUTED);
            viewers.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            vlp.topMargin = UiKit.dpi(this, 3);
            info.addView(viewers, vlp);
        }
        row.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                landingCategoryFilter = catName;
                landingCategoryStreams = new ArrayList<>();
                landingBrowseTab = 1;
                landingSection = 1;
                landingShelfDetailTitle = "";
                landingShelfDetailShelf = null;
                landingResetScroll = true;
                loadLandingCategoryStreams(readAuth(), catName);
                renderLandingPage();
            }
        });
        return row;
    }

    private void renderShelfCategories(FollowsClient.Shelf shelf) {
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout cards = new LinearLayout(this);
        cards.setOrientation(LinearLayout.HORIZONTAL);
        cards.setPadding(0, UiKit.dpi(this, 2), 0, UiKit.dpi(this, 6));
        for (int i = 0; i < shelf.categories.size(); i++) {
            cards.addView(buildFollowingCategoryCard(shelf.categories.get(i)));
        }
        hs.addView(cards, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams hslp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hslp.leftMargin = UiKit.dpi(this, 16);
        hslp.rightMargin = UiKit.dpi(this, 16);
        landingList.addView(hs, hslp);
    }

    private void renderShelfChannels(FollowsClient.Shelf shelf) {
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout cards = new LinearLayout(this);
        cards.setOrientation(LinearLayout.HORIZONTAL);
        cards.setPadding(0, UiKit.dpi(this, 2), 0, UiKit.dpi(this, 8));
        for (int i = 0; i < shelf.channels.size(); i++) {
            cards.addView(buildShelfChannelCard(shelf.channels.get(i)));
        }
        hs.addView(cards, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams hslp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hslp.leftMargin = UiKit.dpi(this, 16);
        hslp.rightMargin = UiKit.dpi(this, 16);
        landingList.addView(hs, hslp);
    }

    private View buildShelfChannelCard(final FollowsClient.Channel ch) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        int cardW = UiKit.dpi(this, 176);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(cardW, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.rightMargin = UiKit.dpi(this, 10);
        card.setLayoutParams(clp);
        card.setClickable(true);
        card.setFocusable(true);

        FrameLayout thumbWrap = new FrameLayout(this);
        thumbWrap.setBackground(UiKit.roundBg(LANDING_CARD_ALT, 10f, 0, 0, this));
        thumbWrap.setClipToOutline(true);
        int thumbW = cardW;
        int thumbH = UiKit.dpi(this, 99);
        ImageView thumb = new ImageView(this);
        thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
        thumbWrap.addView(thumb, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        String thumbUrl = ch.thumbnailUrl != null && !ch.thumbnailUrl.isEmpty()
                ? ch.thumbnailUrl : FollowsClient.thumbnailUrl(ch.login);
        bindRemoteImage(thumb, thumbUrl, thumbH);
        if (ch.live) {
            TextView viewers = new TextView(this);
            viewers.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            viewers.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            viewers.setTextColor(Color.WHITE);
            viewers.setPadding(UiKit.dpi(this, 5), UiKit.dpi(this, 2), UiKit.dpi(this, 5), UiKit.dpi(this, 2));
            viewers.setBackground(UiKit.roundBg(0xCC000000, 4f, 0, 0, this));
            android.text.SpannableString badge = new android.text.SpannableString(
                    "\u25CF " + UiKit.formatViewers(ch.viewers));
            badge.setSpan(new ForegroundColorSpan(accentColor), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            viewers.setText(badge);
            FrameLayout.LayoutParams vlp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM | Gravity.START);
            vlp.leftMargin = UiKit.dpi(this, 5);
            vlp.bottomMargin = UiKit.dpi(this, 5);
            thumbWrap.addView(viewers, vlp);
        }
        card.addView(thumbWrap, new LinearLayout.LayoutParams(thumbW, thumbH));

        LinearLayout nameRow = new LinearLayout(this);
        nameRow.setOrientation(LinearLayout.HORIZONTAL);
        nameRow.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout avatarWrap = new FrameLayout(this);
        avatarWrap.setBackground(UiKit.roundBg(0xFF2D2347, 11f, 0, 0, this));
        avatarWrap.setClipToOutline(true);
        String display = ch.displayName == null || ch.displayName.isEmpty() ? ch.login : ch.displayName;
        TextView initial = new TextView(this);
        initial.setText(display.isEmpty() ? "?" : display.substring(0, 1).toUpperCase(Locale.US));
        initial.setTextColor(accentColorSoft);
        initial.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
        initial.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        initial.setGravity(Gravity.CENTER);
        avatarWrap.addView(initial, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (ch.avatarUrl != null && !ch.avatarUrl.isEmpty()) {
            ImageView avatar = new ImageView(this);
            avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
            avatarWrap.addView(avatar, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            bindRemoteImage(avatar, ch.avatarUrl, UiKit.dpi(this, 22));
        }
        LinearLayout.LayoutParams avlp = new LinearLayout.LayoutParams(UiKit.dpi(this, 22), UiKit.dpi(this, 22));
        avlp.rightMargin = UiKit.dpi(this, 6);
        nameRow.addView(avatarWrap, avlp);
        TextView name = new TextView(this);
        name.setText(display);
        name.setTextColor(LANDING_TEXT);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        name.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        name.setSingleLine(true);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        nameRow.addView(name);
        LinearLayout.LayoutParams nrlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nrlp.topMargin = UiKit.dpi(this, 6);
        card.addView(nameRow, nrlp);
        TextView title = new TextView(this);
        title.setText(ch.title == null ? "" : ch.title);
        title.setTextColor(LANDING_TEXT);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        title.setMaxLines(2);
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        title.setLineSpacing(0f, 1.05f);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = UiKit.dpi(this, 3);
        card.addView(title, tlp);
        TextView game = new TextView(this);
        game.setText(ch.gameName == null ? "" : ch.gameName);
        game.setTextColor(0xFFC0C0C9);
        game.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        game.setSingleLine(true);
        game.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        glp.topMargin = UiKit.dpi(this, 2);
        card.addView(game, glp);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openStreamFromLanding(ch.login);
            }
        });
        return card;
    }

    private void renderLandingHomeClips() {
        landingHeader("Popular Clips");
        if (landingClipsLoading && landingClips.isEmpty()) {
            landingEmpty("Loading clips...");
            return;
        }
        if (landingClips.isEmpty()) {
            landingList.addView(buildLandingState("No clips available right now.", "Try again",
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            loadLandingClips(readAuth());
                        }
                    }));
            return;
        }
        List<FollowsClient.Clip> shown = new ArrayList<>(landingClips);
        Collections.sort(shown, new Comparator<FollowsClient.Clip>() {
            @Override
            public int compare(FollowsClient.Clip a, FollowsClient.Clip b) {
                return Long.compare(b.viewCount, a.viewCount);
            }
        });
        if (shown.isEmpty()) {
            landingEmpty("No popular clips available right now.");
            return;
        }
        for (int i = 0; i < shown.size(); i++) {
            landingList.addView(buildLandingClipCard(shown.get(i)));
        }
        if (landingClipsLoading) {
            TextView loading = new TextView(this);
            loading.setText("Loading more clips...");
            loading.setTextColor(LANDING_MUTED);
            loading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            loading.setGravity(Gravity.CENTER);
            loading.setPadding(UiKit.dpi(this, 16), UiKit.dpi(this, 12), UiKit.dpi(this, 16), UiKit.dpi(this, 16));
            landingList.addView(loading);
        }
    }

    private String categoryBoxArt(String categoryName) {
        if (categoryName == null || categoryName.isEmpty()) {
            return "";
        }
        for (int i = 0; i < landingCategories.size(); i++) {
            FollowsClient.Category c = landingCategories.get(i);
            if (categoryName.equalsIgnoreCase(c.displayName) || categoryName.equalsIgnoreCase(c.name)) {
                return c.boxArtUrl == null ? "" : c.boxArtUrl;
            }
        }
        return "";
    }

    private View buildFollowingCategoryCard(final FollowsClient.Category cat) {
        final String categoryName = cat.displayName == null || cat.displayName.isEmpty() ? cat.name : cat.displayName;
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                UiKit.dpi(this, 112), ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.rightMargin = UiKit.dpi(this, 8);
        card.setLayoutParams(clp);
        card.setClickable(true);
        card.setFocusable(true);

        FrameLayout artWrap = new FrameLayout(this);
        artWrap.setBackground(UiKit.roundBg(LANDING_CARD_ALT, 10f, 0, 0, this));
        artWrap.setClipToOutline(true);
        int artH = UiKit.dpi(this, 76);
        String boxArt = cat.boxArtUrl == null ? "" : cat.boxArtUrl;
        if (!boxArt.isEmpty()) {
            ImageView art = new ImageView(this);
            art.setScaleType(ImageView.ScaleType.CENTER_CROP);
            artWrap.addView(art, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            bindRemoteImage(art, boxArt, artH);
        } else {
            TextView initial = new TextView(this);
            initial.setText(categoryName.isEmpty() ? "?" : categoryName.substring(0, 1).toUpperCase(Locale.US));
            initial.setTextColor(LANDING_TEXT);
            initial.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
            initial.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            initial.setGravity(Gravity.CENTER);
            artWrap.addView(initial, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        card.addView(artWrap, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, artH));

        TextView label = new TextView(this);
        label.setText(categoryName);
        label.setTextColor(0xFFC9C9D4);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        label.setSingleLine(true);
        label.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.topMargin = UiKit.dpi(this, 5);
        card.addView(label, llp);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                landingCategoryFilter = categoryName;
                landingCategoryStreams = new ArrayList<>();
                landingSection = 1;
                landingBrowseTab = 1;
                loadLandingCategoryStreams(readAuth(), categoryName);
                renderLandingPage();
            }
        });
        return card;
    }

    private View buildFollowingCategoryCard(final String categoryName) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                UiKit.dpi(this, 112), ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.rightMargin = UiKit.dpi(this, 8);
        card.setLayoutParams(clp);
        card.setClickable(true);
        card.setFocusable(true);

        FrameLayout artWrap = new FrameLayout(this);
        artWrap.setBackground(UiKit.roundBg(LANDING_CARD_ALT, 10f, 0, 0, this));
        artWrap.setClipToOutline(true);
        int artH = UiKit.dpi(this, 76);
        artWrap.addView(new View(this), new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        String boxArt = categoryBoxArt(categoryName);
        if (!boxArt.isEmpty()) {
            ImageView art = new ImageView(this);
            art.setScaleType(ImageView.ScaleType.CENTER_CROP);
            artWrap.addView(art, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            bindRemoteImage(art, boxArt, artH);
        } else {
            TextView initial = new TextView(this);
            initial.setText(categoryName.isEmpty() ? "?" : categoryName.substring(0, 1).toUpperCase(Locale.US));
            initial.setTextColor(LANDING_TEXT);
            initial.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
            initial.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            initial.setGravity(Gravity.CENTER);
            artWrap.addView(initial, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        card.addView(artWrap, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, artH));

        TextView label = new TextView(this);
        label.setText(categoryName);
        // Category labels under Live Now are light gray.
        label.setTextColor(0xFFC9C9D4);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        label.setSingleLine(true);
        label.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.topMargin = UiKit.dpi(this, 5);
        card.addView(label, llp);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                landingCategoryFilter = categoryName;
                landingSection = 1;
                landingBrowseTab = 1;
                ensureLandingTabDataLoaded();
                renderLandingPage();
            }
        });
        return card;
    }

    private View buildLandingOfflineRow(final FollowsClient.Channel ch) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(UiKit.dpi(this, 16), UiKit.dpi(this, 8), UiKit.dpi(this, 16), UiKit.dpi(this, 8));
        TypedValue out = new TypedValue();
        getTheme().resolveAttribute(android.R.attr.selectableItemBackground, out, true);
        row.setBackgroundResource(out.resourceId);
        row.setClickable(true);
        row.setFocusable(true);

        FrameLayout avatarWrap = new FrameLayout(this);
        avatarWrap.setBackground(UiKit.roundBg(0xFF2D2347, 20f, 0, 0, this));
        avatarWrap.setClipToOutline(true);
        String display = ch.displayName == null || ch.displayName.isEmpty() ? ch.login : ch.displayName;
        TextView initial = new TextView(this);
        initial.setText(display.isEmpty() ? "?" : display.substring(0, 1).toUpperCase(Locale.US));
        initial.setTextColor(accentColorSoft);
        initial.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
        initial.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        initial.setGravity(Gravity.CENTER);
        avatarWrap.addView(initial, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (ch.avatarUrl != null && !ch.avatarUrl.isEmpty()) {
            ImageView avatar = new ImageView(this);
            avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
            avatarWrap.addView(avatar, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            bindRemoteImage(avatar, ch.avatarUrl, UiKit.dpi(this, 40));
        }
        row.addView(avatarWrap, new LinearLayout.LayoutParams(UiKit.dpi(this, 40), UiKit.dpi(this, 40)));

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        ilp.leftMargin = UiKit.dpi(this, 12);
        info.setLayoutParams(ilp);
        TextView name = new TextView(this);
        name.setText(display);
        name.setTextColor(LANDING_TEXT);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        name.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        name.setSingleLine(true);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        info.addView(name);
        TextView status = new TextView(this);
        status.setText("Offline");
        status.setTextColor(LANDING_MUTED);
        status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = UiKit.dpi(this, 2);
        info.addView(status, slp);
        row.addView(info);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openStreamFromLanding(ch.login);
            }
        });
        return row;
    }

    private View buildLandingClipCard(final FollowsClient.Clip clip) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(UiKit.dpi(this, 8), UiKit.dpi(this, 8), UiKit.dpi(this, 8), UiKit.dpi(this, 8));
        card.setBackground(null);
        card.setClickable(true);
        card.setFocusable(true);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.leftMargin = UiKit.dpi(this, 12);
        clp.rightMargin = UiKit.dpi(this, 12);
        clp.topMargin = UiKit.dpi(this, 5);
        clp.bottomMargin = UiKit.dpi(this, 5);
        card.setLayoutParams(clp);

        int thumbW = UiKit.dpi(this, 150);
        int thumbH = UiKit.dpi(this, 84);
        FrameLayout thumbWrap = new FrameLayout(this);
        thumbWrap.setBackground(UiKit.roundBg(LANDING_CARD_ALT, 10f, 0, 0, this));
        thumbWrap.setClipToOutline(true);
        ImageView thumb = new ImageView(this);
        thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
        thumbWrap.addView(thumb, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (clip.thumbnailUrl != null && !clip.thumbnailUrl.isEmpty()) {
            bindRemoteImage(thumb, clip.thumbnailUrl, thumbH);
        }
        card.addView(thumbWrap, new LinearLayout.LayoutParams(thumbW, thumbH));

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        ilp.leftMargin = UiKit.dpi(this, 12);
        info.setLayoutParams(ilp);
        TextView title = new TextView(this);
        title.setText(clip.title == null ? "" : clip.title);
        title.setTextColor(LANDING_TEXT);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        title.setMaxLines(2);
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        title.setLineSpacing(0f, 1.08f);
        info.addView(title);
        TextView streamer = new TextView(this);
        streamer.setText(clip.broadcasterName == null ? "" : clip.broadcasterName);
        streamer.setTextColor(LANDING_MUTED);
        streamer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        streamer.setSingleLine(true);
        streamer.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = UiKit.dpi(this, 4);
        info.addView(streamer, slp);
        TextView meta = new TextView(this);
        String game = clip.gameName == null ? "" : clip.gameName.trim();
        String views = UiKit.formatViewers(clip.viewCount) + " views";
        String dur = formatClipDuration(clip.duration);
        meta.setText(game.isEmpty() ? views + " \u00B7 " + dur : game + " \u00B7 " + views + " \u00B7 " + dur);
        meta.setTextColor(LANDING_MUTED);
        meta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        meta.setSingleLine(true);
        meta.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mlp.topMargin = UiKit.dpi(this, 3);
        info.addView(meta, mlp);
        card.addView(info);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openClipInBrowser(clip);
            }
        });
        return card;
    }

    private static String formatClipDuration(double seconds) {
        long total = Math.max(0L, Math.round(seconds));
        return String.format(Locale.US, "%d:%02d", total / 60L, total % 60L);
    }

    private void renderLandingBrowse() {
        if (landingBrowseTab == 0) {
            renderLandingBrowseCategories();
        } else {
            renderLandingBrowseLiveChannels();
        }
    }

    private void renderLandingBrowseCategories() {
        addLandingHeaderWithFilter("Categories",
                new String[] { "Recommended For You", "Viewers (High to Low)" }, landingCategoriesFilter,
                new LandingFilterListener() {
                    @Override
                    public void onSelect(int index) {
                        landingCategoriesFilter = index;
                        renderLandingPage();
                    }
                });
        if (landingCategoriesLoading && landingCategories.isEmpty()) {
            landingList.addView(buildLandingState("Loading categories...", null, null));
            return;
        }
        if (landingCategories.isEmpty()) {
            landingList.addView(buildLandingState("No categories available right now.", "Try again",
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            loadLandingCategories(readAuth());
                        }
                    }));
            return;
        }
        List<FollowsClient.Category> cats;
        if (landingCategoriesFilter == 1) {
            cats = new ArrayList<>(landingCategories);
            Collections.sort(cats, new Comparator<FollowsClient.Category>() {
                @Override
                public int compare(FollowsClient.Category a, FollowsClient.Category b) {
                    return Long.compare(b.viewers, a.viewers);
                }
            });
        } else {
            LinkedHashMap<String, FollowsClient.Category> ordered = new LinkedHashMap<>();
            for (int s = 0; s < landingShelves.size(); s++) {
                List<FollowsClient.Category> sc = landingShelves.get(s).categories;
                for (int i = 0; i < sc.size(); i++) {
                    FollowsClient.Category c = sc.get(i);
                    String key = c.displayName == null ? c.name : c.displayName;
                    if (key != null && !key.isEmpty() && !ordered.containsKey(key.toLowerCase(Locale.US))) {
                        ordered.put(key.toLowerCase(Locale.US), c);
                    }
                }
            }
            for (int i = 0; i < landingCategories.size(); i++) {
                FollowsClient.Category c = landingCategories.get(i);
                String key = c.displayName == null ? c.name : c.displayName;
                if (key != null && !key.isEmpty() && !ordered.containsKey(key.toLowerCase(Locale.US))) {
                    ordered.put(key.toLowerCase(Locale.US), c);
                }
            }
            cats = new ArrayList<>(ordered.values());
        }
        final int columns = 3;
        LinearLayout row = null;
        for (int i = 0; i < cats.size(); i++) {
            if (i % columns == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.TOP);
                row.setPadding(UiKit.dpi(this, 8), UiKit.dpi(this, 4), UiKit.dpi(this, 8), UiKit.dpi(this, 4));
                landingList.addView(row, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            View card = buildLandingCategoryCard(cats.get(i));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.leftMargin = UiKit.dpi(this, 4);
            lp.rightMargin = UiKit.dpi(this, 4);
            row.addView(card, lp);
            if (i % columns == columns - 1) {
                row = null;
            }
        }
        if (row != null) {
            for (int k = 0; k < columns - (cats.size() % columns); k++) {
                Space filler = new Space(this);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, 1, 1f);
                lp.leftMargin = UiKit.dpi(this, 4);
                lp.rightMargin = UiKit.dpi(this, 4);
                row.addView(filler, lp);
            }
        }
    }

    private View buildLandingCategoryCard(final FollowsClient.Category cat) {
        final String catName = cat.displayName == null || cat.displayName.isEmpty() ? cat.name : cat.displayName;
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(UiKit.dpi(this, 4), UiKit.dpi(this, 4), UiKit.dpi(this, 4), UiKit.dpi(this, 6));
        card.setBackgroundColor(Color.TRANSPARENT);
        card.setClickable(true);
        card.setFocusable(true);

        FrameLayout artWrap = new FrameLayout(this);
        artWrap.setBackground(UiKit.roundBg(LANDING_CARD_ALT, 12f, 0, 0, this));
        artWrap.setClipToOutline(true);
        ImageView art = new ImageView(this);
        art.setScaleType(ImageView.ScaleType.CENTER_CROP);
        artWrap.addView(art, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        int artH = UiKit.dpi(this, 138);
        if (cat.boxArtUrl != null && !cat.boxArtUrl.isEmpty()) {
            bindRemoteImage(art, cat.boxArtUrl, artH);
        }
        card.addView(artWrap, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, artH));

        TextView name = new TextView(this);
        name.setText(catName);
        name.setTextColor(LANDING_TEXT);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        name.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        name.setMaxLines(2);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        name.setLineSpacing(0f, 1.08f);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = UiKit.dpi(this, 8);
        card.addView(name, nlp);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                landingCategoryFilter = catName;
                landingCategoryStreams = new ArrayList<>();
                landingBrowseTab = 1;
                landingSection = 1;
                loadLandingCategoryStreams(readAuth(), catName);
                renderLandingPage();
            }
        });
        return card;
    }

    private void renderLandingBrowseLiveChannels() {
        addLandingHeaderWithFilter("All Live Channels",
                new String[] { "Recommended For You", "Viewers (High to Low)", "Recently Started" },
                landingBrowseLiveFilter, new LandingFilterListener() {
                    @Override
                    public void onSelect(int index) {
                        landingBrowseLiveFilter = index;
                        renderLandingPage();
                    }
                });
        if (landingSearchMode) {
            renderLandingUserSearch();
            return;
        }
        addCategoryFilterChip();
        if (landingCategoryFilter != null && !landingCategoryFilter.isEmpty()) {
            if (landingCategoryStreamsLoading && landingCategoryStreams.isEmpty()) {
                landingEmpty("Loading channels...");
                return;
            }
            if (landingCategoryStreams.isEmpty()) {
                landingEmpty("No live channels in this category right now.");
                return;
            }
            List<FollowsClient.Channel> sorted = sortLandingChannelList(
                    landingCategoryStreams, landingBrowseLiveFilter);
            for (int i = 0; i < sorted.size(); i++) {
                landingList.addView(buildLandingStreamRow(sorted.get(i)));
            }
            return;
        }
        if (landingLiveLoading && landingLiveStreams.isEmpty()) {
            landingEmpty("Loading live channels...");
            return;
        }
        if (landingLiveError != null && landingLiveStreams.isEmpty()) {
            landingList.addView(buildLandingState(landingLiveError, "Try again",
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            loadLandingLiveStreams(readAuth());
                        }
                    }));
            return;
        }
        List<FollowsClient.Channel> recommended = sortLandingChannelList(
                recommendedLiveChannels(), landingBrowseLiveFilter);
        if (recommended.isEmpty()) {
            landingEmpty("No live channels available right now.");
        } else {
            for (int i = 0; i < recommended.size(); i++) {
                landingList.addView(buildLandingStreamRow(recommended.get(i)));
            }
        }
    }

    private void renderLandingUserSearch() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.HORIZONTAL);
        box.setGravity(Gravity.CENTER_VERTICAL);
        box.setPadding(UiKit.dpi(this, 14), UiKit.dpi(this, 4), UiKit.dpi(this, 14), UiKit.dpi(this, 6));
        EditText input = new EditText(this);
        input.setHint("Search channels");
        input.setHintTextColor(LANDING_MUTED);
        input.setTextColor(LANDING_TEXT);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        input.setSingleLine(true);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        input.setBackground(UiKit.roundBg(LANDING_CARD_ALT, 20f, LANDING_BORDER, 1f, this));
        input.setPadding(UiKit.dpi(this, 16), UiKit.dpi(this, 10), UiKit.dpi(this, 16), UiKit.dpi(this, 10));
        input.setText(landingUserSearchQuery == null ? "" : landingUserSearchQuery);
        input.setSelection(input.getText().length());
        landingUserSearchInput = input;
        box.addView(input, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        landingList.addView(box, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        landingUserSearchResultsBox = new LinearLayout(this);
        landingUserSearchResultsBox.setOrientation(LinearLayout.VERTICAL);
        landingList.addView(landingUserSearchResultsBox, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        fillLandingUserSearchResults();

        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                final String q = s == null ? "" : s.toString().trim();
                landingUserSearchQuery = q;
                if (landingUserSearchRunnable != null) {
                    mainHandler.removeCallbacks(landingUserSearchRunnable);
                }
                landingUserSearchSeq++;
                if (q.isEmpty()) {
                    landingUserSearchLoading = false;
                    landingUserSearchResults = new ArrayList<>();
                    fillLandingUserSearchResults();
                    return;
                }
                landingUserSearchLoading = true;
                landingUserSearchResults = new ArrayList<>();
                fillLandingUserSearchResults();
                final int seq = ++landingUserSearchSeq;
                landingUserSearchRunnable = new Runnable() {
                    @Override
                    public void run() {
                        loadLandingUserSearch(q, seq);
                    }
                };
                mainHandler.postDelayed(landingUserSearchRunnable, 280L);
            }
        });
    }

    private void loadLandingUserSearch(final String query, final int seq) {
        final FollowsClient.Auth auth = readAuth();
        final List<FollowsClient.Channel> fallbackSource = new ArrayList<>(landingLiveStreams);
        io.execute(new Runnable() {
            @Override
            public void run() {
                List<FollowsClient.Channel> list = null;
                if (auth.isLoggedIn()) {
                    list = FollowsClient.searchChannels(auth, query, 50);
                } else {
                    list = new ArrayList<>();
                    String q = query.toLowerCase(Locale.US);
                    for (int i = 0; i < fallbackSource.size(); i++) {
                        FollowsClient.Channel ch = fallbackSource.get(i);
                        String dn = ch.displayName == null ? "" : ch.displayName.toLowerCase(Locale.US);
                        String login = ch.login == null ? "" : ch.login.toLowerCase(Locale.US);
                        if (login.contains(q) || dn.contains(q)) {
                            list.add(ch);
                        }
                    }
                }
                final List<FollowsClient.Channel> finalList = list == null
                        ? new ArrayList<FollowsClient.Channel>() : list;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing() || isDestroyed() || seq != landingUserSearchSeq) {
                            return;
                        }
                        landingUserSearchLoading = false;
                        landingUserSearchResults = finalList;
                        fillLandingUserSearchResults();
                    }
                });
            }
        });
    }

    private void fillLandingUserSearchResults() {
        if (landingUserSearchResultsBox == null) {
            return;
        }
        landingUserSearchResultsBox.removeAllViews();
        String q = landingUserSearchQuery == null ? "" : landingUserSearchQuery.trim();
        if (q.isEmpty()) {
            TextView hint = new TextView(this);
            hint.setText("Type a channel name to search.");
            hint.setTextColor(LANDING_MUTED);
            hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            hint.setPadding(UiKit.dpi(this, 16), UiKit.dpi(this, 6), UiKit.dpi(this, 16), UiKit.dpi(this, 12));
            landingUserSearchResultsBox.addView(hint);
            return;
        }
        if (landingUserSearchLoading && landingUserSearchResults.isEmpty()) {
            TextView loading = new TextView(this);
            loading.setText("Searching...");
            loading.setTextColor(LANDING_MUTED);
            loading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            loading.setPadding(UiKit.dpi(this, 16), UiKit.dpi(this, 6), UiKit.dpi(this, 16), UiKit.dpi(this, 12));
            landingUserSearchResultsBox.addView(loading);
            return;
        }
        if (landingUserSearchResults.isEmpty()) {
            TextView none = new TextView(this);
            none.setText("No channels found.");
            none.setTextColor(LANDING_MUTED);
            none.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            none.setPadding(UiKit.dpi(this, 16), UiKit.dpi(this, 6), UiKit.dpi(this, 16), UiKit.dpi(this, 12));
            landingUserSearchResultsBox.addView(none);
            return;
        }
        for (int i = 0; i < landingUserSearchResults.size(); i++) {
            final FollowsClient.Channel ch = landingUserSearchResults.get(i);
            View row = buildStreamListRow(ch, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    UiKit.hideKeyboard(MainActivity.this, landingUserSearchInput);
                    openStreamFromLanding(ch.login);
                }
            });
            if (!ch.live) {
                TextView offline = new TextView(this);
                offline.setText("Offline");
                offline.setTextColor(LANDING_MUTED);
                offline.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
                offline.setPadding(UiKit.dpi(this, 16), 0, UiKit.dpi(this, 16), UiKit.dpi(this, 2));
                LinearLayout wrap = new LinearLayout(this);
                wrap.setOrientation(LinearLayout.VERTICAL);
                wrap.addView(row, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                wrap.addView(offline);
                landingUserSearchResultsBox.addView(wrap);
            } else {
                landingUserSearchResultsBox.addView(row);
            }
        }
    }

    private void renderLandingActivityFeed() {
        if (landingActivityTab == 0) {
            renderLandingNotifications();
        } else if (landingActivityTab == 1) {
            landingHeader("Whispers");
            landingEmpty("No new whispers.");
        } else {
            landingHeader("Shouts");
            landingEmpty("No shouts yet.");
        }
    }

    private void renderLandingNotifications() {
        landingHeader("Notifications");
        if (!loggedIn) {
            landingList.addView(buildLandingState("Log in with Twitch to see notifications.",
                    "Log in with Twitch", new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            startDeviceLogin();
                        }
                    }));
            return;
        }
        List<FollowsClient.Channel> live = new ArrayList<>();
        if (followsResult != null && followsResult.channels != null) {
            for (int i = 0; i < followsResult.channels.size(); i++) {
                FollowsClient.Channel ch = followsResult.channels.get(i);
                if (ch.live) {
                    live.add(ch);
                }
            }
        }
        if (live.isEmpty()) {
            landingEmpty("No new notifications.");
            return;
        }
        for (int i = 0; i < live.size(); i++) {
            landingList.addView(buildLandingNotificationRow(live.get(i)));
        }
    }

    private View buildLandingNotificationRow(final FollowsClient.Channel ch) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(UiKit.dpi(this, 16), UiKit.dpi(this, 9), UiKit.dpi(this, 16), UiKit.dpi(this, 9));
        TypedValue out = new TypedValue();
        getTheme().resolveAttribute(android.R.attr.selectableItemBackground, out, true);
        row.setBackgroundResource(out.resourceId);
        row.setClickable(true);
        row.setFocusable(true);
        ImageView bell = new ImageView(this);
        bell.setImageResource(R.drawable.ic_bell);
        bell.setColorFilter(accentColor);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(UiKit.dpi(this, 22), UiKit.dpi(this, 22));
        blp.rightMargin = UiKit.dpi(this, 12);
        row.addView(bell, blp);
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView title = new TextView(this);
        String display = ch.displayName == null || ch.displayName.isEmpty() ? ch.login : ch.displayName;
        title.setText(display + " is live now");
        title.setTextColor(LANDING_TEXT);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        title.setSingleLine(true);
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        texts.addView(title);
        TextView sub = new TextView(this);
        String game = ch.gameName == null ? "" : ch.gameName.trim();
        String viewers = UiKit.formatViewers(ch.viewers) + " viewers";
        sub.setText(game.isEmpty() ? viewers : game + " \u00B7 " + viewers);
        sub.setTextColor(LANDING_MUTED);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        sub.setSingleLine(true);
        sub.setEllipsize(android.text.TextUtils.TruncateAt.END);
        texts.addView(sub);
        row.addView(texts);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openStreamFromLanding(ch.login);
            }
        });
        return row;
    }

    private void renderLandingProfileLanding() {
        FollowsClient.Auth auth = readAuth();
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setGravity(Gravity.CENTER_HORIZONTAL);
        container.setPadding(UiKit.dpi(this, 24), UiKit.dpi(this, 28), UiKit.dpi(this, 24), UiKit.dpi(this, 24));

        String display = auth.displayName == null ? "" : auth.displayName.trim();
        if (display.isEmpty()) {
            display = auth.accountLogin == null ? "" : auth.accountLogin.trim();
        }
        final boolean logged = auth.isLoggedIn() && !display.isEmpty();
        FrameLayout avatarWrap = new FrameLayout(this);
        avatarWrap.setBackground(UiKit.roundBg(accentColor, 40f, 0, 0, this));
        avatarWrap.setClipToOutline(true);
        TextView initial = new TextView(this);
        String letter = display.isEmpty() ? "?" : display.substring(0, 1).toUpperCase(Locale.US);
        initial.setText(letter);
        initial.setTextColor(Color.WHITE);
        initial.setTextSize(TypedValue.COMPLEX_UNIT_SP, 32f);
        initial.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        initial.setGravity(Gravity.CENTER);
        avatarWrap.addView(initial, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        container.addView(avatarWrap, new LinearLayout.LayoutParams(UiKit.dpi(this, 80), UiKit.dpi(this, 80)));

        TextView name = new TextView(this);
        name.setText(logged ? display : "Not logged in");
        name.setTextColor(LANDING_TEXT);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21f);
        name.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        name.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = UiKit.dpi(this, 14);
        container.addView(name, nlp);

        if (logged && auth.accountLogin != null && !auth.accountLogin.isEmpty()) {
            TextView handle = new TextView(this);
            handle.setText("@" + auth.accountLogin + " \u00B7 Connected to Twitch");
            handle.setTextColor(0xFF6FD38B);
            handle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            handle.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hlp.topMargin = UiKit.dpi(this, 4);
            container.addView(handle, hlp);
        } else {
            TextView sub = new TextView(this);
            sub.setText("Log in to follow channels, chat and see your Following feed.");
            sub.setTextColor(LANDING_MUTED);
            sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            sub.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.topMargin = UiKit.dpi(this, 8);
            container.addView(sub, slp);
        }

        TextView action = new TextView(this);
        action.setText(logged ? "Log out" : "Log in with Twitch");
        action.setTextColor(Color.WHITE);
        action.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        action.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        action.setGravity(Gravity.CENTER);
        action.setPadding(UiKit.dpi(this, 22), UiKit.dpi(this, 12), UiKit.dpi(this, 22), UiKit.dpi(this, 12));
        action.setBackground(logged
                ? UiKit.roundBg(LANDING_CARD, 22f, 0, 0, this)
                : UiKit.roundBg(accentColor, 22f, 0, 0, this));
        action.setClickable(true);
        action.setFocusable(true);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.topMargin = UiKit.dpi(this, 22);
        container.addView(action, alp);
        action.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (logged) {
                    clearOAuthSession();
                    Toast.makeText(MainActivity.this, "Logged out", Toast.LENGTH_SHORT).show();
                    landingSection = 0;
                    renderLandingPage();
                } else {
                    startDeviceLogin();
                }
            }
        });

        TextView footer = new TextView(this);
        footer.setText("Spectrum Player for Twitch \u00B7 " + getAppVersionName());
        footer.setTextColor(0xFF777788);
        footer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = UiKit.dpi(this, 36);
        container.addView(footer, flp);
        landingList.addView(container);
    }

    private void loadLandingShelves(final FollowsClient.Auth auth) {
        landingShelvesLoading = true;
        landingShelvesError = false;
        final int seq = ++landingShelvesSeq;
        if (landingMode && ((landingSection == 0 && landingHomeTab == 1)
                || (landingSection == 1 && landingBrowseTab == 1))) {
            renderLandingPage();
        }
        io.execute(new Runnable() {
            @Override
            public void run() {
                final List<FollowsClient.Shelf> list = FollowsClient.fetchFrontShelves(auth);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing() || isDestroyed() || seq != landingShelvesSeq) {
                            return;
                        }
                        landingShelvesLoading = false;
                        if (list != null && !list.isEmpty()) {
                            landingShelves = list;
                            landingShelvesError = false;
                        } else {
                            landingShelvesError = true;
                        }
                        if (landingMode && ((landingSection == 0 && landingHomeTab == 1)
                                || (landingSection == 1 && landingBrowseTab == 1))) {
                            renderLandingPage();
                        }
                    }
                });
            }
        });
    }

    private void loadLandingFollowedCategories(final FollowsClient.Auth auth) {
        if (auth == null || !auth.isLoggedIn()) {
            landingFollowedCategoriesLoading = false;
            landingFollowedCategories = new ArrayList<>();
            return;
        }
        landingFollowedCategoriesLoading = true;
        final int seq = ++landingFollowedCategoriesSeq;
        if (landingMode && landingSection == 0 && landingHomeTab == 0) {
            renderLandingPage();
        }
        io.execute(new Runnable() {
            @Override
            public void run() {
                final List<FollowsClient.Category> list = FollowsClient.fetchFollowedCategories(auth, 100);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing() || isDestroyed() || seq != landingFollowedCategoriesSeq) {
                            return;
                        }
                        landingFollowedCategoriesLoading = false;
                        if (list != null) {
                            landingFollowedCategories = list;
                        }
                        if (landingMode && landingSection == 0 && landingHomeTab == 0) {
                            renderLandingPage();
                        }
                    }
                });
            }
        });
    }

    private void loadLandingCategoryStreams(final FollowsClient.Auth auth, final String gameName) {
        landingCategoryStreamsLoading = true;
        final int seq = ++landingCategoryStreamsSeq;
        if (landingMode && landingSection == 1 && landingBrowseTab == 1) {
            renderLandingPage();
        }
        io.execute(new Runnable() {
            @Override
            public void run() {
                final List<FollowsClient.Channel> list = FollowsClient.fetchCategoryStreams(auth, gameName, 30);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing() || isDestroyed() || seq != landingCategoryStreamsSeq) {
                            return;
                        }
                        landingCategoryStreamsLoading = false;
                        landingCategoryStreams = list == null ? new ArrayList<FollowsClient.Channel>() : list;
                        if (landingMode && landingSection == 1 && landingBrowseTab == 1) {
                            renderLandingPage();
                        }
                    }
                });
            }
        });
    }

    private void loadLandingCategories(final FollowsClient.Auth auth) {
        landingCategoriesLoading = true;
        final int seq = ++landingCategoriesSeq;
        if (landingMode && ((landingSection == 1 && landingBrowseTab == 0)
                || (landingSection == 0 && landingHomeTab == 0))) {
            renderLandingPage();
        }
        io.execute(new Runnable() {
            @Override
            public void run() {
                final List<FollowsClient.Category> list = FollowsClient.fetchTopCategories(auth, 100);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing() || isDestroyed() || seq != landingCategoriesSeq) {
                            return;
                        }
                        landingCategoriesLoading = false;
                        if (list != null && !list.isEmpty()) {
                            landingCategories = list;
                        }
                        if (landingMode && ((landingSection == 1 && landingBrowseTab == 0)
                                || (landingSection == 0 && landingHomeTab == 0))) {
                            renderLandingPage();
                        }
                    }
                });
            }
        });
    }

    private void loadLandingClips(final FollowsClient.Auth auth) {
        loadLandingClips(auth, false);
    }

    private void loadLandingClips(final FollowsClient.Auth auth, final boolean append) {
        if (append && landingClipsLoading) {
            return;
        }
        if (!append) {
            landingClips = new ArrayList<>();
            landingClipsGameIndex = 0;
            landingClipsExhausted = false;
        }
        if (landingClipsExhausted || landingClipsGameIndex >= FollowsClient.CLIP_GAMES.length) {
            landingClipsExhausted = true;
            landingClipsLoading = false;
            if (landingMode && landingSection == 0 && landingHomeTab == 2) {
                renderLandingPage();
            }
            return;
        }
        final String game = FollowsClient.CLIP_GAMES[landingClipsGameIndex++];
        landingClipsLoading = true;
        final int seq = append ? landingClipsSeq : ++landingClipsSeq;
        if (!append && landingMode && landingSection == 0 && landingHomeTab == 2) {
            landingResetScroll = true;
            renderLandingPage();
        }
        io.execute(new Runnable() {
            @Override
            public void run() {
                final List<FollowsClient.Clip> list = FollowsClient.fetchTopClipsForGame(auth, game, 30);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing() || isDestroyed() || seq != landingClipsSeq) {
                            return;
                        }
                        landingClipsLoading = false;
                        if (list != null && !list.isEmpty()) {
                            HashSet<String> seen = new HashSet<>();
                            for (int i = 0; i < landingClips.size(); i++) {
                                FollowsClient.Clip c = landingClips.get(i);
                                if (c.id != null && !c.id.isEmpty()) {
                                    seen.add(c.id);
                                }
                            }
                            for (int i = 0; i < list.size(); i++) {
                                FollowsClient.Clip c = list.get(i);
                                String key = c.id == null ? "" : c.id;
                                if (!key.isEmpty() && seen.add(key)) {
                                    landingClips.add(c);
                                }
                            }
                        } else if (landingClipsGameIndex < FollowsClient.CLIP_GAMES.length) {
                            loadLandingClips(auth, true);
                            return;
                        } else {
                            landingClipsExhausted = true;
                        }
                        if (landingMode && landingSection == 0 && landingHomeTab == 2) {
                            renderLandingPage();
                        }
                    }
                });
            }
        });
    }

    private String getAppVersionName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception ignored) {
            return "";
        }
    }

    private View buildLandingState(String text, String buttonText, View.OnClickListener onClick) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setGravity(Gravity.CENTER);
        wrap.setPadding(UiKit.dpi(this, 28), UiKit.dpi(this, 48), UiKit.dpi(this, 28), UiKit.dpi(this, 28));
        TextView msg = new TextView(this);
        msg.setText(text);
        msg.setTextColor(COLOR_MUTED);
        msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        msg.setGravity(Gravity.CENTER);
        msg.setLineSpacing(0f, 1.15f);
        wrap.addView(msg);
        if (buttonText != null && onClick != null) {
            TextView btn = new TextView(this);
            btn.setText(buttonText);
            btn.setTextColor(Color.WHITE);
            btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            btn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            btn.setGravity(Gravity.CENTER);
            btn.setPadding(UiKit.dpi(this, 22), UiKit.dpi(this, 11), UiKit.dpi(this, 22), UiKit.dpi(this, 11));
            btn.setBackground(UiKit.roundBg(accentColor, 22f, 0, 0, this));
            btn.setClickable(true);
            btn.setFocusable(true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = UiKit.dpi(this, 16);
            wrap.addView(btn, lp);
            btn.setOnClickListener(onClick);
        }
        return wrap;
    }

    private View buildLandingStreamRow(final FollowsClient.Channel ch) {
        return buildStreamListRow(ch, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openStreamFromLanding(ch.login);
            }
        });
    }

    /** Shared Live Channels / Browse / Following row (ported 1:1 between landing and Following). */
    private View buildStreamListRow(final FollowsClient.Channel ch, View.OnClickListener onClick) {
        return buildStreamListRow(ch, onClick, false);
    }

    private View buildStreamListRow(final FollowsClient.Channel ch, View.OnClickListener onClick, boolean narrow) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(UiKit.dpi(this, narrow ? 8 : 14), UiKit.dpi(this, narrow ? 5 : 8),
                UiKit.dpi(this, narrow ? 8 : 14), UiKit.dpi(this, narrow ? 5 : 8));
        TypedValue out = new TypedValue();
        getTheme().resolveAttribute(android.R.attr.selectableItemBackground, out, true);
        row.setBackgroundResource(out.resourceId);
        row.setClickable(true);
        row.setFocusable(true);

        int thumbW = UiKit.dpi(this, narrow ? 96 : 150);
        int thumbH = UiKit.dpi(this, narrow ? 54 : 84);
        FrameLayout thumbWrap = new FrameLayout(this);
        GradientDrawable thumbBg = UiKit.roundBg(0xFF16161B, 8f, 0, 0, this);
        thumbWrap.setBackground(thumbBg);
        thumbWrap.setClipToOutline(true);
        ImageView thumb = new ImageView(this);
        thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
        thumb.setBackgroundColor(0xFF16161B);
        thumbWrap.addView(thumb, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        String thumbUrl = ch.thumbnailUrl != null && !ch.thumbnailUrl.isEmpty()
                ? ch.thumbnailUrl : FollowsClient.thumbnailUrl(ch.login);
        if (thumbUrl != null && !thumbUrl.isEmpty()) {
            bindRemoteImage(thumb, thumbUrl, thumbH);
        }
        if (ch.viewers > 0L) {
            TextView viewers = new TextView(this);
            viewers.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            viewers.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            viewers.setTextColor(Color.WHITE);
            viewers.setPadding(UiKit.dpi(this, 5), UiKit.dpi(this, 2), UiKit.dpi(this, 5), UiKit.dpi(this, 2));
            viewers.setBackground(UiKit.roundBg(0xCC000000, 4f, 0, 0, this));
            android.text.SpannableString badge = new android.text.SpannableString(
                    "\u25CF " + UiKit.formatViewers(ch.viewers));
            badge.setSpan(new ForegroundColorSpan(accentColor), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            viewers.setText(badge);
            FrameLayout.LayoutParams vlp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM | Gravity.START);
            vlp.leftMargin = UiKit.dpi(this, 5);
            vlp.bottomMargin = UiKit.dpi(this, 5);
            thumbWrap.addView(viewers, vlp);
        }
        row.addView(thumbWrap, new LinearLayout.LayoutParams(thumbW, thumbH));

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        ilp.leftMargin = UiKit.dpi(this, narrow ? 8 : 12);
        info.setLayoutParams(ilp);

        int avatarDp = narrow ? 22 : 26;
        String display = ch.displayName == null || ch.displayName.isEmpty() ? ch.login : ch.displayName;
        LinearLayout nameRow = new LinearLayout(this);
        nameRow.setOrientation(LinearLayout.HORIZONTAL);
        nameRow.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout avatarWrap = new FrameLayout(this);
        GradientDrawable avatarBg = UiKit.roundBg(0xFF2D2347, narrow ? 11f : 13f, 0, 0, this);
        avatarWrap.setBackground(avatarBg);
        avatarWrap.setClipToOutline(true);
        TextView initial = new TextView(this);
        initial.setText(display.isEmpty() ? "?" : display.substring(0, 1).toUpperCase(Locale.US));
        initial.setTextColor(accentColorSoft);
        initial.setTextSize(TypedValue.COMPLEX_UNIT_SP, narrow ? 10f : 12f);
        initial.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        initial.setGravity(Gravity.CENTER);
        avatarWrap.addView(initial, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (ch.avatarUrl != null && !ch.avatarUrl.isEmpty()) {
            ImageView avatar = new ImageView(this);
            avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
            avatarWrap.addView(avatar, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            bindRemoteImage(avatar, ch.avatarUrl, UiKit.dpi(this, avatarDp));
        }
        LinearLayout.LayoutParams avlp = new LinearLayout.LayoutParams(UiKit.dpi(this, avatarDp), UiKit.dpi(this, avatarDp));
        avlp.rightMargin = UiKit.dpi(this, narrow ? 5 : 6);
        nameRow.addView(avatarWrap, avlp);
        TextView name = new TextView(this);
        name.setText(display);
        name.setTextColor(COLOR_TEXT);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, narrow ? 12.5f : 14.5f);
        name.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        name.setSingleLine(true);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        nameRow.addView(name);
        info.addView(nameRow);

        String game = ch.gameName == null ? "" : ch.gameName.trim();
        String title = ch.title == null ? "" : ch.title.trim();
        boolean titleFromCategory = false;
        if (title.isEmpty()) {
            title = game.isEmpty() ? "Live now" : game;
            titleFromCategory = !game.isEmpty();
        }
        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(0xFFE5E5EC);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, narrow ? 11.5f : 12.5f);
        titleView.setMaxLines(2);
        titleView.setEllipsize(android.text.TextUtils.TruncateAt.END);
        titleView.setLineSpacing(0f, 1.05f);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = UiKit.dpi(this, 3);
        info.addView(titleView, tlp);

        if (!game.isEmpty() && !titleFromCategory) {
            TextView gameView = new TextView(this);
            gameView.setText(game);
            gameView.setTextColor(0xFFC0C0C9);
            gameView.setTextSize(TypedValue.COMPLEX_UNIT_SP, narrow ? 10.5f : 11.5f);
            gameView.setSingleLine(true);
            gameView.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            glp.topMargin = UiKit.dpi(this, 2);
            info.addView(gameView, glp);
        }
        row.addView(info);
        if (onClick != null) {
            row.setOnClickListener(onClick);
        }
        return row;
    }

    private void openStreamFromLanding(String login) {
        final String ch = UiKit.sanitizeChannel(login);
        if (ch.isEmpty()) {
            return;
        }
        final boolean wasInAppPip = inAppPipMode;
        if (wasInAppPip) {
            clearInAppPipVisuals();
        }
        landingMode = false;
        portraitChatInputOpen = false;
        settingsPageOpen = false;
        if (settingsPage != null) {
            settingsPage.setVisibility(View.GONE);
        }
        if (landingPage != null) {
            landingPage.setVisibility(View.GONE);
        }
        hideSpeechOverlay();
        if (webView != null) {
            webView.onResume();
        }
        // From landing the stream always opens in portrait first.
        manualOrientation = 1;
        try {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        } catch (Exception ignored) {
        }
        hiddenMode = 0;
        chatOpen = true;
        followingOpen = false;
        saveActivePanel("chat");
        // Every stream opened from the landing page plays the swipe-up hints again.
        portraitChatSwipeHintShown = false;
        portraitFollowingSwipeHintShown = false;
        landscapeFollowingHintShown = false;
        landscapeHintContext = "";
        if (wasInAppPip && lastRootWidth > 0 && lastRootHeight > 0) {
            applyMetrics(lastRootWidth, lastRootHeight);
        }
        loadChannel(ch, true);
        updateOverlayVisibility();
        updatePipParams();
        mainHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!landingMode) {
                    applyRequestedOrientation();
                }
            }
        }, 900L);
    }

    private void bindRemoteImage(final ImageView imageView, final String url, final int heightPx) {
        if (imageView == null || url == null || url.isEmpty()) {
            return;
        }
        imageView.setTag(new RemoteImageTag(url, heightPx));
        Bitmap cached = imageLoader == null ? null : imageLoader.get(url, heightPx);
        if (cached != null) {
            imageView.setImageBitmap(cached);
        } else {
            if (imageLoader != null) {
                imageLoader.load(url, heightPx);
            }
        }
    }

    private void refreshLandingImages() {
        if (landingPage != null) {
            refreshRemoteImages(landingPage);
        }
        if (settingsPage != null) {
            refreshRemoteImages(settingsPage);
        }
        if (landingMode) {
            scheduleNavBlurUpdate();
        }
    }

    private void refreshRemoteImages(View view) {
        if (view == null) {
            return;
        }
        if (view instanceof ImageView) {
            Object tag = view.getTag();
            if (tag instanceof RemoteImageTag && imageLoader != null) {
                RemoteImageTag rt = (RemoteImageTag) tag;
                Bitmap b = imageLoader.get(rt.url, rt.heightPx);
                if (b != null) {
                    ((ImageView) view).setImageBitmap(b);
                }
            }
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                refreshRemoteImages(group.getChildAt(i));
            }
        }
    }

    private void setupVideoCornerMask() {
        videoCornerMask = new RoundedCornerMaskView(this);
        videoCornerMask.setTheme(portraitChromeFillColor(), portraitChromeBorderOpacity(), accentColor);
        videoCornerMask.setClickable(false);
        videoCornerMask.setFocusable(false);
        videoCornerMask.setElevation(UiKit.dp(this, 5));
        FrameLayout.LayoutParams maskLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, Gravity.TOP | Gravity.START);
        maskLp.topMargin = 0;
        videoCornerMask.setVisibility(View.GONE);
        root.addView(videoCornerMask, maskLp);
    }

    private void updateVideoCornerMask(int topY, int height) {
        if (videoCornerMask == null) {
            return;
        }
        // Video bottom corners stay square in portrait.
        boolean show = height > 0 && !landscape && !landingMode && !loginMode && !pipMode && hiddenMode == 0;
        if (show) {
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) videoCornerMask.getLayoutParams();
            if (lp.topMargin != topY || lp.height != height) {
                lp.topMargin = topY;
                lp.height = height;
                videoCornerMask.setLayoutParams(lp);
            }
        }
        videoCornerMask.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void setupInAppPipCloseButton() {
        inAppPipClose = new TextView(this);
        inAppPipClose.setText("X");
        inAppPipClose.setTextColor(Color.WHITE);
        inAppPipClose.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        inAppPipClose.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        inAppPipClose.setGravity(Gravity.CENTER);
        inAppPipClose.setPadding(0, 0, 0, 0);
        updateInAppPipCloseTheme();
        inAppPipClose.setClickable(true);
        inAppPipClose.setFocusable(true);
        inAppPipClose.setContentDescription("Close mini player");
        inAppPipClose.setElevation(UiKit.dp(this, 46));
        inAppPipClose.setVisibility(View.GONE);
        inAppPipClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                closeInAppPipWindow();
            }
        });
        root.addView(inAppPipClose, new FrameLayout.LayoutParams(0, 0));
    }

    private void updateInAppPipCloseTheme() {
        if (inAppPipClose == null) {
            return;
        }
        inAppPipClose.setBackground(UiKit.roundBg(0xCC000000, 12f, accentColor, 1.2f, this));
    }

    private void closeInAppPipWindow() {
        if (!inAppPipMode) {
            return;
        }
        showLandingPage();
    }

    private void updateInAppPipBorderTheme() {
        if (inAppPipBorder == null) {
            return;
        }
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setColor(Color.TRANSPARENT);
        d.setCornerRadius(UiKit.dp(this, 10f));
        d.setStroke(Math.max(1, UiKit.dpi(this, 1.5f)), accentColor);
        inAppPipBorder.setBackground(d);
    }

    private RectF getMiniPipRect(int widthPx, int heightPx) {
        if (widthPx <= 0 && root != null) {
            widthPx = root.getWidth();
        }
        if (heightPx <= 0 && root != null) {
            heightPx = root.getHeight();
        }
        if (widthPx <= 0 || heightPx <= 0) {
            return new RectF();
        }
        int miniW = Math.max(UiKit.dpi(this, 120),
                Math.min(Math.round(widthPx * 0.44f), UiKit.dpi(this, 188)));
        int miniH = Math.round(miniW * 9f / 16f);
        int rightMargin = UiKit.dpi(this, 12);
        int bottomMargin = UiKit.dpi(this, 148);
        float defaultLeft = widthPx - rightMargin - miniW;
        float defaultTop = heightPx - bottomMargin - miniH;
        float left = inAppPipCustomLeft >= 0f ? inAppPipCustomLeft : defaultLeft;
        float top = inAppPipCustomTop >= 0f ? inAppPipCustomTop : defaultTop;
        left = Math.max(0f, Math.min(widthPx - miniW, left));
        top = Math.max(0f, Math.min(heightPx - miniH, top));
        return new RectF(left, top, left + miniW, top + miniH);
    }

    private RectF getPortraitVideoRect(int widthPx, int heightPx) {
        if (widthPx <= 0 && root != null) {
            widthPx = root.getWidth();
        }
        if (heightPx <= 0 && root != null) {
            heightPx = root.getHeight();
        }
        if (widthPx <= 0 || heightPx <= 0) {
            return new RectF();
        }
        int headerHeight = portraitHeaderHeightPx();
        int videoHeight = Math.max(UiKit.dpi(this, 120),
                Math.min(heightPx - headerHeight, Math.round(widthPx * 9f / 16f)));
        return new RectF(0f, headerHeight, widthPx, headerHeight + videoHeight);
    }

    private void applyRectLayout(View view, RectF rect) {
        if (view == null || rect == null) {
            return;
        }
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                Math.max(1, Math.round(rect.width())), Math.max(1, Math.round(rect.height())),
                Gravity.TOP | Gravity.START);
        lp.leftMargin = Math.round(rect.left);
        lp.topMargin = Math.round(rect.top);
        view.setLayoutParams(lp);
    }

    private void layoutInAppPip(int widthPx, int heightPx) {
        if (webView == null) {
            return;
        }
        RectF mini = getMiniPipRect(widthPx, heightPx);
        if (mini.width() <= 0 || mini.height() <= 0) {
            return;
        }
        applyRectLayout(webView, mini);
        webView.setElevation(UiKit.dp(this, 42));
        webView.setClipToOutline(true);
        webView.setBackground(UiKit.roundBg(0xFF000000, 10f, 0, 0, this));
        positionInAppPipClose(mini);
    }

    private void positionInAppPipClose(RectF mini) {
        if (inAppPipClose == null || mini == null) {
            return;
        }
        int size = UiKit.dpi(this, 24);
        FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(
                size, size, Gravity.TOP | Gravity.START);
        clp.leftMargin = Math.round(mini.right) - size - UiKit.dpi(this, 4);
        clp.topMargin = Math.round(mini.top) + UiKit.dpi(this, 4);
        inAppPipClose.setLayoutParams(clp);
        inAppPipClose.setVisibility(View.VISIBLE);
        inAppPipClose.bringToFront();
    }

    private void clearInAppPipVisuals() {
        inAppPipMode = false;
        inAppPipAnimating = false;
        inAppPipAnimId++;
        pipDragTracking = false;
        pipDragMoved = false;
        if (landingPage != null) {
            landingPage.animate().cancel();
            landingPage.setAlpha(1f);
        }
        if (inAppPipClose != null) {
            inAppPipClose.setVisibility(View.GONE);
        }
        if (webView != null) {
            webView.animate().cancel();
            webView.setScaleX(1f);
            webView.setScaleY(1f);
            webView.setTranslationX(0f);
            webView.setTranslationY(0f);
            webView.setAlpha(1f);
            webView.setElevation(0f);
            webView.setClipToOutline(false);
            webView.setBackgroundColor(Color.BLACK);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT,
                    Gravity.TOP | Gravity.START);
            webView.setLayoutParams(lp);
        }
    }

    private void enterInAppPip() {
        if (landscape || landingMode || loginMode || pipMode || inAppPipMode || webView == null
                || settingsPageOpen || hiddenMode != 0) {
            return;
        }
        int w = lastRootWidth > 0 ? lastRootWidth : (root != null ? root.getWidth() : 0);
        int h = lastRootHeight > 0 ? lastRootHeight : (root != null ? root.getHeight() : 0);
        if (w <= 0 || h <= 0) {
            return;
        }
        webView.animate().cancel();
        if (inAppPipClose != null) {
            inAppPipClose.setVisibility(View.GONE);
        }
        webView.setScaleX(1f);
        webView.setScaleY(1f);
        webView.setTranslationX(0f);
        webView.setTranslationY(0f);
        RectF fullRect = new RectF(webView.getLeft(), webView.getTop(),
                webView.getLeft() + webView.getWidth(), webView.getTop() + webView.getHeight());
        if (fullRect.width() <= 1f || fullRect.height() <= 1f) {
            fullRect = getPortraitVideoRect(w, h);
        }
        final RectF miniRect = getMiniPipRect(w, h);
        if (miniRect.width() <= 0f || miniRect.height() <= 0f) {
            return;
        }
        final int animId = ++inAppPipAnimId;
        inAppPipMode = true;
        inAppPipAnimating = true;
        landingMode = true;
        updatePipParams();
        portraitChatInputOpen = false;
        if (compactInput != null) {
            compactInput.clearFocus();
            UiKit.hideKeyboard(this, compactInput);
        }
        hideEmotePicker();
        hideBarsForPip();
        updateVideoCornerMask(0, 0);
        hideSpectrumHint();
        hidePanelDragHint();
        hideLandscapeSwipeHint();
        hidePortraitSwipeHint();
        chatAutoScroll = true;
        chatPausedByUser = false;
        pendingChatRows.clear();
        updateChatPausedButton();
        if (landingPage != null) {
            landingPage.animate().cancel();
            landingPage.setVisibility(View.VISIBLE);
            landingPage.setAlpha(0f);
            landingPage.animate().alpha(1f).setDuration(230L).setStartDelay(50L).start();
        }
        renderLandingPage();
        scheduleNavBlurUpdate();
        webView.setElevation(UiKit.dp(this, 42));
        webView.setClipToOutline(true);
        webView.setBackground(UiKit.roundBg(0xFF000000, 10f, 0, 0, this));
        applyRectLayout(webView, fullRect);
        webView.setScaleX(1f);
        webView.setScaleY(1f);
        webView.setTranslationX(0f);
        webView.setTranslationY(0f);
        final float sx = miniRect.width() / Math.max(1f, fullRect.width());
        final float sy = miniRect.height() / Math.max(1f, fullRect.height());
        final float tx = miniRect.centerX() - fullRect.centerX();
        final float ty = miniRect.centerY() - fullRect.centerY();
        final int fw = w;
        final int fh = h;
        webView.animate().scaleX(sx).scaleY(sy).translationX(tx).translationY(ty)
                .setDuration(300L)
                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        if (animId != inAppPipAnimId || !inAppPipMode) {
                            return;
                        }
                        inAppPipAnimating = false;
                        if (webView != null) {
                            webView.setScaleX(1f);
                            webView.setScaleY(1f);
                            webView.setTranslationX(0f);
                            webView.setTranslationY(0f);
                        }
                        layoutInAppPip(fw, fh);
                    }
                }).start();
    }

    private void exitInAppPipToStream() {
        if (!inAppPipMode) {
            return;
        }
        int w = lastRootWidth > 0 ? lastRootWidth : (root != null ? root.getWidth() : 0);
        int h = lastRootHeight > 0 ? lastRootHeight : (root != null ? root.getHeight() : 0);
        boolean wasAnimating = inAppPipAnimating;
        if (webView != null) {
            webView.animate().cancel();
        }
        if (inAppPipClose != null) {
            inAppPipClose.setVisibility(View.GONE);
        }
        if (w <= 0 || h <= 0 || webView == null) {
            finishExitInAppPipAnimated();
            return;
        }
        if (wasAnimating) {
            if (webView != null) {
                webView.setScaleX(1f);
                webView.setScaleY(1f);
                webView.setTranslationX(0f);
                webView.setTranslationY(0f);
            }
            layoutInAppPip(w, h);
        }
        final RectF miniRect = getMiniPipRect(w, h);
        landingMode = false;
        inAppPipMode = false;
        inAppPipAnimating = true;
        final int animId = ++inAppPipAnimId;
        applyMetrics(w, h);
        updateOverlayVisibility();
        final RectF fullRect = getPortraitVideoRect(w, h);
        if (fullRect.width() <= 0f || fullRect.height() <= 0f) {
            finishExitInAppPipAnimated();
            return;
        }
        applyRectLayout(webView, fullRect);
        final float sx = miniRect.width() / Math.max(1f, fullRect.width());
        final float sy = miniRect.height() / Math.max(1f, fullRect.height());
        final float tx = miniRect.centerX() - fullRect.centerX();
        final float ty = miniRect.centerY() - fullRect.centerY();
        webView.setScaleX(sx);
        webView.setScaleY(sy);
        webView.setTranslationX(tx);
        webView.setTranslationY(ty);
        if (landingPage != null) {
            landingPage.animate().cancel();
            landingPage.setAlpha(1f);
            landingPage.animate().alpha(0f).setDuration(210L).start();
        }
        webView.animate().scaleX(1f).scaleY(1f).translationX(0f).translationY(0f)
                .setDuration(300L)
                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        if (animId != inAppPipAnimId || inAppPipMode) {
                            return;
                        }
                        finishExitInAppPipAnimated();
                    }
                }).start();
    }

    private void finishExitInAppPipAnimated() {
        if (webView != null) {
            webView.animate().cancel();
            webView.setScaleX(1f);
            webView.setScaleY(1f);
            webView.setTranslationX(0f);
            webView.setTranslationY(0f);
        }
        clearInAppPipVisuals();
        if (landingPage != null) {
            landingPage.animate().cancel();
            landingPage.setAlpha(1f);
            landingPage.setVisibility(View.GONE);
        }
        if (lastRootWidth > 0 && lastRootHeight > 0) {
            applyMetrics(lastRootWidth, lastRootHeight);
        }
        updateOverlayVisibility();
        updatePortraitStreamBar();
        updateChatPausedButton();
        updateVideoBlockedOverlayVisibility();
        updatePortraitSwipeHint();
        maybeShowSpectrumHint();
        updatePipParams();
    }

    // ---------------- portrait border/background opacity theme ----------------
    private float portraitChromeBorderOpacity() {
        return Math.max(0f, Math.min(1f, portraitChromeOpacityPercent / 100f));
    }

    private int portraitChromeFillColor() {
        // Header / chat box / video-corner mask: 100% -> #000000, 0% -> #0E0E10, linear.
        float t = portraitChromeBorderOpacity();
        int r = Math.round(0x0E * (1f - t));
        int g = Math.round(0x0E * (1f - t));
        int b = Math.round(0x10 * (1f - t));
        return Color.rgb(r, g, b);
    }

    private MiddleBarBackgroundDrawable newPortraitMiddleBarBackground() {
        return new MiddleBarBackgroundDrawable(this, portraitChromeBorderOpacity(), accentColor);
    }

    private void applyPortraitMiddleBarTheme(View header, float borderOpacity) {
        if (header == null) {
            return;
        }
        Drawable background = header.getBackground();
        if (background instanceof MiddleBarBackgroundDrawable) {
            MiddleBarBackgroundDrawable middle = (MiddleBarBackgroundDrawable) background;
            middle.setBorderOpacity(borderOpacity);
            middle.setAccentColor(accentColor);
        } else {
            header.setBackground(new MiddleBarBackgroundDrawable(this, borderOpacity, accentColor));
        }
    }

    private static int blendColor(int from, int to, float amount) {
        float t = Math.max(0f, Math.min(1f, amount));
        int r = Math.round(Color.red(from) + (Color.red(to) - Color.red(from)) * t);
        int g = Math.round(Color.green(from) + (Color.green(to) - Color.green(from)) * t);
        int b = Math.round(Color.blue(from) + (Color.blue(to) - Color.blue(from)) * t);
        return Color.rgb(r, g, b);
    }

    private int accentLineBaseColor() {
        return blendColor(0xFF0E0E10, accentColor, 0.32f);
    }

    private int accentLineColor() {
        int base = accentLineBaseColor();
        int alpha = Math.round(255f * portraitChromeBorderOpacity());
        return Color.argb(alpha, Color.red(base), Color.green(base), Color.blue(base));
    }

    private int accentHighlightBorderColor() {
        // Highlight border is always visible at full strength (colour-synced, not opacity-synced).
        return accentLineBaseColor();
    }

    private int accentHighlightColor() {
        // Current-stream highlight stays visible at its original strength; only the accent colour changes.
        return Color.argb(Math.round(255f * 0.14f),
                Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor));
    }

    private int accentActiveBarColor() {
        return accentColor;
    }

    private GradientDrawable makePanelBackground(boolean roundedLeft) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setColor(portraitChromeFillColor());
        if (roundedLeft) {
            float r = UiKit.dp(this, 16f);
            d.setCornerRadii(new float[] { r, r, 0f, 0f, 0f, 0f, r, r });
        }
        return d;
    }

    private Drawable newLandscapeFooterBackground() {
        return new PortraitFooterBackgroundDrawable(this, accentColor, 1f);
    }

    private Drawable newAccentInputBackground() {
        return UiKit.roundBg(portraitChromeFillColor(), 10f, accentLineColor(), 1f, this);
    }

    private static void applyPortraitFooterTheme(View footer, int accent, float borderOpacity, float cornerScale) {
        if (footer != null && footer.getBackground() instanceof PortraitFooterBackgroundDrawable) {
            ((PortraitFooterBackgroundDrawable) footer.getBackground()).setTheme(accent, borderOpacity, cornerScale);
        }
    }

    private void applyLandscapeInputBackgrounds() {
        if (!landscape) {
            return;
        }
        Drawable inputBg = newAccentInputBackground();
        if (chatInputBox != null) {
            chatInputBox.setBackground(inputBg);
        }
        if (followingInputBox != null) {
            followingInputBox.setBackground(newAccentInputBackground());
        }
        if (chatBackButton != null) {
            chatBackButton.setBackground(newAccentInputBackground());
        }
        if (followingBackButton != null) {
            followingBackButton.setBackground(newAccentInputBackground());
        }
    }

    private void setLandscapeFootersVisible(boolean visible) {
        for (int i = 0; i < landscapeFooters.size(); i++) {
            landscapeFooters.get(i).setVisibility(visible ? View.VISIBLE : View.GONE);
        }
    }

    private void applyLandscapeFooterBarsTheme() {
        for (int i = 0; i < landscapeFooters.size(); i++) {
            applyPortraitFooterTheme(landscapeFooters.get(i), accentColor, 1f, 1f);
        }
        for (int i = 0; i < landscapeFooterTextViews.size(); i++) {
            landscapeFooterTextViews.get(i).setText(buildSpectrumText());
        }
    }

    private void applyPortraitChromeTheme() {
        int fill = portraitChromeFillColor();
        float border = portraitChromeBorderOpacity();
        if (portraitHeader != null) {
            portraitHeader.setBackgroundColor(fill);
        }
        if (videoCornerMask != null) {
            videoCornerMask.setTheme(fill, border, accentColor);
        }
        boolean roundedLeft = landscape && roundedSplitEnabled;
        if (chatPanel != null) {
            chatPanel.setBackground(makePanelBackground(roundedLeft));
            chatPanel.setClipToOutline(roundedLeft);
        }
        if (followingPanel != null) {
            followingPanel.setBackground(makePanelBackground(roundedLeft));
            followingPanel.setClipToOutline(roundedLeft);
        }
        applyPortraitMiddleBarTheme(chatHeader, border);
        applyPortraitMiddleBarTheme(followingHeader, border);
        applyPortraitFooterTheme(portraitFooter, accentColor, 1f, 1f);
        applyPortraitFooterTheme(landingFooter, accentColor, 1f, 1f);
        if (landingHeader != null
                && landingHeader.getBackground() instanceof LandingHeaderBackgroundDrawable) {
            ((LandingHeaderBackgroundDrawable) landingHeader.getBackground())
                    .setAccentColor(accentColor);
        }
        if (emoteSearchInput != null) {
            // Borderless emote search field.
            emoteSearchInput.setBackground(null);
        }
        if (emotePickerPanel != null) {
            // Emote picker uses the same background color as the active Chat panel.
            emotePickerPanel.setBackground(UiKit.roundBg(fill, 30f, 0, 0, this));
            emotePickerPanel.setClipToOutline(true);
        }
        if (landscape) {
            applyLandscapeInputBackgrounds();
        }
        applyLandscapeFooterBarsTheme();
        // Following row highlights use the same accent/opacity; rebuild them once Settings closes
        // (or immediately when the player is visible).
        if (settingsPageOpen) {
            followingAccentDirty = true;
        } else if (!landingMode) {
            renderFollowing();
        }
    }

    private static void setTwoToneText(TextView view, String first, String second,
                                       int firstColor, int secondColor) {
        if (view == null) {
            return;
        }
        SpannableString text = new SpannableString(first + second);
        text.setSpan(new ForegroundColorSpan(firstColor), 0, first.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        if (second.length() > 0) {
            text.setSpan(new ForegroundColorSpan(secondColor), first.length(), text.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        view.setText(text);
    }

    private SpannableString buildLandingLogoText() {
        SpannableString logo = new SpannableString("SPECTRUMPLAYER");
        logo.setSpan(new ForegroundColorSpan(accentColor), 0, 8, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        logo.setSpan(new ForegroundColorSpan(Color.WHITE), 8, logo.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return logo;
    }

    private void fitLandingHeaderLogo(TextView logo, int widthPx, int heightPx) {
        if (logo == null || widthPx <= 0 || heightPx <= 0) {
            return;
        }
        int availW = Math.max(1, widthPx - logo.getPaddingLeft() - logo.getPaddingRight());
        int maxTextH = UiKit.dpi(this, 52);
        float scaledDensity = getResources().getDisplayMetrics().scaledDensity;
        Paint probe = new Paint(logo.getPaint());
        float chosenSp = 12f;
        for (float sp = 48f; sp >= 12f; sp -= 1f) {
            probe.setTextSize(sp * scaledDensity);
            Paint.FontMetrics fm = probe.getFontMetrics();
            float textW = probe.measureText("SPECTRUMPLAYER");
            float textH = fm.descent - fm.ascent;
            if (textW <= availW && textH <= maxTextH) {
                chosenSp = sp;
                break;
            }
        }
        float targetPx = chosenSp * scaledDensity;
        if (Math.abs(logo.getTextSize() - targetPx) > 0.5f) {
            logo.setTextSize(TypedValue.COMPLEX_UNIT_SP, chosenSp);
        }
        if (landingHeaderSubtitle != null) {
            float measuredLogoW = logo.getPaint().measureText("SPECTRUMPLAYER");
            int inset = Math.max(0, Math.round((availW - measuredLogoW) / 2f));
            if (landingHeaderSubtitle.getPaddingRight() != inset) {
                landingHeaderSubtitle.setPadding(0, 0, inset, 0);
            }
        }
    }

    private SpannableString buildLandingSubtitleText() {
        SpannableString sub = new SpannableString("MADE FOR TWITCH.TV");
        int split = 9;
        sub.setSpan(new ForegroundColorSpan(Color.WHITE), 0, split, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sub.setSpan(new ForegroundColorSpan(accentColor), split, sub.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return sub;
    }

    private void updateLandingHeaderLogo() {
        if (landingHeaderLogo != null) {
            landingHeaderLogo.setText(buildLandingLogoText());
        }
        if (landingHeaderSubtitle != null) {
            landingHeaderSubtitle.setText(buildLandingSubtitleText());
        }
    }

    private SpannableString buildSpectrumText() {
        SpannableString spectrum = new SpannableString("SPECTRUM");
        spectrum.setSpan(new ForegroundColorSpan(Color.WHITE), 0, 4, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        spectrum.setSpan(new ForegroundColorSpan(accentColor), 4, 8, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return spectrum;
    }

    private void updatePortraitPreview() {
        int fill = portraitChromeFillColor();
        float border = portraitChromeBorderOpacity();
        if (portraitPreviewFrame != null) {
            portraitPreviewFrame.setBackground(UiKit.roundBg(0xFF0B0B0D, 14f, 0, 0, this));
        }
        if (portraitPreviewHeader != null) {
            portraitPreviewHeader.setBackgroundColor(fill);
        }
        if (portraitPreviewChatBox != null) {
            portraitPreviewChatBox.setBackgroundColor(fill);
        }
        if (portraitPreviewVideoMask != null) {
            portraitPreviewVideoMask.setTheme(fill, border, accentColor);
        }
        if (portraitPreviewMiddleBar != null) {
            applyPortraitMiddleBarTheme(portraitPreviewMiddleBar, border);
        }
        applyPortraitFooterTheme(portraitPreviewFooter, accentColor, 1f, 1f);
        if (portraitPreviewChatTitle != null) {
            setTwoToneText(portraitPreviewChatTitle, "LIVE", " CHAT", accentColor, Color.WHITE);
        }
        if (portraitPreviewSubscribePill != null) {
            portraitPreviewSubscribePill.setBackground(UiKit.roundBg(accentColor, 10f, 0, 0, this));
        }
        if (portraitPreviewWatching != null) {
            setTwoToneText(portraitPreviewWatching, "7 482", " WATCHING loltyler1", accentColor, 0xFFF2F2F5);
        }
        if (portraitPreviewAccentChatLine != null) {
            setTwoToneText(portraitPreviewAccentChatLine, "Cybersloth:", " BIG T", accentColor, 0xFFF2F2F5);
        }
        if (portraitPreviewSpectrum != null) {
            portraitPreviewSpectrum.setText(buildSpectrumText());
        }
        updateLandscapePreview();
    }

    private View buildPortraitPreview() {
        int previewWidth = UiKit.dpi(this, 204);
        int headerH = UiKit.dpi(this, 16);
        int videoH = Math.round(previewWidth * 9f / 16f);
        int middleH = UiKit.dpi(this, 60);
        int chatH = UiKit.dpi(this, 54);
        int footerH = UiKit.dpi(this, 26);

        FrameLayout frame = new FrameLayout(this);
        frame.setBackground(UiKit.roundBg(0xFF0B0B0D, 14f, 0, 0, this));
        frame.setClipToOutline(true);
        frame.setElevation(UiKit.dp(this, 2));
        portraitPreviewFrame = frame;

        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        frame.addView(column, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Top header strip (follows the slider: black at 100% -> #0E0E10 at 0%).
        View header = new View(this);
        header.setBackgroundColor(portraitChromeFillColor());
        column.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, headerH));
        portraitPreviewHeader = header;

        // Video box with rounded top corners + accent fade border (square at 0%).
        FrameLayout videoBox = new FrameLayout(this);
        GradientDrawable videoBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[] { 0xFF1B2940, 0xFF3A2B5C, 0xFF242239 });
        videoBox.setBackground(videoBg);
        column.addView(videoBox, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, videoH));
        RoundedCornerMaskView mask = new RoundedCornerMaskView(this);
        mask.setClickable(false);
        mask.setFocusable(false);
        mask.setTheme(portraitChromeFillColor(), portraitChromeBorderOpacity(), accentColor);
        videoBox.addView(mask, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        portraitPreviewVideoMask = mask;
        TextView videoLabel = new TextView(this);
        videoLabel.setText("LIVE VIDEO");
        videoLabel.setTextColor(0x55FFFFFF);
        videoLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 8f);
        videoLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        videoLabel.setLetterSpacing(0.08f);
        FrameLayout.LayoutParams vlp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER);
        videoBox.addView(videoLabel, vlp);

        // Middle bar: fixed #0E0E10 fill, purple lower-half border follows the slider.
        LinearLayout middleBar = new LinearLayout(this);
        middleBar.setOrientation(LinearLayout.VERTICAL);
        middleBar.setGravity(Gravity.CENTER_VERTICAL);
        middleBar.setPadding(UiKit.dpi(this, 10), UiKit.dpi(this, 6),
                UiKit.dpi(this, 10), UiKit.dpi(this, 8));
        middleBar.setBackground(newPortraitMiddleBarBackground());
        portraitPreviewMiddleBar = middleBar;
        column.addView(middleBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, middleH));

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView chatTitle = new TextView(this);
        SpannableString liveChat = new SpannableString("LIVE CHAT");
        liveChat.setSpan(new ForegroundColorSpan(accentColor), 0, 4, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        liveChat.setSpan(new ForegroundColorSpan(Color.WHITE), 4, liveChat.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        chatTitle.setText(liveChat);
        chatTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        chatTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        portraitPreviewChatTitle = chatTitle;
        topRow.addView(chatTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView subPill = new TextView(this);
        subPill.setText("Subscribe");
        subPill.setTextColor(Color.WHITE);
        subPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 7.5f);
        subPill.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        subPill.setPadding(UiKit.dpi(this, 7), UiKit.dpi(this, 2), UiKit.dpi(this, 7), UiKit.dpi(this, 2));
        subPill.setBackground(UiKit.roundBg(accentColor, 10f, 0, 0, this));
        portraitPreviewSubscribePill = subPill;
        topRow.addView(subPill);
        middleBar.addView(topRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView meta = new TextView(this);
        SpannableString watching = new SpannableString("7 482 WATCHING loltyler1");
        watching.setSpan(new ForegroundColorSpan(accentColor), 0, 5, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        watching.setSpan(new ForegroundColorSpan(0xFFF2F2F5), 5, watching.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        meta.setText(watching);
        meta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 8f);
        meta.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        meta.setPadding(0, UiKit.dpi(this, 2), 0, 0);
        portraitPreviewWatching = meta;
        middleBar.addView(meta, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Chat box content area (follows the slider: black at 100% -> #0E0E10 at 0%).
        LinearLayout chatBox = new LinearLayout(this);
        chatBox.setOrientation(LinearLayout.VERTICAL);
        chatBox.setPadding(UiKit.dpi(this, 10), UiKit.dpi(this, 5),
                UiKit.dpi(this, 10), UiKit.dpi(this, 4));
        chatBox.setBackgroundColor(portraitChromeFillColor());
        portraitPreviewChatBox = chatBox;
        column.addView(chatBox, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, chatH));
        portraitPreviewAccentChatLine = addPreviewChatLine(chatBox, "Cybersloth:", accentColor, "BIG T");
        addPreviewChatLine(chatBox, "Jayco004:", 0xFF34D399, "u built fang on chogath");
        addPreviewChatLine(chatBox, "GoblinViolator:", 0xFFA78BFA, "forsen");
        addPreviewChatLine(chatBox, "zaza_ow2hater:", 0xFF60A5FA, "lb is so broken");

        // Footer: fixed #0E0E10, full-opacity bordered accent footer with permanent rounded corners.
        FrameLayout footer = new FrameLayout(this);
        footer.setBackground(new PortraitFooterBackgroundDrawable(this, accentColor, 1f));
        portraitPreviewFooter = footer;
        column.addView(footer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, footerH));
        TextView back = new TextView(this);
        back.setText("\u2190");
        back.setTextColor(0xFFEFEFF1);
        back.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER_VERTICAL | Gravity.START);
        blp.leftMargin = UiKit.dpi(this, 10);
        footer.addView(back, blp);
        TextView spectrum = new TextView(this);
        SpannableString spectrumText = new SpannableString("SPECTRUM");
        spectrumText.setSpan(new ForegroundColorSpan(Color.WHITE), 0, 4, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        spectrumText.setSpan(new ForegroundColorSpan(accentColor), 4, 8, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        spectrum.setText(spectrumText);
        spectrum.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        spectrum.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        portraitPreviewSpectrum = spectrum;
        FrameLayout.LayoutParams slp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER_VERTICAL | Gravity.END);
        slp.rightMargin = UiKit.dpi(this, 10);
        footer.addView(spectrum, slp);

        return frame;
    }

    private TextView addPreviewChatLine(LinearLayout parent, String user, int userColor, String message) {
        TextView line = new TextView(this);
        SpannableString text = new SpannableString(user + " " + message);
        text.setSpan(new ForegroundColorSpan(userColor), 0, user.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        text.setSpan(new ForegroundColorSpan(0xFFF2F2F5), user.length(), text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        line.setText(text);
        line.setTextSize(TypedValue.COMPLEX_UNIT_SP, 8f);
        line.setSingleLine(true);
        line.setEllipsize(android.text.TextUtils.TruncateAt.END);
        parent.addView(line, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return line;
    }

    private GradientDrawable newLandscapePreviewBackground() {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[] { 0xFF14203A, 0xFF312757, 0xFF181726 });
        d.setCornerRadius(UiKit.dp(this, 14f));
        return d;
    }

    private View buildLandscapePreview() {
        landscapePreviewDots.clear();
        FrameLayout frame = new FrameLayout(this);
        frame.setBackground(newLandscapePreviewBackground());
        frame.setClipToOutline(true);
        frame.setElevation(UiKit.dp(this, 2));
        landscapePreviewFrame = frame;

        TextView videoLabel = new TextView(this);
        videoLabel.setText("LIVE VIDEO");
        videoLabel.setTextColor(0x55FFFFFF);
        videoLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 6.5f);
        videoLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        videoLabel.setLetterSpacing(0.08f);
        videoLabel.setRotation(-90f);
        FrameLayout.LayoutParams vlp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.START | Gravity.CENTER_VERTICAL);
        vlp.leftMargin = UiKit.dpi(this, 2);
        frame.addView(videoLabel, vlp);

        int panelW = UiKit.dpi(this, 152);
        FrameLayout panel = new FrameLayout(this);
        panel.setBackground(makePanelBackground(true));
        panel.setClipToOutline(true);
        FrameLayout.LayoutParams plp = new FrameLayout.LayoutParams(panelW, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.END);
        frame.addView(panel, plp);
        landscapePreviewPanel = panel;

        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        panel.addView(column, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        FrameLayout header = new FrameLayout(this);
        header.setBackground(newPortraitMiddleBarBackground());
        LinearLayout headerContent = new LinearLayout(this);
        headerContent.setOrientation(LinearLayout.VERTICAL);
        headerContent.setGravity(Gravity.CENTER_VERTICAL);
        headerContent.setPadding(UiKit.dpi(this, 8), UiKit.dpi(this, 8),
                UiKit.dpi(this, 8), UiKit.dpi(this, 9));
        header.addView(headerContent, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        TextView title = new TextView(this);
        title.setText("FOLLOWING");
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        title.setLetterSpacing(0.01f);
        title.setSingleLine(true);
        headerContent.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView live = new TextView(this);
        live.setText("18 LIVE CHANNELS");
        live.setTextColor(accentColor);
        live.setTextSize(TypedValue.COMPLEX_UNIT_SP, 8.5f);
        live.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        live.setSingleLine(true);
        LinearLayout.LayoutParams liveLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        liveLp.topMargin = UiKit.dpi(this, 2);
        headerContent.addView(live, liveLp);
        column.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dpi(this, 66)));
        landscapePreviewHeader = header;
        landscapePreviewLive = live;

        LinearLayout rows = new LinearLayout(this);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setPadding(UiKit.dpi(this, 6), UiKit.dpi(this, 4), UiKit.dpi(this, 6), UiKit.dpi(this, 4));
        column.addView(rows, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        addLandscapePreviewRow(rows, "Ziraran", "Path of Exile 2", "3.5K", false);
        addLandscapePreviewRow(rows, "Mathil1", "Path of Exile 2", "1.2K", true);
        addLandscapePreviewRow(rows, "melina", "Just Chatting", "910", false);
        addLandscapePreviewRow(rows, "StudyTme", "IRL", "800", false);

        // Settings preview shows the non-floating footer, lowered 50% and clipped by the panel.
        FrameLayout footer = new FrameLayout(this);
        footer.setBackground(new PortraitFooterBackgroundDrawable(this, accentColor, 1f));
        panel.addView(footer, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dpi(this, LANDSCAPE_FOOTER_HEIGHT_DP),
                Gravity.BOTTOM));
        footer.setTranslationY(UiKit.dp(this, LANDSCAPE_FOOTER_OFFSET_DP));
        panel.setClipChildren(true);
        landscapePreviewFooter = footer;
        TextView back = new TextView(this);
        back.setText("\u2190");
        back.setTextColor(0xFFEFEFF1);
        back.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.START);
        blp.leftMargin = UiKit.dpi(this, 9);
        blp.topMargin = UiKit.dpi(this, 5);
        footer.addView(back, blp);
        TextView spectrum = new TextView(this);
        spectrum.setText(buildSpectrumText());
        // Preview mirrors the resized landscape footer SPECTRUM text.
        spectrum.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.4f);
        spectrum.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        FrameLayout.LayoutParams slp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        slp.rightMargin = UiKit.dpi(this, 9);
        slp.topMargin = UiKit.dpi(this, 8);
        footer.addView(spectrum, slp);
        landscapePreviewSpectrum = spectrum;

        updateLandscapePreview();
        return frame;
    }

    private void addLandscapePreviewRow(LinearLayout parent, String name, String game,
                                        String viewersText, boolean active) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(UiKit.dpi(this, 3), UiKit.dpi(this, 4), UiKit.dpi(this, 5), UiKit.dpi(this, 4));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = UiKit.dpi(this, 1);
        rlp.bottomMargin = UiKit.dpi(this, 1);
        row.setLayoutParams(rlp);
        if (active) {
            row.setBackground(UiKit.roundBg(accentHighlightColor(), 6f, accentHighlightBorderColor(), 1f, this));
            landscapePreviewActiveRow = row;
        }
        View bar = new View(this);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(UiKit.dpi(this, 2.5f), UiKit.dpi(this, 20));
        blp.leftMargin = UiKit.dpi(this, 3);
        blp.rightMargin = UiKit.dpi(this, 4);
        bar.setLayoutParams(blp);
        bar.setBackground(UiKit.roundBg(active ? accentActiveBarColor() : Color.TRANSPARENT, 1.5f, 0, 0, this));
        row.addView(bar);
        if (active) {
            landscapePreviewActiveBar = bar;
        }

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout nameRow = new LinearLayout(this);
        nameRow.setOrientation(LinearLayout.HORIZONTAL);
        nameRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView nameTv = new TextView(this);
        nameTv.setText(name);
        nameTv.setTextColor(active ? Color.WHITE : 0xFFE8E8EE);
        nameTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        nameTv.setSingleLine(true);
        nameTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        nameTv.setTypeface(Typeface.create("sans-serif", active ? Typeface.BOLD : Typeface.NORMAL));
        nameRow.addView(nameTv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        View dot = new View(this);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(UiKit.dpi(this, 5), UiKit.dpi(this, 5));
        dlp.leftMargin = UiKit.dpi(this, 3);
        dot.setLayoutParams(dlp);
        dot.setBackground(UiKit.roundBg(accentColor, 3f, 0, 0, this));
        nameRow.addView(dot);
        landscapePreviewDots.add(dot);
        textCol.addView(nameRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView gameTv = new TextView(this);
        gameTv.setText(game);
        gameTv.setTextColor(COLOR_MUTED);
        gameTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 7.8f);
        gameTv.setSingleLine(true);
        gameTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        textCol.addView(gameTv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        row.addView(textCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView viewers = new TextView(this);
        viewers.setText(viewersText);
        viewers.setTextColor(active ? Color.WHITE : COLOR_MUTED);
        viewers.setTextSize(TypedValue.COMPLEX_UNIT_SP, 8.5f);
        viewers.setTypeface(Typeface.create("sans-serif", active ? Typeface.BOLD : Typeface.NORMAL));
        viewers.setGravity(Gravity.END);
        viewers.setSingleLine(true);
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        vlp.leftMargin = UiKit.dpi(this, 4);
        row.addView(viewers, vlp);
        parent.addView(row);
    }

    private void updateLandscapePreview() {
        float border = portraitChromeBorderOpacity();
        if (landscapePreviewFrame != null) {
            landscapePreviewFrame.setBackground(newLandscapePreviewBackground());
        }
        if (landscapePreviewPanel != null) {
            landscapePreviewPanel.setBackground(makePanelBackground(true));
            landscapePreviewPanel.setClipToOutline(true);
        }
        if (landscapePreviewHeader != null) {
            applyPortraitMiddleBarTheme(landscapePreviewHeader, border);
        }
        applyPortraitFooterTheme(landscapePreviewFooter, accentColor, 1f, 1f);
        if (landscapePreviewLive != null) {
            landscapePreviewLive.setTextColor(accentColor);
        }
        if (landscapePreviewSpectrum != null) {
            landscapePreviewSpectrum.setText(buildSpectrumText());
        }
        if (landscapePreviewActiveRow != null) {
            landscapePreviewActiveRow.setBackground(UiKit.roundBg(accentHighlightColor(), 6f, accentHighlightBorderColor(), 1f, this));
        }
        if (landscapePreviewActiveBar != null) {
            landscapePreviewActiveBar.setBackground(UiKit.roundBg(accentActiveBarColor(), 1.5f, 0, 0, this));
        }
        for (int i = 0; i < landscapePreviewDots.size(); i++) {
            landscapePreviewDots.get(i).setBackground(UiKit.roundBg(accentColor, 3f, 0, 0, this));
        }
    }

    // ---------------- in-app clip overlay ----------------
    private void setupClipOverlayPage() {
        clipOverlayPage = new FrameLayout(this);
        clipOverlayPage.setBackgroundColor(Color.BLACK);
        clipOverlayPage.setClickable(true);
        clipOverlayPage.setVisibility(View.GONE);
        clipOverlayPage.setElevation(UiKit.dp(this, 70));
        root.addView(clipOverlayPage, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setBackgroundColor(Color.BLACK);
        clipOverlayPage.addView(container, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setBackgroundColor(0xFF0F0F12);
        header.setPadding(UiKit.dpi(this, 6), UiKit.dpi(this, 8), UiKit.dpi(this, 14), UiKit.dpi(this, 8));
        ImageView back = new ImageView(this);
        back.setImageResource(R.drawable.ic_back);
        back.setColorFilter(COLOR_TEXT);
        back.setPadding(UiKit.dpi(this, 12), UiKit.dpi(this, 12), UiKit.dpi(this, 12), UiKit.dpi(this, 12));
        back.setClickable(true);
        back.setFocusable(true);
        back.setContentDescription("Back");
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                closeClipOverlay();
            }
        });
        header.addView(back, new LinearLayout.LayoutParams(UiKit.dpi(this, 46), UiKit.dpi(this, 46)));
        clipOverlayTitle = new TextView(this);
        clipOverlayTitle.setText("Clip");
        clipOverlayTitle.setTextColor(COLOR_TEXT);
        clipOverlayTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
        clipOverlayTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        clipOverlayTitle.setSingleLine(true);
        clipOverlayTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.leftMargin = UiKit.dpi(this, 4);
        header.addView(clipOverlayTitle, tlp);
        container.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dpi(this, 58)));

        View divider = new View(this);
        divider.setBackgroundColor(settingsLineColor());
        container.addView(divider, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, UiKit.dpi(this, 1))));

        clipWebView = new WebView(this);
        clipWebView.setBackgroundColor(Color.BLACK);
        WebSettings cs = clipWebView.getSettings();
        cs.setJavaScriptEnabled(true);
        cs.setDomStorageEnabled(true);
        cs.setDatabaseEnabled(true);
        cs.setAllowFileAccess(false);
        cs.setAllowContentAccess(false);
        cs.setAllowFileAccessFromFileURLs(false);
        cs.setAllowUniversalAccessFromFileURLs(false);
        cs.setSaveFormData(false);
        cs.setSafeBrowsingEnabled(true);
        cs.setMediaPlaybackRequiresUserGesture(false);
        cs.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        cs.setSupportZoom(false);
        cs.setBuiltInZoomControls(false);
        cs.setDisplayZoomControls(false);
        cs.setUseWideViewPort(true);
        cs.setLoadWithOverviewMode(true);
        cs.setTextZoom(100);
        CookieManager cc = CookieManager.getInstance();
        cc.setAcceptCookie(true);
        cc.setAcceptThirdPartyCookies(clipWebView, true);
        clipWebView.setWebChromeClient(new WebChromeClient());
        clipWebView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl() != null ? request.getUrl().toString() : "";
                return !url.startsWith("https://");
            }
        });
        container.addView(clipWebView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
    }

    private void openClipInBrowser(FollowsClient.Clip clip) {
        if (clip == null) {
            return;
        }
        String slug = clip.slug == null ? "" : clip.slug.trim();
        if (slug.isEmpty()) {
            return;
        }
        String channelPart = clip.broadcasterLogin == null || clip.broadcasterLogin.isEmpty()
                ? "" : clip.broadcasterLogin + "/";
        String url = "https://www.twitch.tv/" + channelPart + "clip/" + slug;
        // Open clips in the device browser (never the Twitch app). PiP is only for the live player.
        openUrlInDefaultBrowser(url, "No browser available.");
    }

    private String resolveDefaultBrowserPackage() {
        try {
            PackageManager pm = getPackageManager();
            // Probe a non-Twitch URL: the default handler for it is the device browser, not Twitch.
            Intent probe = new Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com/"));
            probe.addCategory(Intent.CATEGORY_BROWSABLE);
            ResolveInfo ri = pm.resolveActivity(probe, PackageManager.MATCH_DEFAULT_ONLY);
            if (ri != null && ri.activityInfo != null && ri.activityInfo.packageName != null) {
                String p = ri.activityInfo.packageName;
                String pl = p.toLowerCase(Locale.US);
                if (!p.equals(getPackageName()) && !pl.contains("twitch") && !p.equals("android")
                        && (pl.contains("chrome") || pl.contains("browser") || pl.contains("firefox")
                        || pl.contains("mozilla") || pl.contains("samsung") || pl.contains("opera")
                        || pl.contains("brave") || pl.contains("edge") || pl.contains("duckduckgo")
                        || pl.contains("vivaldi") || pl.contains("yandex") || pl.contains("naver"))) {
                    return p;
                }
            }
            List<ResolveInfo> list = pm.queryIntentActivities(probe, PackageManager.MATCH_DEFAULT_ONLY);
            String fallback = null;
            if (list != null) {
                for (int i = 0; i < list.size(); i++) {
                    ResolveInfo r = list.get(i);
                    if (r == null || r.activityInfo == null || r.activityInfo.packageName == null) {
                        continue;
                    }
                    String p = r.activityInfo.packageName;
                    String pl = p.toLowerCase(Locale.US);
                    if (p.equals(getPackageName()) || pl.contains("twitch") || p.equals("android")) {
                        continue;
                    }
                    if (pl.contains("chrome") || pl.contains("browser") || pl.contains("firefox")
                            || pl.contains("mozilla") || pl.contains("samsung") || pl.contains("opera")
                            || pl.contains("brave") || pl.contains("edge") || pl.contains("duckduckgo")
                            || pl.contains("vivaldi") || pl.contains("yandex") || pl.contains("naver")) {
                        return p;
                    }
                    if (fallback == null) {
                        fallback = p;
                    }
                }
            }
            return fallback;
        } catch (Exception ignored) {
            return null;
        }
    }

    private void openUrlInDefaultBrowser(final String url, final String errorMessage) {
        if (url == null || url.isEmpty()) {
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addCategory(Intent.CATEGORY_BROWSABLE);
            String pkg = resolveDefaultBrowserPackage();
            if (pkg != null) {
                intent.setPackage(pkg);
            }
            startActivity(intent);
        } catch (Exception e) {
            try {
                Intent fallback = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                fallback.addCategory(Intent.CATEGORY_BROWSABLE);
                startActivity(fallback);
            } catch (Exception e2) {
                Toast.makeText(MainActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void closeClipOverlay() {
        clipOverlayOpen = false;
        if (clipWebView != null) {
            try {
                clipWebView.stopLoading();
                clipWebView.loadUrl("about:blank");
            } catch (Exception ignored) {
            }
        }
        if (clipOverlayPage != null) {
            clipOverlayPage.setVisibility(View.GONE);
        }
    }

    // ---------------- settings page ----------------
    private void setupSettingsPage() {
        settingsPage = new FrameLayout(this);
        settingsPage.setBackgroundColor(Color.BLACK);
        settingsPage.setClickable(true);
        settingsPage.setVisibility(View.GONE);
        settingsPage.setElevation(UiKit.dp(this, 55));
        root.addView(settingsPage, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setBackgroundColor(Color.BLACK);
        settingsPage.addView(container, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(UiKit.dpi(this, 8), UiKit.dpi(this, 18), UiKit.dpi(this, 16), UiKit.dpi(this, 10));
        ImageView back = new ImageView(this);
        back.setImageResource(R.drawable.ic_back);
        back.setColorFilter(COLOR_TEXT);
        back.setPadding(UiKit.dpi(this, 13), UiKit.dpi(this, 13), UiKit.dpi(this, 13), UiKit.dpi(this, 13));
        back.setClickable(true);
        back.setFocusable(true);
        back.setContentDescription("Back");
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideSettingsPage();
            }
        });
        header.addView(back, new LinearLayout.LayoutParams(UiKit.dpi(this, 50), UiKit.dpi(this, 50)));
        TextView title = new TextView(this);
        title.setText("Settings");
        title.setTextColor(COLOR_TEXT);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 23f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.leftMargin = UiKit.dpi(this, 4);
        header.addView(title, tlp);
        container.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        scroll.setPadding(0, 0, 0, UiKit.dpi(this, 36));
        container.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        settingsContent = new LinearLayout(this);
        settingsContent.setOrientation(LinearLayout.VERTICAL);
        int pad = UiKit.dpi(this, 16);
        settingsContent.setPadding(pad, 0, pad, pad);
        scroll.addView(settingsContent, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        // Keep a reference to rebuild; reuse tag on the outer page.
        settingsPage.setTag(settingsContent);
    }

    private void showSettingsPage() {
        settingsPageOpen = true;
        updatePipParams();
        resetVideoPaneButtonsJs();
        hidePanelDragHint();
        hideLandscapeSwipeHint();
        hidePortraitSwipeHint();
        buildSettingsPageContent();
        if (settingsPage != null) {
            settingsPage.setVisibility(View.VISIBLE);
            settingsPage.bringToFront();
        }
        updateChatPausedButton();
    }

    private void hideSettingsPage() {
        settingsPageOpen = false;
        updatePipParams();
        if (settingsPage != null) {
            settingsPage.setVisibility(View.GONE);
        }
        applyStreamBlurSettingsJs();
        if (followingAccentDirty) {
            followingAccentDirty = false;
            renderFollowing();
        }
        if (landingMode) {
            if (landingPage != null) {
                landingPage.setVisibility(View.VISIBLE);
                landingPage.bringToFront();
            }
            renderLandingPage();
        } else {
            updateOverlayVisibility();
        }
        updateChatPausedButton();
    }

    private LinearLayout settingsCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(UiKit.roundBg(0xFF141419, 10f, 0, 0, this));
        return card;
    }

    private int settingsLineColor() {
        return blendColor(0xFF141419, accentColor, 0.42f);
    }

    private void addSettingsSection(String label) {
        if (settingsContent == null) {
            return;
        }
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextColor(COLOR_MUTED);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = UiKit.dpi(this, 4);
        lp.topMargin = UiKit.dpi(this, settingsContent.getChildCount() == 0 ? 6 : 18);
        lp.bottomMargin = UiKit.dpi(this, 7);
        settingsContent.addView(tv, lp);
    }

    private void addSettingsDivider(LinearLayout card) {
        View divider = new View(this);
        divider.setBackgroundColor(settingsLineColor());
        settingsDividerViews.add(divider);
        card.addView(divider, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, UiKit.dpi(this, 1))));
    }

    private void addSettingsToggle(LinearLayout card, String label, String subtitle, boolean checked,
                                   final CompoundButton.OnCheckedChangeListener listener) {
        if (card.getChildCount() > 0) {
            addSettingsDivider(card);
        }
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(UiKit.dpi(this, 14), UiKit.dpi(this, 11), UiKit.dpi(this, 12), UiKit.dpi(this, 11));
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView name = new TextView(this);
        name.setText(label);
        name.setTextColor(COLOR_TEXT);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        texts.addView(name);
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = new TextView(this);
            sub.setText(subtitle);
            sub.setTextColor(COLOR_MUTED);
            sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            sub.setLineSpacing(0f, 1.08f);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.topMargin = UiKit.dpi(this, 2);
            texts.addView(sub, slp);
        }
        row.addView(texts);
        Switch sw = new Switch(this);
        sw.setChecked(checked);
        int[][] states = new int[][] {
                new int[] { android.R.attr.state_checked },
                new int[] { -android.R.attr.state_checked }
        };
        sw.setThumbTintList(new ColorStateList(states, new int[] { accentColor, 0xFF8A8A99 }));
        sw.setTrackTintList(new ColorStateList(states, new int[] { accentColor, 0xFF2A2A35 }));
        sw.setOnCheckedChangeListener(listener);
        accentSettingSwitches.add(sw);
        LinearLayout.LayoutParams swlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        swlp.leftMargin = UiKit.dpi(this, 10);
        row.addView(sw, swlp);
        card.addView(row);
    }

    private void addSettingsAction(LinearLayout card, String label, String subtitle, String actionText,
                                   final View.OnClickListener listener) {
        if (card.getChildCount() > 0) {
            addSettingsDivider(card);
        }
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(UiKit.dpi(this, 14), UiKit.dpi(this, 11), UiKit.dpi(this, 12), UiKit.dpi(this, 11));
        row.setClickable(true);
        row.setFocusable(true);
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView name = new TextView(this);
        name.setText(label);
        name.setTextColor(COLOR_TEXT);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        texts.addView(name);
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = new TextView(this);
            sub.setText(subtitle);
            sub.setTextColor(Color.parseColor("#8A8A99"));
            sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            sub.setLineSpacing(0f, 1.08f);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.topMargin = UiKit.dpi(this, 2);
            texts.addView(sub, slp);
        }
        row.addView(texts);
        TextView action = new TextView(this);
        action.setText(actionText);
        action.setTextColor(Color.WHITE);
        action.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        action.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        action.setGravity(Gravity.CENTER);
        action.setPadding(UiKit.dpi(this, 14), UiKit.dpi(this, 8), UiKit.dpi(this, 14), UiKit.dpi(this, 8));
        action.setBackground(UiKit.roundBg(accentColor, 10f, 0, 0, this));
        action.setClickable(true);
        action.setFocusable(true);
        action.setOnClickListener(listener);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.leftMargin = UiKit.dpi(this, 10);
        row.addView(action, alp);
        row.setOnClickListener(listener);
        card.addView(row);
    }

    private void launchPerformanceTest() {
        performanceTestRunning = true;
        try {
            startActivity(new Intent(MainActivity.this, PerformanceTestActivity.class));
        } catch (Exception e) {
            performanceTestRunning = false;
            Toast.makeText(this, "Could not start the video performance test.", Toast.LENGTH_SHORT).show();
        }
    }

    private void addSettingsSlider(LinearLayout card, String label, String subtitle, int value,
                                   int max, String valueSuffix,
                                   final SeekBar.OnSeekBarChangeListener listener) {
        addSettingsSlider(card, label, subtitle, value, 0, max, valueSuffix, listener);
    }

    private void addSettingsSlider(LinearLayout card, String label, String subtitle, int value,
                                   final int min, final int max, String valueSuffix,
                                   final SeekBar.OnSeekBarChangeListener listener) {
        final int span = Math.max(1, max - min);
        final int initial = Math.max(min, Math.min(max, value));
        if (card.getChildCount() > 0) {
            addSettingsDivider(card);
        }
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(UiKit.dpi(this, 14), UiKit.dpi(this, 12),
                UiKit.dpi(this, 14), UiKit.dpi(this, 8));

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView name = new TextView(this);
        name.setText(label);
        name.setTextColor(COLOR_TEXT);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        topRow.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final TextView valueView = new TextView(this);
        valueView.setText(initial + valueSuffix);
        valueView.setTextColor(accentColor);
        valueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        valueView.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        accentSettingTextViews.add(valueView);
        LinearLayout.LayoutParams valueLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        valueLp.leftMargin = UiKit.dpi(this, 10);
        topRow.addView(valueView, valueLp);
        wrap.addView(topRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = new TextView(this);
            sub.setText(subtitle);
            sub.setTextColor(COLOR_MUTED);
            sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            sub.setLineSpacing(0f, 1.08f);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.topMargin = UiKit.dpi(this, 2);
            wrap.addView(sub, slp);
        }

        SeekBar seek = new SeekBar(this);
        seek.setMax(span);
        seek.setProgress(initial - min);
        seek.setProgressTintList(ColorStateList.valueOf(accentColor));
        seek.setProgressBackgroundTintList(ColorStateList.valueOf(0xFF2A2A35));
        seek.setThumbTintList(ColorStateList.valueOf(accentColor));
        accentSettingSeekBars.add(seek);
        seek.setContentDescription(label);
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int clampedProgress = Math.max(0, Math.min(span, progress));
                int actual = min + clampedProgress;
                valueView.setText(actual + valueSuffix);
                listener.onProgressChanged(seekBar, actual, fromUser);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                listener.onStartTrackingTouch(seekBar);
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                listener.onStopTrackingTouch(seekBar);
            }
        });
        LinearLayout.LayoutParams seekLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        seekLp.topMargin = UiKit.dpi(this, 4);
        wrap.addView(seek, seekLp);
        card.addView(wrap);
    }

    private void addSettingsColorSlider(LinearLayout card) {
        if (card.getChildCount() > 0) {
            addSettingsDivider(card);
        }
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(UiKit.dpi(this, 14), UiKit.dpi(this, 12),
                UiKit.dpi(this, 14), UiKit.dpi(this, 12));

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView name = new TextView(this);
        name.setText("Accent color");
        name.setTextColor(COLOR_TEXT);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        topRow.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView hexView = new TextView(this);
        hexView.setText(UiKit.colorHex(accentColor));
        hexView.setTextColor(accentColor);
        hexView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        hexView.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        LinearLayout.LayoutParams hexLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hexLp.leftMargin = UiKit.dpi(this, 10);
        topRow.addView(hexView, hexLp);
        portraitColorHexView = hexView;
        wrap.addView(topRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView sub = new TextView(this);
        sub.setText("Slide through the colour palette: both ends are #FF4747, the highest RGB channel is always 255 and the default is #9147FF.");
        sub.setTextColor(COLOR_MUTED);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        sub.setLineSpacing(0f, 1.08f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = UiKit.dpi(this, 2);
        wrap.addView(sub, slp);

        PaletteColorSliderView slider = new PaletteColorSliderView(this);
        slider.setProgress(accentHueTenths);
        slider.setAccentColor(accentColor);
        slider.setListener(new PaletteColorSliderView.Listener() {
            @Override
            public void onHueChanged(int hueTenths) {
                onAccentHueChanged(hueTenths);
            }
        });
        portraitColorSlider = slider;
        LinearLayout.LayoutParams trackLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dpi(this, 42));
        trackLp.topMargin = UiKit.dpi(this, 4);
        wrap.addView(slider, trackLp);
        card.addView(wrap, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void onAccentHueChanged(int hueTenths) {
        int clamped = Math.max(0, Math.min(PaletteColorSliderView.MAX_HUE_TENTHS, hueTenths));
        if (clamped == accentHueTenths) {
            return;
        }
        accentHueTenths = clamped;
        accentColor = UiKit.paletteColorForHue(accentHueTenths / 10f);
        accentColorSoft = UiKit.lightenColor(accentColor, 0.34f);
        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                .putInt(PREF_ACCENT_HUE, accentHueTenths).apply();
        applyAccentTheme();
    }

    private void applyAccentToSettingsWidgets() {
        int[][] states = new int[][] {
                new int[] { android.R.attr.state_checked },
                new int[] { -android.R.attr.state_checked }
        };
        for (int i = 0; i < accentSettingSwitches.size(); i++) {
            Switch sw = accentSettingSwitches.get(i);
            sw.setThumbTintList(new ColorStateList(states, new int[] { accentColor, 0xFF8A8A99 }));
            sw.setTrackTintList(new ColorStateList(states, new int[] { accentColor, 0xFF2A2A35 }));
        }
        for (int i = 0; i < accentSettingSeekBars.size(); i++) {
            SeekBar sb = accentSettingSeekBars.get(i);
            sb.setProgressTintList(ColorStateList.valueOf(accentColor));
            sb.setThumbTintList(ColorStateList.valueOf(accentColor));
        }
        for (int i = 0; i < accentSettingTextViews.size(); i++) {
            accentSettingTextViews.get(i).setTextColor(accentColor);
        }
        for (int i = 0; i < settingsDividerViews.size(); i++) {
            settingsDividerViews.get(i).setBackgroundColor(settingsLineColor());
        }
        if (portraitPreviewFrame != null) {
            portraitPreviewFrame.setBackground(UiKit.roundBg(0xFF0B0B0D, 14f, 0, 0, this));
        }
        if (landscapePreviewFrame != null) {
            landscapePreviewFrame.setBackground(newLandscapePreviewBackground());
        }
        if (portraitColorSlider != null) {
            if (portraitColorSlider.getProgress() != accentHueTenths) {
                portraitColorSlider.setProgress(accentHueTenths);
            }
            portraitColorSlider.setAccentColor(accentColor);
        }
        if (portraitColorHexView != null) {
            portraitColorHexView.setText(UiKit.colorHex(accentColor));
            portraitColorHexView.setTextColor(accentColor);
        }
    }

    private void updatePrimaryButtonAccents() {
        if (videoBlockedSettingsButton != null) {
            videoBlockedSettingsButton.setBackground(UiKit.roundBg(accentColor, 10f, 0, 0, this));
        }
        if (followingLoginButton != null) {
            followingLoginButton.setBackground(UiKit.roundBg(accentColor, 10f, 0, 0, this));
        }
        if (retryButton != null) {
            retryButton.setBackground(UiKit.roundBg(accentColor, 10f, 0, 0, this));
        }
    }

    private void updateLiveTextAccentColors() {
        if (chatLive != null && chatLive.getCurrentTextColor() != COLOR_MUTED) {
            chatLive.setTextColor(accentColor);
        }
        if (followingLive != null && followingLive.getCurrentTextColor() != COLOR_MUTED) {
            followingLive.setTextColor(accentColor);
        }
    }

    private void injectAccentColorJs() {
        if (webView == null) {
            return;
        }
        String js = "(function(){try{if(window.__ptpSetAccentColor){window.__ptpSetAccentColor('"
                + UiKit.colorHex(accentColor) + "');}}catch(e){}})();";
        try {
            webView.evaluateJavascript(js, null);
        } catch (Exception ignored) {
        }
    }

    private void applyAccentTheme() {
        accentColor = UiKit.paletteColorForHue(accentHueTenths / 10f);
        accentColorSoft = UiKit.lightenColor(accentColor, 0.34f);
        applyPortraitChromeTheme();
        if (portraitFooterTextView != null) {
            portraitFooterTextView.setText(buildSpectrumText());
        }
        if (landingFooterTextView != null) {
            landingFooterTextView.setText(buildSpectrumText());
        }
        applyHeaderTitles(landscape);
        updateLiveTextAccentColors();
        applyLiveLabels();
        updatePortraitStreamBar();
        updateBottomNav();
        updateLandingHeaderLogo();
        updatePrimaryButtonAccents();
        if (speechBorderView != null) {
            speechBorderView.setAccentColor(accentColor);
        }
        if (panelDragHint != null) {
            panelDragHint.setAccentColor(accentColor);
        }
        if (dragSwipeRightHint != null) {
            dragSwipeRightHint.setAccentColor(accentColor);
        }
        if (landscapeSwipeHint != null) {
            landscapeSwipeHint.setAccentColor(accentColor);
        }
        if (portraitSwipeHint != null) {
            portraitSwipeHint.setAccentColor(accentColor);
        }
        updateInAppPipBorderTheme();
        updateInAppPipCloseTheme();
        if (chatPausedContainer != null) {
            chatPausedContainer.setAccentColor(accentColor);
        }
        if (speechSendButton != null) {
            speechSendButton.setBackground(UiKit.roundBg(accentColor, 20f, 0, 0, this));
        }
        if (speechUndoButton != null) {
            speechUndoButton.setBackground(UiKit.roundBg(accentColor, 20f, 0, 0, this));
        }
        applyAccentToSettingsWidgets();
        updatePortraitPreview();
        updateStreamUptimeLabel();
        updateSpectrumHintTheme();
        injectAccentColorJs();
    }

    private View wrapScaledPreview(View content, int unscaledW, int unscaledH, float scale) {
        FrameLayout wrapper = new FrameLayout(this);
        wrapper.setClipChildren(true);
        FrameLayout.LayoutParams contentLp = new FrameLayout.LayoutParams(
                unscaledW, unscaledH, Gravity.TOP | Gravity.START);
        wrapper.addView(content, contentLp);
        content.setPivotX(0f);
        content.setPivotY(0f);
        content.setScaleX(scale);
        content.setScaleY(scale);
        int scaledW = Math.max(1, Math.round(unscaledW * scale));
        int scaledH = Math.max(1, Math.round(unscaledH * scale));
        wrapper.setLayoutParams(new LinearLayout.LayoutParams(scaledW, scaledH));
        return wrapper;
    }

    private TextView previewCaption(String text) {
        TextView caption = new TextView(this);
        caption.setText(text);
        caption.setTextColor(COLOR_MUTED);
        caption.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f);
        caption.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        caption.setLetterSpacing(0.06f);
        caption.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = UiKit.dpi(this, 5);
        caption.setLayoutParams(lp);
        return caption;
    }

    private void addPortraitPreview(LinearLayout card) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setGravity(Gravity.CENTER_HORIZONTAL);
        wrap.setPadding(UiKit.dpi(this, 14), UiKit.dpi(this, 12),
                UiKit.dpi(this, 14), UiKit.dpi(this, 12));
        TextView label = new TextView(this);
        label.setText("PREVIEW");
        label.setTextColor(COLOR_MUTED);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        label.setLetterSpacing(0.08f);
        wrap.addView(label, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        int portraitW = UiKit.dpi(this, 204);
        int portraitH = UiKit.dpi(this, 16) + Math.round(portraitW * 9f / 16f)
                + UiKit.dpi(this, 60) + UiKit.dpi(this, 54) + UiKit.dpi(this, 26);
        int gap = UiKit.dpi(this, 12);
        int rootW = lastRootWidth > 0 ? lastRootWidth : getResources().getDisplayMetrics().widthPixels;
        int available = Math.max(1, rootW - UiKit.dpi(this, 60));
        // Both previews share the exact same (portrait-sized) frame; the landscape preview
        // shows the right portion of the landscape layout with the left video part cropped.
        float scale = (available - gap) / (float) (2 * portraitW);
        scale = Math.max(0.30f, Math.min(0.86f, scale));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL);

        LinearLayout portraitCol = new LinearLayout(this);
        portraitCol.setOrientation(LinearLayout.VERTICAL);
        portraitCol.setGravity(Gravity.CENTER_HORIZONTAL);
        portraitCol.addView(wrapScaledPreview(buildPortraitPreview(), portraitW, portraitH, scale));
        portraitCol.addView(previewCaption("PORTRAIT"));
        row.addView(portraitCol);

        Space spacer = new Space(this);
        row.addView(spacer, new LinearLayout.LayoutParams(gap, 1));

        LinearLayout landscapeCol = new LinearLayout(this);
        landscapeCol.setOrientation(LinearLayout.VERTICAL);
        landscapeCol.setGravity(Gravity.CENTER_HORIZONTAL);
        landscapeCol.addView(wrapScaledPreview(buildLandscapePreview(), portraitW, portraitH, scale));
        landscapeCol.addView(previewCaption("LANDSCAPE"));
        row.addView(landscapeCol);

        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = UiKit.dpi(this, 8);
        wrap.addView(row, rowLp);
        card.addView(wrap, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void buildSettingsPageContent() {
        if (settingsContent == null) {
            return;
        }
        settingsContent.removeAllViews();
        settingsDividerViews.clear();
        accentSettingSwitches.clear();
        accentSettingSeekBars.clear();
        accentSettingTextViews.clear();
        portraitColorSlider = null;
        portraitColorHexView = null;
        portraitPreviewFrame = null;
        landscapePreviewFrame = null;
        landscapePreviewPanel = null;
        landscapePreviewHeader = null;
        landscapePreviewFooter = null;
        landscapePreviewActiveRow = null;
        landscapePreviewActiveBar = null;
        landscapePreviewLive = null;
        landscapePreviewSpectrum = null;
        landscapePreviewDots.clear();
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        addSettingsSection("Playback");
        LinearLayout playback = settingsCard();
        addSettingsToggle(playback, "Background play",
                "Keep the stream playing when the app is in the background.",
                backgroundPlayEnabled, new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        backgroundPlayEnabled = isChecked;
                        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                                .putBoolean(PREF_BACKGROUND_PLAY, isChecked).apply();
                        if (!isChecked) {
                            stopPlaybackService();
                        } else if (!landingMode) {
                            startPlaybackService();
                        }
                    }
                });
        addSettingsToggle(playback, "Picture-in-picture on links",
                "Keep the stream in a small floating window when opening links.",
                pipOnLinkEnabled, new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        pipOnLinkEnabled = isChecked;
                        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                                .putBoolean(PREF_PIP_LINKS, isChecked).apply();
                    }
                });
        addSettingsToggle(playback, "PiP when minimizing",
                "Always shrink the whole app into a floating PiP window when you swipe up to minimize it.",
                pipOnMinimizeEnabled, new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        pipOnMinimizeEnabled = isChecked;
                        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                                .putBoolean(PREF_PIP_ON_MINIMIZE, isChecked).apply();
                        updatePipParams();
                    }
                });
        addSettingsToggle(playback, "Only allow video on Wi-Fi",
                "Block video playback whenever the device is not connected to Wi-Fi.",
                wifiOnlyVideo, new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        wifiOnlyVideo = isChecked;
                        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                                .putBoolean(PREF_WIFI_ONLY_VIDEO, isChecked).apply();
                        onVideoNetworkSettingsChanged();
                    }
                });
        addSettingsToggle(playback, "Disable video rendering on mobile data",
                "Do not load or render the video while using mobile data.",
                disableMobileVideo, new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        disableMobileVideo = isChecked;
                        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                                .putBoolean(PREF_DISABLE_MOBILE_VIDEO, isChecked).apply();
                        onVideoNetworkSettingsChanged();
                    }
                });
        settingsContent.addView(playback);

        addSettingsSection("Video");
        LinearLayout video = settingsCard();
        addSettingsToggle(video, "Blurred background",
                "Blurred fill behind the video in fullscreen mode.",
                nativeBlurBackground, new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        nativeBlurBackground = isChecked;
                        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                                .putBoolean(PREF_BLUR_BACKGROUND, isChecked).apply();
                        applyJsShowFpsAndBlur();
                    }
                });
        addSettingsToggle(video, "Rounded landscape panel seam",
                "Round the corner where the video meets the side panel in landscape.",
                roundedSplitEnabled, new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        setRoundedSplitEnabled(isChecked);
                    }
                });
        addSettingsToggle(video, "Show hints",
                "Show on-screen tips such as SPECTRUM gestures and the landscape panel drag hint.",
                hintsEnabled, new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        hintsEnabled = isChecked;
                        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                                .putBoolean(PREF_HINTS_ENABLED, isChecked).apply();
                        if (!isChecked) {
                            hideSpectrumHint();
                            hidePanelDragHint();
                            hideLandscapeSwipeHint();
                            hidePortraitSwipeHint();
                        } else if (!landingMode) {
                            updateResizeGrip();
                            updatePortraitSwipeHint();
                            maybeShowSpectrumHint();
                        }
                    }
                });
        settingsContent.addView(video);

        addSettingsSection("Performance");
        LinearLayout performance = settingsCard();
        addSettingsAction(performance, "Test video performance",
                "Runs the TestUFO 60 FPS video test in the same WebView rendering engine as the player. "
                        + "Includes a blurred-background toggle while the test is running.",
                "Start", new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        launchPerformanceTest();
                    }
                });
        settingsContent.addView(performance);

        addSettingsSection("Portrait");
        LinearLayout portrait = settingsCard();
        addPortraitPreview(portrait);
        addSettingsSlider(portrait, "Portrait border opacity",
                "Fades the accent-colored portrait border (video corners and middle bar) and blends the header and chat box from black (100%) to #0E0E10 (0%). At 0% the video corners and middle-bar bottom corners are square. The middle bar and footer stay #0E0E10.",
                portraitChromeOpacityPercent, 100, "%", new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                        int percent = Math.max(0, Math.min(100, progress));
                        if (percent == portraitChromeOpacityPercent) {
                            return;
                        }
                        portraitChromeOpacityPercent = percent;
                        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                                .putInt(PREF_PORTRAIT_CHROME_OPACITY, percent).apply();
                        applyPortraitChromeTheme();
                        updatePortraitPreview();
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });
        addSettingsColorSlider(portrait);
        settingsContent.addView(portrait);

        addSettingsSection("Chat");
        LinearLayout chat = settingsCard();
        addSettingsToggle(chat, "Readable chat colors",
                "Brighten dark usernames so they are easier to read.",
                chatReadableColors, new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        chatReadableColors = isChecked;
                        saveChatSettings();
                        renderAllChatRows();
                    }
                });
        addSettingsToggle(chat, "Animated emotes",
                "Allow animated third-party emotes.",
                chatAnimatedEmotes, new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        chatAnimatedEmotes = isChecked;
                        saveChatSettings();
                        renderAllChatRows();
                    }
                });
        addSettingsToggle(chat, "Animated GIFs",
                "Allow animated GIF emotes.",
                chatAnimatedGifs, new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        chatAnimatedGifs = isChecked;
                        saveChatSettings();
                        renderAllChatRows();
                    }
                });
        addSettingsToggle(chat, "Show GIFs in chat",
                "Render GIF emotes and images in chat messages.",
                chatShowGifsInChat, new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        chatShowGifsInChat = isChecked;
                        saveChatSettings();
                        renderAllChatRows();
                    }
                });
        addSettingsSlider(chat, "Emote & GIF size",
                "Changes the size of emotes and GIFs in chat.",
                chatMediaSizePercent, 50, 200, "%", new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                        int percent = Math.max(50, Math.min(200, progress));
                        if (percent == chatMediaSizePercent) {
                            return;
                        }
                        chatMediaSizePercent = percent;
                        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                                .putInt(PREF_CHAT_MEDIA_SIZE, percent).apply();
                        renderAllChatRows();
                        scheduleInputBlurUpdate();
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });
        settingsContent.addView(chat);

        addSettingsSection("Integrations");
        LinearLayout integrations = settingsCard();
        addSettingsToggle(integrations, "7TV emotes & badges", "Load global and channel 7TV assets.",
                enable7tv, new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        setSevenTvEnabled(isChecked);
                    }
                });
        addSettingsToggle(integrations, "BetterTTV emotes & badges", "Load BetterTTV channel and global assets.",
                enableBttv, new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        setBttvEnabled(isChecked);
                    }
                });
        addSettingsToggle(integrations, "FrankerFaceZ emotes & badges", "Load FrankerFaceZ channel and global assets.",
                enableFfz, new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        setFfzEnabled(isChecked);
                    }
                });
        settingsContent.addView(integrations);

        TextView note = new TextView(this);
        note.setText("Settings are saved automatically.");
        note.setTextColor(0xFF777788);
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = UiKit.dpi(this, 18);
        nlp.leftMargin = UiKit.dpi(this, 4);
        settingsContent.addView(note, nlp);
    }

    private void applyJsShowFpsAndBlur() {
        if (webView == null || landingMode) {
            return;
        }
        String js = "(function(){try{"
                + "if(window.__ptpSetShowFpsCounter){window.__ptpSetShowFpsCounter(false);}"
                + "if(window.__ptpSetBlurBackground){window.__ptpSetBlurBackground("
                + (nativeBlurBackground ? "true" : "false") + ");}"
                + "}catch(e){}})();";
        try {
            webView.evaluateJavascript(js, null);
        } catch (Exception ignored) {
        }
        applyStreamBlurSettingsJs();
    }

    static void migrateBlurDefaults(SharedPreferences prefs) {
        if (prefs == null) {
            return;
        }
        if (!prefs.getBoolean("blur_defaults_v2522", false)) {
            prefs.edit()
                    .putInt("perf_test_blur_radius", 20)
                    .putInt("perf_test_capture_fps", 60)
                    .putInt("perf_test_zoom", 200)
                    .putInt("stream_blur_radius", 20)
                    .putInt("stream_blur_fps", 60)
                    .putInt("stream_blur_zoom", 200)
                    .putBoolean(PREF_BLUR_BACKGROUND, true)
                    .remove("perf_test_engine")
                    .remove("stream_blur_engine")
                    .putBoolean("blur_defaults_v2522", true)
                    .apply();
        }
        if (!prefs.getBoolean("blur_default_20_v2528", false)) {
            prefs.edit()
                    .putInt("perf_test_blur_radius", 20)
                    .putInt("stream_blur_radius", 20)
                    .putBoolean("blur_default_20_v2528", true)
                    .apply();
        }
    }

    private void applyStreamBlurSettingsJs() {
        if (webView == null || landingMode) {
            return;
        }
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        int radius = Math.max(0, Math.min(36, prefs.getInt("stream_blur_radius", 20)));
        int fps = Math.max(2, Math.min(60, prefs.getInt("stream_blur_fps", 60)));
        int zoom = Math.max(100, Math.min(200, prefs.getInt("stream_blur_zoom", 200)));
        String js = "(function(){try{if(window.__ptpSetStreamBlurSettings){window.__ptpSetStreamBlurSettings("
                + radius + "," + fps + "," + zoom + ");}}catch(e){}})();";
        try {
            webView.evaluateJavascript(js, null);
        } catch (Exception ignored) {
        }
    }

    // ---------------- WebView ----------------
    private void setupWebView() {
        if ((getApplicationInfo().flags & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
            android.webkit.WebView.setWebContentsDebuggingEnabled(true);
        }
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setAllowFileAccessFromFileURLs(false);
        s.setAllowUniversalAccessFromFileURLs(false);
        s.setSaveFormData(false);
        s.setSafeBrowsingEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        s.setTextZoom(100);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        defaultUserAgent = s.getUserAgentString();
        desktopUserAgent = buildDesktopUserAgent(defaultUserAgent);
        loginUserAgent = buildLoginUserAgent(defaultUserAgent);
        s.setUserAgentString(desktopUserAgent);
        webView.addJavascriptInterface(new PanelBridge(), "PtpAndroid");

        CookieManager cookies = CookieManager.getInstance();
        cookies.setAcceptCookie(true);
        cookies.setAcceptThirdPartyCookies(webView, true);

        webView.setBackgroundColor(Color.BLACK);
        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        webView.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false);
        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        webView.setVerticalScrollBarEnabled(false);
        webView.setHorizontalScrollBarEnabled(false);
        webView.setScrollContainer(false);
        webView.setNestedScrollingEnabled(false);
        webView.setLongClickable(false);
        webView.setHapticFeedbackEnabled(false);
        webView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                return true;
            }
        });
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl() != null ? request.getUrl().toString() : "";
                if (loginMode) {
                    return !url.startsWith("https://");
                }
                // Stay inside the embedded player; block navigation away from it.
                return !(url.startsWith("https://player.twitch.tv/") || url.startsWith("https://www.twitch.tv/embed/"));
            }

            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                if (loginMode) {
                    return;
                }
                if (url != null && url.contains("player.twitch.tv")) {
                    errorOverlay.setVisibility(View.GONE);
                }
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                if (loginMode) {
                    handleLoginPageFinished(url);
                    return;
                }
                if (url != null && url.contains("player.twitch.tv")) {
                    if (!cleanupJs.isEmpty()) {
                        view.evaluateJavascript(cleanupJs, null);
                    }
                    applyStreamBlurSettingsJs();
                    lastSentVideoTitle = null;
                    lastSentPanelWidthCss = null;
                    injectAccentColorJs();
                    updateStreamUptimeLabel();
                    updateVideoTitleJs();
                    updateMaximizedMode();
                    updatePlayerPanelWidth();
                    setBackgroundPlayGuard(backgroundPlayEnabled && appInBackground
                            && !landingMode && !loginMode && !pipMode);
                    mainHandler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            updateMaximizedMode();
                            updatePlayerPanelWidth();
                        }
                    }, 500L);
                }
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (loginMode || request == null || !request.isForMainFrame()) {
                    return;
                }
                String detail = "Check your internet connection and try again.";
                if (error != null && error.getDescription() != null) {
                    detail = detail + "\n" + error.getDescription();
                }
                showError(detail);
            }
        });
    }

    private static int detectChromeMajor(String defaultUa) {
        int major = MIN_DESKTOP_CHROME_MAJOR;
        if (defaultUa != null) {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("Chrome/(\\d+)").matcher(defaultUa);
            if (m.find()) {
                try {
                    major = Math.max(major, Integer.parseInt(m.group(1)));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return major;
    }

    private static String buildDesktopUserAgent(String defaultUa) {
        int major = detectChromeMajor(defaultUa);
        return "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/" + major + ".0.0.0 Safari/537.36";
    }

    // Twitch's login flow rejects a desktop UA on Android when the browser's User-Agent Client
    // Hints report platform Android (mismatch => "Your browser is not currently supported").
    // Use a current Chrome-on-Android UA (no "wv" / "Version/4.0" WebView markers) for the login
    // page so UA and client hints are consistent; the player keeps the desktop UA.
    private static String buildLoginUserAgent(String defaultUa) {
        int major = detectChromeMajor(defaultUa);
        String release = Build.VERSION.RELEASE == null ? "14" : Build.VERSION.RELEASE.replaceAll("[^0-9.]", "");
        if (release.isEmpty()) {
            release = "14";
        }
        String model = Build.MODEL == null ? "" : Build.MODEL.replaceAll("[^A-Za-z0-9 ._-]", " ").replaceAll("\\s+", " ").trim();
        if (model.isEmpty()) {
            model = "Pixel 8";
        }
        return "Mozilla/5.0 (Linux; Android " + release + "; " + model + ") AppleWebKit/537.36 (KHTML, like Gecko) Chrome/" + major + ".0.0.0 Mobile Safari/537.36";
    }

    private String buildPlayerUrl(String channel) {
        if (activeVodId != null && !activeVodId.isEmpty()) {
            return PLAYER_VIDEO_PREFIX + activeVodId + PLAYER_URL_SUFFIX + "&autoplay=true";
        }
        return PLAYER_URL_PREFIX + channel + PLAYER_URL_SUFFIX;
    }

    private void loadPlayerUrl() {
        if (landingMode) {
            return;
        }
        if (shouldBlockVideoNow()) {
            videoNetworkBlocked = true;
            updateVideoBlockedOverlayContent();
            updateVideoBlockedOverlayVisibility();
            try {
                webView.stopLoading();
                webView.loadUrl("about:blank");
            } catch (Exception ignored) {
            }
            return;
        }
        videoNetworkBlocked = false;
        updateVideoBlockedOverlayVisibility();
        errorOverlay.setVisibility(View.GONE);
        webView.getSettings().setUserAgentString(desktopUserAgent);
        webView.loadUrl(buildPlayerUrl(currentChannel));
    }

    private void showError(String detail) {
        errorDetail.setText(detail);
        errorOverlay.setVisibility(View.VISIBLE);
    }

    // ---------------- auth / channel / status ----------------
    private FollowsClient.Auth readAuth() {
        try {
            SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
            String oauthToken = prefs.getString(PREF_OAUTH_TOKEN, "");
            if (oauthToken != null && !oauthToken.isEmpty()) {
                FollowsClient.Auth auth = new FollowsClient.Auth();
                auth.token = oauthToken;
                auth.accountLogin = FollowsClient.sanitizeLogin(prefs.getString(PREF_OAUTH_LOGIN, ""));
                auth.displayName = prefs.getString(PREF_OAUTH_DISPLAY, "");
                auth.clientId = DeviceAuthClient.CLIENT_ID;
                auth.deviceId = readDeviceIdFromCookies();
                return auth;
            }
            CookieManager cm = CookieManager.getInstance();
            StringBuilder sb = new StringBuilder();
            String[] urls = new String[] {
                    "https://www.twitch.tv", "https://player.twitch.tv", "https://twitch.tv", "https://gql.twitch.tv"
            };
            for (String url : urls) {
                String c = cm.getCookie(url);
                if (c != null && !c.isEmpty()) {
                    sb.append(c).append("; ");
                }
            }
            return FollowsClient.parseCookies(sb.toString());
        } catch (Exception e) {
            return new FollowsClient.Auth();
        }
    }

    private String readDeviceIdFromCookies() {
        try {
            CookieManager cm = CookieManager.getInstance();
            String[] urls = new String[] { "https://www.twitch.tv", "https://player.twitch.tv" };
            for (String url : urls) {
                String cookie = cm.getCookie(url);
                if (cookie == null || cookie.isEmpty()) {
                    continue;
                }
                String[] parts = cookie.split(";");
                for (String part : parts) {
                    String item = part.trim();
                    int eq = item.indexOf('=');
                    if (eq <= 0) {
                        continue;
                    }
                    if (item.substring(0, eq).trim().equalsIgnoreCase("unique_id")) {
                        return FollowsClient.sanitizeDeviceId(item.substring(eq + 1).trim());
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return "0000000000000000";
    }

    private void refreshAuthAndContent() {
        FollowsClient.Auth auth = readAuth();
        boolean wasLoggedIn = loggedIn;
        boolean tokenChanged = lastAuthToken != null && !lastAuthToken.equals(auth.token);
        lastAuthToken = auth.token;
        loggedIn = auth.isLoggedIn();
        if ((loggedIn != wasLoggedIn || tokenChanged) && !landingMode) {
            chatClient.connect(currentChannel, auth);
        }
        updateFollowingFooter();
        updateCompactHint();
        if (!landingMode) {
            refreshStreamStatus();
        }
        if (loggedIn) {
            loadFollows(auth);
        } else {
            FollowsClient.FollowsResult r = new FollowsClient.FollowsResult();
            r.notLoggedIn = true;
            followsResult = r;
            followsLoading = false;
            if (followingOpen) {
                renderFollowing();
            }
            if (landingMode) {
                renderLandingPage();
            }
        }
    }

    private void refreshStreamStatus() {
        final String ch = currentChannel;
        final FollowsClient.Auth auth = readAuth();
        io.execute(new Runnable() {
            @Override
            public void run() {
                final FollowsClient.StreamStatus st = FollowsClient.fetchStreamStatus(auth, ch);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        if (!ch.equals(currentChannel)) {
                            return;
                        }
                        applyStreamStatus(st);
                    }
                });
            }
        });
    }

    private void applyStreamStatus(FollowsClient.StreamStatus st) {
        if (st == null) {
            return;
        }
        if (activeVodId != null && !activeVodId.isEmpty()) {
            // Keep VOD title/category visible while playing a previous stream.
            if (st.displayName != null && !st.displayName.isEmpty()) {
                activeDisplayName = st.displayName;
            }
            if (st.userId != null && !st.userId.isEmpty()) {
                streamBroadcasterId = st.userId;
            }
            updatePortraitStreamBar();
            return;
        }
        if (st.displayName != null && !st.displayName.isEmpty()) {
            activeDisplayName = st.displayName;
        }
        activeLive = st.live;
        activeCategory = st.category == null ? "" : st.category;
        String streamTitle = st.title == null ? "" : st.title.trim();
        if (st.live) {
            if (streamTitle.isEmpty()) {
                streamTitle = activeCategory;
            }
            activeTitle = streamTitle;
        } else {
            activeTitle = "";
        }
        activeViewers = st.live ? st.viewers : null;
        streamBroadcasterId = st.userId == null ? "" : st.userId;
        streamStartedAtMs = st.live ? parseStreamStartTime(st.startedAt) : 0L;
        updateHeaderCategoryLabels();
        updatePortraitStreamBar();
        updateStreamUptimeLabel();
        if (st.live) {
            if (st.viewers != null && st.viewers > 0) {
                setChatLiveBase(formatViewersGrouped(st.viewers));
            } else {
                setChatLiveBase("LIVE");
            }
            chatLive.setTextColor(accentColor);
        } else {
            setChatLiveBase("OFFLINE");
            chatLive.setTextColor(COLOR_MUTED);
        }
        applyLiveLabels();
    }

    private void updateHeaderCategoryLabels() {
        boolean show = !landscape && !loginMode && activeTitle != null && !activeTitle.isEmpty();
        int vis = show ? View.VISIBLE : View.GONE;
        if (chatCategory != null) {
            chatCategory.setText(activeTitle == null ? "" : activeTitle);
            chatCategory.setTextColor(Color.WHITE);
            // Match the watch-counter text size in portrait mode.
            chatCategory.setTextSize(TypedValue.COMPLEX_UNIT_SP, HEADER_LIVE_SIZE_SP);
            chatCategory.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            chatCategory.setVisibility(vis);
        }
        if (followingCategory != null) {
            followingCategory.setText(activeTitle == null ? "" : activeTitle);
            followingCategory.setTextColor(Color.WHITE);
            followingCategory.setTextSize(TypedValue.COMPLEX_UNIT_SP, HEADER_LIVE_SIZE_SP);
            followingCategory.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            followingCategory.setVisibility(vis);
        }
        updateVideoTitleJs();
    }

    private void updateVideoTitleJs() {
        if (webView == null || landingMode) {
            return;
        }
        String title = activeTitle == null ? "" : activeTitle;
        if (title.equals(lastSentVideoTitle)) {
            return;
        }
        lastSentVideoTitle = title;
        String js = "(function(){try{if(window.__ptpSetVideoTitle){window.__ptpSetVideoTitle("
                + JSONObject.quote(title) + ");}}catch(e){}})();";
        try {
            webView.evaluateJavascript(js, null);
        } catch (Exception ignored) {
        }
    }

    private boolean isLiveLabelBase(String base) {
        return base != null && !base.isEmpty()
                && !"OFFLINE".equalsIgnoreCase(base)
                && !"NOT LOGGED IN".equalsIgnoreCase(base);
    }

    private static String formatViewersGrouped(long viewers) {
        String raw = Long.toString(Math.max(0L, viewers));
        StringBuilder sb = new StringBuilder(raw.length() + 4);
        int len = raw.length();
        for (int i = 0; i < len; i++) {
            if (i > 0 && (len - i) % 3 == 0) {
                sb.append(' ');
            }
            sb.append(raw.charAt(i));
        }
        return sb.toString();
    }

    private String decorateChatLive(String base) {
        if (isLiveLabelBase(base) && activeDisplayName != null && !activeDisplayName.isEmpty()) {
            return base + " WATCHING " + activeDisplayName + " \u203A";
        }
        if (base != null && !base.isEmpty()) {
            return base + " \u203A";
        }
        return base;
    }

    private String decorateFollowingLive(String base) {
        return base;
    }

    private CharSequence buildLiveCountDisplay(String raw) {
        String text = raw == null ? "" : raw;
        // Same two-tone style in both orientations: leading count in the accent colour, rest white.
        SpannableStringBuilder sb = new SpannableStringBuilder(text);
        if (text.isEmpty()) {
            return sb;
        }
        sb.setSpan(new ForegroundColorSpan(Color.WHITE), 0, text.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        int i = 0;
        while (i < text.length() && (Character.isDigit(text.charAt(i)) || text.charAt(i) == ' ')) {
            i++;
        }
        int end = i;
        while (end > 0 && text.charAt(end - 1) == ' ') {
            end--;
        }
        if (end > 0 && Character.isDigit(text.charAt(0))) {
            sb.setSpan(new ForegroundColorSpan(accentColor), 0, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return sb;
    }

    private void setChatLiveBase(String text) {
        chatLiveBase = text;
        if (chatLive != null) {
            chatLive.setText(buildLiveCountDisplay(decorateChatLive(text)));
        }
    }

    private void setFollowingLiveBase(String text) {
        followingLiveBase = text;
        if (followingLive != null) {
            followingLive.setText(buildLiveCountDisplay(decorateFollowingLive(text)));
        }
    }

    private void applyLiveLabels() {
        if (chatLive != null) {
            chatLive.setText(buildLiveCountDisplay(decorateChatLive(chatLiveBase)));
        }
        if (followingLive != null) {
            followingLive.setText(buildLiveCountDisplay(decorateFollowingLive(followingLiveBase)));
        }
    }

    private void loadChannel(String channel, boolean fromUser) {
        String ch = UiKit.sanitizeChannel(channel);
        if (ch.isEmpty()) {
            Toast.makeText(this, "Enter a valid Twitch channel name.", Toast.LENGTH_SHORT).show();
            return;
        }
        // Panel widths are remembered across stream changes for this app session;
        // they only reset on app restart.
        boolean fromFollowingPortrait = fromUser && !landscape && followingOpen && !chatOpen;
        boolean fromFollowingLandscape = fromUser && landscape && followingOpen && !chatOpen;
        currentChannel = ch;
        swipeGestureConsuming = false;
        swipeControlsHidden = false;
        spectrumHintShownKey = "";
        hideSpectrumHint();
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(PREF_CHANNEL, ch).apply();
        recordRecentWatched(ch);
        activeDisplayName = ch;
        activeVodId = null;
        activeCategory = "";
        activeTitle = "";
        activeLive = false;
        activeViewers = null;
        streamStartedAtMs = 0L;
        streamBroadcasterId = "";
        updateHeaderCategoryLabels();
        setChatLiveBase("LIVE");
        applyLiveLabels();
        chatLive.setTextColor(accentColor);
        cancelPendingLoginFinish();
        cancelLoginPolling();
        preLoginAuthToken = null;
        loginMode = false;
        errorOverlay.setVisibility(View.GONE);
        loginBar.setVisibility(View.GONE);
        FollowsClient.Auth auth = readAuth();
        loggedIn = auth.isLoggedIn();
        lastAuthToken = auth.token;
        updateFollowingFooter();
        clearChat();
        chatClient.connect(ch, auth);
        if (backgroundPlayEnabled) {
            startPlaybackService();
        }
        updatePortraitStreamBar();
        loadPlayerUrl();
        refreshStreamStatus();
        loadChannelAssets(ch);
        updateVideoBlockedOverlayVisibility();
        loadTwitchFollowedLogins();
        if (followingOpen) {
            loadFollows(auth);
        }
        if (fromFollowingPortrait) {
            // Selecting another stream from portrait Following shows the swipe-up hint again.
            portraitFollowingSwipeHintShown = false;
        }
        updatePortraitSwipeHint();
        if (fromFollowingLandscape) {
            // Changing stream from landscape Following shows the rotate hint again.
            landscapeFollowingHintShown = false;
            landscapeHintContext = "";
            updateLandscapeSwipeHint(false);
        }
        maybeShowSpectrumHint();
    }

    private void showChannelDialog() {
        final EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("twitch channel name");
        input.setText(currentChannel);
        input.setSelectAllOnFocus(true);
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(0xFF7C7C88);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
        input.setImeOptions(EditorInfo.IME_ACTION_GO | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        input.setBackground(UiKit.roundBg(0xFF08080C, 12f, 0xFF2A2A35, 1f, this));
        int pad = UiKit.dpi(this, 20);
        FrameLayout wrap = new FrameLayout(this);
        wrap.setPadding(pad, UiKit.dpi(this, 8), pad, 0);
        wrap.addView(input, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dpi(this, 48)));

        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Watch channel")
                .setView(wrap)
                .setPositiveButton("Watch", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        String ch = UiKit.sanitizeChannel(input.getText().toString());
                        if (ch.isEmpty()) {
                            Toast.makeText(MainActivity.this, "Enter a valid Twitch channel name.", Toast.LENGTH_SHORT).show();
                        } else {
                            loadChannel(ch, true);
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .create();
        input.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_GO) {
                    String ch = UiKit.sanitizeChannel(input.getText().toString());
                    if (!ch.isEmpty()) {
                        dialog.dismiss();
                        loadChannel(ch, true);
                    }
                    return true;
                }
                return false;
            }
        });
        dialog.getWindow();
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface d) {
                input.requestFocus();
                if (dialog.getWindow() != null) {
                    dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
                }
            }
        });
        dialog.show();
    }

    // ---------------- followed channels ----------------
    private void loadChannelAssets(String channel) {
        final String ch = channel;
        final int seq = ++assetsSeq;
        final boolean want7tv = enable7tv;
        final boolean wantBttv = enableBttv;
        final boolean wantFfz = enableFfz;
        io.execute(new Runnable() {
            @Override
            public void run() {
                final ChannelAssets.Assets assets = ChannelAssets.fetch(ch, want7tv, wantBttv, wantFfz);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing() || isDestroyed() || seq != assetsSeq) {
                            return;
                        }
                        if (!ch.equalsIgnoreCase(currentChannel)) {
                            return;
                        }
                        badgeUrls.clear();
                        badgeUrls.putAll(assets.badges);
                        bttvBadgeUrls.clear();
                        bttvBadgeUrls.putAll(assets.bttvBadges);
                        ffzBadgeUrls.clear();
                        ffzBadgeUrls.putAll(assets.ffzBadges);
                        emoteUrls.clear();
                        emoteUrls.putAll(assets.emotes);
                        emoteCategories.clear();
                        emoteCategories.putAll(assets.emoteCategories);
                        rebuildEmotePickerCodes();
                        if (emotePickerOpen && emotePickerCodes.isEmpty()) {
                            hideEmotePicker();
                        }
                        renderAllChatRows();
                        updateEmoteSuggestions();
                    }
                });
            }
        });
    }

    private void loadFollows(FollowsClient.Auth auth) {
        if (auth == null || !auth.isLoggedIn()) {
            followsLoading = false;
            FollowsClient.FollowsResult r = new FollowsClient.FollowsResult();
            r.notLoggedIn = true;
            followsResult = r;
            renderFollowing();
            if (landingMode) {
                renderLandingPage();
            }
            return;
        }
        followsLoading = true;
        final int seq = ++followsSeq;
        if (followsResult == null || followsResult.channels.isEmpty()) {
            renderFollowing();
            if (landingMode) {
                renderLandingPage();
            }
        }
        io.execute(new Runnable() {
            @Override
            public void run() {
                final FollowsClient.FollowsResult r = FollowsClient.fetchFollowedChannels(auth);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing() || isDestroyed() || seq != followsSeq) {
                            return;
                        }
                        if (r.error != null && (r.channels == null || r.channels.isEmpty())
                                && followsAutoRetry < 1) {
                            followsAutoRetry++;
                            followsLoading = false;
                            mainHandler.postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    loadFollows(auth);
                                }
                            }, 900L);
                            return;
                        }
                        followsAutoRetry = 0;
                        followsLoading = false;
                        followsResult = r;
                        if (r.notLoggedIn) {
                            loggedIn = false;
                        } else if (r.channels != null) {
                            for (int i = 0; i < r.channels.size(); i++) {
                                String login = r.channels.get(i).login;
                                if (login != null && !login.isEmpty()) {
                                    twitchFollowedLogins.add(login.toLowerCase(Locale.US));
                                }
                            }
                            updatePortraitStreamBar();
                        }
                        renderFollowing();
                        if (landingMode) {
                            renderLandingPage();
                        }
                    }
                });
            }
        });
    }

    private void renderFollowing() {
        followingAccentDirty = false;
        updateFollowingFooter();
        boolean hasChannels = followsResult != null && followsResult.channels != null && !followsResult.channels.isEmpty();
        if (followsLoading && !hasChannels) {
            showFollowingState("Loading followed channels...", null, false);
            return;
        }
        if (followsResult == null || followsResult.notLoggedIn) {
            showFollowingState("Log in with Twitch to see the channels you follow.", "Log in with Twitch", true);
            return;
        }
        if (followsResult.error != null && !hasChannels) {
            showFollowingState("Couldn't load followed channels.\n" + followsResult.error, "Try again", true);
            return;
        }
        int liveCount = 0;
        for (int i = 0; i < followsResult.channels.size(); i++) {
            if (followsResult.channels.get(i).live) {
                liveCount++;
            }
        }
        if (liveCount == 0) {
            showFollowingState("No followed channels are live right now.", null, false);
            return;
        }
        followingState.setVisibility(View.GONE);
        followingScroll.setVisibility(View.VISIBLE);
        setFollowingLiveBase(liveCount + " LIVE CHANNELS");
        followingLive.setTextColor(accentColor);
        followingList.removeAllViews();
        View activeRow = null;
        for (int i = 0; i < followsResult.channels.size(); i++) {
            FollowsClient.Channel ch = followsResult.channels.get(i);
            if (!ch.live) {
                continue;
            }
            boolean active = ch.login.equalsIgnoreCase(currentChannel);
            View row = buildFollowingRow(ch, active);
            followingList.addView(row);
            if (active) {
                activeRow = row;
            }
        }
        scheduleInputBlurUpdate();
        final View scrollTarget = activeRow;
        if (scrollTarget != null) {
            followingScroll.post(new Runnable() {
                @Override
                public void run() {
                    if (scrollTarget.getParent() != null) {
                        followingScroll.smoothScrollTo(0, Math.max(0, scrollTarget.getTop() - UiKit.dpi(MainActivity.this, 10)));
                    }
                }
            });
        } else {
            followingScroll.post(new Runnable() {
                @Override
                public void run() {
                    followingScroll.scrollTo(0, 0);
                }
            });
        }
    }

    private void updateFollowingFooter() {
        // The legacy Watch channel button is replaced by the Following bottom input bar.
        if (followingFooter != null) {
            followingFooter.setVisibility(View.GONE);
        }
        if (followingFooterDivider != null) {
            followingFooterDivider.setVisibility(View.GONE);
        }
    }

    private void showFollowingState(String text, String buttonText, boolean showButton) {
        followingScroll.setVisibility(View.GONE);
        followingState.setVisibility(View.VISIBLE);
        followingStateText.setText(text);
        if (showButton && buttonText != null) {
            followingLoginButton.setVisibility(View.VISIBLE);
            followingLoginButton.setText(buttonText);
            setFollowingLiveBase(followsResult != null && followsResult.notLoggedIn ? "NOT LOGGED IN" : "LIVE CHANNELS");
            followingLive.setTextColor(followsResult != null && followsResult.notLoggedIn ? COLOR_MUTED : accentColor);
        } else {
            followingLoginButton.setVisibility(View.GONE);
            setFollowingLiveBase("LIVE CHANNELS");
            followingLive.setTextColor(accentColor);
        }
    }

    private View buildFollowingRow(final FollowsClient.Channel ch, boolean active) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        boolean portraitBigger = !landscape;
        row.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        row.setPadding(UiKit.dpi(this, 8), UiKit.dpi(this, portraitBigger ? 2 : 2),
                UiKit.dpi(this, 8), UiKit.dpi(this, portraitBigger ? 2 : 2));
        row.setMinimumHeight(UiKit.dpi(this, portraitBigger ? 28 : 26));
        row.setClickable(true);
        row.setFocusable(true);
        if (active) {
            // Current-stream highlight: accent-tinted fill + accent line, both scaled by the
            // opacity slider (fully gone at 0%).
            GradientDrawable bg = UiKit.roundBg(accentHighlightColor(), 6f, accentHighlightBorderColor(), 1f, this);
            row.setBackground(bg);
        } else {
            TypedValue out = new TypedValue();
            getTheme().resolveAttribute(android.R.attr.selectableItemBackground, out, true);
            row.setBackgroundResource(out.resourceId);
        }

        View bar = new View(this);
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(UiKit.dpi(this, 3), UiKit.dpi(this, 14));
        bar.setLayoutParams(barLp);
        bar.setBackground(UiKit.roundBg(accentActiveBarColor(), 2f, 0, 0, this));
        bar.setVisibility(active ? View.VISIBLE : View.INVISIBLE);
        row.addView(bar);

        LinearLayout nameBlock = new LinearLayout(this);
        nameBlock.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams blockLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        blockLp.leftMargin = UiKit.dpi(this, 6);
        nameBlock.setLayoutParams(blockLp);

        LinearLayout nameLine = new LinearLayout(this);
        nameLine.setOrientation(LinearLayout.HORIZONTAL);
        nameLine.setGravity(Gravity.CENTER_VERTICAL);
        nameLine.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView name = new TextView(this);
        name.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        int fallbackPanelW = landscape && lastRootWidth > 0
                ? defaultLandscapePanelWidth(lastRootWidth, lastRootHeight, followingOpen && !chatOpen)
                : UiKit.dpi(this, 360);
        int panelW = panelWidthPx > 0 ? panelWidthPx : fallbackPanelW;
        name.setMaxWidth(Math.max(UiKit.dpi(this, 48), panelW - UiKit.dpi(this, portraitBigger ? 98 : 94)));
        name.setText(ch.displayName);
        name.setTextColor(active ? Color.WHITE : 0xFFE8E8EE);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, portraitBigger ? 14.7f : 14f);
        name.setSingleLine(true);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        name.setTypeface(Typeface.create("sans-serif", active ? Typeface.BOLD : Typeface.NORMAL));
        nameLine.addView(name);

        View dot = new View(this);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(UiKit.dpi(this, 5), UiKit.dpi(this, 5));
        dotLp.leftMargin = UiKit.dpi(this, 4);
        dot.setLayoutParams(dotLp);
        dot.setBackground(UiKit.roundBg(accentColor, 3f, 0, 0, this));
        nameLine.addView(dot);
        nameBlock.addView(nameLine);

        String game = ch.gameName == null ? "" : ch.gameName.trim();
        if (!game.isEmpty()) {
            TextView category = new TextView(this);
            category.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            category.setText(game);
            category.setTextColor(COLOR_MUTED);
            category.setTextSize(TypedValue.COMPLEX_UNIT_SP, portraitBigger ? 10.4f : 9.8f);
            category.setSingleLine(true);
            category.setEllipsize(android.text.TextUtils.TruncateAt.END);
            nameBlock.addView(category);
        }
        row.addView(nameBlock);

        TextView viewers = new TextView(this);
        LinearLayout.LayoutParams viewersLp = new LinearLayout.LayoutParams(
                UiKit.dpi(this, portraitBigger ? 46 : 42), ViewGroup.LayoutParams.WRAP_CONTENT);
        viewersLp.leftMargin = UiKit.dpi(this, 6);
        viewers.setLayoutParams(viewersLp);
        viewers.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        viewers.setText(UiKit.formatViewers(ch.viewers));
        viewers.setTextColor(COLOR_MUTED);
        viewers.setTextSize(TypedValue.COMPLEX_UNIT_SP, portraitBigger ? 12.7f : 12f);
        viewers.setTypeface(Typeface.create("sans-serif", active ? Typeface.BOLD : Typeface.NORMAL));
        row.addView(viewers);

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadChannel(ch.login, true);
            }
        });
        return row;
    }

    // ---------------- chat ----------------
    private void clearChat() {
        chatMessages.clear();
        pendingChatRows.clear();
        chatList.removeAllViews();
        chatPlaceholder.setText("Connecting to chat...");
        chatList.addView(chatPlaceholder);
        chatAutoScroll = true;
        chatPausedByUser = false;
        updateChatPausedButton();
    }

    private void updateCompactHint() {
        if (chatClient != null && chatClient.isAuthenticated()) {
            compactInput.setHint("Say hi to the streamer");
        } else {
            compactInput.setHint("Log in to send messages");
        }
    }

    private void saveChatSettings() {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                .putBoolean(PREF_CHAT_READABLE_COLORS, chatReadableColors)
                .putBoolean(PREF_CHAT_ANIMATED_EMOTES, chatAnimatedEmotes)
                .putBoolean(PREF_CHAT_ANIMATED_GIFS, chatAnimatedGifs)
                .putBoolean(PREF_CHAT_SHOW_GIFS, chatShowGifsInChat)
                .apply();
    }

    private void showChatSettingsDialog() {
        if (loginMode) {
            return;
        }
        FollowsClient.Auth auth = readAuth();
        String identity = auth.displayName == null ? "" : auth.displayName.trim();
        if (identity.isEmpty() && auth.accountLogin != null) {
            identity = auth.accountLogin.trim();
        }
        if (identity.isEmpty()) {
            identity = "Not logged in";
        }
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(UiKit.roundBg(0xFF0F0F12, 14f, 0xFF2A2A35, 1f, this));
        int pad = UiKit.dpi(this, 18);
        root.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText("Chat Settings");
        title.setTextColor(COLOR_TEXT);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        root.addView(title);

        addChatSettingsSection(root, "Identity");
        LinearLayout identityCard = chatSettingsCard();
        final LinearLayout identityRow = addChatSettingsValueRow(identityCard, "Chat Identity", identity, 0xFF6FD38B, true);
        identityRow.setClickable(true);
        identityRow.setFocusable(true);
        TypedValue identityRipple = new TypedValue();
        getTheme().resolveAttribute(android.R.attr.selectableItemBackground, identityRipple, true);
        identityRow.setBackgroundResource(identityRipple.resourceId);
        root.addView(identityCard);

        addChatSettingsSection(root, "Channel");
        LinearLayout channelCard = chatSettingsCard();
        final LinearLayout channelHomeRow = addChatSettingsValueRow(
                channelCard, "Streamer home page", currentChannel, accentColor, true);
        final LinearLayout channelVideosRow = addChatSettingsValueRow(
                channelCard, "Videos & previous streams", "Open", accentColor, true);
        root.addView(channelCard);
        TypedValue channelRipple = new TypedValue();
        getTheme().resolveAttribute(android.R.attr.selectableItemBackground, channelRipple, true);
        channelHomeRow.setClickable(true);
        channelHomeRow.setFocusable(true);
        channelHomeRow.setBackgroundResource(channelRipple.resourceId);
        channelVideosRow.setClickable(true);
        channelVideosRow.setFocusable(true);
        channelVideosRow.setBackgroundResource(channelRipple.resourceId);

        // The remaining settings under the three-dot menu are disabled; only Chat Identity is active.
        addChatSettingsSection(root, "Active Rewards");
        LinearLayout rewardsCard = chatSettingsCard();
        addChatSettingsValueRow(rewardsCard, "Drops & More", "", COLOR_MUTED, true);
        rewardsCard.setAlpha(0.4f);
        root.addView(rewardsCard);

        addChatSettingsSection(root, "My Preferences");
        LinearLayout prefsCard = chatSettingsCard();
        addChatSettingsValueRow(prefsCard, "Hide Offensive Language", "Off", COLOR_MUTED, true);
        addChatSettingsToggleRow(prefsCard, "Readable Colors", chatReadableColors, null);
        addChatSettingsToggleRow(prefsCard, "Animated Emotes", chatAnimatedEmotes, null);
        addChatSettingsToggleRow(prefsCard, "Animated GIFs", chatAnimatedGifs, null);
        addChatSettingsToggleRow(prefsCard, "Show GIFs in Chat", chatShowGifsInChat, null);
        prefsCard.setAlpha(0.4f);
        root.addView(prefsCard);

        final AlertDialog dialog = showChatDialog(root);
        identityRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                showChatIdentityDialog();
            }
        });
        channelHomeRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                openChannelHomePage(currentChannel);
            }
        });
        channelVideosRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                showStreamerChannelDialog(currentChannel);
            }
        });
    }

    private LinearLayout chatDialogRoot() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(UiKit.roundBg(0xFF0F0F12, 14f, 0xFF2A2A35, 1f, this));
        int pad = UiKit.dpi(this, 18);
        root.setPadding(pad, pad, pad, pad);
        return root;
    }

    private AlertDialog showChatDialog(LinearLayout root) {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(root, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        AlertDialog dialog = new AlertDialog.Builder(this).setView(scroll).create();
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        return dialog;
    }

    private static final class ProfileHeaderViews {
        ImageView avatar;
        TextView initial;
        TextView title;
        TextView handle;
        TextView status;
    }

    private ProfileHeaderViews addProfileHeader(LinearLayout root, String initialTitle, String handleText) {
        ProfileHeaderViews views = new ProfileHeaderViews();
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        int size = UiKit.dpi(this, 64);
        FrameLayout avatarWrap = new FrameLayout(this);
        avatarWrap.setBackground(UiKit.roundBg(0xFF2D2347, 32f, 0, 0, this));
        avatarWrap.setClipToOutline(true);
        views.initial = new TextView(this);
        String display = initialTitle == null ? "" : initialTitle.trim();
        views.initial.setText(display.isEmpty() ? "?" : display.substring(0, 1).toUpperCase(Locale.US));
        views.initial.setTextColor(accentColorSoft);
        views.initial.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26f);
        views.initial.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        views.initial.setGravity(Gravity.CENTER);
        avatarWrap.addView(views.initial, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        views.avatar = new ImageView(this);
        views.avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
        avatarWrap.addView(views.avatar, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        header.addView(avatarWrap, new LinearLayout.LayoutParams(size, size));

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.leftMargin = UiKit.dpi(this, 14);
        texts.setLayoutParams(tlp);
        views.title = new TextView(this);
        views.title.setText(display.isEmpty() ? "Twitch user" : display);
        views.title.setTextColor(COLOR_TEXT);
        views.title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f);
        views.title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        views.title.setSingleLine(true);
        views.title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        texts.addView(views.title);
        views.handle = new TextView(this);
        views.handle.setText(handleText == null ? "" : handleText);
        views.handle.setTextColor(accentColor);
        views.handle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        views.handle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        views.handle.setSingleLine(true);
        views.handle.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = UiKit.dpi(this, 1);
        texts.addView(views.handle, hlp);
        views.status = new TextView(this);
        views.status.setText("Loading Twitch information...");
        views.status.setTextColor(COLOR_MUTED);
        views.status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        views.status.setSingleLine(true);
        views.status.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = UiKit.dpi(this, 2);
        texts.addView(views.status, slp);
        header.addView(texts);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.bottomMargin = UiKit.dpi(this, 8);
        root.addView(header, rowLp);
        return views;
    }

    private TextView makeDialogPillButton(String text, boolean primary) {
        TextView btn = new TextView(this);
        btn.setText(text);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        btn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        btn.setGravity(Gravity.CENTER);
        btn.setSingleLine(true);
        btn.setPadding(UiKit.dpi(this, 14), UiKit.dpi(this, 8), UiKit.dpi(this, 14), UiKit.dpi(this, 8));
        btn.setBackground(primary
                ? UiKit.roundBg(accentColor, 18f, 0, 0, this)
                : UiKit.roundBg(0xFF22222A, 18f, accentColor, 1f, this));
        btn.setClickable(true);
        btn.setFocusable(true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.rightMargin = UiKit.dpi(this, 8);
        btn.setLayoutParams(lp);
        return btn;
    }

    private String buildUserStatusText(FollowsClient.UserInfo info) {
        if (info == null) {
            return "";
        }
        if (!info.live) {
            return "Offline";
        }
        String game = info.gameName == null ? "" : info.gameName.trim();
        String viewers = UiKit.formatViewers(info.viewers) + " viewers";
        return game.isEmpty() ? "LIVE \u00B7 " + viewers : "LIVE \u00B7 " + game + " \u00B7 " + viewers;
    }

    private void populateUserInfoContainer(LinearLayout container, final ProfileHeaderViews header,
                                           final FollowsClient.UserInfo info) {
        if (container == null) {
            return;
        }
        container.removeAllViews();
        if (info == null) {
            TextView fail = new TextView(this);
            fail.setText("Could not load Twitch profile.");
            fail.setTextColor(COLOR_MUTED);
            fail.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            container.addView(fail);
            return;
        }
        if (header != null) {
            if (info.displayName != null && !info.displayName.trim().isEmpty()) {
                header.title.setText(info.displayName);
                header.initial.setText(info.displayName.substring(0, 1).toUpperCase(Locale.US));
            }
            header.handle.setText("@" + (info.login == null || info.login.isEmpty() ? "" : info.login));
            header.status.setText(buildUserStatusText(info));
            if (info.profileImageUrl != null && !info.profileImageUrl.isEmpty()) {
                bindRemoteImage(header.avatar, info.profileImageUrl, UiKit.dpi(this, 64));
            }
        }
        LinearLayout card = chatSettingsCard();
        if (info.followers >= 0L) {
            addChatSettingsValueRow(card, "Followers", UiKit.formatViewers(info.followers), COLOR_TEXT, false);
        }
        if (info.follows >= 0L) {
            addChatSettingsValueRow(card, "Following", UiKit.formatViewers(info.follows), COLOR_TEXT, false);
        }
        String joined = formatTwitchDate(info.createdAt);
        if (!joined.isEmpty()) {
            addChatSettingsValueRow(card, "Joined Twitch", joined, COLOR_TEXT, false);
        }
        if (card.getChildCount() > 0) {
            container.addView(card);
        }
        String desc = info.description == null ? "" : info.description.trim();
        if (!desc.isEmpty()) {
            TextView bio = new TextView(this);
            bio.setText(desc);
            bio.setTextColor(0xFFCED2DB);
            bio.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            bio.setLineSpacing(0f, 1.12f);
            bio.setMaxLines(6);
            bio.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.topMargin = UiKit.dpi(this, 8);
            container.addView(bio, blp);
        }
    }

    private void showUserInfoDialog(final String rawLogin) {
        final String login = FollowsClient.sanitizeLogin(rawLogin);
        if (login.isEmpty() || loginMode || isFinishing()) {
            return;
        }
        final FollowsClient.Auth auth = readAuth();
        LinearLayout root = chatDialogRoot();
        TextView title = new TextView(this);
        title.setText("Twitch User");
        title.setTextColor(COLOR_TEXT);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        root.addView(title);
        final ProfileHeaderViews header = addProfileHeader(root, login, "@" + login);
        header.status.setText("Loading...");

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        final TextView liveBtn = makeDialogPillButton("Watch live", true);
        liveBtn.setVisibility(View.GONE);
        TextView pageBtn = makeDialogPillButton("Channel page", false);
        TextView videosBtn = makeDialogPillButton("Videos", false);
        actions.addView(liveBtn);
        actions.addView(pageBtn);
        actions.addView(videosBtn);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.topMargin = UiKit.dpi(this, 4);
        alp.bottomMargin = UiKit.dpi(this, 2);
        root.addView(actions, alp);

        addChatSettingsSection(root, "Information");
        final LinearLayout infoContainer = new LinearLayout(this);
        infoContainer.setOrientation(LinearLayout.VERTICAL);
        TextView loading = new TextView(this);
        loading.setText("Loading Twitch information...");
        loading.setTextColor(COLOR_MUTED);
        loading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        infoContainer.addView(loading);
        root.addView(infoContainer);

        final AlertDialog dialog = showChatDialog(root);
        pageBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                openChannelHomePage(login);
            }
        });
        videosBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                showStreamerChannelDialog(login);
            }
        });
        liveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                watchChannelLive(login);
            }
        });
        io.execute(new Runnable() {
            @Override
            public void run() {
                final FollowsClient.UserInfo info = FollowsClient.fetchUserInfo(auth, login);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        populateUserInfoContainer(infoContainer, header, info);
                        if (info != null && info.live) {
                            liveBtn.setVisibility(View.VISIBLE);
                        }
                    }
                });
            }
        });
    }

    private void showStreamerChannelDialog(final String rawLogin) {
        final String login = FollowsClient.sanitizeLogin(rawLogin);
        if (login.isEmpty() || loginMode || isFinishing()) {
            return;
        }
        final FollowsClient.Auth auth = readAuth();
        final boolean isCurrent = login.equalsIgnoreCase(currentChannel);
        LinearLayout root = chatDialogRoot();
        TextView title = new TextView(this);
        title.setText("Streamer & videos");
        title.setTextColor(COLOR_TEXT);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        root.addView(title);
        String initial = isCurrent && activeDisplayName != null && !activeDisplayName.isEmpty()
                ? activeDisplayName : login;
        final ProfileHeaderViews header = addProfileHeader(root, initial, "@" + login);
        header.status.setText(isCurrent && activeVodId != null && !activeVodId.isEmpty()
                ? "Playing VOD" : (isCurrent && activeLive ? "Live now" : "Loading..."));

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        final TextView liveBtn = makeDialogPillButton("Watch live", true);
        if (isCurrent && (activeVodId == null || activeVodId.isEmpty())) {
            liveBtn.setVisibility(View.GONE);
        }
        TextView pageBtn = makeDialogPillButton("Channel page", false);
        actions.addView(liveBtn);
        actions.addView(pageBtn);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.topMargin = UiKit.dpi(this, 4);
        alp.bottomMargin = UiKit.dpi(this, 2);
        root.addView(actions, alp);

        addChatSettingsSection(root, "Videos & previous streams");
        final LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        final TextView loading = new TextView(this);
        loading.setText("Loading videos...");
        loading.setTextColor(COLOR_MUTED);
        loading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        list.addView(loading);
        root.addView(list);

        final AlertDialog dialog = showChatDialog(root);
        pageBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                openChannelHomePage(login);
            }
        });
        liveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                watchChannelLive(login);
            }
        });
        io.execute(new Runnable() {
            @Override
            public void run() {
                final FollowsClient.UserInfo info = FollowsClient.fetchUserInfo(auth, login);
                final List<FollowsClient.Vod> videos = FollowsClient.fetchChannelVideos(auth, login, 12);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        if (info != null) {
                            if (info.displayName != null && !info.displayName.trim().isEmpty()) {
                                header.title.setText(info.displayName);
                                header.initial.setText(info.displayName.substring(0, 1).toUpperCase(Locale.US));
                            }
                            header.handle.setText("@" + info.login);
                            header.status.setText(buildUserStatusText(info));
                            if (info.profileImageUrl != null && !info.profileImageUrl.isEmpty()) {
                                bindRemoteImage(header.avatar, info.profileImageUrl, UiKit.dpi(MainActivity.this, 64));
                            }
                            if (info.live) {
                                liveBtn.setVisibility(View.VISIBLE);
                            }
                        } else if (isCurrent) {
                            header.status.setText(activeVodId != null && !activeVodId.isEmpty()
                                    ? "Playing VOD" : (activeLive ? "Live now" : "Offline"));
                        } else {
                            header.status.setText("Could not load Twitch profile.");
                        }
                        list.removeAllViews();
                        if (videos == null || videos.isEmpty()) {
                            TextView empty = new TextView(MainActivity.this);
                            empty.setText("No VODs or previous streams available.");
                            empty.setTextColor(COLOR_MUTED);
                            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                            empty.setPadding(0, UiKit.dpi(MainActivity.this, 4), 0, UiKit.dpi(MainActivity.this, 4));
                            list.addView(empty);
                        } else {
                            for (int i = 0; i < videos.size(); i++) {
                                list.addView(buildVodDialogRow(videos.get(i), dialog));
                            }
                        }
                    }
                });
            }
        });
    }

    private View buildVodDialogRow(final FollowsClient.Vod vod, final AlertDialog dialog) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int pad = UiKit.dpi(this, 8);
        row.setPadding(pad, pad, pad, pad);
        TypedValue out = new TypedValue();
        getTheme().resolveAttribute(android.R.attr.selectableItemBackground, out, true);
        row.setBackgroundResource(out.resourceId);
        row.setClickable(true);
        row.setFocusable(true);
        int thumbW = UiKit.dpi(this, 124);
        int thumbH = UiKit.dpi(this, 70);
        FrameLayout thumbWrap = new FrameLayout(this);
        thumbWrap.setBackground(UiKit.roundBg(0xFF16161B, 8f, 0, 0, this));
        thumbWrap.setClipToOutline(true);
        ImageView thumb = new ImageView(this);
        thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
        thumbWrap.addView(thumb, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (vod.thumbnailUrl != null && !vod.thumbnailUrl.isEmpty()) {
            bindRemoteImage(thumb, vod.thumbnailUrl, thumbH);
        }
        row.addView(thumbWrap, new LinearLayout.LayoutParams(thumbW, thumbH));

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        ilp.leftMargin = UiKit.dpi(this, 10);
        info.setLayoutParams(ilp);
        TextView title = new TextView(this);
        title.setText(vod.title == null || vod.title.trim().isEmpty() ? "Previous stream" : vod.title.trim());
        title.setTextColor(LANDING_TEXT);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        title.setMaxLines(2);
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        title.setLineSpacing(0f, 1.08f);
        info.addView(title);
        StringBuilder metaText = new StringBuilder();
        String game = vod.gameName == null ? "" : vod.gameName.trim();
        if (!game.isEmpty()) {
            metaText.append(game);
        }
        String date = formatTwitchDate(vod.publishedAt);
        if (!date.isEmpty()) {
            if (metaText.length() > 0) {
                metaText.append(" \u00B7 ");
            }
            metaText.append(date);
        }
        if (vod.duration > 0.0) {
            if (metaText.length() > 0) {
                metaText.append(" \u00B7 ");
            }
            metaText.append(formatVodDuration(vod.duration));
        }
        TextView meta = new TextView(this);
        meta.setText(metaText.toString());
        meta.setTextColor(LANDING_MUTED);
        meta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        meta.setSingleLine(true);
        meta.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mlp.topMargin = UiKit.dpi(this, 4);
        info.addView(meta, mlp);
        row.addView(info);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                playVod(vod);
            }
        });
        return row;
    }

    private static String formatVodDuration(double seconds) {
        long total = Math.max(0L, Math.round(seconds));
        long h = total / 3600L;
        long m = (total % 3600L) / 60L;
        long s = total % 60L;
        if (h > 0L) {
            return String.format(Locale.US, "%d:%02d:%02d", h, m, s);
        }
        return String.format(Locale.US, "%d:%02d", m, s);
    }

    private static String formatTwitchDate(String iso) {
        if (iso == null || iso.trim().isEmpty()) {
            return "";
        }
        String s = iso.trim();
        String[] patterns = new String[] {
                "yyyy-MM-dd'T'HH:mm:ss'Z'",
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                "yyyy-MM-dd'T'HH:mm:ssXXX"
        };
        for (String pattern : patterns) {
            try {
                SimpleDateFormat f = new SimpleDateFormat(pattern, Locale.US);
                f.setTimeZone(TimeZone.getTimeZone("UTC"));
                Date d = f.parse(s);
                if (d != null) {
                    return new SimpleDateFormat("MMM d, yyyy", Locale.US).format(d);
                }
            } catch (Exception ignored) {
            }
        }
        return s.length() >= 10 ? s.substring(0, 10) : s;
    }

    private void openChannelHomePage(String rawLogin) {
        String login = FollowsClient.sanitizeLogin(rawLogin);
        if (login.isEmpty()) {
            return;
        }
        openUrlInDefaultBrowser("https://www.twitch.tv/" + login, "No browser available.");
    }

    private void watchChannelLive(String rawLogin) {
        String login = FollowsClient.sanitizeLogin(rawLogin);
        if (login.isEmpty() || loginMode || isFinishing()) {
            return;
        }
        if (landingMode) {
            openStreamFromLanding(login);
            return;
        }
        if (inAppPipMode) {
            exitInAppPipToStream();
        }
        if (!login.equalsIgnoreCase(currentChannel)
                || (activeVodId != null && !activeVodId.isEmpty())) {
            loadChannel(login, true);
        }
    }

    private void playVod(final FollowsClient.Vod vod) {
        if (vod == null || vod.id == null || vod.id.trim().isEmpty() || landingMode || loginMode) {
            return;
        }
        String login = FollowsClient.sanitizeLogin(vod.broadcasterLogin);
        if (login.isEmpty()) {
            login = currentChannel;
        }
        if (!login.equalsIgnoreCase(currentChannel)) {
            loadChannel(login, true);
        }
        activeVodId = vod.id.trim();
        activeDisplayName = vod.broadcasterName != null && !vod.broadcasterName.isEmpty()
                ? vod.broadcasterName : login;
        activeTitle = vod.title == null ? "" : vod.title.trim();
        activeCategory = vod.gameName == null ? "" : vod.gameName.trim();
        activeLive = false;
        activeViewers = null;
        streamStartedAtMs = 0L;
        setChatLiveBase("VOD");
        if (chatLive != null) {
            chatLive.setTextColor(accentColor);
        }
        updateHeaderCategoryLabels();
        updatePortraitStreamBar();
        updateStreamUptimeLabel();
        updateVideoTitleJs();
        loadPlayerUrl();
    }

    private void showChatIdentityDialog() {
        if (loginMode) {
            return;
        }
        FollowsClient.Auth auth = readAuth();
        String identity = auth.displayName == null ? "" : auth.displayName.trim();
        if (identity.isEmpty() && auth.accountLogin != null) {
            identity = auth.accountLogin.trim();
        }
        if (identity.isEmpty()) {
            identity = "Not logged in";
        }
        String ownBadges = chatClient == null ? "" : chatClient.getOwnBadges();
        Integer ownColorObj = chatClient == null ? null : chatClient.getOwnColor();
        int ownColor = ownColorObj != null ? ownColorObj : 0xFF6FD38B;
        String channel = currentChannel == null || currentChannel.isEmpty() ? "channel" : currentChannel;
        LinearLayout root = chatDialogRoot();

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView back = new TextView(this);
        back.setText("\u2039");
        back.setTextColor(COLOR_TEXT);
        back.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30f);
        back.setPadding(0, 0, UiKit.dpi(this, 14), 0);
        back.setClickable(true);
        back.setFocusable(true);
        header.addView(back);
        TextView title = new TextView(this);
        title.setText("Chat Identity");
        title.setTextColor(COLOR_TEXT);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(title);
        root.addView(header);

        addIdentityHeading(root, "Identity Preview");
        addIdentitySubtitle(root, "How your name will appear in chat on " + channel + "'s channel:");
        TextView preview = new TextView(this);
        preview.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        SpannableStringBuilder psb = new SpannableStringBuilder();
        appendBadges(psb, ownBadges);
        int pn = psb.length();
        psb.append(identity);
        psb.setSpan(new ForegroundColorSpan(ownColor), pn, psb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        psb.setSpan(new StyleSpan(Typeface.BOLD), pn, psb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        preview.setText(psb);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        plp.topMargin = UiKit.dpi(this, 8);
        plp.bottomMargin = UiKit.dpi(this, 4);
        preview.setLayoutParams(plp);
        root.addView(preview);

        addIdentityHeading(root, "Active Campaigns");
        LinearLayout campaignCard = chatSettingsCard();
        TextView campaignText = new TextView(this);
        campaignText.setText("Campaign badge data is managed by Twitch.");
        campaignText.setTextColor(COLOR_MUTED);
        campaignText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        int cpad = UiKit.dpi(this, 12);
        campaignText.setPadding(cpad, cpad, cpad, cpad);
        campaignCard.addView(campaignText);
        campaignCard.setAlpha(0.6f);
        root.addView(campaignCard);

        addIdentityHeading(root, "Global Badge");
        addIdentitySubtitle(root, "This badge appears across channels and whispers.");
        LinearLayout globalRow = new LinearLayout(this);
        globalRow.setOrientation(LinearLayout.HORIZONTAL);
        globalRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        glp.topMargin = UiKit.dpi(this, 8);
        globalRow.setLayoutParams(glp);
        if (ownBadges != null && !ownBadges.isEmpty()) {
            TextView badgeText = new TextView(this);
            SpannableStringBuilder bsb = new SpannableStringBuilder();
            appendBadges(bsb, ownBadges);
            while (bsb.length() > 0 && bsb.charAt(bsb.length() - 1) == ' ') {
                bsb.delete(bsb.length() - 1, bsb.length());
            }
            badgeText.setText(bsb);
            globalRow.addView(badgeText);
        } else {
            globalRow.addView(emptyBadgeBox());
        }
        root.addView(globalRow);

        addIdentityHeading(root, "Channel Badges");
        addIdentitySubtitle(root, "These badges appear on " + channel + "'s channel.");
        TextView subscriberLabel = new TextView(this);
        subscriberLabel.setText("Subscriber Badge");
        subscriberLabel.setTextColor(COLOR_TEXT);
        subscriberLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        subscriberLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = UiKit.dpi(this, 12);
        subscriberLabel.setLayoutParams(slp);
        root.addView(subscriberLabel);
        boolean subscribed = ownBadges != null && (ownBadges.contains("subscriber/") || ownBadges.contains("founder/"));
        LinearLayout subRow = new LinearLayout(this);
        subRow.setOrientation(LinearLayout.HORIZONTAL);
        subRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams srlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        srlp.topMargin = UiKit.dpi(this, 8);
        subRow.setLayoutParams(srlp);
        if (subscribed) {
            TextView subBadge = new TextView(this);
            SpannableStringBuilder sbsb = new SpannableStringBuilder();
            String[] parts = ownBadges.split(",");
            StringBuilder subOnly = new StringBuilder();
            for (String part : parts) {
                if (part.startsWith("subscriber/") || part.startsWith("founder/")) {
                    if (subOnly.length() > 0) {
                        subOnly.append(',');
                    }
                    subOnly.append(part);
                }
            }
            appendBadges(sbsb, subOnly.toString());
            subBadge.setText(sbsb);
            subRow.addView(subBadge);
        } else {
            subRow.addView(emptyBadgeBox());
        }
        TextView subText = new TextView(this);
        subText.setText(subscribed ? "Subscribed" : "You are not subscribed to this channel");
        subText.setTextColor(subscribed ? COLOR_TEXT : COLOR_MUTED);
        subText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        LinearLayout.LayoutParams stlp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        stlp.leftMargin = UiKit.dpi(this, 12);
        subText.setLayoutParams(stlp);
        subRow.addView(subText);
        root.addView(subRow);

        LinearLayout customRow = new LinearLayout(this);
        customRow.setOrientation(LinearLayout.HORIZONTAL);
        customRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams crlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        crlp.topMargin = UiKit.dpi(this, 14);
        customRow.setLayoutParams(crlp);
        LinearLayout customText = new LinearLayout(this);
        customText.setOrientation(LinearLayout.VERTICAL);
        customText.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView customTitle = new TextView(this);
        customTitle.setText("Use Custom Badge for This Channel");
        customTitle.setTextColor(COLOR_TEXT);
        customTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        customTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        customText.addView(customTitle);
        TextView customSub = new TextView(this);
        customSub.setText("Use a badge that is different from your default global badge for " + channel + "'s channel.");
        customSub.setTextColor(COLOR_MUTED);
        customSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        customText.addView(customSub);
        customRow.addView(customText);
        Switch customSwitch = new Switch(this);
        customSwitch.setChecked(false);
        customSwitch.setEnabled(false);
        customRow.addView(customSwitch);
        customRow.setAlpha(0.6f);
        root.addView(customRow);

        addIdentityHeading(root, "Global Name Color");
        addIdentitySubtitle(root, "Pick a color, any color! It may take several minutes for your color to update in the chat room.");
        int[] palette = new int[] {
                0xFFFF0000, 0xFF0000FF, 0xFF008000, 0xFF8B0000, 0xFFFF7F50, 0xFFADFF2F, 0xFFFF4500, 0xFF2E8B57,
                0xFFDAA520, 0xFFD2691E, 0xFF5F9EA0, 0xFF1E90FF, 0xFFFF69B4, 0xFF8A2BE2, 0xFF00FF7F
        };
        LinearLayout colorWrap = new LinearLayout(this);
        colorWrap.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams cwlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cwlp.topMargin = UiKit.dpi(this, 8);
        colorWrap.setLayoutParams(cwlp);
        LinearLayout colorRow = null;
        for (int i = 0; i < palette.length; i++) {
            if (i % 8 == 0) {
                colorRow = new LinearLayout(this);
                colorRow.setOrientation(LinearLayout.HORIZONTAL);
                colorRow.setLayoutParams(new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                colorWrap.addView(colorRow);
            }
            View circle = new View(this);
            int sz = UiKit.dpi(this, 30);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(sz, sz);
            clp.rightMargin = UiKit.dpi(this, 8);
            clp.bottomMargin = UiKit.dpi(this, 8);
            circle.setLayoutParams(clp);
            boolean selected = ownColorObj != null && ownColorObj == palette[i];
            circle.setBackground(UiKit.roundBg(palette[i], 15f,
                    selected ? accentColor : settingsLineColor(), selected ? 3f : 1f, this));
            colorRow.addView(circle);
        }
        root.addView(colorWrap);

        addIdentityHeading(root, "Custom Color");
        LinearLayout customColorCard = chatSettingsCard();
        TextView customColor = new TextView(this);
        customColor.setText("Unlock with Turbo");
        customColor.setTextColor(accentColor);
        customColor.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        customColor.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        int ccPad = UiKit.dpi(this, 12);
        customColor.setPadding(ccPad, ccPad, ccPad, ccPad);
        customColorCard.addView(customColor);
        customColorCard.setAlpha(0.6f);
        root.addView(customColorCard);

        final AlertDialog dialog = showChatDialog(root);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                showChatSettingsDialog();
            }
        });
    }

    private void addIdentityHeading(LinearLayout parent, String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(COLOR_TEXT);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = UiKit.dpi(this, parent.getChildCount() == 0 ? 8 : 18);
        lp.bottomMargin = UiKit.dpi(this, 4);
        tv.setLayoutParams(lp);
        parent.addView(tv);
    }

    private void addIdentitySubtitle(LinearLayout parent, String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(0xFFCED2DB);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        tv.setLineSpacing(0f, 1.12f);
        tv.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        parent.addView(tv);
    }

    private View emptyBadgeBox() {
        View box = new View(this);
        int sz = UiKit.dpi(this, 38);
        box.setLayoutParams(new LinearLayout.LayoutParams(sz, sz));
        box.setBackground(UiKit.roundBg(0xFF0F0F12, 6f, 0xFF2A2A35, 1f, this));
        return box;
    }

    private void addChatSettingsSection(LinearLayout parent, String label) {
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextColor(COLOR_MUTED);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = UiKit.dpi(this, 4);
        lp.topMargin = UiKit.dpi(this, parent.getChildCount() == 0 ? 6 : 14);
        lp.bottomMargin = UiKit.dpi(this, 6);
        tv.setLayoutParams(lp);
        parent.addView(tv);
    }

    private LinearLayout chatSettingsCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(UiKit.roundBg(0xFF141419, 8f, 0, 0, this));
        return card;
    }

    private LinearLayout chatSettingsRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int hpad = UiKit.dpi(this, 14);
        int vpad = UiKit.dpi(this, 11);
        row.setPadding(hpad, vpad, hpad, vpad);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return row;
    }

    private void addChatSettingsDivider(LinearLayout card) {
        View divider = new View(this);
        divider.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, UiKit.dpi(this, 1))));
        divider.setBackgroundColor(settingsLineColor());
        card.addView(divider);
    }

    private LinearLayout addChatSettingsValueRow(LinearLayout card, String label, String value, int valueColor, boolean chevron) {
        if (card.getChildCount() > 0) {
            addChatSettingsDivider(card);
        }
        LinearLayout row = chatSettingsRow();
        TextView name = new TextView(this);
        name.setText(label);
        name.setTextColor(COLOR_TEXT);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        name.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(name);
        if (value != null && !value.isEmpty()) {
            TextView val = new TextView(this);
            val.setText(value);
            val.setTextColor(valueColor);
            val.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            val.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            row.addView(val);
        }
        if (chevron) {
            TextView arrow = new TextView(this);
            arrow.setText("\u203A");
            arrow.setTextColor(0xFF777788);
            arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
            LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            alp.leftMargin = UiKit.dpi(this, 8);
            arrow.setLayoutParams(alp);
            row.addView(arrow);
        }
        card.addView(row);
        return row;
    }

    private void addChatSettingsToggleRow(LinearLayout card, String label, boolean checked,
                                          CompoundButton.OnCheckedChangeListener listener) {
        if (card.getChildCount() > 0) {
            addChatSettingsDivider(card);
        }
        LinearLayout row = chatSettingsRow();
        TextView name = new TextView(this);
        name.setText(label);
        name.setTextColor(COLOR_TEXT);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        name.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(name);
        Switch sw = new Switch(this);
        sw.setChecked(checked);
        int[][] states = new int[][] {
                new int[] { android.R.attr.state_checked },
                new int[] { -android.R.attr.state_checked }
        };
        sw.setThumbTintList(new ColorStateList(states, new int[] { accentColor, 0xFF8A8A99 }));
        sw.setTrackTintList(new ColorStateList(states, new int[] { accentColor, 0xFF2A2A35 }));
        if (listener != null) {
            sw.setOnCheckedChangeListener(listener);
            sw.setEnabled(true);
        } else {
            sw.setEnabled(false);
        }
        row.addView(sw);
        card.addView(row);
    }

    private void attemptSendChat() {
        String text = compactInput.getText().toString().trim();
        if (text.isEmpty()) {
            return;
        }
        if (!chatClient.isAuthenticated()) {
            Toast.makeText(this, "Log in with Twitch to send chat messages.", Toast.LENGTH_SHORT).show();
            return;
        }
        String replyId = null;
        if (replyTargetLogin != null && !replyTargetLogin.isEmpty()) {
            String mention = "@" + replyTargetLogin;
            if (text.length() >= mention.length()
                    && text.regionMatches(true, 0, mention, 0, mention.length())
                    && (text.length() == mention.length() || Character.isWhitespace(text.charAt(mention.length())))) {
                replyId = replyParentId;
            }
        }
        if (!chatClient.sendMessage(text, replyId)) {
            Toast.makeText(this, "Chat is still connecting. Try again in a moment.", Toast.LENGTH_SHORT).show();
            return;
        }
        compactInput.setText("");
        clearReplyTarget();
        if (portraitChatInputOpen) {
            hidePortraitChatInput();
        }
    }

    private void beginReplyTo(ChatClient.ChatMessage msg) {
        if (msg == null || compactInput == null) {
            return;
        }
        String login = msg.senderLogin == null ? "" : msg.senderLogin.trim();
        if (login.isEmpty() && msg.user != null) {
            login = msg.user.trim();
        }
        if (login.isEmpty()) {
            return;
        }
        String current = compactInput.getText().toString();
        if (replyTargetLogin != null && !replyTargetLogin.isEmpty()) {
            current = stripLeadingMention(current, replyTargetLogin);
        }
        current = stripLeadingMention(current, login);
        String mention = "@" + login + " ";
        Editable editable = compactInput.getText();
        editable.replace(0, editable.length(), mention + current);
        compactInput.setSelection(editable.length());
        replyTargetLogin = login;
        replyParentId = msg.id == null ? "" : msg.id;
        hideEmotePicker();
        // Display the floating chat input box (portrait or landscape) with the keyboard.
        openPortraitChatInput();
        updateEmoteSuggestions();
        scrollChatToBottom();
    }

    private static String stripLeadingMention(String text, String login) {
        if (text == null || login == null || login.isEmpty()) {
            return text == null ? "" : text;
        }
        String mention = "@" + login;
        if (text.length() >= mention.length()
                && text.regionMatches(true, 0, mention, 0, mention.length())) {
            int end = mention.length();
            if (text.length() == end) {
                return "";
            }
            if (Character.isWhitespace(text.charAt(end))) {
                return text.substring(end + 1);
            }
        }
        return text;
    }

    private void clearReplyTarget() {
        replyTargetLogin = null;
        replyParentId = null;
    }

    private void setChatTextSize(float sp, boolean persist) {
        float clamped = Math.max(MIN_CHAT_TEXT_SIZE_SP, Math.min(MAX_CHAT_TEXT_SIZE_SP, sp));
        if (Math.abs(clamped - chatTextSizeSp) < 0.01f) {
            if (persist) {
                saveChatTextSize();
            }
            return;
        }
        chatTextSizeSp = clamped;
        if (chatPlaceholder != null) {
            chatPlaceholder.setTextSize(TypedValue.COMPLEX_UNIT_SP, chatTextSizeSp);
        }
        if (chatList != null) {
            for (int i = 0; i < chatList.getChildCount(); i++) {
                View child = chatList.getChildAt(i);
                if (child instanceof TextView && child.getTag() instanceof ChatClient.ChatMessage) {
                    ((TextView) child).setTextSize(TypedValue.COMPLEX_UNIT_SP, chatTextSizeSp);
                }
            }
        }
        if (persist) {
            saveChatTextSize();
        }
        scrollChatToBottom();
    }

    private void saveChatTextSize() {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putFloat(PREF_CHAT_TEXT_SIZE, chatTextSizeSp).apply();
    }

    private void scrollChatToBottom() {
        if (!chatOpen || !chatAutoScroll || chatPausedByUser) {
            return;
        }
        chatScroll.post(new Runnable() {
            @Override
            public void run() {
                if (chatAutoScroll && !chatPausedByUser && chatScroll.getChildCount() > 0) {
                    int viewport = chatScroll.getHeight() - chatScroll.getPaddingTop() - chatScroll.getPaddingBottom();
                    int max = Math.max(0, chatList.getHeight() - viewport);
                    chatScroll.scrollTo(0, max);
                }
            }
        });
    }

    private void addChatRow(final ChatClient.ChatMessage msg) {
        if (chatPlaceholder.getParent() != null) {
            chatList.removeView(chatPlaceholder);
        }
        TextView row = new TextView(this);
        row.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        // Left inset matches the 14dp middle-bar/chat header title inset.
        row.setPadding(UiKit.dpi(this, 14), UiKit.dpi(this, 3), UiKit.dpi(this, 10), UiKit.dpi(this, 3));
        row.setTextSize(TypedValue.COMPLEX_UNIT_SP, chatTextSizeSp);
        row.setLineSpacing(0f, 1.12f);
        row.setTextColor(COLOR_TEXT);
        row.setTag(msg);
        SpannableStringBuilder rowText = buildChatSpannable(msg);
        row.setText(rowText);
        registerChatGifRow(row, rowText);
        final int touchSlop = ViewConfiguration.get(this).getScaledTouchSlop();
        row.setOnTouchListener(new View.OnTouchListener() {
            float downX;
            float downY;
            boolean moved;
            boolean longPressed;
            final Runnable longPressRunnable = new Runnable() {
                @Override
                public void run() {
                    if (!moved && !longPressed) {
                        longPressed = true;
                        try {
                            row.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                        } catch (Exception ignored) {
                        }
                    }
                }
            };

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downX = event.getX();
                        downY = event.getY();
                        moved = false;
                        longPressed = false;
                        v.removeCallbacks(longPressRunnable);
                        v.postDelayed(longPressRunnable, 420L);
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        if (!moved && (Math.abs(event.getX() - downX) > touchSlop
                                || Math.abs(event.getY() - downY) > touchSlop)) {
                            moved = true;
                            v.removeCallbacks(longPressRunnable);
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        v.removeCallbacks(longPressRunnable);
                        if (longPressed) {
                            // Open the reply input box after the finger is lifted.
                            longPressed = false;
                            beginReplyTo(msg);
                        } else if (!moved) {
                            String link = findChatLinkAt((TextView) v, event.getX(), event.getY());
                            if (link != null) {
                                openChatLink(link);
                            }
                        }
                        return true;
                    case MotionEvent.ACTION_CANCEL:
                        v.removeCallbacks(longPressRunnable);
                        return true;
                    default:
                        return false;
                }
            }
        });
        final boolean keepPaused = chatPausedByUser;
        final int savedScrollY = chatScroll == null ? 0 : chatScroll.getScrollY();
        chatList.addView(row);
        while (chatMessages.size() > MAX_CHAT_ROWS) {
            chatMessages.remove(0);
            if (chatList.getChildCount() > 1) {
                chatList.removeViewAt(0);
            }
        }
        if (keepPaused) {
            if (chatScroll != null) {
                chatScroll.scrollTo(0, savedScrollY);
                chatScroll.post(new Runnable() {
                    @Override
                    public void run() {
                        if (chatPausedByUser) {
                            chatScroll.scrollTo(0, savedScrollY);
                        }
                    }
                });
            }
        } else {
            scrollChatToBottom();
        }
    }

    private void renderAllChatRows() {
        if (chatList == null) {
            return;
        }
        for (int i = 0; i < chatList.getChildCount(); i++) {
            View v = chatList.getChildAt(i);
            if (v instanceof TextView) {
                Object tag = v.getTag();
                if (tag instanceof ChatClient.ChatMessage) {
                    SpannableStringBuilder rowText = buildChatSpannable((ChatClient.ChatMessage) tag);
                    TextView tv = (TextView) v;
                    tv.setText(rowText);
                    registerChatGifRow(tv, rowText);
                }
            }
        }
        scheduleInputBlurUpdate();
    }

    private void registerChatGifRow(TextView row, CharSequence text) {
        if (row == null) {
            return;
        }
        chatGifRows.remove(row);
        if (!(text instanceof Spanned)) {
            return;
        }
        ImageSpan[] spans = ((Spanned) text).getSpans(0, text.length(), ImageSpan.class);
        if (spans == null) {
            return;
        }
        for (int i = 0; i < spans.length; i++) {
            if (spans[i] != null && spans[i].getDrawable() instanceof GifDrawable) {
                chatGifRows.add(row);
                ensureChatGifTicker();
                break;
            }
        }
    }

    private void ensureChatGifTicker() {
        if (chatGifTickerPosted) {
            return;
        }
        chatGifTickerPosted = true;
        mainHandler.postDelayed(chatGifTicker, 80L);
    }

    private SpannableStringBuilder buildChatSpannable(ChatClient.ChatMessage msg) {
        SpannableStringBuilder sb = new SpannableStringBuilder();
        // All badges (including the logged-in user's own badge) are displayed before the name.
        appendBadges(sb, msg.badges);
        appendThirdPartyBadges(sb, msg);
        int s = sb.length();
        String shownUser = msg.user == null || msg.user.isEmpty()
                ? (msg.senderLogin == null ? "" : msg.senderLogin) : msg.user;
        sb.append(shownUser);
        sb.setSpan(new ForegroundColorSpan(readableChatColor(msg.color)), s, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.setSpan(new StyleSpan(Typeface.BOLD), s, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        String clickLogin = msg.senderLogin != null && !msg.senderLogin.trim().isEmpty()
                ? msg.senderLogin.trim() : shownUser.trim();
        String cleanLogin = FollowsClient.sanitizeLogin(clickLogin);
        if (!cleanLogin.isEmpty() && sb.length() > s) {
            sb.setSpan(new ChatUserSpan(cleanLogin), s, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        sb.append(": ");
        s = sb.length();
        appendMessageContent(sb, msg);
        if (sb.length() > s) {
            sb.setSpan(new ForegroundColorSpan(COLOR_TEXT), s, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return sb;
    }

    private int readableChatColor(int color) {
        if (!chatReadableColors) {
            return color;
        }
        int r = Color.red(color);
        int g = Color.green(color);
        int b = Color.blue(color);
        int luminance = (r * 299 + g * 587 + b * 114) / 1000;
        if (luminance >= 105) {
            return color;
        }
        double mix = 0.5;
        return Color.rgb(
                (int) Math.round(r + (255 - r) * mix),
                (int) Math.round(g + (255 - g) * mix),
                (int) Math.round(b + (255 - b) * mix));
    }

    private boolean shouldRenderEmoteImage(String url) {
        if (url == null || url.isEmpty()) {
            return false;
        }
        if (url.toLowerCase(Locale.US).contains(".gif")) {
            return chatAnimatedEmotes && chatAnimatedGifs && chatShowGifsInChat;
        }
        return true;
    }

    private void appendThirdPartyBadges(SpannableStringBuilder sb, ChatClient.ChatMessage msg) {
        if (msg == null) {
            return;
        }
        if (msg.userId != null && !msg.userId.isEmpty()) {
            String bttvUrl = bttvBadgeUrls.get(msg.userId);
            if (bttvUrl != null) {
                Bitmap bitmap = getOrLoadImage(bttvUrl, CHAT_BADGE_HEIGHT_DP);
                if (bitmap != null) {
                    appendImageSpan(sb, bitmap);
                    sb.append(" ");
                }
            }
        }
        if (msg.senderLogin != null && !msg.senderLogin.isEmpty()) {
            String ffzUrl = ffzBadgeUrls.get(msg.senderLogin.toLowerCase(Locale.US));
            if (ffzUrl != null) {
                Bitmap bitmap = getOrLoadImage(ffzUrl, CHAT_BADGE_HEIGHT_DP);
                if (bitmap != null) {
                    appendImageSpan(sb, bitmap);
                    sb.append(" ");
                }
            }
        }
    }

    private void appendBadges(SpannableStringBuilder sb, String badges) {
        if (badges == null || badges.isEmpty()) {
            return;
        }
        String[] parts = badges.split(",");
        for (String raw : parts) {
            String part = raw.trim();
            if (part.isEmpty()) {
                continue;
            }
            String url = badgeUrls.get(part);
            if (url == null) {
                int slash = part.indexOf('/');
                if (slash > 0) {
                    String set = part.substring(0, slash);
                    url = badgeUrls.get(set + "/1");
                    if (url == null) {
                        url = badgeUrls.get(set + "/0");
                    }
                }
            }
            if (url == null) {
                continue;
            }
            Bitmap bitmap = getOrLoadImage(url, CHAT_BADGE_HEIGHT_DP);
            if (bitmap != null) {
                appendImageSpan(sb, bitmap);
                sb.append(" ");
            }
        }
    }

    private void appendMessageContent(SpannableStringBuilder sb, ChatClient.ChatMessage msg) {
        String text = msg.text == null ? "" : msg.text;
        if (text.isEmpty()) {
            return;
        }
        List<EmoteRange> ranges = parseEmoteRanges(msg.emotes, text);
        int cursor = 0;
        int len = text.length();
        for (EmoteRange r : ranges) {
            if (r.start < cursor || r.start >= len) {
                continue;
            }
            if (r.start > cursor) {
                appendTextWith7Tv(sb, text.substring(cursor, r.start));
            }
            int end = Math.min(r.end, len - 1);
            String code = text.substring(r.start, end + 1);
            String url = "https://static-cdn.jtvnw.net/emoticons/v2/" + r.id + "/default/dark/2.0";
            appendEmoteOrFallback(sb, url, code);
            cursor = end + 1;
        }
        if (cursor < len) {
            appendTextWith7Tv(sb, text.substring(cursor));
        }
    }

    private void appendTextWith7Tv(SpannableStringBuilder sb, String segment) {
        int len = segment.length();
        int i = 0;
        while (i < len) {
            char c = segment.charAt(i);
            if (Character.isWhitespace(c)) {
                int j = i + 1;
                while (j < len && Character.isWhitespace(segment.charAt(j))) {
                    j++;
                }
                sb.append(segment, i, j);
                i = j;
            } else {
                int j = i + 1;
                while (j < len && !Character.isWhitespace(segment.charAt(j))) {
                    j++;
                }
                String token = segment.substring(i, j);
                String url = emoteUrls.get(token);
                if (url != null && shouldRenderEmoteImage(url)) {
                    appendEmoteOrFallback(sb, url, token);
                } else {
                    int linkEnd = urlTokenEnd(token);
                    if (linkEnd > 0) {
                        String shown = token.substring(0, linkEnd);
                        String link = shown.toLowerCase(Locale.US).startsWith("www.")
                                ? "https://" + shown : shown;
                        int linkStart = sb.length();
                        sb.append(shown);
                        sb.setSpan(new ChatLinkSpan(link), linkStart, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        if (linkEnd < token.length()) {
                            sb.append(token.substring(linkEnd));
                        }
                    } else {
                        sb.append(token);
                    }
                }
                i = j;
            }
        }
    }

    private static int urlTokenEnd(String token) {
        if (token == null || token.isEmpty()) {
            return 0;
        }
        String lower = token.toLowerCase(Locale.US);
        if (!lower.startsWith("http://") && !lower.startsWith("https://") && !lower.startsWith("www.")) {
            return 0;
        }
        int end = token.length();
        while (end > 0) {
            char c = token.charAt(end - 1);
            if (c == '.' || c == ',' || c == '!' || c == '?' || c == ';' || c == ':'
                    || c == ')' || c == ']' || c == '}') {
                end--;
            } else {
                break;
            }
        }
        return end;
    }

    private String findChatLinkAt(TextView tv, float x, float y) {
        if (tv == null) {
            return null;
        }
        CharSequence text = tv.getText();
        if (!(text instanceof Spanned)) {
            return null;
        }
        Layout layout = tv.getLayout();
        if (layout == null) {
            return null;
        }
        float lx = x - tv.getTotalPaddingLeft() + tv.getScrollX();
        float ly = y - tv.getTotalPaddingTop() + tv.getScrollY();
        int line = layout.getLineForVertical((int) Math.max(0f, ly));
        if (line < 0 || line >= layout.getLineCount()) {
            return null;
        }
        if (lx < layout.getLineLeft(line) - 4f || lx > layout.getLineRight(line) + 4f) {
            return null;
        }
        float clampedX = Math.max(layout.getLineLeft(line), Math.min(layout.getLineRight(line), lx));
        int offset = layout.getOffsetForHorizontal(line, clampedX);
        int len = text.length();
        Spanned spanned = (Spanned) text;
        ChatLinkSpan[] spans = spanned.getSpans(
                Math.max(0, offset - 1), Math.min(len, offset + 1), ChatLinkSpan.class);
        if (spans == null) {
            return null;
        }
        for (ChatLinkSpan span : spans) {
            int start = spanned.getSpanStart(span);
            int end = spanned.getSpanEnd(span);
            if (offset >= start && offset <= end) {
                return span.getURL();
            }
        }
        ChatUserSpan[] userSpans = spanned.getSpans(
                Math.max(0, offset - 1), Math.min(len, offset + 1), ChatUserSpan.class);
        if (userSpans != null) {
            for (ChatUserSpan span : userSpans) {
                int start = spanned.getSpanStart(span);
                int end = spanned.getSpanEnd(span);
                if (offset >= start && offset <= end) {
                    return span.getURL();
                }
            }
        }
        return null;
    }

    private void openChatLink(String url) {
        if (url == null || url.isEmpty()) {
            return;
        }
        if (url.startsWith("twitch-user://")) {
            String login = url.substring("twitch-user://".length());
            showUserInfoDialog(login);
            return;
        }
        String lower = url.toLowerCase(Locale.US);
        String target = lower.startsWith("http://") || lower.startsWith("https://") ? url : "https://" + url;
        openExternalLink(target, true);
    }

    private List<EmoteRange> parseEmoteRanges(String emotes, String text) {
        List<EmoteRange> out = new ArrayList<>();
        if (emotes == null || emotes.isEmpty() || text == null || text.isEmpty()) {
            return out;
        }
        int len = text.length();
        try {
            String[] groups = emotes.split("/");
            for (String group : groups) {
                int colon = group.indexOf(':');
                if (colon <= 0) {
                    continue;
                }
                String id = group.substring(0, colon);
                String[] ranges = group.substring(colon + 1).split(",");
                for (String range : ranges) {
                    int dash = range.indexOf('-');
                    if (dash <= 0) {
                        continue;
                    }
                    try {
                        int start = Integer.parseInt(range.substring(0, dash));
                        int end = Integer.parseInt(range.substring(dash + 1));
                        if (start >= 0 && end >= start && start < len) {
                            EmoteRange er = new EmoteRange();
                            er.start = start;
                            er.end = Math.min(end, len - 1);
                            er.id = id;
                            out.add(er);
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        } catch (Exception ignored) {
        }
        Collections.sort(out, new Comparator<EmoteRange>() {
            @Override
            public int compare(EmoteRange a, EmoteRange b) {
                return Integer.compare(a.start, b.start);
            }
        });
        return out;
    }

    private void appendImageSpan(SpannableStringBuilder sb, Bitmap bitmap) {
        int start = sb.length();
        sb.append("\uFFFC");
        sb.setSpan(new ImageSpan(bitmap, DynamicDrawableSpan.ALIGN_BASELINE), start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }

    private void appendImageSpan(SpannableStringBuilder sb, Drawable drawable) {
        if (drawable == null) {
            return;
        }
        int w = drawable.getIntrinsicWidth();
        int h = drawable.getIntrinsicHeight();
        if (w > 0 && h > 0) {
            drawable.setBounds(0, 0, w, h);
        }
        int start = sb.length();
        sb.append("\uFFFC");
        sb.setSpan(new ImageSpan(drawable, DynamicDrawableSpan.ALIGN_BASELINE), start,
                sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }

    private float chatEmoteHeightDp() {
        return Math.max(12f, CHAT_EMOTE_HEIGHT_DP * (chatMediaSizePercent / 100f));
    }

    private void appendEmoteOrFallback(SpannableStringBuilder sb, String url, String fallbackText) {
        if (!shouldRenderEmoteImage(url)) {
            sb.append(fallbackText);
            return;
        }
        float heightDp = chatEmoteHeightDp();
        int heightPx = UiKit.dpi(this, heightDp);
        GifDrawable gif = imageLoader == null ? null : imageLoader.getGif(url, heightPx);
        if (gif != null) {
            appendImageSpan(sb, gif);
            return;
        }
        Bitmap bitmap = getOrLoadImage(url, heightDp);
        if (bitmap != null) {
            appendImageSpan(sb, bitmap);
            return;
        }
        sb.append(fallbackText);
    }

    private Bitmap getOrLoadImage(String url, float heightDp) {
        if (url == null || url.isEmpty() || imageLoader == null) {
            return null;
        }
        int heightPx = UiKit.dpi(this, heightDp);
        Bitmap bitmap = imageLoader.get(url, heightPx);
        if (bitmap == null) {
            imageLoader.load(url, heightPx);
        }
        return bitmap;
    }

    @Override
    public void onChatMessage(final ChatClient.ChatMessage message) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        if (chatPausedByUser || !isChatFeedVisible()) {
            // Keep hidden/background chats lightweight: buffer instead of building row views
            // while the video is playing with another panel active.
            pendingChatRows.add(message);
            while (pendingChatRows.size() > MAX_CHAT_ROWS) {
                pendingChatRows.remove(0);
            }
            return;
        }
        chatMessages.add(message);
        addChatRow(message);
    }

    private void resumeChatAndFlushPending() {
        chatPausedByUser = false;
        chatAutoScroll = true;
        if (!pendingChatRows.isEmpty()) {
            List<ChatClient.ChatMessage> batch = new ArrayList<>(pendingChatRows);
            pendingChatRows.clear();
            for (int i = 0; i < batch.size(); i++) {
                chatMessages.add(batch.get(i));
                addChatRow(batch.get(i));
            }
        }
        scrollChatToBottom();
        updateChatPausedButton();
    }

    @Override
    public void onChatState(String status, boolean connected, boolean authenticated) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        chatConnected = connected;
        if (!connected) {
            if (chatMessages.isEmpty()) {
                chatPlaceholder.setText(status != null && !status.isEmpty() ? status : "Connecting to chat...");
                if (chatPlaceholder.getParent() == null) {
                    chatList.addView(chatPlaceholder);
                }
            }
        } else if (chatMessages.isEmpty()) {
            chatPlaceholder.setText("Waiting for chat messages...");
            if (chatPlaceholder.getParent() == null) {
                chatList.addView(chatPlaceholder);
            }
        }
        updateCompactHint();
    }

    // ---------------- overlay / panel state ----------------
    private void toggleChat() {
        if (loginMode) {
            return;
        }
        if (chatOpen) {
            setChatOpen(false);
            updateOverlayVisibility();
        } else {
            openChatPanel();
        }
    }

    private void toggleFollowing() {
        if (loginMode) {
            return;
        }
        if (followingOpen) {
            followingOpen = false;
            updateOverlayVisibility();
        } else {
            openFollowingPanel();
        }
    }

    // Swaps the active side panel: Chat <-> Following (also used by swipe gestures and the
    // button beside the player settings gear).
    private void switchPanels() {
        if (loginMode) {
            return;
        }
        if (chatOpen) {
            openFollowingPanel();
        } else if (followingOpen) {
            openChatPanel();
        } else {
            String last = getSharedPreferences(PREFS, MODE_PRIVATE).getString(PREF_ACTIVE_PANEL, "chat");
            if ("following".equalsIgnoreCase(last)) {
                openFollowingPanel();
            } else {
                openChatPanel();
            }
        }
    }

    private void saveActivePanel(String panel) {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(PREF_ACTIVE_PANEL, panel).apply();
    }

    private void openChatPanel() {
        if (loginMode || landingMode) {
            return;
        }
        boolean cameFromFollowing = followingOpen && !chatOpen;
        hiddenMode = 0;
        followingOpen = false;
        boolean wasOpen = chatOpen;
        chatOpen = true;
        saveActivePanel("chat");
        if (!wasOpen) {
            chatPausedByUser = false;
            chatAutoScroll = true;
            resumeChatAndFlushPending();
        }
        updateOverlayVisibility();
        if (cameFromFollowing) {
            showPanelDragHintForChat();
        }
        if (!chatGifRows.isEmpty()) {
            ensureChatGifTicker();
        }
        scrollChatToBottom();
        updateChatPausedButton();
    }

    private void openFollowingPanel() {
        if (loginMode || landingMode) {
            return;
        }
        hiddenMode = 0;
        if (chatOpen || compactInput.hasFocus()) {
            compactInput.clearFocus();
            UiKit.hideKeyboard(this, compactInput);
        }
        chatOpen = false;
        followingOpen = true;
        saveActivePanel("following");
        updateOverlayVisibility();
        FollowsClient.Auth auth = readAuth();
        loggedIn = auth.isLoggedIn();
        loadFollows(auth);
    }

    private void setChatOpen(boolean open) {
        if (chatOpen == open) {
            return;
        }
        chatOpen = open;
        if (!open) {
            compactInput.clearFocus();
            UiKit.hideKeyboard(this, compactInput);
        } else {
            chatPausedByUser = false;
            chatAutoScroll = true;
            resumeChatAndFlushPending();
        }
        updateChatPausedButton();
    }

    private void hideBarsForPip() {
        if (chatPanel != null) {
            chatPanel.setVisibility(View.GONE);
        }
        if (followingPanel != null) {
            followingPanel.setVisibility(View.GONE);
        }
        if (compactBar != null) {
            compactBar.setVisibility(View.GONE);
        }
        if (compactBarBlur != null) {
            compactBarBlur.setVisibility(View.GONE);
        }
        if (followingInputBar != null) {
            followingInputBar.setVisibility(View.GONE);
        }
        if (followingBarBlur != null) {
            followingBarBlur.setVisibility(View.GONE);
        }
        if (portraitFooter != null) {
            portraitFooter.setVisibility(View.GONE);
        }
        if (portraitHeader != null) {
            portraitHeader.setVisibility(View.GONE);
        }
        if (outsideCloser != null) {
            outsideCloser.setVisibility(View.GONE);
        }
        if (landingPage != null) {
            landingPage.setVisibility(View.GONE);
        }
        if (settingsPage != null) {
            settingsPage.setVisibility(View.GONE);
            settingsPageOpen = false;
        }
        if (clipOverlayPage != null) {
            clipOverlayPage.setVisibility(View.GONE);
        }
        if (loginBar != null) {
            loginBar.setVisibility(View.GONE);
        }
        if (errorOverlay != null) {
            errorOverlay.setVisibility(View.GONE);
        }
        if (panelResizeGrip != null) {
            panelResizeGrip.setVisibility(View.GONE);
        }
        hidePanelDragHint();
        hideLandscapeSwipeHint();
        hidePortraitSwipeHint();
        if (videoBlockedOverlay != null) {
            videoBlockedOverlay.setVisibility(View.GONE);
        }
        if (chatPausedButton != null) {
            chatPausedButton.setVisibility(View.GONE);
        }
        if (chatPausedContainer != null) {
            chatPausedContainer.setVisibility(View.GONE);
        }
        setPortraitStreamBarVisible(false);
        hideSpeechOverlay();
    }

    private void updateOverlayVisibility() {
        if (landingMode || pipMode) {
            if (pipMode) {
                hideBarsForPip();
            } else {
                if (chatPanel != null) {
                    chatPanel.setVisibility(View.GONE);
                }
                if (followingPanel != null) {
                    followingPanel.setVisibility(View.GONE);
                }
                if (compactBar != null) {
                    compactBar.setVisibility(View.GONE);
                }
                if (compactBarBlur != null) {
                    compactBarBlur.setVisibility(View.GONE);
                }
                if (followingInputBar != null) {
                    followingInputBar.setVisibility(View.GONE);
                }
                if (followingBarBlur != null) {
                    followingBarBlur.setVisibility(View.GONE);
                }
                if (portraitFooter != null) {
                    portraitFooter.setVisibility(View.GONE);
                }
                if (portraitHeader != null) {
                    portraitHeader.setVisibility(View.GONE);
                }
                if (outsideCloser != null) {
                    outsideCloser.setVisibility(View.GONE);
                }
                setPortraitStreamBarVisible(false);
            }
            hideSpectrumHint();
            updateChatPausedButton();
            return;
        }
        if (hiddenMode == 0 && !chatOpen && !followingOpen) {
            chatOpen = true;
        }
        if (hiddenMode != 0) {
            chatOpen = false;
            followingOpen = false;
        }
        chatPanel.setVisibility((hiddenMode == 0 && chatOpen) ? View.VISIBLE : View.GONE);
        followingPanel.setVisibility((hiddenMode == 0 && followingOpen) ? View.VISIBLE : View.GONE);
        boolean showFloatingInput = hiddenMode == 0 && portraitChatInputOpen
                && (landscape ? (chatOpen || followingOpen) : chatOpen);
        compactBar.setVisibility(showFloatingInput ? View.VISIBLE : View.GONE);
        if (compactBarBlur != null) {
            compactBarBlur.setVisibility(showFloatingInput ? View.VISIBLE : View.GONE);
        }
        if (showFloatingInput) {
            scheduleInputBlurUpdate();
        }
        if (!(hiddenMode == 0 && chatOpen)) {
            hideEmotePicker();
        }
        outsideCloser.setVisibility(View.GONE);
        updateFollowingFooter();
        if (chatPill != null) {
            chatPill.setOpen(hiddenMode == 0 && chatOpen);
        }
        if (followingPill != null) {
            followingPill.setOpen(hiddenMode == 0 && followingOpen);
        }
        updateMaximizedMode();
        updatePlayerPanelWidth();
        if (lastRootWidth > 0 && lastRootHeight > 0) {
            applyMetrics(lastRootWidth, lastRootHeight);
        }
        updatePortraitStreamBar();
        updateChatPausedButton();
        updateVideoBlockedOverlayVisibility();
        updateSpeechContainerPosition();
        maybeShowSpectrumHint();
        if (isChatFeedVisible()) {
            if (!chatPausedByUser && !pendingChatRows.isEmpty()) {
                resumeChatAndFlushPending();
            }
            if (chatRowsImageDirty) {
                chatRowsImageDirty = false;
                renderAllChatRows();
            }
        }
    }

    private boolean isChatFeedVisible() {
        return !landingMode && !settingsPageOpen && !loginMode && !pipMode && hiddenMode == 0
                && chatOpen && chatPanel != null && chatPanel.getVisibility() == View.VISIBLE;
    }

    private void closePanels() {
        maximizeVideo();
    }

    // ---------------- OAuth device login ----------------
    private void startDeviceLogin() {
        if (deviceLoginActive) {
            return;
        }
        if (loginMode) {
            finishLogin();
        }
        cancelPendingLoginFinish();
        cancelLoginPolling();
        deviceLoginActive = true;
        Toast.makeText(this, "Requesting Twitch login code...", Toast.LENGTH_SHORT).show();
        io.execute(new Runnable() {
            @Override
            public void run() {
                final DeviceAuthClient.DeviceCode code = DeviceAuthClient.requestDeviceCode();
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing() || isDestroyed()) {
                            deviceLoginActive = false;
                            return;
                        }
                        if (!deviceLoginActive) {
                            return;
                        }
                        if (code == null || code.error != null) {
                            deviceLoginActive = false;
                            pendingDeviceCode = null;
                            showDeviceLoginError(code != null && code.error != null
                                    ? code.error : "Could not start Twitch login. Please try again.");
                            return;
                        }
                        showDeviceCodeDialog(code);
                    }
                });
            }
        });
    }

    private void showDeviceCodeDialog(DeviceAuthClient.DeviceCode code) {
        pendingDeviceCode = code;
        deviceLoginDeadlineMs = System.currentTimeMillis() + code.expiresIn * 1000L;
        copyToClipboard(code.userCode);
        String message = "1. Tap \"Open browser\" and sign in to Twitch in the in-app browser.\n"
                + "2. The activation code is already filled in (also copied to clipboard):\n\n" + code.userCode + "\n\n"
                + "3. Approve the login and return to the app. If Twitch asks for another browser, use \"Chrome\" in the top bar.";
        deviceLoginDialog = new AlertDialog.Builder(this)
                .setTitle("Log in with Twitch")
                .setMessage(message)
                .setPositiveButton("Open browser", null)
                .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        cancelDeviceLogin();
                    }
                })
                .create();
        deviceLoginDialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialog) {
                if (deviceLoginDialog != null) {
                    deviceLoginDialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            openDeviceBrowser();
                        }
                    });
                }
            }
        });
        deviceLoginDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialog) {
                if (deviceLoginDialog == dialog) {
                    deviceLoginDialog = null;
                    if (deviceLoginActive) {
                        cancelDeviceLogin();
                    }
                }
            }
        });
        deviceLoginDialog.show();
        startDevicePolling();
    }

    private void openDeviceBrowser() {
        if (pendingDeviceCode == null) {
            return;
        }
        String url = pendingDeviceCode.browserUrl();
        // Use an in-app WebView auth browser so Twitch's final redirect cannot launch the
        // official Twitch app through Android App Links / intent:// deep links.
        openInAppAuthDialog(url);
        if (deviceLoginDialog != null) {
            deviceLoginDialog.setMessage("Waiting for approval in the in-app browser...\n\nCode: "
                    + pendingDeviceCode.userCode + "\n\nApprove the login there; this dialog updates automatically.");
        }
    }

    private boolean isAuthInternalUrl(Uri uri) {
        if (uri == null || uri.getScheme() == null) {
            return false;
        }
        String scheme = uri.getScheme().toLowerCase(Locale.US);
        return "https".equals(scheme) || "about".equals(scheme);
    }

    private void ensureAuthDialog() {
        if (authDialog != null) {
            return;
        }
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(Color.BLACK);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setBackgroundColor(0xFF0E0E10);
        header.setPadding(UiKit.dpi(this, 6), UiKit.dpi(this, 4), UiKit.dpi(this, 6), UiKit.dpi(this, 4));

        TextView closeButton = new TextView(this);
        closeButton.setText("Close");
        closeButton.setTextColor(COLOR_TEXT);
        closeButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        closeButton.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        closeButton.setPadding(UiKit.dpi(this, 12), UiKit.dpi(this, 10), UiKit.dpi(this, 12), UiKit.dpi(this, 10));
        closeButton.setClickable(true);
        closeButton.setFocusable(true);
        closeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                closeAuthDialog();
            }
        });
        header.addView(closeButton, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView titleView = new TextView(this);
        titleView.setText("Log in with Twitch");
        titleView.setTextColor(COLOR_TEXT);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        titleView.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        titleView.setGravity(Gravity.CENTER);
        titleView.setSingleLine(true);
        header.addView(titleView, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView chromeButton = new TextView(this);
        chromeButton.setText("Chrome");
        chromeButton.setTextColor(accentColor);
        chromeButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        chromeButton.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        chromeButton.setPadding(UiKit.dpi(this, 12), UiKit.dpi(this, 10), UiKit.dpi(this, 12), UiKit.dpi(this, 10));
        chromeButton.setClickable(true);
        chromeButton.setFocusable(true);
        chromeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (pendingDeviceCode != null) {
                    openInBrowser(pendingDeviceCode.browserUrl());
                }
            }
        });
        header.addView(chromeButton, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        page.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        authWebView = new WebView(this);
        WebSettings ws = authWebView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setDatabaseEnabled(true);
        ws.setAllowFileAccess(false);
        ws.setAllowContentAccess(false);
        ws.setSaveFormData(false);
        ws.setSafeBrowsingEnabled(true);
        ws.setMediaPlaybackRequiresUserGesture(false);
        ws.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        ws.setSupportZoom(false);
        ws.setBuiltInZoomControls(false);
        ws.setDisplayZoomControls(false);
        ws.setTextZoom(100);
        ws.setUserAgentString(loginUserAgent);
        CookieManager authCookies = CookieManager.getInstance();
        authCookies.setAcceptCookie(true);
        authCookies.setAcceptThirdPartyCookies(authWebView, true);
        authWebView.setBackgroundColor(Color.BLACK);
        authWebView.setWebChromeClient(new WebChromeClient());
        authWebView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return !isAuthInternalUrl(request.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return !isAuthInternalUrl(Uri.parse(url));
            }
        });
        page.addView(authWebView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        dialog.setContentView(page);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface d) {
                authDialogUrl = "";
                if (authWebView != null) {
                    try {
                        authWebView.stopLoading();
                        authWebView.loadUrl("about:blank");
                    } catch (Exception ignored) {
                    }
                }
                hideSystemBarsNow();
            }
        });
        authDialog = dialog;
    }

    private void openInAppAuthDialog(String url) {
        try {
            ensureAuthDialog();
            authDialogUrl = url;
            if (authWebView != null) {
                authWebView.stopLoading();
                authWebView.getSettings().setUserAgentString(loginUserAgent);
                authWebView.loadUrl(url);
            }
            if (authDialog != null && !authDialog.isShowing()) {
                authDialog.show();
                Window w = authDialog.getWindow();
                if (w != null) {
                    w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                    w.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
                    w.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
                    w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
                    w.getDecorView().setSystemUiVisibility(
                            View.SYSTEM_UI_FLAG_FULLSCREEN
                                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                                    | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
                }
            }
            hideSystemBarsNow();
        } catch (Exception e) {
            if (!openInBrowser(url)) {
                Toast.makeText(this, "No browser available; using in-app login.", Toast.LENGTH_SHORT).show();
                cancelDeviceLogin();
                startLogin();
            }
        }
    }

    private void closeAuthDialog() {
        if (authDialog != null) {
            try {
                if (authDialog.isShowing()) {
                    authDialog.dismiss();
                }
            } catch (Exception ignored) {
            }
        }
    }

    private Intent buildBrowserTabIntent(String url) {
        Intent view = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        // Open as a Chrome Custom Tab so Twitch activation stays inside the browser tab
        // instead of being handed off to the official Twitch app by Android App Links.
        Bundle session = new Bundle();
        session.putBinder("android.support.customtabs.extra.SESSION", null);
        view.putExtras(session);
        view.putExtra("android.support.customtabs.extra.EXTRA_ENABLE_INSTANT_APPS", true);
        view.putExtra("android.support.customtabs.extra.TITLE_VISIBILITY", 1);
        view.putExtra("android.support.customtabs.extra.TOOLBAR_COLOR", Color.rgb(14, 14, 16));
        view.putExtra("android.support.customtabs.extra.SHARE_MENU_ITEM", false);
        // Explicitly keep server redirects and the initial navigation chain inside the tab so
        // the authorized twitch.tv redirect cannot be handed off to the official Twitch app.
        view.putExtra("android.support.customtabs.extra.SEND_TO_EXTERNAL_HANDLER", false);
        view.putExtra("androidx.browser.customtabs.extra.INITIAL_NAVIGATION_CAN_LEAVE_BROWSER", false);
        return view;
    }

    private boolean openInBrowser(String url) {
        Intent view = buildBrowserTabIntent(url);
        Intent chrome = new Intent(view);
        chrome.setPackage("com.android.chrome");
        try {
            startActivity(chrome);
            return true;
        } catch (Exception ignored) {
        }
        try {
            startActivity(view);
            return true;
        } catch (Exception ignored) {
        }
        try {
            Intent fallback = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            fallback.addCategory(Intent.CATEGORY_BROWSABLE);
            startActivity(fallback);
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    private void startDevicePolling() {
        stopDeviceLoginPolling();
        int interval = pendingDeviceCode != null ? Math.max(1, pendingDeviceCode.interval) : 5;
        scheduleDevicePoll(interval * 1000L);
    }

    private void stopDeviceLoginPolling() {
        if (devicePollTask != null) {
            mainHandler.removeCallbacks(devicePollTask);
            devicePollTask = null;
        }
        devicePolling = false;
    }

    private void scheduleDevicePoll(final long delayMs) {
        if (devicePollTask != null) {
            mainHandler.removeCallbacks(devicePollTask);
        }
        devicePollTask = new Runnable() {
            @Override
            public void run() {
                devicePollTask = null;
                if (!deviceLoginActive || pendingDeviceCode == null) {
                    return;
                }
                if (System.currentTimeMillis() > deviceLoginDeadlineMs) {
                    cancelDeviceLogin();
                    showDeviceLoginError("The login code expired. Please try again.");
                    return;
                }
                pollDeviceToken();
            }
        };
        mainHandler.postDelayed(devicePollTask, delayMs);
    }

    private void pollDeviceToken() {
        if (devicePolling || !deviceLoginActive || pendingDeviceCode == null) {
            return;
        }
        devicePolling = true;
        final DeviceAuthClient.DeviceCode code = pendingDeviceCode;
        io.execute(new Runnable() {
            @Override
            public void run() {
                final DeviceAuthClient.TokenResult result = DeviceAuthClient.pollToken(code);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        devicePolling = false;
                        if (!deviceLoginActive || pendingDeviceCode != code) {
                            return;
                        }
                        if (result != null && result.success) {
                            completeDeviceLogin(result);
                            return;
                        }
                        if (result != null && result.pending) {
                            if (result.interval > 0) {
                                code.interval = Math.max(code.interval, result.interval);
                            }
                            scheduleDevicePoll(Math.max(1, code.interval) * 1000L);
                            return;
                        }
                        cancelDeviceLogin();
                        showDeviceLoginError(result != null && result.error != null
                                ? result.error : "Twitch login failed. Please try again.");
                    }
                });
            }
        });
    }

    private void completeDeviceLogin(DeviceAuthClient.TokenResult result) {
        deviceLoginActive = false;
        pendingDeviceCode = null;
        stopDeviceLoginPolling();
        closeAuthDialog();
        AlertDialog dialog = deviceLoginDialog;
        deviceLoginDialog = null;
        if (dialog != null && dialog.isShowing()) {
            try {
                dialog.dismiss();
            } catch (Exception ignored) {
            }
        }
        applyOAuthLogin(result);
    }

    private void applyOAuthLogin(DeviceAuthClient.TokenResult result) {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        prefs.edit()
                .putString(PREF_OAUTH_TOKEN, result.accessToken)
                .putString(PREF_OAUTH_REFRESH, result.refreshToken == null ? "" : result.refreshToken)
                .putString(PREF_OAUTH_LOGIN, result.login == null ? "" : FollowsClient.sanitizeLogin(result.login))
                .putString(PREF_OAUTH_DISPLAY, result.displayName == null ? "" : result.displayName)
                .putString(PREF_OAUTH_USER_ID, result.userId == null ? "" : result.userId)
                .putLong(PREF_OAUTH_EXPIRES_AT, result.expiresAt)
                .apply();
        setAuthCookies(result.accessToken, result.login);
        lastAuthToken = null;
        loggedIn = false;
        if (landingMode) {
            landingSection = 0;
        } else {
            loadPlayerUrl();
        }
        refreshAuthAndContent();
        loadTwitchFollowedLogins();
        if (landingMode) {
            renderLandingPage();
        }
        Toast.makeText(this, "Logged in to Twitch", Toast.LENGTH_SHORT).show();
    }

    private void setAuthCookies(String token, String login) {
        try {
            if (token == null || token.isEmpty()) {
                return;
            }
            CookieManager cm = CookieManager.getInstance();
            String[] urls = new String[] {
                    "https://www.twitch.tv/", "https://player.twitch.tv/",
                    "https://twitch.tv/", "https://m.twitch.tv/"
            };
            String authValue = "auth-token=" + Uri.encode(token) + "; Path=/; Secure";
            String loginValue = login != null && !login.isEmpty()
                    ? "login=" + Uri.encode(login) + "; Path=/; Secure" : null;
            String authDomainValue = "auth-token=" + Uri.encode(token)
                    + "; Domain=.twitch.tv; Path=/; Secure";
            String loginDomainValue = login != null && !login.isEmpty()
                    ? "login=" + Uri.encode(login) + "; Domain=.twitch.tv; Path=/; Secure" : null;
            for (int i = 0; i < urls.length; i++) {
                cm.setCookie(urls[i], authValue);
                cm.setCookie(urls[i], authDomainValue);
                if (loginValue != null) {
                    cm.setCookie(urls[i], loginValue);
                    cm.setCookie(urls[i], loginDomainValue);
                }
            }
            cm.flush();
        } catch (Exception ignored) {
        }
    }

    private void clearOAuthSession() {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                .remove(PREF_OAUTH_TOKEN)
                .remove(PREF_OAUTH_REFRESH)
                .remove(PREF_OAUTH_LOGIN)
                .remove(PREF_OAUTH_DISPLAY)
                .remove(PREF_OAUTH_USER_ID)
                .remove(PREF_OAUTH_EXPIRES_AT)
                .apply();
        try {
            CookieManager cm = CookieManager.getInstance();
            String[] urls = new String[] {
                    "https://www.twitch.tv/", "https://player.twitch.tv/",
                    "https://twitch.tv/", "https://m.twitch.tv/"
            };
            for (int i = 0; i < urls.length; i++) {
                cm.setCookie(urls[i], "auth-token=; Path=/; Max-Age=0; Secure");
                cm.setCookie(urls[i], "login=; Path=/; Max-Age=0; Secure");
            }
            cm.flush();
        } catch (Exception ignored) {
        }
        lastAuthToken = null;
        loggedIn = false;
        refreshAuthAndContent();
    }

    private void refreshOAuthIfNeeded() {
        if (deviceLoginActive || oauthRefreshing) {
            return;
        }
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        final String token = prefs.getString(PREF_OAUTH_TOKEN, "");
        final String refresh = prefs.getString(PREF_OAUTH_REFRESH, "");
        long expiresAt = prefs.getLong(PREF_OAUTH_EXPIRES_AT, 0L);
        if (token.isEmpty() || refresh.isEmpty() || expiresAt <= 0L) {
            return;
        }
        if (System.currentTimeMillis() < expiresAt - 300000L) {
            return;
        }
        oauthRefreshing = true;
        io.execute(new Runnable() {
            @Override
            public void run() {
                final DeviceAuthClient.TokenResult result = DeviceAuthClient.refreshToken(refresh);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        oauthRefreshing = false;
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        if (result != null && result.success) {
                            SharedPreferences p = getSharedPreferences(PREFS, MODE_PRIVATE);
                            String newRefresh = result.refreshToken != null && !result.refreshToken.isEmpty()
                                    ? result.refreshToken : refresh;
                            p.edit()
                                    .putString(PREF_OAUTH_TOKEN, result.accessToken)
                                    .putString(PREF_OAUTH_REFRESH, newRefresh)
                                    .putLong(PREF_OAUTH_EXPIRES_AT, result.expiresAt)
                                    .apply();
                            String login = p.getString(PREF_OAUTH_LOGIN, "");
                            setAuthCookies(result.accessToken, login);
                            refreshAuthAndContent();
                        } else if (result != null && result.sessionExpired) {
                            clearOAuthSession();
                        }
                    }
                });
            }
        });
    }

    private void cancelDeviceLogin() {
        deviceLoginActive = false;
        pendingDeviceCode = null;
        stopDeviceLoginPolling();
        closeAuthDialog();
        AlertDialog dialog = deviceLoginDialog;
        deviceLoginDialog = null;
        if (dialog != null) {
            try {
                if (dialog.isShowing()) {
                    dialog.dismiss();
                }
            } catch (Exception ignored) {
            }
        }
    }

    private void showDeviceLoginError(String message) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Twitch login")
                .setMessage(message)
                .setPositiveButton("Try again", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        startDeviceLogin();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void copyToClipboard(String text) {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Twitch login code", text));
            }
        } catch (Exception ignored) {
        }
    }

    // ---------------- login flow ----------------
    private void cancelPendingLoginFinish() {
        if (pendingLoginFinish != null) {
            mainHandler.removeCallbacks(pendingLoginFinish);
            pendingLoginFinish = null;
        }
        loginFinishScheduled = false;
    }

    private void cancelLoginPolling() {
        if (loginPollTask != null) {
            mainHandler.removeCallbacks(loginPollTask);
            loginPollTask = null;
        }
    }

    private void startLoginPolling() {
        cancelLoginPolling();
        loginPollTask = new Runnable() {
            @Override
            public void run() {
                if (!loginMode) {
                    return;
                }
                FollowsClient.Auth current = readAuth();
                if (current.isLoggedIn() && (preLoginAuthToken == null || !preLoginAuthToken.equals(current.token))) {
                    finishLogin();
                    return;
                }
                mainHandler.postDelayed(this, 1500L);
            }
        };
        mainHandler.postDelayed(loginPollTask, 1500L);
    }

    private void startLogin() {
        if (loginMode) {
            return;
        }
        closePanels();
        cancelPendingLoginFinish();
        cancelLoginPolling();
        loginMode = true;
        preLoginAuthToken = readAuth().token;
        errorOverlay.setVisibility(View.GONE);
        loginBar.setVisibility(View.VISIBLE);
        pillBar.setVisibility(View.GONE);
        chatPanel.setVisibility(View.GONE);
        followingPanel.setVisibility(View.GONE);
        compactBar.setVisibility(View.GONE);
        outsideCloser.setVisibility(View.GONE);
        if (lastRootWidth > 0 && lastRootHeight > 0) {
            applyMetrics(lastRootWidth, lastRootHeight);
        }
        // Twitch's login page checks browser support and rejects a desktop UA on Android when
        // client hints report Android. Use a current Chrome-on-Android UA without WebView markers
        // for the login flow so user-agent and client hints agree.
        webView.getSettings().setUserAgentString(loginUserAgent);
        webView.loadUrl(LOGIN_URL);
        startLoginPolling();
    }

    private void handleLoginPageFinished(String url) {
        if (url == null) {
            return;
        }
        Uri uri = Uri.parse(url);
        String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.US);
        String path = uri.getPath() == null ? "" : uri.getPath();
        boolean twitchHost = host.equals("www.twitch.tv") || host.equals("twitch.tv");
        boolean home = path.isEmpty() || path.equals("/");
        if (twitchHost && home && !loginFinishScheduled) {
            loginFinishScheduled = true;
            pendingLoginFinish = new Runnable() {
                @Override
                public void run() {
                    pendingLoginFinish = null;
                    loginFinishScheduled = false;
                    if (loginMode) {
                        finishLogin();
                    }
                }
            };
            mainHandler.postDelayed(pendingLoginFinish, 1400L);
        }
    }

    private void finishLogin() {
        if (!loginMode) {
            return;
        }
        cancelPendingLoginFinish();
        cancelLoginPolling();
        preLoginAuthToken = null;
        loginMode = false;
        loginBar.setVisibility(View.GONE);
        errorOverlay.setVisibility(View.GONE);
        try {
            CookieManager.getInstance().flush();
        } catch (Exception ignored) {
        }
        if (lastRootWidth > 0 && lastRootHeight > 0) {
            applyMetrics(lastRootWidth, lastRootHeight);
        }
        updateOverlayVisibility();
        if (!landingMode) {
            loadPlayerUrl();
        }
        refreshAuthAndContent();
        if (landingMode) {
            renderLandingPage();
        }
    }

    // ---------------- lifecycle ----------------
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (deviceLoginActive && pendingDeviceCode != null) {
            outState.putBoolean(STATE_DEVICE_ACTIVE, true);
            outState.putString(STATE_DEVICE_CODE, pendingDeviceCode.deviceCode);
            outState.putString(STATE_DEVICE_USER, pendingDeviceCode.userCode);
            outState.putString(STATE_DEVICE_URI, pendingDeviceCode.verificationUri);
            outState.putInt(STATE_DEVICE_INTERVAL, pendingDeviceCode.interval);
            outState.putLong(STATE_DEVICE_DEADLINE, deviceLoginDeadlineMs);
        }
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        int action = ev.getActionMasked();
        if (inAppPipMode) {
            float rx = ev.getRawX();
            float ry = ev.getRawY();
            if (action == MotionEvent.ACTION_DOWN) {
                pipDragTracking = false;
                pipDragMoved = false;
                if (isPointInView(inAppPipClose, rx, ry)) {
                    closeInAppPipWindow();
                    return true;
                }
                if (isPointInView(webView, rx, ry)) {
                    int w = lastRootWidth > 0 ? lastRootWidth : root.getWidth();
                    int h = lastRootHeight > 0 ? lastRootHeight : root.getHeight();
                    RectF cur = getMiniPipRect(w, h);
                    pipDragTracking = true;
                    pipDragMoved = false;
                    pipDragStartRawX = rx;
                    pipDragStartRawY = ry;
                    pipDragStartLeft = cur.left;
                    pipDragStartTop = cur.top;
                    return true;
                }
            } else if (pipDragTracking) {
                if (action == MotionEvent.ACTION_MOVE) {
                    float dx = rx - pipDragStartRawX;
                    float dy = ry - pipDragStartRawY;
                    int slop = ViewConfiguration.get(this).getScaledTouchSlop();
                    if (!pipDragMoved && Math.hypot(dx, dy) > slop) {
                        pipDragMoved = true;
                    }
                    if (pipDragMoved) {
                        int w = lastRootWidth > 0 ? lastRootWidth : root.getWidth();
                        int h = lastRootHeight > 0 ? lastRootHeight : root.getHeight();
                        RectF cur = getMiniPipRect(w, h);
                        float miniW = cur.width();
                        float miniH = cur.height();
                        float newLeft = Math.max(0f, Math.min(w - miniW, pipDragStartLeft + dx));
                        float newTop = Math.max(0f, Math.min(h - miniH, pipDragStartTop + dy));
                        inAppPipCustomLeft = newLeft;
                        inAppPipCustomTop = newTop;
                        RectF moved = getMiniPipRect(w, h);
                        applyRectLayout(webView, moved);
                        positionInAppPipClose(moved);
                    }
                    return true;
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    boolean wasMoved = pipDragMoved;
                    pipDragTracking = false;
                    pipDragMoved = false;
                    if (action == MotionEvent.ACTION_UP && !wasMoved) {
                        exitInAppPipToStream();
                    }
                    return true;
                }
            }
            return super.dispatchTouchEvent(ev);
        }
        boolean allowed = !landingMode && !settingsPageOpen && !pipMode && !loginMode
                && deviceLoginDialog == null
                && (errorOverlay == null || errorOverlay.getVisibility() != View.VISIBLE);
        if (action == MotionEvent.ACTION_DOWN) {
            long now = SystemClock.uptimeMillis();
            float rawX = ev.getRawX();
            float rawY = ev.getRawY();
            boolean inComposer = isPointInView(compactBar, rawX, rawY);
            boolean inPanel;
            if (!landscape) {
                inPanel = hiddenMode == 0 && panelWidthPx > 0 && rawY >= panelTopMarginPx;
            } else {
                float seamX = lastRootWidth - panelMarginEndPx - panelWidthPx;
                inPanel = hiddenMode == 0 && panelWidthPx > 0 && lastRootWidth > 0
                        && rawX >= seamX - UiKit.dpi(this, 16);
            }
            boolean onResizeGrip = landscape && hiddenMode == 0 && panelWidthPx > 0 && lastRootWidth > 0
                    && rawX >= (lastRootWidth - panelMarginEndPx - panelWidthPx) - UiKit.dpi(this, 32)
                    && rawX <= (lastRootWidth - panelMarginEndPx - panelWidthPx) + UiKit.dpi(this, 32);
            // Vertical swipes switch Following <-> Chat only (hiddenMode 0). Horizontal swipes:
            // panel view swipe-right -> fullscreen blurred bars; fullscreen swipe-left -> Chat.
            // The zoomed-in cover mode is never part of the swipe cycle.
            boolean swipeModeAllowed = hiddenMode == 0 || hiddenMode == 1;
            swipeTracking = allowed && swipeModeAllowed && !inComposer && !onResizeGrip && !inPanel;
            swipeGestureConsuming = false;
            swipeStartInPanel = inPanel;
            if (swipeTracking) {
                swipeStartX = rawX;
                swipeStartY = rawY;
                swipeStartTime = now;
            }
            // Two-finger pinch is only active in the fullscreen/stretched video modes:
            // zoom in (fullscreen only) -> stretched view; zoom out (stretched only) -> fullscreen.
            videoPinchTracking = allowed && landscape && !inComposer && !inPanel && !onResizeGrip
                    && (hiddenMode == 1 || hiddenMode == 2);
            videoPinchConsuming = false;
            videoPinchTriggered = false;
            videoPinchProgress = 1f;
            if (videoPinchTracking && videoScaleDetector != null) {
                videoScaleDetector.onTouchEvent(ev);
            }
            speechLongPressDown = false;
            speechLongPressTriggered = false;
            speechGestureConsuming = false;
            speechGuardPreArmed = false;
            speechDownTime = ev.getDownTime();
            if (speechLongPressRunnable != null) {
                mainHandler.removeCallbacks(speechLongPressRunnable);
            }
            if (speechPreArmRunnable != null) {
                mainHandler.removeCallbacks(speechPreArmRunnable);
            }
            boolean portraitChatSpeech = !landscape && hiddenMode == 0 && chatOpen
                    && chatPanel != null && chatPanel.getVisibility() == View.VISIBLE;
            boolean onVideoForSpeech = allowed && (landscape || portraitChatSpeech)
                    && !isSpeechUiActive() && !inComposer && !inPanel && !onResizeGrip
                    && (landscape ? rawY < lastRootHeight - UiKit.dpi(this, 90)
                            : (panelTopMarginPx <= 0 || rawY < panelTopMarginPx));
            if (onVideoForSpeech) {
                speechLongPressDown = true;
                speechDownX = rawX;
                speechDownY = rawY;
                if (speechPreArmRunnable != null) {
                    mainHandler.postDelayed(speechPreArmRunnable, 220L);
                }
                if (speechLongPressRunnable != null) {
                    mainHandler.postDelayed(speechLongPressRunnable, 450L);
                }
            }
        } else {
            if (action == MotionEvent.ACTION_MOVE) {
                if (speechLongPressDown && !speechLongPressTriggered) {
                    float sdx = ev.getRawX() - speechDownX;
                    float sdy = ev.getRawY() - speechDownY;
                    if (ev.getPointerCount() > 1
                            || Math.hypot(sdx, sdy) > UiKit.dpi(this, 24)) {
                        speechLongPressDown = false;
                        if (speechLongPressRunnable != null) {
                            mainHandler.removeCallbacks(speechLongPressRunnable);
                        }
                        if (speechPreArmRunnable != null) {
                            mainHandler.removeCallbacks(speechPreArmRunnable);
                        }
                        if (speechGuardPreArmed) {
                            speechGuardPreArmed = false;
                            stopKeepVideoPlayingForSpeech();
                        }
                    }
                }
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                speechLongPressDown = false;
                if (speechLongPressRunnable != null) {
                    mainHandler.removeCallbacks(speechLongPressRunnable);
                }
                if (speechPreArmRunnable != null) {
                    mainHandler.removeCallbacks(speechPreArmRunnable);
                }
                if (speechGuardPreArmed && !speechLongPressTriggered) {
                    speechGuardPreArmed = false;
                    stopKeepVideoPlayingForSpeech();
                }
                if (speechLongPressTriggered) {
                    speechLongPressTriggered = false;
                    speechFingerDown = false;
                    stopSpeechListening();
                }
                if (speechGestureConsuming) {
                    speechGestureConsuming = false;
                    return true;
                }
            }
            if (action == MotionEvent.ACTION_MOVE && swipeTracking && !swipeGestureConsuming
                    && ev.getPointerCount() == 1) {
                float sdx = ev.getRawX() - swipeStartX;
                float sdy = ev.getRawY() - swipeStartY;
                if (Math.hypot(sdx, sdy) > UiKit.dpi(this, 20)) {
                    swipeGestureConsuming = true;
                    if (speechLongPressDown) {
                        speechLongPressDown = false;
                        if (speechLongPressRunnable != null) {
                            mainHandler.removeCallbacks(speechLongPressRunnable);
                        }
                        if (speechPreArmRunnable != null) {
                            mainHandler.removeCallbacks(speechPreArmRunnable);
                        }
                        if (speechGuardPreArmed) {
                            speechGuardPreArmed = false;
                            stopKeepVideoPlayingForSpeech();
                        }
                    }
                    setSwipeGestureActive(true);
                    swipeControlsHidden = true;
                    try {
                        MotionEvent cancel = MotionEvent.obtain(ev);
                        cancel.setAction(MotionEvent.ACTION_CANCEL);
                        super.dispatchTouchEvent(cancel);
                        cancel.recycle();
                    } catch (Exception ignored) {
                    }
                    return true;
                }
            }
            if (action == MotionEvent.ACTION_MOVE && swipeGestureConsuming) {
                return true;
            }
            if (videoPinchTracking && videoScaleDetector != null) {
                videoScaleDetector.onTouchEvent(ev);
                boolean multiTouch = ev.getPointerCount() > 1 || videoPinchConsuming;
                if (multiTouch) {
                    if (!videoPinchConsuming) {
                        videoPinchConsuming = true;
                        swipeTracking = false;
                        try {
                            MotionEvent cancel = MotionEvent.obtain(ev);
                            cancel.setAction(MotionEvent.ACTION_CANCEL);
                            super.dispatchTouchEvent(cancel);
                            cancel.recycle();
                        } catch (Exception ignored) {
                        }
                    }
                    if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                        videoPinchTracking = false;
                        videoPinchConsuming = false;
                    }
                    return true;
                }
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    videoPinchTracking = false;
                    videoPinchConsuming = false;
                }
            }
            if (action == MotionEvent.ACTION_UP) {
                if (swipeTracking) {
                    float dx = ev.getRawX() - swipeStartX;
                    float dy = ev.getRawY() - swipeStartY;
                    long dt = SystemClock.uptimeMillis() - swipeStartTime;
                    swipeTracking = false;
                    float adx = Math.abs(dx);
                    float ady = Math.abs(dy);
                    float threshold = UiKit.dpi(this, 60);
                    if (allowed && dt < 800L) {
                        if (hiddenMode == 1 && adx >= threshold && adx > ady * 1.4f && dx < 0) {
                            // In fullscreen with blurred bars, swiping left returns to the panel
                            // that was active before entering fullscreen (Following or Chat).
                            showLastActivePanel();
                        } else if (hiddenMode == 0 && landscape
                                && adx >= threshold && adx > ady * 1.4f && dx > 0) {
                            // In landscape panel view (Chat or Following active), swipe right enters
                            // fullscreen with blurred bars.
                            fitVideo();
                        } else if (hiddenMode == 0
                                && ady >= threshold && ady > adx * 1.4f && !swipeStartInPanel) {
                            if (!landscape && dy > 0) {
                                // Swipe down on the portrait video box minimizes it to an in-app
                                // PiP player over the landing page.
                                enterInAppPip();
                                return true;
                            }
                            // Swipe up/down switches between Following and Chat; fullscreen is
                            // not part of this rotation and vertical swipes are disabled in fullscreen.
                            cyclePanels();
                        }
                    }
                }
            } else if (action == MotionEvent.ACTION_CANCEL) {
                swipeTracking = false;
                if (swipeGestureConsuming) {
                    swipeGestureConsuming = false;
                    setSwipeGestureActive(false);
                    swipeControlsHidden = false;
                    return true;
                }
            }
            if (action == MotionEvent.ACTION_UP && swipeGestureConsuming) {
                swipeGestureConsuming = false;
                // Keep the player overlay/buttons hidden after a swipe until the next tap.
                return true;
            }
            if (action == MotionEvent.ACTION_UP && swipeControlsHidden) {
                // The next non-swipe touch (tap) restores normal video-pane controls.
                swipeControlsHidden = false;
                setSwipeGestureActive(false);
            }
        }
        if (speechGestureConsuming) {
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                speechGestureConsuming = false;
            }
            return true;
        }
        if (isSpeechUiActive() && !isPointInView(speechContainer, ev.getRawX(), ev.getRawY())) {
            boolean panelSide = false;
            if (landscape && hiddenMode == 0 && panelWidthPx > 0 && lastRootWidth > 0) {
                float seamX = lastRootWidth - panelMarginEndPx - panelWidthPx;
                panelSide = ev.getRawX() >= seamX - UiKit.dpi(this, 16);
            }
            boolean composer = isPointInView(compactBar, ev.getRawX(), ev.getRawY());
            if (!panelSide && !composer) {
                return true;
            }
        }
        return super.dispatchTouchEvent(ev);
    }

    private void cancelWebViewTouchForSpeech() {
        try {
            long now = SystemClock.uptimeMillis();
            MotionEvent cancel = MotionEvent.obtain(speechDownTime, now,
                    MotionEvent.ACTION_CANCEL, speechDownX, speechDownY, 0);
            super.dispatchTouchEvent(cancel);
            cancel.recycle();
        } catch (Exception ignored) {
        }
    }

    private void updateMaximizedMode() {
        if (webView == null || loginMode) {
            return;
        }
        String js = "(function(){try{if(document.documentElement){"
                + "document.documentElement.classList.toggle('ptp-maximized', " + (hiddenMode == 2 ? "true" : "false") + ");"
                + "document.documentElement.classList.toggle('ptp-fit', " + (hiddenMode == 1 ? "true" : "false") + ");"
                + "}}catch(e){}})();";
        try {
            webView.evaluateJavascript(js, null);
        } catch (Exception ignored) {
        }
    }

    private void cyclePanels() {
        if (loginMode || hiddenMode != 0) {
            return;
        }
        // Swipe up/down only rotates between Following and Chat in both orientations.
        if (chatOpen) {
            openFollowingPanel();
        } else {
            openChatPanel();
        }
    }

    private void cyclePanelsBackward() {
        cyclePanels();
    }

    private void fitVideo() {
        if (loginMode || !landscape) {
            return;
        }
        hiddenMode = 1;
        chatOpen = false;
        followingOpen = false;
        compactInput.clearFocus();
        UiKit.hideKeyboard(this, compactInput);
        updateOverlayVisibility();
    }

    private void maximizeVideo() {
        if (loginMode || !landscape) {
            return;
        }
        hiddenMode = 2;
        chatOpen = false;
        followingOpen = false;
        compactInput.clearFocus();
        UiKit.hideKeyboard(this, compactInput);
        updateOverlayVisibility();
    }

    private void toggleFit() {
        if (loginMode || !landscape) {
            return;
        }
        if (hiddenMode == 1) {
            showLastActivePanel();
        } else {
            fitVideo();
        }
    }

    private void toggleMaximized() {
        if (loginMode || !landscape) {
            return;
        }
        if (hiddenMode == 2) {
            showLastActivePanel();
        } else {
            maximizeVideo();
        }
    }

    private void showLastActivePanel() {
        hiddenMode = 0;
        String last = getSharedPreferences(PREFS, MODE_PRIVATE).getString(PREF_ACTIVE_PANEL, "chat");
        if ("following".equalsIgnoreCase(last)) {
            openFollowingPanel();
        } else {
            openChatPanel();
        }
    }

    private boolean isPointInView(View view, float rawX, float rawY) {
        if (view == null || view.getVisibility() != View.VISIBLE) {
            return false;
        }
        int[] loc = new int[2];
        view.getLocationOnScreen(loc);
        return rawX >= loc[0] && rawX <= loc[0] + view.getWidth()
                && rawY >= loc[1] && rawY <= loc[1] + view.getHeight();
    }

    @Override
    public void onBackPressed() {
        if (clipOverlayOpen) {
            closeClipOverlay();
            return;
        }
        if (settingsPageOpen) {
            hideSettingsPage();
            return;
        }
        if (inAppPipMode) {
            exitInAppPipToStream();
            return;
        }
        if (landingMode) {
            super.onBackPressed();
            return;
        }
        if (speechContainer != null && speechContainer.getVisibility() == View.VISIBLE) {
            hideSpeechOverlay();
            return;
        }
        if (loginMode) {
            finishLogin();
            return;
        }
        if (emotePickerOpen) {
            hideEmotePicker();
            return;
        }
        if (landscape && (chatOpen || followingOpen)) {
            closePanels();
            return;
        }
        if (compactInput.hasFocus()) {
            compactInput.clearFocus();
            UiKit.hideKeyboard(this, compactInput);
            return;
        }
        showLandingPage();
    }

    @Override
    protected void onResume() {
        super.onResume();
        performanceTestRunning = false;
        appInBackground = false;
        setBackgroundPlayGuard(false);
        enterImmersive();
        if (imeInsetPx > 0 || isSpeechUiActive()) {
            startImmersiveKeeper();
        }
        updateAutoRotatePolicy();
        if (webView != null && !landingMode) {
            webView.onResume();
            resetVideoPaneButtonsJs();
            applyStreamBlurSettingsJs();
        }
        if (clipWebView != null && clipOverlayOpen) {
            clipWebView.onResume();
        }
        if (!landingMode) {
            updateNetworkVideoPolicy();
            updatePortraitStreamBar();
            updateChatPausedButton();
            updateVideoBlockedOverlayVisibility();
            updateStreamUptimeLabel();
        }
        syncIntegrationPrefs();
        refreshOAuthIfNeeded();
        updatePipParams();
    }

    @Override
    protected void onUserLeaveHint() {
        super.onUserLeaveHint();
        if (performanceTestRunning || pipMode || pipRequested) {
            return;
        }
        if (pipOnMinimizeEnabled) {
            enterPipForMinimize();
        }
    }

    @Override
    protected void onPause() {
        stopImmersiveKeeper();
        appInBackground = true;
        speechLongPressDown = false;
        speechLongPressTriggered = false;
        if (speechLongPressRunnable != null) {
            mainHandler.removeCallbacks(speechLongPressRunnable);
        }
        if (speechPreArmRunnable != null) {
            mainHandler.removeCallbacks(speechPreArmRunnable);
        }
        if (speechGuardPreArmed) {
            speechGuardPreArmed = false;
            stopKeepVideoPlayingForSpeech();
        }
        stopSpeechListening();
        if (performanceTestRunning) {
            // Stop/pause the stream so it cannot consume resources during the TestUFO run.
            setBackgroundPlayGuard(false);
            if (webView != null) {
                webView.onPause();
            }
        } else if (pipMode || pipRequested) {
            // Keep the WebView playing in the PiP window even if background play is disabled.
            setBackgroundPlayGuard(false);
        } else if (!landingMode && !loginMode && backgroundPlayEnabled) {
            startPlaybackService();
            // Keep the WebView running and resume Twitch's player if it pauses on screen lock.
            setBackgroundPlayGuard(true);
        } else {
            setBackgroundPlayGuard(false);
            if (webView != null) {
                webView.onPause();
            }
        }
        if (clipWebView != null && clipOverlayOpen) {
            clipWebView.onPause();
        }
        try {
            CookieManager.getInstance().flush();
        } catch (Exception ignored) {
        }
        super.onPause();
    }

    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        if (level >= TRIM_MEMORY_UI_HIDDEN && imageLoader != null) {
            imageLoader.trimMemory();
        }
    }

    @Override
    protected void onDestroy() {
        if (rotationObserver != null) {
            try {
                getContentResolver().unregisterContentObserver(rotationObserver);
            } catch (Exception ignored) {
            }
            rotationObserver = null;
        }
        stopPlaybackService();
        if (networkCallback != null) {
            try {
                ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
                if (cm != null) {
                    cm.unregisterNetworkCallback(networkCallback);
                }
            } catch (Exception ignored) {
            }
            networkCallback = null;
        }
        if (speechRecognizer != null) {
            try {
                speechRecognizer.destroy();
            } catch (Exception ignored) {
            }
            speechRecognizer = null;
        }
        cancelDeviceLogin();
        mainHandler.removeCallbacksAndMessages(null);
        if (spectrumHint != null) {
            spectrumHint.animate().cancel();
        }
        if (panelDragHint != null) {
            hidePanelDragHint();
        }
        if (landscapeSwipeHint != null) {
            hideLandscapeSwipeHint();
        }
        if (portraitSwipeHint != null) {
            hidePortraitSwipeHint();
        }
        if (speechBorderView != null) {
            try {
                speechBorderView.setAnimating(false);
            } catch (Exception ignored) {
            }
        }
        io.shutdownNow();
        if (chatClient != null) {
            chatClient.close();
        }
        if (imageLoader != null) {
            imageLoader.shutdown();
        }
        if (webView != null) {
            try {
                webView.loadUrl("about:blank");
                webView.destroy();
            } catch (Exception ignored) {
            }
        }
        if (clipWebView != null) {
            try {
                clipWebView.loadUrl("about:blank");
                clipWebView.destroy();
            } catch (Exception ignored) {
            }
            clipWebView = null;
        }
        closeAuthDialog();
        if (authWebView != null) {
            try {
                authWebView.loadUrl("about:blank");
                authWebView.destroy();
            } catch (Exception ignored) {
            }
            authWebView = null;
        }
        if (authDialog != null) {
            try {
                authDialog.dismiss();
            } catch (Exception ignored) {
            }
            authDialog = null;
        }
        super.onDestroy();
    }

    @Override
    public void onPictureInPictureModeChanged(boolean isInPictureInPictureMode, Configuration newConfig) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig);
        pipMode = isInPictureInPictureMode;
        pipRequested = false;
        updateVideoCornerMask(0, 0);
        if (pipMode) {
            hiddenMode = 0;
            if (landingMode) {
                // Whole app in PiP: keep the landing page (and in-app mini player) visible.
                hideSpeechOverlay();
                if (landingPage != null) {
                    landingPage.setVisibility(View.VISIBLE);
                    landingPage.bringToFront();
                }
                if (inAppPipMode) {
                    layoutInAppPip(lastRootWidth > 0 ? lastRootWidth : root.getWidth(),
                            lastRootHeight > 0 ? lastRootHeight : root.getHeight());
                }
            } else {
                hideBarsForPip();
                if (webView != null) {
                    FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) webView.getLayoutParams();
                    lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                    lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
                    lp.topMargin = 0;
                    lp.bottomMargin = 0;
                    lp.gravity = Gravity.TOP | Gravity.START;
                    webView.setLayoutParams(lp);
                    webView.onResume();
                }
            }
        } else {
            if (!landingMode) {
                updateOverlayVisibility();
                updatePortraitStreamBar();
                updateChatPausedButton();
                updateVideoBlockedOverlayVisibility();
                root.post(new Runnable() {
                    @Override
                    public void run() {
                        if (!landingMode && root != null && root.getWidth() > 0 && root.getHeight() > 0) {
                            lastRootWidth = root.getWidth();
                            lastRootHeight = root.getHeight();
                            applyMetrics(lastRootWidth, lastRootHeight);
                        }
                    }
                });
            } else if (landingPage != null) {
                landingPage.setVisibility(View.VISIBLE);
                landingPage.bringToFront();
                if (inAppPipMode) {
                    layoutInAppPip(lastRootWidth > 0 ? lastRootWidth : root.getWidth(),
                            lastRootHeight > 0 ? lastRootHeight : root.getHeight());
                }
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_SPEECH_PERMISSION) {
            boolean granted = grantResults != null && grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED;
            speechPermissionPending = false;
            if (granted) {
                if (isSpeechAllowedNow() && !landingMode && !speechListening) {
                    speechLongPressTriggered = true;
                    startSpeechListening();
                }
            } else {
                speechLongPressTriggered = false;
                Toast.makeText(this, "Microphone permission is needed for speech to text.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // ---------------- speech to text (landscape long press) ----------------
    private void setupSpeechOverlay() {
        speechContainer = new FrameLayout(this);
        speechContainer.setVisibility(View.GONE);
        speechContainer.setElevation(UiKit.dp(this, 60));
        speechContainer.setClickable(true);

        speechBorderView = new ColorfulBorderView(this);
        speechBorderView.setBorderOnly(true);
        // Theme background (footer colour); only the animated accent border is drawn on top.
        speechBorderView.setBackground(UiKit.roundBg(0xFF0E0E10, 30f, 0, 0, this));
        speechContainer.addView(speechBorderView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        // Wrap the content tightly; the bubble height follows the text/buttons (50% larger).
        int hPad = UiKit.dpi(this, 21);
        int vPad = UiKit.dpi(this, 9);
        row.setPadding(hPad, vPad, UiKit.dpi(this, 12), vPad);

        speechOverlay = new TextView(this);
        speechOverlay.setText("Listening...");
        speechOverlay.setTextColor(Color.WHITE);
        speechOverlay.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19.5f);
        speechOverlay.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        speechOverlay.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        speechOverlay.setLineSpacing(0f, 1.08f);
        speechOverlay.setMaxWidth(UiKit.dpi(this, 375));
        row.addView(speechOverlay);

        speechSendButton = new TextView(this);
        speechSendButton.setText("Send");
        speechSendButton.setTextColor(Color.WHITE);
        speechSendButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17.25f);
        speechSendButton.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        speechSendButton.setGravity(Gravity.CENTER);
        speechSendButton.setSingleLine(true);
        speechSendButton.setMaxLines(1);
        speechSendButton.setPadding(UiKit.dpi(this, 12), UiKit.dpi(this, 6), UiKit.dpi(this, 12), UiKit.dpi(this, 6));
        speechSendButton.setBackground(UiKit.roundBg(accentColor, 20f, 0, 0, this));
        speechSendButton.setClickable(true);
        speechSendButton.setFocusable(true);
        speechSendButton.setVisibility(View.GONE);
        LinearLayout.LayoutParams sendLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sendLp.leftMargin = UiKit.dpi(this, 8);
        row.addView(speechSendButton, sendLp);
        speechSendButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendSpeechMessage();
            }
        });

        speechUndoButton = new TextView(this);
        speechUndoButton.setText("Undo");
        speechUndoButton.setTextColor(Color.WHITE);
        speechUndoButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17.25f);
        speechUndoButton.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        speechUndoButton.setGravity(Gravity.CENTER);
        speechUndoButton.setSingleLine(true);
        speechUndoButton.setMaxLines(1);
        speechUndoButton.setPadding(UiKit.dpi(this, 12), UiKit.dpi(this, 6), UiKit.dpi(this, 12), UiKit.dpi(this, 6));
        speechUndoButton.setBackground(UiKit.roundBg(accentColor, 20f, 0, 0, this));
        speechUndoButton.setClickable(true);
        speechUndoButton.setFocusable(true);
        speechUndoButton.setVisibility(View.GONE);
        LinearLayout.LayoutParams undoLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        undoLp.leftMargin = UiKit.dpi(this, 6);
        row.addView(speechUndoButton, undoLp);
        speechUndoButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideSpeechOverlay();
            }
        });
        speechBorderView.addView(row, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        lp.leftMargin = UiKit.dpi(this, 14);
        lp.rightMargin = UiKit.dpi(this, 14);
        lp.bottomMargin = UiKit.dpi(this, 24);
        root.addView(speechContainer, lp);
        speechPreArmRunnable = new Runnable() {
            @Override
            public void run() {
                if (!speechLongPressDown || speechLongPressTriggered) {
                    return;
                }
                if (!isSpeechAllowedNow()) {
                    return;
                }
                speechGuardPreArmed = true;
                startKeepVideoPlayingForSpeech();
            }
        };
        speechLongPressRunnable = new Runnable() {
            @Override
            public void run() {
                if (!speechLongPressDown || speechLongPressTriggered) {
                    return;
                }
                if (!isSpeechAllowedNow()) {
                    return;
                }
                speechLongPressTriggered = true;
                speechGuardPreArmed = false;
                speechFingerDown = true;
                speechGestureConsuming = true;
                swipeTracking = false;
                cancelWebViewTouchForSpeech();
                startSpeechListening();
            }
        };
    }

    private void updateSpeechBorderAnimation() {
        if (speechBorderView != null) {
            speechBorderView.setAnimating(speechListening);
        }
    }

    private void updateSpeechButtonsVisibility() {
        boolean show = !speechListening && !speechFingerDown && speechResultText != null
                && !speechResultText.trim().isEmpty();
        if (speechSendButton != null) {
            speechSendButton.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        if (speechUndoButton != null) {
            speechUndoButton.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        updateSpeechContainerPosition();
    }

    private void updateSpeechContainerPosition() {
        if (speechContainer == null) {
            return;
        }
        int margin = UiKit.dpi(this, 14);
        float dx = 0f;
        float dy = 0f;
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) speechContainer.getLayoutParams();
        if (lp == null) {
            return;
        }
        lp.width = ViewGroup.LayoutParams.WRAP_CONTENT;
        lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        lp.leftMargin = margin;
        lp.rightMargin = margin;
        lp.topMargin = 0;
        lp.bottomMargin = 0;
        // Speech bubble sits in the middle of the screen.
        lp.gravity = Gravity.CENTER;
        // Reserve room for the row padding, container margins and Send/Undo buttons so the
        // text wraps instead of squeezing the buttons (Send/Undo stay single-line and visible
        // in portrait as well as landscape).
        int chromeReserve = UiKit.dpi(this, 200);
        if (landscape && hiddenMode == 0 && panelWidthPx > 0 && lastRootWidth > 0) {
            // Keep it centered over the visible video area when Chat/Following is active by
            // shifting left half the panel width (symmetric margins keep gravity centering).
            dx = -panelWidthPx / 2f;
            int videoW = Math.max(UiKit.dpi(this, 160), lastRootWidth - panelWidthPx);
            speechOverlay.setMaxWidth(Math.max(UiKit.dpi(this, 80), videoW - chromeReserve));
        } else if (!landscape) {
            int rootW = lastRootWidth > 0 ? lastRootWidth : root.getWidth();
            int rootH = lastRootHeight > 0 ? lastRootHeight : root.getHeight();
            speechOverlay.setMaxWidth(Math.max(UiKit.dpi(this, 80),
                    rootW - margin * 2 - chromeReserve));
            // Portrait: center the bubble over the video rendering screen rather than the
            // whole screen.
            if (rootW > 0 && rootH > 0) {
                int headerH = portraitHeaderHeightPx();
                int videoH = Math.max(UiKit.dpi(this, 120),
                        Math.min(rootH - headerH, Math.round(rootW * 9f / 16f)));
                float videoCenterY = headerH + videoH / 2f;
                dy = videoCenterY - rootH / 2f;
            }
        } else {
            int rootW = lastRootWidth > 0 ? lastRootWidth : root.getWidth();
            speechOverlay.setMaxWidth(Math.max(UiKit.dpi(this, 80), rootW - chromeReserve));
        }
        speechContainer.setLayoutParams(lp);
        speechContainer.setTranslationX(dx);
        speechContainer.setTranslationY(dy);
    }

    private void showSpeechOverlay(String text) {
        if (speechContainer == null || speechOverlay == null) {
            return;
        }
        String clean = text == null ? "" : text.trim();
        boolean generated = !clean.isEmpty() && speechResultText != null
                && !speechResultText.isEmpty() && clean.equals(speechResultText);
        speechOverlay.setTextSize(TypedValue.COMPLEX_UNIT_SP, generated ? 16f : 19.5f);
        speechOverlay.setText(clean.isEmpty() ? "Listening..." : clean);
        updateSpeechContainerPosition();
        speechContainer.setVisibility(View.VISIBLE);
        speechContainer.bringToFront();
        updateSpeechBorderAnimation();
        updateSpeechButtonsVisibility();
        speechContainer.post(new Runnable() {
            @Override
            public void run() {
                updateSpeechContainerPosition();
            }
        });
        if (!landingMode) {
            applyRequestedOrientation();
        }
        hideSystemBarsNow();
        startImmersiveKeeper();
    }

    private void setSpeechControlsHidden(boolean hidden) {
        if (webView == null || landingMode) {
            return;
        }
        String js = "(function(){try{document.documentElement.classList.toggle('ptp-speech-active',"
                + (hidden ? "true" : "false") + ");}catch(e){}})();";
        try {
            webView.evaluateJavascript(js, null);
        } catch (Exception ignored) {
        }
    }

    private void hideSpeechOverlay() {
        speechListening = false;
        speechGuardPreArmed = false;
        setSpeechAudioDuck(false);
        stopKeepVideoPlayingForSpeech();
        setSpeechControlsHidden(false);
        if (speechRecognizer != null) {
            try {
                speechRecognizer.cancel();
            } catch (Exception ignored) {
            }
        }
        speechResultText = "";
        speechLongPressTriggered = false;
        speechFingerDown = false;
        updateSpeechBorderAnimation();
        if (speechOverlay != null) {
            speechOverlay.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19.5f);
            speechOverlay.setText("Listening...");
        }
        if (speechContainer != null) {
            speechContainer.setAlpha(1f);
        }
        if (speechSendButton != null) {
            speechSendButton.setVisibility(View.GONE);
        }
        if (speechUndoButton != null) {
            speechUndoButton.setVisibility(View.GONE);
        }
        if (speechContainer != null) {
            speechContainer.setVisibility(View.GONE);
        }
        if (!landingMode) {
            applyRequestedOrientation();
        }
        hideSystemBarsNow();
        if (imeInsetPx > 0) {
            startImmersiveKeeper();
        } else {
            stopImmersiveKeeper();
        }
    }

    private void startKeepVideoPlayingForSpeech() {
        if (webView == null || landingMode) {
            return;
        }
        String js = "(function(){try{if(window.__ptpSetSpeechPlayGuard){window.__ptpSetSpeechPlayGuard(true);}}catch(e){}})();";
        try {
            webView.evaluateJavascript(js, null);
        } catch (Exception ignored) {
        }
    }

    private void stopKeepVideoPlayingForSpeech() {
        if (webView == null || landingMode) {
            return;
        }
        String js = "(function(){try{if(window.__ptpSetSpeechPlayGuard){window.__ptpSetSpeechPlayGuard(false);}}catch(e){}})();";
        try {
            webView.evaluateJavascript(js, null);
        } catch (Exception ignored) {
        }
    }

    private void setSpeechAudioDuck(boolean enabled) {
        if (webView == null || landingMode) {
            return;
        }
        String js = "(function(){try{if(window.__ptpSetSpeechDuck){window.__ptpSetSpeechDuck("
                + (enabled ? "true" : "false") + ");}}catch(e){}})();";
        try {
            webView.evaluateJavascript(js, null);
        } catch (Exception ignored) {
        }
    }

    private static String capitalizeFirstLetter(String raw) {
        if (raw == null) {
            return "";
        }
        String text = raw.trim();
        if (text.isEmpty()) {
            return "";
        }
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    private void sendSpeechMessage() {
        String text = capitalizeFirstLetter(speechResultText == null ? "" : speechResultText);
        if (text.isEmpty()) {
            Toast.makeText(this, "Nothing to send yet.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (chatClient == null || !chatClient.isAuthenticated()) {
            Toast.makeText(this, "Log in with Twitch to send chat messages.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!chatClient.sendMessage(text, null)) {
            Toast.makeText(this, "Chat is still connecting. Try again in a moment.", Toast.LENGTH_SHORT).show();
            return;
        }
        hideSpeechOverlay();
    }

    private void startSpeechListening() {
        if (!isSpeechAllowedNow()) {
            return;
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            speechLongPressTriggered = false;
            Toast.makeText(this, "Speech recognition is not available on this device.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (Build.VERSION.SDK_INT >= 23
                && checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            if (!speechPermissionPending) {
                speechPermissionPending = true;
                requestPermissions(new String[] { Manifest.permission.RECORD_AUDIO }, REQ_SPEECH_PERMISSION);
            }
            return;
        }
        ensureSpeechRecognizer();
        if (speechRecognizer == null) {
            return;
        }
        try {
            final Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toString());
            intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);
            speechResultText = "";
            speechListening = true;
            startKeepVideoPlayingForSpeech();
            setSpeechAudioDuck(true);
            setSpeechControlsHidden(true);
            showSpeechOverlay("Listening...");
            updateSpeechButtonsVisibility();
            // Give the JS pause guard a moment to attach before the recognizer takes audio focus.
            mainHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (!speechListening || speechRecognizer == null) {
                        return;
                    }
                    try {
                        speechRecognizer.startListening(intent);
                        hideSystemBarsNow();
                        startImmersiveKeeper();
                    } catch (Exception e) {
                        speechListening = false;
                        speechLongPressTriggered = false;
                        Toast.makeText(MainActivity.this, "Could not start speech recognition.", Toast.LENGTH_SHORT).show();
                        hideSpeechOverlay();
                    }
                }
            }, 80L);
        } catch (Exception e) {
            speechListening = false;
            speechLongPressTriggered = false;
            Toast.makeText(this, "Could not start speech recognition.", Toast.LENGTH_SHORT).show();
            hideSpeechOverlay();
        }
    }

    private void ensureSpeechRecognizer() {
        if (speechRecognizer != null) {
            return;
        }
        try {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
            speechRecognizer.setRecognitionListener(new RecognitionListener() {
                @Override
                public void onReadyForSpeech(Bundle params) {
                    hideSystemBarsNow();
                    startImmersiveKeeper();
                    if (speechResultText.isEmpty()) {
                        showSpeechOverlay("Listening...");
                    }
                }

                @Override
                public void onBeginningOfSpeech() {
                    hideSystemBarsNow();
                    startImmersiveKeeper();
                }

                @Override
                public void onRmsChanged(float rmsdB) {
                }

                @Override
                public void onBufferReceived(byte[] buffer) {
                }

                @Override
                public void onEndOfSpeech() {
                }

                @Override
                public void onError(int error) {
                    speechListening = false;
                    speechLongPressTriggered = false;
                    setSpeechAudioDuck(false);
                    stopKeepVideoPlayingForSpeech();
                    updateSpeechBorderAnimation();
                    updateSpeechButtonsVisibility();
                    if (speechContainer != null && speechContainer.getVisibility() == View.VISIBLE) {
                        if (speechResultText.isEmpty()) {
                            if (error == SpeechRecognizer.ERROR_NO_MATCH
                                    || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT) {
                                showSpeechOverlay("No speech detected");
                            } else if (error != SpeechRecognizer.ERROR_CLIENT
                                    && error != SpeechRecognizer.ERROR_RECOGNIZER_BUSY) {
                                showSpeechOverlay("Speech error");
                            }
                            scheduleSpeechOverlayHide(1500L);
                        }
                    }
                }

                @Override
                public void onResults(Bundle results) {
                    speechListening = false;
                    speechLongPressTriggered = false;
                    setSpeechAudioDuck(false);
                    stopKeepVideoPlayingForSpeech();
                    String text = firstSpeechResult(results);
                    if (text != null && !text.isEmpty()) {
                        speechResultText = capitalizeFirstLetter(text);
                        showSpeechOverlay(speechResultText);
                    } else if (speechResultText.isEmpty()) {
                        showSpeechOverlay("No speech detected");
                        scheduleSpeechOverlayHide(1600L);
                    }
                    updateSpeechBorderAnimation();
                    updateSpeechButtonsVisibility();
                }

                @Override
                public void onPartialResults(Bundle partialResults) {
                    String text = firstSpeechResult(partialResults);
                    if (text != null && !text.trim().isEmpty()) {
                        speechResultText = capitalizeFirstLetter(text);
                        showSpeechOverlay(speechResultText);
                        updateSpeechButtonsVisibility();
                    }
                }

                @Override
                public void onEvent(int eventType, Bundle params) {
                }
            });
        } catch (Exception ignored) {
            speechRecognizer = null;
        }
    }

    private static String firstSpeechResult(Bundle bundle) {
        if (bundle == null) {
            return "";
        }
        ArrayList<String> list = bundle.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
        if (list == null || list.isEmpty()) {
            return "";
        }
        String text = list.get(0);
        return text == null ? "" : text.trim();
    }

    private void scheduleSpeechOverlayHide(final long delayMs) {
        mainHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!speechListening && speechResultText.isEmpty() && speechContainer != null) {
                    speechListening = false;
                    setSpeechAudioDuck(false);
                    stopKeepVideoPlayingForSpeech();
                    updateSpeechBorderAnimation();
                    speechContainer.setVisibility(View.GONE);
                    setSpeechControlsHidden(false);
                    if (speechSendButton != null) {
                        speechSendButton.setVisibility(View.GONE);
                    }
                    if (speechFingerDown) {
                        speechFingerDown = false;
                    }
                    if (speechUndoButton != null) {
                        speechUndoButton.setVisibility(View.GONE);
                    }
                    if (!landingMode) {
                        applyRequestedOrientation();
                    }
                    hideSystemBarsNow();
                    if (imeInsetPx > 0) {
                        startImmersiveKeeper();
                    } else {
                        stopImmersiveKeeper();
                    }
                }
            }
        }, delayMs);
    }

    private void stopSpeechListening() {
        boolean wasListening = speechListening;
        speechListening = false;
        setSpeechAudioDuck(false);
        if (wasListening && speechRecognizer != null) {
            try {
                speechRecognizer.stopListening();
            } catch (Exception ignored) {
            }
        }
        updateSpeechBorderAnimation();
        updateSpeechButtonsVisibility();
        if (speechResultText.isEmpty() && speechContainer != null
                && speechContainer.getVisibility() == View.VISIBLE) {
            scheduleSpeechOverlayHide(2500L);
        }
    }

    // ---------------- background playback / PiP ----------------
    private void resetVideoPaneButtonsJs() {
        if (webView == null || landingMode) {
            return;
        }
        String js = "(function(){try{if(window.__ptpResetButtonsVisibility){window.__ptpResetButtonsVisibility();}}catch(e){}})();";
        try {
            webView.evaluateJavascript(js, null);
        } catch (Exception ignored) {
        }
    }

    private void setSwipeGestureActive(boolean active) {
        if (webView == null || landingMode) {
            return;
        }
        String js = "(function(){try{if(window.__ptpSetSwipeActive){window.__ptpSetSwipeActive("
                + (active ? "true" : "false") + ");}}catch(e){}})();";
        try {
            webView.evaluateJavascript(js, null);
        } catch (Exception ignored) {
        }
    }

    private void setBackgroundPlayGuard(boolean enabled) {
        if (webView == null || landingMode) {
            return;
        }
        String js = "(function(){try{if(window.__ptpSetBackgroundPlayGuard){window.__ptpSetBackgroundPlayGuard("
                + (enabled ? "true" : "false") + ");}}catch(e){}})();";
        try {
            webView.evaluateJavascript(js, null);
        } catch (Exception ignored) {
        }
    }

    private void startPlaybackService() {
        if (playbackServiceStarted || landingMode) {
            return;
        }
        try {
            Intent intent = new Intent(this, PlaybackService.class);
            if (Build.VERSION.SDK_INT >= 26) {
                startForegroundService(intent);
            } else {
                startService(intent);
            }
            playbackServiceStarted = true;
        } catch (Exception ignored) {
        }
    }

    private void stopPlaybackService() {
        if (!playbackServiceStarted) {
            return;
        }
        try {
            stopService(new Intent(this, PlaybackService.class));
        } catch (Exception ignored) {
        }
        playbackServiceStarted = false;
    }

    private void enterPipModeIfEnabled() {
        if (Build.VERSION.SDK_INT < 26 || pipMode || pipRequested || landingMode || loginMode || !pipOnLinkEnabled) {
            return;
        }
        try {
            pipRequested = true;
            PictureInPictureParams params = new PictureInPictureParams.Builder()
                    .setAspectRatio(new Rational(16, 9))
                    .build();
            if (!enterPictureInPictureMode(params)) {
                pipRequested = false;
            }
        } catch (Exception ignored) {
            pipRequested = false;
        }
    }

    private Rational choosePipRatio() {
        int w = lastRootWidth > 0 ? lastRootWidth : (root != null ? root.getWidth() : 0);
        int h = lastRootHeight > 0 ? lastRootHeight : (root != null ? root.getHeight() : 0);
        boolean wholeApp = landingMode || inAppPipMode || settingsPageOpen || loginMode;
        if (wholeApp && h > 0 && w > 0 && h > w) {
            return new Rational(9, 16);
        }
        return new Rational(16, 9);
    }

    private void updatePipParams() {
        if (Build.VERSION.SDK_INT < 31) {
            return;
        }
        Rational ratio = choosePipRatio();
        int rw = ratio.getNumerator();
        int rh = ratio.getDenominator();
        boolean auto = pipOnMinimizeEnabled;
        if (hasPipParams && rw == lastPipRatioW && rh == lastPipRatioH
                && auto == lastPipAutoEnabled) {
            return;
        }
        try {
            PictureInPictureParams params = new PictureInPictureParams.Builder()
                    .setAspectRatio(ratio)
                    .setAutoEnterEnabled(auto)
                    .build();
            setPictureInPictureParams(params);
            lastPipRatioW = rw;
            lastPipRatioH = rh;
            lastPipAutoEnabled = auto;
            hasPipParams = true;
        } catch (Exception ignored) {
        }
    }

    private void enterPipForMinimize() {
        if (Build.VERSION.SDK_INT < 26 || pipMode || pipRequested || performanceTestRunning
                || !pipOnMinimizeEnabled) {
            return;
        }
        try {
            pipRequested = true;
            PictureInPictureParams.Builder builder = new PictureInPictureParams.Builder()
                    .setAspectRatio(choosePipRatio());
            if (Build.VERSION.SDK_INT >= 31) {
                builder.setAutoEnterEnabled(true);
            }
            if (!enterPictureInPictureMode(builder.build())) {
                pipRequested = false;
            }
        } catch (Exception ignored) {
            pipRequested = false;
        }
    }

    private void openExternalLink(final String url, final boolean allowPip) {
        if (url == null || url.isEmpty()) {
            return;
        }
        if (allowPip && pipOnLinkEnabled) {
            enterPipModeIfEnabled();
        }
        Runnable launch = new Runnable() {
            @Override
            public void run() {
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Could not open link.", Toast.LENGTH_SHORT).show();
                }
            }
        };
        if (allowPip && pipOnLinkEnabled && !landingMode && !loginMode) {
            mainHandler.postDelayed(launch, 180L);
        } else {
            launch.run();
        }
    }

    // ---------------- network video policy ----------------
    private void setupNetworkMonitor() {
        try {
            final ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
            if (cm == null) {
                return;
            }
            networkCallback = new ConnectivityManager.NetworkCallback() {
                @Override
                public void onAvailable(Network network) {
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            updateNetworkVideoPolicy();
                        }
                    });
                }

                @Override
                public void onLost(Network network) {
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            updateNetworkVideoPolicy();
                        }
                    });
                }

                @Override
                public void onCapabilitiesChanged(Network network, NetworkCapabilities caps) {
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            updateNetworkVideoPolicy();
                        }
                    });
                }
            };
            cm.registerDefaultNetworkCallback(networkCallback);
        } catch (Exception ignored) {
        }
    }

    private boolean isWifiConnected() {
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
            if (cm == null) {
                return false;
            }
            Network n = cm.getActiveNetwork();
            if (n == null) {
                return false;
            }
            NetworkCapabilities caps = cm.getNetworkCapabilities(n);
            return caps != null && (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                    || caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));
        } catch (Exception ignored) {
            return false;
        }
    }

    private boolean isCellularConnected() {
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
            if (cm == null) {
                return false;
            }
            Network n = cm.getActiveNetwork();
            if (n == null) {
                return false;
            }
            NetworkCapabilities caps = cm.getNetworkCapabilities(n);
            return caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR);
        } catch (Exception ignored) {
            return false;
        }
    }

    private boolean shouldBlockVideoNow() {
        if (!wifiOnlyVideo && !disableMobileVideo) {
            return false;
        }
        boolean wifi = isWifiConnected();
        boolean cellular = isCellularConnected();
        if (wifiOnlyVideo && !wifi) {
            return true;
        }
        if (disableMobileVideo && cellular) {
            return true;
        }
        return false;
    }

    private void updateVideoBlockedOverlayContent() {
        if (videoBlockedTitle == null || videoBlockedSubtitle == null) {
            return;
        }
        if (disableMobileVideo && isCellularConnected() && !isWifiConnected()) {
            videoBlockedTitle.setText("Video disabled on mobile data");
            videoBlockedSubtitle.setText("Connect to Wi-Fi or change the video settings.");
        } else if (wifiOnlyVideo) {
            videoBlockedTitle.setText("Video disabled \u2014 Wi-Fi only");
            videoBlockedSubtitle.setText("Connect to Wi-Fi or change the video settings.");
        } else {
            videoBlockedTitle.setText("Video rendering disabled");
            videoBlockedSubtitle.setText("Change the video settings to watch.");
        }
    }

    private void updateVideoBlockedOverlayVisibility() {
        if (videoBlockedOverlay == null) {
            return;
        }
        boolean show = videoNetworkBlocked && !landingMode && !loginMode && !pipMode;
        videoBlockedOverlay.setVisibility(show ? View.VISIBLE : View.GONE);
        if (show) {
            updateVideoBlockedOverlayContent();
        }
    }

    private void onVideoNetworkSettingsChanged() {
        updateVideoBlockedOverlayContent();
        updateNetworkVideoPolicy();
    }

    private void updateNetworkVideoPolicy() {
        if (landingMode || loginMode) {
            videoNetworkBlocked = false;
            updateVideoBlockedOverlayVisibility();
            return;
        }
        boolean block = shouldBlockVideoNow();
        if (block == videoNetworkBlocked) {
            updateVideoBlockedOverlayContent();
            updateVideoBlockedOverlayVisibility();
            return;
        }
        videoNetworkBlocked = block;
        if (block) {
            updateVideoBlockedOverlayContent();
            updateVideoBlockedOverlayVisibility();
            try {
                webView.stopLoading();
                webView.loadUrl("about:blank");
            } catch (Exception ignored) {
            }
            stopPlaybackService();
        } else {
            updateVideoBlockedOverlayVisibility();
            loadPlayerUrl();
            if (backgroundPlayEnabled) {
                startPlaybackService();
            }
        }
    }
}
