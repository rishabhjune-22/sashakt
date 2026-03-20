package com.sparkleserv.sargujapolice.Models;
import com.google.gson.annotations.SerializedName;
public class Postings {
    @SerializedName("id")
    private String  id;
    @SerializedName("us_id")
    private String  us_id;

    @SerializedName("dist_id")
    private String dist_id;

    @SerializedName("dist_name")
    private String dist_name;

    @SerializedName("thana_id")
    private String thana_id;

    @SerializedName("thana_name")
    private String thana_name;

    @SerializedName("post_id")
    private String post_id;

    @SerializedName("post_name")
    private String post_name;

    @SerializedName("batch_no")
    private String batch_no;

    @SerializedName("joining_date")
    private String joining_date;

    @SerializedName("relieving_date")
    private String relieving_date;

    @SerializedName("post_remark")
    private String post_remark;

    @SerializedName("range_name")
    private String range_name;

    @SerializedName("is_current")
    private String is_current;

    public Postings() {
    }

    public Postings(String id, String us_id, String dist_id, String dist_name, String thana_id, String thana_name, String post_id, String post_name, String batch_no, String joining_date, String relieving_date, String post_remark, String range_name, String is_current) {
        this.id = id;
        this.us_id = us_id;
        this.dist_id = dist_id;
        this.dist_name = dist_name;
        this.thana_id = thana_id;
        this.thana_name = thana_name;
        this.post_id = post_id;
        this.post_name = post_name;
        this.batch_no = batch_no;
        this.joining_date = joining_date;
        this.relieving_date = relieving_date;
        this.post_remark = post_remark;
        this.range_name = range_name;
        this.is_current = is_current;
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

    public String getDist_id() {
        return dist_id;
    }

    public void setDist_id(String dist_id) {
        this.dist_id = dist_id;
    }

    public String getDist_name() {
        return dist_name;
    }

    public void setDist_name(String dist_name) {
        this.dist_name = dist_name;
    }

    public String getThana_id() {
        return thana_id;
    }

    public void setThana_id(String thana_id) {
        this.thana_id = thana_id;
    }

    public String getThana_name() {
        return thana_name;
    }

    public void setThana_name(String thana_name) {
        this.thana_name = thana_name;
    }

    public String getPost_id() {
        return post_id;
    }

    public void setPost_id(String post_id) {
        this.post_id = post_id;
    }

    public String getPost_name() {
        return post_name;
    }

    public void setPost_name(String post_name) {
        this.post_name = post_name;
    }

    public String getBatch_no() {
        return batch_no;
    }

    public void setBatch_no(String batch_no) {
        this.batch_no = batch_no;
    }

    public String getJoining_date() {
        return joining_date;
    }

    public void setJoining_date(String joining_date) {
        this.joining_date = joining_date;
    }

    public String getRelieving_date() {
        return relieving_date;
    }

    public void setRelieving_date(String relieving_date) {
        this.relieving_date = relieving_date;
    }

    public String getPost_remark() {
        return post_remark;
    }

    public void setPost_remark(String post_remark) {
        this.post_remark = post_remark;
    }

    public String getRange_name() {
        return range_name;
    }

    public void setRange_name(String range_name) {
        this.range_name = range_name;
    }

    public String getIs_current() {
        return is_current;
    }

    public void setIs_current(String is_current) {
        this.is_current = is_current;
    }
}
