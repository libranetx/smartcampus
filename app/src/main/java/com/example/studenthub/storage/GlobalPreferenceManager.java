package com.example.studenthub.storage;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.HashSet;
import java.util.Set;

public class GlobalPreferenceManager {
    private static final String PREF_FILE_NAME = "student_hub_global_prefs";
    private static final String KEY_USER_NAME = "user_full_name";
    private static final String KEY_LOGIN_STATUS = "is_user_logged_in";
    private static final String KEY_AUTH_TOKEN = "session_token";
    private static final String KEY_FAVORITE_COURSES = "fav_courses";

    private final SharedPreferences sharedPreferences;
    private final SharedPreferences.Editor editor;

    public GlobalPreferenceManager(Context context) {
        this.sharedPreferences = context.getSharedPreferences(PREF_FILE_NAME, Context.MODE_PRIVATE);
        this.editor = sharedPreferences.edit();
    }

    public void performLogin(String name, String token) {
        editor.putString(KEY_USER_NAME, name);
        editor.putString(KEY_AUTH_TOKEN, token);
        editor.putBoolean(KEY_LOGIN_STATUS, true);
        editor.apply();
    }

    public String getUsername() {
        return sharedPreferences.getString(KEY_USER_NAME, "Unknown Student");
    }

    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_LOGIN_STATUS, false);
    }

    public void saveFavoriteCourses(Set<String> courses) {
        editor.putStringSet(KEY_FAVORITE_COURSES, new HashSet<>(courses));
        editor.apply();
    }

    public Set<String> getFavoriteCourses() {
        return sharedPreferences.getStringSet(KEY_FAVORITE_COURSES, new HashSet<String>());
    }

    public void logoutUser() {
        editor.remove(KEY_AUTH_TOKEN);
        editor.putBoolean(KEY_LOGIN_STATUS, false);
        editor.apply();
    }
}