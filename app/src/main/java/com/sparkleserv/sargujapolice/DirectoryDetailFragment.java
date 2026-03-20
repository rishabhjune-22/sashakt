package com.sparkleserv.sargujapolice;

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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.sparkleserv.sargujapolice.Adapter.ComplainAdapter;
import com.sparkleserv.sargujapolice.Adapter.NewsAdapter;
import com.sparkleserv.sargujapolice.Adapter.PostAdapter;
import com.sparkleserv.sargujapolice.Apis.APIService;
import com.sparkleserv.sargujapolice.Apis.Const;
import com.sparkleserv.sargujapolice.Models.Complain;
import com.sparkleserv.sargujapolice.Models.Postings;
import com.sparkleserv.sargujapolice.Models.User;
import com.sparkleserv.sargujapolice.Models.UserOtherDetails;
import com.sparkleserv.sargujapolice.Utils.SharedPrefMgr;
import com.sparkleserv.sargujapolice.databinding.FragmentDirectoryDetailBinding;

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

public class DirectoryDetailFragment extends Fragment {
    private static final String TAG = "ProfileDetailsFragment";
    private FragmentDirectoryDetailBinding binding;
    private LinearLayoutManager mLayMgr;
    private NewsAdapter mEAdapter;
    private PostAdapter mPostingAdapter;
    private List<Complain> mComplainList =new ArrayList<>();
    private ComplainAdapter mVAdapter;
    private List<Complain> mVehicleInfoList=new ArrayList<>();
    private List<Postings> mPostingList =new ArrayList<>();
    private RecyclerView rvListview,rvListview1;
    private ProgressDialog mProgressDialog;
    private Retrofit mRetrofit;
    private APIService mService;
    private Context mContext;
    private String api_key,device_id;
    HashMap mHashmap;
    String total_migrated,total_returned= String.valueOf(0);
    private User user;
    String us_id,name,mob,tel_o,tel_r,dist,thana,post="";
    public DirectoryDetailFragment(){}
    public static DirectoryDetailFragment newInstance(){
        DirectoryDetailFragment fragment = new DirectoryDetailFragment();
        return fragment;
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(inflater,R.layout.fragment_directory_detail, container, false);
        View view = binding.getRoot();
        ToolbarUtils.enableBackButton(this);

        mContext=getActivity().getApplicationContext();
        mRetrofit = new Retrofit.Builder().baseUrl(Const.BASE_URL).addConverterFactory(ScalarsConverterFactory.create()).addConverterFactory(GsonConverterFactory.create()).build();
        mService = mRetrofit.create(APIService.class);
        mProgressDialog = new ProgressDialog(getActivity());
        user = SharedPrefMgr.getInstance(getContext()).getUser();
        api_key = user.getApi_key();
        device_id= Settings.Secure.getString(getActivity().getContentResolver(), Settings.Secure.ANDROID_ID);


        Bundle b = getArguments();
        if(b!=null) {
            us_id= b.getString("us_id");
            name= b.getString("name");
            mob= b.getString("mob");
            post= b.getString("post");
            dist= b.getString("dist");
            thana= b.getString("thana");
            tel_o= b.getString("tel_o");
            tel_r= b.getString("tel_r");
        }
        binding.tvName.setText(name);
        binding.tvMobile.setText(mob+"");
        binding.tvPost.setText(post+"");
        binding.tvDist.setText(dist+"");
        binding.tvThana.setText(thana+"");
        binding.tvOffice.setText(tel_o+"");
        binding.tvHome.setText(tel_r+"");
        if(tel_o.equals(""))
            binding.llO.setVisibility(View.GONE);
        else
            binding.llO.setVisibility(View.VISIBLE);
        if(tel_r.equals(""))
            binding.llR.setVisibility(View.GONE);
        else
            binding.llR.setVisibility(View.VISIBLE);
        getOthers(api_key,us_id);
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

    private void getOthers(String api_key,String us_id) {
        mProgressDialog.setMessage("जानकारी प्राप्त होने तक प्रतीक्षा करें...");
        mProgressDialog.show();
        Map<String,Object> loginObj = new ArrayMap<>();
        loginObj.put("api_key",api_key);
        loginObj.put("us_id",us_id);
        RequestBody body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"),(new JSONObject(loginObj)).toString());
        Log.d(TAG, "getOthers: "+new JSONObject(loginObj));
        Call<JsonObject> call = mService.getOthers(body);
        call.enqueue(new Callback<JsonObject>() {

            @Override
            public void onResponse(Call<JsonObject> call, retrofit2.Response<JsonObject> response) {
                mProgressDialog.dismiss();
                if (response.isSuccessful()) {
                    int status= Integer.parseInt(response.body().get("status").toString());
                    String message= String.valueOf(response.body().get("message"));
                    String trs= String.valueOf(response.body().get("trainings"));
                    JsonArray dataArray = response.body().getAsJsonArray("data");

                    UserOtherDetails other = null;
                    if (dataArray != null && dataArray.size() > 0) {
                        JsonObject news_object = dataArray.get(0).getAsJsonObject();
                        other = new Gson().fromJson(news_object, UserOtherDetails.class);
                    }

                    if (other == null) {
                        Toast.makeText(mContext, "No details found", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String edu ="";
                    if(other.getTen().equals("1")){
                        edu+="10th, ";
                    }
                    if(other.getTwe().equals("1")){
                        edu+="12th, ";
                    }
                    if(other.getGrad().equals("1")){
                        edu+="\n Graduation ";
                        if(!other.getGrad_sub().equals("")){
                            edu+=" in: "+other.getGrad_sub();
                        }
                    }
                    if(other.getPgrad().equals("1")){
                        edu+=" \n Post Graduation,";
                    }
                    if(other.getPhd().equals("1")){
                        edu+="\n P.H.D, ";
                    }

                    binding.tvEd.setText(edu.trim());
                    binding.tvAw.setText(!other.getAwards().isEmpty() ? other.getAwards() : "");
                    binding.tvTr.setText(trs.trim());
                    binding.tvPr.setText(other.getWork_area().trim());

                    if(other.getIf_cyber_prahari().equals("1")) {
                        binding.ifCy.setText("क्या साइबर प्रहरी कार्यक्रम का हिस्सा हैं : हाँ");
                        String cyd="ज़िला :"+other.getPr_dist_id()+", थाना :"+other.getPr_thana_id()+", बीट का नाम/क्रमांक  : "+other.getBeat_name()
                                +", उपबीट में आने वाले ग्राम/वार्ड की संख्या : "+other.getUpbeat_name()
                                +", कितने ग्रुप बनाये (संख्या) : "+other.getGroup_count()
                                +", कितने लोगों को जोड़ा गया : "+other.getPeople_count();
                        binding.cyD.setText(cyd);
                    } else {
                        binding.ifCy.setText("क्या साइबर प्रहरी कार्यक्रम का हिस्सा हैं : नहीं");
                    }
                    binding.othR.setText(other.getExtra_remark());
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                mProgressDialog.dismiss();
                Log.d(TAG, "onFailure: "+t.getMessage()+call.toString());
                Toast.makeText(mContext, "Unable to connect to server", Toast.LENGTH_LONG).show();
            }
        });
    }
    private void delPostings(String api_key,String id) {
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
                    int status= Integer.parseInt(response.body().get("status").toString());
                    String message= String.valueOf(response.body().get("message"));
                    JsonArray news_array= response.body().getAsJsonArray("data");
                    Toast.makeText(getActivity(),message,Toast.LENGTH_LONG).show();
                }else{

                }
            }
            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                mProgressDialog.dismiss();
                Log.d(TAG, "onFailure: "+t.getMessage()+call.toString());
                Toast.makeText(mContext, "Unable to connect to server", Toast.LENGTH_LONG).show();
            }
        });
    }
}