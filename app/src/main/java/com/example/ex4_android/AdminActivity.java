package com.example.ex4_android;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RelativeLayout;
import androidx.appcompat.app.AppCompatActivity;

public class AdminActivity extends AppCompatActivity {

    private Button themeToggleButton;
    private Button[] adminButtons;
    private RelativeLayout mainLayout;
    private boolean isDarkMode = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);


        themeToggleButton = findViewById(R.id.themeToggleButton);
        mainLayout = findViewById(R.id.mainLayout);


        adminButtons = new Button[]{
                findViewById(R.id.viewAllCategoriesButton),
                findViewById(R.id.viewMovieButton),
                findViewById(R.id.viewCategoryButton),
                findViewById(R.id.createCategoryButton),
                findViewById(R.id.updateCategoryButton),
                findViewById(R.id.deleteCategoryButton),
                findViewById(R.id.createMovieButton),
                findViewById(R.id.updateMovieButton),
                findViewById(R.id.deleteMovieButton)
        };

        Button viewAllCategoriesButton = findViewById(R.id.viewAllCategoriesButton);
        viewAllCategoriesButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminActivity.this, ViewAllCategoriesActivity.class);
                startActivity(intent);
            }
        });

        Button viewMovieButton = findViewById(R.id.viewMovieButton);
        viewMovieButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminActivity.this, ViewMovieActivity.class);
                startActivity(intent);
            }
        });

        Button viewCategoryButton = findViewById(R.id.viewCategoryButton);
        viewCategoryButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminActivity.this, ViewCategoryActivity.class);
                startActivity(intent);
            }
        });

        Button createCategoryButton = findViewById(R.id.createCategoryButton);
        createCategoryButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminActivity.this, CreateCategoryActivity.class);
                startActivity(intent);
            }
        });

        Button updateCategoryButton = findViewById(R.id.updateCategoryButton);
        updateCategoryButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminActivity.this, UpdateCategoryActivity.class);
                startActivity(intent);
            }
        });

        Button deleteCategoryButton = findViewById(R.id.deleteCategoryButton);
        deleteCategoryButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminActivity.this, DeleteCategoryActivity.class);
                startActivity(intent);
            }
        });

        Button createMovieButton = findViewById(R.id.createMovieButton);
        createMovieButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminActivity.this, CreateMovieActivity.class);
                startActivity(intent);
            }
        });

        Button updateMovieButton = findViewById(R.id.updateMovieButton);
        updateMovieButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminActivity.this, UpdateMovieActivity.class);
                startActivity(intent);
            }
        });

        Button deleteMovieButton = findViewById(R.id.deleteMovieButton);
        deleteMovieButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminActivity.this, DeleteMovieActivity.class);
                startActivity(intent);
            }
        });


        themeToggleButton.setOnClickListener(v -> toggleTheme());


        applyDarkTheme();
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

        for (Button button : adminButtons) {
            button.setTextColor(getResources().getColor(android.R.color.black));
            button.setBackgroundTintList(getResources().getColorStateList(android.R.color.white));
        }
    }

    private void applyLightTheme() {
        mainLayout.setBackgroundColor(getResources().getColor(android.R.color.white));
        themeToggleButton.setText("Dark Mode");
        themeToggleButton.setTextColor(getResources().getColor(android.R.color.white));
        themeToggleButton.setBackgroundTintList(getResources().getColorStateList(android.R.color.black));

        for (Button button : adminButtons) {
            button.setTextColor(getResources().getColor(android.R.color.white));
            button.setBackgroundTintList(getResources().getColorStateList(android.R.color.black));
        }
    }
}
