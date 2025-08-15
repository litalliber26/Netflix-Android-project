package com.example.ex4_android.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverter;
import androidx.room.TypeConverters;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Entity
public class User implements Serializable {

    private String _id;
    private String name;
    @PrimaryKey
    @NonNull
    private String username;

    private String password;
    private String photo;

    private String phone;

    private int intId;

    private String role;
    @TypeConverters(WatchedMovieConverter.class)
    private List<Integer> watchedMovies;

    public User(String _id, String firstName, String lastName, String username, String password,
                String phone, String image, int intId, String role, List<Integer> watchedMovies) {
        this._id = _id; // Remove the random ID generation logic
        this.name = firstName + " " + lastName;
        this.username = username;
        this.password = password;
        this.phone = phone;
        this.photo = image;
        this.intId = intId;
        this.role = role;
        this.watchedMovies = watchedMovies;
    }

    // Add an empty constructor
    public User() {}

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

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public int getIntId() {
        return intId;
    }

    public void setIntId(int intId) {
        this.intId = intId;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public List<Integer> getWatchedMovies() {
        return watchedMovies;
    }

    public void setWatchedMovies(List<Integer> watchedMovies) {
        this.watchedMovies = watchedMovies;
    }


    // Converter class to handle List<String> to String and vice versa
    public static class WatchedMovieConverter {
        @TypeConverter
        public static String fromWatchedMovies(List<Integer> watchedMovies) {
            return (watchedMovies == null || watchedMovies.isEmpty()) ? ""
                    : watchedMovies.stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(","));
        }

        @TypeConverter
        public static List<Integer> toWatchedMovies(String data) {
            if (data == null || data.trim().isEmpty()) {
                return new ArrayList<>(); // Return an empty list instead of null
            }
            return Arrays.stream(data.split(","))
                    .map(Integer::parseInt)
                    .collect(Collectors.toList());
        }
    }
}



