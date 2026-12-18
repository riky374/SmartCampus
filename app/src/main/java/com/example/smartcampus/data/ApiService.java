package com.example.smartcampus.data;

import com.example.smartcampus.data.model.AnnouncementDetailResponse;
import com.example.smartcampus.data.model.AnnouncementListResponse;
import com.example.smartcampus.data.model.AuthResponse;
import com.example.smartcampus.data.model.BuildingListResponse;
import com.example.smartcampus.data.model.FacilityResponse;
import com.example.smartcampus.data.model.LoginRequest;
import com.example.smartcampus.data.model.ProfileResponse;
import com.example.smartcampus.data.model.RegisterRequest;
import com.example.smartcampus.data.model.UpdateProfileRequest;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {

    @POST("api/auth/register")
    Call<AuthResponse> register(@Body RegisterRequest body);

    @POST("api/auth/login")
    Call<AuthResponse> login(@Body LoginRequest body);

    @GET("api/auth/me")
    Call<AuthResponse> me();

    @GET("api/announcements")
    Call<AnnouncementListResponse> announcements();

    @GET("api/announcements/{id}")
    Call<AnnouncementDetailResponse> announcement(@Path("id") long id);

    @GET("api/buildings")
    Call<BuildingListResponse> buildings();

    @GET("api/facilities/{qrCode}")
    Call<FacilityResponse> facility(@Path("qrCode") String qrCode);

    @GET("api/profile")
    Call<ProfileResponse> profile();

    @PUT("api/profile")
    Call<ProfileResponse> updateProfile(@Body UpdateProfileRequest body);

    @Multipart
    @POST("api/reports")
    Call<com.example.smartcampus.data.model.MessageResponse> createReport(
            @Part("category") RequestBody category,
            @Part("severity") RequestBody severity,
            @Part("note") RequestBody note,
            @Part("buildingId") RequestBody buildingId,
            @Part("latitude") RequestBody latitude,
            @Part("longitude") RequestBody longitude,
            @Part MultipartBody.Part photo
    );
}
