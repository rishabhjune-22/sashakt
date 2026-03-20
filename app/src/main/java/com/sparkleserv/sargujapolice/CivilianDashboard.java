package com.sparkleserv.sargujapolice;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.util.Log;
import android.view.inputmethod.InputMethodManager;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.airbnb.lottie.LottieAnimationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sparkleserv.sargujapolice.Apis.APIService;
import com.sparkleserv.sargujapolice.Models.CivilianResponse;
import com.sparkleserv.sargujapolice.Models.RefreshResponse;
import com.sparkleserv.sargujapolice.Utils.CivilianSharedPrefMgr;

import org.json.JSONObject;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CivilianDashboard extends AppCompatActivity {

    private MaterialButton searchBtn, logoutBtn;
    private EditText txt_vehicleNo;
    private LinearLayout txtResult_ll, ll_result;
    private APIService mService;
    private TextView tv_fir_no, tv_owner, tv_address, tv_vehicle, tv_type,
            tv_regno, tv_engine, tv_chassis, tv_report, txtResult, tv_thana, tv_district,
            tv_incident, tv_place, tv_mono, txt_vehiclefound;
    private CardView cardResult;

    private static final String TAG = "CivilianVehicle";

    private Toolbar toolbar;
    private ShapeableImageView bg_error;
    private LottieAnimationView lottieLoading;
    private boolean doubleBackToExitPressedOnce = false;
    private final Handler backPressHandler = new Handler(Looper.getMainLooper());
    private final Runnable resetBackPressFlag = () -> doubleBackToExitPressedOnce = false;
    private TableLayout tableLayout;
    private String mobile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_civilian_dashboard);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

        mobile = getIntent() != null ? getIntent().getStringExtra("mobile") : null;

        // init views safely
        txtResult_ll = findViewById(R.id.txtResult_ll);
        txtResult = findViewById(R.id.txtResult);
        if (txtResult == null) {
            txtResult = findViewById(R.id.txtResult); // in case of different id
        }
        txt_vehicleNo = findViewById(R.id.txt_vehicleNo);
        searchBtn = findViewById(R.id.searchBtn);
        tv_fir_no = findViewById(R.id.tv_fir_no);
        tv_owner = findViewById(R.id.tv_owner);
        tv_address = findViewById(R.id.tv_address);
        tv_vehicle = findViewById(R.id.tv_vehicle);
        tv_type = findViewById(R.id.tv_type);
        tv_regno = findViewById(R.id.tv_regno);
        tv_engine = findViewById(R.id.tv_engine);
        tv_chassis = findViewById(R.id.tv_chassis);
        tv_report = findViewById(R.id.tv_report);
        tv_incident = findViewById(R.id.tv_incident);
        tv_place = findViewById(R.id.tv_place);
        tv_mono = findViewById(R.id.tv_mono);
        cardResult = findViewById(R.id.card_result);
        ll_result = findViewById(R.id.ll_result);
        lottieLoading = findViewById(R.id.lottieLoading);
        toolbar = findViewById(R.id.toolbar);
        bg_error = findViewById(R.id.bg_error);
        txt_vehiclefound = findViewById(R.id.txt_vehiclefound);
        tv_thana = findViewById(R.id.tv_thana);
        tv_district = findViewById(R.id.tv_district);
        logoutBtn = findViewById(R.id.btn_logout);
        tableLayout = findViewById(R.id.table_result);

        // color rows safely
        if (tableLayout != null) {
            int childCount = tableLayout.getChildCount();
            for (int i = 0; i < childCount; i++) {
                View child = tableLayout.getChildAt(i);
                if (child instanceof TableRow) {
                    TableRow row = (TableRow) child;
                    if (i % 2 == 0) {
                        row.setBackgroundColor(ContextCompat.getColor(this, R.color.white));
                    } else {
                        row.setBackgroundColor(ContextCompat.getColor(this, R.color.PastelPink));
                    }
                }
            }
        }

        // “112” clickable
        if (txt_vehiclefound != null) {
            String fullText = getString(R.string.vehicle_found);
            SpannableString spannable = new SpannableString(fullText);

            int start = fullText.indexOf("112");
            if (start >= 0) {
                int end = start + "112".length();
                ClickableSpan clickableSpan = new ClickableSpan() {
                    @Override
                    public void onClick(@NonNull View widget) {
                        try {
                            Intent intent = new Intent(Intent.ACTION_DIAL);
                            intent.setData(Uri.parse("tel:112"));
                            startActivity(intent);
                        } catch (Exception e) {
                            Toast.makeText(CivilianDashboard.this, "कॉल नहीं हो पाया", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void updateDrawState(@NonNull TextPaint ds) {
                        super.updateDrawState(ds);
                        ds.setUnderlineText(true);
                        ds.setColor(ContextCompat.getColor(txt_vehiclefound.getContext(), R.color.teal_200));
                    }
                };
                spannable.setSpan(clickableSpan, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            txt_vehiclefound.setText(spannable);
            txt_vehiclefound.setMovementMethod(LinkMovementMethod.getInstance());
            txt_vehiclefound.setHighlightColor(Color.TRANSPARENT);
        }

        // back press double
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (doubleBackToExitPressedOnce) {
                    finish();
                } else {
                    doubleBackToExitPressedOnce = true;
                    Toast.makeText(CivilianDashboard.this, "बाहर निकलने के लिए फिर से दबाएं", Toast.LENGTH_SHORT).show();
                    backPressHandler.postDelayed(resetBackPressFlag, 2000);
                }
            }
        });

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        // API service
        mService = ApiClient.getClient(getApplicationContext()).create(APIService.class);

        // editor action for search
        if (txt_vehicleNo != null) {
            txt_vehicleNo.setOnEditorActionListener((v, actionId, event) -> {
                if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) {
                    hideKeyboard();
                    if (searchBtn != null) searchBtn.performClick();
                    return true;
                }
                return false;
            });
        }

        if (logoutBtn != null) {
            logoutBtn.setOnClickListener(v -> showLogoutDialog());
        }

        if (searchBtn != null) {
            searchBtn.setOnClickListener(v -> {
                if (ll_result != null) ll_result.setVisibility(GONE);
                if (txtResult_ll != null) txtResult_ll.setVisibility(GONE);

                String vehicleNo = "";
                if (txt_vehicleNo != null) {
                    vehicleNo = txt_vehicleNo.getText().toString().trim()
                            .replaceAll("\\s+", "")
                            .toUpperCase();
                }
                hideKeyboard();

                String pattern = "^(?i)(↤?\\s*\\d{1,4}\\s*[A-Z]{1,2}\\s*\\d{1,2}"
                        + "|[A-Z]{2}\\s*\\d{1,2}\\s*(G[A]?)?\\s*[A-Z]{0,2}\\s*\\d{1,6}"
                        + "|\\d{2}\\s*BH\\s*\\d{4}\\s*[A-Z]{2}"
                        + "|[A-Z]{2}\\s*VA\\s*\\d{4}"
                        + "|CC\\s*\\d{2}\\s*\\d{4}"
                        + "|UN\\s*\\d{2}\\s*\\d{4})$";

                if (vehicleNo.isEmpty()) {
                    showToast("कृपया वाहन नंबर दर्ज करें");
                    return;
                } else if (!vehicleNo.matches(pattern)) {
                    showToast("कृपया सही वाहन नंबर दर्ज करें");
                    return;
                }

                showLoader(true);

                try {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("vehicle_regno", vehicleNo);

                    RequestBody body = RequestBody.create(
                            MediaType.parse("application/json; charset=utf-8"),
                            jsonObject.toString()
                    );

                    fetchVehicleWithPossibleRefresh(body, vehicleNo, false);

                } catch (Exception e) {
                    Log.e(TAG, "JSON error: ", e);
                    showLoader(false);
                    setErrorImage(R.drawable.warning_icon);
                    showNoResult("Error");
                }
            });
        }
    }

    private void fetchVehicleWithPossibleRefresh(RequestBody body, String vehicleNo, boolean alreadyRetried) {
        if (mService == null) {
            showLoader(false);
            showNoResult("Service not initialized");
            return;
        }

        mService.fetchVehicle(body).enqueue(new Callback<CivilianResponse>() {
            @Override
            public void onResponse(@NonNull Call<CivilianResponse> call, @NonNull Response<CivilianResponse> response) {
                showLoader(false);

                int resCode = response.code();
                Log.d(TAG, "fetchVehicle onResponse: code=" + resCode);

                // Might be null for non-2xx
                CivilianResponse resp = response.body();

                switch (resCode) {

                    case 200: {
                        if (resp != null && resp.getStatus() == 1) {
                            JsonElement element = resp.getData();
                            if (element != null && element.isJsonObject()) {
                                JsonObject data = element.getAsJsonObject();

                                if (txtResult_ll != null) txtResult_ll.setVisibility(GONE);

                                safeSetText(tv_fir_no, getSafeValue(data.get("ack_no")));
                                safeSetText(tv_owner, getSafeValue(data.get("owner_name")));
                                safeSetText(tv_address, getSafeValue(data.get("owner_address")));
                                safeSetText(tv_vehicle, getSafeValue(data.get("vehicle_name")));
                                safeSetText(tv_type, getSafeValue(data.get("vehicle_type")));
                                safeSetText(tv_regno, getSafeValue(data.get("vehicle_regno")));
                                safeSetText(tv_engine, getSafeValue(data.get("engine_no")));
                                safeSetText(tv_chassis, getSafeValue(data.get("chessis_no")));
                                safeSetText(tv_report, getSafeValue(data.get("report_date")));
                                safeSetText(tv_incident, getSafeValue(data.get("incident_date")));
                                safeSetText(tv_place, getSafeValue(data.get("inc_place")));
                                safeSetText(tv_mono, getSafeValue(data.get("owner_contact")));
                                safeSetText(tv_thana, getSafeValue(data.get("thana_name_hi")));
                                safeSetText(tv_district, getSafeValue(data.get("dist_name_hi")));

                                if (ll_result != null) ll_result.setVisibility(VISIBLE);
                            } else {
                                showNoResult("गलत डेटा प्राप्त हुआ या वाहन का विवरण नहीं मिला।");
                                setErrorImage(R.drawable.not_found);
                            }
                        } else if (resp != null) {
                            // 200 but API says status = 0
                            String apiMsg = (resp.getMessage() != null) ? resp.getMessage() : "कोई परिणाम नहीं मिला";
                            showNoResult(apiMsg);
                            setErrorImage(R.drawable.not_found);
                        } else {
                            // 200 but body is null (rare, but guard it)
                            showNoResult("Server error");
                            setErrorImage(R.drawable.warning_icon);
                        }
                        break;
                    }

                    case 401: {
                        if (!alreadyRetried) {
                            // try refresh token and call again
                            refreshAndRetry(body, vehicleNo);
                        } else {
                            String m401 = tryParseErrorMessage(response, "Session expired. Please login again.");
                            logout(m401);
                        }
                        break;
                    }

                    case 404: {
                        String msg404 = tryParseErrorMessage(response, "कोई परिणाम नहीं मिला");
                        showNoResult(msg404);
                        setErrorImage(R.drawable.not_found);
                        break;
                    }

                    case 400: {
                        String msg400 = tryParseErrorMessage(response, "Bad request");
                        showNoResult(msg400);
                        setErrorImage(R.drawable.warning_icon);
                        break;
                    }

                    case 500: {
                        String msg500 = tryParseErrorMessage(response, "Server error");
                        showNoResult(msg500);
                        setErrorImage(R.drawable.warning_icon);
                        break;
                    }

                    default: {
                        String msg = tryParseErrorMessage(response, "Unknown error");
                        showNoResult(msg);
                        setErrorImage(R.drawable.warning_icon);
                        break;
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<CivilianResponse> call, @NonNull Throwable t) {
                showLoader(false);
                Log.e(TAG, "fetchVehicle onFailure: " + t.getMessage(), t);
                setErrorImage(R.drawable.warning_icon);
                showNoResult("Network error");
            }
        });
    }


    private String tryParseErrorMessage(Response<?> response, String defaultMsg) {
        try {
            if (response.errorBody() != null) {
                String raw = response.errorBody().string();
                JsonObject obj = JsonParser.parseString(raw).getAsJsonObject();
                if (obj.has("message") && !obj.get("message").isJsonNull()) {
                    return obj.get("message").getAsString();
                }
            } else if (response.body() instanceof CivilianResponse) {
                CivilianResponse cr = (CivilianResponse) response.body();
                if (cr.getMessage() != null) return cr.getMessage();
            }
        } catch (Exception e) {
            Log.e(TAG, "tryParseErrorMessage: ", e);
        }
        return defaultMsg;
    }

    private void refreshAndRetry(RequestBody originalBody, String vehicleNo) {
        try {
            String refreshToken = CivilianSharedPrefMgr.getRefreshToken(this);
            if (refreshToken == null) {
                logout("Session expired. Please login again.");
                return;
            }

            JSONObject jo = new JSONObject();
            jo.put("refresh_token", refreshToken);

            RequestBody refreshBody = RequestBody.create(
                    MediaType.parse("application/json; charset=utf-8"),
                    jo.toString()
            );

            mService.refreshToken(refreshBody).enqueue(new Callback<RefreshResponse>() {
                @Override
                public void onResponse(@NonNull Call<RefreshResponse> call, @NonNull Response<RefreshResponse> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().getStatus() == 1) {
                        String newAccess = response.body().getAccessToken();
                        String oldRefresh = CivilianSharedPrefMgr.getRefreshToken(getApplicationContext());
                        CivilianSharedPrefMgr.saveUser(getApplicationContext(), newAccess, oldRefresh);
                        fetchVehicleWithPossibleRefresh(originalBody, vehicleNo, true);
                    } else {
                        logout("Session expired. Please login again.");
                    }
                }

                @Override
                public void onFailure(@NonNull Call<RefreshResponse> call, @NonNull Throwable t) {
                    logout("Session expired. Please login again.");
                }
            });

        } catch (Exception e) {
            Log.e(TAG, "refreshAndRetry: exception while refreshing", e);
            logout("Session expired. Please login again.");
        }
    }

    private void showLogoutDialog() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("लॉगआउट")
                .setMessage("क्या आप लॉगआउट करना चाहते हैं?")
                .setPositiveButton("हाँ", (dialog, which) -> logout("आप लॉगआउट हो गए है"))
                .setNegativeButton("नहीं", null)
                .show();
    }

    private void logout(String logout_msg) {
        try {
            CivilianSharedPrefMgr.clear(this);
        } catch (Exception ignored) { }
        showToast(logout_msg);
        if (!isFinishing()) {
            Intent intent = new Intent(CivilianDashboard.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }
    }

    private void showNoResult(String message) {
        if (ll_result != null) ll_result.setVisibility(GONE);
        if (txtResult_ll != null) txtResult_ll.setVisibility(VISIBLE);
        if (txtResult != null) txtResult.setText(message);
    }

    private void showLoader(boolean show) {
        if (lottieLoading != null) {
            try {
                if (show) {
                    lottieLoading.setVisibility(View.VISIBLE);
                    lottieLoading.playAnimation();
                } else {
                    lottieLoading.cancelAnimation();
                    lottieLoading.setVisibility(View.GONE);
                }
            } catch (Exception ignored) { }
        }
    }

    private void setErrorImage(int resId) {
        if (bg_error != null) {
            bg_error.setImageResource(resId);
        }
    }

    private void safeSetText(TextView tv, String text) {
        if (tv != null) tv.setText(text);
    }

    private String getSafeValue(JsonElement element) {
        if (element == null || element.isJsonNull()) return "उपलब्ध नहीं";
        String value = element.getAsString().trim();
        return value.isEmpty() ? "उपलब्ध नहीं" : value;
    }

    private void showToast(String msg) {
        try {
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        } catch (Exception ignored) { }
    }

    public void hideKeyboard() {
        try {
            View view = this.getCurrentFocus();
            if (view != null) {
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
                }
            }
        } catch (Exception ignored) { }
    }
}
