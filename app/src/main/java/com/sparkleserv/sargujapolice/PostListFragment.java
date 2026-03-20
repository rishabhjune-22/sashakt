package com.sparkleserv.sargujapolice;

import static android.view.View.GONE;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.ArrayMap;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.view.MenuHost;
import androidx.core.view.MenuProvider;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.Lifecycle;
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
import com.sparkleserv.sargujapolice.Listners.CardActionListener;
import com.sparkleserv.sargujapolice.Models.Complain;
import com.sparkleserv.sargujapolice.Models.News;
import com.sparkleserv.sargujapolice.Models.User;
import com.sparkleserv.sargujapolice.Utils.SharedPrefMgr;
import com.sparkleserv.sargujapolice.databinding.FragmentPostlistBinding;

import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.scalars.ScalarsConverterFactory;

public class PostListFragment extends Fragment {

    private static final String TAG = "PostListFragment";
    private FragmentPostlistBinding binding;
    private LinearLayoutManager mLayMgr;
    private NewsAdapter mNewsAdapter;
    private ComplainAdapter mComplainAdapter;
    private LawAdapter mLawAdapter;
    private List<News> mNewsList;
    private List<News> mLawList;
    private List<Complain> mComplainList;
    private ProgressDialog mProgressDialog;
    private Retrofit mRetrofit;
    private APIService mService;
    private Context mContext;
    private String api_key, device_id;
    private String key = "V";
    private User user;
    private CardView search_card;

    public PostListFragment() {}

    public static PostListFragment newInstance() {
        return new PostListFragment();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_postlist, container, false);
        View view = binding.getRoot();

        mContext = requireContext();
        mRetrofit = new Retrofit.Builder()
                .baseUrl(Const.BASE_URL)
                .addConverterFactory(ScalarsConverterFactory.create())
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        mService = mRetrofit.create(APIService.class);
        mProgressDialog = new ProgressDialog(getActivity());

        user = SharedPrefMgr.getInstance(getContext()).getUser();
        api_key = user.getApi_key();
        device_id = Settings.Secure.getString(getActivity().getContentResolver(), Settings.Secure.ANDROID_ID);

        if (getArguments() != null) {
            key = getArguments().getString("KEY");
        }

        binding.rvListview.setLayoutManager(new LinearLayoutManager(getActivity()));
        ToolbarUtils.enableBackButton(this);

        if ("V".equals(key)) {
            getActivity().setTitle("वाहन चोरी की शिकायतें");
            binding.tvTitle.setText("वाहन चोरी की शिकायतें");
            binding.searchCard.setVisibility(View.VISIBLE);
            mComplainAdapter = new ComplainAdapter(mContext, mComplainList);
            mComplainAdapter.setOnCardListener(cardActionListener);
            binding.rvListview.setAdapter(mComplainAdapter);
            if (api_key != null) getComplains(api_key);

        } else if ("N".equals(key)) {
            getActivity().setTitle("महत्वपूर्ण सूचनाएं");
            binding.tvTitle.setText("महत्वपूर्ण सूचनाएं");
            binding.searchCard.setVisibility(GONE);
            mNewsAdapter = new NewsAdapter(mContext, mNewsList);
            mNewsAdapter.setOnCardListener(cardActionListener1);
            binding.rvListview.setAdapter(mNewsAdapter);
            if (api_key != null) getNews(api_key, 'N');
        } else if ("L".equals(key)) {
            getActivity().setTitle("Laws");
            binding.tvTitle.setText("Laws");
            binding.searchCard.setVisibility(GONE);
            mLawAdapter = new LawAdapter(mContext, mLawList);
            mLawAdapter.setOnCardListener(cardActionListener1);
            binding.rvListview.setAdapter(mLawAdapter);
            if (api_key != null) getNews(api_key, 'L');

        } else if ("C".equals(key)) {
            getActivity().setTitle("Circulars");
            binding.tvTitle.setText("Circulars");
            binding.searchCard.setVisibility(GONE);
            mLawAdapter = new LawAdapter(mContext, mLawList);
            mLawAdapter.setOnCardListener(cardActionListener1);
            binding.rvListview.setAdapter(mLawAdapter);
            if (api_key != null) getNews(api_key, 'C');
        }
        binding.btnSearch.setOnClickListener(v -> {
            if (!"V".equals(key) || mComplainAdapter == null) return;

            String query = binding.etSearch.getText().toString().trim();

            if (query.isEmpty()) {
                Toast.makeText(mContext, "कृपया सर्च टेक्स्ट दर्ज करें", Toast.LENGTH_SHORT).show();
                return;
            }

            // Filter and log always, even if no matches
            mComplainAdapter.getFilter().filter(query, count -> {
                boolean success = true;

                Log.d(TAG, "Search Result Count = " + count);

                if (api_key != null) {
                    logComplainSearch(api_key, query, success);
                }

                if (!success) {
                    Toast.makeText(mContext,
                            "कोई मिलान नहीं मिला",
                            Toast.LENGTH_SHORT).show();
                }
            });
        });
        return view;
    }
    private CardActionListener cardActionListener = new CardActionListener() {
        @Override public void onAdd(int po) {}
        @Override public void onView(int po) {}
        @Override public void onClick(int po) {
            ComplainDetailFragment frg = new ComplainDetailFragment();
            Bundle args = new Bundle();
            Complain clicked = mComplainAdapter.getItem(po);
            if (clicked != null) {
                args.putString("rep_code", clicked.getRep_code());
                loadFragment(frg, args);
            }
            loadFragment(frg, args);
        }
        @Override public void onDelete(int po) {}
        @Override public void onEdit(int po) {}
    };

    private CardActionListener cardActionListener1 = new CardActionListener() {
        @Override public void onAdd(int po) {}
        @Override public void onView(int po) {}
        @Override public void onClick(int po) {
            Fragment frg;
            Bundle args = new Bundle();
            args.putString("KEY", key);
            if ("C".equals(key) || "L".equals(key)) {
                frg = new LawDetailFragment();
                args.putString("nID", mLawList.get(po).getNews_id());
            } else {
                frg = new NewsDetailFragment();
                args.putString("nID", mNewsList.get(po).getNews_id());
            }
            loadFragment(frg, args);
        }
        @Override public void onDelete(int po) {}
        @Override public void onEdit(int po) {}
    };

    private void loadFragment(Fragment fr, Bundle args) {
        fr.setArguments(args);
        FragmentTransaction transaction = requireActivity().getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.container, fr);
        transaction.addToBackStack(null);
        transaction.commit();
    }

    private void getNews(String api_key, char cType) {
        mProgressDialog.setMessage("\u091c\u093e\u0928\u0915\u093e\u0930\u0940 \u092a\u094d\u0930\u093e\u092a\u094d\u0924 \u0939\u094b\u0928\u0947 \u0924\u0915 \u092a\u094d\u0930\u0924\u0940\u0915\u094d\u0937\u093e \u0915\u0930\u0947\u0902...");
        mProgressDialog.show();
        Map<String, Object> bodyMap = new ArrayMap<>();
        bodyMap.put("api_key", api_key);
        bodyMap.put("limit", 0);
        bodyMap.put("cType", cType);

        RequestBody body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"),
                new JSONObject(bodyMap).toString());

        mService.getNews(body).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, retrofit2.Response<JsonObject> response) {
                mProgressDialog.dismiss();
                if (response.isSuccessful()) {
                    JsonArray dataArray = response.body().getAsJsonArray("data");
                    List<News> newsList = new Gson().fromJson(dataArray, new TypeToken<List<News>>(){}.getType());
                    if (cType == 'L' || cType == 'C') {
                        mLawList = newsList;
                        mLawAdapter.updateResult(mLawList);
                    } else if (cType == 'N') {
                        mNewsList = newsList;
                        mNewsAdapter.updateResult(mNewsList);
                    }
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                mProgressDialog.dismiss();
                Toast.makeText(mContext, "Unable to connect to server", Toast.LENGTH_LONG).show();
                Log.e(TAG, "onFailure: ", t);
            }
        });
    }

    private void getComplains(String api_key) {
        mProgressDialog.setMessage("\u091c\u093e\u0928\u0915\u093e\u0930\u0940 \u092a\u094d\u0930\u093e\u092a\u094d\u0924 \u0939\u094b\u0928\u0947 \u0924\u0915 \u092a\u094d\u0930\u0924\u0940\u0915\u094d\u0937\u093e \u0915\u0930\u0947\u0902...");
        mProgressDialog.show();
        Map<String, Object> bodyMap = new ArrayMap<>();
        bodyMap.put("api_key", api_key);
        bodyMap.put("limit", 0);

        RequestBody body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"),
                new JSONObject(bodyMap).toString());

        mService.getComplains(body).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, retrofit2.Response<JsonObject> response) {
                mProgressDialog.dismiss();
                if (response.isSuccessful()) {
                    JsonArray dataArray = response.body().getAsJsonArray("data");
                    List<Complain> complainList = new Gson().fromJson(dataArray, new TypeToken<List<Complain>>(){}.getType());
                    mComplainList = complainList;
                    mComplainAdapter.updateResult(mComplainList);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                mProgressDialog.dismiss();
                Toast.makeText(mContext, "Unable to connect to server", Toast.LENGTH_LONG).show();
                Log.e(TAG, "onFailure: ", t);
            }
        });
    }
    @Override
    public void onResume() {
        super.onResume();
        if (binding != null && binding.etSearch != null) {
            binding.etSearch.setText("");
            if ("V".equals(key) && mComplainAdapter != null) {
                mComplainAdapter.getFilter().filter("");
            }
        }
    }
    private void logComplainSearch(String apiKey, String repCode, boolean success) {
        try {
            Map<String, Object> bodyMap = new ArrayMap<>();
            bodyMap.put("api_key", apiKey);
            bodyMap.put("rep_code", repCode);   // here I'm treating rep_code as the search text
            bodyMap.put("success", success);

            RequestBody body = RequestBody.create(
                    okhttp3.MediaType.parse("application/json; charset=utf-8"),
                    new JSONObject(bodyMap).toString()
            );

            mService.logComplainSearch(body).enqueue(new Callback<JsonObject>() {
                @Override
                public void onResponse(Call<JsonObject> call, retrofit2.Response<JsonObject> response) {
                    // You can ignore or log for debugging
                    Log.d(TAG, "logComplainSearch response: " + response.code());
                }

                @Override
                public void onFailure(Call<JsonObject> call, Throwable t) {
                    Log.e(TAG, "logComplainSearch failed", t);
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "logComplainSearch: error building request", e);
        }
    }

}
