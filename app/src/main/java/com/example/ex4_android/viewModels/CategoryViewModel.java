package com.example.ex4_android.viewModels;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;

import com.example.ex4_android.api.CategoriesAPI;
import com.example.ex4_android.entities.Category;
import com.example.ex4_android.repositories.CategoriesRepository;

public class CategoryViewModel extends AndroidViewModel {
    private CategoriesRepository categoriesRepository;

    public CategoryViewModel(Application application) {
        super(application);
        categoriesRepository = new CategoriesRepository(application);
    }

    public void getCategoryById(String categoryId, CategoriesAPI.CategoryCallback callback) {
        categoriesRepository.getCategoryById(categoryId, callback);
    }

    public void getAllCategories(CategoriesAPI.GetCategoriesCallback callback) {
        categoriesRepository.getAllCategories(callback);
    }

    public void createCategory(Category category, String token, CategoriesAPI.CategoryCallback callback) {
        categoriesRepository.createCategory(category, token, callback);
    }

    public void updateCategory(Category category, String token, CategoriesAPI.CategoryCallback callback) {
        categoriesRepository.updateCategory(category, token, callback);
    }

    public void deleteCategory(String categoryId, String token, CategoriesAPI.CategoryDeleteCallback callback) {
        categoriesRepository.deleteCategory(categoryId, token, callback);
    }
}
