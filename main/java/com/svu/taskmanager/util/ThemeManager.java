package com.svu.taskmanager.util;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import com.svu.taskmanager.R;

public class ThemeManager {
    private static final String PREF = "prefs"; private static final String KEY_THEME = "theme";
    public static void apply(Activity a) {
        String theme = getCurrentTheme(a);
        if ("green".equals(theme)) { a.setTheme(R.style.AppTheme_Green); }
        else if ("dark".equals(theme)) { a.setTheme(R.style.AppTheme_Dark); }
        else { a.setTheme(R.style.AppTheme_Blue); }
    }
    public static void setTheme(Context c, String theme) {
        SharedPreferences p = c.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        p.edit().putString(KEY_THEME, theme).apply();
    }
    public static String getCurrentTheme(Context c) {
        SharedPreferences p = c.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        return p.getString(KEY_THEME, "blue");
    }
}