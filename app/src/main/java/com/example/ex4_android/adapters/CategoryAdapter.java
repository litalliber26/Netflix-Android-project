package com.example.ex4_android.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ex4_android.MovieInformationActivity;
import com.example.ex4_android.R;
import com.example.ex4_android.entities.Movie;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    private Context context;
    private List<String> categoryNames;
    private List<List<Movie>> categoryMovies;
    private boolean displayMovies;

    public CategoryAdapter(Context context, List<String> categoryNames, List<List<Movie>> categoryMovies, boolean displayMovies) {
        this.context = context;
        this.categoryNames = categoryNames;
        this.categoryMovies = categoryMovies;
        this.displayMovies = displayMovies;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String categoryName = categoryNames.get(position);
        holder.categoryTitle.setText(categoryName);

        if (displayMovies && categoryMovies != null && categoryMovies.size() > position) {
            holder.moviesRecyclerView.setLayoutManager(
                    new LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            );

            List<Movie> movies = categoryMovies.get(position);
            MoviesAdapter moviesAdapter = new MoviesAdapter(context, movies, movie -> {
                Intent intent = new Intent(context, MovieInformationActivity.class);
                intent.putExtra("movieId", movie.get_id());
                intent.putExtra("movieTitle", movie.getName());
                intent.putExtra("movieCategory", movie.getCategory());
                intent.putExtra("movieImageUrl", movie.getPictureUrl());
                intent.putExtra("movieVideoUrl", movie.getVideoUrl());
                context.startActivity(intent);
            });
            holder.moviesRecyclerView.setAdapter(moviesAdapter);
            holder.moviesRecyclerView.setVisibility(View.VISIBLE);
        } else {
            holder.moviesRecyclerView.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return categoryNames.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView categoryTitle;
        RecyclerView moviesRecyclerView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            categoryTitle = itemView.findViewById(R.id.categoryTitle);
            moviesRecyclerView = itemView.findViewById(R.id.moviesRecyclerView);
        }
    }
}
