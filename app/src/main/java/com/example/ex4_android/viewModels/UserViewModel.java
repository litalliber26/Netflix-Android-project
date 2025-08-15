package com.example.ex4_android.viewModels;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.example.ex4_android.api.MoviesAPI;
import com.example.ex4_android.api.UsersAPI;
import com.example.ex4_android.daoes.UsersDao;
import com.example.ex4_android.databases.UsersDB;
import com.example.ex4_android.entities.User;
import com.example.ex4_android.models.SignUpRequest;
import com.example.ex4_android.repositories.UsersRepository;
//import com.example.ex4_android.utils.SignUpRequest;

import java.io.File;
import java.util.List;
import java.util.function.Consumer;

public class UserViewModel extends AndroidViewModel {
    private UsersRepository usersRepository;
    private MutableLiveData<Boolean> signUpResult;
    private MutableLiveData<Boolean> signInResult;
    private MutableLiveData<User> userDetailsResult;

    public UserViewModel(Application application) {
        super(application);
        UsersDB usersDB = UsersDB.getDatabase(application);
        UsersDao usersDao = usersDB.usersDao();
        usersRepository = new UsersRepository(usersDao);
        signUpResult = usersRepository.getSignUpResult();
        signInResult = usersRepository.getSignInResult(); // Initialize from repository
        userDetailsResult = usersRepository.getUserDetailsResult();
    }

    public void signUp(SignUpRequest signUpRequest, File photoFile) {
        usersRepository.signUp(signUpRequest, photoFile);
    }


    public void signIn(String username, String password) {
        usersRepository.signIn(username, password);
    }

    public void addWatchedMovie(String movieId, String token, UsersAPI.UserCallback callback) {
        usersRepository.addWatchedMovie(movieId, token, callback);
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
