package com.carlocation.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME = "session";
    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void save(int userId, String username, String role) {
        prefs.edit()
            .putInt("user_id", userId)
            .putString("username", username)
            .putString("role", role)
            .putBoolean("logged_in", true)
            .apply();
    }

    public void clear() {
        prefs.edit().clear().apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean("logged_in", false);
    }

    public String getUsername() { return prefs.getString("username", ""); }
    public String getRole()     { return prefs.getString("role", "client"); }
    public int    getUserId()   { return prefs.getInt("user_id", -1); }

    public boolean isAdmin()   { return "admin".equals(getRole()); }
    public boolean isEmploye() { return "employe".equals(getRole()); }
    public boolean canEdit()   { return isAdmin() || isEmploye(); }
}
