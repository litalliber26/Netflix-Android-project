package com.example.ex4_android.repositories;

import android.util.Log;

import androidx.lifecycle.MutableLiveData;
import com.example.ex4_android.api.UsersAPI;
import com.example.ex4_android.daoes.UsersDao;
import com.example.ex4_android.entities.User;
import com.example.ex4_android.models.SignUpRequest;
import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

public class UsersRepository {
    private UsersAPI usersAPI;
    private UsersDao usersDao;
    private ExecutorService executorService;
    private MutableLiveData<Boolean> signUpResult;
    private MutableLiveData<Boolean> signInResult;
    private MutableLiveData<User> userDetailsResult;
    public UsersRepository(UsersDao usersDao) {
        this.usersDao = usersDao;
        signUpResult = new MutableLiveData<>();
        signInResult = new MutableLiveData<>();
        userDetailsResult = new MutableLiveData<>();
        usersAPI = new UsersAPI(usersDao, signUpResult, signInResult, userDetailsResult, this);
        executorService = Executors.newSingleThreadExecutor();
    }

    public void signUp(SignUpRequest signUpRequest, File photoFile) {
        RequestBody photoBody = RequestBody.create(MediaType.parse("image/jpeg"), photoFile);
        MultipartBody.Part photoPart = MultipartBody.Part.createFormData("uploaded_picture", photoFile.getName(), photoBody);
        usersAPI.signUp(signUpRequest, photoPart);
    }

    public void signIn(String username, String password) {
        usersAPI.signIn(username, password);
    }

    public void handleSignInResponse(User user) {
        new Thread(() -> {
            User existingUser = usersDao.getUserByUserName(user.getUsername());
            if (existingUser == null) {
                usersDao.insert(user);
            }
        }).start();
    }

    public void addWatchedMovie(String movieId, String token, UsersAPI.UserCallback callback) {
        usersAPI.addWatchedMovie(movieId, token, new UsersAPI.UserCallback() {
            @Override
            public void onSuccess(User user) {
                executorService.execute(() -> {
                    usersDao.update(user);
                    callback.onSuccess(user);
                });
            }

            @Override
            public void onError(Throwable t) {
                Log.e("MoviesRepository", t.getMessage());
                callback.onError(t);
            }
        });
    }

    public MutableLiveData<User> getUserDetailsResult() {
        return userDetailsResult;
    }

    public MutableLiveData<Boolean> getSignUpResult() {
        return signUpResult;
    }

    public MutableLiveData<Boolean> getSignInResult() {
        return signInResult;
    }

}
