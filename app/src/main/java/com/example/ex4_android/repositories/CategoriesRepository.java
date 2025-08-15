package com.example.ex4_android.repositories;

import android.content.Context;

import com.example.ex4_android.api.CategoriesAPI;
import com.example.ex4_android.api.MoviesAPI;
import com.example.ex4_android.entities.Category;
import com.example.ex4_android.entities.Movie;
import com.example.ex4_android.models.UpdateMovieRequest;

public class CategoriesRepository {
    private CategoriesAPI categoriesAPI;
    private Context context;

    public CategoriesRepository(Context context) {
        categoriesAPI = new CategoriesAPI();
        this.context = context;
    }

    public void getCategoryById(String categoryId, CategoriesAPI.CategoryCallback callback) {
        categoriesAPI.getCategoryById(categoryId, callback);
    }

    public void deleteCategory(String categoryId, String token, CategoriesAPI.CategoryDeleteCallback callback) {
        categoriesAPI.deleteCategory(categoryId, token, callback);
    }

    public void updateCategory(Category category, String token, CategoriesAPI.CategoryCallback callback) {
        categoriesAPI.updateCategory(category, token, callback);
    }

    public void createCategory(Category category, String token, CategoriesAPI.CategoryCallback callback) {
        categoriesAPI.createCategory(category, token, callback);
    }

    public void getAllCategories(CategoriesAPI.GetCategoriesCallback callback) {
        categoriesAPI.getAllCategories(callback);
    }
}
