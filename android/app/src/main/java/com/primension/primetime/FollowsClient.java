package com.primension.primetime;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/** Twitch GQL helpers: followed live channels, stream status and auth cookies. */
final class FollowsClient {
    private static final String CLIENT_ID = "kimne78kx3ncx6brgo4mv6wki5h1ko";
    private static final String CLIENT_VERSION = "eefcb8d9-8092-4af8-b1ec-23aa5ca5c5a1";
    private static final String GQL_URL = "https://gql.twitch.tv/gql";
    private static final String SIDENAV_HASH = "7984456538921edc68de00b6822e733fb31132d5f2e79818910caf8e7532a85b";
    private static final String FALLBACK_DEVICE_ID = "0000000000000000";
    private static final int MAX_CHANNELS = 100;
    private static final String LEGACY_FOLLOWS_QUERY =
            "query FollowedChannels($limit: Int!, $cursor: Cursor) { user { login follows(first: $limit, after: $cursor) { edges { node { login displayName profileImageURL(width: 70) stream { id title viewersCount createdAt game { name } } } } pageInfo { hasNextPage endCursor } } } }";
    private static final int FOLLOWS_PAGE_SIZE = 100;
    private static final int FOLLOWS_MAX_PAGES = 20;
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    private static final OkHttpClient HTTP = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build();

    private FollowsClient() {
    }

    static final class Auth {
        String token;
        String deviceId;
        String accountLogin;
        String displayName;
        String clientId;

        boolean isLoggedIn() {
            return token != null && !token.isEmpty();
        }
    }

    static final class Channel {
        String login = "";
        String displayName = "";
        String gameName = "";
        String title = "";
        String startedAt = "";
        String avatarUrl = "";
        String thumbnailUrl = "";
        long viewers = 0L;
        boolean live = true;
        int order = 0;
    }

    static final class Shelf {
        String title = "";
        boolean categoryShelf = false;
        List<Channel> channels = new ArrayList<>();
        List<Category> categories = new ArrayList<>();
    }

    static final class Category {
        String id = "";
        String name = "";
        String displayName = "";
        String boxArtUrl = "";
        String slug = "";
        long viewers = 0L;
    }

    static final class Clip {
        String id = "";
        String slug = "";
        String title = "";
        String thumbnailUrl = "";
        String broadcasterLogin = "";
        String broadcasterName = "";
        String gameName = "";
        long viewCount = 0L;
        double duration = 0.0;
    }

    static final class FollowsResult {
        boolean notLoggedIn = false;
        String error = null;
        String accountLogin = "";
        List<Channel> channels = new ArrayList<>();
    }

    static final class StreamStatus {
        String userId = "";
        String displayName = "";
        String category = "";
        String title = "";
        String startedAt = "";
        Long viewers = null;
        boolean live = false;
    }

    static final class UserInfo {
        String id = "";
        String login = "";
        String displayName = "";
        String description = "";
        String createdAt = "";
        String profileImageUrl = "";
        long followers = -1L;
        long follows = -1L;
        boolean live = false;
        String streamTitle = "";
        String gameName = "";
        long viewers = 0L;
    }

    static final class Vod {
        String id = "";
        String title = "";
        String thumbnailUrl = "";
        String publishedAt = "";
        String gameName = "";
        String broadcasterLogin = "";
        String broadcasterName = "";
        double duration = 0.0;
    }

    private static JSONObject parseGqlData(Auth auth, String query) {
        boolean canUseAuth = auth != null && auth.isLoggedIn();
        for (int pass = 0; pass < 3; pass++) {
            Auth use = (pass == 0 && canUseAuth) ? auth : null;
            try {
                GqlResponse resp = sendGql(use, query);
                if (resp.code != 200 || resp.body == null || resp.body.isEmpty()) {
                    continue;
                }
                JSONObject root = new JSONObject(resp.body);
                if (root.has("errors")) {
                    continue;
                }
                JSONObject data = root.optJSONObject("data");
                if (data != null && data.length() > 0) {
                    return data;
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    static UserInfo fetchUserInfo(Auth auth, String channel) {
        String login = sanitizeLogin(channel);
        if (login.isEmpty()) {
            return null;
        }
        String base = "query { user(login: \"" + login + "\") { id login displayName description createdAt profileImageURL(width: 300) ";
        String streamPart = "stream { title viewersCount game { name } } ";
        String full = base + "followers { totalCount } " + streamPart + "} }";
        JSONObject data = parseGqlData(auth, full);
        UserInfo info = parseUserInfo(data, login);
        if (info == null) {
            String simple = base + streamPart + "} }";
            data = parseGqlData(auth, simple);
            info = parseUserInfo(data, login);
        }
        return info;
    }

    private static UserInfo parseUserInfo(JSONObject data, String login) {
        if (data == null) {
            return null;
        }
        JSONObject user = data.optJSONObject("user");
        if (user == null) {
            return null;
        }
        UserInfo info = new UserInfo();
        info.id = user.optString("id", "");
        info.login = user.optString("login", login);
        if (info.login == null || info.login.isEmpty()) {
            info.login = login;
        }
        info.displayName = user.optString("displayName", info.login);
        if (info.displayName == null || info.displayName.isEmpty()) {
            info.displayName = info.login;
        }
        info.description = user.optString("description", "");
        info.createdAt = user.optString("createdAt", "");
        info.profileImageUrl = user.optString("profileImageURL", "");
        JSONObject followers = user.optJSONObject("followers");
        if (followers != null) {
            info.followers = followers.optLong("totalCount", -1L);
        }
        JSONObject follows = user.optJSONObject("follows");
        if (follows != null) {
            info.follows = follows.optLong("totalCount", -1L);
        }
        JSONObject stream = user.optJSONObject("stream");
        if (stream != null) {
            info.live = true;
            info.streamTitle = stream.optString("title", "");
            info.viewers = stream.optLong("viewersCount", 0L);
            JSONObject game = stream.optJSONObject("game");
            info.gameName = game != null ? game.optString("name", "") : "";
        }
        return info;
    }

    static List<Vod> fetchChannelVideos(Auth auth, String channel, int limit) {
        List<Vod> out = new ArrayList<>();
        String login = sanitizeLogin(channel);
        if (login.isEmpty()) {
            return out;
        }
        int count = Math.max(1, Math.min(limit, 30));
        String fields = "edges { node { id title lengthSeconds publishedAt "
                + "previewThumbnailURL(width: 320, height: 180) game { name } } }";
        String q1 = "query { user(login: \"" + login + "\") { videos(first: " + count
                + ", sort: TIME) { " + fields + " } } }";
        List<Vod> parsed = fetchVideosQuery(auth, q1, login);
        if (parsed == null) {
            String q2 = "query { user(login: \"" + login + "\") { videos(first: " + count
                    + ", type: ARCHIVE, sort: TIME) { " + fields + " } } }";
            parsed = fetchVideosQuery(auth, q2, login);
        }
        if (parsed == null) {
            String q3 = "query { user(login: \"" + login + "\") { videos(first: " + count
                    + ", sort: TIME) { edges { node { id title lengthSeconds publishedAt "
                    + "game { name } } } } } }";
            parsed = fetchVideosQuery(auth, q3, login);
        }
        if (parsed != null) {
            out.addAll(parsed);
        }
        return out;
    }

    private static List<Vod> fetchVideosQuery(Auth auth, String query, String login) {
        JSONObject data = parseGqlData(auth, query);
        if (data == null) {
            return null;
        }
        JSONObject user = data.optJSONObject("user");
        if (user == null) {
            return null;
        }
        JSONObject videos = user.optJSONObject("videos");
        JSONArray edges = videos != null ? videos.optJSONArray("edges") : null;
        List<Vod> out = new ArrayList<>();
        if (edges == null) {
            return out;
        }
        for (int i = 0; i < edges.length(); i++) {
            JSONObject edge = edges.optJSONObject(i);
            JSONObject node = edge != null ? edge.optJSONObject("node") : null;
            if (node == null) {
                continue;
            }
            Vod vod = new Vod();
            vod.id = node.optString("id", "");
            if (vod.id.isEmpty()) {
                continue;
            }
            vod.title = node.optString("title", "");
            vod.thumbnailUrl = node.optString("previewThumbnailURL", "");
            vod.publishedAt = node.optString("publishedAt", "");
            vod.duration = node.optDouble("lengthSeconds", node.optDouble("length", 0.0));
            JSONObject game = node.optJSONObject("game");
            vod.gameName = game != null ? game.optString("name", "") : "";
            vod.broadcasterLogin = login;
            vod.broadcasterName = "";
            out.add(vod);
        }
        return out;
    }

    private static final class GqlResponse {
        int code;
        String body;
    }

    // ---------------- cookie parsing ----------------
    static Auth parseCookies(String cookieHeader) {
        Auth auth = new Auth();
        if (cookieHeader != null && !cookieHeader.isEmpty()) {
            String[] parts = cookieHeader.split(";");
            for (String part : parts) {
                String item = part.trim();
                int eq = item.indexOf('=');
                if (eq <= 0) {
                    continue;
                }
                String name = item.substring(0, eq).trim().toLowerCase(Locale.US);
                String value = item.substring(eq + 1).trim();
                if (value.isEmpty()) {
                    continue;
                }
                if (auth.token == null && name.equals("auth-token")) {
                    auth.token = decodeCookieValue(value);
                } else if (auth.deviceId == null && name.equals("unique_id")) {
                    auth.deviceId = decodeCookieValue(value);
                } else if (auth.accountLogin == null && name.equals("login")) {
                    auth.accountLogin = decodeCookieValue(value);
                }
            }
        }
        if (auth.token != null && !auth.token.isEmpty()) {
            auth.deviceId = sanitizeDeviceId(auth.deviceId);
            auth.accountLogin = sanitizeLogin(auth.accountLogin);
        } else {
            auth.token = null;
            auth.deviceId = null;
            auth.accountLogin = null;
        }
        return auth;
    }

    private static String decodeCookieValue(String raw) {
        String value = raw == null ? "" : raw.trim();
        try {
            value = URLDecoder.decode(value, "UTF-8");
        } catch (Exception ignored) {
        }
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
            value = value.substring(1, value.length() - 1);
        }
        return value.trim();
    }

    static String sanitizeDeviceId(String value) {
        if (value == null || value.isEmpty() || value.length() > 64) {
            return FALLBACK_DEVICE_ID;
        }
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_';
            if (!ok) {
                return FALLBACK_DEVICE_ID;
            }
        }
        return value;
    }

    static String sanitizeLogin(String value) {
        if (value == null || value.isEmpty() || value.length() > 40) {
            return "";
        }
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '_';
            if (!ok) {
                return "";
            }
        }
        return value.toLowerCase(Locale.US);
    }

    // ---------------- GQL transport ----------------
    private static GqlResponse sendGql(Auth auth, String body) throws IOException {
        String clientId = (auth != null && auth.clientId != null && !auth.clientId.isEmpty())
                ? auth.clientId : CLIENT_ID;
        IOException lastError = null;
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                Request.Builder rb = new Request.Builder()
                        .url(GQL_URL)
                        .post(RequestBody.create(body, JSON))
                        .header("Client-Id", clientId)
                        .header("Client-Version", CLIENT_VERSION)
                        .header("Accept", "application/json")
                        .header("Referer", "https://www.twitch.tv/")
                        .header("Accept-Language", "en-US");
                if (auth != null && auth.token != null && !auth.token.isEmpty()) {
                    rb.header("Authorization", "OAuth " + auth.token);
                    rb.header("X-Device-Id", sanitizeDeviceId(auth.deviceId));
                }
                try (Response response = HTTP.newCall(rb.build()).execute()) {
                    GqlResponse out = new GqlResponse();
                    out.code = response.code();
                    out.body = response.body() != null ? response.body().string() : "";
                    if (out.code >= 500 && attempt < 2) {
                        try {
                            Thread.sleep(350L * (attempt + 1));
                        } catch (InterruptedException ignored) {
                        }
                        continue;
                    }
                    return out;
                }
            } catch (IOException e) {
                lastError = e;
                if (attempt < 2) {
                    try {
                        Thread.sleep(350L * (attempt + 1));
                    } catch (InterruptedException ignored) {
                    }
                }
            }
        }
        if (lastError != null) {
            throw lastError;
        }
        throw new IOException("GQL request failed");
    }

    // ---------------- stream status (viewers + category) ----------------
    static StreamStatus fetchStreamStatus(Auth auth, String channel) {
        String login = sanitizeLogin(channel);
        if (login.isEmpty()) {
            return null;
        }
        JSONObject payload = new JSONObject();
        try {
            payload.put("query", "query { user(login: \"" + login + "\") { id displayName stream { title viewersCount createdAt game { name } } } }");
        } catch (Exception e) {
            return null;
        }
        String body = payload.toString();
        StreamStatus status = fetchStreamStatusWithAuth(auth, body, login);
        if (status == null && auth != null && auth.isLoggedIn()) {
            // Public GQL still returns viewers/category if the session token is stale.
            status = fetchStreamStatusWithAuth(null, body, login);
        }
        return status;
    }

    private static StreamStatus fetchStreamStatusWithAuth(Auth auth, String body, String login) {
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                GqlResponse resp = sendGql(auth, body);
                if (resp.code != 200 || resp.body == null || resp.body.isEmpty()) {
                    if (resp.code == 401 || resp.code == 403) {
                        return null;
                    }
                    continue;
                }
                JSONObject root = new JSONObject(resp.body);
                if (root.has("errors")) {
                    continue;
                }
                JSONObject data = root.optJSONObject("data");
                JSONObject user = data != null ? data.optJSONObject("user") : null;
                if (user == null) {
                    continue;
                }
                StreamStatus st = new StreamStatus();
                st.userId = user.optString("id", "");
                st.displayName = user.optString("displayName", login);
                if (st.displayName == null || st.displayName.isEmpty()) {
                    st.displayName = login;
                }
                JSONObject stream = user.optJSONObject("stream");
                if (stream != null) {
                    st.live = true;
                    st.viewers = stream.optLong("viewersCount", 0L);
                    st.title = stream.optString("title", "");
                    st.startedAt = stream.optString("createdAt", "");
                    JSONObject game = stream.optJSONObject("game");
                    st.category = game != null ? game.optString("name", "") : "";
                }
                return st;
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    // ---------------- followed live channels ----------------
    static FollowsResult fetchFollowedChannels(Auth auth) {
        FollowsResult result = new FollowsResult();
        if (auth == null || !auth.isLoggedIn()) {
            result.notLoggedIn = true;
            return result;
        }
        result.accountLogin = auth.accountLogin == null ? "" : auth.accountLogin;

        // The paginated legacy follows query returns every followed channel with its title,
        // category, avatar and viewer count. Prefer it so no followed channel is dropped.
        FollowsResult legacy = fetchLegacyFollows(auth);
        if (legacy.error == null && !legacy.notLoggedIn) {
            if (result.accountLogin != null && !result.accountLogin.isEmpty()
                    && (legacy.accountLogin == null || legacy.accountLogin.isEmpty())) {
                legacy.accountLogin = result.accountLogin;
            }
            boolean needsEnrich = false;
            for (int i = 0; i < legacy.channels.size(); i++) {
                Channel ch = legacy.channels.get(i);
                if (ch.live && (ch.title == null || ch.title.isEmpty())) {
                    needsEnrich = true;
                    break;
                }
            }
            if (needsEnrich) {
                enrichChannels(auth, legacy.channels);
            }
            return legacy;
        }

        String sideError;
        try {
            String body = buildSideNavRequest();
            GqlResponse resp = sendGql(auth, body);
            if (resp.code == 401 || resp.code == 403) {
                result.notLoggedIn = true;
                return result;
            }
            if (resp.code != 200) {
                sideError = "Twitch returned HTTP " + resp.code + ".";
            } else {
                sideError = parseSideNavResponse(resp.body, result);
            }
        } catch (Exception e) {
            sideError = "Could not reach Twitch.";
        }

        if (result.notLoggedIn) {
            if (legacy.error == null && !legacy.notLoggedIn) {
                return legacy;
            }
            return result;
        }
        if (sideError == null) {
            enrichChannels(auth, result.channels);
            return result;
        }

        if (legacy.error == null && !legacy.notLoggedIn) {
            if (result.accountLogin != null && !result.accountLogin.isEmpty()
                    && (legacy.accountLogin == null || legacy.accountLogin.isEmpty())) {
                legacy.accountLogin = result.accountLogin;
            }
            return legacy;
        }
        result.error = legacy.error != null ? legacy.error : sideError;
        return result;
    }

    private static String buildSideNavRequest() throws Exception {
        JSONObject rec = new JSONObject();
        rec.put("platform", "web");
        rec.put("clientApp", "twilight");
        rec.put("location", "home");
        rec.put("referrerDomain", "player.twitch.tv");
        rec.put("viewportHeight", 452);
        rec.put("viewportWidth", 803);
        String[] nulls = new String[] {
                "channelName", "categorySlug", "lastChannelName", "lastCategorySlug",
                "pageviewContent", "pageviewContentType", "pageviewLocation", "pageviewMedium",
                "previousPageviewContent", "previousPageviewContentType", "previousPageviewLocation",
                "previousPageviewMedium"
        };
        for (String key : nulls) {
            rec.put(key, JSONObject.NULL);
        }
        JSONObject input = new JSONObject();
        input.put("recommendationContext", rec);
        input.put("followSortOrder", "RECS");

        JSONObject variables = new JSONObject();
        variables.put("input", input);
        variables.put("creatorAnniversariesFeature", true);
        variables.put("withFreeformTags", false);

        JSONObject persisted = new JSONObject();
        persisted.put("version", 1);
        persisted.put("sha256Hash", SIDENAV_HASH);
        JSONObject extensions = new JSONObject();
        extensions.put("persistedQuery", persisted);

        JSONObject op = new JSONObject();
        op.put("operationName", "SideNav");
        op.put("variables", variables);
        op.put("extensions", extensions);

        JSONArray arr = new JSONArray();
        arr.put(op);
        return arr.toString();
    }

    private static String parseSideNavResponse(String text, FollowsResult result) {
        try {
            JSONArray root = new JSONArray(text);
            JSONObject first = root.optJSONObject(0);
            if (first == null) {
                return "Twitch returned an empty response.";
            }
            if (first.has("errors")) {
                String message = extractErrorMessage(first.opt("errors"));
                if (message.toLowerCase(Locale.US).contains("integrity")) {
                    message = "Twitch rejected the followed-channels request.";
                }
                return message.isEmpty() ? "Twitch returned an error." : message;
            }
            JSONObject data = first.optJSONObject("data");
            JSONObject sideNav = data != null ? data.optJSONObject("sideNav") : null;
            JSONObject sections = sideNav != null ? sideNav.optJSONObject("sections") : null;
            if (sections == null) {
                result.notLoggedIn = true;
                return null;
            }
            JSONObject followedSection = null;
            JSONArray secEdges = sections.optJSONArray("edges");
            if (secEdges != null) {
                for (int i = 0; i < secEdges.length(); i++) {
                    JSONObject edge = secEdges.optJSONObject(i);
                    JSONObject node = edge != null ? edge.optJSONObject("node") : null;
                    if (node == null) {
                        continue;
                    }
                    String id = node.optString("id", "").toLowerCase(Locale.US);
                    JSONObject title = node.optJSONObject("title");
                    String titleText = title != null ? title.optString("fallbackLocalizedTitle", "").toLowerCase(Locale.US) : "";
                    if (id.contains("followed-channels") || titleText.contains("followed")) {
                        followedSection = node;
                        break;
                    }
                }
            }
            if (followedSection == null) {
                result.notLoggedIn = true;
                return null;
            }
            List<Channel> channels = new ArrayList<>();
            HashSet<String> seen = new HashSet<>();
            JSONObject content = followedSection.optJSONObject("content");
            JSONArray edges = content != null ? content.optJSONArray("edges") : null;
            if (edges != null) {
                for (int i = 0; i < edges.length(); i++) {
                    JSONObject edge = edges.optJSONObject(i);
                    JSONObject node = edge != null ? edge.optJSONObject("node") : null;
                    if (node == null) {
                        continue;
                    }
                    JSONObject broadcaster = node.optJSONObject("broadcaster");
                    if (broadcaster == null) {
                        continue;
                    }
                    String login = broadcaster.optString("login", "").trim().toLowerCase(Locale.US);
                    if (login.isEmpty() || !seen.add(login)) {
                        continue;
                    }
                    Channel ch = new Channel();
                    ch.login = login;
                    ch.displayName = broadcaster.optString("displayName", "");
                    if (ch.displayName.isEmpty()) {
                        ch.displayName = login;
                    }
                    ch.viewers = node.optLong("viewersCount", 0L);
                    ch.avatarUrl = broadcaster.optString("profileImageURL", "");
                    if (ch.avatarUrl.isEmpty()) {
                        ch.avatarUrl = node.optString("profileImageURL", "");
                    }
                    JSONObject game = node.optJSONObject("game");
                    ch.gameName = game != null ? game.optString("name", "") : "";
                    JSONObject stream = node.optJSONObject("stream");
                    if (stream != null) {
                        if (ch.gameName.isEmpty()) {
                            JSONObject streamGame = stream.optJSONObject("game");
                            ch.gameName = streamGame != null ? streamGame.optString("name", "") : "";
                        }
                        ch.title = stream.optString("title", "");
                        ch.startedAt = stream.optString("createdAt", "");
                    }
                    if (ch.title.isEmpty()) {
                        ch.title = node.optString("title", "");
                    }
                    channels.add(ch);
                }
            }
            sortChannels(channels);
            result.channels = channels;
            return null;
        } catch (Exception e) {
            return "Twitch returned an invalid response.";
        }
    }

    private static FollowsResult fetchLegacyFollows(Auth auth) {
        FollowsResult result = new FollowsResult();
        List<Channel> channels = new ArrayList<>();
        HashSet<String> seen = new HashSet<>();
        String cursor = "";
        String accountLogin = "";
        try {
            for (int page = 0; page < FOLLOWS_MAX_PAGES; page++) {
                JSONObject payload = new JSONObject();
                payload.put("query", LEGACY_FOLLOWS_QUERY);
                JSONObject variables = new JSONObject();
                variables.put("limit", FOLLOWS_PAGE_SIZE);
                variables.put("cursor", cursor.isEmpty() ? JSONObject.NULL : cursor);
                payload.put("variables", variables);
                GqlResponse resp = sendGql(auth, payload.toString());
                if (resp.code == 401 || resp.code == 403) {
                    if (page == 0) {
                        result.notLoggedIn = true;
                        return result;
                    }
                    break;
                }
                if (resp.code != 200) {
                    if (page == 0) {
                        result.error = "Twitch returned HTTP " + resp.code + ".";
                        return result;
                    }
                    break;
                }
                JSONObject root = new JSONObject(resp.body);
                if (root.has("errors")) {
                    if (page == 0) {
                        String message = extractErrorMessage(root.opt("errors"));
                        result.error = message.isEmpty() ? "Twitch returned an error." : message;
                        return result;
                    }
                    break;
                }
                JSONObject data = root.optJSONObject("data");
                JSONObject user = data != null ? data.optJSONObject("user") : null;
                JSONObject follows = user != null ? user.optJSONObject("follows") : null;
                if (follows == null) {
                    if (page == 0) {
                        result.notLoggedIn = true;
                        return result;
                    }
                    break;
                }
                if (page == 0) {
                    accountLogin = user.optString("login", "");
                }
                JSONArray edges = follows.optJSONArray("edges");
                if (edges != null) {
                    for (int i = 0; i < edges.length(); i++) {
                        JSONObject edge = edges.optJSONObject(i);
                        JSONObject node = edge != null ? edge.optJSONObject("node") : null;
                        if (node == null) {
                            continue;
                        }
                        String login = node.optString("login", "").trim().toLowerCase(Locale.US);
                        if (login.isEmpty() || !seen.add(login)) {
                            continue;
                        }
                        Channel ch = new Channel();
                        ch.login = login;
                        ch.displayName = node.optString("displayName", login);
                        ch.avatarUrl = node.optString("profileImageURL", "");
                        ch.order = channels.size();
                        JSONObject stream = node.optJSONObject("stream");
                        if (stream != null) {
                            ch.live = true;
                            ch.viewers = stream.optLong("viewersCount", 0L);
                            ch.title = stream.optString("title", "");
                            ch.startedAt = stream.optString("createdAt", "");
                            JSONObject game = stream.optJSONObject("game");
                            ch.gameName = game != null ? game.optString("name", "") : "";
                        } else {
                            ch.live = false;
                            ch.viewers = 0L;
                            ch.title = "";
                            ch.startedAt = "";
                            ch.gameName = "";
                        }
                        channels.add(ch);
                    }
                }
                JSONObject pageInfo = follows.optJSONObject("pageInfo");
                boolean hasNext = pageInfo != null && pageInfo.optBoolean("hasNextPage", false);
                String endCursor = pageInfo != null ? pageInfo.optString("endCursor", "") : "";
                if (!hasNext || endCursor.isEmpty() || endCursor.equals(cursor)) {
                    break;
                }
                cursor = endCursor;
            }
            sortChannels(channels);
            result.channels = channels;
            result.accountLogin = accountLogin;
        } catch (Exception e) {
            if (!channels.isEmpty()) {
                sortChannels(channels);
                result.channels = channels;
                result.accountLogin = accountLogin;
                result.error = null;
            } else {
                result.error = "Could not reach Twitch.";
            }
        }
        return result;
    }

    private static String extractErrorMessage(Object errorsValue) {
        if (errorsValue instanceof JSONArray) {
            JSONArray arr = (JSONArray) errorsValue;
            if (arr.length() > 0) {
                JSONObject first = arr.optJSONObject(0);
                if (first != null) {
                    String msg = first.optString("message", "");
                    if (!msg.isEmpty()) {
                        return msg;
                    }
                }
            }
        }
        return "Twitch returned an error.";
    }

    private static void sortChannels(List<Channel> channels) {
        Collections.sort(channels, new Comparator<Channel>() {
            @Override
            public int compare(Channel a, Channel b) {
                int c = Long.compare(b.viewers, a.viewers);
                if (c != 0) {
                    return c;
                }
                return a.displayName.compareToIgnoreCase(b.displayName);
            }
        });
    }

    static String thumbnailUrl(String login) {
        String ch = sanitizeLogin(login);
        if (ch.isEmpty()) {
            return "";
        }
        return "https://static-cdn.jtvnw.net/previews-ttv/live_user_" + ch + "-320x180.jpg";
    }

    /** All channel logins the logged-in user follows (used to sync Follow/Unfollow labels). */
    static Set<String> fetchFollowedLogins(Auth auth) {
        Set<String> out = new HashSet<>();
        if (auth == null || !auth.isLoggedIn()) {
            return out;
        }
        String query = "query FollowedLogins($cursor: Cursor) { user { follows(first: 100, after: $cursor) "
                + "{ edges { node { login } } pageInfo { hasNextPage endCursor } } } }";
        String cursor = "";
        try {
            for (int page = 0; page < FOLLOWS_MAX_PAGES; page++) {
                JSONObject payload = new JSONObject();
                payload.put("query", query);
                JSONObject variables = new JSONObject();
                variables.put("cursor", cursor.isEmpty() ? JSONObject.NULL : cursor);
                payload.put("variables", variables);
                GqlResponse resp = sendGql(auth, payload.toString());
                if (resp.code != 200 || resp.body == null || resp.body.isEmpty()) {
                    break;
                }
                JSONObject root = new JSONObject(resp.body);
                if (root.has("errors")) {
                    break;
                }
                JSONObject data = root.optJSONObject("data");
                JSONObject user = data != null ? data.optJSONObject("user") : null;
                JSONObject follows = user != null ? user.optJSONObject("follows") : null;
                JSONArray edges = follows != null ? follows.optJSONArray("edges") : null;
                if (edges != null) {
                    for (int i = 0; i < edges.length(); i++) {
                        JSONObject edge = edges.optJSONObject(i);
                        JSONObject node = edge != null ? edge.optJSONObject("node") : null;
                        if (node == null) {
                            continue;
                        }
                        String login = sanitizeLogin(node.optString("login", ""));
                        if (!login.isEmpty()) {
                            out.add(login);
                        }
                    }
                }
                JSONObject pageInfo = follows != null ? follows.optJSONObject("pageInfo") : null;
                boolean hasNext = pageInfo != null && pageInfo.optBoolean("hasNextPage", false);
                String endCursor = pageInfo != null ? pageInfo.optString("endCursor", "") : "";
                if (!hasNext || endCursor.isEmpty() || endCursor.equals(cursor)) {
                    break;
                }
                cursor = endCursor;
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    /** Fill title/category/avatar/startedAt for followed channels in batched GQL calls. */
    private static void enrichChannels(Auth auth, List<Channel> channels) {
        if (auth == null || !auth.isLoggedIn() || channels == null || channels.isEmpty()) {
            return;
        }
        boolean changed = false;
        for (int start = 0; start < channels.size(); start += 40) {
            int count = Math.min(40, channels.size() - start);
            StringBuilder query = new StringBuilder("query {");
            for (int j = 0; j < count; j++) {
                String login = sanitizeLogin(channels.get(start + j).login);
                if (login.isEmpty()) {
                    continue;
                }
                query.append(" c").append(j).append(": user(login: \"").append(login)
                        .append("\") { id displayName profileImageURL(width: 70) ")
                        .append("stream { title viewersCount createdAt game { name } } }");
            }
            query.append(" }");
            try {
                JSONObject payload = new JSONObject();
                payload.put("query", query.toString());
                GqlResponse resp = sendGql(auth, payload.toString());
                if (resp.code != 200 || resp.body == null || resp.body.isEmpty()) {
                    continue;
                }
                JSONObject root = new JSONObject(resp.body);
                if (root.has("errors")) {
                    continue;
                }
                JSONObject data = root.optJSONObject("data");
                if (data == null) {
                    continue;
                }
                for (int j = 0; j < count; j++) {
                    Channel ch = channels.get(start + j);
                    JSONObject user = data.optJSONObject("c" + j);
                    if (user == null) {
                        continue;
                    }
                    String display = user.optString("displayName", "");
                    if (!display.isEmpty()) {
                        ch.displayName = display;
                    }
                    String avatar = user.optString("profileImageURL", "");
                    if (!avatar.isEmpty()) {
                        ch.avatarUrl = avatar;
                    }
                    JSONObject stream = user.optJSONObject("stream");
                    if (stream != null) {
                        String title = stream.optString("title", "");
                        if (!title.isEmpty()) {
                            ch.title = title;
                        }
                        ch.viewers = stream.optLong("viewersCount", ch.viewers);
                        String started = stream.optString("createdAt", "");
                        if (!started.isEmpty()) {
                            ch.startedAt = started;
                        }
                        JSONObject game = stream.optJSONObject("game");
                        if (game != null) {
                            String name = game.optString("name", "");
                            if (!name.isEmpty()) {
                                ch.gameName = name;
                            }
                        }
                        changed = true;
                    }
                }
            } catch (Exception ignored) {
            }
        }
        if (changed) {
            sortChannels(channels);
        }
    }

    /** Helix channel search (live only) for auto-populating Browse as the user types. */
    static List<Channel> searchChannels(Auth auth, String rawQuery, int limit) {
        List<Channel> out = new ArrayList<>();
        if (auth == null || !auth.isLoggedIn() || rawQuery == null || rawQuery.trim().isEmpty()) {
            return out;
        }
        String q = rawQuery.trim();
        try {
            String encoded = URLEncoder.encode(q, "UTF-8");
            int count = Math.max(1, Math.min(100, limit));
            String url = "https://api.twitch.tv/helix/search/channels?query=" + encoded
                    + "&live_only=true&first=" + count;
            String clientId = auth.clientId != null && !auth.clientId.isEmpty() ? auth.clientId : CLIENT_ID;
            Request request = new Request.Builder()
                    .url(url)
                    .header("Authorization", "Bearer " + auth.token)
                    .header("Client-Id", clientId)
                    .header("Accept", "application/json")
                    .build();
            try (Response response = HTTP.newCall(request).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    return out;
                }
                JSONObject root = new JSONObject(response.body().string());
                JSONArray data = root.optJSONArray("data");
                if (data == null) {
                    return out;
                }
                HashSet<String> seen = new HashSet<>();
                for (int i = 0; i < data.length(); i++) {
                    JSONObject item = data.optJSONObject(i);
                    if (item == null) {
                        continue;
                    }
                    if (!item.optBoolean("is_live", true)) {
                        continue;
                    }
                    String login = sanitizeLogin(item.optString("broadcaster_login", ""));
                    if (login.isEmpty() || !seen.add(login)) {
                        continue;
                    }
                    Channel ch = new Channel();
                    ch.login = login;
                    ch.displayName = item.optString("display_name", login);
                    if (ch.displayName.isEmpty()) {
                        ch.displayName = login;
                    }
                    ch.title = item.optString("title", "");
                    ch.gameName = item.optString("game_name", "");
                    ch.startedAt = item.optString("started_at", "");
                    String thumb = item.optString("thumbnail_url", "");
                    thumb = thumb.replace("{width}", "320").replace("{height}", "180");
                    // Helix search thumbnails are channel profile pictures.
                    ch.avatarUrl = thumb;
                    ch.thumbnailUrl = ch.live ? thumbnailUrl(login) : "";
                    ch.viewers = 0L;
                    out.add(ch);
                }
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    /** Search all Twitch channels/users (live and offline) for landing Browse search. */
    static List<Channel> searchAllChannels(Auth auth, String rawQuery, int limit) {
        List<Channel> out = new ArrayList<>();
        if (auth == null || !auth.isLoggedIn() || rawQuery == null || rawQuery.trim().isEmpty()) {
            return out;
        }
        String q = rawQuery.trim();
        try {
            String encoded = URLEncoder.encode(q, "UTF-8");
            int count = Math.max(1, Math.min(100, limit));
            String url = "https://api.twitch.tv/helix/search/channels?query=" + encoded
                    + "&live_only=false&first=" + count;
            String clientId = auth.clientId != null && !auth.clientId.isEmpty() ? auth.clientId : CLIENT_ID;
            Request request = new Request.Builder()
                    .url(url)
                    .header("Authorization", "Bearer " + auth.token)
                    .header("Client-Id", clientId)
                    .header("Accept", "application/json")
                    .build();
            try (Response response = HTTP.newCall(request).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    return out;
                }
                JSONObject root = new JSONObject(response.body().string());
                JSONArray data = root.optJSONArray("data");
                if (data == null) {
                    return out;
                }
                HashSet<String> seen = new HashSet<>();
                for (int i = 0; i < data.length(); i++) {
                    JSONObject item = data.optJSONObject(i);
                    if (item == null) {
                        continue;
                    }
                    String login = sanitizeLogin(item.optString("broadcaster_login", ""));
                    if (login.isEmpty() || !seen.add(login)) {
                        continue;
                    }
                    Channel ch = new Channel();
                    ch.login = login;
                    ch.displayName = item.optString("display_name", login);
                    if (ch.displayName.isEmpty()) {
                        ch.displayName = login;
                    }
                    ch.live = item.optBoolean("is_live", false);
                    ch.title = item.optString("title", "");
                    ch.gameName = item.optString("game_name", "");
                    ch.startedAt = item.optString("started_at", "");
                    String thumb = item.optString("thumbnail_url", "");
                    thumb = thumb.replace("{width}", "320").replace("{height}", "180");
                    ch.thumbnailUrl = ch.live ? thumb : "";
                    ch.viewers = 0L;
                    out.add(ch);
                }
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    /** Public top live streams list used by the landing / browse pages. Works with or without auth. */
    static List<Channel> fetchLiveStreams(Auth auth, int limit) {
        // Twitch GQL rejects streams(first: N) when N > 30.
        final int count = Math.max(1, Math.min(30, limit));
        List<Channel> out = new ArrayList<>();
        String query = "query { streams(first: " + count + ") { edges { node { id title viewersCount createdAt "
                + "broadcaster { login displayName profileImageURL(width: 70) } game { name } } } } }";
        String body;
        try {
            JSONObject payload = new JSONObject();
            payload.put("query", query);
            body = payload.toString();
        } catch (Exception e) {
            return out;
        }
        for (int attempt = 0; attempt < 2; attempt++) {
            Auth useAuth = attempt == 0 ? auth : null;
            try {
                GqlResponse resp = sendGql(useAuth, body);
                if (resp.code != 200 || resp.body == null || resp.body.isEmpty()) {
                    if (resp.code == 401 || resp.code == 403) {
                        continue;
                    }
                    continue;
                }
                JSONObject root = new JSONObject(resp.body);
                if (root.has("errors")) {
                    continue;
                }
                JSONObject data = root.optJSONObject("data");
                JSONObject streams = data != null ? data.optJSONObject("streams") : null;
                JSONArray edges = streams != null ? streams.optJSONArray("edges") : null;
                if (edges == null) {
                    continue;
                }
                HashSet<String> seen = new HashSet<>();
                for (int i = 0; i < edges.length(); i++) {
                    JSONObject edge = edges.optJSONObject(i);
                    JSONObject node = edge != null ? edge.optJSONObject("node") : null;
                    if (node == null) {
                        continue;
                    }
                    JSONObject broadcaster = node.optJSONObject("broadcaster");
                    if (broadcaster == null) {
                        continue;
                    }
                    String login = sanitizeLogin(broadcaster.optString("login", ""));
                    if (login.isEmpty() || !seen.add(login)) {
                        continue;
                    }
                    Channel ch = new Channel();
                    ch.login = login;
                    ch.displayName = broadcaster.optString("displayName", login);
                    if (ch.displayName.isEmpty()) {
                        ch.displayName = login;
                    }
                    ch.avatarUrl = broadcaster.optString("profileImageURL", "");
                    ch.title = node.optString("title", "");
                    ch.startedAt = node.optString("createdAt", "");
                    ch.viewers = node.optLong("viewersCount", 0L);
                    JSONObject game = node.optJSONObject("game");
                    ch.gameName = game != null ? game.optString("name", "") : "";
                    out.add(ch);
                }
                sortChannels(out);
                return out;
            } catch (Exception ignored) {
            }
        }
        return out;
    }

    private static final String MOBILE_CLIENT_VERSION = "cc36cf02-8ad4-4f3e-bd82-82b2c84f33af";
    private static final String MOBILE_DEVICE_ID = java.util.UUID.randomUUID().toString().replace("-", "");

    private static GqlResponse sendMobileGql(Auth auth, String body) throws IOException {
        Request.Builder rb = new Request.Builder()
                .url(GQL_URL)
                .post(RequestBody.create(body, MediaType.parse("text/plain; charset=utf-8")))
                .header("Client-Id", CLIENT_ID)
                .header("Client-Version", MOBILE_CLIENT_VERSION)
                .header("X-Device-Id", MOBILE_DEVICE_ID)
                .header("Accept", "application/json")
                .header("Referer", "https://m.twitch.tv/")
                .header("Origin", "https://m.twitch.tv")
                .header("Accept-Language", "en-US")
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Mobile Safari/537.36");
        if (auth != null && auth.token != null && !auth.token.isEmpty()) {
            rb.header("Authorization", "OAuth " + auth.token);
        }
        try (Response response = HTTP.newCall(rb.build()).execute()) {
            GqlResponse out = new GqlResponse();
            out.code = response.code();
            out.body = response.body() != null ? response.body().string() : "";
            return out;
        }
    }

    private static String fixBoxArt(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.replace("{width}", "285").replace("{height}", "380");
    }

    private static Channel parseStreamNode(JSONObject node, int order) {
        if (node == null) {
            return null;
        }
        JSONObject broadcaster = node.optJSONObject("broadcaster");
        if (broadcaster == null) {
            return null;
        }
        String login = sanitizeLogin(broadcaster.optString("login", ""));
        if (login.isEmpty()) {
            return null;
        }
        Channel ch = new Channel();
        ch.login = login;
        ch.displayName = broadcaster.optString("displayName", login);
        if (ch.displayName.isEmpty()) {
            ch.displayName = login;
        }
        ch.avatarUrl = broadcaster.optString("profileImageURL", "");
        JSONObject bs = broadcaster.optJSONObject("broadcastSettings");
        ch.title = bs != null ? bs.optString("title", "") : node.optString("title", "");
        ch.viewers = node.optLong("viewersCount", 0L);
        ch.startedAt = node.optString("createdAt", "");
        JSONObject game = node.optJSONObject("game");
        ch.gameName = game != null ? game.optString("name", "") : "";
        String preview = node.optString("previewImageURL", "");
        if (!preview.isEmpty()) {
            ch.thumbnailUrl = preview.replace("{width}", "320").replace("{height}", "180");
        }
        ch.live = true;
        ch.order = order;
        return ch;
    }

    private static Category parseCategoryNode(JSONObject node) {
        if (node == null) {
            return null;
        }
        Category c = new Category();
        c.id = node.optString("id", "");
        c.name = node.optString("name", "");
        c.displayName = node.optString("displayName", c.name);
        c.slug = node.optString("slug", "");
        c.boxArtUrl = fixBoxArt(node.optString("boxArtURL", ""));
        if (c.boxArtUrl.isEmpty() && !c.id.isEmpty()) {
            c.boxArtUrl = "https://static-cdn.jtvnw.net/ttv-boxart/" + c.id + "-285x380.jpg";
        }
        c.viewers = node.optLong("viewersCount", 0L);
        return c.displayName.isEmpty() ? null : c;
    }

    /** Twitch mobile front page shelves (categories and live channel carousels), 8 items per shelf. */
    static List<Shelf> fetchFrontShelves(Auth auth) {
        return fetchShelves(auth, 8);
    }

    /** Loads more items for one shelf only (used by the shelf More page). */
    static Shelf fetchShelfMore(Auth auth, String shelfTitle, int limit) {
        if (shelfTitle == null || shelfTitle.trim().isEmpty()) {
            return null;
        }
        String key = shelfTitle.replaceAll("\\s+", " ").trim().toLowerCase(Locale.US);
        List<Shelf> shelves = fetchShelves(auth, Math.max(10, Math.min(limit, 50)));
        for (int i = 0; i < shelves.size(); i++) {
            Shelf s = shelves.get(i);
            String sk = s.title == null ? "" : s.title.replaceAll("\\s+", " ").trim().toLowerCase(Locale.US);
            if (sk.equals(key)) {
                return s;
            }
        }
        return null;
    }

    private static List<Shelf> fetchShelves(Auth auth, int itemsPerRow) {
        List<Shelf> out = new ArrayList<>();
        try {
            int perRow = Math.max(4, Math.min(itemsPerRow, 50));
            String op = "[{\"operationName\":\"MwebFrontPageQuery\",\"variables\":{\"first\":20,\"itemsPerRow\":" + perRow + ",\"platform\":\"mobile_web\",\"requestID\":\"\"},\"extensions\":{\"persistedQuery\":{\"version\":1,\"sha256Hash\":\"9d3a6396104b829d516c9c5a02c89bfe81c4b2453d34143ca2c1f1144d9afe50\"}}}]";
            GqlResponse resp = sendMobileGql(auth, op);
            JSONObject first = null;
            if (resp.code == 200 && resp.body != null && !resp.body.isEmpty()) {
                JSONArray root = new JSONArray(resp.body);
                first = root.optJSONObject(0);
            }
            if (first == null || first.has("errors") || first.optJSONObject("data") == null
                    || first.optJSONObject("data").optJSONObject("shelves") == null) {
                resp = sendMobileGql(null, op);
                if (resp.code != 200 || resp.body == null || resp.body.isEmpty()) {
                    return out;
                }
                JSONArray root = new JSONArray(resp.body);
                first = root.optJSONObject(0);
            }
            if (first == null || first.has("errors")) {
                return out;
            }
            JSONObject data = first.optJSONObject("data");
            JSONObject shelves = data != null ? data.optJSONObject("shelves") : null;
            JSONArray edges = shelves != null ? shelves.optJSONArray("edges") : null;
            if (edges == null) {
                return out;
            }
            LinkedHashMap<String, Shelf> uniqueShelves = new LinkedHashMap<>();
            for (int i = 0; i < edges.length(); i++) {
                JSONObject edge = edges.optJSONObject(i);
                JSONObject node = edge != null ? edge.optJSONObject("node") : null;
                if (node == null) {
                    continue;
                }
                JSONObject titleObj = node.optJSONObject("title");
                StringBuilder title = new StringBuilder();
                if (titleObj != null) {
                    JSONArray tokens = titleObj.optJSONArray("localizedTitleTokens");
                    if (tokens != null) {
                        for (int t = 0; t < tokens.length(); t++) {
                            JSONObject te = tokens.optJSONObject(t);
                            JSONObject tn = te != null ? te.optJSONObject("node") : null;
                            if (tn != null) {
                                title.append(tn.optString("text", ""));
                            }
                        }
                    }
                    if (title.length() == 0) {
                        title.append(titleObj.optString("fallbackLocalizedTitle", ""));
                    }
                }
                JSONObject content = node.optJSONObject("content");
                JSONArray items = content != null ? content.optJSONArray("edges") : null;
                if (items == null || items.length() == 0) {
                    continue;
                }
                String normalizedTitle = title.toString().replaceAll("\\s+", " ").trim();
                normalizedTitle = normalizedTitle.replaceAll("\\bchannels\\b", "Channels");
                String shelfKey = normalizedTitle.toLowerCase(Locale.US);
                Shelf shelf = uniqueShelves.get(shelfKey);
                if (shelf == null) {
                    shelf = new Shelf();
                    shelf.title = normalizedTitle;
                    uniqueShelves.put(shelfKey, shelf);
                }
                for (int j = 0; j < items.length(); j++) {
                    JSONObject ie = items.optJSONObject(j);
                    JSONObject in = ie != null ? ie.optJSONObject("node") : null;
                    if (in == null) {
                        continue;
                    }
                    String type = in.optString("__typename", "");
                    if ("Game".equals(type)) {
                        Category c = parseCategoryNode(in);
                        if (c != null) {
                            boolean seenCat = false;
                            for (int k = 0; k < shelf.categories.size(); k++) {
                                if (c.id.equals(shelf.categories.get(k).id)) {
                                    seenCat = true;
                                    break;
                                }
                            }
                            if (!seenCat) {
                                shelf.categories.add(c);
                            }
                            shelf.categoryShelf = true;
                        }
                    } else if ("Stream".equals(type)) {
                        Channel ch = parseStreamNode(in, j);
                        if (ch != null) {
                            boolean seenCh = false;
                            for (int k = 0; k < shelf.channels.size(); k++) {
                                if (ch.login.equals(shelf.channels.get(k).login)) {
                                    seenCh = true;
                                    break;
                                }
                            }
                            if (!seenCh) {
                                shelf.channels.add(ch);
                            }
                        }
                    }
                }
            }
            for (Shelf shelf : uniqueShelves.values()) {
                if (!shelf.categories.isEmpty() || !shelf.channels.isEmpty()) {
                    out.add(shelf);
                }
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    /** Live streams for one selected category (up to 30). */
    static List<Channel> fetchCategoryStreams(Auth auth, String gameName, int limit) {
        List<Channel> out = new ArrayList<>();
        if (gameName == null || gameName.trim().isEmpty()) {
            return out;
        }
        int count = Math.max(1, Math.min(30, limit));
        String query = "query($name: String!) { game(name: $name) { id name displayName streams(first: " + count
                + ") { edges { node { id title viewersCount createdAt broadcaster { login displayName profileImageURL(width: 70) } game { name } } } } } }";
        try {
            JSONObject payload = new JSONObject();
            payload.put("query", query);
            JSONObject vars = new JSONObject();
            vars.put("name", gameName.trim());
            payload.put("variables", vars);
            GqlResponse resp = sendGql(auth, payload.toString());
            if (resp.code != 200 || resp.body == null || resp.body.isEmpty()) {
                return out;
            }
            JSONObject root = new JSONObject(resp.body);
            if (root.has("errors")) {
                return out;
            }
            JSONObject data = root.optJSONObject("data");
            JSONObject game = data != null ? data.optJSONObject("game") : null;
            JSONObject streams = game != null ? game.optJSONObject("streams") : null;
            JSONArray edges = streams != null ? streams.optJSONArray("edges") : null;
            if (edges == null) {
                return out;
            }
            HashSet<String> seen = new HashSet<>();
            for (int i = 0; i < edges.length(); i++) {
                JSONObject edge = edges.optJSONObject(i);
                JSONObject node = edge != null ? edge.optJSONObject("node") : null;
                Channel ch = parseStreamNode(node, i);
                if (ch == null || !seen.add(ch.login)) {
                    continue;
                }
                if (ch.gameName == null || ch.gameName.isEmpty()) {
                    ch.gameName = gameName.trim();
                }
                out.add(ch);
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    /** Categories followed by the logged-in Twitch user. */
    static List<Category> fetchFollowedCategories(Auth auth, int limit) {
        List<Category> out = new ArrayList<>();
        if (auth == null || !auth.isLoggedIn()) {
            return out;
        }
        int count = Math.max(1, Math.min(limit, 100));
        try {
            JSONObject payload = new JSONObject();
            payload.put("query", "query { user { login followedGames(first: " + count
                    + ") { nodes { id name displayName boxArtURL viewersCount } } } }");
            GqlResponse resp = sendGql(auth, payload.toString());
            if (resp.code != 200 || resp.body == null || resp.body.isEmpty()) {
                return out;
            }
            JSONObject root = new JSONObject(resp.body);
            if (root.has("errors")) {
                return out;
            }
            JSONObject data = root.optJSONObject("data");
            JSONObject user = data != null ? data.optJSONObject("user") : null;
            JSONObject followed = user != null ? user.optJSONObject("followedGames") : null;
            JSONArray nodes = followed != null ? followed.optJSONArray("nodes") : null;
            if (nodes == null) {
                return out;
            }
            for (int i = 0; i < nodes.length(); i++) {
                Category c = parseCategoryNode(nodes.optJSONObject(i));
                if (c != null) {
                    out.add(c);
                }
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    /** Top Twitch categories from the public GQL games list (with box art). */
    static List<Category> fetchTopCategories(Auth auth, int limit) {
        List<Category> out = new ArrayList<>();
        int count = Math.max(1, Math.min(limit, 100));
        try {
            JSONObject payload = new JSONObject();
            payload.put("query", "query { games(first: " + count + ") { edges { node { id name displayName boxArtURL(width: 285, height: 380) viewersCount } } } }");
            GqlResponse resp = sendGql(null, payload.toString());
            if (resp.code != 200 || resp.body == null || resp.body.isEmpty()) {
                return out;
            }
            JSONObject root = new JSONObject(resp.body);
            if (root.has("errors")) {
                return out;
            }
            JSONObject data = root.optJSONObject("data");
            JSONObject games = data != null ? data.optJSONObject("games") : null;
            JSONArray edges = games != null ? games.optJSONArray("edges") : null;
            if (edges == null) {
                return out;
            }
            for (int i = 0; i < edges.length(); i++) {
                JSONObject edge = edges.optJSONObject(i);
                JSONObject node = edge != null ? edge.optJSONObject("node") : null;
                if (node == null) {
                    continue;
                }
                Category c = new Category();
                c.id = node.optString("id", "");
                c.name = node.optString("name", "");
                c.displayName = node.optString("displayName", c.name);
                c.boxArtUrl = node.optString("boxArtURL", "");
                c.viewers = node.optLong("viewersCount", 0L);
                if (c.boxArtUrl.isEmpty() && !c.id.isEmpty()) {
                    c.boxArtUrl = "https://static-cdn.jtvnw.net/ttv-boxart/" + c.id + "-285x380.jpg";
                }
                if (!c.displayName.isEmpty()) {
                    out.add(c);
                }
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    /** Categories used to page Popular Clips (Twitch GQL clips pages after the first need an integrity token). */
    static final String[] CLIP_GAMES = new String[] {
            "Just Chatting", "Grand Theft Auto V", "League of Legends", "Counter-Strike",
            "Dota 2", "VALORANT", "Fortnite", "World of Warcraft", "Minecraft",
            "Apex Legends", "Rocket League", "Call of Duty: Warzone"
    };

    /** Popular clips from a public GQL category clips feed. */
    static List<Clip> fetchTopClips(Auth auth, int limit) {
        return fetchTopClipsForGame(auth, "Just Chatting", limit);
    }

    static List<Clip> fetchTopClipsForGame(Auth auth, String gameName, int limit) {
        List<Clip> out = new ArrayList<>();
        int count = Math.max(1, Math.min(limit, 30));
        String safeGame = gameName == null ? "Just Chatting" : gameName.replace("\\", "\\\\").replace("\"", "\\\"");
        try {
            JSONObject payload = new JSONObject();
            payload.put("query", "query { game(name: \"" + safeGame + "\") { clips(first: " + count + ") { edges { node { id slug title thumbnailURL duration viewCount broadcaster { login displayName profileImageURL(width: 70) } game { name } } } } } }");
            GqlResponse resp = sendGql(null, payload.toString());
            if (resp.code != 200 || resp.body == null || resp.body.isEmpty()) {
                return out;
            }
            JSONObject root = new JSONObject(resp.body);
            if (root.has("errors")) {
                return out;
            }
            JSONObject data = root.optJSONObject("data");
            JSONObject game = data != null ? data.optJSONObject("game") : null;
            JSONObject clips = game != null ? game.optJSONObject("clips") : null;
            JSONArray edges = clips != null ? clips.optJSONArray("edges") : null;
            if (edges == null) {
                return out;
            }
            for (int i = 0; i < edges.length(); i++) {
                JSONObject edge = edges.optJSONObject(i);
                JSONObject node = edge != null ? edge.optJSONObject("node") : null;
                if (node == null) {
                    continue;
                }
                Clip c = new Clip();
                c.id = node.optString("id", "");
                c.slug = node.optString("slug", "");
                c.title = node.optString("title", "");
                c.thumbnailUrl = node.optString("thumbnailURL", "");
                c.duration = node.optDouble("duration", 0.0);
                c.viewCount = node.optLong("viewCount", 0L);
                JSONObject broadcaster = node.optJSONObject("broadcaster");
                if (broadcaster != null) {
                    c.broadcasterLogin = sanitizeLogin(broadcaster.optString("login", ""));
                    c.broadcasterName = broadcaster.optString("displayName", c.broadcasterLogin);
                }
                JSONObject gameNode = node.optJSONObject("game");
                c.gameName = gameNode != null ? gameNode.optString("name", "") : "";
                if (!c.id.isEmpty()) {
                    out.add(c);
                }
            }
        } catch (Exception ignored) {
        }
        return out;
    }
}
