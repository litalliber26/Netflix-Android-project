package com.example.ex4_android.api;

import com.example.ex4_android.entities.User;
import com.example.ex4_android.entities.Movie;
import com.example.ex4_android.entities.Category;
import com.example.ex4_android.models.SignInRequest;
import com.example.ex4_android.models.UpdateMovieRequest;
import com.google.gson.JsonObject;
import java.util.List;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface WebServiceAPI {

    @GET("categories/{id}")
    Call<Category> getCategory(@Path("id") String id);

    @GET("categories")
    Call<List<Category>> getCategories();

    @PATCH("categories/{id}")
    Call<Category> updateCategory(@Path("id") String id, @Header("Authorization") String token, @Body Category category);

    @DELETE("categories/{id}")
    Call<Void> deleteCategory(@Path("id") String id, @Header("Authorization") String token);

    @POST("categories")
    Call<Category> createCategory(@Body Category category, @Header("Authorization") String token);

    @GET("users/{id}")
    Call<User> getUser(@Path("id") String id);

    @Multipart
    @POST("users")
    Call<JsonObject> createUser(@Part MultipartBody.Part uploaded_picture,
                                @Part("username") RequestBody username,
                                @Part("name") RequestBody name,
                                @Part("phone") RequestBody phone,
                                @Part("password") RequestBody password);

    @POST("tokens")
    Call<JsonObject> authenticateUser(@Body SignInRequest request);

    @GET("movies/search/{query}")
    Call<List<Movie>> searchMovies(@Path("query") String query);

    @GET("movies/{id}")
    Call<Movie> getMovie(@Path("id") String id);

    @GET("movies")
    Call<JsonObject> getMoviesByCategory(@Query("all")String all, @Header("Authorization") String token);

    @PUT("movies/{id}")
    Call<Movie> updateMovie(@Path("id") String id, @Header("Authorization") String token, @Body UpdateMovieRequest updateMovieRequest);

    @DELETE("movies/{id}")
    Call<Void> deleteMovie(@Path("id") String id, @Header("Authorization") String token);

    @Multipart
    @POST("movies")
    Call<Movie> createMovie(@Part MultipartBody.Part uploaded_movie,
                            @Part MultipartBody.Part uploaded_picture,
                            @Part("name") RequestBody name,
                            @Part("category") RequestBody category,
                            @Header("Authorization") String token);

    @GET("movies/{id}/recommend")
    Call<List<Movie>> getMovieRecommendations(@Path("id") String id, @Header("Authorization") String token);

    @POST("movies/{id}/recommend")
    Call<User> addWatchedMovie(@Path("id") String id, @Header("Authorization") String token);
}
