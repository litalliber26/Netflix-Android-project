package com.example.ex4_android.databases;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.ex4_android.daoes.CategoryDao;
import com.example.ex4_android.entities.Category;

@Database(entities = {Category.class}, version = 6, exportSchema = false)
public abstract class CategoriesDB extends RoomDatabase {

    private static CategoriesDB instance;

    public abstract CategoryDao categoryDao();

    public static synchronized CategoriesDB getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            CategoriesDB.class, "VideosDB")
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}
