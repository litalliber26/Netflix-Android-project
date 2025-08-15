package com.example.ex4_android.api;

import android.util.Log;

import androidx.lifecycle.MutableLiveData;
import com.example.ex4_android.R;
import com.example.ex4_android.NetflixApplication;
import com.example.ex4_android.daoes.UsersDao;
import com.example.ex4_android.entities.Movie;
import com.example.ex4_android.entities.User;
import com.example.ex4_android.models.SignInRequest;
import com.example.ex4_android.models.SignUpRequest;
import com.example.ex4_android.repositories.UsersRepository;
import com.example.ex4_android.utils.GlobalToken;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class UsersAPI {
    private MutableLiveData<Boolean> signUpResult;
    private MutableLiveData<Boolean> signInResult;
    private MutableLiveData<User> userDetailsResult;
    private UsersDao usersDao;
    private UsersRepository usersRepository;
    Retrofit retrofit;
    WebServiceAPI webServiceAPI;

    public UsersAPI(UsersDao usersDao,
                    MutableLiveData<Boolean> signUpResult, MutableLiveData<Boolean> signInResult,
                    MutableLiveData<User> userDetailsResult, UsersRepository usersRepository) {
        this.usersDao = usersDao;
        this.signUpResult = signUpResult;
        this.signInResult = signInResult;
        this.userDetailsResult = userDetailsResult;
        this.usersRepository = usersRepository;

        retrofit = new Retrofit.Builder()
                .baseUrl(NetflixApplication.context.getString(R.string.BaseUrl))
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        webServiceAPI = retrofit.create(WebServiceAPI.class);
    }

    public void signIn(String username, String password) {
        SignInRequest signInRequest = new SignInRequest(username, password);
        Call<JsonObject> call = webServiceAPI.authenticateUser(signInRequest);
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful() && response.body() != null) {
                    JsonObject jsonObject = response.body();
                    String accessToken = jsonObject.get("access_token").getAsString();
                    String userId = jsonObject.get("user_id").getAsString();
                    GlobalToken.token = accessToken;
                    getUserById(userId); // Create token after successful sign-in
                } else {
                    signInResult.postValue(false); // Handle sign-in failure
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                signInResult.postValue(false); // Handle failure
            }
        });
    }


    public void getUserById(String userId) {
        Call<User> call = webServiceAPI.getUser(userId);
        call.enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body();
                    usersRepository.handleSignInResponse(user);
                    userDetailsResult.postValue(user);
                    signInResult.postValue(true);
                } else {
                    userDetailsResult.postValue(null);
                    signInResult.postValue(false); // Handle token creation failure
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                userDetailsResult.postValue(null);
                signInResult.postValue(false); // Handle failure
            }
        });
    }

    public void signUp(SignUpRequest signUpRequest, MultipartBody.Part photoPart) {
        RequestBody namePart = RequestBody.create(MediaType.parse("text/plain"), signUpRequest.getName());
        RequestBody usernamePart = RequestBody.create(MediaType.parse("text/plain"), signUpRequest.getUsername());
        RequestBody phonePart = RequestBody.create(MediaType.parse("text/plain"), signUpRequest.getPhone());
        RequestBody passwordPart = RequestBody.create(MediaType.parse("text/plain"), signUpRequest.getPassword());

        Call<JsonObject> call = webServiceAPI.createUser(photoPart, usernamePart, namePart, phonePart, passwordPart);
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful() && response.body() != null) {
                    JsonObject responseBody = response.body();
                    Gson gson = new Gson();
                    User user = gson.fromJson(responseBody.getAsJsonObject("user"), User.class);
                    // Save the user to Room
                    saveUserLocally(user);
                    signUpResult.postValue(true);
                } else {
                    signUpResult.postValue(false);
                }
            }
            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                signUpResult.postValue(false);
            }
        });
    }

    public void addWatchedMovie(String movieId, String token, UserCallback callback) {
        Call<User> call = webServiceAPI.addWatchedMovie(movieId, "Bearer " + token);
        call.enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError(new Throwable("Failed to add watched movie"));
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                Log.e("UsersAPI", "API Request Failed: " + t.getMessage());
                callback.onError(t);
            }
        });
    }

    public interface UserCallback {
        void onSuccess(User user);
        void onError(Throwable t);
    }
    private void saveUserLocally(User user) {
        new Thread(() -> usersDao.insert(user)).start();
    }


}
