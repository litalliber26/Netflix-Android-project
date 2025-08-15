package com.example.ex4_android;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.ex4_android.entities.User;
import com.example.ex4_android.utils.GlobalToken;
import com.example.ex4_android.viewModels.UserViewModel;

public class LoginActivity extends AppCompatActivity {
    private EditText username, password;
    private Button loginButton, signUpButton;
    private UserViewModel usersViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        username = findViewById(R.id.usernameInput);
        password = findViewById(R.id.passwordInput);
        loginButton = findViewById(R.id.loginButton);
        signUpButton = findViewById(R.id.signUpButton);

        usersViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        usersViewModel.getSignInResult().observe(this, signInSuccess -> {
            if (signInSuccess != null && signInSuccess) {
                if (GlobalToken.token != null) {
                    if (!isFinishing()) {
                        showToast("Login successful");
                    }
                    User user = usersViewModel.getUserDetailsResult().getValue();
                    if (user != null) {
                        Intent intent = new Intent(LoginActivity.this, MainScreenAfterLoginActivity.class);
                        intent.putExtra("username", user.getUsername());
                        intent.putExtra("token", GlobalToken.token);
                        intent.putExtra("currentUser", user);
                        startActivity(intent);
                        finish();
                    } else {
                        if (!isFinishing()) {
                            showToast("Failed to retrieve user details");
                        }
                    }
                } else {
                    if (!isFinishing()) {
                        showToast("Token generation failed");
                    }
                }
            } else {
                if (!isFinishing()) {
                    showToast("Invalid username or password");
                }
            }
        });




        loginButton.setOnClickListener(v -> {
            String user = username.getText().toString();
            String pass = password.getText().toString();

            if (TextUtils.isEmpty(user)) {
                username.setError("Username is required");
                return;
            }

            if (TextUtils.isEmpty(pass)) {
                password.setError("Password is required");
                return;
            }

            usersViewModel.signIn(user, pass);
        });

        signUpButton.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegistrationActivity.class);
            startActivity(intent);
        });
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}