package com.sparkleserv.sargujapolice;

import static com.sparkleserv.sargujapolice.Utils.Commons.showAlert;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.util.ArrayMap;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.JsonObject;
import com.sparkleserv.sargujapolice.Adapter.NewsAdapter;
import com.sparkleserv.sargujapolice.Adapter.ComplainAdapter;
import com.sparkleserv.sargujapolice.Apis.APIService;
import com.sparkleserv.sargujapolice.Apis.Const;
import com.sparkleserv.sargujapolice.Listners.CardActionListener;
import com.sparkleserv.sargujapolice.Listners.NinjaButtonListener;
import com.sparkleserv.sargujapolice.Models.Complain;
import com.sparkleserv.sargujapolice.Models.ResponseLogin;
import com.sparkleserv.sargujapolice.Models.User;
import com.sparkleserv.sargujapolice.Utils.Commons;
import com.sparkleserv.sargujapolice.Utils.NinjaAdvDialogAlert;
import com.sparkleserv.sargujapolice.Utils.SharedPrefMgr;
import com.sparkleserv.sargujapolice.databinding.FragmentProfileBinding;
import com.squareup.picasso.Picasso;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.scalars.ScalarsConverterFactory;

public class ProfileFragment extends Fragment {
    private static final String TAG = "ProfileFragment";
    private FragmentProfileBinding binding;
    private ProgressDialog mProgressDialog;
    private Retrofit mRetrofit;
    private APIService mService;
    private Context mContext;
    private User user;
    public ProfileFragment(){}
    public static ProfileFragment newInstance(){
        ProfileFragment fragment = new ProfileFragment();
        return fragment;
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(inflater,R.layout.fragment_profile, container, false);
        View view = binding.getRoot();
        //ToolbarUtils.enableBackButton(this);
        //ToolbarUtils.disableBackButton(this);

        mContext=getActivity().getApplicationContext();
        mRetrofit = new Retrofit.Builder().baseUrl(Const.BASE_URL).addConverterFactory(ScalarsConverterFactory.create()).addConverterFactory(GsonConverterFactory.create()).build();
        mService = mRetrofit.create(APIService.class);
        mProgressDialog = new ProgressDialog(getActivity());
        user = SharedPrefMgr.getInstance(getContext()).getUser();
        binding.tvUsername.setText(user.getUs_fname()+"");
        binding.tvBatch.setText(user.getUs_batch()+"");
        binding.tvMobile.setText(Commons.maskMobileNumber(user.getUs_mobile())+"");
        binding.tvBatch.setText(user.getUs_cadre());
        enableTapjackingProtection(view);
        binding.logout.setOnClickListener(v->{
            user = SharedPrefMgr.getInstance(getContext()).getUser();
            logoutUser(user);
        });
        binding.about.setOnClickListener(v->{
            showAlert("About App", getActivity().getResources().getString(R.string.about_app));
        });
        String imageUri = Const.IMG_URL + "/user/" + user.getUs_id()+".jpg";
        Picasso.with(getActivity()).load(imageUri).fit().centerCrop()
                .placeholder(R.drawable.logo_icon)
                .error(R.drawable.logo_icon)
                .into(binding.logoProfile);
        binding.tvUpdateProfile.setOnClickListener(v->{
            ProfileUpdateFragment fragment=new ProfileUpdateFragment();
            loadFragment(fragment,null);
        });
        Bundle bundle=new Bundle();
        ProfileDetailFragment fragment=new ProfileDetailFragment();
        binding.postings.setOnClickListener(v->{
            bundle.putString("KEY","P");
            loadFragment(fragment,bundle);
        });
        binding.others.setOnClickListener(v->{
            bundle.putString("KEY","O");
            loadFragment(fragment,bundle);
        });
        return view;
    }
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }private void loadFragment(Fragment fr,Bundle args) {
        fr.setArguments(args);
        FragmentTransaction transaction = requireActivity().getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.container, fr);
        transaction.commit();
        transaction.addToBackStack(null);
    }
    private void logout(){
        if(SharedPrefMgr.getInstance(mContext).clearLogin()){
            getActivity().finishAffinity();
            Intent intent = new Intent(mContext, LoginActivity.class);
            startActivity(intent);
        }
    }//end
    private void showAlert(String title, String msg) {
        NinjaAdvDialogAlert ninjaAdvDialogAlert = new NinjaAdvDialogAlert(getActivity());
        ninjaAdvDialogAlert.init(title, msg);
        ninjaAdvDialogAlert.setCancelable(true);
        ninjaAdvDialogAlert.show();
        ninjaAdvDialogAlert.setButtonListener(new NinjaButtonListener() {
            @Override
            public void ok() {
                ninjaAdvDialogAlert.dismiss();
            }
        });
    }
    private void logoutUser(User user) {
        mProgressDialog.setMessage("जानकारी सुरक्षित किया जा रहा है...");
        mProgressDialog.show();
        Map<String,Object> loginObj = new ArrayMap<>();
        loginObj.put("mobile",user.getUs_mobile());
        loginObj.put("us_id",user.getUs_id());
        RequestBody body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"),(new JSONObject(loginObj)).toString());
        Call<JsonObject> call = mService.logoutUser(body);
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<JsonObject> call, retrofit2.Response<JsonObject> response) {
                mProgressDialog.dismiss();
                if (response.isSuccessful()) {
                    logout();
                    Toast.makeText(mContext, response.body().get("message").toString(), Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(mContext, "Unable to logout"+response.message(), Toast.LENGTH_LONG).show();
                }
            }
            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                mProgressDialog.dismiss();
                Toast.makeText(mContext, "Unable to get response ", Toast.LENGTH_LONG).show();
                Log.d(TAG, "onFailure: "+t.getMessage());
            }
        });
    }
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
}