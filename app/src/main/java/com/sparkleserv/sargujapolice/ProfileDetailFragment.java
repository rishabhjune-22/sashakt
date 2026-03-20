package com.sparkleserv.sargujapolice;

import static com.sparkleserv.sargujapolice.Utils.Commons.showAlert;

import android.app.ProgressDialog;
import android.content.Context;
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

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.sparkleserv.sargujapolice.Adapter.ComplainAdapter;
import com.sparkleserv.sargujapolice.Adapter.DistAdapter;
import com.sparkleserv.sargujapolice.Adapter.NewsAdapter;
import com.sparkleserv.sargujapolice.Adapter.PostAdapter;
import com.sparkleserv.sargujapolice.Apis.APIService;
import com.sparkleserv.sargujapolice.Apis.Const;
import com.sparkleserv.sargujapolice.Listners.CardActionListener;
import com.sparkleserv.sargujapolice.Models.Complain;
import com.sparkleserv.sargujapolice.Models.Postings;
import com.sparkleserv.sargujapolice.Models.User;
import com.sparkleserv.sargujapolice.Models.UserOtherDetails;
import com.sparkleserv.sargujapolice.Utils.Commons;
import com.sparkleserv.sargujapolice.Utils.SharedPrefMgr;
import com.sparkleserv.sargujapolice.databinding.FragmentProfileDetailBinding;

import org.json.JSONObject;

import java.lang.reflect.Type;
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

public class ProfileDetailFragment extends Fragment {
    private static final String TAG = "ProfileDetailsFragment";
    private FragmentProfileDetailBinding binding;
    private LinearLayoutManager mLayMgr;
    private PostAdapter mPostingAdapter;
    private List<Complain> mComplainList =new ArrayList<>();
    private List<Postings> mPostingList =new ArrayList<>();
    private ProgressDialog mProgressDialog;
    private Retrofit mRetrofit;
    private APIService mService;
    private Context mContext;
    private String api_key;
    private User user;
    String key="P";
    public ProfileDetailFragment(){}
    public static ProfileDetailFragment newInstance(){
        ProfileDetailFragment fragment = new ProfileDetailFragment();
        return fragment;
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(inflater,R.layout.fragment_profile_detail, container, false);
        View view = binding.getRoot();
        //ToolbarUtils.disableBackButton(this);
        mContext=getActivity().getApplicationContext();
        mRetrofit = new Retrofit.Builder().baseUrl(Const.BASE_URL).addConverterFactory(ScalarsConverterFactory.create()).addConverterFactory(GsonConverterFactory.create()).build();
        mService = mRetrofit.create(APIService.class);
        mProgressDialog = new ProgressDialog(getActivity());
        user = SharedPrefMgr.getInstance(getContext()).getUser();
        api_key = user.getApi_key();
        binding.tvUsername.setText(user.getUs_fname());
        binding.tvMobile.setText(Commons.maskMobileNumber(user.getUs_mobile())+"");
        mLayMgr = new LinearLayoutManager(getActivity());
        binding.rvList.setLayoutManager(mLayMgr);
        mPostingAdapter = new PostAdapter(getActivity().getApplicationContext(), mPostingList);
        mPostingAdapter.setOnCardListener(cardActionListener);
        binding.rvList.setAdapter(mPostingAdapter);
        Bundle b = getArguments();
        if(b!=null) {
            key = b.getString("KEY");
            if (key == "O") {
                getOthers(api_key, user.getUs_id());
            }else{
                getPostings(api_key, user.getUs_id());
            }
        }
        return view;
    }
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }
    private CardActionListener cardActionListener = new CardActionListener() {
        @Override
        public void onAdd(int po) {
        }

        @Override
        public void onView(int po) {
            Log.d(TAG, "onView: "+ mComplainList.get(po).getId());
        }

        @Override
        public void onClick(int po) {

        }

        @Override
        public void onDelete(int po) {
            delPostings(po,api_key,mPostingList.get(po).getId());
//            getPostings(api_key,user.getUs_id());
        }

        @Override
        public void onEdit(int po) {

        }
    };
    private void getPostings(String api_key,String us_id) {
        mProgressDialog.setMessage("जानकारी प्राप्त होने तक प्रतीक्षा करें...");
        mProgressDialog.show();
        Map<String,Object> loginObj = new ArrayMap<>();
        loginObj.put("api_key",api_key);
        loginObj.put("us_id",us_id);
        RequestBody body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"),(new JSONObject(loginObj)).toString());
        Call<JsonObject> call = mService.getPostings(body);
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, retrofit2.Response<JsonObject> response) {
                mProgressDialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body() != null && response.body().has("status") && response.body().has("data")) {
                    JsonArray news_array= response.body().getAsJsonArray("data");
                    Gson gson = new Gson();
                    Type type = new TypeToken<List<Postings>>() {}.getType();
                    List<Postings> postings = gson.fromJson(news_array, type);
                    if(postings.size()>0) {
                        mPostingList = postings;
                        mPostingAdapter.updateResult(mPostingList);
                    }
                    binding.cardPosting.setVisibility(View.VISIBLE);
                    binding.cardOthers.setVisibility(View.GONE);

                    }else{
                        Toast.makeText(mContext, "No data received", Toast.LENGTH_LONG).show();
                    }
                }else{
                    Toast.makeText(mContext, "Invalid response", Toast.LENGTH_LONG).show();
                }
            }
            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                mProgressDialog.dismiss();
                Toast.makeText(mContext, "Unable to connect to server", Toast.LENGTH_LONG).show();
            }
        });
    }
    private void getOthers(String api_key,String us_id) {
        mProgressDialog.setMessage("जानकारी प्राप्त होने तक प्रतीक्षा करें...");
        mProgressDialog.show();
        Map<String,Object> loginObj = new ArrayMap<>();
        loginObj.put("api_key",api_key);
        loginObj.put("us_id",us_id);
        RequestBody body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"),(new JSONObject(loginObj)).toString());
        Call<JsonObject> call = mService.getOthers(body);
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, retrofit2.Response<JsonObject> response) {
                mProgressDialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body() != null && response.body().has("status") && response.body().has("data")) {
                        String trs= response.body().get("trainings").getAsString();
                    JsonObject news_array= response.body().getAsJsonObject("data");
                    Gson gson = new Gson();
                    Type type = new TypeToken<UserOtherDetails>() {}.getType();
                    UserOtherDetails other = gson.fromJson(news_array, type);
                    String edu = "";
                        if (other != null) {
                            if ("1".equals(other.getTen())) { // Safely check for "1"
                                edu += "10th, ";
                            }
                            if ("1".equals(other.getTwe())) { // Safely check for "1"
                                edu += "12th, ";
                            }
                            if ("1".equals(other.getGrad())) { // Safely check for "1"
                                edu += "\n Graduation ";
                                if (other.getGrad_sub() != null && !other.getGrad_sub().isEmpty()) { // Check if grad_sub is not null or empty
                                    edu += " in: " + other.getGrad_sub();
                                }
                            }
                            if ("1".equals(other.getPgrad())) { // Safely check for "1"
                                edu += " \n Post Graduation,";
                            }
                            if ("1".equals(other.getPhd())) { // Safely check for "1"
                                edu += "\n P.H.D, ";
                            }
                        }

                        binding.tvEd.setText(edu.trim());
                        binding.tvAw.setText(other.getAwards() != null && !other.getAwards().isEmpty() ? other.getAwards() : "");
                        binding.tvTr.setText(trs != null ? trs.trim() : "");
                        binding.tvPr.setText(other.getWork_area() != null ? other.getWork_area().trim() : "");

                        if ("1".equals(other.getIf_cyber_prahari())) {
                            binding.ifCy.setText("क्या साइबर प्रहरी कार्यक्रम का हिस्सा हैं : हाँ");
                            String cyd = "ज़िला :" + (other.getPr_dist_id() != null ? other.getPr_dist_id() : "")
                                    + ", थाना :" + (other.getPr_thana_id() != null ? other.getPr_thana_id() : "")
                                    + ", बीट का नाम/क्रमांक  : " + (other.getBeat_name() != null ? other.getBeat_name() : "")
                                    + ", उपबीट में आने वाले ग्राम/वार्ड की संख्या : " + (other.getUpbeat_name() != null ? other.getUpbeat_name() : "")
                                    + ", कितने ग्रुप बनाये (संख्या) : " + (other.getGroup_count() != null ? other.getGroup_count() : "")
                                    + ", कितने लोगों को जोड़ा गया : " + (other.getPeople_count() != null ? other.getPeople_count() : "");
                            binding.cyD.setText(cyd);
                        } else {
                            binding.ifCy.setText("क्या साइबर प्रहरी कार्यक्रम का हिस्सा हैं : नहीं");
                        }
                        binding.othR.setText(other.getExtra_remark() != null ? other.getExtra_remark() : "");

                    binding.cardPosting.setVisibility(View.GONE);
                    binding.cardOthers.setVisibility(View.VISIBLE);
                }else{
                    Toast.makeText(mContext, "No data received", Toast.LENGTH_LONG).show();
                }
            }else{
                Toast.makeText(mContext, "Invalid response", Toast.LENGTH_LONG).show();
            }
            }
            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                mProgressDialog.dismiss();
                Toast.makeText(mContext, "Unable to connect to server", Toast.LENGTH_LONG).show();
            }
        });
    }
    private void delPostings(int po,String api_key,String id) {
        mProgressDialog.setMessage("जानकारी प्राप्त होने तक प्रतीक्षा करें...");
        mProgressDialog.show();
        Map<String,Object> loginObj = new ArrayMap<>();
        loginObj.put("api_key",api_key);
        loginObj.put("id",id);
        RequestBody body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"),(new JSONObject(loginObj)).toString());
        Call<JsonObject> call = mService.deletePosting(body);
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, retrofit2.Response<JsonObject> response) {
                mProgressDialog.dismiss();
                if (response.isSuccessful()) {
                    String message= String.valueOf(response.body().get("message"));
                    Toast.makeText(getActivity(),message,Toast.LENGTH_LONG).show();
                    mPostingList.remove(po);
                    mPostingAdapter.notifyItemRemoved(po);
                    mPostingAdapter.notifyDataSetChanged();
                }
            }
            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                mProgressDialog.dismiss();
                Toast.makeText(mContext, "Unable to connect to server", Toast.LENGTH_LONG).show();
            }
        });
    }
}