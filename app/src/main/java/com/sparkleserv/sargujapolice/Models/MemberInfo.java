package com.sparkleserv.sargujapolice.Models;
import androidx.room.ColumnInfo;
import androidx.room.PrimaryKey;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class MemberInfo implements Serializable {

    @PrimaryKey(autoGenerate = true)
    @SerializedName("id")
    @ColumnInfo(name = "id")
    private String id;

    @SerializedName("migrant_id")
    @ColumnInfo(name = "migrant_id")
    private int migrant_id;

    @ColumnInfo(name = "full_name")
    @SerializedName("full_name")
    private String full_name;

    @SerializedName("age")
    @ColumnInfo(name = "age")
    private int age;

    @SerializedName("gender")
    @ColumnInfo(name = "gender")
    private String gender;

    @SerializedName("father_husband_name")
    @ColumnInfo(name = "father_husband_name")
    private String father_husband_name;

    @SerializedName("relation_with_mukhiya")
    @ColumnInfo(name = "relation_with_mukhiya")
    private String relation_with_mukhiya;

    @SerializedName("migrated_with_family")
    @ColumnInfo(name = "migrated_with_family")
    private String migrated_with_family;

    public MemberInfo() {
    }

    public MemberInfo(String id, int migrant_id, String full_name, int age, String gender, String father_husband_name, String relation_with_mukhiya, String migrated_with_family) {
        this.id = id;
        this.migrant_id = migrant_id;
        this.full_name = full_name;
        this.age = age;
        this.gender = gender;
        this.father_husband_name = father_husband_name;
        this.relation_with_mukhiya = relation_with_mukhiya;
        this.migrated_with_family = migrated_with_family;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getMigrant_id() {
        return migrant_id;
    }

    public void setMigrant_id(int migrant_id) {
        this.migrant_id = migrant_id;
    }

    public String getFull_name() {
        return full_name;
    }

    public void setFull_name(String full_name) {
        this.full_name = full_name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getFather_husband_name() {
        return father_husband_name;
    }

    public void setFather_husband_name(String father_husband_name) {
        this.father_husband_name = father_husband_name;
    }

    public String getRelation_with_mukhiya() {
        return relation_with_mukhiya;
    }

    public void setRelation_with_mukhiya(String relation_with_mukhiya) {
        this.relation_with_mukhiya = relation_with_mukhiya;
    }

    public String getMigrated_with_family() {
        return migrated_with_family;
    }

    public void setMigrated_with_family(String migrated_with_family) {
        this.migrated_with_family = migrated_with_family;
    }
}