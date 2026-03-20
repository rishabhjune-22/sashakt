package com.sparkleserv.sargujapolice.Utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

public class CivilianSharedPrefMgr {

    private static final String PREF_NAME = "civilian_secure_pref";
    private static final String KEY_LOGGED_IN = "is_logged_in";
    private static final String KEY_ACCESS = "access_token";
    private static final String KEY_REFRESH = "refresh_token";

    // always use this to read/write
    private static SharedPreferences getSecurePrefs(Context context) {
        try {
            MasterKey masterKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            return EncryptedSharedPreferences.create(
                    context,
                    PREF_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );

        } catch (Exception e) {
            e.printStackTrace();
            // fallback to normal prefs if encrypted fails
            return context.getSharedPreferences("fallback_prefs", Context.MODE_PRIVATE);
        }
    }

    public static void saveUser(Context context, String access, String refresh) {
        SharedPreferences.Editor editor = getSecurePrefs(context).edit();
        editor.putBoolean(KEY_LOGGED_IN, true);
        editor.putString(KEY_ACCESS, access);
        editor.putString(KEY_REFRESH, refresh);
        editor.apply();
    }

    public static boolean isLoggedIn(Context context) {
        return getSecurePrefs(context).getBoolean(KEY_LOGGED_IN, false);
    }

    public static String getAccessToken(Context ctx) {
        return getSecurePrefs(ctx).getString(KEY_ACCESS, null);
    }

    public static String getRefreshToken(Context ctx) {
        return getSecurePrefs(ctx).getString(KEY_REFRESH, null);
    }

    public static void clear(Context context) {
        getSecurePrefs(context).edit().clear().apply();
    }
}
