package com.coopbank.androidtencentnfi;

import android.app.Application;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.appcompat.app.AppCompatDelegate;

public class MyApplication extends Application {
    private static MyApplication instance;
    private static final String TAG = "MyApplication";

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;

        Log.d(TAG, "Application onCreate() called");

        // ✅ Load theme preference BEFORE any view/activity is created
        SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        boolean darkMode = prefs.getBoolean("dark_mode", false);
        AppCompatDelegate.setDefaultNightMode(
                darkMode ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
    }

    public static MyApplication getInstance() {
        Log.d(TAG, "getInstance() called, returning instance: " + instance);
        return instance;
    }
}
