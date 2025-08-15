package com.example.ex4_android;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Button;
import android.widget.RelativeLayout;
import androidx.annotation.OptIn;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.media3.common.MediaItem;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.exoplayer.SimpleExoPlayer;
import androidx.media3.ui.PlayerView;
import com.example.ex4_android.api.UsersAPI;
import com.example.ex4_android.entities.User;
import com.example.ex4_android.utils.GlobalToken;
import com.example.ex4_android.viewModels.UserViewModel;

public class VideoPlayerActivity extends AppCompatActivity {

    @SuppressLint("UnsafeOptInUsageError")
    private SimpleExoPlayer exoPlayer;
    private PlayerView playerView;
    private TextView movieTitle, movieCategory;
    private RelativeLayout mainLayout;
    private UserViewModel usersViewModel;
    private boolean isDarkMode = true;
    private Button themeToggleButton;

    @SuppressLint("UnsafeOptInUsageError")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_video_player);

        themeToggleButton = findViewById(R.id.themeToggleButton);
        mainLayout = findViewById(R.id.mainLayout);
        movieTitle = findViewById(R.id.movieTitle);
        movieCategory = findViewById(R.id.movieCategory);
        themeToggleButton.setOnClickListener(v -> toggleTheme());
        usersViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        applyDarkTheme();
        String token = GlobalToken.token;

        if (token == null) {
            Toast.makeText(this, "Authentication required", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = getIntent();
        String movieId = intent.getStringExtra("movieId");
        String videoUrl = intent.getStringExtra("videoUrl");
        String movieCategoryText = intent.getStringExtra("movieCategory");
        String movieTitleText = intent.getStringExtra("movieTitle");

        movieTitle.setText(movieTitleText);
        movieCategory.setText(movieCategoryText);

        if (videoUrl == null || videoUrl.isEmpty()) {
            Log.e("VideoPlayerActivity", "Error: VIDEO_URL is null or empty!");
            Toast.makeText(this, "Error loading video", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Log.d("VideoPlayerActivity", "Loading video from: " + videoUrl);

        // Initialize Player View
        playerView = findViewById(R.id.player_view);
        exoPlayer = new SimpleExoPlayer.Builder(this).build();
        playerView.setPlayer(exoPlayer);

        Log.d("VideoPlayerActivity", "Received MOVIE_ID: " );


        playerView = findViewById(R.id.player_view);
        exoPlayer = new SimpleExoPlayer.Builder(this).build();
        playerView.setPlayer(exoPlayer);

        MediaItem mediaItem = MediaItem.fromUri(videoUrl);
        exoPlayer.setMediaItem(mediaItem);
        exoPlayer.prepare();
        exoPlayer.play();

        usersViewModel.addWatchedMovie(movieId, token, new UsersAPI.UserCallback() {
            @Override
            public void onSuccess(User user) {
                //Ignore
            }

            @Override
            public void onError(Throwable t) {
                Log.e("VideoPlayer", "Error on adding watched movie: " + t.getMessage());
            }
        });
    }

    @OptIn(markerClass = UnstableApi.class)
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (exoPlayer != null) {
            exoPlayer.release();
            exoPlayer = null;
        }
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
        themeToggleButton.setTextColor(getResources().getColor(android.R.color.black)); // טקסט שחור במצב כהה
        themeToggleButton.setBackgroundTintList(ColorStateList.valueOf(Color.WHITE));
    }

    private void applyLightTheme() {
        mainLayout.setBackgroundColor(getResources().getColor(android.R.color.white));
        themeToggleButton.setText("Dark Mode");
        themeToggleButton.setTextColor(getResources().getColor(android.R.color.white)); // טקסט לבן במצב בהיר
        themeToggleButton.setBackgroundTintList(ColorStateList.valueOf(Color.BLACK));
    }

}
