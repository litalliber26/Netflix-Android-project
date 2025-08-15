package com.example.ex4_android.models;

public class UpdateMovieRequest {
    private String name;
    private String category;

    public UpdateMovieRequest(String name, String category) {
        this.name = name;
        this.category = category;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }
}
