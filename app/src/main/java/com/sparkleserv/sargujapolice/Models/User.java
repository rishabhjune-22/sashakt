package com.sparkleserv.sargujapolice.Models;
import com.google.gson.annotations.SerializedName;

public class User {
    @SerializedName("us_id")
    private String  us_id;

    @SerializedName("us_fname")
    private String us_fname;

    @SerializedName("us_mobile")
    private String us_mobile;

    @SerializedName("us_email")
    private String us_email;

    @SerializedName("us_batch")
    private String us_batch;

    @SerializedName("us_cadre")
    private String us_cadre;

    @SerializedName("us_dob")
    private String us_dob;

    @SerializedName("us_gender")
    private String us_gender;

    @SerializedName("us_caste")
    private String us_caste;

    @SerializedName("us_address_c")
    private String us_address_c;

    @SerializedName("us_address_p")
    private String us_address_p;

    @SerializedName("us_status")
    private String us_status;

    @SerializedName("us_is_verified")
    private String us_is_verified;

    @SerializedName("api_key")
    private String api_key;

    @SerializedName("us_pass")
    private String us_pass;

    public User() {
    }

    public User(String us_id, String us_fname, String us_mobile, String us_email, String us_batch, String us_cadre, String us_dob, String us_gender, String us_caste, String us_address_c, String us_address_p, String us_status, String us_is_verified, String api_key, String us_pass) {
        this.us_id = us_id;
        this.us_fname = us_fname;
        this.us_mobile = us_mobile;
        this.us_email = us_email;
        this.us_batch = us_batch;
        this.us_cadre = us_cadre;
        this.us_dob = us_dob;
        this.us_gender = us_gender;
        this.us_caste = us_caste;
        this.us_address_c = us_address_c;
        this.us_address_p = us_address_p;
        this.us_status = us_status;
        this.us_is_verified = us_is_verified;
        this.api_key = api_key;
        this.us_pass = us_pass;
    }

    public String getUs_id() {
        return us_id;
    }

    public void setUs_id(String us_id) {
        this.us_id = us_id;
    }

    public String getUs_fname() {
        return us_fname;
    }

    public void setUs_fname(String us_fname) {
        this.us_fname = us_fname;
    }

    public String getUs_mobile() {
        return us_mobile;
    }

    public void setUs_mobile(String us_mobile) {
        this.us_mobile = us_mobile;
    }

    public String getUs_email() {
        return us_email;
    }

    public void setUs_email(String us_email) {
        this.us_email = us_email;
    }

    public String getUs_batch() {
        return us_batch;
    }

    public void setUs_batch(String us_batch) {
        this.us_batch = us_batch;
    }

    public String getUs_cadre() {
        return us_cadre;
    }

    public void setUs_cadre(String us_cadre) {
        this.us_cadre = us_cadre;
    }

    public String getUs_dob() {
        return us_dob;
    }

    public void setUs_dob(String us_dob) {
        this.us_dob = us_dob;
    }

    public String getUs_gender() {
        return us_gender;
    }

    public void setUs_gender(String us_gender) {
        this.us_gender = us_gender;
    }

    public String getUs_caste() {
        return us_caste;
    }

    public void setUs_caste(String us_caste) {
        this.us_caste = us_caste;
    }

    public String getUs_address_c() {
        return us_address_c;
    }

    public void setUs_address_c(String us_address_c) {
        this.us_address_c = us_address_c;
    }

    public String getUs_address_p() {
        return us_address_p;
    }

    public void setUs_address_p(String us_address_p) {
        this.us_address_p = us_address_p;
    }

    public String getUs_status() {
        return us_status;
    }

    public void setUs_status(String us_status) {
        this.us_status = us_status;
    }

    public String getUs_is_verified() {
        return us_is_verified;
    }

    public void setUs_is_verified(String us_is_verified) {
        this.us_is_verified = us_is_verified;
    }

    public String getApi_key() {
        return api_key;
    }

    public void setApi_key(String api_key) {
        this.api_key = api_key;
    }

    public String getUs_pass() {
        return us_pass;
    }

    public void setUs_pass(String us_pass) {
        this.us_pass = us_pass;
    }
}
