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

import com.example.ex4_android.adapters.MoviesAdapter;
import com.example.ex4_android.api.MoviesAPI;
import com.example.ex4_android.entities.Movie;
import com.example.ex4_android.viewModels.MovieViewModel;

import java.util.ArrayList;
import java.util.List;

public class SearchActivity extends AppCompatActivity {

    private EditText searchBar;
    private ImageButton searchButton;
    private RecyclerView moviesRecyclerView;
    private TextView noMoviesMessage;
    private MoviesAdapter movieAdapter;
    private List<Movie> movieList = new ArrayList<>();
    private MovieViewModel moviesViewModel;
    private Button themeToggleButton;
    private RelativeLayout mainLayout;
    private boolean isDarkMode;
    private static final String PREFS_NAME = "ThemePrefs";
    private static final String KEY_IS_DARK_MODE = "isDarkMode";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        searchBar = findViewById(R.id.searchBar);
        searchButton = findViewById(R.id.searchButton);
        moviesRecyclerView = findViewById(R.id.moviesRecyclerView);
        noMoviesMessage = findViewById(R.id.noMoviesMessage);
        moviesViewModel = new ViewModelProvider(this).get(MovieViewModel.class);
        themeToggleButton = findViewById(R.id.themeToggleButton);
        mainLayout = findViewById(R.id.mainLayout);

        moviesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
//        searchButton.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                String searchText = searchBar.getText().toString().trim();
//                MoviesAPI.searchMovies(searchText, new MoviesAPI.SearchMoviesCallback() {
//                    @Override
//                    public void onSuccess(List<Movie> movies) {
//                        movieList.clear();
//                        if (!movies.isEmpty()) {
//                            movieList.addAll(movies);
//                            moviesRecyclerView.setVisibility(View.VISIBLE);
//                            noMoviesMessage.setVisibility(View.GONE);
//                        } else {
//                            moviesRecyclerView.setVisibility(View.GONE);
//                            noMoviesMessage.setVisibility(View.VISIBLE);
//                        }
//                        movieAdapter.notifyDataSetChanged();
//                    }
//
//                    @Override
//                    public void onError(Throwable t) {
//                        Toast.makeText(SearchActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
//                    }
//                });
//            }
//        });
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

        movieAdapter = new MoviesAdapter(this, movieList, movie -> {
            Log.d("Movie Clicked", "Clicked on: " + movie.getName());
        });

        moviesRecyclerView.setAdapter(movieAdapter);

        searchButton.setOnClickListener(v -> performSearch());
    }

    private void performSearch() {
        String query = searchBar.getText().toString().trim();

        if (query.isEmpty()) {
            Toast.makeText(this, "Please enter a search query", Toast.LENGTH_SHORT).show();
            return;
        }

        moviesViewModel.getSearchMoviesResults(query, new MoviesAPI.GetMoviesCallback() {
            @Override
            public void onSuccess(List<Movie> movies) {
                if (!movies.isEmpty()) {
                    movieList.clear();
                    movieList.addAll(movies);
                    movieAdapter.updateMovies(movies);
                    moviesRecyclerView.setVisibility(View.VISIBLE);
                    noMoviesMessage.setVisibility(View.GONE);
                } else {
                    moviesRecyclerView.setVisibility(View.GONE);
                    noMoviesMessage.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onError(Throwable t) {
                Toast.makeText(SearchActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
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
        noMoviesMessage.setTextColor(getResources().getColor(android.R.color.white));

        updateMovieTextColors(true);
    }

    private void applyLightTheme() {
        mainLayout.setBackgroundColor(getResources().getColor(android.R.color.white));
        themeToggleButton.setText("Dark Mode");
        themeToggleButton.setTextColor(getResources().getColor(android.R.color.white));
        themeToggleButton.setBackgroundTintList(getResources().getColorStateList(android.R.color.black));

        searchBar.setTextColor(getResources().getColor(android.R.color.black));
        searchBar.setHintTextColor(getResources().getColor(android.R.color.holo_red_light));
        noMoviesMessage.setTextColor(getResources().getColor(android.R.color.black));

        updateMovieTextColors(false);
    }
    private void updateMovieTextColors(boolean isDarkMode) {
        for (int i = 0; i < moviesRecyclerView.getChildCount(); i++) {
            View itemView = moviesRecyclerView.getChildAt(i);
            TextView movieTitle = itemView.findViewById(R.id.movieTitle);

            if (movieTitle != null) {
                int textColor = isDarkMode ? android.R.color.white : android.R.color.black;
                movieTitle.setTextColor(getResources().getColor(textColor));
            }
        }
    }



}
