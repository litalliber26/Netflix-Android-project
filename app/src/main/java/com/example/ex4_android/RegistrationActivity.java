package com.example.ex4_android;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.ex4_android.models.SignUpRequest;
import com.example.ex4_android.utils.ImageUtil;
import com.example.ex4_android.viewModels.UserViewModel;

import java.io.File;

public class RegistrationActivity extends AppCompatActivity {

    private EditText name, username, password, confirmPassword, phone;
    private Button addImageButton, signUpButton;
    private UserViewModel usersViewModel;
    private File userImage;
    private Uri photoUri;
    private ImageView selectedImageView;


    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<Intent> cameraLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

        name = findViewById(R.id.displayNameInput);
        username = findViewById(R.id.usernameInput);
        password = findViewById(R.id.passwordInput);
        confirmPassword = findViewById(R.id.confirmPasswordInput);
        phone = findViewById(R.id.phoneInput);
        addImageButton = findViewById(R.id.uploadImageButton);
        signUpButton = findViewById(R.id.registerButton);
        selectedImageView = findViewById(R.id.selectedImageView); // Initialize ImageView

        usersViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        signUpButton.setOnClickListener(v -> {
            if (validateInput()) {
                String nameStr = name.getText().toString();
                String user = username.getText().toString();
                String passwordStr = password.getText().toString();
                String phoneStr = phone.getText().toString();

                SignUpRequest signUpRequest = new SignUpRequest(user, passwordStr, phoneStr, nameStr);
                usersViewModel.signUp(signUpRequest, userImage);
            }
        });

        addImageButton.setOnClickListener(v -> showImageSourceDialog());

        usersViewModel.getSignUpResult().observe(this, success -> {
            if (success) {
                Toast.makeText(this, "Registration successful", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Registration failed", Toast.LENGTH_SHORT).show();
            }
        });

        setupActivityLaunchers();
    }

    private void setupActivityLaunchers() {
        // Gallery picker launcher
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        saveImageFromUri(imageUri);
                    }
                }
        );

        // Camera launcher
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && photoUri != null) {
                        saveImage(photoUri);
                    }
                }
        );
    }

    private void showImageSourceDialog() {
        CharSequence[] options = {"Choose from Gallery", "Take a Photo"};
        new android.app.AlertDialog.Builder(this)
                .setTitle("Add Photo")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        ImageUtil.openImageChooser(galleryLauncher);
                    } else if (which == 1) {
                        ImageUtil.dispatchTakePictureIntent(this, this, cameraLauncher, uri -> photoUri = uri);
                    }
                })
                .show();
    }

    private void saveImage(Uri imageUri) {
        userImage = new File(imageUri.getPath());

        // Display the selected image
        selectedImageView.setImageURI(imageUri);
        selectedImageView.setVisibility(View.VISIBLE);

        // Change button text
        addImageButton.setText("Replace Image");
    }

    private void saveImageFromUri(Uri imageUri) {
        userImage = new File(imageUri.getPath());

        // Display the selected image
        selectedImageView.setImageURI(imageUri);
        selectedImageView.setVisibility(View.VISIBLE);

        // Change button text
        addImageButton.setText("Replace Image");
    }

    private boolean validateInput() {
        boolean valid = true;
        if (TextUtils.isEmpty(name.getText().toString())) {
            name.setError("First Name is required");
            valid = false;
        }
        if (TextUtils.isEmpty(username.getText().toString())) {
            username.setError("Username is required");
            valid = false;
        }
        if (TextUtils.isEmpty(password.getText().toString())) {
            password.setError("Password is required");
            valid = false;
        } else if (!isValidPassword(password.getText().toString())) {
            password.setError("Password must contain upper and lower case letters, numbers, and special characters");
            valid = false;
        }
        if (TextUtils.isEmpty(confirmPassword.getText().toString())) {
            confirmPassword.setError("Confirm Password is required");
            valid = false;
        } else if (!password.getText().toString().equals(confirmPassword.getText().toString())) {
            confirmPassword.setError("Passwords do not match");
            valid = false;
        }
        return valid;
    }

    private boolean isValidPassword(String password) {
        return password.matches("(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}");
    }
}
