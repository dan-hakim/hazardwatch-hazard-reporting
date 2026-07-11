package com.hazardapp.crowdsource;

import android.app.Application;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public class HazardApplication extends Application {

    public static final String PREFS_NAME = "hazard_app_prefs";
    public static final String KEY_NIGHT_MODE = "night_mode"; // -1 system, 1 light, 2 dark
    public static final String KEY_USER_NAME = "user_name";

    @Override
    public void onCreate() {
        super.onCreate();
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        int mode = prefs.getInt(KEY_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        AppCompatDelegate.setDefaultNightMode(mode);
    }
}
