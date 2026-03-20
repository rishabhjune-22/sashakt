package com.sparkleserv.sargujapolice.Models;

import com.google.gson.annotations.SerializedName;
import org.json.JSONArray;
public class ResponseNews {
    @SerializedName("status")
    private int status;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private JSONArray data;

    public ResponseNews() {
    }

    public ResponseNews(int status, String message, JSONArray data) {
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

    public JSONArray getData() {
        return data;
    }

    public void setData(JSONArray data) {
        this.data = data;
    }
}
