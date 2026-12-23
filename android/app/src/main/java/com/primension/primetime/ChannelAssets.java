package com.primension.primetime;

import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Fetches Twitch chat badges (global + channel via ivr.fi), 7TV / BetterTTV / FrankerFaceZ emotes
 * (global + active channel) and BTTV/FFZ badges for native Android chat rendering.
 */
final class ChannelAssets {
    static final class Assets {
        final Map<String, String> badges = new HashMap<>();
        final Map<String, String> emotes = new HashMap<>();
        final Map<String, String> emoteCategories = new HashMap<>();
        final Map<String, String> bttvBadges = new HashMap<>();
        final Map<String, String> ffzBadges = new HashMap<>();
    }

    static void putEmote(Map<String, String> map, Map<String, String> categories,
                         String code, String url, String category) {
        if (code == null || code.isEmpty() || url == null || url.isEmpty()) {
            return;
        }
        map.put(code, url);
        if (categories != null && category != null) {
            categories.put(code, category);
        }
    }

    private static final String CLIENT_ID = "kimne78kx3ncx6brgo4mv6wki5h1ko";
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private static final OkHttpClient HTTP = new OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build();

    private static Map<String, String> cachedBttvEmotes;
    private static Map<String, String> cachedFfzEmotes;
    private static Map<String, String> cachedBttvBadges;
    private static Map<String, String> cachedFfzBadges;

    private ChannelAssets() {
    }

    static Assets fetch(String channelLogin, boolean include7tv, boolean includeBttv, boolean includeFfz) {
        Assets out = new Assets();
        String login = FollowsClient.sanitizeLogin(channelLogin);

        // Global 7TV emote set.
        if (include7tv) {
            JSONObject global7tv = parseObject(httpGet("https://7tv.io/v3/emote-sets/global"));
            if (global7tv != null) {
                add7tvEmotes(global7tv.optJSONArray("emotes"), out.emotes, out.emoteCategories, "7TV");
            }
        }
        // Global BetterTTV + FrankerFaceZ emotes.
        if (includeBttv) {
            Map<String, String> bttv = getBttvGlobalEmotes();
            for (Map.Entry<String, String> e : bttv.entrySet()) {
                putEmote(out.emotes, out.emoteCategories, e.getKey(), e.getValue(), "BTTV");
            }
        }
        if (includeFfz) {
            Map<String, String> ffz = getFfzGlobalEmotes();
            for (Map.Entry<String, String> e : ffz.entrySet()) {
                putEmote(out.emotes, out.emoteCategories, e.getKey(), e.getValue(), "FFZ");
            }
        }

        // Twitch global badges (badge set id / version -> CDN 2x URL).
        parseBadges(httpGet("https://api.ivr.fi/v2/twitch/badges/global"), out.badges);
        // Third-party badges (BTTV by Twitch user id, FFZ by Twitch login).
        if (includeBttv) {
            out.bttvBadges.putAll(getBttvBadges());
        }
        if (includeFfz) {
            out.ffzBadges.putAll(getFfzBadges());
        }

        if (!login.isEmpty()) {
            // Channel-specific badges (bits tiers, custom channel badges...).
            parseBadges(httpGet("https://api.ivr.fi/v2/twitch/badges/channel?login=" + Uri.encode(login)), out.badges);

            if (include7tv || includeBttv || includeFfz) {
                // Channel 7TV / BTTV / FFZ assets need the numeric Twitch user id.
                String userId = fetchTwitchUserId(login);
                if (userId != null && !userId.isEmpty()) {
                    if (include7tv) {
                        JSONObject user7tv = parseObject(httpGet("https://7tv.io/v3/users/twitch/" + Uri.encode(userId)));
                        if (user7tv != null) {
                            add7tvSet(user7tv.optJSONObject("emote_set"), out.emotes,
                                    out.emoteCategories, "CURRENT STREAMER");
                        }
                    }
                    if (includeBttv) {
                        addBttvChannelEmotes(userId, out.emotes, out.emoteCategories);
                    }
                    if (includeFfz) {
                        addFfzChannelEmotes(userId, out.emotes, out.emoteCategories);
                    }
                }
            }
        }
        return out;
    }

    private static String fetchTwitchUserId(String login) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("query", "query($login:String!){user(login:$login){id}}");
            JSONObject vars = new JSONObject();
            vars.put("login", login);
            payload.put("variables", vars);
            Request request = new Request.Builder()
                    .url("https://gql.twitch.tv/gql")
                    .post(RequestBody.create(payload.toString(), JSON))
                    .header("Client-Id", CLIENT_ID)
                    .header("Accept", "application/json")
                    .build();
            String body = execute(request);
            if (body == null) {
                return null;
            }
            JSONObject root = new JSONObject(body);
            JSONObject data = root.optJSONObject("data");
            JSONObject user = data != null ? data.optJSONObject("user") : null;
            return user != null ? user.optString("id", "") : null;
        } catch (Exception e) {
            return null;
        }
    }

    // ---------------- 7TV ----------------
    private static void add7tvSet(JSONObject set, Map<String, String> map,
                                  Map<String, String> categories, String category) {
        if (set == null) {
            return;
        }
        add7tvEmotes(set.optJSONArray("emotes"), map, categories, category);
    }

    private static void add7tvEmotes(JSONArray emotes, Map<String, String> map,
                                     Map<String, String> categories, String category) {
        if (emotes == null) {
            return;
        }
        for (int i = 0; i < emotes.length(); i++) {
            try {
                JSONObject emote = emotes.optJSONObject(i);
                if (emote == null) {
                    continue;
                }
                String name = emote.optString("name", "");
                if (name.isEmpty()) {
                    continue;
                }
                JSONObject data = emote.optJSONObject("data");
                if (data == null) {
                    data = emote;
                }
                JSONObject host = data.optJSONObject("host");
                if (host == null) {
                    host = emote.optJSONObject("host");
                }
                String url = "";
                if (host != null && !host.optString("url", "").isEmpty()) {
                    String base = host.optString("url", "");
                    if (base.startsWith("//")) {
                        base = "https:" + base;
                    }
                    while (base.endsWith("/")) {
                        base = base.substring(0, base.length() - 1);
                    }
                    JSONArray files = host.optJSONArray("files");
                    String fileName = pick7tvFile(files);
                    url = fileName.isEmpty() ? base : base + "/" + fileName;
                } else {
                    String id = emote.optString("id", data.optString("id", ""));
                    if (!id.isEmpty()) {
                        url = "https://cdn.7tv.app/emote/" + id + "/2x.webp";
                    }
                }
                url = normalizeUrl(url);
                putEmote(map, categories, name, url, category);
            } catch (Exception ignored) {
            }
        }
    }

    private static String pick7tvFile(JSONArray files) {
        if (files == null || files.length() == 0) {
            return "";
        }
        String[] prefs = new String[] { "2x.webp", "2x.gif", "2x.png", "2x.avif", "1x.webp", "1x.gif", "1x.png", "1x.avif" };
        for (String pref : prefs) {
            for (int i = 0; i < files.length(); i++) {
                JSONObject f = files.optJSONObject(i);
                if (f != null && pref.equals(f.optString("name", ""))) {
                    return pref;
                }
            }
        }
        for (int i = 0; i < files.length(); i++) {
            JSONObject f = files.optJSONObject(i);
            if (f != null && f.optString("name", "").startsWith("2x")) {
                return f.optString("name", "");
            }
        }
        JSONObject first = files.optJSONObject(0);
        return first != null ? first.optString("name", "") : "";
    }

    // ---------------- BetterTTV ----------------
    private static synchronized Map<String, String> getBttvGlobalEmotes() {
        if (cachedBttvEmotes != null) {
            return cachedBttvEmotes;
        }
        Map<String, String> map = new HashMap<>();
        String body = httpGet("https://api.betterttv.net/3/cached/emotes/global");
        if (body != null) {
            try {
                addBttvEmotes(new JSONArray(body), map, null, null);
                cachedBttvEmotes = map;
            } catch (Exception ignored) {
            }
        }
        return map;
    }

    private static void addBttvChannelEmotes(String userId, Map<String, String> map,
                                              Map<String, String> categories) {
        JSONObject root = parseObject(httpGet("https://api.betterttv.net/3/cached/users/twitch/" + Uri.encode(userId)));
        if (root == null) {
            return;
        }
        addBttvEmotes(root.optJSONArray("channelEmotes"), map, categories, "CURRENT STREAMER");
        addBttvEmotes(root.optJSONArray("sharedEmotes"), map, categories, "CURRENT STREAMER");
    }

    private static void addBttvEmotes(JSONArray emotes, Map<String, String> map,
                                      Map<String, String> categories, String category) {
        if (emotes == null) {
            return;
        }
        for (int i = 0; i < emotes.length(); i++) {
            try {
                JSONObject emote = emotes.optJSONObject(i);
                if (emote == null) {
                    continue;
                }
                String code = emote.optString("code", "");
                String id = emote.optString("id", "");
                String type = emote.optString("imageType", "png");
                if (code.isEmpty() || id.isEmpty()) {
                    continue;
                }
                if (type.isEmpty()) {
                    type = "png";
                }
                putEmote(map, categories, code,
                        normalizeUrl("https://cdn.betterttv.net/emote/" + id + "/2x." + type), category);
            } catch (Exception ignored) {
            }
        }
    }

    private static synchronized Map<String, String> getBttvBadges() {
        if (cachedBttvBadges != null) {
            return cachedBttvBadges;
        }
        Map<String, String> map = new HashMap<>();
        String body = httpGet("https://api.betterttv.net/3/cached/badges");
        if (body != null) {
            try {
                JSONArray arr = new JSONArray(body);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject item = arr.optJSONObject(i);
                    if (item == null) {
                        continue;
                    }
                    String providerId = item.optString("providerId", "");
                    JSONObject badge = item.optJSONObject("badge");
                    if (providerId.isEmpty() || badge == null) {
                        continue;
                    }
                    String url = normalizeUrl(badge.optString("svg", badge.optString("png", badge.optString("image", ""))));
                    if (!url.isEmpty()) {
                        map.put(providerId, url);
                    }
                }
                cachedBttvBadges = map;
            } catch (Exception ignored) {
            }
        }
        return map;
    }

    // ---------------- FrankerFaceZ ----------------
    private static synchronized Map<String, String> getFfzGlobalEmotes() {
        if (cachedFfzEmotes != null) {
            return cachedFfzEmotes;
        }
        Map<String, String> map = new HashMap<>();
        JSONObject root = parseObject(httpGet("https://api.frankerfacez.com/v1/set/global"));
        if (root != null) {
            addFfzSets(root.optJSONObject("sets"), map, null, null);
            cachedFfzEmotes = map;
        }
        return map;
    }

    private static void addFfzChannelEmotes(String userId, Map<String, String> map,
                                            Map<String, String> categories) {
        JSONObject root = parseObject(httpGet("https://api.frankerfacez.com/v1/room/id/" + Uri.encode(userId)));
        if (root != null) {
            addFfzSets(root.optJSONObject("sets"), map, categories, "CURRENT STREAMER");
        }
    }

    private static void addFfzSets(JSONObject sets, Map<String, String> map,
                                   Map<String, String> categories, String category) {
        if (sets == null) {
            return;
        }
        try {
            Iterator<String> keys = sets.keys();
            while (keys.hasNext()) {
                JSONObject set = sets.optJSONObject(keys.next());
                if (set == null) {
                    continue;
                }
                JSONArray emoticons = set.optJSONArray("emoticons");
                if (emoticons == null) {
                    continue;
                }
                for (int i = 0; i < emoticons.length(); i++) {
                    JSONObject emote = emoticons.optJSONObject(i);
                    if (emote == null || emote.optBoolean("hidden", false)) {
                        continue;
                    }
                    String name = emote.optString("name", "");
                    JSONObject urls = emote.optJSONObject("urls");
                    if (name.isEmpty() || urls == null) {
                        continue;
                    }
                    String url = urls.optString("2", "");
                    if (url.isEmpty()) {
                        url = urls.optString("4", urls.optString("1", ""));
                    }
                    url = normalizeUrl(url);
                    putEmote(map, categories, name, url, category);
                }
            }
        } catch (Exception ignored) {
        }
    }

    private static synchronized Map<String, String> getFfzBadges() {
        if (cachedFfzBadges != null) {
            return cachedFfzBadges;
        }
        Map<String, String> map = new HashMap<>();
        JSONObject root = parseObject(httpGet("https://api.frankerfacez.com/v1/badges"));
        if (root != null) {
            try {
                Map<String, String> urlsByBadgeId = new HashMap<>();
                JSONArray badges = root.optJSONArray("badges");
                if (badges != null) {
                    for (int i = 0; i < badges.length(); i++) {
                        JSONObject badge = badges.optJSONObject(i);
                        if (badge == null) {
                            continue;
                        }
                        String id = badge.optString("id", "");
                        JSONObject urls = badge.optJSONObject("urls");
                        String url = urls != null ? urls.optString("2", urls.optString("4", urls.optString("1", ""))) : "";
                        if (url.isEmpty()) {
                            url = badge.optString("image", "");
                        }
                        url = normalizeUrl(url);
                        if (!id.isEmpty() && !url.isEmpty()) {
                            urlsByBadgeId.put(id, url);
                        }
                    }
                }
                JSONObject users = root.optJSONObject("users");
                if (users != null) {
                    Iterator<String> keys = users.keys();
                    while (keys.hasNext()) {
                        String badgeId = keys.next();
                        String url = urlsByBadgeId.get(badgeId);
                        JSONArray logins = users.optJSONArray(badgeId);
                        if (url == null || logins == null) {
                            continue;
                        }
                        for (int i = 0; i < logins.length(); i++) {
                            String login = logins.optString(i, "").trim().toLowerCase(Locale.US);
                            if (!login.isEmpty()) {
                                map.put(login, url);
                            }
                        }
                    }
                }
                cachedFfzBadges = map;
            } catch (Exception ignored) {
            }
        }
        return map;
    }

    // ---------------- Twitch badges (ivr.fi) ----------------
    private static void parseBadges(String body, Map<String, String> map) {
        if (body == null) {
            return;
        }
        try {
            JSONArray sets;
            String trimmed = body.trim();
            if (trimmed.startsWith("[")) {
                sets = new JSONArray(trimmed);
            } else {
                JSONObject root = new JSONObject(trimmed);
                sets = root.optJSONArray("badge_sets");
                if (sets == null) {
                    return;
                }
            }
            for (int i = 0; i < sets.length(); i++) {
                JSONObject set = sets.optJSONObject(i);
                if (set == null) {
                    continue;
                }
                String setId = set.optString("set_id", set.optString("setID", ""));
                if (setId.isEmpty()) {
                    continue;
                }
                JSONArray versions = set.optJSONArray("versions");
                if (versions == null) {
                    continue;
                }
                for (int v = 0; v < versions.length(); v++) {
                    JSONObject ver = versions.optJSONObject(v);
                    if (ver == null) {
                        continue;
                    }
                    String version = ver.optString("id", "");
                    if (version.isEmpty()) {
                        continue;
                    }
                    String url = ver.optString("image_url_2x", "");
                    if (url.isEmpty()) {
                        url = ver.optString("image_url_1x", "");
                    }
                    if (!url.isEmpty()) {
                        map.put(setId + "/" + version, url);
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    private static String normalizeUrl(String raw) {
        if (raw == null) {
            return "";
        }
        String url = raw.trim();
        if (url.startsWith("//")) {
            url = "https:" + url;
        }
        return url;
    }

    private static JSONObject parseObject(String body) {
        if (body == null) {
            return null;
        }
        try {
            return new JSONObject(body);
        } catch (Exception e) {
            return null;
        }
    }

    private static String httpGet(String url) {
        try {
            Request request = new Request.Builder()
                    .url(url)
                    .header("User-Agent", "SpectrumPlayerForTwitch-Android")
                    .header("Accept", "application/json")
                    .build();
            return execute(request);
        } catch (Exception e) {
            return null;
        }
    }

    private static String execute(Request request) {
        try (Response response = HTTP.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                return null;
            }
            return response.body().string();
        } catch (Exception e) {
            return null;
        }
    }
}
