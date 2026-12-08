package com.example.myapplication;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface UserApiService {
    @GET("api/users/profile/{id}")
    Call<UserProfileResponse>getUserProfile(@Path("id") Long userId);

    @POST("api/auth/signup")
    Call<Void>registerUser(@Body UserRegistrationRequest request);

    @POST("api/auth/login")
    Call<Void> loginUser(@Body UserLoginRequest request);
}
