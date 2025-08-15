package com.example.ex4_android;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ex4_android.api.CategoriesAPI;
import com.example.ex4_android.api.WebServiceAPI;
import com.example.ex4_android.entities.Category;
import com.example.ex4_android.adapters.CategoryAdapter;
import com.example.ex4_android.viewModels.CategoryViewModel;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import java.util.ArrayList;
import java.util.List;

public class ViewAllCategoriesActivity extends AppCompatActivity {

    private Button themeToggleButton;
    private RelativeLayout mainLayout;
    private TextView titleText;
    private boolean isDarkMode = true;
    private RecyclerView categoriesRecyclerView;
    private CategoryViewModel categoryViewModel;
    private CategoryAdapter categoryAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_all_categories);

        themeToggleButton = findViewById(R.id.themeToggleButton);
        mainLayout = findViewById(R.id.mainLayout);
        titleText = findViewById(R.id.titleText);
        categoriesRecyclerView = findViewById(R.id.categoriesRecyclerView);
        categoriesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        categoryViewModel = new ViewModelProvider(this).get(CategoryViewModel.class);

        applyDarkTheme();

        themeToggleButton.setOnClickListener(v -> toggleTheme());

        fetchCategories();
    }

    private void fetchCategories() {
        categoryViewModel.getAllCategories(new CategoriesAPI.GetCategoriesCallback() {
            @Override
            public void onSuccess(List<Category> categories) {
                runOnUiThread(() -> {
                    displayCategories(categories);
                });
            }

            @Override
            public void onError(Throwable t) {
                Log.e("API_ERROR", "Error On Fetching Categories: " + t.getMessage());
            }
        });
    }

    private void displayCategories(List<Category> categories) {
        List<String> categoryNames = new ArrayList<>();
        for (Category category : categories) {
            categoryNames.add(category.getName());
        }
        categoryAdapter = new CategoryAdapter(this, categoryNames, new ArrayList<>(),false);
        categoriesRecyclerView.setAdapter(categoryAdapter);
    }

    private void toggleTheme() {
        if (isDarkMode) {
            applyLightTheme();
        } else {
            applyDarkTheme();
        }
        isDarkMode = !isDarkMode;
    }

    private void applyDarkTheme() {
        mainLayout.setBackgroundColor(getResources().getColor(android.R.color.black));
        themeToggleButton.setText("Light Mode");
        themeToggleButton.setBackgroundColor(getResources().getColor(android.R.color.white));
        themeToggleButton.setTextColor(getResources().getColor(android.R.color.black));
        titleText.setTextColor(getResources().getColor(android.R.color.white));
    }

    private void applyLightTheme() {
        mainLayout.setBackgroundColor(getResources().getColor(android.R.color.white));
        themeToggleButton.setText("Dark Mode");
        themeToggleButton.setBackgroundColor(getResources().getColor(android.R.color.black));
        themeToggleButton.setTextColor(getResources().getColor(android.R.color.white));
        titleText.setTextColor(getResources().getColor(android.R.color.black));
    }
}
