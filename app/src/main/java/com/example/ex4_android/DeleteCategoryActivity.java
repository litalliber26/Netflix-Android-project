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

import com.example.ex4_android.api.CategoriesAPI;
import com.example.ex4_android.api.WebServiceAPI;
import com.example.ex4_android.utils.GlobalToken;
import com.example.ex4_android.viewModels.CategoryViewModel;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class DeleteCategoryActivity extends AppCompatActivity {

    private Button themeToggleButton, deleteCategoryButton;
    private RelativeLayout mainLayout;
    private TextView titleText;
    private EditText categoryIdInput;
    private CategoryViewModel categoryViewModel;
    private boolean isDarkMode = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delete_category);

        themeToggleButton = findViewById(R.id.themeToggleButton);
        mainLayout = findViewById(R.id.mainLayout);
        titleText = findViewById(R.id.titleText);
        categoryIdInput = findViewById(R.id.searchBar);
        deleteCategoryButton = findViewById(R.id.deleteCategoryButton);
        categoryViewModel = new ViewModelProvider(this).get(CategoryViewModel.class);

        applyDarkTheme();

        themeToggleButton.setOnClickListener(v -> toggleTheme());
        deleteCategoryButton.setOnClickListener(v -> deleteCategory());
    }

    private void deleteCategory() {
        String categoryId = categoryIdInput.getText().toString().trim();

        if (categoryId.isEmpty()) {
            Toast.makeText(this, "Please enter a category ID", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences prefs = getSharedPreferences("AuthPrefs", MODE_PRIVATE);
        String token = GlobalToken.token;

        if (token == null) {
            Toast.makeText(this, "Authentication required", Toast.LENGTH_SHORT).show();
            return;
        }
        categoryViewModel.deleteCategory(categoryId, token, new CategoriesAPI.CategoryDeleteCallback() {
            @Override
            public void onSuccess() {
                Toast.makeText(DeleteCategoryActivity.this, "Category Deleted Successfully", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(Throwable t) {
                Toast.makeText(DeleteCategoryActivity.this, "Failed to delete category: " + t.getMessage(), Toast.LENGTH_SHORT).show();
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
