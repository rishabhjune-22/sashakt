package com.sparkleserv.sargujapolice.Models;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class Complain implements Serializable{

    @SerializedName("id")
    private String id;

    @SerializedName("rep_code")
    private String rep_code;

    @SerializedName("ack_no")
    private String ack_no;

    @SerializedName("report_date")
    private String report_date;

    @SerializedName("incident_date")
    private String incident_date;

    @SerializedName("dist_id")
    private String dist_id;

    @SerializedName("thana_id")
    private String thana_id;

    @SerializedName("inc_place")
    private String inc_place;

    @SerializedName("law_section")
    private String law_section;

    @SerializedName("current_status")
    private String current_status;

    @SerializedName("last_update")
    private String last_update;

    @SerializedName("status")
    private String status;

    @SerializedName("vehicle_type")
    private String vehicle_type;

    @SerializedName("vehicle_name")
    private String vehicle_name;

    @SerializedName("vehicle_regno")
    private String vehicle_regno;

    @SerializedName("engine_no")
    private String engine_no;

    @SerializedName("chessis_no")
    private String chessis_no;

    @SerializedName("owner_name")
    private String owner_name;

    @SerializedName("owner_contact")
    private String owner_contact;

    @SerializedName("ref_doc")
    private String ref_doc;

    @SerializedName("owner_address")
    private String owner_address;

    @SerializedName("file_name")
    private String file_name;

    @SerializedName("remark")
    private String remark;

    public Complain() {
    }

    public Complain(String id, String rep_code, String ack_no, String report_date, String dist_id, String thana_id, String vehicle_regno, String owner_name) {
        this.id = id;
        this.rep_code = rep_code;
        this.ack_no = ack_no;
        this.report_date = report_date;
        this.dist_id = dist_id;
        this.thana_id = thana_id;
        this.vehicle_regno = vehicle_regno;
        this.owner_name = owner_name;
    }

    public Complain(String id, String rep_code, String ack_no, String report_date, String incident_date, String dist_id, String thana_id, String inc_place, String law_section, String current_status, String last_update, String status, String vehicle_type, String vehicle_name, String vehicle_regno, String engine_no, String chessis_no, String owner_name, String owner_contact, String ref_doc, String owner_address, String file_name, String remark) {
        this.id = id;
        this.rep_code = rep_code;
        this.ack_no = ack_no;
        this.report_date = report_date;
        this.incident_date = incident_date;
        this.dist_id = dist_id;
        this.thana_id = thana_id;
        this.inc_place = inc_place;
        this.law_section = law_section;
        this.current_status = current_status;
        this.last_update = last_update;
        this.status = status;
        this.vehicle_type = vehicle_type;
        this.vehicle_name = vehicle_name;
        this.vehicle_regno = vehicle_regno;
        this.engine_no = engine_no;
        this.chessis_no = chessis_no;
        this.owner_name = owner_name;
        this.owner_contact = owner_contact;
        this.ref_doc = ref_doc;
        this.owner_address = owner_address;
        this.file_name = file_name;
        this.remark = remark;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRep_code() {
        return rep_code;
    }

    public void setRep_code(String rep_code) {
        this.rep_code = rep_code;
    }

    public String getAck_no() {
        return ack_no;
    }

    public void setAck_no(String ack_no) {
        this.ack_no = ack_no;
    }

    public String getReport_date() {
        return report_date;
    }

    public void setReport_date(String report_date) {
        this.report_date = report_date;
    }

    public String getIncident_date() {
        return incident_date;
    }

    public void setIncident_date(String incident_date) {
        this.incident_date = incident_date;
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

    public String getInc_place() {
        return inc_place;
    }

    public void setInc_place(String inc_place) {
        this.inc_place = inc_place;
    }

    public String getLaw_section() {
        return law_section;
    }

    public void setLaw_section(String law_section) {
        this.law_section = law_section;
    }

    public String getCurrent_status() {
        return current_status;
    }

    public void setCurrent_status(String current_status) {
        this.current_status = current_status;
    }

    public String getLast_update() {
        return last_update;
    }

    public void setLast_update(String last_update) {
        this.last_update = last_update;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getVehicle_type() {
        return vehicle_type;
    }

    public void setVehicle_type(String vehicle_type) {
        this.vehicle_type = vehicle_type;
    }

    public String getVehicle_name() {
        return vehicle_name;
    }

    public void setVehicle_name(String vehicle_name) {
        this.vehicle_name = vehicle_name;
    }

    public String getVehicle_regno() {
        return vehicle_regno;
    }

    public void setVehicle_regno(String vehicle_regno) {
        this.vehicle_regno = vehicle_regno;
    }

    public String getEngine_no() {
        return engine_no;
    }

    public void setEngine_no(String engine_no) {
        this.engine_no = engine_no;
    }

    public String getChessis_no() {
        return chessis_no;
    }

    public void setChessis_no(String chessis_no) {
        this.chessis_no = chessis_no;
    }

    public String getOwner_name() {
        return owner_name;
    }

    public void setOwner_name(String owner_name) {
        this.owner_name = owner_name;
    }

    public String getOwner_contact() {
        return owner_contact;
    }

    public void setOwner_contact(String owner_contact) {
        this.owner_contact = owner_contact;
    }

    public String getRef_doc() {
        return ref_doc;
    }

    public void setRef_doc(String ref_doc) {
        this.ref_doc = ref_doc;
    }

    public String getOwner_address() {
        return owner_address;
    }

    public void setOwner_address(String owner_address) {
        this.owner_address = owner_address;
    }

    public String getFile_name() {
        return file_name;
    }

    public void setFile_name(String file_name) {
        this.file_name = file_name;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}