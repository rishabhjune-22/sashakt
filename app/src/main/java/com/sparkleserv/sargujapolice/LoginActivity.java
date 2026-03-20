package com.sparkleserv.sargujapolice;

import static com.sparkleserv.sargujapolice.Apis.Const.BASE_URL;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.databinding.DataBindingUtil;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.sparkleserv.sargujapolice.Adapter.LoginPagerAdapter;
import com.sparkleserv.sargujapolice.databinding.ActivityLoginBinding;
import android.view.MotionEvent;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.graphics.Rect;
import android.widget.EditText;
import android.content.Context;
import android.widget.Toast;

import org.json.JSONException;
import org.json.JSONObject;
public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;
    private LoginPagerAdapter loginPagerAdapter;
    private ConstraintLayout roundedCard;
    private String message, title;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

//        // ✅ Prevent screen capture / recording (Side Channel Leak fix)
//        getWindow().setFlags(
//                WindowManager.LayoutParams.FLAG_SECURE,
//                WindowManager.LayoutParams.FLAG_SECURE
//        );

        // ✅ Inflate binding instead of using setContentView directly
        binding = DataBindingUtil.setContentView(this, R.layout.activity_login);

        // ✅ Initialize Tapjacking protection for all views
        enableTapjackingProtection();

        // Setup ViewPager and TabLayout using binding
        loginPagerAdapter = new LoginPagerAdapter(this);
        binding.viewPager.setAdapter(loginPagerAdapter);
        binding.viewPager.setOffscreenPageLimit(1);

        roundedCard = findViewById(R.id.roundedCard);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, BASE_URL + "app-version.json", null,
                response -> {
                    try {
                        JSONObject messageObj = response.getJSONObject("message");
                        String title = messageObj.getString("title");
                        String message = messageObj.getString("message");

                        if (!message.isEmpty()) {
                            showMessage(title, message);
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                Throwable::printStackTrace);

        Volley.newRequestQueue(this).add(request);

        new TabLayoutMediator(binding.loginTabLayout, binding.viewPager,
                (tab, position) -> {
                    if (position == 0) tab.setText("Public");
                    else if (position == 1) tab.setText("Police");
                }).attach();

        binding.loginTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                View currentFocus = getCurrentFocus();
                if (currentFocus != null) {
                    InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                    imm.hideSoftInputFromWindow(currentFocus.getWindowToken(), 0);
                }
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    // ✅ Tapjacking protection — blocks touches when obscured by overlays
    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if ((ev.getFlags() & MotionEvent.FLAG_WINDOW_IS_OBSCURED) != 0) {
            Toast.makeText(this, "Touch blocked for security reasons", Toast.LENGTH_SHORT).show();
            return false; // Block the touch
        }
        return super.dispatchTouchEvent(ev);
    }

    // ✅ Optional — automatically apply to all child views
    private void enableTapjackingProtection() {
        View rootView = getWindow().getDecorView().findViewById(android.R.id.content);
        protectAllChildViews(rootView);
    }

    private void protectAllChildViews(View view) {
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                protectAllChildViews(group.getChildAt(i));
            }
        }
        view.setFilterTouchesWhenObscured(true);
    }

    private void showMessage(String title, String message) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(title)
                .setMessage(message)
                .setIcon(R.drawable.baseline_circle_notifications_24)
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .show();
    }

    public void hideRoundedCard() {
        if (roundedCard != null) roundedCard.setVisibility(View.GONE);
    }

    public void showRoundedCard() {
        if (roundedCard != null) roundedCard.setVisibility(View.VISIBLE);
    }
}
