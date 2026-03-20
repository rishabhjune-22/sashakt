package com.sparkleserv.sargujapolice;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.ArrayMap;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.google.android.flexbox.JustifyContent;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.sparkleserv.sargujapolice.Adapter.ContactsAdapter;
import com.sparkleserv.sargujapolice.Adapter.DistAdapter;
import com.sparkleserv.sargujapolice.Adapter.IconsAdapter;
import com.sparkleserv.sargujapolice.Adapter.OffAdapter;
import com.sparkleserv.sargujapolice.Adapter.ThanaAdapter;
import com.sparkleserv.sargujapolice.Adapter.UserAdapter;
import com.sparkleserv.sargujapolice.Apis.APIService;
import com.sparkleserv.sargujapolice.Apis.Const;
import com.sparkleserv.sargujapolice.Listners.CardActionListener;
import com.sparkleserv.sargujapolice.Models.Contact;
import com.sparkleserv.sargujapolice.Models.OffDirectory;
import com.sparkleserv.sargujapolice.Models.SubTitle;
import com.sparkleserv.sargujapolice.Models.User;
import com.sparkleserv.sargujapolice.Models.UserDirectory;
import com.sparkleserv.sargujapolice.Models.mDistricts;
import com.sparkleserv.sargujapolice.Models.mThana;
import com.sparkleserv.sargujapolice.Utils.DiaryUtil;
import com.sparkleserv.sargujapolice.Utils.SharedPrefMgr;
import com.sparkleserv.sargujapolice.databinding.FragmentDirectoryBinding;
import com.sparkleserv.sargujapolice.databinding.FragmentDirectoryListBinding;

import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.scalars.ScalarsConverterFactory;

public class DirectoryListFragment extends Fragment {
    private static final String TAG = "DirectoryFragment";
    private FragmentDirectoryListBinding binding;
    private ProgressDialog mProgressDialog;
    private Retrofit mRetrofit;
    private APIService mService;
    private Context mContext;
    private String api_key,device_id;
    private User user;
    private LinearLayoutManager mLayMgr,mLayMgr1,mLayMgr2,mLayMgr3;
    private DistAdapter mDistAdapter;
    private List<mDistricts> mDistList=null;
    private ThanaAdapter mThanaAdapter;
    private UserAdapter mUserAdapter;
    private OffAdapter mOffAdapter;
    private List<mThana> mThanaList=null;
    private List<UserDirectory> mUserList=null;
    private List<OffDirectory> mOffList=null;
    private ArrayList<String> titleList = new ArrayList();
    private ArrayList<Integer> iconList = new ArrayList();
    private LinearLayoutManager mLayoutManager;
    private ContactsAdapter mContactsAdapter;
    private List<Contact> mContactList = new ArrayList<>();
    private RecyclerView recyclerView;
    private IconsAdapter iconsAdapter;
    private FlexboxLayoutManager layoutManager;
    BottomSheetBehavior bottomSheetBehavior;
    private List<SubTitle> mSubTitleList;
    private Gson gson = new GsonBuilder().serializeNulls().create();
    String[] mTitles = null;
    Integer[] mImages = null;
    String[] mSubTitles = null;
    private int key;
    private boolean showingUserList = false;

    public DirectoryListFragment() {
    }
    public static DirectoryListFragment newInstance() {
        DirectoryListFragment fragment = new DirectoryListFragment();
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(inflater,R.layout.fragment_directory_list, container, false);
        View view = binding.getRoot();
        ToolbarUtils.enableBackButton(this);


        requireActivity().getOnBackPressedDispatcher().addCallback(
                getViewLifecycleOwner(),
                new OnBackPressedCallback(true) {


                    @Override
                    public void handleOnBackPressed() {


                        if (showingUserList) {
                            // 👇 If user list is showing, just go back to thanas
                            binding.userList.setVisibility(View.GONE);
                            binding.etSearchName.setVisibility(View.GONE);
                            binding.thanaList.setVisibility(View.VISIBLE);
                            binding.etSearch.setVisibility(View.VISIBLE);
                            showingUserList = false;
                        }
                        else {
                        //System.out.println("back pressed");
                        int selectedDirectory = getArguments().getInt("selected_directory", -1);

                        // ✅ Capture activity and fragment manager BEFORE popping
                        FragmentActivity activity = getActivity();
                        FragmentManager fragmentManager = activity.getSupportFragmentManager();

                        // ✅ Post after pop to give time for transition
                        new Handler(Looper.getMainLooper()).postDelayed(() -> {
                            Fragment parent = fragmentManager.findFragmentById(R.id.container);
                            if (parent instanceof DirectoryFragment) {
                                ((DirectoryFragment) parent).reopenBottomSheet(selectedDirectory);
                            }
                        }, 100);

                        // ✅ Now safely pop
                        fragmentManager.popBackStack();
                    }
}
                }
        );
        mContext=getActivity().getApplicationContext();
        mRetrofit = new Retrofit.Builder().baseUrl(Const.BASE_URL).addConverterFactory(GsonConverterFactory.create()).build();
        mService = mRetrofit.create(APIService.class);
        mProgressDialog = new ProgressDialog(getActivity());
        user = SharedPrefMgr.getInstance(getContext()).getUser();
        api_key = user.getApi_key();
        device_id= Settings.Secure.getString(getActivity().getContentResolver(), Settings.Secure.ANDROID_ID);

        mLayMgr1 = new LinearLayoutManager(getActivity());
        binding.thanaList.setLayoutManager(mLayMgr1);
        mThanaAdapter = new ThanaAdapter(getActivity().getApplicationContext(), mThanaList);
        mThanaAdapter.setOnCardListener(cardActionListener1);
        binding.thanaList.setAdapter(mThanaAdapter);

        mLayMgr2 = new LinearLayoutManager(getActivity());
        binding.userList.setLayoutManager(mLayMgr2);
        mUserAdapter = new UserAdapter(getActivity().getApplicationContext(), mUserList);
        mUserAdapter.setOnCardListener(cardActionListener2);
        binding.userList.setAdapter(mUserAdapter);

        mLayMgr3 = new LinearLayoutManager(getActivity());
        binding.offList.setLayoutManager(mLayMgr3);
        mOffAdapter = new OffAdapter(getActivity().getApplicationContext(), mOffList);
        mOffAdapter.setOnCardListener(cardActionListener3);
        binding.offList.setAdapter(mOffAdapter);
        Bundle b = getArguments();
        if(b!=null) {
            int dist_id = b.getInt("dist_id");
            String title = b.getString("title");
            binding.tvHeadtitle.setText(title);
            key = b.getInt("key");
            if(key==4) {
                getThanaList(api_key, dist_id);
                binding.etSearch.setHint("Search By Thana Name");
            }else{
                getOffDir(api_key,dist_id,key+1);
                binding.etSearch.setHint("Search By Name/Mobile/CUG Number");
            }
        }
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if(key==4) {
                    mThanaAdapter.getFilter().filter(s.toString());
                }else{
                    mOffAdapter.getFilter().filter(s.toString());
                }
            }
            @Override
            public void afterTextChanged(Editable s) {

            }
        });
        binding.etSearchName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if(key==4) {
                    mUserAdapter.getFilter().filter(s.toString());
                }
            }
            @Override
            public void afterTextChanged(Editable s) {

            }
        });
        return view;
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
            getUserList(api_key,Integer.parseInt(mThanaList.get(po).getThana_id().toString()));
            binding.etSearch.setVisibility(View.GONE);
            binding.etSearchName.setVisibility(View.VISIBLE);
        }

        @Override
        public void onDelete(int po) {

        }

        @Override
        public void onEdit(int po) {

        }
    };
    private CardActionListener cardActionListener2 = new CardActionListener() {
        @Override
        public void onAdd(int po) {

        }

        @Override
        public void onView(int po) {

        }

        @Override
        public void onClick(int po) {
            DirectoryDetailFragment frg2 = new DirectoryDetailFragment();
            Bundle arg1 = new Bundle();
            arg1.putString("us_id",mUserList.get(po).getUs_id());
//            arg1.putBoolean("opened_from_user_list", true);
//            arg1.putBoolean("restore_user_list", true);
            arg1.putString("name",mUserList.get(po).getName());
            arg1.putString("post",mUserList.get(po).getPost());
            arg1.putString("mob",mUserList.get(po).getMob());
            arg1.putString("dist",mUserList.get(po).getDist_id());
            arg1.putString("thana",mUserList.get(po).getThana_id());
            arg1.putString("tel_o",mUserList.get(po).getTel_o());
            arg1.putString("tel_r",mUserList.get(po).getTel_r());
            if(mUserList.get(po).getType().equals("PRO")) {
                loadFragment(frg2, arg1);
            }
        }

        @Override
        public void onDelete(int po) {

        }

        @Override
        public void onEdit(int po) {

        }
    };

    private CardActionListener cardActionListener3 = new CardActionListener() {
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
    private void loadFragment(Fragment fr,Bundle args) {
        fr.setArguments(args);
        FragmentTransaction transaction = requireActivity().getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.container, fr);
        transaction.commit();
        transaction.addToBackStack(null);
    }

    private void getThanaList(String api_key,int distId) {
        mProgressDialog.setMessage("डेटा लोड हो रहा है ...");
        mProgressDialog.show();
        Map<String,Object> loginObj = new ArrayMap<>();
        loginObj.put("api_key",api_key);
        loginObj.put("dist_id",distId);
        RequestBody body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"),(new JSONObject(loginObj)).toString());
        Call<JsonObject> call = mService.getMThana(body);
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, retrofit2.Response<JsonObject> response) {
                mProgressDialog.dismiss();
                if (response.isSuccessful()) {
                    int status= Integer.parseInt(response.body().get("status").toString());
                    String message= String.valueOf(response.body().get("message"));
                    JsonArray dist_arr= response.body().getAsJsonArray("data");
                    Gson gson = new Gson();
                    Type type = new TypeToken<List<mThana>>() {}.getType();
                    ArrayList<mThana> districts = gson.fromJson(dist_arr, type);
                    if(districts.size()>0) {
                        mThanaList = districts;
                        mThanaAdapter.updateResult(mThanaList);
                        binding.userList.setVisibility(View.GONE);
                        binding.thanaList.setVisibility(View.VISIBLE);
                    }else{
                        Toast.makeText(mContext, "No Data Received", Toast.LENGTH_LONG).show();
                    }
                }else{
                    Toast.makeText(mContext, "Unable to get any response", Toast.LENGTH_LONG).show();
                }
            }
            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                mProgressDialog.dismiss();
                Toast.makeText(mContext, "Unable to connect to server", Toast.LENGTH_LONG).show();
            }
        });
    }
    private void getUserList(String api_key,int thanId) {
        mProgressDialog.setMessage("डेटा लोड हो रहा है ...");
        mProgressDialog.show();
        Map<String,Object> loginObj = new ArrayMap<>();
        loginObj.put("api_key",api_key);
        loginObj.put("thana_id",thanId);
        RequestBody body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"),(new JSONObject(loginObj)).toString());
        Call<JsonObject> call = mService.getContacts(body);
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, retrofit2.Response<JsonObject> response) {
                mProgressDialog.dismiss();
                if (response.isSuccessful()) {
                    int status= Integer.parseInt(response.body().get("status").toString());
                    String message= String.valueOf(response.body().get("message"));
                    JsonArray dist_arr= response.body().getAsJsonArray("data");
                    Gson gson = new Gson();
                    Type type = new TypeToken<List<UserDirectory>>() {}.getType();
                    ArrayList<UserDirectory> districts = gson.fromJson(dist_arr, type);
                    if(districts.size()>0) {
                        mUserList = districts;
                        mUserAdapter.updateResult(mUserList);
                        binding.thanaList.setVisibility(View.GONE);
                        binding.userList.setVisibility(View.VISIBLE);
                        showingUserList = true;

                    }else{
                        Toast.makeText(mContext, "No Data Received", Toast.LENGTH_LONG).show();
                    }
                }else{
                    Toast.makeText(mContext, "Unable to get any response", Toast.LENGTH_LONG).show();
                }
            }
            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                mProgressDialog.dismiss();
                Toast.makeText(mContext, "Unable to connect to server", Toast.LENGTH_LONG).show();
            }
        });
    }
    private void getOffDir(String api_key,int dist_id,int dir_type) {
        mProgressDialog.setMessage("डेटा लोड हो रहा है ...");
        mProgressDialog.show();
        Map<String,Object> loginObj = new ArrayMap<>();
        loginObj.put("api_key",api_key);
        loginObj.put("dist_id",dist_id);
        loginObj.put("dir_type",dir_type);
        RequestBody body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"),(new JSONObject(loginObj)).toString());
        Call<JsonObject> call = mService.getOffDir(body);
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, retrofit2.Response<JsonObject> response) {
                mProgressDialog.dismiss();
                if (response.isSuccessful()) {
                    int status= Integer.parseInt(response.body().get("status").toString());
                    String message= String.valueOf(response.body().get("message"));
                    JsonArray dist_arr= response.body().getAsJsonArray("data");
                    Gson gson = new Gson();
                    Type type = new TypeToken<List<OffDirectory>>() {}.getType();
                    ArrayList<OffDirectory> districts = gson.fromJson(dist_arr, type);
                    if(districts.size()>0) {
                        mOffList = districts;
                        mOffAdapter.updateResult(mOffList);
                        binding.thanaList.setVisibility(View.GONE);
                        binding.userList.setVisibility(View.GONE);
                        binding.tvSubtitle.setVisibility(View.GONE);
                        binding.offList.setVisibility(View.VISIBLE);
                    }else{
                        Toast.makeText(mContext, "No Data Received", Toast.LENGTH_LONG).show();
                    }
                }else{
                    Toast.makeText(mContext, "Unable to get any response", Toast.LENGTH_LONG).show();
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