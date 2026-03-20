package com.sparkleserv.sargujapolice.Models;

import com.google.gson.annotations.SerializedName;

public class ResponseLogin {
    @SerializedName("status")
    private String status;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private User data;

    public ResponseLogin() {}
    public Object getRawData() { return data; }
    public User getDataAsUser() {
        if (data == null) return null;

        // Gson already parsed it as a LinkedTreeMap or List
        if (data instanceof User) {
            return (User) data;
        } else if (data instanceof java.util.Map) {
            return new com.google.gson.Gson().fromJson(
                    new com.google.gson.Gson().toJson(data), User.class
            );
        } else if (data instanceof java.util.List) {
            java.util.List<?> list = (java.util.List<?>) data;
            if (!list.isEmpty()) {
                return new com.google.gson.Gson().fromJson(
                        new com.google.gson.Gson().toJson(list.get(0)), User.class
                );
            }
        }
        return null;
    }
    public ResponseLogin(String status, String message, User data) {
        this.status = status;
        this.message = message;
        this.data = data;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public User getData() {
        return data;
    }

    public void setData(User data) {
        this.data = data;
    }
}
