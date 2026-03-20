package com.sparkleserv.sargujapolice.Models;
import com.google.gson.annotations.SerializedName;
public class UserTrainings {
    @SerializedName("id")
    private String  id;

    @SerializedName("us_id")
    private String us_id;

    @SerializedName("tr_name")
    private String tr_name;

    @SerializedName("tr_duration")
    private String tr_duration;

    @SerializedName("tr_month")
    private String tr_month;

    @SerializedName("tr_year")
    private String tr_year;

    @SerializedName("oth_name")
    private String oth_name;

    @SerializedName("org_name")
    private String org_name;

    public UserTrainings() {
    }

    public UserTrainings(String id, String us_id, String tr_name, String tr_duration, String tr_month, String tr_year, String oth_name, String org_name) {
        this.id = id;
        this.us_id = us_id;
        this.tr_name = tr_name;
        this.tr_duration = tr_duration;
        this.tr_month = tr_month;
        this.tr_year = tr_year;
        this.oth_name = oth_name;
        this.org_name = org_name;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUs_id() {
        return us_id;
    }

    public void setUs_id(String us_id) {
        this.us_id = us_id;
    }

    public String getTr_name() {
        return tr_name;
    }

    public void setTr_name(String tr_name) {
        this.tr_name = tr_name;
    }

    public String getTr_duration() {
        return tr_duration;
    }

    public void setTr_duration(String tr_duration) {
        this.tr_duration = tr_duration;
    }

    public String getTr_month() {
        return tr_month;
    }

    public void setTr_month(String tr_month) {
        this.tr_month = tr_month;
    }

    public String getTr_year() {
        return tr_year;
    }

    public void setTr_year(String tr_year) {
        this.tr_year = tr_year;
    }

    public String getOth_name() {
        return oth_name;
    }

    public void setOth_name(String oth_name) {
        this.oth_name = oth_name;
    }

    public String getOrg_name() {
        return org_name;
    }

    public void setOrg_name(String org_name) {
        this.org_name = org_name;
    }
}
