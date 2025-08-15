package com.example.ex4_android;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.ex4_android.adapters.CategoryAdapter;
import com.example.ex4_android.adapters.MoviesAdapter;
import com.example.ex4_android.api.MoviesAPI;
import com.example.ex4_android.entities.Movie;
import com.example.ex4_android.viewModels.MovieViewModel;

import java.util.List;

public class MovieInformationActivity extends AppCompatActivity {

    private Button themeToggleButton, playMovieButton;
    private RelativeLayout mainLayout;
    private TextView movieTitle, movieCategory, noReccomendationsTextView;
    private RecyclerView recommendationsRecyclerView;
    private MoviesAdapter moviesAdapter;
    private MovieViewModel movieViewModel;
    private boolean isDarkMode = true;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_information);

        themeToggleButton = findViewById(R.id.themeToggleButton);
        mainLayout = findViewById(R.id.mainLayout);
        playMovieButton = findViewById(R.id.playMovieButton);
        movieTitle = findViewById(R.id.movieTitle);
        movieCategory = findViewById(R.id.movieCategory);
        noReccomendationsTextView = findViewById(R.id.noRecommendationsText);
        movieViewModel = new ViewModelProvider(this).get(MovieViewModel.class);

        themeToggleButton.setOnClickListener(v -> toggleTheme());

        applyDarkTheme();

        String id = getIntent().getStringExtra("movieId");
        String title = getIntent().getStringExtra("movieTitle");
        String category = getIntent().getStringExtra("movieCategory");
        String imageUrl = getIntent().getStringExtra("movieImageUrl");
        String movieUrl = getIntent().getStringExtra("movieVideoUrl");

        movieTitle.setText(title);
        movieCategory.setText(category);
        Glide.with(this).load(imageUrl).into((ImageView) findViewById(R.id.movieImage));

        playMovieButton.setOnClickListener(v -> {
            Intent intent = new Intent(MovieInformationActivity.this, VideoPlayerActivity.class);
            intent.putExtra("movieId", id);
            intent.putExtra("movieTitle", title);
            intent.putExtra("movieCategory", category);
            intent.putExtra("videoUrl", movieUrl);
            startActivity(intent);
        });



        // Initialize RecyclerView
        recommendationsRecyclerView = findViewById(R.id.recommendationsRecyclerView);
        recommendationsRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        movieViewModel.getRecommendedMoviesResults(id, new MoviesAPI.GetMoviesCallback() {
            @Override
            public void onSuccess(List<Movie> movies) {
                if (movies != null && !movies.isEmpty()) {
                    moviesAdapter = new MoviesAdapter(MovieInformationActivity.this, movies, movie -> {
                        Intent intent = new Intent(MovieInformationActivity.this, MovieInformationActivity.class);
                        intent.putExtra("movieId", movie.get_id());
                        intent.putExtra("movieTitle", movie.getName());
                        intent.putExtra("movieCategory", movie.getCategory());
                        intent.putExtra("movieImageUrl", movie.getPictureUrl());
                        intent.putExtra("movieVideoUrl", movie.getVideoUrl());
                        startActivity(intent);
                    });
                    recommendationsRecyclerView.setAdapter(moviesAdapter);

                    // Show RecyclerView and hide error message
                    recommendationsRecyclerView.setVisibility(View.VISIBLE);
                    noReccomendationsTextView.setVisibility(View.GONE);
            }
            }

            @Override
            public void onError(Throwable t) {
                noReccomendationsTextView.setText(R.string.no_recommended_movies_text);
                noReccomendationsTextView.setVisibility(View.VISIBLE);
                recommendationsRecyclerView.setVisibility(View.GONE);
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

        playMovieButton.setTextColor(getResources().getColor(android.R.color.black));
        playMovieButton.setBackgroundTintList(getResources().getColorStateList(android.R.color.white));

        movieTitle.setTextColor(getResources().getColor(android.R.color.white));
        movieCategory.setTextColor(getResources().getColor(android.R.color.white));
    }

    private void applyLightTheme() {
        mainLayout.setBackgroundColor(getResources().getColor(android.R.color.white));
        themeToggleButton.setText("Dark Mode");
        themeToggleButton.setTextColor(getResources().getColor(android.R.color.white));
        themeToggleButton.setBackgroundTintList(getResources().getColorStateList(android.R.color.black));

        playMovieButton.setTextColor(getResources().getColor(android.R.color.white));
        playMovieButton.setBackgroundTintList(getResources().getColorStateList(android.R.color.black));

        movieTitle.setTextColor(getResources().getColor(android.R.color.black));
        movieCategory.setTextColor(getResources().getColor(android.R.color.black));
    }
}
