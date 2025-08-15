package com.example.ex4_android.models;

import com.example.ex4_android.entities.Movie;

public class VideoUploadResult {
    private Movie movie;
    private boolean isRefreshCategoryMoviesSucceeded;
    private Throwable refreshCategoryMoviesError;

    public VideoUploadResult(Movie movie) {
        this.movie = movie;
    }

    public Movie getMovie() {
        return movie;
    }

    public void setMovie(Movie movie) {
        this.movie = movie;
    }

    public void setRefreshCategoryMoviesSucceeded(boolean refreshCategoryMoviesSucceeded) {
        isRefreshCategoryMoviesSucceeded = refreshCategoryMoviesSucceeded;
    }

    public Throwable getRefreshCategoryMoviesError() {
        return refreshCategoryMoviesError;
    }

    public void setRefreshCategoryMoviesError(Throwable refreshCategoryMoviesError) {
        this.refreshCategoryMoviesError = refreshCategoryMoviesError;
    }

    public boolean getIsRefreshCategoryMoviesSucceeded() {
        return isRefreshCategoryMoviesSucceeded;
    }
}
