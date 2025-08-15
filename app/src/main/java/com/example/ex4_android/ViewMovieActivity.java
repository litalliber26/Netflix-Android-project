package com.example.ex4_android;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.TextAppearanceInfo;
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

import com.example.ex4_android.api.MoviesAPI;
import com.example.ex4_android.api.WebServiceAPI;
import com.example.ex4_android.entities.Movie;
import com.example.ex4_android.adapters.MoviesAdapter;
import com.example.ex4_android.viewModels.MovieViewModel;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ViewMovieActivity extends AppCompatActivity {

    private EditText searchBar;
    private ImageButton searchButton;
    private RecyclerView movieRecyclerView;
    private TextView noMovieMessage;
    private MoviesAdapter movieAdapter;
    private List<Movie> movieList = new ArrayList<>();
    private Button themeToggleButton;
    private RelativeLayout mainLayout;
    private boolean isDarkMode;
    private static final String PREFS_NAME = "ThemePrefs";
    private static final String KEY_IS_DARK_MODE = "isDarkMode";
    private TextView titleText;
    private MovieViewModel movieViewModel;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_movie);

        searchBar = findViewById(R.id.searchBar);
        searchButton = findViewById(R.id.searchButton);
        movieRecyclerView = findViewById(R.id.moviesRecyclerView);
        noMovieMessage = findViewById(R.id.noMoviesMessage);
        themeToggleButton = findViewById(R.id.themeToggleButton);
        mainLayout = findViewById(R.id.mainLayout);
        titleText = findViewById(R.id.titleText);

        movieRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        movieViewModel = new ViewModelProvider(this).get(MovieViewModel.class);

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

        searchButton.setOnClickListener(v -> performSearch());
    }

    private void performSearch() {
        String movieId = searchBar.getText().toString().trim();

        if (movieId.isEmpty()) {
            Toast.makeText(this, "Please enter a movie ID", Toast.LENGTH_SHORT).show();
            return;
        }

        fetchMovie(movieId);
    }

    private void fetchMovie(String movieId) {
        movieViewModel.getMovieById(movieId, new MoviesAPI.MovieCallback() {
            @Override
            public void onSuccess(Movie movie) {
                runOnUiThread(() -> displayMovie(movie)); // Ensure UI update on main thread
            }

            @Override
            public void onError(Throwable t) {
                runOnUiThread(() -> { // Ensure UI update on main thread
                    movieRecyclerView.setVisibility(View.GONE);
                    noMovieMessage.setVisibility(View.VISIBLE);
                    Toast.makeText(ViewMovieActivity.this, "Error fetching movie", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void displayMovie(Movie movie) {
        movieList.clear();
        movieList.add(movie);
        if (movieAdapter == null) {
            movieAdapter = new MoviesAdapter(this, movieList, selectedMovie -> {
                Log.d("Movie Clicked", "Clicked on: " + selectedMovie.getName());
            });
            movieRecyclerView.setAdapter(movieAdapter);
        } else {
            movieAdapter.updateMovies(movieList);
        }

        movieRecyclerView.setVisibility(View.VISIBLE);
        noMovieMessage.setVisibility(View.GONE);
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
        noMovieMessage.setTextColor(getResources().getColor(android.R.color.white));
        titleText.setTextColor(getResources().getColor(android.R.color.white));
    }

    private void applyLightTheme() {
        mainLayout.setBackgroundColor(getResources().getColor(android.R.color.white));
        themeToggleButton.setText("Dark Mode");
        themeToggleButton.setTextColor(getResources().getColor(android.R.color.white));
        themeToggleButton.setBackgroundTintList(getResources().getColorStateList(android.R.color.black));

        searchBar.setTextColor(getResources().getColor(android.R.color.black));
        searchBar.setHintTextColor(getResources().getColor(android.R.color.holo_red_light));
        noMovieMessage.setTextColor(getResources().getColor(android.R.color.black));
        titleText.setTextColor(getResources().getColor(android.R.color.black));
    }
}