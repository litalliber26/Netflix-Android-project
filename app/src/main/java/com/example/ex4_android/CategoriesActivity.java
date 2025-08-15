package com.example.ex4_android;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.RelativeLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.os.Bundle;
import android.util.Log;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ex4_android.adapters.CategoryAdapter;
import com.example.ex4_android.api.MoviesAPI;
import com.example.ex4_android.api.WebServiceAPI;
import com.example.ex4_android.entities.Movie;
import com.example.ex4_android.utils.GlobalToken;
import com.example.ex4_android.utils.ListUtils;
import com.example.ex4_android.viewModels.MovieViewModel;
import com.google.gson.Gson;
import com.google.gson.JsonObject;


import java.util.ArrayList;
import java.util.List;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class CategoriesActivity extends AppCompatActivity {


    private RecyclerView categoriesRecyclerView;
    private CategoryAdapter categoryAdapter;
    private List<String> categoryNames = new ArrayList<>();
    private List<List<Movie>> categoryMovies = new ArrayList<>();
    private MovieViewModel movieViewModel;
    private Button themeToggleButton;
    private RelativeLayout mainLayout;
    private boolean isDarkMode;
    private static final String PREFS_NAME = "ThemePrefs";
    private static final String KEY_IS_DARK_MODE = "isDarkMode";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_categories);


        // Initialize RecyclerView
        categoriesRecyclerView = findViewById(R.id.categoriesRecyclerView);
        categoriesRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize adapter
        categoryAdapter = new CategoryAdapter(this, categoryNames, categoryMovies,true);
        categoriesRecyclerView.setAdapter(categoryAdapter);

        themeToggleButton = findViewById(R.id.themeToggleButton);
        mainLayout = findViewById(R.id.mainLayout);

        // Load saved theme preference
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        isDarkMode = prefs.getBoolean(KEY_IS_DARK_MODE, true);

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
        movieViewModel = new ViewModelProvider(this).get(MovieViewModel.class);
        movieViewModel.getAllMoviesByCategoryListData().observe(this, moviesByCategories -> {
            ListUtils.mergeListsWithoutDuplicates(categoryNames, moviesByCategories.getCategoryNames());
            ListUtils.mergeListsWithoutDuplicates(categoryMovies, moviesByCategories.getMovies());
            categoryAdapter.notifyDataSetChanged(); // Update UI
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.moviesByCategoriesLabel), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        movieViewModel.refreshMoviesByCategories("true");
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
    }

    private void applyLightTheme() {
        mainLayout.setBackgroundColor(getResources().getColor(android.R.color.white));
        themeToggleButton.setText("Dark Mode");
        themeToggleButton.setTextColor(getResources().getColor(android.R.color.white));
        themeToggleButton.setBackgroundTintList(getResources().getColorStateList(android.R.color.black));
    }
}