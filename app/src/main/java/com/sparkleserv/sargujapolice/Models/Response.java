package com.sparkleserv.sargujapolice.Models;

import com.google.gson.annotations.SerializedName;
import com.google.gson.JsonObject;

import org.json.JSONArray;
import org.json.JSONObject;

public class Response {
    @SerializedName("status")
    private int status;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private JSONObject data;

    public Response() {
    }

    public Response(int status, String message, JSONObject data) {
        this.status = status;
        this.message = message;
        this.data = data;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public JSONObject getData() {
        return data;
    }

    public void setData(JSONObject data) {
        this.data = data;
    }
}
