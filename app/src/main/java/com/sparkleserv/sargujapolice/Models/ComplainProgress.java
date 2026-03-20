package com.sparkleserv.sargujapolice.Models;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
public class ComplainProgress implements Serializable{

    @SerializedName("progress_status")
    private String progress_status;

    @SerializedName("progress_date")
    private String progress_date;

    @SerializedName("progress_remark")
    private String progress_remark;

    public ComplainProgress() {
    }

    public ComplainProgress(String progress_status, String progress_date, String progress_remark) {
        this.progress_status = progress_status;
        this.progress_date = progress_date;
        this.progress_remark = progress_remark;
    }

    public String getProgress_status() {
        return progress_status;
    }

    public void setProgress_status(String progress_status) {
        this.progress_status = progress_status;
    }

    public String getProgress_date() {
        return progress_date;
    }

    public void setProgress_date(String progress_date) {
        this.progress_date = progress_date;
    }

    public String getProgress_remark() {
        return progress_remark;
    }

    public void setProgress_remark(String progress_remark) {
        this.progress_remark = progress_remark;
    }
}