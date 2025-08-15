package com.example.ex4_android;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ex4_android.api.CategoriesAPI;
import com.example.ex4_android.api.WebServiceAPI;
import com.example.ex4_android.entities.Category;
import com.example.ex4_android.viewModels.CategoryViewModel;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ViewCategoryActivity extends AppCompatActivity {

    private EditText searchBar;
    private ImageButton searchButton;
    private RecyclerView categoryRecyclerView;
    private TextView noCategoryMessage, categoryName, titleText;
    private Button themeToggleButton;
    private RelativeLayout mainLayout;
    private CategoryViewModel categoryViewModel;
    private boolean isDarkMode;
    private static final String PREFS_NAME = "ThemePrefs";
    private static final String KEY_IS_DARK_MODE = "isDarkMode";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_category);

        searchBar = findViewById(R.id.searchBar);
        searchButton = findViewById(R.id.searchButton);
        categoryRecyclerView = findViewById(R.id.moviesRecyclerView);
        noCategoryMessage = findViewById(R.id.noMoviesMessage);
        themeToggleButton = findViewById(R.id.themeToggleButton);
        mainLayout = findViewById(R.id.mainLayout);
        titleText = findViewById(R.id.titleText);

        categoryRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        categoryName = new TextView(this);
        categoryName.setTextSize(18);
        categoryName.setTextColor(getResources().getColor(android.R.color.holo_red_light));
        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.WRAP_CONTENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT
        );
        params.addRule(RelativeLayout.BELOW, R.id.searchBarLayout);
        params.setMargins(16, 16, 16, 16);
        categoryName.setLayoutParams(params);
        mainLayout.addView(categoryName);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        isDarkMode = prefs.getBoolean(KEY_IS_DARK_MODE, true);
        categoryViewModel = new ViewModelProvider(this).get(CategoryViewModel.class);

        if (isDarkMode) {
            applyDarkTheme();
        } else {
            applyLightTheme();
        }

        themeToggleButton.setOnClickListener(v -> {
            toggleTheme();
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean(KEY_IS_DARK_MODE, isDarkMode);
            editor.apply();
        });

        searchButton.setOnClickListener(v -> performSearch());
    }

    private void performSearch() {
        String categoryId = searchBar.getText().toString().trim();

        if (categoryId.isEmpty()) {
            Toast.makeText(this, "Please enter a category ID", Toast.LENGTH_SHORT).show();
            return;
        }

        fetchCategory(categoryId);
    }

    private void fetchCategory(String categoryId) {
        categoryViewModel.getCategoryById(categoryId, new CategoriesAPI.CategoryCallback() {
            @Override
            public void onSuccess(Category category) {
                runOnUiThread(() -> {
                    displayCategory(category);
                });
            }

            @Override
            public void onError(Throwable t) {
                runOnUiThread(() -> {
                    Toast.makeText(ViewCategoryActivity.this, "Error fetching category", Toast.LENGTH_SHORT).show();
                    categoryRecyclerView.setVisibility(View.GONE);
                    noCategoryMessage.setVisibility(View.VISIBLE);
                });
            }
        });
    }

    private void displayCategory(Category category) {
        noCategoryMessage.setVisibility(View.GONE);
        categoryRecyclerView.setVisibility(View.VISIBLE);
        categoryName.setText("Category: " + category.getName());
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
        themeToggleButton.setTextColor(getResources().getColor(android.R.color.black));
        themeToggleButton.setBackgroundTintList(getResources().getColorStateList(android.R.color.white));

        searchBar.setTextColor(getResources().getColor(android.R.color.white));
        searchBar.setHintTextColor(getResources().getColor(android.R.color.darker_gray));
        noCategoryMessage.setTextColor(getResources().getColor(android.R.color.white));
        titleText.setTextColor(getResources().getColor(android.R.color.white));
    }

    private void applyLightTheme() {
        mainLayout.setBackgroundColor(getResources().getColor(android.R.color.white));
        themeToggleButton.setText("Dark Mode");
        themeToggleButton.setTextColor(getResources().getColor(android.R.color.white));
        themeToggleButton.setBackgroundTintList(getResources().getColorStateList(android.R.color.black));

        searchBar.setTextColor(getResources().getColor(android.R.color.black));
        searchBar.setHintTextColor(getResources().getColor(android.R.color.holo_red_light));
        noCategoryMessage.setTextColor(getResources().getColor(android.R.color.black));
        titleText.setTextColor(getResources().getColor(android.R.color.black));
    }
}
