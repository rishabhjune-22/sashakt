package com.sparkleserv.sargujapolice.Models;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Data  {

    @SerializedName("status")
    @Expose
    private int status;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    @Expose
    private List<Complain> data= null;

    public Data() {
    }

    public Data(int status, String message, List<Complain> data) {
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

    public List<Complain> getData() {
        return data;
    }

    public void setData(List<Complain> data) {
        this.data = data;
    }
}
