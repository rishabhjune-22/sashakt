package com.sparkleserv.sargujapolice.Models;

public class Contact {

    private String name;
    private String home_address;
    private String office_address;
    private String siting_address;
    private String cont_personal_no;
    private String cont_fax;
    private String designation_name_hindi;
    private String cont_email;
    private String cont_office_no;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getHome_address() {
        return home_address;
    }

    public void setHome_address(String home_address) {
        this.home_address = home_address;
    }

    public String getOffice_address() {
        return office_address;
    }

    public void setOffice_address(String office_address) {
        this.office_address = office_address;
    }

    public String getSiting_address() {
        return siting_address;
    }

    public void setSiting_address(String siting_address) {
        this.siting_address = siting_address;
    }

    public String getCont_personal_no() {
        return cont_personal_no;
    }

    public void setCont_personal_no(String cont_personal_no) {
        this.cont_personal_no = cont_personal_no;
    }

    public String getCont_fax() {
        return cont_fax;
    }

    public void setCont_fax(String cont_fax) {
        this.cont_fax = cont_fax;
    }

    public String getDesignation_name_hindi() {
        return designation_name_hindi;
    }

    public void setDesignation_name_hindi(String designation_name_hindi) {
        this.designation_name_hindi = designation_name_hindi;
    }

    public String getCont_email() {
        return cont_email;
    }

    public void setCont_email(String cont_email) {
        this.cont_email = cont_email;
    }

    public String getCont_office_no() {
        return cont_office_no;
    }

    public void setCont_office_no(String cont_office_no) {
        this.cont_office_no = cont_office_no;
    }

    public Contact() {}

    public Contact(String name, String home_address, String office_address, String siting_address, String cont_personal_no, String cont_fax, String designation_name_hindi, String cont_email, String cont_office_no) {
        this.name = name;
        this.home_address = home_address;
        this.office_address = office_address;
        this.siting_address = siting_address;
        this.cont_personal_no = cont_personal_no;
        this.cont_fax = cont_fax;
        this.designation_name_hindi = designation_name_hindi;
        this.cont_email = cont_email;
        this.cont_office_no = cont_office_no;
    }
}
