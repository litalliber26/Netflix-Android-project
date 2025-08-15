package com.example.ex4_android;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.ex4_android.entities.Movie;
import com.example.ex4_android.enums.MovieVideoSource;
import com.example.ex4_android.models.CreateMovieRequest;
import com.example.ex4_android.models.VideoUploadResult;
import com.example.ex4_android.utils.GlobalToken;
import com.example.ex4_android.utils.ImageUtil;
import com.example.ex4_android.utils.VideoUtil;
import com.example.ex4_android.viewModels.MovieViewModel;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Objects;

public class CreateMovieActivity extends AppCompatActivity {

    private Button themeToggleButton, uploadImageButton, uploadMovieButton, createMovieButton;
    private RelativeLayout mainLayout;
    private TextView titleText, selectedVideoText;
    private EditText movieNameInput, categoryNameInput;
    private ImageView selectedImageView;
    private boolean isDarkMode = true;
    private File movieImage;
    private Uri photoUri;

    private File videoFile;
    private MovieViewModel movieViewModel;

    private ActivityResultLauncher<PickVisualMediaRequest> pickImage;
    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<PickVisualMediaRequest> pickVideo;
    private ActivityResultLauncher<Intent> videoCameraLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_movie);

        initializeViews();
        movieViewModel = new ViewModelProvider(this).get(MovieViewModel.class);
        applyDarkTheme();
        setupActivityLaunchers();
        setupClickListeners();
    }

    private void initializeViews() {
        themeToggleButton = findViewById(R.id.themeToggleButton);
        uploadImageButton = findViewById(R.id.uploadImageButton);
        uploadMovieButton = findViewById(R.id.uploadMovieButton);
        createMovieButton = findViewById(R.id.createMovieButton);
        mainLayout = findViewById(R.id.mainLayout);
        titleText = findViewById(R.id.titleText);
        selectedVideoText = findViewById(R.id.selectedVideoText);
        movieNameInput = findViewById(R.id.movieNameInput);
        categoryNameInput = findViewById(R.id.categoryNameInput);
        selectedImageView = findViewById(R.id.selectedImageView);
    }

    private void setupClickListeners() {
        themeToggleButton.setOnClickListener(v -> toggleTheme());
        uploadImageButton.setOnClickListener(v -> showImageSourceDialog());
        uploadMovieButton.setOnClickListener(v -> showVideoSourceDialog());
        createMovieButton.setOnClickListener(v -> uploadMovie());
    }

    private void uploadMovie() {
        String name = movieNameInput.getText().toString();
        String category = categoryNameInput.getText().toString();

        if (name.isEmpty() || category.isEmpty()) {
            Toast.makeText(this, "Please enter movie name and category", Toast.LENGTH_SHORT).show();
            return;
        }

        if (videoFile == null) {
            Toast.makeText(this, "Please upload a movie file", Toast.LENGTH_SHORT).show();
            return;
        }

        if (movieImage == null) {
            Toast.makeText(this, "Please upload a thumbnail image", Toast.LENGTH_SHORT).show();
            return;
        }

        CreateMovieRequest movieRequest = new CreateMovieRequest(name, category);

        movieViewModel.uploadVideo(movieRequest, videoFile, movieImage, GlobalToken.token, new MovieViewModel.VideoUploadCallback() {
            @Override
            public void onSuccess(VideoUploadResult result) {
                runOnUiThread(() -> Toast.makeText(CreateMovieActivity.this, "Movie created successfully!", Toast.LENGTH_SHORT).show());
                if (!result.getIsRefreshCategoryMoviesSucceeded()){
                    runOnUiThread(() -> Toast.makeText(CreateMovieActivity.this, "Refreshing Movies By Categories After Upload Movie Failed!", Toast.LENGTH_SHORT).show());
                }
                finish();
            }

            @Override
            public void onError(Throwable t) {
                runOnUiThread(() -> Toast.makeText(CreateMovieActivity.this, "Create movie failed: " + t.getMessage(), Toast.LENGTH_SHORT).show());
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
        selectedVideoText.setTextColor(getResources().getColor(android.R.color.white));
    }

    private void applyLightTheme() {
        mainLayout.setBackgroundColor(getResources().getColor(android.R.color.white));
        themeToggleButton.setText("Dark Mode");
        themeToggleButton.setBackgroundColor(getResources().getColor(android.R.color.black));
        themeToggleButton.setTextColor(getResources().getColor(android.R.color.white));
        titleText.setTextColor(getResources().getColor(android.R.color.black));
        selectedVideoText.setTextColor(getResources().getColor(android.R.color.black));
    }

    private void setupActivityLaunchers() {
        pickImage = registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
            if (uri != null) {
                saveImage(uri);
            }
        });

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && photoUri != null) {
                        saveImage(photoUri);
                    }
                }
        );

        // Video picker
        pickVideo = registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
            if (uri != null) {
                saveVideo(uri, MovieVideoSource.FILE);
            }
        });

        videoCameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri videoUri = result.getData().getData();
                        saveVideo(videoUri, MovieVideoSource.CAMERA);
                    }
                }
        );
    }

    private void showImageSourceDialog() {
        CharSequence[] options = {"Choose from Gallery", "Take a Photo"};
        new android.app.AlertDialog.Builder(this)
                .setTitle("Add Image")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        // Launch photo picker
                        pickImage.launch(new PickVisualMediaRequest.Builder()
                                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                                .build());
                    } else if (which == 1) {
                        ImageUtil.dispatchTakePictureIntent(this, this, cameraLauncher, uri -> photoUri = uri);
                    }
                })
                .show();
    }

    private void showVideoSourceDialog() {
        CharSequence[] options = {"Choose from Gallery", "Record a Video"};
        new android.app.AlertDialog.Builder(this)
                .setTitle("Add Video")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        // Launch video picker
                        pickVideo.launch(new PickVisualMediaRequest.Builder()
                                .setMediaType(ActivityResultContracts.PickVisualMedia.VideoOnly.INSTANCE)
                                .build());
                    } else if (which == 1) {
                        VideoUtil.dispatchRecordVideoIntent(this, videoCameraLauncher);
                    }
                })
                .show();
    }

    private void saveImage(Uri imageUri) {
        if (imageUri == null) {
            Toast.makeText(this, "Error: Image URI is null", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            File tempFile = new File(getCacheDir(), getFileNameFromUri(imageUri));
            copyUriToFile(imageUri, tempFile);
            movieImage = tempFile;
            // Display the selected image
            selectedImageView.setImageURI(imageUri);
            selectedImageView.setVisibility(View.VISIBLE);
            uploadImageButton.setText("Replace Image");
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error: Could not process image file", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveVideo(Uri videoUri, MovieVideoSource movieVideoSource) {
        if (videoUri == null) {
            Toast.makeText(this, "Error: Video URI is null", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            // Create a copy of the file in your app's cache directory
            File tempFile = new File(getCacheDir(), getFileNameFromUri(videoUri));
            copyUriToFile(videoUri, tempFile);

            videoFile = tempFile;
            String fileName = getFileNameFromUri(videoUri);
            selectedVideoText.setText("Selected Video: " + fileName);
            selectedVideoText.setVisibility(View.VISIBLE);
            uploadMovieButton.setText("Replace Movie");
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error: Could not process video file", Toast.LENGTH_SHORT).show();
        }
    }


    private void copyUriToFile(Uri uri, File destination) throws IOException {
        try (ParcelFileDescriptor pfd = getContentResolver().openFileDescriptor(uri, "r");
             FileInputStream inputStream = new FileInputStream(pfd.getFileDescriptor());
             FileOutputStream outputStream = new FileOutputStream(destination)) {

            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
        }
    }

    private String getFileNameFromUri(Uri uri) {
        String fileName = null;

        // First try to get the display name from the DocumentFile
        try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (nameIndex != -1) {
                    fileName = cursor.getString(nameIndex);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // If we couldn't get the display name, try to get the last segment of the Uri path
        if (fileName == null) {
            fileName = uri.getLastPathSegment();
        }

        // If all else fails, generate a timestamp-based name
        if (fileName == null) {
            fileName = "video_" + System.currentTimeMillis();
        }

        return fileName;
    }
}
