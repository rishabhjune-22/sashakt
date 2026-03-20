package com.sparkleserv.sargujapolice.Models;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import com.google.gson.annotations.SerializedName;

@Entity(tableName = "mDistricts")
public class mDistricts {
    @PrimaryKey
    @SerializedName("dist_id")
    private int dist_id;

    @SerializedName("dist_code")
    private String dist_code;

    @SerializedName("dist_name_hi")
    private String dist_name_hi;

    @SerializedName("dist_name_en")
    private String dist_name_en;


    public mDistricts() {
    }

    public mDistricts(int dist_id, String dist_code, String dist_name_hi, String dist_name_en) {
        this.dist_id = dist_id;
        this.dist_code = dist_code;
        this.dist_name_hi = dist_name_hi;
        this.dist_name_en = dist_name_en;
    }

    public int getDist_id() {
        return dist_id;
    }

    public void setDist_id(int dist_id) {
        this.dist_id = dist_id;
    }

    public String getDist_code() {
        return dist_code;
    }

    public void setDist_code(String dist_code) {
        this.dist_code = dist_code;
    }

    public String getDist_name_hi() {
        return dist_name_hi;
    }

    public void setDist_name_hi(String dist_name_hi) {
        this.dist_name_hi = dist_name_hi;
    }

    public String getDist_name_en() {
        return dist_name_en;
    }

    public void setDist_name_en(String dist_name_en) {
        this.dist_name_en = dist_name_en;
    }
}
