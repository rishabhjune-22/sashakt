package com.sparkleserv.sargujapolice;

import android.content.Context;
import android.util.Log;

import com.sparkleserv.sargujapolice.Utils.CivilianSharedPrefMgr;

import java.io.IOException;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class AuthInterceptor implements Interceptor {

    private static final String TAG = "AuthInterceptor";
    private final Context context;

    public AuthInterceptor(Context context) {
        this.context = context.getApplicationContext();
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        String access = CivilianSharedPrefMgr.getAccessToken(context);
        Request original = chain.request();
        Request.Builder builder = original.newBuilder();

        if (access != null) {
            // log the first 25 chars only so logcat doesn’t explode
            Log.d(TAG, "Adding Authorization header. token(starts-with): " +
                    access.substring(0, Math.min(access.length(), 25)));
            builder.header("Authorization", "Bearer " + access);
        } else {
            Log.w(TAG, "No access token found in prefs for this request: " + original.url());
        }

        return chain.proceed(builder.build());
    }
}