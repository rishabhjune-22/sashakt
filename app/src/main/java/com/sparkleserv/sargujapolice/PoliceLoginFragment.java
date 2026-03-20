package com.sparkleserv.sargujapolice;

import android.app.ProgressDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.ArrayMap;
import android.util.Log;
import android.view.ActionMode;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.sparkleserv.sargujapolice.Apis.APIService;
import com.sparkleserv.sargujapolice.Apis.Const;
import com.sparkleserv.sargujapolice.Listners.NinjaButtonListener;
import com.sparkleserv.sargujapolice.Models.Response;
import com.sparkleserv.sargujapolice.Models.ResponseLogin;
import com.sparkleserv.sargujapolice.Models.User;
import com.sparkleserv.sargujapolice.Utils.Commons;
import com.sparkleserv.sargujapolice.Utils.DBInstance;
import com.sparkleserv.sargujapolice.Utils.EncryptionUtil;
import com.sparkleserv.sargujapolice.Utils.NinjaDialogAlert;
import com.sparkleserv.sargujapolice.Utils.SharedPrefMgr;

import org.json.JSONObject;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.scalars.ScalarsConverterFactory;

public class PoliceLoginFragment extends Fragment implements View.OnClickListener {
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private static final String TAG = "LoginActivity";

    private String mParam1;
    private String mParam2;
    private Context mContext;
    private String device_id;
    private int flag = 0;

    private EditText txt_uId, txt_uPass, txt_uOtp, et_pass, et_verifypass;
    private Button mBtnLogin, mBtnVerify, mBtnSetPass;
    private TextView login_header, tvResetPass;
    private LinearLayout ll_otp, ll_password, ll_login;
    private ScrollView scrollview;
    private ProgressDialog mProgressDialog;
    private APIService mService;

    public PoliceLoginFragment() {}

    public static PoliceLoginFragment newInstance(String param1, String param2) {
        PoliceLoginFragment fragment = new PoliceLoginFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_police_login, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mContext = requireContext();
        ScrollView scrollView = view.findViewById(R.id.scroll_root);

        EditText txtName       = view.findViewById(R.id.txt_Name);
        EditText txtAddr       = view.findViewById(R.id.txt_Addr);
        EditText etPass        = view.findViewById(R.id.et_pass);
        EditText etPassVerify  = view.findViewById(R.id.et_pass_verify);

        setupFocusScroll(scrollView, txtName, txtAddr, etPass, etPassVerify);
        initNetwork();
        initViews(view);
        disableClipboard(txt_uPass);
        disableClipboard(et_pass);
        disableClipboard(et_verifypass);
        disableClipboard(txt_uOtp);
        enableTapjackingProtection(view);
        setListeners();
    }
    private void clearClipboard() {
        ClipboardManager clipboard = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText("", ""));
        }
    }
    private void disableClipboard(EditText editText) {
        editText.setLongClickable(false);
        editText.setTextIsSelectable(false);
        editText.setCustomSelectionActionModeCallback(new ActionMode.Callback() {
            @Override public boolean onCreateActionMode(ActionMode mode, Menu menu) { return false; }
            @Override public boolean onPrepareActionMode(ActionMode mode, Menu menu) { return false; }
            @Override public boolean onActionItemClicked(ActionMode mode, MenuItem item) { return false; }
            @Override public void onDestroyActionMode(ActionMode mode) {}
        });
        editText.setOnLongClickListener(v -> true);
    }
    private void initNetwork() {
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .build();

        mService = new Retrofit.Builder()
                .baseUrl(Const.BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(ScalarsConverterFactory.create())
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(APIService.class);

        mProgressDialog = new ProgressDialog(mContext);
        mProgressDialog.setIndeterminate(true);
        mProgressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
        mProgressDialog.setTitle("प्रोसेस हो रहा है|");
        mProgressDialog.setMessage("कृपया प्रतीक्षा करें...");
        mProgressDialog.setCancelable(false);

        device_id = Settings.Secure.getString(mContext.getContentResolver(), Settings.Secure.ANDROID_ID);
    }

    private void initViews(View view) {
        txt_uId = view.findViewById(R.id.txt_userId);
        txt_uPass = view.findViewById(R.id.txt_userPass);
        txt_uOtp = view.findViewById(R.id.txt_userOTP);
        et_pass = view.findViewById(R.id.et_pass);
        et_verifypass = view.findViewById(R.id.et_pass_verify);
        mBtnLogin = view.findViewById(R.id.btn_login);
        mBtnVerify = view.findViewById(R.id.btn_verify);
        mBtnSetPass = view.findViewById(R.id.btn_setpass);
        tvResetPass = view.findViewById(R.id.reset_password);
        ll_login = view.findViewById(R.id.ll_login);
        ll_otp = view.findViewById(R.id.ll_otp);
        ll_password = view.findViewById(R.id.ll_password);
        login_header = view.findViewById(R.id.login_header);
    }

    private void setListeners() {
        txt_uId.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                if (s.length() >= 10) {
                    checkUser(s.toString(), flag);
                }
            }
        });

        txt_uId.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                txt_uOtp.getText().clear();
                ll_otp.setVisibility(View.GONE);
                ll_login.setVisibility(View.GONE);
                ll_password.setVisibility(View.GONE);
            }
        });

        mBtnLogin.setOnClickListener(v -> {
            String userId = txt_uId.getText().toString().trim();
            String userPass = txt_uPass.getText().toString().trim();
            if (!Commons.isNetworkAvailable(mContext)) {
                showAlert("कृपया पहले इंटरनेट ON करें");
            } else if (userId.isEmpty() || !userId.matches("^[6-9]\\d{9}$")) {
                txt_uId.setError("कृपया पंजीकृत मोबाइल नंबर दर्ज करें");
                txt_uId.requestFocus();
            } else if (userPass.isEmpty()) {
                txt_uPass.setError("कृपया अपना पासवर्ड दर्ज करें");
                txt_uPass.requestFocus();
            } else {
                userLogin(userId, userPass);
            }
        });

        mBtnSetPass.setOnClickListener(v -> {
            final String m = txt_uId.getText().toString().trim();
            final String p = et_pass.getText().toString().trim();
            final String pv = et_verifypass.getText().toString().trim();

            if (!Commons.isNetworkAvailable(mContext)) {
                showAlert("कृपया पहले इंटरनेट ON करें");
            } else if (m.isEmpty() || !m.matches("^[6-9]\\d{9}$")) {
                txt_uId.setError("कृपया पंजीकृत मोबाइल नंबर दर्ज करें");
                txt_uId.requestFocus();
            } else if (p.isEmpty()) {
                et_pass.setError("कृपया सही पासवर्ड दर्ज करें");
                et_pass.requestFocus();
            } else if (!Commons.isStrongPassword(p)) {
                et_pass.setError("पासवर्ड में कम से कम 4 अक्षर का होना चाहिए");
                et_pass.requestFocus();
            } else if (!p.equals(pv)) {
                et_verifypass.setError("दोनों पासवर्ड समान होने चाहिए");
                et_verifypass.requestFocus();
            } else {
                setPassword(m, pv);
            }
        });


        tvResetPass.setOnClickListener(v -> {
            ll_login.setVisibility(View.GONE);
            ll_otp.setVisibility(View.VISIBLE);
            txt_uOtp.requestFocus();
            flag = 1;
            checkUser(txt_uId.getText().toString().trim(), flag);
        });

        mBtnVerify.setOnClickListener(v -> {
            final String mobile = txt_uId.getText().toString().trim();
            final String userOtp = txt_uOtp.getText().toString().trim();

            if (!Commons.isNetworkAvailable(mContext)) {
                showAlert("कृपया पहले इंटरनेट ON करें");
            } else if (mobile.isEmpty() || !mobile.matches("^[6-9]\\d{9}$")) {
                txt_uId.setError("कृपया पंजीकृत मोबाइल नंबर दर्ज करें");
                txt_uId.requestFocus();
            } else if (userOtp.isEmpty()) {
                txt_uOtp.setError("कृपया वैध ओ.टी.पी. दर्ज करें");
                txt_uOtp.requestFocus();
            } else {
                sendOTP(mobile, userOtp);
            }
        });
    }

    private void sendOTP(String mobile, String otp) {
        mProgressDialog.setMessage("आपकी जानकारी का सत्यापन किया जा रहा है...");
        mProgressDialog.show();

        Map<String, Object> loginObj = new ArrayMap<>();
        loginObj.put("mobile", mobile);
        loginObj.put("otp", otp);
        loginObj.put("flag", flag);

        RequestBody body = RequestBody.create(
                okhttp3.MediaType.parse("application/json; charset=utf-8"),
                new JSONObject(loginObj).toString()
        );

        mService.otpVerification(body).enqueue(new Callback<Response>() {
            @Override
            public void onResponse(Call<Response> call, retrofit2.Response<Response> response) {
                mProgressDialog.dismiss();
                if (response.isSuccessful() && response.body().getStatus() == 1) {
                    showToast(response.body().getMessage());
                    ll_otp.setVisibility(View.GONE);
                    ll_password.setVisibility(View.VISIBLE);
                    et_pass.requestFocus();
                    clearClipboard();
                } else {
                    showToast("Unable to get response " + response.message());
                }
            }

            @Override
            public void onFailure(Call<Response> call, Throwable t) {
                mProgressDialog.dismiss();
                Log.d(TAG, "onFailure: " + t.getMessage());
                showToast("Unable to get response " + t.getMessage());
            }
        });
    }

    private void userLogin(final String mobile, String password) {
        mProgressDialog.setMessage("कृपया, जानकारी प्राप्त होने तक प्रतीक्षा करें...");
        mProgressDialog.show();

        Map<String, Object> loginObj = new ArrayMap<>();
        loginObj.put("mobile", mobile);
        try {
            loginObj.put("password", EncryptionUtil.encrypt(password.trim()));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        RequestBody body = RequestBody.create(
                okhttp3.MediaType.parse("application/json; charset=utf-8"),
                new JSONObject(loginObj).toString()
        );

        mService.userAuth(body).enqueue(new Callback<ResponseLogin>() {
            @Override
            public void onResponse(Call<ResponseLogin> call, retrofit2.Response<ResponseLogin> response) {
                mProgressDialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    showToast(response.body().getMessage());
                    if (response.body().getData() != null && Objects.equals(response.body().getStatus(), "1")) {
                        User user = response.body().getData();
                        // 🔒 Decrypt sensitive fields
                        user.setUs_mobile(Commons.decryptField(user.getUs_mobile()));
                        user.setUs_email(Commons.decryptField(user.getUs_email()));
                        // ✅ Ensure "us_is_verified" always exists
                        if (user.getUs_is_verified() == null || user.getUs_is_verified().trim().isEmpty()) {
                            user.setUs_is_verified("0");
                        }
                        // ✅ Save to SharedPref safely
                        SharedPrefMgr.getInstance(requireContext()).setUser(user);
                        clearClipboard();
                        // 🔁 Decide dashboard flow based on data completeness
                        Intent intent = new Intent(requireActivity(), DashboardActivity.class);
                        intent.putExtra("key",
                                (user.getUs_fname() == null || user.getUs_fname().isEmpty() ||
                                        user.getUs_batch() == null || user.getUs_batch().isEmpty()) ? 0 : 1
                        );
                        startActivity(intent);
                    }

                } else {
                    showToast("Unable to get response " + response.message());
                }
            }

            @Override
            public void onFailure(Call<ResponseLogin> call, Throwable t) {
                mProgressDialog.dismiss();
                Log.d(TAG, "onFailure: " + t.getMessage());
                showToast("Unexpected Error Occurred " + t.getMessage());
            }
        });
    }

    private void setPassword(final String mobile, String password) {
        mProgressDialog.setMessage("जानकारी सुरक्षित किया जा रहा है...");
        mProgressDialog.show();

        Map<String, Object> loginObj = new ArrayMap<>();
        loginObj.put("mobile", mobile);
        try {
            loginObj.put("password", EncryptionUtil.encrypt(password.trim()));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        RequestBody body = RequestBody.create(
                okhttp3.MediaType.parse("application/json; charset=utf-8"),
                new JSONObject(loginObj).toString()
        );

        mService.setPassword(body).enqueue(new Callback<Response>() {
            @Override
            public void onResponse(Call<Response> call, retrofit2.Response<Response> response) {
                mProgressDialog.dismiss();
                if (response.isSuccessful() && response.body().getStatus() == 1) {
                    showToast(response.body().getMessage());
                    ll_password.setVisibility(View.GONE);
                    ll_login.setVisibility(View.VISIBLE);
                    txt_uPass.requestFocus();
                } else {
                    showToast("Unable to get response");
                }
            }

            @Override
            public void onFailure(Call<Response> call, Throwable t) {
                mProgressDialog.dismiss();
                Log.d(TAG, "onFailure: " + t.getMessage());
                showToast("Unable to get response");
            }
        });
    }

    private void checkUser(String mobile, int flag) {
        if (mobile.matches("^[6-9]\\d{9}$")) {
            checkAuth(mobile, flag);
        } else {
            showAlert("कृपया सही मोबाइल नंबर दर्ज करें");
        }
    }

    private void checkAuth(String mob, int flag) {
        mProgressDialog.setMessage("आपकी जानकारी का सत्यापन किया जा रहा है...");
        mProgressDialog.show();

        Map<String, Object> loginObj = new ArrayMap<>();
        loginObj.put("mobile", mob);
        loginObj.put("flag", flag);

        RequestBody body = RequestBody.create(
                okhttp3.MediaType.parse("application/json; charset=utf-8"),
                new JSONObject(loginObj).toString()
        );

        mService.userVerification(body).enqueue(new Callback<Response>() {
            @Override
            public void onResponse(Call<Response> call, retrofit2.Response<Response> response) {
                mProgressDialog.dismiss();
                if (response.isSuccessful()) {
                    switch (response.body().getStatus()) {
                        case 1:
                            ll_otp.setVisibility(View.VISIBLE);
                            txt_uOtp.requestFocus();
                            login_header.setText("पंजीकरण हेतु मोबाइल नंबर दर्ज करें");
                            break;
                        case 2:
                            ll_login.setVisibility(View.VISIBLE);
                            txt_uPass.requestFocus();
                            break;
                        case 3:
                            ll_password.setVisibility(View.VISIBLE);
                            et_pass.requestFocus();
                            break;
                        default:
                            showToast(response.body().getMessage());
                    }
                } else {
                    showToast("Unable to register");
                }
            }

            @Override
            public void onFailure(Call<Response> call, Throwable t) {
                mProgressDialog.dismiss();
                showToast("Unable to connect to server " + t.getMessage());
            }
        });
    }

    private void showToast(String msg) {
        Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show();
    }

    private void showAlert(String msg) {
        final NinjaDialogAlert alert = new NinjaDialogAlert(getContext());
        alert.init(" OK ", "अलर्ट", msg);
        alert.setCancelable(false);
        alert.show();
        alert.setButtonListener(alert::dismiss);
    }

    @Override
    public void onClick(View v) {}
    // 🔒 Prevent Tapjacking by rejecting touches when view is obscured
    private void enableTapjackingProtection(View rootView) {
        if (rootView == null) return;

        if (rootView instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) rootView;
            for (int i = 0; i < group.getChildCount(); i++) {
                enableTapjackingProtection(group.getChildAt(i));
            }
        }
        rootView.setFilterTouchesWhenObscured(true);
    }
    private void setupFocusScroll(final ScrollView scrollView, View... fields) {
        if (scrollView == null || fields == null) return;

        View.OnFocusChangeListener listener = new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(final View v, boolean hasFocus) {
                if (hasFocus && v != null) {
                    scrollView.post(new Runnable() {
                        @Override
                        public void run() {
                            scrollView.smoothScrollTo(0, v.getBottom());
                        }
                    });
                }
            }
        };

        for (View field : fields) {
            if (field != null) {
                field.setOnFocusChangeListener(listener);
            }
        }
    }

}
