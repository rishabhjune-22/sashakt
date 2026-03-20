package com.sparkleserv.sargujapolice.Models;

import java.util.List;
public class SubTitle {

    private boolean mExpand = false;
//    private int id;
    private String dept_name_hi;
    private List<Contact> contacts;

    public boolean ismExpand() {
        return mExpand;
    }

    public void setmExpand(boolean mExpand) {
        this.mExpand = mExpand;
    }

    public String getDept_name_hi() {
        return dept_name_hi;
    }

    public void setDept_name_hi(String dept_name_hi) {
        this.dept_name_hi = dept_name_hi;
    }

    public List<Contact> getContacts() {
        return contacts;
    }

    public void setContacts(List<Contact> contacts) {
        this.contacts = contacts;
    }
}
