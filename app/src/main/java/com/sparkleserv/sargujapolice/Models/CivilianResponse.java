package com.sparkleserv.sargujapolice.Models;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;

public class CivilianResponse {

    @SerializedName("status")
    private int status;

    @SerializedName("message")
    private String message;

    @SerializedName("access_token")
    private String accessToken;

    @SerializedName("refresh_token")
    private String refreshToken;
    // Modified this line to be flexible for any structure or null
    @SerializedName("data")
    private JsonElement data;


    public CivilianResponse() {}

    public CivilianResponse(int status, String message,String refreshToken,JsonObject data,String accessToken ) {
        this.status = status;
        this.message = message;
        this.data = data;
        this.refreshToken=refreshToken;
        this.accessToken=accessToken;
    }

    public int getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public JsonElement getData() {
        return data;
    }

    public String getAccessToken() { return accessToken; }
    public String getRefreshToken() { return refreshToken; }




}
