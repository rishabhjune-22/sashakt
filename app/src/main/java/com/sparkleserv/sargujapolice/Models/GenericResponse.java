package com.sparkleserv.sargujapolice.Models;
import com.google.gson.annotations.SerializedName;

public class GenericResponse {

    @SerializedName("status")
    private int status;

    @SerializedName("message")
    private String message;

    public int getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }
}
