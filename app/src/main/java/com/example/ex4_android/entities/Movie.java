package com.example.ex4_android.entities;
import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.io.Serializable;

@Entity
public class Movie implements Serializable {
    @PrimaryKey
    @NonNull
    private String _id;
    private String name;
    private String category;
    private String videoUrl;
    private String pictureUrl;
    private int intId;

    // Default constructor
    public Movie() {
    }

    public Movie(@NonNull String _id, String name, String category,
                 String videoUrl, String pictureUrl, int intId) {
        this._id = _id;
        this.name = name;
        this.category = category;
        this.videoUrl = videoUrl;
        this.pictureUrl = pictureUrl;
        this.intId = intId;
    }

    @NonNull
    public String get_id() {
        return _id;
    }

    public void set_id(@NonNull String _id) {
        this._id = _id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public String getPictureUrl() {
        return pictureUrl;
    }

    public void setPictureUrl(String pictureUrl) {
        this.pictureUrl = pictureUrl;
    }

    public int getIntId() {
        return intId;
    }

    public void setIntId(int intId) {
        this.intId = intId;
    }
}
