package com.sparkleserv.sargujapolice.Models;
import androidx.room.PrimaryKey;
import com.google.gson.annotations.SerializedName;

public class OffDirectory {

    @PrimaryKey
    @SerializedName("off_id")
    private String off_id;

    @SerializedName("off_post")
    private String off_post;

    @SerializedName("off_name")
    private String off_name;

    @SerializedName("off_mobile")
    private String off_mobile;

    @SerializedName("off_cug")
    private String off_cug;

    @SerializedName("off_email")
    private String off_email;

    public OffDirectory() {
    }

    public OffDirectory(String off_id, String off_post, String off_name, String off_mobile, String off_cug, String off_email) {
        this.off_id = off_id;
        this.off_post = off_post;
        this.off_name = off_name;
        this.off_mobile = off_mobile;
        this.off_cug = off_cug;
        this.off_email = off_email;
    }

    public String getOff_id() {
        return off_id;
    }

    public void setOff_id(String off_id) {
        this.off_id = off_id;
    }

    public String getOff_post() {
        return off_post;
    }

    public void setOff_post(String off_post) {
        this.off_post = off_post;
    }

    public String getOff_name() {
        return off_name;
    }

    public void setOff_name(String off_name) {
        this.off_name = off_name;
    }

    public String getOff_mobile() {
        return off_mobile;
    }

    public void setOff_mobile(String off_mobile) {
        this.off_mobile = off_mobile;
    }

    public String getOff_cug() {
        return off_cug;
    }

    public void setOff_cug(String off_cug) {
        this.off_cug = off_cug;
    }

    public String getOff_email() {
        return off_email;
    }

    public void setOff_email(String off_email) {
        this.off_email = off_email;
    }
}
