package com.example.ex4_android.api;

import android.util.Log;

import com.example.ex4_android.NetflixApplication;
import com.example.ex4_android.R;
import com.example.ex4_android.entities.Category;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class CategoriesAPI {
    private static  WebServiceAPI webServiceAPI;

    private static Retrofit retrofit = null;

    public CategoriesAPI() {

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

    public void getCategoryById(String categoryId, CategoryCallback categoryCallback) {
        Call<Category> call = webServiceAPI.getCategory(categoryId);

        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<Category> call, Response<Category> response) {
                if (response.isSuccessful() && response.body() != null) {
                    categoryCallback.onSuccess(response.body());
                } else {
                    categoryCallback.onError(new Exception("Failed to get category by id."));
                    Log.e("API_ERROR", "Response failed: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<Category> call, Throwable t) {
                categoryCallback.onError(t);
                Log.e("API_ERROR", "Error: " + t.getMessage());
            }
        });
    }

    public void getAllCategories(GetCategoriesCallback categoryCallback) {
        Call<List<Category>> call = webServiceAPI.getCategories();

        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<Category>> call, Response<List<Category>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    categoryCallback.onSuccess(response.body());
                } else {
                    categoryCallback.onError(new Exception("Failed to get categories."));
                    Log.e("API_ERROR", "Response failed: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<List<Category>> call, Throwable t) {
                categoryCallback.onError(t);
                Log.e("API_ERROR", "Error: " + t.getMessage());
            }
        });
    }

public void createCategory(Category category, String token, CategoryCallback callback) {
        Call<Category> call = webServiceAPI.createCategory(category, "Bearer " + token);

        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<Category> call, Response<Category> response) {
                Log.d("CreateCategory", "Response code: " + response.code());
                Log.d("CreateCategory", "Response message: " + response.message());
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    try {
                        Log.e("CreateCategory", "Upload failed: " + response.errorBody().string());
                    } catch (IOException e) {
                        Log.e("CreateCategory", "Failed to read error body", e);
                    }
                    callback.onError(new Throwable(response.message()));
                }
            }

            @Override
            public void onFailure(Call<Category> call, Throwable t) {
                Log.e("CreateCategory", "Failure: " + t.getMessage(), t);
                callback.onError(t);
            }
        });
    }

    public void updateCategory(Category category, String token, CategoryCallback callback) {
        Call<Category> call = webServiceAPI.updateCategory(category.get_id(), "Bearer " + token, category);
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<Category> call, Response<Category> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError(new Throwable("Failed to update category"));
                }
            }

            @Override
            public void onFailure(Call<Category> call, Throwable t) {
                callback.onError(t);
            }
        });
    }

    public void deleteCategory(String categoryId, String token, CategoryDeleteCallback callback) {
        Call<Void> call = webServiceAPI.deleteCategory(categoryId, "Bearer " + token);
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess();
                } else {
                    Log.e("CategoriesApi", "Failed to delete category: " + response.message());
                    callback.onError(new Throwable("Failed to delete category: " + response.message()));
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Log.e("CategoriesApi", "Error during category deletion", t);
                callback.onError(t);
            }
        });
    }
    
    public interface CategoryCallback {
        void onSuccess(Category category);
        void onError(Throwable t);
    }
    public interface GetCategoriesCallback {
        void onSuccess(List<Category> categories);
        void onError(Throwable t);
    }
    public interface CategoryDeleteCallback {
        void onSuccess();
        void onError(Throwable t);
    }


}
