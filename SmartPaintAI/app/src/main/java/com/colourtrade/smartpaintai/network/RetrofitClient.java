package com.colourtrade.smartpaintai.network;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    public static final String DEFAULT_BASE_URL = "http://10.249.137.89" +
            "/SmartPaintAI/backend/";
    public static final String EMULATOR_BASE_URL = "http://10.0.2.2/SmartPaintAI/backend/";
    private static final String PREF_NAME = "SmartPaintSettings";
    private static final String KEY_BASE_URL = "server_base_url";

    private static Retrofit retrofit = null;
    private static String activeBaseUrl = DEFAULT_BASE_URL;

    public static void init(Context context) {
        if (context == null) return;
        SharedPreferences prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String saved = prefs.getString(KEY_BASE_URL, DEFAULT_BASE_URL);
        if (saved != null && !saved.trim().isEmpty()) {
            setBaseUrl(context, saved.trim());
        }
    }

    public static String getBaseUrl(Context context) {
        if (context == null) return activeBaseUrl;
        SharedPreferences prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_BASE_URL, DEFAULT_BASE_URL);
    }

    public static void setBaseUrl(Context context, String url) {
        if (url == null || url.trim().isEmpty()) {
            url = DEFAULT_BASE_URL;
        }
        String normalized = url.trim();
        if (!normalized.endsWith("/")) {
            normalized = normalized + "/";
        }
        if (!normalized.startsWith("http://") && !normalized.startsWith("https://")) {
            normalized = "http://" + normalized;
        }
        if (context != null) {
            context.getApplicationContext()
                    .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_BASE_URL, normalized)
                    .apply();
        }
        if (!normalized.equals(activeBaseUrl)) {
            activeBaseUrl = normalized;
            retrofit = null;
        }
    }

    public static synchronized Retrofit getClient() {
        if (retrofit == null) {
            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .connectTimeout(4, TimeUnit.SECONDS)
                    .readTimeout(6, TimeUnit.SECONDS)
                    .writeTimeout(6, TimeUnit.SECONDS)
                    .build();
            retrofit = new Retrofit.Builder()
                    .baseUrl(activeBaseUrl)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    public static synchronized Retrofit getClient(Context context) {
        init(context);
        return getClient();
    }
}
