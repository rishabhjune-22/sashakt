package com.sparkleserv.sargujapolice;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.Bundle;
import android.provider.Settings;
import android.util.ArrayMap;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ViewFlipper;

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
import com.sparkleserv.sargujapolice.Adapter.LawAdapter;
import com.sparkleserv.sargujapolice.Adapter.NewsAdapter;
import com.sparkleserv.sargujapolice.Adapter.ComplainAdapter;
import com.sparkleserv.sargujapolice.Apis.APIService;
import com.sparkleserv.sargujapolice.Apis.Const;
import com.sparkleserv.sargujapolice.Listners.CardActionListener;
import com.sparkleserv.sargujapolice.Models.Complain;
import com.sparkleserv.sargujapolice.Models.News;
import com.sparkleserv.sargujapolice.Models.User;
import com.sparkleserv.sargujapolice.Utils.Commons;
import com.sparkleserv.sargujapolice.Utils.SharedPrefMgr;
import com.sparkleserv.sargujapolice.databinding.FragmentHomeBinding;
import com.squareup.picasso.Picasso;
import com.sunfusheng.marqueeview.MarqueeView;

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

public class HomeFragment extends Fragment {
    private static final String TAG = "HomeFragment";
    private FragmentHomeBinding binding;
    private LinearLayoutManager mNewLayMgr,mComplainLayMgr;
    private ComplainAdapter mComplainAdapter;
    private List<News> mNewsList=null;
    private List<News> mLawList=null;
    private List<Complain> mComplainList=null;
    private RecyclerView rvNewsListView,rvComplainListView;
    private ProgressDialog mProgressDialog;
    private Retrofit mRetrofit;
    private APIService mService;
    private Context mContext;
    private String api_key;
    private User user;
    ViewFlipper flipLaw,flipCircular;
    MarqueeView marqueeView;
    public HomeFragment(){}
    public static HomeFragment newInstance(){
        HomeFragment fragment = new HomeFragment();
        return fragment;
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(inflater,R.layout.fragment_home, container, false);
        View view = binding.getRoot();
        mContext=getActivity().getApplicationContext();
        mRetrofit = new Retrofit.Builder().baseUrl(Const.BASE_URL).addConverterFactory(GsonConverterFactory.create()).build();
        mService = mRetrofit.create(APIService.class);
        mProgressDialog = new ProgressDialog(getActivity());
        user = SharedPrefMgr.getInstance(mContext).getUser();
        api_key = user.getApi_key();
        marqueeView= binding.marqueeView;
        binding.tvUsername.setText(user.getUs_fname()+"");
        binding.tvBatch.setText(user.getUs_cadre()+"");
        binding.tvMobile.setText(Commons.maskMobileNumber(user.getUs_mobile()));
        getActivity().setTitle("Dashboard");
        String imageUri = Const.IMG_URL + "/user/" + user.getUs_id()+".jpg";
        Picasso.with(getActivity()).load(imageUri).fit().centerCrop()
                .placeholder(R.drawable.logo_icon)
                .error(R.drawable.logo_icon)
                .into(binding.logoProfile);
        mComplainLayMgr = new LinearLayoutManager(getActivity());
        rvComplainListView = view.findViewById(R.id.rv_vehicleList);
        rvComplainListView.setLayoutManager(mComplainLayMgr);
        mComplainAdapter = new ComplainAdapter(getActivity().getApplicationContext(), mComplainList);
        mComplainAdapter.setOnCardListener(cardActionListener1);
        rvComplainListView.setAdapter(mComplainAdapter);
        ToolbarUtils.disableBackButton(this);
        if(api_key!=null){
            getNews(api_key,'N');
            getNews(api_key,'L');
            getNews(api_key,'C');
            getComplains(api_key);
        }
        binding.viewAllN.setOnClickListener(v->{
            PostListFragment frg2 = new PostListFragment();
            Bundle arg1 = new Bundle();
            arg1.putString("KEY","N");
            loadFragment(frg2,arg1);
        });
        binding.viewAllL.setOnClickListener(v->{
            PostListFragment frg2 = new PostListFragment();
            Bundle arg1 = new Bundle();
            arg1.putString("KEY","L");
            loadFragment(frg2,arg1);
        });
        binding.viewAllC.setOnClickListener(v->{
            PostListFragment frg2 = new PostListFragment();
            Bundle arg1 = new Bundle();
            arg1.putString("KEY","C");
            loadFragment(frg2,arg1);
        });
        binding.viewAllV.setOnClickListener(v->{
            PostListFragment frg2 = new PostListFragment();
            Bundle arg1 = new Bundle();
            arg1.putString("KEY","V");
            loadFragment(frg2,arg1);
        });
        flipLaw =(ViewFlipper)view.findViewById(R.id.lawFlip);
        flipCircular =(ViewFlipper)view.findViewById(R.id.circularFlip);
//        flipImp =(ViewFlipper)view.findViewById(R.id.ImpFlip);
        flipLaw.setOnClickListener(v->{
            PostListFragment frg2 = new PostListFragment();
            Bundle arg1 = new Bundle();
            arg1.putString("KEY","L");
            loadFragment(frg2,arg1);
        });
        flipCircular.setOnClickListener(v->{
            PostListFragment frg2 = new PostListFragment();
            Bundle arg1 = new Bundle();
            arg1.putString("KEY","C");
            loadFragment(frg2,arg1);
        });
        marqueeView.setOnItemClickListener((position, textView) -> {
            News clickedNews = mNewsList.get(position);
            NewsDetailFragment detailFragment = new NewsDetailFragment();
            Bundle args = new Bundle();
            args.putString("nID", clickedNews.getNews_id());
            args.putString("KEY", "N"); // optional if you use KEY
            detailFragment.setArguments(args);
            FragmentTransaction ft = requireActivity()
                    .getSupportFragmentManager()
                    .beginTransaction();

            ft.setCustomAnimations(
                    R.anim.fade_in, R.anim.fade_out,
                    R.anim.slide_in_right, R.anim.slide_out_left
            );

            ft.replace(R.id.container, detailFragment);
            ft.addToBackStack(null);
            ft.commit();
        });
        return view;
    }

    private void setFliperData(ViewFlipper viewFlipper, List<News> nlist) {
        if (!isAdded() || getContext() == null) return;

        Context context = requireContext(); // Safe only if isAdded() is true

        for (News news : nlist) {
            TextView tv = new TextView(context);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
            tv.setTextColor(context.getResources().getColor(R.color.purple_200));
            tv.setPadding(8, 8, 8, 8);
            tv.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            tv.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));
            tv.setText(news.getNews_title());
            viewFlipper.addView(tv);
        }

        viewFlipper.setFlipInterval(2000);
        viewFlipper.setAutoStart(true);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
       
    }
    private CardActionListener cardActionListener1 = new CardActionListener() {
        @Override
        public void onAdd(int po) {

        }

        @Override
        public void onView(int po) {
        }

        @Override
        public void onClick(int po) {
            ComplainDetailFragment frg2 = new ComplainDetailFragment();
            Bundle arg1 = new Bundle();
            arg1.putString("rep_code",mComplainList.get(po).getRep_code());
            loadFragment(frg2,arg1);
        }

        @Override
        public void onDelete(int po) {

        }

        @Override
        public void onEdit(int po) {

        }
    };
    private void loadFragment(Fragment fr,Bundle args) {
        fr.setArguments(args);
        FragmentTransaction transaction = requireActivity().getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.container, fr);
        transaction.commit();
        transaction.addToBackStack(null);
    }
    private void getNews(String api_key,Character cType) {
        mProgressDialog.setMessage("प्रतीक्षा करें, जानकारी लोड हो रही है ...");
        mProgressDialog.show();
        Map<String,Object> loginObj = new ArrayMap<>();
        loginObj.put("api_key",api_key);
        loginObj.put("limit",3);
        loginObj.put("cType",cType);
        RequestBody body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"),(new JSONObject(loginObj)).toString());
        Call<JsonObject> call = mService.getNews(body);
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, retrofit2.Response<JsonObject> response) {
                mProgressDialog.dismiss();
                if (response.isSuccessful()) {
                    JsonArray news_array= response.body().getAsJsonArray("data");
                    Gson gson = new Gson();
                    Type type = new TypeToken<List<News>>() {}.getType();
                    List<News> newsList = gson.fromJson(news_array, type);
                    if(cType=='L'){
                        mLawList = newsList;
                        setFliperData(flipLaw,mLawList);
                    }else if(cType=='C'){
                        mLawList = newsList;
                        setFliperData(flipCircular,mLawList);
                    }else if(cType=='N'){
                        mNewsList = newsList;
                        if (isAdded() && binding != null) {
                            List<String> newsHeadlines = new ArrayList<>();
                            for (News news : mNewsList) {
                                newsHeadlines.add(news.getNews_title());
                            }
                            marqueeView.startWithList(newsHeadlines);
                        }

                    }
                }
            }
            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                mProgressDialog.dismiss();
                Toast.makeText(mContext, "Unable to connect to server", Toast.LENGTH_LONG).show();
            }
        });
    }
    private void getComplains(String api_key) {
        mProgressDialog.setMessage("जानकारी प्राप्त होने तक प्रतीक्षा करें...");
        mProgressDialog.show();

        Map<String,Object> loginObj = new ArrayMap<>();
        loginObj.put("api_key", api_key);
        loginObj.put("limit", 5);

        RequestBody body = RequestBody.create(
                okhttp3.MediaType.parse("application/json; charset=utf-8"),
                (new JSONObject(loginObj)).toString()
        );

        Call<JsonObject> call = mService.getComplains(body);

        call.enqueue(new Callback<JsonObject>() {   // ✅ FIX HERE
            @Override
            public void onResponse(Call<JsonObject> call, retrofit2.Response<JsonObject> response) {
                mProgressDialog.dismiss();
                if (response.isSuccessful()) {
                    JsonArray news_array = response.body().getAsJsonArray("data");

                    Gson gson = new Gson();
                    Type type = new TypeToken<List<Complain>>(){}.getType();

                    List<Complain> complainList = gson.fromJson(news_array, type);
                    mComplainList = complainList;
                    mComplainAdapter.updateResult(mComplainList);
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