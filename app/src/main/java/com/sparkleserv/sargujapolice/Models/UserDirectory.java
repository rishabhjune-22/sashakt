package com.sparkleserv.sargujapolice.Models;
import androidx.room.PrimaryKey;
import com.google.gson.annotations.SerializedName;

public class UserDirectory {

    @PrimaryKey
    @SerializedName("us_id")
    private String us_id;

    @SerializedName("dist_id")
    private String dist_id;

    @SerializedName("thana_id")
    private String thana_id;

    @SerializedName("name")
    private String name;

    @SerializedName("post")
    private String post;

    @SerializedName("tel_o")
    private String tel_o;

    @SerializedName("tel_r")
    private String tel_r;

    @SerializedName("cug")
    private String cug;

    @SerializedName("mob")
    private String mob;

    @SerializedName("type")
    private String type;


    public UserDirectory() {
    }

    public UserDirectory(String us_id, String dist_id, String thana_id, String name, String post, String tel_o, String tel_r, String cug, String mob, String type) {
        this.us_id = us_id;
        this.dist_id = dist_id;
        this.thana_id = thana_id;
        this.name = name;
        this.post = post;
        this.tel_o = tel_o;
        this.tel_r = tel_r;
        this.cug = cug;
        this.mob = mob;
        this.type = type;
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

    public String getThana_id() {
        return thana_id;
    }

    public void setThana_id(String thana_id) {
        this.thana_id = thana_id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPost() {
        return post;
    }

    public void setPost(String post) {
        this.post = post;
    }

    public String getTel_o() {
        return tel_o;
    }

    public void setTel_o(String tel_o) {
        this.tel_o = tel_o;
    }

    public String getTel_r() {
        return tel_r;
    }

    public void setTel_r(String tel_r) {
        this.tel_r = tel_r;
    }

    public String getCug() {
        return cug;
    }

    public void setCug(String cug) {
        this.cug = cug;
    }

    public String getMob() {
        return mob;
    }

    public void setMob(String mob) {
        this.mob = mob;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
