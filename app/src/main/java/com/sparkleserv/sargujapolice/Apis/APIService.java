package com.sparkleserv.sargujapolice.Apis;
import com.google.gson.JsonObject;
import com.sparkleserv.sargujapolice.Models.CivilianResponse;
import com.sparkleserv.sargujapolice.Models.RefreshResponse;
import com.sparkleserv.sargujapolice.Models.Response;
import com.sparkleserv.sargujapolice.Models.ResponseLogin;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface APIService {

    @POST("userCheck")
    Call<Response> userVerification(@Body RequestBody body);

    @POST("otpVerify")
    Call<Response> otpVerification(@Body RequestBody body);

    @POST("userPassSet")
    Call<Response> setPassword(@Body RequestBody body);

    @POST("userUpdate")
    Call<ResponseLogin> updateUser(@Body RequestBody body);

    @POST("userLogout")
    Call<JsonObject> logoutUser(@Body RequestBody body);

    @POST("userPassVerify")
    Call<ResponseLogin> userAuth(@Body RequestBody body);

    @POST("userVerifyKey")
    Call<Response> CheckApiKey(@Body RequestBody body);

    @POST("getNews")
    Call<JsonObject> getNews(@Body RequestBody body);

    @POST("getNewsDetail")
    Call<JsonObject> getNewsDetail(@Body RequestBody body);

    @POST("getComplains")
    Call<JsonObject> getComplains(@Body RequestBody body);

    @POST("getComplainDetail")
    Call<JsonObject> getComplainDetail(@Body RequestBody body);

    @POST("getMDistricts")
    Call<JsonObject> getMDistricts(@Body RequestBody body);

    @POST("getMThana")
    Call<JsonObject> getMThana(@Body RequestBody body);

    @POST("getContacts")
    Call<JsonObject> getContacts(@Body RequestBody body);

    @POST("getOffDir")
    Call<JsonObject> getOffDir(@Body RequestBody body);

    @POST("getMPosts")
    Call<JsonObject> getMPosts(@Body RequestBody body);

    @POST("getPostings")
    Call<JsonObject> getPostings(@Body RequestBody body);

    @POST("getOthers")
    Call<JsonObject> getOthers(@Body RequestBody body);

    @POST("deletePosting")
    Call<JsonObject> deletePosting(@Body RequestBody body);

    @POST("deleteTraining")
    Call<JsonObject> deleteTraining(@Body RequestBody body);

    @POST("postingUpdate")
    Call<JsonObject> postingUpdate(@Body RequestBody body);

    @POST("userOther")
    Call<JsonObject> userOther(@Body RequestBody body);

    @POST("userTraining")
    Call<JsonObject> userTraining(@Body RequestBody body);

    @POST("getTrainings")
    Call<JsonObject> getTraining(@Body RequestBody body);

    @Multipart
    @POST("uploadFile")
    Call<JsonObject> uploadFile(@Part("api_key") RequestBody api_key,
                                @Part("us_id") RequestBody us_id,
                                            @Part MultipartBody.Part images
    );
    @POST("civilUserCheck")
    Call<CivilianResponse> userCheck(@Body RequestBody body);

    @POST("civilUserLogin")
    Call<CivilianResponse> userLogin(@Body RequestBody body);

    @POST("civilUserSignup")
    Call<CivilianResponse> userSignup(@Body RequestBody body);

    @POST("civilFetchVehicle")
    Call<CivilianResponse> fetchVehicle(@Body RequestBody body);

    @POST("logComplainSearch")
    Call<JsonObject> logComplainSearch(@Body RequestBody body);
    @POST("refresh")
    Call<RefreshResponse> refreshToken(@Body RequestBody body);


}
