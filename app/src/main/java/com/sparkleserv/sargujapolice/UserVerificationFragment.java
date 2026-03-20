package com.sparkleserv.sargujapolice;

import static android.widget.Toast.LENGTH_LONG;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.ArrayMap;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.google.gson.Gson;
import com.sparkleserv.sargujapolice.Apis.APIService;
import com.sparkleserv.sargujapolice.Apis.Const;
import com.sparkleserv.sargujapolice.Models.Response;
import com.sparkleserv.sargujapolice.Models.User;
import com.sparkleserv.sargujapolice.Utils.SharedPrefMgr;

import org.json.JSONObject;

import java.util.Map;

import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class UserVerificationFragment extends Fragment {
    private ProgressDialog mProgressDialog;
    private Retrofit mRetrofit;
    private APIService mService;
    private Context mContext;
    private String api_key;
    private User user;
    public UserVerificationFragment() {
    }
    public static UserVerificationFragment newInstance() {
        UserVerificationFragment fragment = new UserVerificationFragment();

        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_user_verification, container, false);
        mContext=getActivity().getApplicationContext();
        mRetrofit = new Retrofit.Builder().baseUrl(Const.BASE_URL).addConverterFactory(GsonConverterFactory.create()).build();
        mService = mRetrofit.create(APIService.class);
        mProgressDialog = new ProgressDialog(getActivity());
        user = SharedPrefMgr.getInstance(mContext).getUser();
        Button btnCheck = view.findViewById(R.id.btn_check);
        btnCheck.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (SharedPrefMgr.getInstance(mContext).isLoggedIn()) {
                    user = SharedPrefMgr.getInstance(mContext).getUser();
                    getAuth(user.getUs_mobile()+"", user.getApi_key()+"");
                }
            }
        });
        return view;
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
                if (response.isSuccessful() && response.body().getStatus()==1) {
                    if(SharedPrefMgr.getInstance(mContext).clearLogin()){
                        getActivity().finishAffinity();
                        Intent intent = new Intent(mContext, LoginActivity.class);
                        startActivity(intent);
                    }else{
                        Toast.makeText(mContext,"Verification Still Pending Try After Sometime",LENGTH_LONG).show();
                    }
                }
            }
            @Override
            public void onFailure(Call<Response> call, Throwable t) {

            }
        });
    }

}