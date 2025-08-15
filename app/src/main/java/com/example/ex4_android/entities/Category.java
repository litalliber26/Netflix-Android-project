package com.example.ex4_android.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import org.jetbrains.annotations.NotNull;

import java.io.Serializable;


@Entity
public class Category implements Serializable {

    private String _id;
    @PrimaryKey
    @NotNull
    private String name;
    private boolean promoted;

    public Category(String _id, String name, boolean promoted) {
        this._id = _id; // Remove the random ID generation logic
        this.name = name;
        this.promoted = promoted;
    }

    // Add an empty constructor
    public Category() {}

    public String get_id() {
        return _id;
    }

    public void set_id(String _id) {
        this._id = _id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isPromoted() {
        return promoted;
    }

    public void setPromoted(boolean promoted) {
        this.promoted = promoted;
    }
}



