package com.example.ex4_android.repositories;

import android.content.Context;
import android.util.Log;

import androidx.lifecycle.MutableLiveData;

import com.example.ex4_android.api.MoviesAPI;
import com.example.ex4_android.daoes.MovieDao;
import com.example.ex4_android.databases.MoviesDB;
import com.example.ex4_android.entities.Movie;
import com.example.ex4_android.models.CreateMovieRequest;
import com.example.ex4_android.models.MoviesByCategoryContainer;
import com.example.ex4_android.models.UpdateMovieRequest;
import com.example.ex4_android.models.VideoUploadResult;
import com.example.ex4_android.viewModels.MovieViewModel;

import java.io.File;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

public class MoviesRepository {
    private MoviesAPI moviesAPI;
    private MovieDao movieDao;
    private MutableLiveData<MoviesByCategoryContainer> moviesByCategoryListData;
    private MutableLiveData<MoviesByCategoryContainer> allMoviesByCategoryListData;
    private ExecutorService executorService;
    private Context context;

    public MoviesRepository(Context context) {
        moviesAPI = new MoviesAPI();
        moviesByCategoryListData = new MutableLiveData<>();
        allMoviesByCategoryListData = new MutableLiveData<>();
        movieDao = MoviesDB.getInstance(context).movieDao();
        executorService = Executors.newSingleThreadExecutor();
        this.context = context;
    }

    public void getSearchMoviesResults (String query, MoviesAPI.GetMoviesCallback callback){
        moviesAPI.searchMovies(query, callback);
    }

    public void getRecommendedMoviesResults (String movieId, MoviesAPI.GetMoviesCallback callback){
        moviesAPI.getRecommendedMovies(movieId, callback);
    }

    public void fetchMoviesByCategories(String all, MoviesAPI.MoviesByCategoriesCallback callback) {
        moviesAPI.getMoviesByCategory(all, new MoviesAPI.MoviesByCategoriesCallback() {
            @Override
            public void onSuccess(List<List<Movie>> movies, List<String> categoryNames) {
                callback.onSuccess(movies, categoryNames);
            }

            @Override
            public void onError(Throwable t) {
                Log.e("MoviesRepository", t.getMessage());
                callback.onError(t);
            }
        });
    }

    public void getMovieById(String movieId, MoviesAPI.MovieCallback callback) {
        moviesAPI.getMovieById(movieId, new MoviesAPI.MovieCallback() {
            @Override
            public void onSuccess(Movie movieFromServer) {
                executorService.execute(() -> {
                    movieDao.insert(movieFromServer);
                    callback.onSuccess(movieFromServer);
                });
            }

            @Override
            public void onError(Throwable t) {
                executorService.execute(() -> {
                    Movie cachedVideo = movieDao.get(movieId);
                    if (cachedVideo != null) {
                        callback.onSuccess(cachedVideo);
                    } else {
                        callback.onError(t);
                    }
                });
            }
        });
    }

    public MutableLiveData<MoviesByCategoryContainer> getMoviesByCategoryListData() {
        return moviesByCategoryListData;
    }

    public MutableLiveData<MoviesByCategoryContainer> getAllMoviesByCategoryListData() {
        return allMoviesByCategoryListData;
    }
    public void uploadVideo(CreateMovieRequest movieRequest, File videoFile, File photoFile, String token, MovieViewModel.VideoUploadCallback callback) {
        RequestBody videoBody = RequestBody.create(MediaType.parse("video/mp4"), videoFile);
        RequestBody photoBody = RequestBody.create(MediaType.parse("image/jpeg"), photoFile);
        MultipartBody.Part videoPart = MultipartBody.Part.createFormData("uploaded_movie", videoFile.getName(), videoBody);
        MultipartBody.Part photoPart = MultipartBody.Part.createFormData("uploaded_picture", photoFile.getName(), photoBody);
        moviesAPI.createMovie(movieRequest, videoPart, photoPart, token, new MovieViewModel.VideoUploadCallback() {
            @Override
            public void onSuccess(VideoUploadResult result) {
                executorService.execute(() -> {
                    movieDao.insert(result.getMovie());
                });
                callback.onSuccess(result);
            }

            @Override
            public void onError(Throwable t) {
                callback.onError(t);
            }
        });
    }

    public void deleteMovie(String movieId, String token, MovieDeleteCallback callback) {
        moviesAPI.deleteMovieFromServer(movieId, token, new MoviesAPI.MovieDeleteCallback() {
            @Override
            public void onSuccess() {
                executorService.execute(() -> {
                    // Delete the video from Room after successful deletion from the server
                    movieDao.deleteById(movieId);

                    // Notify the callback that the deletion was successful
                    callback.onSuccess();
                });
            }

            @Override
            public void onError(Throwable t) {
                callback.onError(t);
            }
        });
    }

    public interface MovieDeleteCallback {
        void onSuccess();
        void onError(Throwable t);
    }

    public void updateMovie(String videoId, String token, UpdateMovieRequest updateMovieRequest, MovieCallback callback) {
        moviesAPI.updateMovie(videoId, token, updateMovieRequest, new MoviesAPI.MovieCallback() {
            @Override
            public void onSuccess(Movie updatedVideoItem) {
                executorService.execute(() -> {
                    // Update the Room database with the updated data from the server
                    movieDao.update(updatedVideoItem);
                });
                callback.onSuccess(updatedVideoItem);
            }

            @Override
            public void onError(Throwable t) {
                callback.onError(t);
            }
        });
    }

    public interface MovieCallback {
        void onSuccess(Movie videoItem);
        void onError(Throwable t);
    }
}
