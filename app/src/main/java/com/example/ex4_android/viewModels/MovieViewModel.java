package com.example.ex4_android.viewModels;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;
import com.example.ex4_android.api.MoviesAPI;
import com.example.ex4_android.entities.Movie;
import com.example.ex4_android.models.CreateMovieRequest;
import com.example.ex4_android.models.MoviesByCategoryContainer;
import com.example.ex4_android.models.UpdateMovieRequest;
import com.example.ex4_android.models.VideoUploadResult;
import com.example.ex4_android.repositories.MoviesRepository;
import java.io.File;
import java.util.List;

public class MovieViewModel extends AndroidViewModel {
    private MoviesRepository moviesRepository;
    private MutableLiveData<MoviesByCategoryContainer> moviesByCategoryListData;
    private MutableLiveData<MoviesByCategoryContainer> allMoviesByCategoryListData;

    public MovieViewModel(Application application) {
        super(application);
        moviesRepository = new MoviesRepository(application);
        moviesByCategoryListData = moviesRepository.getMoviesByCategoryListData();
        allMoviesByCategoryListData = moviesRepository.getAllMoviesByCategoryListData();
    }

    public MutableLiveData<MoviesByCategoryContainer> getMoviesByCategoryListData() {
        return moviesByCategoryListData;
    }

    public MutableLiveData<MoviesByCategoryContainer> getAllMoviesByCategoryListData() {
        return allMoviesByCategoryListData;
    }

    public void getSearchMoviesResults (String query, MoviesAPI.GetMoviesCallback callback){
        moviesRepository.getSearchMoviesResults(query, callback);
    }

    public void getRecommendedMoviesResults (String movieId, MoviesAPI.GetMoviesCallback callback){
        moviesRepository.getRecommendedMoviesResults(movieId, callback);
    }

    public void getMovieById(String movieId, MoviesAPI.MovieCallback callback) {
        moviesRepository.getMovieById(movieId, callback);
    }

    public void uploadVideo(CreateMovieRequest videoItem, File videoFile, File thumbnailFile, String token, VideoUploadCallback callback) {
        moviesRepository.uploadVideo(videoItem, videoFile, thumbnailFile, token, new VideoUploadCallback() {
            @Override
            public void onSuccess(VideoUploadResult result) {
                fetchMoviesByCategories("false", new MoviesAPI.MoviesByCategoriesCallback() {
                    @Override
                    public void onSuccess(List<List<Movie>> movies, List<String> categoryNames) {
                        result.setRefreshCategoryMoviesSucceeded(true);
                        callback.onSuccess(result);
                    }

                    @Override
                    public void onError(Throwable t) {
                        result.setRefreshCategoryMoviesSucceeded(false);
                        result.setRefreshCategoryMoviesError(t);
                        callback.onSuccess(result);
                    }
                });
            }

            @Override
            public void onError(Throwable t) {
                callback.onError(t);
            }
        });
    }

    public void fetchMoviesByCategories(String all, MoviesAPI.MoviesByCategoriesCallback callback) {
        moviesRepository.fetchMoviesByCategories(all, new MoviesAPI.MoviesByCategoriesCallback() {
            @Override
            public void onSuccess(List<List<Movie>> movies, List<String> categoryNames) {
                MoviesByCategoryContainer container = new MoviesByCategoryContainer(movies, categoryNames);
                if (all.equals("true")) {
                    allMoviesByCategoryListData.postValue(container);
                }
                else {
                    moviesByCategoryListData.postValue(container);
                }
                callback.onSuccess(movies, categoryNames);
            }

            @Override
            public void onError(Throwable t) {
                callback.onError(t);
            }
        });
    }

    public void refreshMoviesByCategories(String all) {
        fetchMoviesByCategories(all, new MoviesAPI.MoviesByCategoriesCallback() {
            @Override
            public void onSuccess(List<List<Movie>> movies, List<String> categoryNames) {
                // LiveData will be updated automatically
            }

            @Override
            public void onError(Throwable t) {
                // Handle error if needed
            }
        });
    }

    public void deleteMovie(String movieId, String token, MovieDeleteCallback callback) {
        moviesRepository.deleteMovie(movieId, token, new MoviesRepository.MovieDeleteCallback() {
            @Override
            public void onSuccess() {
                callback.onSuccess();
            }

            @Override
            public void onError(Throwable t) {
                callback.onError(t);
            }
        });
    }

    public void updateMovie(String movieId, String token, UpdateMovieRequest updateMovieRequest, MovieUpdateCallback callback) {
        moviesRepository.updateMovie(movieId, token, updateMovieRequest, new MoviesRepository.MovieCallback() {
            @Override
            public void onSuccess(Movie updatedMovie) {
                // Notify the callback that the update was successful
                callback.onSuccess();
            }

            @Override
            public void onError(Throwable t) {
                callback.onError(t);
            }
        });
    }

    public interface VideoUploadCallback {
        void onSuccess(VideoUploadResult result);
        void onError(Throwable t);
    }

    public interface MovieDeleteCallback {
        void onSuccess();
        void onError(Throwable t);
    }

    public interface MovieUpdateCallback {
        void onSuccess();
        void onError(Throwable t);
    }
}