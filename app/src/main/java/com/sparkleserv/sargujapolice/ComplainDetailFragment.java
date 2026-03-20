package com.sparkleserv.sargujapolice;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.Settings;
import android.util.ArrayMap;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.sparkleserv.sargujapolice.Adapter.ComplainAdapter;
import com.sparkleserv.sargujapolice.Adapter.ComplainProgressAdapter;
import com.sparkleserv.sargujapolice.Adapter.NewsAdapter;
import com.sparkleserv.sargujapolice.Apis.APIService;
import com.sparkleserv.sargujapolice.Apis.Const;
import com.sparkleserv.sargujapolice.Listners.CardActionListener;
import com.sparkleserv.sargujapolice.Models.Complain;
import com.sparkleserv.sargujapolice.Models.ComplainProgress;
import com.sparkleserv.sargujapolice.Models.News;
import com.sparkleserv.sargujapolice.Models.User;
import com.sparkleserv.sargujapolice.Utils.SharedPrefMgr;
import com.sparkleserv.sargujapolice.databinding.FragmentComplainDetailBinding;
import com.sparkleserv.sargujapolice.databinding.FragmentNewsDetailBinding;
import com.squareup.picasso.Picasso;

import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.util.List;
import java.util.Map;

import javax.net.ssl.HttpsURLConnection;

import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.scalars.ScalarsConverterFactory;
import com.sparkleserv.sargujapolice.ToolbarUtils;


public class ComplainDetailFragment extends Fragment {
    private static final String TAG = "NewsDetailFragment";
    private FragmentComplainDetailBinding binding;
    private ProgressDialog mProgressDialog;
    private Retrofit mRetrofit;
    private APIService mService;
    private Context mContext;
    private String api_key,device_id,rep_code,key;
    private User user;
    private LinearLayoutManager mComplainLayMgr;
    private RecyclerView rvComplainListView;
    private ComplainProgressAdapter mComplainAdapter;
    private List<ComplainProgress> mComplainList=null;
    public ComplainDetailFragment() {
    }
    public static ComplainDetailFragment newInstance() {
        ComplainDetailFragment fragment = new ComplainDetailFragment();
        return fragment;
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(inflater,R.layout.fragment_complain_detail, container, false);
        View view = binding.getRoot();
        ToolbarUtils.enableBackButton(this);
        mContext=getActivity().getApplicationContext();
        mRetrofit = new Retrofit.Builder().baseUrl(Const.BASE_URL).addConverterFactory(ScalarsConverterFactory.create()).addConverterFactory(GsonConverterFactory.create()).build();
        mService = mRetrofit.create(APIService.class);
        mProgressDialog = new ProgressDialog(getActivity());
        user = SharedPrefMgr.getInstance(getContext()).getUser();
        api_key = user.getApi_key();
        device_id= Settings.Secure.getString(getActivity().getContentResolver(), Settings.Secure.ANDROID_ID);
        mComplainLayMgr = new LinearLayoutManager(getActivity());
        rvComplainListView = view.findViewById(R.id.rv_vehicleList);
        rvComplainListView.setLayoutManager(mComplainLayMgr);
        mComplainAdapter = new ComplainProgressAdapter(getActivity().getApplicationContext(), mComplainList);
        mComplainAdapter.setOnCardListener(cardActionListener);
        rvComplainListView.setAdapter(mComplainAdapter);

        Bundle b = getArguments();
        if(b!=null) {
            rep_code= b.getString("rep_code");
            getNews(api_key,rep_code);
        }
        return view;
    }
    private CardActionListener cardActionListener = new CardActionListener() {
        @Override
        public void onAdd(int po) {

        }

        @Override
        public void onView(int po) {

        }

        @Override
        public void onClick(int po) {

        }

        @Override
        public void onDelete(int po) {

        }

        @Override
        public void onEdit(int po) {

        }
    };
    private void getNews(String api_key,String rep_code) {
        mProgressDialog.setMessage("जानकारी प्राप्त होने तक प्रतीक्षा करें...");
        mProgressDialog.show();
        Map<String,Object> loginObj = new ArrayMap<>();
        loginObj.put("api_key",api_key);
        loginObj.put("rep_code",rep_code);
        RequestBody body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"),(new JSONObject(loginObj)).toString());
        Call<JsonObject> call = mService.getComplainDetail(body);
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, retrofit2.Response<JsonObject> response) {
                mProgressDialog.dismiss();
                if (response.isSuccessful()) {
                    int status= Integer.parseInt(response.body().get("status").toString());
                    String message= String.valueOf(response.body().get("message"));
                    JsonObject jObj= response.body().getAsJsonObject("data");
                    JsonArray jArr= response.body().getAsJsonArray("progress");
                    Gson gson = new Gson();
                    Type type = new TypeToken<Complain>() {}.getType();
                    Type type1 = new TypeToken<List<ComplainProgress>>() {}.getType();
                    Complain complain = gson.fromJson(jObj, type);
                    binding.ack.setText(complain.getAck_no()+"");
                    binding.incdate.setText(complain.getIncident_date()+"");
                    binding.repdate.setText(complain.getReport_date()+"");
                    binding.place.setText(complain.getInc_place()+"");
                    binding.dist.setText(complain.getDist_id()+"");
                    binding.thana.setText(complain.getThana_id()+"");
                    binding.place.setText((complain.getInc_place()!=null?complain.getInc_place():"")+"");
                    binding.vhTN.setText(complain.getVehicle_type()+" "+complain.getVehicle_name());
                    binding.vhReg.setText(complain.getVehicle_regno()+"");
                    binding.vhChEn.setText(complain.getChessis_no()+"/"+complain.getEngine_no());
                    binding.vhOwn.setText(complain.getOwner_name()+(complain.getOwner_contact()!=null?", मो :"+complain.getOwner_contact():"")+(complain.getOwner_address()!=null?",पता : "+complain.getOwner_address():""));
                    List<ComplainProgress> cpList = gson.fromJson(jArr, type1);
                    mComplainList = cpList;
                    mComplainAdapter.updateResult(mComplainList);
                    String imageUri = Const.IMG_URL + "/issuance/" + complain.getFile_name();
                    if(complain.getFile_name()!=""){
                        Picasso.with(getActivity()).load(imageUri).fit().centerCrop()
                                .placeholder(R.drawable.placeholder)
                                .error(R.drawable.placeholder)
                                .into(binding.newsImg);
                        binding.llImg.setVisibility(View.VISIBLE);
                    }
                }else{
                    Toast.makeText(mContext, "Unable to get details", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                mProgressDialog.dismiss();
                Toast.makeText(mContext, "Unable to get response", Toast.LENGTH_LONG).show();
            }
        });
    }
//    @Override
//    public void onDestroyView() {
//        super.onDestroyView();
//        ToolbarUtils.disableBackButton(this); // 👈 Disable bac button here
//        binding = null;
//    }

}