package com.sparkleserv.sargujapolice.Utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.sparkleserv.sargujapolice.Models.User;

public class SharedPrefMgr {
    private static SharedPrefMgr mInstance;
    private static Context mCtx;
    private static final String SHARED_PREF_NAME = "sargujapolicesp";
    private static final String KEY_USER_ID = "us_id";
    private static final String KEY_USER_NAME = "us_fname";
    private static final String KEY_USER_MOBILE = "us_mobile";
    private static final String KEY_USER_EMAIL= "us_email";
    private static final String KEY_USER_BATCH = "us_batch";
    private static final String KEY_USER_DOB = "us_dob";
    private static final String KEY_USER_GENDER = "us_gender";
    private static final String KEY_USER_CASTE = "us_caste";
    private static final String KEY_USER_ADDRESS_C = "us_address_c";
    private static final String KEY_USER_ADDRESS_P = "us_address_p";
    private static final String KEY_USER_STATUS = "us_status";
    public static final String KEY_USER_IS_VERIFIED = "us_is_verified";
    private static final String KEY_API_KEY = "api_key";
    private static final String KEY_USER_CADRE = "us_cadre";
    private static final String KEY_PASS = "us_pass";

    private SharedPrefMgr(Context context) {
        mCtx = context;
    }
    public static synchronized SharedPrefMgr getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new SharedPrefMgr(context);
        }
        return mInstance;
    }

    public boolean setUser(User user) {
        SharedPreferences sharedPreferences = mCtx.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_USER_ID,user.getUs_id());
        editor.putString(KEY_USER_NAME,user.getUs_fname());
        editor.putString(KEY_USER_MOBILE,user.getUs_mobile());
        editor.putString(KEY_USER_EMAIL,user.getUs_email());
        editor.putString(KEY_USER_BATCH,user.getUs_batch());
        editor.putString(KEY_USER_CADRE,user.getUs_cadre());
        editor.putString(KEY_USER_DOB,user.getUs_dob());
        editor.putString(KEY_USER_GENDER,user.getUs_gender());
        editor.putString(KEY_USER_CASTE,user.getUs_caste());
        editor.putString(KEY_USER_ADDRESS_C,user.getUs_address_c());
        editor.putString(KEY_USER_ADDRESS_P,user.getUs_address_p());
        editor.putString(KEY_USER_STATUS,user.getUs_status());
        editor.putString(KEY_USER_IS_VERIFIED,user.getUs_is_verified());
        editor.putString(KEY_API_KEY,user.getApi_key());
        editor.putString(KEY_PASS,user.getUs_pass());
        editor.apply();
        return true;
    }
    public boolean clearLogin(){
        SharedPreferences sharedPreferences = mCtx.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
        return true;
    }
    public boolean isLoggedIn() {
        SharedPreferences sharedPreferences = mCtx.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        if (sharedPreferences.getString(KEY_API_KEY, null) != null)
            return true;
        return false;
    }
    public boolean setPermissions(String val){
        SharedPreferences sharedPreferences = mCtx.getSharedPreferences(SHARED_PREF_NAME,Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.apply();
        return true;
    }
    public User getUser() {
        SharedPreferences sharedPreferences = mCtx.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        return new User(sharedPreferences.getString(KEY_USER_ID, ""),
                        sharedPreferences.getString(KEY_USER_NAME,""),
                        sharedPreferences.getString(KEY_USER_MOBILE,""),
                        sharedPreferences.getString(KEY_USER_EMAIL,""),
                        sharedPreferences.getString(KEY_USER_BATCH,""),
                        sharedPreferences.getString(KEY_USER_CADRE,""),
                        sharedPreferences.getString(KEY_USER_DOB,""),
                        sharedPreferences.getString(KEY_USER_GENDER,""),
                        sharedPreferences.getString(KEY_USER_CASTE,""),
                        sharedPreferences.getString(KEY_USER_ADDRESS_C,""),
                        sharedPreferences.getString(KEY_USER_ADDRESS_P,""),
                        sharedPreferences.getString(KEY_USER_STATUS,""),
                        sharedPreferences.getString(KEY_USER_IS_VERIFIED,"0"),
                        sharedPreferences.getString(KEY_API_KEY,""),
                        sharedPreferences.getString(KEY_PASS,"")
        );
    }
    public boolean logout() {
        SharedPreferences sharedPreferences = mCtx.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
        return true;
    }
    public void updateKey(String key, String value) {
        SharedPreferences sharedPreferences = mCtx.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(key, value);
        editor.apply();
    }

}



