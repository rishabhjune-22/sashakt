package com.sparkleserv.sargujapolice;

import static android.content.Context.DOWNLOAD_SERVICE;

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
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.sparkleserv.sargujapolice.Adapter.NewsAdapter;
import com.sparkleserv.sargujapolice.Apis.APIService;
import com.sparkleserv.sargujapolice.Apis.Const;
import com.sparkleserv.sargujapolice.Models.News;
import com.sparkleserv.sargujapolice.Models.User;
import com.sparkleserv.sargujapolice.Utils.SharedPrefMgr;
import com.sparkleserv.sargujapolice.databinding.FragmentLawDetailBinding;
import com.sparkleserv.sargujapolice.databinding.FragmentNewsDetailBinding;
import com.squareup.picasso.Picasso;

import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Map;

import javax.net.ssl.HttpsURLConnection;

import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.scalars.ScalarsConverterFactory;

public class LawDetailFragment extends Fragment {
    private static final String TAG = "NewsDetailFragment";
    private FragmentLawDetailBinding binding;
    private NewsAdapter mNewsAdapter;
    private ProgressDialog mProgressDialog;
    private Retrofit mRetrofit;
    private APIService mService;
    private Context mContext;
    private String api_key,device_id,newsId,key;
    private User user;
    DownloadManager manager;
    private String fileUri;
    public LawDetailFragment() {
    }
    public static LawDetailFragment newInstance() {
        LawDetailFragment fragment = new LawDetailFragment();
        return fragment;
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(inflater,R.layout.fragment_law_detail, container, false);
        View view = binding.getRoot();
        if (getActivity() != null) {
            mContext = getActivity().getApplicationContext();
            mProgressDialog = new ProgressDialog(getActivity());
        }
        mRetrofit = new Retrofit.Builder().baseUrl(Const.BASE_URL).addConverterFactory(ScalarsConverterFactory.create()).addConverterFactory(GsonConverterFactory.create()).build();
        mService = mRetrofit.create(APIService.class);
        user = SharedPrefMgr.getInstance(getContext()).getUser();
        api_key = user.getApi_key();
        device_id= Settings.Secure.getString(getActivity().getContentResolver(), Settings.Secure.ANDROID_ID);
        Bundle b = getArguments();
        if(b!=null) {
            newsId= b.getString("nID");
            key= b.getString("KEY");
            getNews(api_key,newsId,key);

        }
        return view;
    }
    class RetrievePDFfromUrl extends AsyncTask<String, Void, InputStream> {
        @Override
        protected InputStream doInBackground(String... strings) {
            InputStream inputStream = null;
            try {
                URL url = new URL(strings[0]);
                HttpURLConnection urlConnection = (HttpsURLConnection) url.openConnection();
                if (urlConnection.getResponseCode() == 200) {
                    inputStream = new BufferedInputStream(urlConnection.getInputStream());
                }

            } catch (IOException e) {
                e.printStackTrace();
                return null;
            }
            return inputStream;
        }

        @Override
        protected void onPostExecute(InputStream inputStream) {
            if (inputStream != null) {
                binding.idPDFView.fromStream(inputStream).load();
            } else {
                Toast.makeText(mContext, "Unable to load PDF", Toast.LENGTH_SHORT).show();
            }
        }
    }
    private void getNews(String api_key,String nID,String key) {
        mProgressDialog.setMessage("जानकारी प्राप्त होने तक प्रतीक्षा करें...");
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
                        JsonObject newsObj = response.body().getAsJsonObject("data");
                        Gson gson = new Gson();
                        Type type = new TypeToken<News>() {
                        }.getType();
                        News news = gson.fromJson(newsObj, type);
                        fileUri = Const.IMG_URL + "law/" + news.getNews_file();
                        downloadFile(fileUri, news.getNews_title());
                        binding.tvTitle.setText(news.getNews_title() + "");
                        binding.tvDate.setText(news.getNews_date() + "");
                        binding.tvDesc.setText(news.getNews_desc() + "");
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
                Log.d(TAG, "onFailure: "+t.getMessage()+call.toString());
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