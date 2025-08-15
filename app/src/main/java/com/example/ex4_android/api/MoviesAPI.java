package com.example.ex4_android.api;

import android.util.Log;
import com.example.ex4_android.NetflixApplication;
import com.example.ex4_android.R;
import com.example.ex4_android.entities.Movie;
import com.example.ex4_android.models.CreateMovieRequest;
import com.example.ex4_android.models.UpdateMovieRequest;
import com.example.ex4_android.models.VideoUploadResult;
import com.example.ex4_android.utils.GlobalToken;
import com.example.ex4_android.viewModels.MovieViewModel;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MoviesAPI {
    private static  WebServiceAPI webServiceAPI;
    private static final String TAG = "MoviesApi";
    private static Retrofit retrofit = null;

    public MoviesAPI() {

        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        // Configure OkHttpClient with longer timeouts
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .addInterceptor(new HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
                .readTimeout(120, TimeUnit.SECONDS)
                .connectTimeout(120, TimeUnit.SECONDS)
                .writeTimeout(120, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .addInterceptor(chain -> {
                    Request request = chain.request();
                    okhttp3.Response response = null;
                    int tryCount = 0;
                    while (response == null && tryCount < 3) {
                        try {
                            response = chain.proceed(request);
                        } catch (Exception e) {
                            tryCount++;
                            if (tryCount >= 3) throw e;  // Fail after 3 tries
                        }
                    }
                    return response;
                })
                .protocols(Collections.singletonList(Protocol.HTTP_1_1))
                .build();
        retrofit = new Retrofit.Builder()
                .baseUrl(NetflixApplication.context.getString(R.string.BaseUrl))
                .addConverterFactory(GsonConverterFactory.create())
                .client(okHttpClient)
                .build();
        webServiceAPI = retrofit.create(WebServiceAPI.class);
    }

    public void searchMovies(String query, final GetMoviesCallback callback) {
        Call<List<Movie>> call = webServiceAPI.searchMovies(query);
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<Movie>> call, Response<List<Movie>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError(new Exception("No movies found."));
                }
            }

            @Override
            public void onFailure(Call<List<Movie>> call, Throwable t) {
                Log.e(TAG, "API Request Failed: " + t.getMessage());
                callback.onError(t);
            }
        });
    }

    public void getRecommendedMovies(String movieId, final GetMoviesCallback callback) {
        Call<List<Movie>> call = webServiceAPI.getMovieRecommendations(movieId, "Bearer " + GlobalToken.token);
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<Movie>> call, Response<List<Movie>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError(new Exception("No recommended movies found."));
                }
            }

            @Override
            public void onFailure(Call<List<Movie>> call, Throwable t) {
                Log.e(TAG, "API Request Failed: " + t.getMessage());
                callback.onError(t);
            }
        });
    }

    public void getMovieById(String movieId, MovieCallback movieCallback) {
        Call<Movie> call = webServiceAPI.getMovie(movieId);

        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<Movie> call, Response<Movie> response) {
                if (response.isSuccessful() && response.body() != null) {
                    movieCallback.onSuccess(response.body());
                } else {
                    movieCallback.onError(new Exception("Failed to get movie by id."));
                    Log.e("API_ERROR", "Response failed: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<Movie> call, Throwable t) {
                movieCallback.onError(t);
                Log.e("API_ERROR", "Error: " + t.getMessage());
            }
        });
    }

    public void getMoviesByCategory(String all, final MoviesByCategoriesCallback callback) {
        Call<JsonObject> call = webServiceAPI.getMoviesByCategory(all, "Bearer " + GlobalToken.token);
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                List<String> categoryNames = new ArrayList<>();
                List<List<Movie>> categoryMovies = new ArrayList<>();

                if (response.isSuccessful() && response.body() != null) {
                    JsonObject jsonObject = response.body();
                    for (String key : jsonObject.keySet()) {
                        categoryNames.add(key); // Add category name
                        List<Movie> movies = new ArrayList<>(); // Parse movies
                        jsonObject.getAsJsonArray(key).forEach(movieJson -> {
                            movies.add(new Gson().fromJson(movieJson, Movie.class));
                        });
                        categoryMovies.add(movies);
                    }
                    callback.onSuccess(categoryMovies, categoryNames);
                } else {
                    Log.e("getMoviesByCategory", "API Response Error: " + response.message());
                    callback.onError(new Throwable(response.message()));
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                Log.e("getMoviesByCategory", "onFailure called. URL: " + call.request().url() + " Error: " + t.getMessage(), t);
                callback.onError(t);
            }
        });
    }

public void createMovie(CreateMovieRequest movieRequest, MultipartBody.Part file, MultipartBody.Part photo, String token, MovieViewModel.VideoUploadCallback callback) {
        RequestBody namePart = RequestBody.create(MediaType.parse("text/plain"), movieRequest.getName());
        RequestBody categoryPart = RequestBody.create(MediaType.parse("text/plain"), movieRequest.getCategory());

        Call<Movie> call = webServiceAPI.createMovie(file, photo, namePart, categoryPart, "Bearer " + token);

        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<Movie> call, Response<Movie> response) {
                Log.d("VideoUpload", "Response code: " + response.code());
                Log.d("VideoUpload", "Response message: " + response.message());
                if (response.isSuccessful()) {
                    callback.onSuccess(new VideoUploadResult(response.body()));
                } else {
                    try {
                        Log.e("CreateMovie", "Upload failed: " + response.errorBody().string());
                    } catch (IOException e) {
                        Log.e("CreateMovie", "Failed to read error body", e);
                    }
                    callback.onError(new Throwable(response.message()));
                }
            }

            @Override
            public void onFailure(Call<Movie> call, Throwable t) {
                Log.e("CreateMovie", "Failure: " + t.getMessage(), t);
                callback.onError(t);
            }
        });
    }
    public void updateMovie(String videoId, String token, UpdateMovieRequest updateMovieRequest, MovieCallback callback) {
        Call<Movie> call = webServiceAPI.updateMovie(videoId, "Bearer " + token, updateMovieRequest);
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<Movie> call, Response<Movie> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError(new Throwable("Failed to update video"));
                }
            }

            @Override
            public void onFailure(Call<Movie> call, Throwable t) {
                callback.onError(t);
            }
        });
    }

    public void deleteMovieFromServer(String videoId, String token, MovieDeleteCallback callback) {
        Call<Void> call = webServiceAPI.deleteMovie(videoId, "Bearer " + token);
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess();
                } else {
                    Log.e("MoviesApi", "Failed to delete movie: " + response.message());
                    callback.onError(new Throwable("Failed to delete movie: " + response.message()));
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Log.e("MoviesApi", "Error during movie deletion", t);
                callback.onError(t);
            }
        });
    }

    public interface GetMoviesCallback {
        void onSuccess(List<Movie> movies);
        void onError(Throwable t);
    }

    public interface MovieCallback {
        void onSuccess(Movie videoItem);
        void onError(Throwable t);
    }

    public interface MoviesByCategoriesCallback {
        void onSuccess(List<List<Movie>> movies, List<String> categoryNames);
        void onError(Throwable t);
    }

    public interface MovieDeleteCallback {
        void onSuccess();
        void onError(Throwable t);
    }


}
