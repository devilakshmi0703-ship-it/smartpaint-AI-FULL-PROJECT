package com.colourtrade.smartpaintai.network;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "SmartPaintSession";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_NAME = "user_name";
    private static final String KEY_EMAIL = "user_email";
    private static final String KEY_ROLE = "user_role";
    private static final String KEY_LOGGED_IN = "is_logged_in";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveSession(int userId, String name, String email) {
        saveSession(userId, name, email, "Admin");
    }

    public void saveSession(int userId, String name, String email, String role) {
        prefs.edit()
                .putInt(KEY_USER_ID, userId)
                .putString(KEY_NAME, name != null ? name : "")
                .putString(KEY_EMAIL, email != null ? email : "")
                .putString(KEY_ROLE, role != null && !role.isEmpty() ? role : "Admin")
                .putBoolean(KEY_LOGGED_IN, true)
                .apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_LOGGED_IN, false);
    }

    public int getUserId() {
        return prefs.getInt(KEY_USER_ID, -1);
    }

    public String getName() {
        return prefs.getString(KEY_NAME, "");
    }

    public String getEmail() {
        return prefs.getString(KEY_EMAIL, "");
    }

    public String getRole() {
        return prefs.getString(KEY_ROLE, "Admin");
    }

    public boolean isAdminOrManager() {
        String r = getRole();
        return "Admin".equalsIgnoreCase(r) || "Manager".equalsIgnoreCase(r);
    }

    public void clearSession() {
        prefs.edit().clear().apply();
    }
}
