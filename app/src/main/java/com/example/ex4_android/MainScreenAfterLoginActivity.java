package com.example.ex4_android;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;


import androidx.annotation.OptIn;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.media3.common.MediaItem;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.exoplayer.SimpleExoPlayer;
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import com.example.ex4_android.adapters.CategoryAdapter;
import com.example.ex4_android.api.MoviesAPI;
import com.example.ex4_android.api.WebServiceAPI;
import com.example.ex4_android.entities.User;
import com.example.ex4_android.models.MoviesByCategoryContainer;
import com.example.ex4_android.utils.GlobalToken;
import com.example.ex4_android.utils.ListUtils;
import com.example.ex4_android.viewModels.MovieViewModel;
import com.example.ex4_android.entities.Movie;
import com.google.gson.Gson;
import com.google.gson.JsonObject;


import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;


import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainScreenAfterLoginActivity extends AppCompatActivity {

    private Button homeButton;
    private Button searchButton;
    private Button categoriesButton;
    private Button adminPanelButton;
    private Button themeToggleButton;
    private Button logoutButton;
    private RelativeLayout mainLayout;
    private TextView moviesByCategoriesLabel;
    private TextView welcomeMessage;
    private boolean isDarkMode = true; // Default mode is Dark Mode
    @SuppressLint("UnsafeOptInUsageError")
    private SimpleExoPlayer exoPlayer;
    private PlayerView playerView;
    private MovieViewModel movieViewModel;
    private RecyclerView moviesRecyclerView;
    private RecyclerView categoriesRecyclerView;
    private CategoryAdapter categoryAdapter;
    private List<String> categoryNames = new ArrayList<>();
    private List<List<Movie>> categoryMovies = new ArrayList<>();
    private List<String> movieIds = new ArrayList<>();



    @SuppressLint({"UnsafeOptInUsageError", "MissingInflatedId"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_screen_after_login);
        movieViewModel = new ViewModelProvider(this).get(MovieViewModel.class);

        // Initialize buttons and views
        searchButton = findViewById(R.id.searchButton);
        categoriesButton = findViewById(R.id.categoriesButton);
        adminPanelButton = findViewById(R.id.adminPanelButton);
        themeToggleButton = findViewById(R.id.themeToggleButton);
        logoutButton = findViewById(R.id.logoutButton);
        mainLayout = findViewById(R.id.mainLayout);
        moviesByCategoriesLabel = findViewById(R.id.moviesByCategoriesLabel);
        welcomeMessage = findViewById(R.id.welcomeMessage);
        playerView = findViewById(R.id.player_view);
        moviesByCategoriesLabel = findViewById(R.id.moviesByCategoriesLabel);
        welcomeMessage = findViewById(R.id.welcomeMessage);


        categoriesRecyclerView = findViewById(R.id.categoriesRecyclerView);
        categoriesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        categoryAdapter = new CategoryAdapter(this, categoryNames, categoryMovies,true);
        categoriesRecyclerView.setAdapter(categoryAdapter);


        exoPlayer = new SimpleExoPlayer.Builder(this).build();
        playerView.setPlayer(exoPlayer);

        // Get the username from the Intent (or other source)
        Intent intent = getIntent();
        User user = intent.getSerializableExtra("currentUser", User.class);
        if (user == null) {
            Intent loginIntent = new Intent(MainScreenAfterLoginActivity.this, LoginActivity.class);
            startActivity(loginIntent);
            finish();
            return;
        }
        // Update the welcome message
        welcomeMessage.setText("Hi, " + (user.getUsername().isEmpty() ? "Guest" : user.getUsername())  + " :)");
        if (!Objects.equals(user.getRole(), "Admin")) {
            adminPanelButton.setVisibility(TextView.GONE);
        }
        // Set click listeners
        // Search button
        searchButton.setOnClickListener(v -> {
            Intent intent12 = new Intent(MainScreenAfterLoginActivity.this, SearchActivity.class);
            startActivity(intent12);
        });

        // Categories button
        categoriesButton.setOnClickListener(v -> {
            Intent intent13 = new Intent(MainScreenAfterLoginActivity.this, CategoriesActivity.class);
            startActivity(intent13);
        });

        // Admin panel button
        adminPanelButton.setOnClickListener(v -> {
            Intent intent14 = new Intent(MainScreenAfterLoginActivity.this, AdminActivity.class);
            startActivity(intent14);
        });

        // Theme toggle button
        themeToggleButton.setOnClickListener(v -> {
            // Toggle theme logic (e.g., switch between light and dark mode)
            toggleTheme();
        });

        // Logout button
        logoutButton.setOnClickListener(v -> {
            Intent intent15 = new Intent(MainScreenAfterLoginActivity.this, MainActivity.class);
            startActivity(intent15);
        });

        // Set default theme to dark mode
        applyDarkTheme();

        movieViewModel.getMoviesByCategoryListData().observe(this, this::handleMoviesByCategoriesChange);

    }

    @Override
    protected void onResume() {
        super.onResume();
        movieViewModel.refreshMoviesByCategories("false");
    }

    private void handleMoviesByCategoriesChange(MoviesByCategoryContainer moviesByCategories) {
        ListUtils.mergeListsWithoutDuplicates(categoryNames, moviesByCategories.getCategoryNames());
        ListUtils.mergeListsWithoutDuplicates(categoryMovies, moviesByCategories.getMovies());
        categoryAdapter.notifyDataSetChanged(); // Update UI
        playRandomMovie();
    }

    private void toggleTheme() {
        if (isDarkMode) {
            applyLightTheme();
        } else {
            applyDarkTheme();
        }
        isDarkMode = !isDarkMode; // Toggle the mode
    }

    private void applyDarkTheme() {
        mainLayout.setBackgroundColor(getResources().getColor(android.R.color.black));
        themeToggleButton.setText("Light Mode");
        moviesByCategoriesLabel.setTextColor(getResources().getColor(android.R.color.white));
        welcomeMessage.setTextColor(getResources().getColor(android.R.color.white));
    }

    private void applyLightTheme() {
        mainLayout.setBackgroundColor(getResources().getColor(android.R.color.white));
        themeToggleButton.setText("Dark Mode");
        moviesByCategoriesLabel.setTextColor(getResources().getColor(android.R.color.black));
        welcomeMessage.setTextColor(getResources().getColor(android.R.color.black));
    }

    @OptIn(markerClass = UnstableApi.class)
    private void playRandomMovie() {
        if (!categoryMovies.isEmpty()) {
            List<Movie> randomCategoryMovies = categoryMovies.get(new Random().nextInt(categoryMovies.size()));
            Movie randomMovie = randomCategoryMovies.get(new Random().nextInt(randomCategoryMovies.size()));
            MediaItem mediaItem = MediaItem.fromUri(randomMovie.getVideoUrl());
            exoPlayer.setMediaItem(mediaItem);
            exoPlayer.prepare();
            exoPlayer.play();
        } else {
            Log.e("MainScreen", "No movies available to play.");
        }
    }
}
