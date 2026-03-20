package com.sparkleserv.sargujapolice;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import android.text.Editable;
import android.text.Html;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.sparkleserv.sargujapolice.Apis.APIService;
import com.sparkleserv.sargujapolice.Models.CivilianResponse;
import com.sparkleserv.sargujapolice.Utils.CivilianSharedPrefMgr;
import com.sparkleserv.sargujapolice.Utils.Commons;
import org.json.JSONObject;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CivilianLoginFragment extends Fragment {

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private String mParam1;
    private String mParam2;
    private Context mContext;
    private LinearLayout ll_signup, ll_login;
    private Button btn_login, btn_signup;
    private ProgressDialog mProgressDialog;
    private APIService mService;
    private EditText txt_Mobno, txt_uPass, et_pass, et_verifypass, txt_name, txt_Addr;
    private TextView login_header, btn_redirect_login, btn_redirect_signup, tutorial_header;
    private boolean flag = true;

    private SpannableString tutorial_spannable, login_header_spannable;

    public CivilianLoginFragment() { }

    public static CivilianLoginFragment newInstance(String param1, String param2) {
        CivilianLoginFragment fragment = new CivilianLoginFragment();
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
        return inflater.inflate(R.layout.fragment_civilian_login, container, false);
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
        setListeners();
    }

    private void initNetwork() {
        // you created a client but weren't using it; keeping your original pattern with ApiClient
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .addInterceptor(new AuthInterceptor(mContext))
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .build();

        // assuming ApiClient uses that or its own client
        mService = ApiClient.getClient(mContext.getApplicationContext()).create(APIService.class);

        mProgressDialog = new ProgressDialog(mContext);
        mProgressDialog.setIndeterminate(true);
        mProgressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
        mProgressDialog.setTitle("प्रोसेस हो रहा है|");
        mProgressDialog.setMessage("कृपया प्रतीक्षा करें...");
        mProgressDialog.setCancelable(false);
    }

    private void initViews(View view) {
        txt_Mobno = view.findViewById(R.id.txt_Mobno);
        txt_Addr = view.findViewById(R.id.txt_Addr);
        txt_name = view.findViewById(R.id.txt_Name);
        txt_uPass = view.findViewById(R.id.txt_userPass);
        et_pass = view.findViewById(R.id.et_pass);
        et_verifypass = view.findViewById(R.id.et_pass_verify);
        btn_login = view.findViewById(R.id.btn_login);
        btn_signup = view.findViewById(R.id.btn_signup);
        ll_login = view.findViewById(R.id.ll_login);
        ll_signup = view.findViewById(R.id.ll_signup);
        login_header = view.findViewById(R.id.login_header);
        tutorial_header = view.findViewById(R.id.txt_tutorial);
        btn_redirect_login = view.findViewById(R.id.btn_redirect_login);
        btn_redirect_signup = view.findViewById(R.id.btn_redirect_signup);
    }

    private void setListeners() {

        if (txt_name != null) {
            txt_name.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
                @Override
                public void afterTextChanged(Editable s) {
                    try {
                        String input = s.toString();
                        if (!input.matches("[a-zA-Z ]*")) {
                            showToast("सिर्फ अक्षर दर्ज करें।");
                            if (s.length() > 0) {
                                s.delete(s.length() - 1, s.length());
                            }
                        }
                    } catch (Exception ignored) { }
                }
            });
        }

        // tutorial clickable
        if (tutorial_header != null) {
            String tutorialText = getString(R.string.tutorial_txt);
            tutorial_spannable = new SpannableString(tutorialText);
            int tutorial_txt_start = tutorialText.indexOf("यहाँ क्लिक करें");
            if (tutorial_txt_start >= 0) {
                int tutorial_txt_end = tutorial_txt_start + "यहाँ क्लिक करें".length();

                ClickableSpan tutorial_clickableSpan = new ClickableSpan() {
                    @Override
                    public void onClick(View widget) {
                        if (!isAdded()) return;
                        String videoUrl = "https://sashakt.cgpolice.gov.in/assets/videos/app_intro.mp4";
                        ExoPlayerDialogFragment dialogFragment = ExoPlayerDialogFragment.newInstance(videoUrl);
                        // only show if fragment is still attached
                        dialogFragment.show(getParentFragmentManager(), "exo_dialog");
                    }

                    @Override
                    public void updateDrawState(TextPaint ds) {
                        super.updateDrawState(ds);
                        ds.setUnderlineText(true);
                        ds.setColor(Color.BLUE);
                    }
                };

                tutorial_spannable.setSpan(tutorial_clickableSpan,
                        tutorial_txt_start,
                        tutorial_txt_end,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            tutorial_header.setText(tutorial_spannable);
            tutorial_header.setMovementMethod(LinkMovementMethod.getInstance());
            tutorial_header.setHighlightColor(Color.TRANSPARENT);
        }

        // about_sashakt span
        if (login_header != null) {
            String about = getString(R.string.about_sashakt);
            login_header_spannable = new SpannableString(about);
            int start = about.indexOf("112");
            if (start >= 0) {
                int end = start + "112".length();
                ClickableSpan clickableSpan = new ClickableSpan() {
                    @Override
                    public void onClick(View widget) {
                        try {
                            Intent intent = new Intent(Intent.ACTION_DIAL);
                            intent.setData(Uri.parse("tel:112"));
                            widget.getContext().startActivity(intent);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void updateDrawState(TextPaint ds) {
                        super.updateDrawState(ds);
                        ds.setUnderlineText(true);
                        ds.setColor(ContextCompat.getColor(login_header.getContext(), R.color.colorRed));
                    }
                };
                login_header_spannable.setSpan(clickableSpan, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            login_header.setText(login_header_spannable);
            login_header.setMovementMethod(LinkMovementMethod.getInstance());
            login_header.setHighlightColor(Color.TRANSPARENT);
        }

        if (btn_login != null) {
            btn_login.setOnClickListener(v -> {
                String inputMobile = txt_Mobno != null ? txt_Mobno.getText().toString().trim() : "";
                String inputPass = txt_uPass != null ? txt_uPass.getText().toString().trim() : "";
                String pattern = "^[6-9]\\d{9}$";

                if (inputMobile.isEmpty() || inputPass.isEmpty()) {
                    showToast("कृपया मोबाइल नंबर और पासवर्ड दर्ज करें।");
                } else if (!inputMobile.matches(pattern)) {
                    showToast("दर्ज किया गया मोबाइल नंबर मान्य नहीं है।");
                } else {
                    userCheck(inputMobile, exists -> {
                        if (!isAdded()) return;
                        if (exists) {
                            userLogin(inputMobile, inputPass);
                        } else {
                            if (!flag) {
                                flag = true;
                                return;
                            }
                            if (ll_login != null) ll_login.setVisibility(View.GONE);
                            if (login_header != null) login_header.setText("पंजीकरण हेतु विवरण दर्ज करें।");
                            if (ll_signup != null) ll_signup.setVisibility(View.VISIBLE);
                            showToast("\uD83D\uDCF5 मोबाइल नंबर नहीं मिला, कृपया साइनअप करें।");
                        }
                    });
                }
            });
        }

        if (btn_redirect_login != null) {
            btn_redirect_login.setOnClickListener(v -> {
                if (login_header != null && login_header_spannable != null) {
                    login_header.setText(login_header_spannable);
                }
                toggleLoginSignup(true);
                if (ll_signup != null) ll_signup.setVisibility(View.GONE);
                if (ll_login != null) ll_login.setVisibility(View.VISIBLE);
                if (txt_Mobno != null) txt_Mobno.getText().clear();
                if (txt_uPass != null) txt_uPass.getText().clear();
                if (getActivity() instanceof LoginActivity) {
                    ((LoginActivity) getActivity()).showRoundedCard();
                }
            });
        }

        if (btn_redirect_signup != null) {
            btn_redirect_signup.setOnClickListener(v -> {
                if (login_header != null) {
                    login_header.setText(getString(R.string.header_signup));
                }
                toggleLoginSignup(false);
                if (ll_signup != null) ll_signup.setVisibility(View.VISIBLE);
                if (ll_login != null) ll_login.setVisibility(View.GONE);
                if (txt_uPass != null) txt_uPass.getText().clear();
                if (getActivity() instanceof LoginActivity) {
                    ((LoginActivity) getActivity()).hideRoundedCard();
                }
            });
        }

        if (btn_signup != null) {
            btn_signup.setOnClickListener(v -> {
                String inputMobile = txt_Mobno != null ? txt_Mobno.getText().toString().trim() : "";
                String inputPass = et_pass != null ? et_pass.getText().toString().trim() : "";
                String confirm_pass = et_verifypass != null ? et_verifypass.getText().toString().trim() : "";
                String name = txt_name != null ? Commons.sanitizeInput(txt_name.getText().toString().trim()) : "";
                String addr = txt_Addr != null ? Commons.sanitizeInput(txt_Addr.getText().toString().trim()) : "";
                String pattern = "^[6-9]\\d{9}$";

                if (inputMobile.isEmpty() || inputPass.isEmpty() || confirm_pass.isEmpty() || name.isEmpty()) {
                    showToast("कृपया पूरी जानकारी साझा करें।");
                } else if (!inputMobile.matches(pattern)) {
                    showToast("दर्ज किया गया मोबाइल नंबर मान्य नहीं है।");
                } else if (!Commons.isStrongPassword(inputPass)) {
                    showToast("पासवर्ड में कम से कम 8 अक्षर, 1 बड़े, 1 छोटे, 1 अंक और 1 विशेष चिन्ह होना चाहिए।");
                } else if (!inputPass.equals(confirm_pass)) {
                    showToast("पासवर्ड और कन्फर्म पासवर्ड मेल नहीं खा रहे हैं।");
                } else if (!isValidAddress(addr)) {
                    showToast("पता में अमान्य या असुरक्षित अक्षर पाए गए हैं। कृपया मान्य पता दर्ज करें।");
                } else {
                    userCheck(inputMobile, exists -> {
                        if (!isAdded()) return;
                        if (exists) {
                            if (ll_signup != null) ll_signup.setVisibility(View.GONE);
                            if (ll_login != null) ll_login.setVisibility(View.VISIBLE);
                            if (txt_uPass != null) txt_uPass.getText().clear();
                            showToast("खाता पहले से मौजूद है, लॉगिन करें।");
                        } else {
                            userSignup(inputMobile, inputPass, name, Html.escapeHtml(addr));
                        }
                    });
                }
            });
        }
    }

    public void userCheck(String mobile, UserCheckCallback callback) {
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("mobile", mobile);

            RequestBody body = RequestBody.create(
                    MediaType.parse("application/json; charset=utf-8"),
                    jsonObject.toString()
            );

            Call<CivilianResponse> call = mService.userCheck(body);
            showProgress();

            call.enqueue(new Callback<CivilianResponse>() {
                @Override
                public void onResponse(@NonNull Call<CivilianResponse> call, @NonNull Response<CivilianResponse> response) {
                    dismissProgress();
                    if (!isAdded()) return;

                    if (response.isSuccessful() && response.body() != null) {
                        int status = response.body().getStatus();
                        switch (status) {
                            case 1:
                                callback.onResult(true);
                                break;
                            case 2:
                                callback.onResult(false);
                                break;
                            case 3:
                                showToast(response.body().getMessage());
                                break;
                            default:
                                showToast("अज्ञात प्रतिक्रिया प्राप्त हुई।");
                                break;
                        }
                    } else {
                        Log.d("UserCheck", "Response code: " + response.code());
                        try {
                            if (response.errorBody() != null) {
                                Log.d("UserCheck", "Raw response: " + response.errorBody().string());
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        // ensure callback is called
                        callback.onResult(false);
                    }
                }

                @Override
                public void onFailure(@NonNull Call<CivilianResponse> call, @NonNull Throwable t) {
                    dismissProgress();
                    if (!isAdded()) return;
                    showToast("नेटवर्क कनेक्शन में समस्या है।");
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            dismissProgress();
            if (isAdded()) {
                showToast("कुछ गड़बड़ हुई।");
            }
            callback.onResult(false);
        }
    }

    public interface UserCheckCallback {
        void onResult(boolean exists);
    }

    public void userLogin(String mobile, String pass) {
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("mobile", mobile);
            jsonObject.put("password", pass);

            RequestBody body = RequestBody.create(
                    MediaType.parse("application/json; charset=utf-8"),
                    jsonObject.toString()
            );

            Call<CivilianResponse> call = mService.userLogin(body);
            showProgress();

            call.enqueue(new Callback<CivilianResponse>() {
                @Override
                public void onResponse(@NonNull Call<CivilianResponse> call,
                                       @NonNull Response<CivilianResponse> response) {
                    dismissProgress();
                    if (!isAdded()) return;

                    if (response.isSuccessful() && response.body() != null) {
                        int status = response.body().getStatus();
                        String message = response.body().getMessage();

                        switch (status) {
                            case 1:
                                showToast("आपका लॉगिन सफल हुआ");
                                String access = response.body().getAccessToken();
                                String refresh = response.body().getRefreshToken();

                                Log.d("tokens", refresh + "-----" + access);

                                if (access != null && !access.isEmpty()
                                        && refresh != null && !refresh.isEmpty()) {
                                    CivilianSharedPrefMgr.saveUser(mContext, access, refresh);
                                }

                                Intent intent = new Intent(mContext, CivilianDashboard.class);
                                startActivity(intent);
                                if (getActivity() != null) {
                                    getActivity().finish();
                                }
                                break;

                            case 0:
                                if (message != null && !message.isEmpty()) {
                                    showToast(message);
                                } else {
                                    showToast("लॉगिन असफल रहा।");
                                }
                                break;

                            default:
                                showToast("सर्वर ने अप्रत्याशित प्रतिक्रिया भेजी (" + status + ")");
                                break;
                        }

                    } else {
                        String err = "";
                        try {
                            if (response.errorBody() != null) {
                                err = response.errorBody().string();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        Log.e("UserLogin", "HTTP error: " + response.code() + " body: " + err);
                        showToast("कुछ समस्या आ गई है। कृपया पुनः प्रयास करें।");
                    }
                }

                @Override
                public void onFailure(@NonNull Call<CivilianResponse> call, @NonNull Throwable t) {
                    dismissProgress();
                    if (!isAdded()) return;
                    Log.e("UserLogin", "Login failed: " + t.getMessage(), t);
                    showToast("नेटवर्क कनेक्शन में समस्या है।");
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            dismissProgress();
            if (isAdded()) {
                showToast("Unable to process your information");
            }
        }
    }

    public void userSignup(String mobile, String pass, String name, String addr) {
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("mobile", mobile);
            jsonObject.put("password", pass);
            jsonObject.put("name", name);
            jsonObject.put("address", addr);

            RequestBody body = RequestBody.create(
                    MediaType.parse("application/json; charset=utf-8"),
                    jsonObject.toString()
            );

            Call<CivilianResponse> call = mService.userSignup(body);
            showProgress();

            call.enqueue(new Callback<CivilianResponse>() {
                @Override
                public void onResponse(@NonNull Call<CivilianResponse> call, @NonNull Response<CivilianResponse> response) {
                    dismissProgress();
                    if (!isAdded()) return;

                    if (response.isSuccessful() && response.body() != null) {
                        int status = response.body().getStatus();
                        switch (status) {
                            case 0:
                                showToast("आप पहले से ही सत्यापित पुलिस उपयोगकर्ता हैं। कृपया पुलिस अनुभाग से लॉगिन करें।");
                                break;
                            case 1:
                                showToast("यह मोबाइल नंबर पहले से पंजीकृत है।");
                                break;
                            case 2:
                                showToast("सफलतापूर्वक पंजीकरण हो गया।");
                                if (ll_signup != null) ll_signup.setVisibility(View.GONE);
                                if (ll_login != null) ll_login.setVisibility(View.VISIBLE);
                                break;
                            case 3:
                                showToast("यूज़र का पंजीकरण असफल रहा।");
                                break;
                            default:
                                showToast("Something  went wrong");
                                break;
                        }
                    } else {
                        showToast("सर्वर से जुड़ने में समस्या है।");
                    }
                }

                @Override
                public void onFailure(@NonNull Call<CivilianResponse> call, @NonNull Throwable t) {
                    dismissProgress();
                    if (!isAdded()) return;
                    showToast("नेटवर्क कनेक्शन में समस्या है।");
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            dismissProgress();
            if (isAdded()) {
                showToast("कोई तकनीकी समस्या उत्पन्न हुई है, कृपया पुनः प्रयास करें।");
            }
        }
    }

    private void showToast(String msg) {
        try {
            if (mContext != null) {
                Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show();
            } else if (getContext() != null) {
                Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
            }
        } catch (Exception ignored) { }
    }

    private void toggleLoginSignup(boolean showLogin) {
        if (!isAdded()) return;
        View root = getView();
        if (root == null) return;

        View loginLayout = root.findViewById(R.id.ll_login);
        View signupLayout = root.findViewById(R.id.ll_signup);

        Animation fadeIn = AnimationUtils.loadAnimation(mContext, R.anim.fade_in);
        Animation fadeOut = AnimationUtils.loadAnimation(mContext, R.anim.fade_out);

        if (showLogin) {
            if (signupLayout != null) {
                signupLayout.startAnimation(fadeOut);
                signupLayout.setVisibility(View.GONE);
            }
            if (loginLayout != null) {
                loginLayout.startAnimation(fadeIn);
                loginLayout.setVisibility(View.VISIBLE);
            }
        } else {
            if (loginLayout != null) {
                loginLayout.startAnimation(fadeOut);
                loginLayout.setVisibility(View.GONE);
            }
            if (signupLayout != null) {
                signupLayout.startAnimation(fadeIn);
                signupLayout.setVisibility(View.VISIBLE);
            }
        }
    }

    private void showProgress() {
        try {
            if (mProgressDialog != null && !mProgressDialog.isShowing()) {
                mProgressDialog.show();
            }
        } catch (Exception ignored) { }
    }

    private void dismissProgress() {
        try {
            if (mProgressDialog != null && mProgressDialog.isShowing()) {
                mProgressDialog.dismiss();
            }
        } catch (Exception ignored) { }
    }

    // ✅ Validate address field input to prevent XSS-like patterns
    private boolean isValidAddress(String input) {
        if (input == null || input.trim().isEmpty()) return false;

        String lower = input.toLowerCase(Locale.ROOT);
        if (lower.contains("<script") || lower.contains("<img") ||
                lower.contains("<iframe") || lower.contains("<object") ||
                lower.contains("<embed") || lower.contains("javascript:") ||
                lower.contains("onerror") || lower.contains("onload") ||
                lower.contains("&lt;script") || lower.contains("%3cscript")) {
            return false;
        }

        return input.matches("^[a-zA-Z0-9 ,./\\-()#]{3,100}$");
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
