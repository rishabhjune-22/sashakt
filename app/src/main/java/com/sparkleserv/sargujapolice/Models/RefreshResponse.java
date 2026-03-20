package com.sparkleserv.sargujapolice.Models;

import com.google.gson.annotations.SerializedName;

public class RefreshResponse {

    int status;
    @SerializedName("access_token")
    String accessToken;
    public int getStatus() { return status; }
    public String getAccessToken() { return accessToken; }
}
