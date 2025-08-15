package com.example.ex4_android.models;

import com.example.ex4_android.entities.Movie;

import java.util.List;

public class MoviesByCategoryContainer {
    private List<List<Movie>> movies;
    private List<String> categoryNames;

    public MoviesByCategoryContainer(List<List<Movie>> movies, List<String> categoryNames) {
        this.movies = movies;
        this.categoryNames = categoryNames;
    }

    public List<List<Movie>> getMovies() {
        return movies;
    }

    public List<String> getCategoryNames() {
        return categoryNames;
    }
}
