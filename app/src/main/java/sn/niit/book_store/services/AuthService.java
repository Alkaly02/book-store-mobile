package sn.niit.book_store.services;

import sn.niit.book_store.models.ApiResponse;
import sn.niit.book_store.models.AuthResponse;
import sn.niit.book_store.models.LoginRequest;
import sn.niit.book_store.models.RegisterRequest;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface AuthService {
    @POST("auth/register")
    Call<ApiResponse<AuthResponse>> register(@Body RegisterRequest registerRequest);

    @POST("auth/login")
    Call<ApiResponse<AuthResponse>> login(@Body LoginRequest loginRequest);
}
