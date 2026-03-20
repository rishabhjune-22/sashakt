package com.sparkleserv.sargujapolice.Models;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import com.google.gson.annotations.SerializedName;

@Entity(tableName = "mPosts")
public class mPosts {

    @PrimaryKey
    @SerializedName("id")
    private String id;

    @SerializedName("post_name_hi")
    private String post_name_hi;

    @SerializedName("post_name_en")
    private String post_name_en;

    public mPosts() {
    }

    public mPosts(String id, String post_name_hi, String post_name_en) {
        this.id = id;
        this.post_name_hi = post_name_hi;
        this.post_name_en = post_name_en;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPost_name_hi() {
        return post_name_hi;
    }

    public void setPost_name_hi(String post_name_hi) {
        this.post_name_hi = post_name_hi;
    }

    public String getPost_name_en() {
        return post_name_en;
    }

    public void setPost_name_en(String post_name_en) {
        this.post_name_en = post_name_en;
    }
}
