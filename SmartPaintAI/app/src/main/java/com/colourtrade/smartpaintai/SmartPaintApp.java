package com.colourtrade.smartpaintai;

import android.app.Application;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

import com.colourtrade.smartpaintai.network.RetrofitClient;

public class SmartPaintApp extends Application {
    public static final String PREF_SETTINGS = "SmartPaintSettings";

    @Override
    public void onCreate() {
        super.onCreate();
        RetrofitClient.init(this);
        SharedPreferences prefs = getSharedPreferences(PREF_SETTINGS, MODE_PRIVATE);
        boolean isDarkMode = prefs.getBoolean("isDarkMode", false);
        AppCompatDelegate.setDefaultNightMode(
                isDarkMode ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
    }
}
