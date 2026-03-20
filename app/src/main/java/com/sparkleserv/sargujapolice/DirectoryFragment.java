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
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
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
import com.sparkleserv.sargujapolice.Adapter.CategoryListAdapter;
import com.sparkleserv.sargujapolice.Adapter.ComplainProgressAdapter;
import com.sparkleserv.sargujapolice.Adapter.ContactsAdapter;
import com.sparkleserv.sargujapolice.Adapter.DistAdapter;
import com.sparkleserv.sargujapolice.Adapter.IconsAdapter;
import com.sparkleserv.sargujapolice.Adapter.ThanaAdapter;
import com.sparkleserv.sargujapolice.Adapter.UserAdapter;
import com.sparkleserv.sargujapolice.Apis.APIService;
import com.sparkleserv.sargujapolice.Apis.Const;
import com.sparkleserv.sargujapolice.Listners.CardActionListener;
import com.sparkleserv.sargujapolice.Listners.CardListener;
import com.sparkleserv.sargujapolice.Models.ComplainProgress;
import com.sparkleserv.sargujapolice.Models.Contact;
import com.sparkleserv.sargujapolice.Models.SubTitle;
import com.sparkleserv.sargujapolice.Models.User;
import com.sparkleserv.sargujapolice.Models.UserDirectory;
import com.sparkleserv.sargujapolice.Models.mDistricts;
import com.sparkleserv.sargujapolice.Models.mThana;
import com.sparkleserv.sargujapolice.Utils.DiaryUtil;
import com.sparkleserv.sargujapolice.Utils.SharedPrefMgr;
import com.sparkleserv.sargujapolice.databinding.FragmentComplainDetailBinding;
import com.sparkleserv.sargujapolice.databinding.FragmentDirectoryBinding;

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

public class DirectoryFragment extends Fragment {
    private static final String TAG = "DirectoryFragment";
    private FragmentDirectoryBinding binding;
    private ProgressDialog mProgressDialog;
    private Retrofit mRetrofit;
    private APIService mService;
    private Context mContext;
    private String api_key,device_id;
    private User user;
    private LinearLayoutManager mLayMgr,mLayMgr1,mLayMgr2;
    private DistAdapter mDistAdapter;
    private List<mDistricts> mDistList=null;
    private ThanaAdapter mThanaAdapter;
    private UserAdapter mUserAdapter;
    private List<mThana> mThanaList=null;
    private List<UserDirectory> mUserList=null;
    private ArrayList<String> titleList;
    private ArrayList<Integer> iconList;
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
    private int selectedDirectory = -1;



    public DirectoryFragment() {
    }
    public static DirectoryFragment newInstance() {
        DirectoryFragment fragment = new DirectoryFragment();
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        requireActivity().getOnBackPressedDispatcher().addCallback(
                getViewLifecycleOwner(),
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        if (bottomSheetBehavior.getState() == BottomSheetBehavior.STATE_EXPANDED) {
                            // 👇 Hide the bottom sheet instead of going back
                            bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);
                            // Scroll to top only, don't exit
                            ScrollView scrollView = binding.getRoot().findViewById(R.id.scrollView);
                            if (scrollView != null) {
                                scrollView.smoothScrollTo(0, 0);
                            }
                        } else {
                            // 👇 Default back behavior
                            setEnabled(false);
                            requireActivity().onBackPressed();
                        }
                    }
                }
        );

        binding = DataBindingUtil.inflate(inflater,R.layout.fragment_directory, container, false);
        View view = binding.getRoot();
        ToolbarUtils.enableBackButton(this);

        bottomSheetBehavior = BottomSheetBehavior.from(binding.bottomDetails.btmSheet);
        mContext=getActivity().getApplicationContext();
        mRetrofit = new Retrofit.Builder().baseUrl(Const.BASE_URL).addConverterFactory(ScalarsConverterFactory.create()).addConverterFactory(GsonConverterFactory.create()).build();
        mService = mRetrofit.create(APIService.class);
        mProgressDialog = new ProgressDialog(getActivity());
        user = SharedPrefMgr.getInstance(getContext()).getUser();
        api_key = user.getApi_key();
        device_id= Settings.Secure.getString(getActivity().getContentResolver(), Settings.Secure.ANDROID_ID);
        enableTapjackingProtection(view);
        mLayMgr = new LinearLayoutManager(getActivity());
        binding.distList.setLayoutManager(mLayMgr);
        mDistAdapter = new DistAdapter(getActivity().getApplicationContext(), mDistList);
        mDistAdapter.setOnCardListener(cardActionListener);
        binding.distList.setAdapter(mDistAdapter);
        getDistrict(api_key);
        loadIcons();
        return view;
    }
    private void loadIcons() {
        mLayoutManager = new LinearLayoutManager(getActivity());
        binding.bottomDetails.rvSubTitle.setLayoutManager(mLayoutManager);
        mContactsAdapter = new ContactsAdapter(getActivity(), mContactList);
        bottomSheetBehavior.setHideable(true);//Important to add
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);
        bottomSheetBehavior.setPeekHeight(0);
        binding.bottomDetails.rvSubTitle.setAdapter(mDistAdapter);
        binding.bottomDetails.ivOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                System.out.println("closed");
                bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
                bottomSheetBehavior.setHideable(true);//Important to add
                bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);
                bottomSheetBehavior.setPeekHeight(0);
            }
        });
        titleList = new ArrayList();
        titleList.add("पुलिस विभाग");
        titleList.add("जिला प्रशासन\n(कलेक्टर)");
        titleList.add("जिला न्यायालय");
        titleList.add("अन्य महत्वपूर्ण\nनंबर ");
        iconList = new ArrayList();
        iconList.add(R.drawable.ic_1);
        iconList.add(R.drawable.ic_2);
        iconList.add(R.drawable.ic_3);
        iconList.add(R.drawable.ic_4);
        recyclerView = (RecyclerView) binding.rvIcons;
        layoutManager = new FlexboxLayoutManager(getActivity());
        layoutManager.setFlexDirection(FlexDirection.ROW);
        layoutManager.setJustifyContent(JustifyContent.CENTER);
        recyclerView.setLayoutManager(layoutManager);
        iconsAdapter = new IconsAdapter(iconList, titleList, getActivity().getApplicationContext());
        binding.btnDir.setOnClickListener(v->{
            openBottomSheet(4);
        });
        iconsAdapter.setOnCardListener(po -> {
            openBottomSheet(po);
        });
        recyclerView.setAdapter(iconsAdapter);
    }
    private void openBottomSheet(int po){
        if (bottomSheetBehavior.getState() != BottomSheetBehavior.STATE_EXPANDED) {
            bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            TextView tv_title = binding.bottomDetails.btmSheet.findViewById(R.id.tv_card_title);
            TextView tvKey = binding.bottomDetails.btmSheet.findViewById(R.id.tvKey);
            ImageView imageView = binding.bottomDetails.btmSheet.findViewById(R.id.imageView);
            tvKey.setText(po+"");
            System.out.println("5 options"+po);
            selectedDirectory=po;
            if (po==4) {
                tv_title.setText("यूजर डायरेक्टरी ");
                imageView.setBackgroundResource(iconList.get(0));
            }else{
                tv_title.setText(titleList.get(po));
                imageView.setBackgroundResource(iconList.get(po));
            }
        } else {
            System.out.println("collapese");
            bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
        }
    }

    public void reopenBottomSheet(int po) {
        openBottomSheet(po); // show the bottom sheet as before

        // ✅ Scroll to top
        View view = getView(); // or use binding.getRoot()
        if (view != null) {
            ScrollView scrollView = view.findViewById(R.id.scrollView);
            if (scrollView != null) {
                scrollView.post(() -> scrollView.smoothScrollTo(0, 0));
            }
        }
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
            TextView tv_title1 = binding.bottomDetails.btmSheet.findViewById(R.id.tvKey);
            System.out.println("onclick district id"+po);
            TextView tv_title = binding.bottomDetails.btmSheet.findViewById(R.id.tv_card_title);
            DirectoryListFragment frg2 = new DirectoryListFragment();
            Bundle arg1 = new Bundle();
            arg1.putString("title",tv_title.getText().toString());
            arg1.putInt("dist_id",mDistList.get(po).getDist_id());
            arg1.putInt("key",Integer.parseInt(tv_title1.getText().toString()));
            arg1.putInt("selected_directory",selectedDirectory);
            loadFragment(frg2, arg1);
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
    private void getDistrict(String api_key) {
        mProgressDialog.setMessage("डेटा लोड हो रहा है ...");
        mProgressDialog.show();
        Map<String,Object> loginObj = new ArrayMap<>();
        loginObj.put("api_key",api_key);
        RequestBody body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"),(new JSONObject(loginObj)).toString());
        Call<JsonObject> call = mService.getMDistricts(body);
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, retrofit2.Response<JsonObject> response) {
                mProgressDialog.dismiss();
                if (response.isSuccessful()) {
                    int status= Integer.parseInt(response.body().get("status").toString());
                    String message= String.valueOf(response.body().get("message"));
                    JsonArray dist_arr= response.body().getAsJsonArray("data");
                    Gson gson = new Gson();
                    Type type = new TypeToken<List<mDistricts>>() {}.getType();
                    ArrayList<mDistricts> districts = gson.fromJson(dist_arr, type);
                    mDistList = districts;
                    mDistAdapter.updateResult(mDistList);
                    binding.thanaList.setVisibility(View.GONE);
                    binding.userList.setVisibility(View.GONE);
                    binding.distList.setVisibility(View.VISIBLE);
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