package com.primension.primetime;

import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;

import java.util.Locale;
import java.util.Random;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;

/** Reads and sends Twitch chat over the IRC WebSocket (anonymous read or OAuth login). */
final class ChatClient {
    interface Listener {
        void onChatMessage(ChatMessage message);
        void onChatState(String status, boolean connected, boolean authenticated);
    }

    static final class ChatMessage {
        String user;
        String senderLogin;
        String text;
        int color;
        String time;
        String id = "";
        String userId = "";
        String badges = "";
        String emotes = "";
        boolean isOwn = false;
    }

    private static final String IRC_URL = "wss://irc-ws.chat.twitch.tv:443";
    private final OkHttpClient http = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(0, TimeUnit.SECONDS)
            .pingInterval(20, TimeUnit.SECONDS)
            .build();
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Random random = new Random();
    private final Listener listener;

    private WebSocket socket;
    private String channel = "";
    private String token = null;
    private String login = null;
    private String displayName = null;
    private String ownBadges = "";
    private Integer ownColor = null;
    private String ownUserId = "";
    private String lastSentText = null;
    private long lastSentAt = 0L;
    private boolean manualClose = false;
    private boolean joined = false;
    private boolean authRetryDone = false;
    private int reconnectAttempt = 0;
    private Runnable reconnectTask;

    ChatClient(Listener listener) {
        this.listener = listener;
    }

    boolean isAuthenticated() {
        return token != null && !token.isEmpty() && login != null && !login.isEmpty();
    }

    String getOwnBadges() {
        return ownBadges == null ? "" : ownBadges;
    }

    Integer getOwnColor() {
        return ownColor;
    }

    String getOwnUserId() {
        return ownUserId == null ? "" : ownUserId;
    }

    void connect(String newChannel, FollowsClient.Auth auth) {
        String ch = newChannel == null ? "" : newChannel.trim().toLowerCase(Locale.US);
        cancelReconnect();
        manualClose = true;
        closeSocket();
        manualClose = false;
        channel = ch;
        token = null;
        login = null;
        displayName = null;
        ownBadges = "";
        ownColor = null;
        ownUserId = "";
        lastSentText = null;
        lastSentAt = 0L;
        if (auth != null && auth.isLoggedIn() && auth.accountLogin != null && !auth.accountLogin.isEmpty()) {
            token = cleanToken(auth.token);
            login = auth.accountLogin.trim().toLowerCase(Locale.US);
            displayName = auth.displayName != null && !auth.displayName.trim().isEmpty()
                    ? auth.displayName.trim() : login;
        }
        authRetryDone = false;
        reconnectAttempt = 0;
        joined = false;
        if (!channel.isEmpty()) {
            openSocket();
        }
    }

    void close() {
        manualClose = true;
        cancelReconnect();
        closeSocket();
        joined = false;
    }

    boolean sendMessage(String text) {
        return sendMessage(text, null);
    }

    boolean sendMessage(String text, String replyParentId) {
        String message = sanitizeMessage(text);
        if (message.isEmpty() || channel.isEmpty()) {
            return false;
        }
        WebSocket ws = socket;
        if (ws == null || !joined || token == null || login == null) {
            return false;
        }
        String cleanReplyId = sanitizeTagValue(replyParentId);
        String line = cleanReplyId.isEmpty()
                ? "PRIVMSG #" + channel + " :" + message
                : "@reply-parent-msg-id=" + cleanReplyId + " PRIVMSG #" + channel + " :" + message;
        boolean ok = ws.send(line);
        if (!ok) {
            scheduleReconnect();
            return false;
        }
        // Twitch IRC does not echo PRIVMSG back to the sending connection. Show our own
        // message immediately in the native chat list (and dedupe if the server echoes it).
        lastSentText = message;
        lastSentAt = System.currentTimeMillis();
        final ChatMessage local = new ChatMessage();
        local.user = displayName != null && !displayName.isEmpty() ? displayName : login;
        local.senderLogin = login;
        local.text = message;
        local.color = ownColor != null ? ownColor : UiKit.colorForUser(local.user);
        local.time = UiKit.currentTime();
        local.id = "";
        local.userId = ownUserId != null ? ownUserId : "";
        local.badges = ownBadges != null ? ownBadges : "";
        local.emotes = "";
        local.isOwn = true;
        main.post(new Runnable() {
            @Override
            public void run() {
                listener.onChatMessage(local);
            }
        });
        return true;
    }

    private static String cleanToken(String raw) {
        String t = raw == null ? "" : raw.trim();
        if (t.toLowerCase(Locale.US).startsWith("oauth:")) {
            t = t.substring(6);
        }
        return t;
    }

    private static String sanitizeMessage(String raw) {
        if (raw == null) {
            return "";
        }
        String msg = raw.replace('\r', ' ').replace('\n', ' ').trim();
        if (msg.length() > 500) {
            msg = msg.substring(0, 500);
        }
        return msg;
    }

    private static String sanitizeTagValue(String raw) {
        if (raw == null) {
            return "";
        }
        StringBuilder out = new StringBuilder();
        String value = raw.trim();
        for (int i = 0; i < value.length() && out.length() < 96; i++) {
            char c = value.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9') || c == '-' || c == '_') {
                out.append(c);
            }
        }
        return out.toString();
    }

    private void closeSocket() {
        WebSocket ws = socket;
        socket = null;
        if (ws != null) {
            try {
                ws.close(1000, "bye");
            } catch (Exception ignored) {
            }
        }
    }

    private void cancelReconnect() {
        if (reconnectTask != null) {
            main.removeCallbacks(reconnectTask);
            reconnectTask = null;
        }
    }

    private void reconnectNow(long delayMs) {
        cancelReconnect();
        joined = false;
        socket = null;
        final Runnable task = new Runnable() {
            @Override
            public void run() {
                openSocket();
            }
        };
        reconnectTask = task;
        main.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (reconnectTask == task) {
                    reconnectTask = null;
                    openSocket();
                }
            }
        }, Math.max(0L, delayMs));
    }

    private void scheduleReconnect() {
        if (manualClose || channel.isEmpty()) {
            return;
        }
        long delay = Math.min(15000L, 1500L * (1L << Math.min(reconnectAttempt, 3)));
        reconnectAttempt++;
        notifyState("Reconnecting to chat...", false, isAuthenticated());
        reconnectNow(delay);
    }

    private void openSocket() {
        if (manualClose || channel.isEmpty()) {
            return;
        }
        final String ch = channel;
        final String authToken = token;
        final String authLogin = login;
        final WebSocket[] holder = new WebSocket[1];
        Request request = new Request.Builder().url(IRC_URL).build();
        WebSocket ws = http.newWebSocket(request, new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, Response response) {
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        if (socket != webSocket) {
                            return;
                        }
                        sendRaw(webSocket, "CAP REQ :twitch.tv/tags twitch.tv/commands");
                        if (authToken != null && authLogin != null) {
                            sendRaw(webSocket, "PASS oauth:" + authToken);
                            sendRaw(webSocket, "NICK " + authLogin);
                        } else {
                            sendRaw(webSocket, "NICK justinfan" + (10000 + random.nextInt(80000)));
                        }
                        sendRaw(webSocket, "JOIN #" + ch);
                    }
                });
            }

            @Override
            public void onMessage(WebSocket webSocket, String text) {
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        if (socket != webSocket) {
                            return;
                        }
                        handleText(webSocket, text);
                    }
                });
            }

            @Override
            public void onClosing(WebSocket webSocket, int code, String reason) {
                try {
                    webSocket.close(1000, null);
                } catch (Exception ignored) {
                }
            }

            @Override
            public void onClosed(WebSocket webSocket, int code, String reason) {
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        if (socket != webSocket || manualClose) {
                            return;
                        }
                        socket = null;
                        joined = false;
                        scheduleReconnect();
                    }
                });
            }

            @Override
            public void onFailure(WebSocket webSocket, Throwable t, Response response) {
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        if (socket != webSocket || manualClose) {
                            return;
                        }
                        socket = null;
                        joined = false;
                        scheduleReconnect();
                    }
                });
            }
        });
        socket = ws;
        notifyState("Connecting to chat...", false, isAuthenticated());
    }

    private void sendRaw(WebSocket ws, String line) {
        try {
            ws.send(line);
        } catch (Exception ignored) {
        }
    }

    private void handleText(WebSocket ws, String payload) {
        if (payload == null) {
            return;
        }
        String[] lines = payload.split("\r\n");
        for (String line : lines) {
            if (line.isEmpty()) {
                continue;
            }
            if (line.startsWith("PING")) {
                sendRaw(ws, "PONG :tmi.twitch.tv");
                continue;
            }
            String lower = line.toLowerCase(Locale.US);
            if (lower.contains("login authentication failed") || lower.contains("improperly formatted auth")) {
                if (token != null && !authRetryDone) {
                    authRetryDone = true;
                    token = null;
                    login = null;
                    displayName = null;
                    joined = false;
                    socket = null;
                    try {
                        ws.close(1000, "auth");
                    } catch (Exception ignored) {
                    }
                    notifyState("Chat login failed - reading anonymously", false, false);
                    reconnectNow(600);
                }
                continue;
            }
            if (line.startsWith("RECONNECT") || lower.contains(" reconnect")) {
                reconnectNow(900);
                return;
            }
            if (line.contains(" JOIN #")) {
                joined = true;
                reconnectAttempt = 0;
                notifyState("", true, isAuthenticated());
                continue;
            }
            if (line.contains(" USERSTATE ")) {
                parseUserState(line);
                continue;
            }
            if (line.contains(" PRIVMSG ")) {
                ChatMessage msg = parsePrivmsg(line);
                if (msg != null) {
                    boolean fromOwnLogin = login != null && login.equalsIgnoreCase(msg.senderLogin);
                    if (fromOwnLogin
                            && lastSentText != null && lastSentText.equals(msg.text)
                            && System.currentTimeMillis() - lastSentAt < 15000L) {
                        lastSentText = null;
                        continue;
                    }
                    if (fromOwnLogin) {
                        // Any message from the logged-in account (echo or sent elsewhere) uses the
                        // own-message layout: badge(s) directly after the name.
                        msg.isOwn = true;
                        if (msg.badges == null || msg.badges.isEmpty()) {
                            msg.badges = ownBadges;
                        }
                        if (msg.userId == null || msg.userId.isEmpty()) {
                            msg.userId = ownUserId;
                        }
                        if (displayName != null && !displayName.isEmpty()) {
                            msg.user = displayName;
                        }
                    }
                    listener.onChatMessage(msg);
                }
            }
        }
    }

    private void parseUserState(String line) {
        if (line == null || !line.startsWith("@")) {
            return;
        }
        int sp = line.indexOf(' ');
        if (sp <= 0) {
            return;
        }
        String tagsPart = line.substring(1, sp);
        String badges = "";
        Integer color = null;
        String userId = "";
        String stateDisplayName = null;
        String[] tags = tagsPart.split(";");
        for (String tag : tags) {
            int eq = tag.indexOf('=');
            if (eq <= 0) {
                continue;
            }
            String key = tag.substring(0, eq);
            String value = tag.substring(eq + 1);
            if (key.equals("badges")) {
                badges = value;
            } else if (key.equals("color") && value.startsWith("#")) {
                try {
                    color = Color.parseColor(value);
                } catch (Exception ignored) {
                }
            } else if (key.equals("user-id")) {
                userId = value;
            } else if (key.equals("display-name") && !value.isEmpty()) {
                stateDisplayName = value.replace("\\s", " ");
            }
        }
        ownBadges = badges;
        ownColor = color;
        ownUserId = userId;
        if (stateDisplayName != null && !stateDisplayName.isEmpty()) {
            displayName = stateDisplayName;
        }
    }

    private static ChatMessage parsePrivmsg(String line) {
        String tagsPart = null;
        String rest = line;
        if (rest.startsWith("@")) {
            int sp = rest.indexOf(' ');
            if (sp < 0) {
                return null;
            }
            tagsPart = rest.substring(1, sp);
            rest = rest.substring(sp + 1);
        }
        String displayName = null;
        String userId = "";
        String messageId = "";
        Integer color = null;
        String badgesTag = "";
        String emotesTag = "";
        if (tagsPart != null) {
            String[] tags = tagsPart.split(";");
            for (String tag : tags) {
                int eq = tag.indexOf('=');
                if (eq <= 0) {
                    continue;
                }
                String key = tag.substring(0, eq);
                String value = tag.substring(eq + 1);
                if (key.equals("display-name") && !value.isEmpty()) {
                    displayName = value.replace("\\s", " ");
                } else if (key.equals("user-id")) {
                    userId = value;
                } else if (key.equals("id")) {
                    messageId = value;
                } else if (key.equals("color") && value.startsWith("#")) {
                    try {
                        color = Color.parseColor(value);
                    } catch (Exception ignored) {
                    }
                } else if (key.equals("badges")) {
                    badgesTag = value;
                } else if (key.equals("emotes")) {
                    emotesTag = value;
                }
            }
        }
        int marker = rest.indexOf(" PRIVMSG ");
        if (marker < 0) {
            return null;
        }
        String prefix = rest.startsWith(":") ? rest.substring(1, marker) : rest.substring(0, marker);
        String nick = prefix;
        int bang = prefix.indexOf('!');
        if (bang > 0) {
            nick = prefix.substring(0, bang);
        }
        int colon = rest.indexOf(" :", marker);
        if (colon < 0) {
            return null;
        }
        String text = rest.substring(colon + 2);
        String user = (displayName != null && !displayName.isEmpty()) ? displayName : nick;
        if (user == null || user.isEmpty() || text.isEmpty()) {
            return null;
        }
        ChatMessage msg = new ChatMessage();
        msg.user = user;
        msg.senderLogin = nick == null ? "" : nick.toLowerCase(Locale.US);
        msg.text = text;
        msg.color = color != null ? color : UiKit.colorForUser(user);
        msg.time = UiKit.currentTime();
        msg.id = messageId != null ? messageId : "";
        msg.userId = userId != null ? userId : "";
        msg.badges = badgesTag != null ? badgesTag : "";
        msg.emotes = emotesTag != null ? emotesTag : "";
        return msg;
    }

    private void notifyState(final String status, final boolean connected, final boolean authenticated) {
        main.post(new Runnable() {
            @Override
            public void run() {
                listener.onChatState(status, connected, authenticated);
            }
        });
    }
}
