package com.primension.primetime;

import android.net.Uri;

import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.FormBody;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Twitch OAuth 2.0 Device Code Grant login.
 *
 * Twitch's web login page uses Kasada browser integrity checks and rejects Android WebViews with
 * "Your browser is not currently supported". The device flow moves the actual sign-in to the
 * user's real browser (Chrome), while the app polls Twitch for the resulting OAuth token.
 */
final class DeviceAuthClient {
    static final String CLIENT_ID = "ue6666qo983tsx6so1t0vnawi233wa";
    private static final String SCOPES = "chat:read chat:edit user:read:follows";
    private static final String DEVICE_URL = "https://id.twitch.tv/oauth2/device";
    private static final String TOKEN_URL = "https://id.twitch.tv/oauth2/token";
    private static final String ACTIVATE_URL = "https://www.twitch.tv/activate";
    private static final String GQL_URL = "https://gql.twitch.tv/gql";
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    private static final OkHttpClient HTTP = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build();

    private DeviceAuthClient() {
    }

    static final class DeviceCode {
        String deviceCode = "";
        String userCode = "";
        String verificationUri = ACTIVATE_URL;
        int interval = 5;
        long expiresIn = 1800L;
        String error;

        String browserUrl() {
            String base = verificationUri == null || verificationUri.isEmpty() ? ACTIVATE_URL : verificationUri;
            String sep = base.contains("?") ? "&" : "?";
            return base + sep + "public=true&device-code=" + Uri.encode(userCode);
        }
    }

    static final class TokenResult {
        boolean success;
        boolean pending;
        String accessToken;
        String refreshToken;
        String login;
        String displayName;
        String userId;
        long expiresAt;
        int interval;
        String error;
        boolean sessionExpired;
    }

    static DeviceCode requestDeviceCode() {
        DeviceCode out = new DeviceCode();
        RequestBody form = new FormBody.Builder()
                .add("client_id", CLIENT_ID)
                .add("scopes", SCOPES)
                .build();
        Request request = new Request.Builder()
                .url(DEVICE_URL)
                .post(form)
                .header("Accept", "application/json")
                .build();
        try (Response response = HTTP.newCall(request).execute()) {
            String text = response.body() != null ? response.body().string() : "";
            if (!response.isSuccessful()) {
                out.error = parseErrorMessage(text, "Could not start Twitch login (HTTP " + response.code() + ").");
                return out;
            }
            JSONObject root = new JSONObject(text);
            out.deviceCode = root.optString("device_code", "");
            out.userCode = root.optString("user_code", "");
            out.verificationUri = root.optString("verification_uri", ACTIVATE_URL);
            out.interval = Math.max(1, root.optInt("interval", 5));
            out.expiresIn = Math.max(60L, root.optLong("expires_in", 1800L));
            if (out.deviceCode.isEmpty() || out.userCode.isEmpty()) {
                out.error = "Twitch did not return a login code. Please try again.";
            }
        } catch (Exception e) {
            out.error = "Could not reach Twitch. Check your connection and try again.";
        }
        return out;
    }

    static TokenResult pollToken(DeviceCode code) {
        TokenResult out = new TokenResult();
        if (code == null || code.deviceCode == null || code.deviceCode.isEmpty()) {
            out.error = "Login code is missing. Please try again.";
            return out;
        }
        RequestBody form = new FormBody.Builder()
                .add("client_id", CLIENT_ID)
                .add("device_code", code.deviceCode)
                .add("grant_type", "urn:ietf:params:oauth:grant-type:device_code")
                .build();
        Request request = new Request.Builder()
                .url(TOKEN_URL)
                .post(form)
                .header("Accept", "application/json")
                .build();
        try (Response response = HTTP.newCall(request).execute()) {
            String text = response.body() != null ? response.body().string() : "";
            if (response.isSuccessful()) {
                JSONObject root = new JSONObject(text);
                out.accessToken = root.optString("access_token", "");
                out.refreshToken = root.optString("refresh_token", "");
                long expiresIn = root.optLong("expires_in", 0L);
                out.expiresAt = expiresIn > 0L ? System.currentTimeMillis() + expiresIn * 1000L : 0L;
                out.interval = code.interval;
                if (out.accessToken.isEmpty()) {
                    out.error = "Twitch did not return a login token.";
                    return out;
                }
                if (!fillCurrentUser(out)) {
                    out.error = "Logged in, but could not load the Twitch account. Please try again.";
                    out.accessToken = null;
                    return out;
                }
                out.success = true;
                return out;
            }
            String message = parseRawMessage(text);
            if ("authorization_pending".equals(message)) {
                out.pending = true;
                out.interval = code.interval;
                return out;
            }
            if ("slow_down".equals(message)) {
                out.pending = true;
                out.interval = code.interval + 5;
                return out;
            }
            if ("expired_token".equals(message)) {
                out.error = "The login code expired. Please try again.";
            } else if ("access_denied".equals(message)) {
                out.error = "Login was cancelled in the browser.";
            } else if (!message.isEmpty()) {
                out.error = message;
            } else {
                out.error = "Twitch login failed (HTTP " + response.code() + ").";
            }
            return out;
        } catch (IOException e) {
            // Keep polling: the browser approval may still complete while the network is flaky.
            out.pending = true;
            out.interval = code.interval;
            return out;
        } catch (Exception e) {
            out.error = "Twitch login failed. Please try again.";
            return out;
        }
    }

    static TokenResult refreshToken(String refreshTokenValue) {
        TokenResult out = new TokenResult();
        if (refreshTokenValue == null || refreshTokenValue.isEmpty()) {
            out.error = "No refresh token available.";
            return out;
        }
        RequestBody form = new FormBody.Builder()
                .add("client_id", CLIENT_ID)
                .add("grant_type", "refresh_token")
                .add("refresh_token", refreshTokenValue)
                .build();
        Request request = new Request.Builder()
                .url(TOKEN_URL)
                .post(form)
                .header("Accept", "application/json")
                .build();
        try (Response response = HTTP.newCall(request).execute()) {
            String text = response.body() != null ? response.body().string() : "";
            if (response.isSuccessful()) {
                JSONObject root = new JSONObject(text);
                out.accessToken = root.optString("access_token", "");
                out.refreshToken = root.optString("refresh_token", "");
                long expiresIn = root.optLong("expires_in", 0L);
                out.expiresAt = expiresIn > 0L ? System.currentTimeMillis() + expiresIn * 1000L : 0L;
                if (out.accessToken.isEmpty()) {
                    out.error = "Twitch did not return a refreshed token.";
                    return out;
                }
                out.success = true;
                return out;
            }
            String message = parseRawMessage(text);
            if (response.code() == 400 || response.code() == 401) {
                out.sessionExpired = true;
                out.error = "Your Twitch session expired. Please log in again.";
            } else {
                out.error = message.isEmpty() ? "Could not refresh Twitch login." : message;
            }
            return out;
        } catch (Exception e) {
            out.error = "Could not reach Twitch to refresh the login.";
            return out;
        }
    }

    private static boolean fillCurrentUser(TokenResult out) {
        for (int attempt = 0; attempt < 2; attempt++) {
            if (fillCurrentUserGql(out)) {
                return true;
            }
            if (fillCurrentUserHelix(out)) {
                return true;
            }
            try {
                Thread.sleep(500L);
            } catch (InterruptedException ignored) {
                break;
            }
        }
        return false;
    }

    private static boolean fillCurrentUserGql(TokenResult out) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("query", "query { currentUser { login id displayName } }");
            Request request = new Request.Builder()
                    .url(GQL_URL)
                    .post(RequestBody.create(payload.toString(), JSON))
                    .header("Client-Id", CLIENT_ID)
                    .header("Authorization", "OAuth " + out.accessToken)
                    .header("Accept", "application/json")
                    .header("Referer", "https://www.twitch.tv/")
                    .header("Accept-Language", "en-US")
                    .build();
            try (Response response = HTTP.newCall(request).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    return false;
                }
                JSONObject root = new JSONObject(response.body().string());
                JSONObject data = root.optJSONObject("data");
                JSONObject user = data != null ? data.optJSONObject("currentUser") : null;
                if (user == null) {
                    return false;
                }
                return applyUser(out, user.optString("login", ""), user.optString("id", ""), user.optString("displayName", ""));
            }
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean fillCurrentUserHelix(TokenResult out) {
        try {
            Request request = new Request.Builder()
                    .url("https://api.twitch.tv/helix/users")
                    .header("Client-Id", CLIENT_ID)
                    .header("Authorization", "Bearer " + out.accessToken)
                    .header("Accept", "application/json")
                    .build();
            try (Response response = HTTP.newCall(request).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    return false;
                }
                JSONObject root = new JSONObject(response.body().string());
                org.json.JSONArray data = root.optJSONArray("data");
                JSONObject user = data != null && data.length() > 0 ? data.optJSONObject(0) : null;
                if (user == null) {
                    return false;
                }
                return applyUser(out, user.optString("login", ""), user.optString("id", ""), user.optString("display_name", ""));
            }
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean applyUser(TokenResult out, String rawLogin, String userId, String displayName) {
        out.login = FollowsClient.sanitizeLogin(rawLogin);
        if (out.login.isEmpty()) {
            return false;
        }
        out.userId = userId == null ? "" : userId;
        out.displayName = displayName == null || displayName.isEmpty() ? out.login : displayName;
        return true;
    }

    private static String parseRawMessage(String text) {
        try {
            JSONObject root = new JSONObject(text);
            return root.optString("message", "");
        } catch (Exception e) {
            return "";
        }
    }

    private static String parseErrorMessage(String text, String fallback) {
        String message = parseRawMessage(text);
        return message.isEmpty() ? fallback : message;
    }
}
