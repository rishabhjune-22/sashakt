package com.sparkleserv.sargujapolice.Models;
import com.google.gson.annotations.SerializedName;
public class UserOtherDetails {
    @SerializedName("id")
    private String  id;

    @SerializedName("us_id")
    private String us_id;

    @SerializedName("work_area")
    private String work_area;

    @SerializedName("if_cyber_prahari")
    private String if_cyber_prahari;

    @SerializedName("beat_name")
    private String beat_name;

    @SerializedName("upbeat_name")
    private String upbeat_name;

    @SerializedName("group_count")
    private String group_count;

    @SerializedName("people_count")
    private String people_count;

    @SerializedName("pr_dist_id")
    private String pr_dist_id;

    @SerializedName("pr_thana_id")
    private String pr_thana_id;

    @SerializedName("ten")
    private String ten;

    @SerializedName("twe")
    private String twe;

    @SerializedName("grad")
    private String grad;

    @SerializedName("pgrad")
    private String pgrad;

    @SerializedName("phd")
    private String phd;

    @SerializedName("grad_sub")
    private String grad_sub;

    @SerializedName("extra_remarks")
    private String extra_remarks;

    @SerializedName("awards")
    private String awards;

    public UserOtherDetails() {
    }

    public UserOtherDetails(String id, String us_id, String work_area, String if_cyber_prahari, String beat_name, String upbeat_name, String group_count, String people_count, String pr_dist_id, String pr_thana_id, String ten, String twe, String grad, String pgrad, String phd, String grad_sub, String extra_remarks, String awards) {
        this.id = id;
        this.us_id = us_id;
        this.work_area = work_area;
        this.if_cyber_prahari = if_cyber_prahari;
        this.beat_name = beat_name;
        this.upbeat_name = upbeat_name;
        this.group_count = group_count;
        this.people_count = people_count;
        this.pr_dist_id = pr_dist_id;
        this.pr_thana_id = pr_thana_id;
        this.ten = ten;
        this.twe = twe;
        this.grad = grad;
        this.pgrad = pgrad;
        this.phd = phd;
        this.grad_sub = grad_sub;
        this.extra_remarks = extra_remarks;
        this.awards = awards;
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

    public String getWork_area() {
        return work_area;
    }

    public void setWork_area(String work_area) {
        this.work_area = work_area;
    }

    public String getIf_cyber_prahari() {
        return if_cyber_prahari;
    }

    public void setIf_cyber_prahari(String if_cyber_prahari) {
        this.if_cyber_prahari = if_cyber_prahari;
    }

    public String getBeat_name() {
        return beat_name;
    }

    public void setBeat_name(String beat_name) {
        this.beat_name = beat_name;
    }

    public String getUpbeat_name() {
        return upbeat_name;
    }

    public void setUpbeat_name(String upbeat_name) {
        this.upbeat_name = upbeat_name;
    }

    public String getGroup_count() {
        return group_count;
    }

    public void setGroup_count(String group_count) {
        this.group_count = group_count;
    }

    public String getPeople_count() {
        return people_count;
    }

    public void setPeople_count(String people_count) {
        this.people_count = people_count;
    }

    public String getPr_dist_id() {
        return pr_dist_id;
    }

    public void setPr_dist_id(String pr_dist_id) {
        this.pr_dist_id = pr_dist_id;
    }

    public String getPr_thana_id() {
        return pr_thana_id;
    }

    public void setPr_thana_id(String pr_thana_id) {
        this.pr_thana_id = pr_thana_id;
    }

    public String getTen() {
        return ten;
    }

    public void setTen(String ten) {
        this.ten = ten;
    }

    public String getTwe() {
        return twe;
    }

    public void setTwe(String twe) {
        this.twe = twe;
    }

    public String getGrad() {
        return grad;
    }

    public void setGrad(String grad) {
        this.grad = grad;
    }

    public String getPgrad() {
        return pgrad;
    }

    public void setPgrad(String pgrad) {
        this.pgrad = pgrad;
    }

    public String getPhd() {
        return phd;
    }

    public void setPhd(String phd) {
        this.phd = phd;
    }

    public String getGrad_sub() {
        return grad_sub;
    }

    public void setGrad_sub(String grad_sub) {
        this.grad_sub = grad_sub;
    }

    public String getExtra_remark() {
        return extra_remarks;
    }

    public void setExtra_remark(String extra_remark) {
        this.extra_remarks = extra_remark;
    }

    public String getAwards() {
        return awards;
    }

    public void setAwards(String awards) {
        this.awards = awards;
    }
}
