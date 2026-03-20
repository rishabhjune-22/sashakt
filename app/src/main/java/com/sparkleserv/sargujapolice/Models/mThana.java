package com.sparkleserv.sargujapolice.Models;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import com.google.gson.annotations.SerializedName;

@Entity(tableName = "mThana")
public class mThana {

    @PrimaryKey
    @SerializedName("thana_id")
    private String thana_id;

    @SerializedName("thana_name_hi")
    private String thana_name_hi;

    public mThana() {
    }

    public mThana(String thana_id, String thana_name_hi) {
        this.thana_id = thana_id;
        this.thana_name_hi = thana_name_hi;
    }

    public String getThana_id() {
        return thana_id;
    }

    public void setThana_id(String thana_id) {
        this.thana_id = thana_id;
    }

    public String getThana_name_hi() {
        return thana_name_hi;
    }

    public void setThana_name_hi(String thana_name_hi) {
        this.thana_name_hi = thana_name_hi;
    }
}
