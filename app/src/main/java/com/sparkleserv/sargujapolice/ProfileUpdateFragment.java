package com.sparkleserv.sargujapolice;

import android.Manifest;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.ArrayMap;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.tabs.TabLayout;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.sparkleserv.sargujapolice.Adapter.ComplainAdapter;
import com.sparkleserv.sargujapolice.Adapter.NewsAdapter;
import com.sparkleserv.sargujapolice.Adapter.PostAdapter;
import com.sparkleserv.sargujapolice.Adapter.TrainingAdapter;
import com.sparkleserv.sargujapolice.Apis.APIService;
import com.sparkleserv.sargujapolice.Apis.Const;
import com.sparkleserv.sargujapolice.Listners.CardActionListener;
import com.sparkleserv.sargujapolice.Models.Complain;
import com.sparkleserv.sargujapolice.Models.Postings;
import com.sparkleserv.sargujapolice.Models.Response;
import com.sparkleserv.sargujapolice.Models.ResponseLogin;
import com.sparkleserv.sargujapolice.Models.User;
import com.sparkleserv.sargujapolice.Models.UserOtherDetails;
import com.sparkleserv.sargujapolice.Models.UserTrainings;
import com.sparkleserv.sargujapolice.Models.mDistricts;
import com.sparkleserv.sargujapolice.Models.mPosts;
import com.sparkleserv.sargujapolice.Models.mThana;
import com.sparkleserv.sargujapolice.Utils.DBClient;
import com.sparkleserv.sargujapolice.Utils.DBInstance;
import com.sparkleserv.sargujapolice.Utils.SharedPrefMgr;
import com.sparkleserv.sargujapolice.databinding.FragmentProfileUpdateBinding;
import com.squareup.picasso.Picasso;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.scalars.ScalarsConverterFactory;

public class ProfileUpdateFragment extends Fragment implements View.OnClickListener {
    private static final String TAG = "ProfileUpdateFragment";
    private FragmentProfileUpdateBinding binding;
    private static final int PERMISSION_REQUEST_CODE = 200;
    private ImageView imageview;
    private Bitmap bitmap;
    private File destination = null;
    private InputStream inputStreamImg;
    private String imgPath = null;
    private final int PICK_IMAGE_CAMERA = 1, PICK_IMAGE_GALLERY = 2;
    private LinearLayoutManager mLayMgr,mLayMgr1;
    private PostAdapter mPostingAdapter;
    private TrainingAdapter mTrainingAdapter;
    private List<Complain> mComplainList =new ArrayList<>();
    private List<Postings> mPostingList =new ArrayList<>();
    private List<UserTrainings> mTrainingList =new ArrayList<>();
    private ProgressDialog mProgressDialog;
    private Retrofit mRetrofit;
    private APIService mService;
    private Context mContext;
    private ArrayAdapter<String> mDistAdapter,mThanaAdapter,mPostAdapter,mTrainAdapter;
    private List<mDistricts> mDistrictsOriList;
    private List<mThana> mThanaOriList;
    private List<mPosts> mPostsOriList;
    ArrayList<String> mDistrictList;
    ArrayList<String> mThanaList;
    ArrayList<String> mPostsList;
    private int areaId,areaIdC,thanaID,thanaIDC,postId;
    private String areaName,thanaName,thanaNameC,postName,dob,doj,dor;
    private String api_key,mobile;
    ArrayList<String> prefWork,trainings,trDuration,trMonth,trYear = new ArrayList<>() ;
    private User user;
    DBInstance mDB;
    Calendar myCalendar= Calendar.getInstance();
    MultipartBody.Part userPic;
    public ProfileUpdateFragment(){}
    public static ProfileUpdateFragment newInstance(){
        ProfileUpdateFragment fragment = new ProfileUpdateFragment();
        return fragment;
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(inflater,R.layout.fragment_profile_update, container, false);
        View view = binding.getRoot();
        //ToolbarUtils.enableBackButton(this);
        ToolbarUtils.disableBackButton(this);
        mContext=getActivity().getApplicationContext();
        Gson gson = new GsonBuilder().setLenient().create();
        mRetrofit = new Retrofit.Builder().baseUrl(Const.BASE_URL).addConverterFactory(ScalarsConverterFactory.create()).addConverterFactory(GsonConverterFactory.create(gson)).build();
        mService = mRetrofit.create(APIService.class);
        mProgressDialog = new ProgressDialog(getActivity());
        user = SharedPrefMgr.getInstance(getContext()).getUser();
        api_key = user.getApi_key();
        mobile = user.getUs_mobile();
        binding.etName.setText((user.getUs_fname()!=null?user.getUs_fname():""));
        binding.etMobile.setText((mobile!=null?mobile:""));
        binding.etMail.setText((user.getUs_email()!=null?user.getUs_email():""));
        binding.etBatch.setText((user.getUs_batch().trim()!=null?user.getUs_batch().trim():""));
        binding.etDateBirth.setText((user.getUs_dob().trim()!=null?user.getUs_dob().trim():""));
        binding.etAddC.setText((user.getUs_address_c().trim()!=null?user.getUs_address_c().trim():""));
        binding.etAddP.setText((user.getUs_address_p().trim()!=null?user.getUs_address_p().trim():""));
        binding.etCadre.setText(user.getUs_cadre()!=null?user.getUs_cadre().trim():"");
        List<String> genOptions,casteOptions;
        genOptions = Arrays.asList((getResources().getStringArray(R.array.gender_array)));
        casteOptions = Arrays.asList((getResources().getStringArray(R.array.caste_array)));
        int gIndex = genOptions.indexOf(user.getUs_gender());
        int cIndex = casteOptions.indexOf(user.getUs_caste());
        binding.spGender.setSelection(gIndex);
        binding.spCaste.setSelection(cIndex);
        disableEditText(binding.etMobile);
        getActivity().setTitle("Update Profile");
        imageview = binding.IVPreviewImage;
        String imageUri = Const.IMG_URL + "/user/" + user.getUs_id()+".jpg";
        Picasso.with(getActivity()).load(imageUri).fit().centerCrop().placeholder(R.drawable.avatar).error(R.drawable.avatar).into(imageview);
        mDB= DBClient.getInstance(mContext).getAppDatabase();
        mLayMgr = new LinearLayoutManager(getActivity());
        mLayMgr1 = new LinearLayoutManager(getActivity());
        binding.rvList.setLayoutManager(mLayMgr);
        binding.trList.setLayoutManager(mLayMgr1);
        mPostingAdapter = new PostAdapter(getActivity().getApplicationContext(), mPostingList);
        mTrainingAdapter = new TrainingAdapter(getActivity().getApplicationContext(), mTrainingList);
        mPostingAdapter.setOnCardListener(cardActionListener1);
        mTrainingAdapter.setOnCardListener(cardActionListener2);
        binding.rvList.setAdapter(mPostingAdapter);
        binding.trList.setAdapter(mTrainingAdapter);
        EnableRuntimePermission();
        fillSpinners();
        initListners();
        return view;
    }
    public void EnableRuntimePermission() {
        if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.CAMERA}, PERMISSION_REQUEST_CODE);}else{}
    }
    private void setDateText(){
        String myFormat="dd/MM/yyyy";
        SimpleDateFormat dateFormat=new SimpleDateFormat(myFormat, Locale.US);
        binding.etDateBirth.setText(dateFormat.format(myCalendar.getTime()));
        SimpleDateFormat dateFormat1=new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        dob=dateFormat1.format(myCalendar.getTime());
    }
    private void setDateText1(){
        String myFormat="dd/MM/yyyy";
        SimpleDateFormat dateFormat=new SimpleDateFormat(myFormat, Locale.US);
        binding.etDateBharti.setText(dateFormat.format(myCalendar.getTime()));
        SimpleDateFormat dateFormat1=new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        doj=dateFormat1.format(myCalendar.getTime());
    }
    private void setDateText2(){
        String myFormat="dd/MM/yyyy";
        SimpleDateFormat dateFormat=new SimpleDateFormat(myFormat, Locale.US);
        binding.etDateLeave.setText(dateFormat.format(myCalendar.getTime()));
        SimpleDateFormat dateFormat1=new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        dor=dateFormat1.format(myCalendar.getTime());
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
        public void onAdd(int po) {}
        @Override
        public void onView(int po) {}
        @Override
        public void onClick(int po) {}
        @Override
        public void onDelete(int po) {
            delPostings(po,api_key,mPostingList.get(po).getId(),"P");
        }
        @Override
        public void onEdit(int po) {}
    };

    private CardActionListener cardActionListener2 = new CardActionListener() {
        @Override
        public void onAdd(int po) {}
        @Override
        public void onView(int po) {}
        @Override
        public void onClick(int po) {}

        @Override
        public void onDelete(int po) {
            delPostings(po,api_key,mTrainingList.get(po).getId(),"T");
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
    private void showTabs(int position){
        binding.tabBar.getTabAt(position).select();
        if(position==0) {
            binding.llGenInfo.setVisibility(View.VISIBLE);
            binding.llMemInfo.setVisibility(View.GONE);
            binding.llMigInfo.setVisibility(View.GONE);
        }else if(position==1) {
            binding.llMemInfo.setVisibility(View.VISIBLE);
            binding.llGenInfo.setVisibility(View.GONE);
            binding.llMigInfo.setVisibility(View.GONE);
            getUserData(api_key,user.getUs_id());
        }else if(position==2) {
            binding.llMemInfo.setVisibility(View.GONE);
            binding.llGenInfo.setVisibility(View.GONE);
            binding.llMigInfo.setVisibility(View.VISIBLE);
            getTrainings(api_key,user.getUs_id());
        }
    }
    @Override
    public void onClick(View v) {
        switch (v.getId()){
            case R.id.btnTrainingAdd:
                UserTrainings userTrainings=new UserTrainings();
                userTrainings.setUs_id(user.getUs_id());
                userTrainings.setTr_name(binding.spTraining.getSelectedItem().toString());
                userTrainings.setTr_duration(binding.trainMonth.getText().toString());
                userTrainings.setOrg_name(binding.trainPlace.getText().toString());
                userTrainings.setTr_year(binding.trainYear.getText().toString());
                userTrainings.setOth_name(binding.trainOther.getText().toString());
                saveUserTrainings(userTrainings);
                break;
            case R.id.etDateBirth:
                myCalendar= Calendar.getInstance();
                DatePickerDialog.OnDateSetListener date =new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int day) {
                        myCalendar.set(Calendar.YEAR, year);
                        myCalendar.set(Calendar.MONTH,month);
                        myCalendar.set(Calendar.DAY_OF_MONTH,day);
                        setDateText();
                    }
                };
                DatePickerDialog dp1 = new DatePickerDialog(getActivity(),date,myCalendar.get(Calendar.YEAR),myCalendar.get(Calendar.MONTH),myCalendar.get(Calendar.DAY_OF_MONTH));
                dp1.getDatePicker().setMaxDate(myCalendar.getTimeInMillis());
                dp1.show();
                setDateText();
                break;
            case R.id.etDateBharti:
                myCalendar= Calendar.getInstance();
                DatePickerDialog.OnDateSetListener date1 =new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int day) {
                        myCalendar.set(Calendar.YEAR, year);
                        myCalendar.set(Calendar.MONTH,month);
                        myCalendar.set(Calendar.DAY_OF_MONTH,day);
                        setDateText1();
                    }
                };
                DatePickerDialog dp2 = new DatePickerDialog(getActivity(),date1,myCalendar.get(Calendar.YEAR),myCalendar.get(Calendar.MONTH),myCalendar.get(Calendar.DAY_OF_MONTH));
                dp2.getDatePicker().setMaxDate(myCalendar.getTimeInMillis());
                dp2.show();
                setDateText1();
                break;
            case R.id.etDateLeave:
                myCalendar= Calendar.getInstance();
                DatePickerDialog.OnDateSetListener date2 =new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int day) {
                        myCalendar.set(Calendar.YEAR, year);
                        myCalendar.set(Calendar.MONTH,month);
                        myCalendar.set(Calendar.DAY_OF_MONTH,day);
                        setDateText2();
                    }
                };
                DatePickerDialog dp3 =new DatePickerDialog(getActivity(),date2,myCalendar.get(Calendar.YEAR),myCalendar.get(Calendar.MONTH),myCalendar.get(Calendar.DAY_OF_MONTH));
                dp3.getDatePicker().setMaxDate(myCalendar.getTimeInMillis());
                dp3.show();
                setDateText2();
                break;
            case R.id.BSelectImage:
                selectImage();
                break;
            case R.id.btnSpe:
                saveOtherInfo();
                break;
            case R.id.chPref7:
                if (binding.chPref7.isChecked()){
                    binding.llPOther.setVisibility(View.VISIBLE);
                }
                else{
                    binding.llPOther.setVisibility(View.GONE);
                }
                break;
            case R.id.edCheck12:
                if(!binding.edCheck10.isChecked()){
                    showMessageOKCancel("Check on 10th first",null);
                    binding.edCheck12.setChecked(false);
                }
                break;
            case R.id.edCheckGrad:
                if(!binding.edCheck10.isChecked() || !binding.edCheck12.isChecked()){
                    showMessageOKCancel("Check on 10th and 12th first",null);
                    binding.edCheckGrad.setChecked(false);
                }else {
                    if (binding.edCheckGrad.isChecked()) {
                        binding.llGrad.setVisibility(View.VISIBLE);
                    } else {
                        binding.llGrad.setVisibility(View.GONE);
                    }
                }
                break;
            case R.id.rdCyPY:
                binding.llCyberPrhari.setVisibility(View.VISIBLE);
                break;
            case R.id.rdCyPN:
                binding.llCyberPrhari.setVisibility(View.GONE);
                break;
            case R.id.chkCurr:
                if(binding.chkCurr.isChecked()) {
                    binding.etDateLeave.setVisibility(View.GONE);
                }else{
                    binding.etDateLeave.setVisibility(View.VISIBLE);
                }
                break;
            case R.id.btnPostInfo:
                showTabs(2);
                break;
            case R.id.btnGenInfo:
                User userObj=new User();
                userObj.setUs_mobile(mobile);
                userObj.setUs_fname(binding.etName.getText().toString().trim());
                userObj.setUs_dob(binding.etDateBirth.getText().toString().trim());
                userObj.setUs_email(binding.etMail.getText().toString().trim());
                userObj.setUs_cadre(binding.etCadre.getText().toString().trim());
                userObj.setUs_gender(binding.spGender.getSelectedItem().toString().trim());
                userObj.setUs_caste("NA");
                userObj.setUs_address_c(binding.etAddC.getText().toString().trim());
                userObj.setUs_address_p(binding.etAddP.getText().toString().trim());
                userObj.setApi_key(api_key);
                if(userObj!=null)
                    updatePDetails(userObj);
                showTabs(1);
                break;
            case R.id.btnPostingAdd:
                String jDate = binding.etDateBharti.getText().toString();
                String rDate = binding.etDateLeave.getText().toString();
                //16,19
                int distThanaBatch[]={2,3,4,22};
                int distThana[]={5,6,7,20};
                int rangeC[]={11,13,14,15};
                int distC[]={8,9,10,12,17,18,21};
                DateFormat format = new SimpleDateFormat("dd/MM/yyyy");
                if(binding.spPost.getSelectedItemPosition()==0){
                    showMessageOKCancel("Please Select Post",null);
                }
                if(Arrays.asList(distC).contains(postId) && binding.spArea.getSelectedItemPosition()==0){
                    showMessageOKCancel("Please Select District",null);
                }else if(Arrays.asList(distThana).contains(postId) && binding.spThana.getSelectedItemPosition()==0){
                    showMessageOKCancel("Please Select Thana",null);
                }else if(Arrays.asList(distC).contains(rangeC) && binding.spRange.getSelectedItemPosition()==0){
                    showMessageOKCancel("Please Select Range",null);
                }else if(Arrays.asList(distThanaBatch).contains(rangeC) && binding.spThana.getSelectedItemPosition()==0 && binding.etBatch.getText().toString().trim().isEmpty()){
                    showMessageOKCancel("Please Select Thana & Batch ID",null);
                }
                else {
                    //                        if(!binding.chkCurr.isChecked() && format.parse(jDate).after(format.parse(rDate))) {
//                            showMessageOKCancel("Relieving Date should be greater than Joining Date", null);
//                        }else{
                    Postings postings = new Postings();
                    postings.setUs_id(user.getUs_id());
                    postings.setDist_id(areaId + "");
                    postings.setDist_name(areaName + "");
                    postings.setPost_id(postId + "");
                    postings.setPost_name(postName);
                    postings.setBatch_no(binding.etBatch.getText() + "");
                    postings.setThana_id(thanaID + "");
                    postings.setThana_name(thanaName);
                    postings.setRange_name(binding.spRange.getSelectedItem().toString());
                    postings.setJoining_date(jDate);
                    postings.setJoining_date((binding.chkCurr.isChecked() ? rDate : ""));
                    postings.setIs_current((binding.chkCurr.isChecked() ? "1" : "0"));
                    savePostings(postings);
                    // }
                }
                break;
        }
    }
    private void saveOtherInfo(){
        UserOtherDetails userOtherDetails=new UserOtherDetails();
        userOtherDetails.setUs_id(user.getUs_id());
        if(binding.edCheck10.isChecked()){
            userOtherDetails.setTen("1");
        }else{
            userOtherDetails.setTen("0");
        }
        if(binding.edCheck12.isChecked()){
            userOtherDetails.setTwe("1");
        }else{
            userOtherDetails.setTwe("0");
        }
        if(binding.edCheckGrad.isChecked()){
            userOtherDetails.setGrad("1");
            int selectedId =-1;
            selectedId= binding.rdGSub.getCheckedRadioButtonId();
            if(selectedId!=-1) {
                RadioButton selectedRB = (RadioButton) getActivity().findViewById(selectedId);
                userOtherDetails.setGrad_sub(selectedRB.getText() + "");
            }else{
                userOtherDetails.setGrad_sub("");
            }
        }else{
            userOtherDetails.setGrad("0");
            userOtherDetails.setGrad_sub("");
        }
        if(binding.edCheckPGrad.isChecked()){
            userOtherDetails.setPgrad("1");
        }else{
            userOtherDetails.setPgrad("0");
        }
        if(binding.edCheckPhd.isChecked()){
            userOtherDetails.setPhd("1");
        }else{
            userOtherDetails.setPhd("0");
        }
        prefWork = new ArrayList<>();
        if(binding.chPref1.isChecked()){
            prefWork.add(binding.chPref1.getText().toString());
        }else{
            prefWork.remove(binding.chPref1.getText().toString());
        }
        if(binding.chPref2.isChecked()){
            prefWork.add(binding.chPref2.getText().toString());
        }else{
            prefWork.remove(binding.chPref2.getText().toString());
        }
        if(binding.chPref3.isChecked()){
            prefWork.add(binding.chPref3.getText().toString());
        }else{
            prefWork.remove(binding.chPref3.getText().toString());
        }
        if(binding.chPref4.isChecked()){
            prefWork.add(binding.chPref4.getText().toString());
        }else{
            prefWork.remove(binding.chPref4.getText().toString());
        }
        if(binding.chPref5.isChecked()){
            prefWork.add(binding.chPref5.getText().toString());
        }else{
            prefWork.remove(binding.chPref5.getText().toString());
        }
        if(binding.chPref6.isChecked()){
            prefWork.add(binding.chPref6.getText().toString());
        }else{
            prefWork.remove(binding.chPref6.getText().toString());
        }
        if(binding.chPref7.isChecked()){
            prefWork.add(binding.chPref7.getText().toString());
        }else{
            prefWork.remove(binding.chPref7.getText().toString());
        }

        StringBuilder str = new StringBuilder("");
        for (String eachstring : prefWork) {
            str.append(eachstring).append(",");
        }
        String commaseparatedlist = str.toString();
        if (commaseparatedlist.length() > 0)
            commaseparatedlist = commaseparatedlist.substring(0, commaseparatedlist.length() - 1);
        userOtherDetails.setWork_area(commaseparatedlist);

        if(binding.rdCyPY.isChecked()){
            userOtherDetails.setIf_cyber_prahari("1");
            userOtherDetails.setPr_thana_id(thanaIDC+"");
            userOtherDetails.setPr_dist_id(areaIdC+"");
            userOtherDetails.setBeat_name(binding.etBeat.getText()+"");
            userOtherDetails.setUpbeat_name(binding.etUpBeat.getText()+"");
            userOtherDetails.setGroup_count(binding.etGroupCount.getText()+"");
            userOtherDetails.setPeople_count(binding.etPeopleCount.getText()+"");
        }else{
            userOtherDetails.setIf_cyber_prahari("0");
            userOtherDetails.setPr_thana_id("");
            userOtherDetails.setPr_dist_id("");
            userOtherDetails.setBeat_name("");
            userOtherDetails.setUpbeat_name("");
            userOtherDetails.setGroup_count("");
            userOtherDetails.setPeople_count("");
        }
        userOtherDetails.setExtra_remark(binding.etOthRem.getText()+"");
        userOtherDetails.setAwards(binding.etAwards.getText()+"");
        saveUserOther(userOtherDetails);
        /*trainings = new ArrayList<>();
        trDuration = new ArrayList<>();
        trMonth = new ArrayList<>();
        trYear = new ArrayList<>();
        String other_name="";
        UserTrainings userTrainings = new UserTrainings();
        if(trainings.size()>0 && trDuration.size()>0 && trMonth.size()>0 && trYear.size()>0) {
            for (int i = 0; i < trainings.size(); i++) {
                userTrainings.setUs_id(user.getUs_id());
                userTrainings.setTr_name(trainings.get(i));
                userTrainings.setTr_duration(trDuration.get(i));
                userTrainings.setTr_month(trMonth.get(i));
                userTrainings.setTr_year(trYear.get(i));
                userTrainings.setOth_name(other_name);
                saveUserTrainings(userTrainings);
            }
        }*/
    }
    private void selectImage() {
        try {
            PackageManager pm = getActivity().getPackageManager();
            int hasPerm = pm.checkPermission(Manifest.permission.CAMERA, getActivity().getPackageName());
            if (hasPerm == PackageManager.PERMISSION_GRANTED) {
                final CharSequence[] options = {"Take Photo", "Choose From Gallery","Cancel"};
                AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
                builder.setTitle("Select Option");
                builder.setItems(options, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int item) {
                        if (options[item].equals("Take Photo")) {
                            dialog.dismiss();
                            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                            startActivityForResult(intent, PICK_IMAGE_CAMERA);
                        } else if (options[item].equals("Choose From Gallery")) {
                            dialog.dismiss();
                            Intent pickPhoto = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                            startActivityForResult(pickPhoto, PICK_IMAGE_GALLERY);
                        } else if (options[item].equals("Cancel")) {
                            dialog.dismiss();
                        }
                    }
                });
                builder.show();
            } else
                Toast.makeText(getContext(), "Camera Permission Error", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(getContext(), "Android Permission Error", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }
    public void onRequestPermissionsResult(int RC, String per[], int[] PResult) {
        switch (RC) {
            case PERMISSION_REQUEST_CODE:
                if (PResult.length > 0 && PResult[0] == PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(getActivity(), "Permission Granted", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getActivity(), "Permission Denied", Toast.LENGTH_SHORT).show();
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.CAMERA)
                                != PackageManager.PERMISSION_GRANTED) {
                            showMessageOKCancel("You need to allow access permissions",
                                    new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                                EnableRuntimePermission();
                                            }
                                        }
                                    });
                        }
                    }
                }
                break;
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        inputStreamImg = null;
        if (requestCode == PICK_IMAGE_CAMERA) {
            try {
                Uri selectedImage = data.getData();
                bitmap = (Bitmap) data.getExtras().get("data");
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 50, bytes);
                String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
                destination = new File(Environment.getExternalStorageDirectory() + "/" +
                        getString(R.string.app_name), "IMG_" + timeStamp + ".jpg");
                FileOutputStream fo;
                try {
                    destination.createNewFile();
                    fo = new FileOutputStream(destination);
                    fo.write(bytes.toByteArray());
                    fo.close();
                } catch (FileNotFoundException e) {
                    e.printStackTrace();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                byte[] byteArray = bytes.toByteArray();
                RequestBody reqBody = RequestBody.create(MediaType.parse("multipart/from-data"), byteArray);
                userPic = MultipartBody.Part.createFormData("avatar", user.getUs_id()+".jpg", reqBody);
                fileUpload(api_key,user.getUs_id(),userPic);
                imgPath = destination.getAbsolutePath();
                imageview.setImageBitmap(bitmap);

            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (requestCode == PICK_IMAGE_GALLERY) {
            Uri selectedImage = data.getData();
            try {
                bitmap = MediaStore.Images.Media.getBitmap(getActivity().getContentResolver(), selectedImage);
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 50, bytes);
                imgPath = getRealPathFromURI(selectedImage);
                destination = new File(imgPath.toString());
                byte[] byteArray = bytes.toByteArray();
                RequestBody reqBody = RequestBody.create(MediaType.parse("multipart/from-data"), byteArray);
                userPic = MultipartBody.Part.createFormData("avatar", user.getUs_id()+".jpg", reqBody);
                fileUpload(api_key,user.getUs_id(),userPic);
                imageview.setImageBitmap(bitmap);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    private void fileUpload(String apikey,String usid,MultipartBody.Part pic) {
        mProgressDialog.setMessage("जानकारी सुरक्षित होने तक प्रतीक्षा करें...");
        mProgressDialog.show();
        RequestBody apiKey = RequestBody.create(MultipartBody.FORM, apikey);
        RequestBody useId = RequestBody.create(MultipartBody.FORM, usid);
        Call<JsonObject> call = mService.uploadFile(apiKey,useId,pic);
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, retrofit2.Response<JsonObject> response) {
                mProgressDialog.dismiss();
                Toast.makeText(getActivity(),response.body().get("message").toString(),Toast.LENGTH_LONG).show();
            }
            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                mProgressDialog.dismiss();
            }
        });
    }

    public String getRealPathFromURI(Uri contentUri) {
        String[] proj = {MediaStore.Audio.Media.DATA};
        Cursor cursor = getActivity().managedQuery(contentUri, proj, null, null, null);
        int column_index = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA);
        cursor.moveToFirst();
        return cursor.getString(column_index);
    }
    private void disableEditText(EditText editText) {
        editText.setFocusable(false);
        editText.setEnabled(false);
        editText.setCursorVisible(false);
        editText.setKeyListener(null);
        editText.setBackgroundColor(Color.TRANSPARENT);
    }
    private void saveUserOther(UserOtherDetails userOtherDetails) {
        mProgressDialog.setMessage("जानकारी सुरक्षित किया जा रहा है...");
        mProgressDialog.show();
        Map<String,Object> loginObj = new ArrayMap<>();
        loginObj.put("api_key",api_key);
        loginObj.put("us_id",userOtherDetails.getUs_id());
        loginObj.put("work_area",userOtherDetails.getWork_area());
        loginObj.put("if_cyber_prahari",userOtherDetails.getIf_cyber_prahari());
        loginObj.put("beat_name",userOtherDetails.getBeat_name());
        loginObj.put("upbeat_name",userOtherDetails.getUpbeat_name());
        loginObj.put("group_count",userOtherDetails.getGroup_count());
        loginObj.put("people_count",userOtherDetails.getPeople_count());
        loginObj.put("pr_dist_id",userOtherDetails.getPr_dist_id());
        loginObj.put("pr_thana_id",userOtherDetails.getPr_thana_id());
        loginObj.put("ten",userOtherDetails.getTen());
        loginObj.put("twe",userOtherDetails.getTwe());
        loginObj.put("grad",userOtherDetails.getGrad());
        loginObj.put("pgrad",userOtherDetails.getPgrad());
        loginObj.put("phd",userOtherDetails.getPhd());
        loginObj.put("grad_sub",userOtherDetails.getGrad_sub());
        loginObj.put("extra_remarks",userOtherDetails.getExtra_remark());
        loginObj.put("awards",userOtherDetails.getAwards());
        RequestBody body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"),(new JSONObject(loginObj)).toString());
        Call<JsonObject> call = mService.userOther(body);
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, retrofit2.Response<JsonObject> response) {
                mProgressDialog.dismiss();
                if (response.isSuccessful()) {
                    int status= Integer.parseInt(response.body().get("status").toString());
                    String message= String.valueOf(response.body().get("message"));
                    Toast.makeText(mContext,message, Toast.LENGTH_LONG).show();
                    Bundle bundle=new Bundle();
                    ProfileDetailFragment fragment=new ProfileDetailFragment();
                    bundle.putString("KEY","O");
                    loadFragment(fragment,bundle);
                } else {
                    Toast.makeText(mContext, "Unable to get response ", Toast.LENGTH_LONG).show();
                }

            }
            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                mProgressDialog.dismiss();
                Toast.makeText(mContext, "Unable to get response ", Toast.LENGTH_LONG).show();
            }
        });
    }
    private void saveUserTrainings(UserTrainings userTrainings) {
        mProgressDialog.setMessage("जानकारी सुरक्षित किया जा रहा है...");
        mProgressDialog.show();
        Map<String,Object> loginObj = new ArrayMap<>();
        loginObj.put("api_key",api_key);
        loginObj.put("us_id",user.getUs_id());
        loginObj.put("tr_name",userTrainings.getTr_name());
        loginObj.put("tr_duration",userTrainings.getTr_duration());
        loginObj.put("tr_org",userTrainings.getOrg_name());
        loginObj.put("tr_year",userTrainings.getTr_year());
        loginObj.put("oth_name",userTrainings.getOth_name());
        loginObj.put("tr_month",userTrainings.getTr_month());
        RequestBody body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"),(new JSONObject(loginObj)).toString());
        Call<JsonObject> call = mService.userTraining(body);
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, retrofit2.Response<JsonObject> response) {
                mProgressDialog.dismiss();
                if (response.isSuccessful()) {
                    int status= Integer.parseInt(response.body().get("status").toString());
                    String message= String.valueOf(response.body().get("message"));
                    Toast.makeText(mContext,message, Toast.LENGTH_LONG).show();
                    getTrainings(api_key, user.getUs_id());
                    binding.spTraining.setSelection(0);
                    binding.trainYear.setText("");
                    binding.trainMonth.setText("");
                    binding.trainPlace.setText("");
                    binding.trainOther.setText("");
                } else {
                    Toast.makeText(mContext, response.body().get("message").toString(), Toast.LENGTH_LONG).show();
                }
            }
            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                mProgressDialog.dismiss();
                Toast.makeText(mContext, t.getMessage(), Toast.LENGTH_LONG).show();
                Log.d(TAG, "onFailure: "+t);
            }
        });
    }
    private void updatePDetails(User user) {
        mProgressDialog.setMessage("जानकारी सुरक्षित किया जा रहा है...");
        mProgressDialog.show();
        Map<String,Object> loginObj = new ArrayMap<>();
        loginObj.put("mobile",user.getUs_mobile());
        loginObj.put("us_fname",user.getUs_fname());
        loginObj.put("us_email",user.getUs_email());
        loginObj.put("us_cadre",user.getUs_cadre());
        loginObj.put("us_dob",user.getUs_dob());
        loginObj.put("us_gender",user.getUs_gender());
        loginObj.put("us_caste",user.getUs_caste());
        loginObj.put("us_address_c",user.getUs_address_c());
        loginObj.put("us_address_p",user.getUs_address_p());
        loginObj.put("api_key",user.getApi_key());
        RequestBody body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"),(new JSONObject(loginObj)).toString());
        Call<ResponseLogin> call = mService.updateUser(body);
        call.enqueue(new Callback<ResponseLogin>() {
            @Override
            public void onResponse(Call<ResponseLogin> call, retrofit2.Response<ResponseLogin> response) {
                mProgressDialog.dismiss();
                if (response.isSuccessful()) {
                    User user1 = response.body().getDataAsUser();  // handles both array & object
                    if (user1 != null) {
                        SharedPrefMgr.getInstance(getActivity()).setUser(user1);
                    }
                    Toast.makeText(mContext, response.body().getMessage(), Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(mContext, "Unable to get response", Toast.LENGTH_LONG).show();
                }

            }
            @Override
            public void onFailure(Call<ResponseLogin> call, Throwable t) {
                mProgressDialog.dismiss();
                Toast.makeText(mContext, "Unable to get response ", Toast.LENGTH_LONG).show();
            }
        });
    }
    private void savePostings(Postings postings) {
        mProgressDialog.setMessage("जानकारी सुरक्षित किया जा रहा है...");
        mProgressDialog.show();
        Map<String,Object> loginObj = new ArrayMap<>();
        loginObj.put("api_key",api_key);
        loginObj.put("us_id",postings.getUs_id());
        loginObj.put("dist_id",postings.getDist_id());
        loginObj.put("dist_name",postings.getDist_name());
        loginObj.put("thana_id",postings.getThana_id());
        loginObj.put("thana_name",postings.getThana_name());
        loginObj.put("post_id",postings.getPost_id());
        loginObj.put("post_name",postings.getPost_name());
        loginObj.put("batch_no",postings.getBatch_no());
        loginObj.put("joining_date",doj);
        loginObj.put("relieving_date",dor);
        loginObj.put("post_remark",postings.getPost_remark());
        loginObj.put("range_name",postings.getRange_name());
        loginObj.put("is_current",postings.getIs_current());
        RequestBody body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"),(new JSONObject(loginObj)).toString());
        Call<JsonObject> call = mService.postingUpdate(body);
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, retrofit2.Response<JsonObject> response) {
                mProgressDialog.dismiss();
                if (response.isSuccessful()) {
                    String message= String.valueOf(response.body().get("message"));
                    Toast.makeText(mContext,message, Toast.LENGTH_LONG).show();
                    getUserData(api_key,user.getUs_id());
                    binding.spPost.setSelection(0);
                    binding.spArea.setSelection(0);
                    binding.spThana.setSelection(0);
                    binding.etDateBharti.setText("");
                    binding.etDateLeave.setText("");
                    binding.chkCurr.setChecked(false);
                } else {
                    Toast.makeText(mContext, response.body().get("message").toString(), Toast.LENGTH_LONG).show();
                }

            }
            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                mProgressDialog.dismiss();
                Toast.makeText(mContext, t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
    private void fillSpinners(){
        getPosts(api_key);
        getDistrict(api_key);
    }
    private void initListners(){
        binding.tabBar.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                showTabs(tab.getPosition());
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }
            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });
        binding.etDateBirth.setOnClickListener(this);
        binding.etDateLeave.setOnClickListener(this);
        binding.btnPostInfo.setOnClickListener(this);
        binding.etDateBharti.setOnClickListener(this);
        binding.BSelectImage.setOnClickListener(this);
        binding.btnGenInfo.setOnClickListener(this);
        binding.edCheck12.setOnClickListener(this);
        binding.edCheckGrad.setOnClickListener(this);
        binding.edCheckPGrad.setOnClickListener(this);
        binding.edCheckPhd.setOnClickListener(this);
        binding.rdCyPY.setOnClickListener(this);
        binding.rdCyPN.setOnClickListener(this);
        binding.btnPostingAdd.setOnClickListener(this);
        binding.btnSpe.setOnClickListener(this);
        binding.chkCurr.setOnClickListener(this);
        binding.chPref7.setOnClickListener(this);
        binding.btnTrainingAdd.setOnClickListener(this);
        binding.spArea.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position>0) {
                    areaId = mDistrictsOriList.get(position - 1).getDist_id();
                    areaName = mDistrictsOriList.get(position-1).getDist_name_hi();
                    if ( areaId>0) {
                        getThanaList(api_key,areaId);
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        binding.spPost.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                binding.llVe.setVisibility(View.VISIBLE);
                binding.llThana.setVisibility(View.VISIBLE);
                binding.etDateLeave.setVisibility(View.VISIBLE);
                if (position>0) {
                    postId = Integer.parseInt(mPostsOriList.get(position - 1).getId());
                    postName = mPostsOriList.get(position-1).getPost_name_hi();
                    Log.d(TAG, "onItemSelected: "+postId);
                    switch (position){
                        case 1:
                        case 2:
                            binding.llVe.setVisibility(View.GONE);
                            binding.llBatch.setVisibility(View.GONE);
                            binding.llRange.setVisibility(View.GONE);
                            break;
                        case 3:
                        case 4:
                        case 6:
                        case 9:
                            binding.llVe.setVisibility(View.GONE);
                            binding.llBatch.setVisibility(View.GONE);
                            binding.llRange.setVisibility(View.VISIBLE);
                            break;
                        case 5:
                        case 7:
                        case 8:
                        case 10:
                        case 11:
                        case 12:
                        case 13:
                            binding.llRange.setVisibility(View.GONE);
                            binding.llThana.setVisibility(View.GONE);
                            binding.llBatch.setVisibility(View.GONE);
                            binding.llDist.setVisibility(View.VISIBLE);
                            break;
                        case 14:
                        case 15:
                        case 16:
                        case 17:
                            binding.llRange.setVisibility(View.GONE);
                            binding.llBatch.setVisibility(View.GONE);
                            binding.llDist.setVisibility(View.VISIBLE);
                            binding.llThana.setVisibility(View.VISIBLE);
                            break;
                        case 18:
                        case 19:
                        case 20:
                        case 21:
                            binding.llRange.setVisibility(View.GONE);
                            binding.llBatch.setVisibility(View.VISIBLE);
                            binding.llDist.setVisibility(View.VISIBLE);
                            binding.llThana.setVisibility(View.VISIBLE);
                            break;
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        binding.spThana.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position>0) {
                    thanaID = Integer.parseInt(mThanaOriList.get(position - 1).getThana_id());
                    thanaName = mThanaOriList.get(position-1).getThana_name_hi();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        binding.spCArea.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position>0) {
                    areaIdC = mDistrictsOriList.get(position - 1).getDist_id();
                    if(postId==15 || postId==16 || postId==19 || postId==9 || postId==10 || postId==12 || postId==14){
                        areaIdC=-1;
                    }
                    if ( areaIdC>0) {
                        getThanaList(api_key,areaIdC);
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        binding.spCThana.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position>0) {
                    thanaIDC = Integer.parseInt(mThanaOriList.get(position - 1).getThana_id());
                    thanaNameC = mThanaOriList.get(position-1).getThana_name_hi();
                    if(postId==9 || postId==10 || postId==12 || postId==14){
                        thanaIDC=-1;
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        binding.spTraining.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position>0 && position==6) {
                    binding.llTOther.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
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
                    mDistrictsOriList = districts;
                    mDistrictList = new ArrayList<>();
                    mDistrictList.add("-- ज़िला चुनें --");
                    if (mDistrictsOriList != null) {
                        for (int i = 0; i < mDistrictsOriList.size(); i++) {
                            mDistrictList.add(String.valueOf(mDistrictsOriList.get(i).getDist_name_hi()));
                        }
                        mDistAdapter = new ArrayAdapter<String>(mContext, android.R.layout.simple_spinner_dropdown_item, mDistrictList);
                        mDistAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        binding.spArea.setAdapter(mDistAdapter);
                        binding.spCArea.setAdapter(mDistAdapter);
                    }
                }else{

                }
            }
            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                mProgressDialog.dismiss();
                Toast.makeText(mContext, "Unable to connect to server", Toast.LENGTH_LONG).show();
            }
        });
    }
    private void getPosts(String api_key) {
        mProgressDialog.setMessage("डेटा लोड हो रहा है ...");
        mProgressDialog.show();
        Map<String,Object> loginObj = new ArrayMap<>();
        loginObj.put("api_key",api_key);
        RequestBody body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"),(new JSONObject(loginObj)).toString());
        Call<JsonObject> call = mService.getMPosts(body);
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, retrofit2.Response<JsonObject> response) {
                mProgressDialog.dismiss();
                if (response.isSuccessful()) {
                    int status= Integer.parseInt(response.body().get("status").toString());
                    String message= String.valueOf(response.body().get("message"));
                    JsonArray dist_arr= response.body().getAsJsonArray("data");
                    Gson gson = new Gson();
                    Type type = new TypeToken<List<mPosts>>() {}.getType();
                    ArrayList<mPosts> districts = gson.fromJson(dist_arr, type);
                    mPostsOriList = districts;
                    mPostsList = new ArrayList<>();
                    mPostsList.add("-- पद चुनें --");
                    if (mPostsOriList != null) {
                        for (int i = 0; i < mPostsOriList.size(); i++) {
                            mPostsList.add(String.valueOf(mPostsOriList.get(i).getPost_name_hi()));
                        }
                        mPostAdapter = new ArrayAdapter<String>(mContext, android.R.layout.simple_spinner_dropdown_item, mPostsList);
                        mPostAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        binding.spPost.setAdapter(mPostAdapter);
                    }
                }else{

                }
            }
            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                mProgressDialog.dismiss();
                Toast.makeText(mContext, "Unable to connect to server", Toast.LENGTH_LONG).show();
            }
        });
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
                    mThanaOriList = districts;
                    if(mThanaOriList!=null){
                        mThanaList = new ArrayList<>();
                        mThanaList.add("-- थाना चुनें --");
                        if (mThanaOriList != null) {
                            for (int i = 0; i < mThanaOriList.size(); i++) {
                                mThanaList.add(String.valueOf(mThanaOriList.get(i).getThana_name_hi()));
                            }
                            mThanaAdapter = new ArrayAdapter<String>(mContext, android.R.layout.simple_spinner_dropdown_item, mThanaList);
                            mThanaAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            binding.spThana.setAdapter(mThanaAdapter);
                            binding.spCThana.setAdapter(mThanaAdapter);
                        }
                    }


                }else{

                }
            }
            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                mProgressDialog.dismiss();
                Toast.makeText(mContext, "Unable to connect to server", Toast.LENGTH_LONG).show();
            }
        });
    }
    private void getUserData(String api_key,String us_id) {
        mProgressDialog.setMessage("जानकारी प्राप्त होने तक प्रतीक्षा करें...");
        mProgressDialog.show();
        Map<String,Object> loginObj = new ArrayMap<>();
        loginObj.put("api_key",api_key);
        loginObj.put("us_id",us_id);
        RequestBody body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"),(new JSONObject(loginObj)).toString());
        Call<JsonObject> call= mService.getPostings(body);
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, retrofit2.Response<JsonObject> response) {
                mProgressDialog.dismiss();
                if (response.isSuccessful()) {
                    JsonArray news_array = response.body().getAsJsonArray("data");
                    Gson gson = new Gson();
                    Type type = new TypeToken<List<Postings>>() {}.getType();
                    List<Postings> postings = gson.fromJson(news_array, type);
                    if (postings.size() > 0) {
                        mPostingList = postings;
                        mPostingAdapter.updateResult(mPostingList);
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
    private void delPostings(int po,String api_key,String id,String key) {
        mProgressDialog.setMessage("जानकारी प्राप्त होने तक प्रतीक्षा करें...");
        mProgressDialog.show();
        Map<String,Object> loginObj = new ArrayMap<>();
        loginObj.put("api_key",api_key);
        loginObj.put("id",id);
        RequestBody body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"),(new JSONObject(loginObj)).toString());
        Call<JsonObject> call = null;
        if(key=="P") {
            call = mService.deletePosting(body);
        }else if(key=="T"){
            call = mService.deleteTraining(body);
        }
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, retrofit2.Response<JsonObject> response) {
                mProgressDialog.dismiss();
                if (response.isSuccessful()) {
                    String message= String.valueOf(response.body().get("message"));
                    Toast.makeText(getActivity(),message,Toast.LENGTH_LONG).show();
                    if(key=="P") {
                        mPostingList.remove(po);
                        mPostingAdapter.notifyItemRemoved(po);
                        mPostingAdapter.notifyDataSetChanged();
                    }else if(key=="T"){
                        mTrainingList.remove(po);
                        mTrainingAdapter.notifyItemRemoved(po);
                        mTrainingAdapter.notifyDataSetChanged();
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
    private void showMessageOKCancel(String message, DialogInterface.OnClickListener okListener) {
        new AlertDialog.Builder(getActivity())
                .setMessage(message)
                .setPositiveButton("OK", okListener)
                .setNegativeButton("Cancel", null)
                .create()
                .show();
    }
    private void getTrainings(String api_key,String us_id) {
        mProgressDialog.setMessage("जानकारी प्राप्त होने तक प्रतीक्षा करें...");
        mProgressDialog.show();
        Map<String,Object> loginObj = new ArrayMap<>();
        loginObj.put("api_key",api_key);
        loginObj.put("us_id",us_id);
        RequestBody body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"),(new JSONObject(loginObj)).toString());
        Call<JsonObject> call = mService.getTraining(body);
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, retrofit2.Response<JsonObject> response) {
                mProgressDialog.dismiss();
                if (response.isSuccessful()) {
                    int status= Integer.parseInt(response.body().get("status").toString());
                    String message= String.valueOf(response.body().get("message"));
                    JsonArray tr_array = response.body().getAsJsonArray("data");
                    Gson gson = new Gson();
                    Type type = new TypeToken<List<UserTrainings>>() {}.getType();
                    List<UserTrainings> trainings1 = gson.fromJson(tr_array, type);
                    if (trainings1.size() > 0) {
                        mTrainingList = trainings1;
                        mTrainingAdapter.updateResult(mTrainingList);
                    }
                }else{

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