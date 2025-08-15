package com.example.ex4_android;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.ex4_android.api.WebServiceAPI;
import com.example.ex4_android.entities.Movie;
import com.example.ex4_android.models.UpdateMovieRequest;
import com.example.ex4_android.utils.GlobalToken;
import com.example.ex4_android.viewModels.MovieViewModel;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class UpdateMovieActivity extends AppCompatActivity {

    private Button themeToggleButton, updateMovieButton;
    private RelativeLayout mainLayout;
    private TextView titleText;
    private EditText movieIdInput, movieNameInput, categoryInput;
    private MovieViewModel movieViewModel;
    private boolean isDarkMode = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_movie);

        themeToggleButton = findViewById(R.id.themeToggleButton);
        mainLayout = findViewById(R.id.mainLayout);
        titleText = findViewById(R.id.titleText);
        movieIdInput = findViewById(R.id.movieIdInput);
        movieNameInput = findViewById(R.id.MovieNameInput);
        categoryInput = findViewById(R.id.categoryInput);
        updateMovieButton = findViewById(R.id.updateMovieButton);
        movieViewModel = new ViewModelProvider(this).get(MovieViewModel.class);

        applyDarkTheme();

        themeToggleButton.setOnClickListener(v -> toggleTheme());
        updateMovieButton.setOnClickListener(v -> updateMovie());
    }

    private void updateMovie() {
        String movieId = movieIdInput.getText().toString().trim();
        String movieName = movieNameInput.getText().toString().trim();
        String category = categoryInput.getText().toString().trim();

        if (movieId.isEmpty() || movieName.isEmpty() || category.isEmpty()) {
            Toast.makeText(this, "Please enter movie ID, name, and category", Toast.LENGTH_SHORT).show();
            return;
        }

        String token = GlobalToken.token;

        if (token == null) {
            Toast.makeText(this, "Authentication required", Toast.LENGTH_SHORT).show();
            return;
        }

        movieViewModel.updateMovie(movieId, token, new UpdateMovieRequest(movieName, category), new MovieViewModel.MovieUpdateCallback() {
            @Override
            public void onSuccess() {
                Toast.makeText(UpdateMovieActivity.this, "Movie Updated Successfully", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(Throwable t) {
                Toast.makeText(UpdateMovieActivity.this, "Error updating movie", Toast.LENGTH_SHORT).show();
                Log.e("API_ERROR", "Error: " + t.getMessage());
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
