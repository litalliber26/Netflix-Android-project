package com.example.ex4_android.databases;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import android.content.Context;
import com.example.ex4_android.entities.Movie;
import com.example.ex4_android.daoes.MovieDao;

@Database(entities = {Movie.class}, version = 6, exportSchema = false)
public abstract class MoviesDB extends RoomDatabase {

    private static MoviesDB instance;

    public abstract MovieDao movieDao();

    public static synchronized MoviesDB getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            MoviesDB.class, "VideosDB")
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}
