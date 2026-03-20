package com.sparkleserv.sargujapolice;

import android.app.DownloadManager;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.util.ArrayMap;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebViewClient;
import android.widget.ImageView;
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
import com.sparkleserv.sargujapolice.Adapter.LawAdapter;
import com.sparkleserv.sargujapolice.Adapter.NewsAdapter;
import com.sparkleserv.sargujapolice.Apis.APIService;
import com.sparkleserv.sargujapolice.Apis.Const;
import com.sparkleserv.sargujapolice.Models.Complain;
import com.sparkleserv.sargujapolice.Models.News;
import com.sparkleserv.sargujapolice.Models.User;
import com.sparkleserv.sargujapolice.Utils.SharedPrefMgr;
import com.sparkleserv.sargujapolice.databinding.FragmentNewsDetailBinding;
import com.sparkleserv.sargujapolice.databinding.FragmentPostlistBinding;
import com.squareup.picasso.Picasso;

import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.net.ssl.HttpsURLConnection;

import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.scalars.ScalarsConverterFactory;

public class NewsDetailFragment extends Fragment {
    private static final String TAG = "NewsDetailFragment";
    private FragmentNewsDetailBinding binding;
    private ProgressDialog mProgressDialog;
    private Retrofit mRetrofit;
    private APIService mService;
    private Context mContext;
    private String api_key,newsId,key;
    private User user;
    public NewsDetailFragment() {
    }
    public static NewsDetailFragment newInstance() {
        NewsDetailFragment fragment = new NewsDetailFragment();
        return fragment;
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(inflater,R.layout.fragment_news_detail, container, false);
        View view = binding.getRoot();
        mContext=getActivity().getApplicationContext();
        mRetrofit = new Retrofit.Builder().baseUrl(Const.BASE_URL).addConverterFactory(ScalarsConverterFactory.create()).addConverterFactory(GsonConverterFactory.create()).build();
        mService = mRetrofit.create(APIService.class);
        mProgressDialog = new ProgressDialog(getActivity());
        user = SharedPrefMgr.getInstance(getContext()).getUser();
        api_key = user.getApi_key();
        Bundle b = getArguments();
        if(b!=null) {
            newsId= b.getString("nID");
            key= b.getString("KEY");
            if(newsId=="0"){
                binding.tvTitle.setText("सशक्त मोबाइल ऐप का आधिकारिक शुभारंभ ");
                binding.tvDate.setText("-");
                binding.tvDesc.setText("सशक्त मोबाइल ऐप का आधिकारिक शुभारंभ जल्द ही पूरे छत्तीसगढ़ के लिए किया जा रहा है।");
            }else {
                getNews(api_key, newsId, key);
            }
        }
        return view;
    }
    private void getNews(String api_key,String nID,String key) {
        mProgressDialog.setMessage("कृपया प्रतीक्षा करें, जानकारी लोड हो रही है ..");
        mProgressDialog.show();
        Map<String,Object> loginObj = new ArrayMap<>();
        loginObj.put("api_key",api_key);
        loginObj.put("news_id",nID);
        RequestBody body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"),(new JSONObject(loginObj)).toString());
        Call<JsonObject> call = mService.getNewsDetail(body);
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, retrofit2.Response<JsonObject> response) {
                mProgressDialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body() != null && response.body().has("status") && response.body().has("data")) {
                        JsonObject newsObj= response.body().getAsJsonObject("data");
                    Gson gson = new Gson();
                    Type type = new TypeToken<News>() {}.getType();
                    News news = gson.fromJson(newsObj, type);
                    if(key=="N") {
                        String imageUri = Const.IMG_URL + "/news/" + news.getNews_file();
                        Picasso.with(getActivity()).load(imageUri).fit().centerCrop()
                                .placeholder(R.drawable.placeholder)
                                .error(R.drawable.placeholder)
                                .into(binding.newsImg);
                        binding.llImg.setVisibility(View.VISIBLE);
                        binding.tvDate.setText(news.getNews_date()+"");
                    } else if(key=="C" || key=="L"){
                        String fileUri = Const.IMG_URL + "law/" + news.getNews_file();
                        downloadFile(fileUri, news.getNews_title());
                        binding.llWeb.setVisibility(View.VISIBLE);
                        binding.tvDate.setText("");
                    }
                    binding.tvTitle.setText(news.getNews_title()+"");
                    binding.tvDesc.setText(news.getNews_desc()+"");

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
                Toast.makeText(mContext, "Unable to get response", Toast.LENGTH_LONG).show();
            }
        });
    }
    private void downloadFile(String fileUrl, String fileTitle) {
        String sanitizedFileTitle = fileTitle.replaceAll("[^a-zA-Z0-9.-]", "_");

        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(fileUrl));
        request.setTitle(sanitizedFileTitle);
        request.setDescription("Downloading: " + fileTitle);
        request.setMimeType("application/pdf");
        request.setAllowedNetworkTypes(DownloadManager.Request.NETWORK_WIFI | DownloadManager.Request.NETWORK_MOBILE);
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "SP/" + sanitizedFileTitle + ".pdf");

        DownloadManager downloadManager = (DownloadManager) getActivity().getSystemService(Context.DOWNLOAD_SERVICE);
        if (downloadManager != null) {
            long downloadId = downloadManager.enqueue(request);
            Log.d(TAG, "Download started: " + downloadId);
            Toast.makeText(mContext, "Download started...", Toast.LENGTH_SHORT).show();
        } else {
            Log.e(TAG, "DownloadManager is null");
            Toast.makeText(mContext, "Unable to download file", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == 1) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(mContext, "Permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(mContext, "Permission denied", Toast.LENGTH_SHORT).show();
            }
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

}