package com.sparkleserv.sargujapolice.Models;
import com.google.gson.annotations.SerializedName;

public class News {
    @SerializedName("news_id")
    private String  news_id;

    @SerializedName("news_title")
    private String news_title;

    @SerializedName("news_desc")
    private String news_desc;

    @SerializedName("news_date")
    private String news_date;

    @SerializedName("news_file")
    private String news_file;

    public News() {
    }

    public News(String news_id, String news_title, String news_desc, String news_date, String news_file) {
        this.news_id = news_id;
        this.news_title = news_title;
        this.news_desc = news_desc;
        this.news_date = news_date;
        this.news_file = news_file;
    }

    public News(String news_id, String news_title, String news_date) {
        this.news_id = news_id;
        this.news_title = news_title;
        this.news_date = news_date;
    }

    public String getNews_id() {
        return news_id;
    }

    public void setNews_id(String news_id) {
        this.news_id = news_id;
    }

    public String getNews_title() {
        return news_title;
    }

    public void setNews_title(String news_title) {
        this.news_title = news_title;
    }

    public String getNews_desc() {
        return news_desc;
    }

    public void setNews_desc(String news_desc) {
        this.news_desc = news_desc;
    }

    public String getNews_date() {
        return news_date;
    }

    public void setNews_date(String news_date) {
        this.news_date = news_date;
    }

    public String getNews_file() {
        return news_file;
    }

    public void setNews_file(String news_file) {
        this.news_file = news_file;
    }
}
