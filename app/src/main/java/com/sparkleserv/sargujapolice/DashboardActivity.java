package com.sparkleserv.sargujapolice;

import static com.sparkleserv.sargujapolice.Utils.Commons.showAlert;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.navigation.ui.AppBarConfiguration;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.sparkleserv.sargujapolice.Apis.APIService;
import com.sparkleserv.sargujapolice.Apis.Const;
import com.sparkleserv.sargujapolice.Models.User;
import com.sparkleserv.sargujapolice.Utils.DBClient;
import com.sparkleserv.sargujapolice.Utils.DBInstance;
import com.sparkleserv.sargujapolice.Utils.SharedPrefMgr;
import com.sparkleserv.sargujapolice.databinding.ActivityDashboardBinding;

import java.util.Objects;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.scalars.ScalarsConverterFactory;

public class DashboardActivity extends AppCompatActivity {
    private static final String TAG = "DashboardActivity";
    private ProgressDialog mProgressDialog;
    private Context mContext;
    private Retrofit mRetrofit;
    private APIService mService;
    private String api_key,device_id;
    private AppBarConfiguration appBarConfiguration;
    private int countBlock,countGram,countJanpad,countPanchayat,countRelationships,countStates,countVidhansabha=0;
    private User user;
    private ActivityDashboardBinding binding;
    private DBInstance db;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        // ✅ Prevent screen recording / screenshots (side-channel leak fix)
//        getWindow().setFlags(
//                WindowManager.LayoutParams.FLAG_SECURE,
//                WindowManager.LayoutParams.FLAG_SECURE
//        );
        binding = ActivityDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        init();
        BottomNavigationView navView = findViewById(R.id.nav_view);
        navView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                switch (item.getItemId()) {
                    case R.id.navigation_home:
                        if(user.getUs_is_verified()==null || Objects.equals(user.getUs_is_verified(), "0") || Objects.equals(user.getUs_is_verified(), 0)){
                            UserVerificationFragment frg1 = new UserVerificationFragment();
                            loadFragment(frg1,null);
                        }else{
                            HomeFragment frg1 = new HomeFragment();
                            loadFragment(frg1,null);
                        }
                        break;
                    case R.id.navigation_notifications:
                        ProfileFragment frg3 = new ProfileFragment();
                        loadFragment(frg3,null);
                        break;
                    case R.id.navigation_dashboard:
                        if(user.getUs_is_verified()==null || Objects.equals(user.getUs_is_verified(), "0") || Objects.equals(user.getUs_is_verified(), 0)){
                            UserVerificationFragment frg1 = new UserVerificationFragment();
                            loadFragment(frg1,null);
                        }else {
                            DirectoryFragment frg2 = new DirectoryFragment();
                            Bundle arg1 = new Bundle();
                            arg1.putString("KEY", "V");
                            loadFragment(frg2, arg1);
                        }
                        break;
                }
                return true;
            }
        });
        navView.getMenu().findItem(R.id.navigation_home).setChecked(true);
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
    private void init(){

        mContext=this;

        mRetrofit = new Retrofit.Builder()
                .baseUrl(Const.BASE_URL)
                .addConverterFactory(ScalarsConverterFactory.create())
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        mService = mRetrofit.create(APIService.class);
        mProgressDialog = new ProgressDialog(mContext);
        user = SharedPrefMgr.getInstance(mContext).getUser();
        api_key = user.getApi_key();
        device_id= Settings.Secure.getString(this.getContentResolver(), Settings.Secure.ANDROID_ID);
        db= DBClient.getInstance(mContext).getAppDatabase();
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("");
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setLogo(R.drawable.icon);
            getSupportActionBar().setDisplayUseLogoEnabled(true);
        }
        int key =getIntent().getExtras().getInt("key");
        Fragment fragment=null;
        if (key == 1) {
            if(user.getUs_is_verified()==null || Objects.equals(user.getUs_is_verified(), "0") || Objects.equals(user.getUs_is_verified(), 0)){
                // ✅ Show verification fragment if missing, null, or not equal to "1"
                fragment = new UserVerificationFragment();
            } else {
                // ✅ Only show HomeFragment when verified == "1"
                fragment = new HomeFragment();
            }
        } else {
            fragment = new ProfileUpdateFragment();
        }
        loadFragment(fragment,null);
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu, menu);
        return true;
    }
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()) {
            case R.id.logOut:
                logout();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }
    //logout function
    private void logout(){
        if(SharedPrefMgr.getInstance(getApplicationContext()).clearLogin()){
            finishAffinity();
            Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
            startActivity(intent);
        }else{
            showAlert(this,1,"Session Expired to Login");
        }
    }//end
    //load home fragment
    public void loadFragment(Fragment fragment, Bundle args) {
        if (args != null) {
            fragment.setArguments(args);
        }
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.container, fragment)
                .commit();
    }

    //end

}