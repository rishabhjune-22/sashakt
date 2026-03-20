package com.sparkleserv.sargujapolice;

import static com.sparkleserv.sargujapolice.Apis.Const.BASE_URL;
//import static com.sparkleserv.sargujapolice.Apis.Const.VERSION_CHECK_URL;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.util.ArrayMap;
import android.util.Log;
import android.view.Window;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.sparkleserv.sargujapolice.Apis.APIService;
import com.sparkleserv.sargujapolice.Apis.Const;
import com.sparkleserv.sargujapolice.Models.Response;
import com.sparkleserv.sargujapolice.Models.User;
import com.sparkleserv.sargujapolice.Utils.CivilianSharedPrefMgr;
import com.sparkleserv.sargujapolice.Utils.SharedPrefMgr;
import com.sparkleserv.sargujapolice.security.RootCheck;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Map;

import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.scalars.ScalarsConverterFactory;


public class SplashActivity extends AppCompatActivity {
    private static final String TAG = "SplashActivity";
    private Context mContext;
    private ProgressDialog mProgressDialog;
    private Retrofit mRetrofit;
    private APIService mService;
    private ProgressBar progressBar;
    private int progressStatus = 0;
    private Handler handler = new Handler();
    String api_key,mobile=null;
    private User user;
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        Window window = getWindow();
        window.setFormat(PixelFormat.RGBA_8888);
    }
    Thread splashTread;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        if (RootCheck.isDeviceRooted()) {
            // Show a blocking dialog and exit or route to limited-mode
            // (Be careful to not brick genuine users—some OEM builds trip heuristics.)
            android.widget.Toast.makeText(this,
                    "Security policy: this device appears to be rooted.",
                    android.widget.Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        mContext=this;
        progressBar = findViewById(R.id.progressBar);
        Gson gson = new GsonBuilder().setLenient().create();
        mRetrofit = new Retrofit.Builder().baseUrl(Const.BASE_URL).addConverterFactory(ScalarsConverterFactory.create()).addConverterFactory(GsonConverterFactory.create(gson)).build();
        mService = mRetrofit.create(APIService.class);
        mProgressDialog = new ProgressDialog(mContext);
        checkAppVersionThenProceed();

    }
    private void checkAppVersionThenProceed() {
        String currentVersion = BuildConfig.VERSION_NAME;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, BASE_URL+"app-version.json", null,
                response -> {
                    try {
                        String latestVersion = response.getString("latest_version");
                        boolean forceUpdate = response.getBoolean("force_update");
                        String updateUrl = response.getString("update_url");

                        if (!currentVersion.equals(latestVersion)) {
                            showUpdateDialog(forceUpdate, updateUrl);
                        } else {
                            startProgressBar();
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();

                        startProgressBar();
                    }
                },
                error -> {
                    error.printStackTrace();

                    startProgressBar(); // Proceed even if version check fails
                });

        Volley.newRequestQueue(this).add(request);
    }

    private void showUpdateDialog(boolean forceUpdate, String updateUrl) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("नया अपडेट उपलब्ध है")
                .setMessage("कृपया नया संस्करण इंस्टॉल करें")
                .setCancelable(!forceUpdate)
                .setPositiveButton("अपडेट करें", (dialog, which) -> {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(updateUrl)));
                    if (forceUpdate) finish();
                })
                .setNegativeButton(forceUpdate ? null : "बाद में", (dialog, which) -> {
                    dialog.dismiss();
                    startProgressBar();
                })
                .show();
    }
    private void startProgressBar() {
        new Thread(() -> {
            while (progressStatus < 100) {
                progressStatus += 1;
                handler.post(() -> progressBar.setProgress(progressStatus));
                try {
                    Thread.sleep(10);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            handler.post(this::checkLoginStatus);
        }).start();
    }

    private void checkLoginStatus() {
        if (CivilianSharedPrefMgr.isLoggedIn(this)) {
            Intent intent = new Intent(mContext, CivilianDashboard.class);
            startActivity(intent);
            finish();
        }

        else if (SharedPrefMgr.getInstance(this).isLoggedIn()) {
            user = SharedPrefMgr.getInstance(this).getUser();
            mobile = user.getUs_mobile();
            api_key = user.getApi_key();
            getAuth(mobile, api_key);
        }
        else {
            Toast.makeText(mContext, "Please Login", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        }
    }
    private void getAuth(String mobile,String api_key) {
        Map<String,Object> loginObj = new ArrayMap<>();
        loginObj.put("mobile",mobile);
        loginObj.put("api_key",api_key);
        RequestBody body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"),(new JSONObject(loginObj)).toString());
        Call<Response> call = mService.CheckApiKey(body);
        call.enqueue(new Callback<Response>() {
            @Override
            public void onResponse(Call<Response> call, retrofit2.Response<Response> response) {
                Intent intent=null;
                if (response.isSuccessful() && response.body().getStatus()==1) {
                    intent = new Intent(SplashActivity.this, DashboardActivity.class);
                    if (user.getUs_fname() == null || user.getUs_fname() == "") {
                        intent.putExtra("key", 0);
                    } else {
                        intent.putExtra("key", 1);
                    }
                }else{
                    intent = new Intent(SplashActivity.this, LoginActivity.class);
                }

                startActivity(intent);
                finish();
            }
            @Override
            public void onFailure(Call<Response> call, Throwable t) {
                Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

}