package com.example.smartcampus.data;

import android.content.Context;

import com.example.smartcampus.BuildConfig;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class ApiClient {

    private static volatile ApiService service;

    private ApiClient() {
    }

    public static ApiService get(Context context) {
        if (service == null) {
            synchronized (ApiClient.class) {
                if (service == null) {
                    service = build(context.getApplicationContext());
                }
            }
        }
        return service;
    }

    private static ApiService build(Context context) {
        TokenStore tokenStore = new TokenStore(context);

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .addInterceptor(chain -> {
                    Request original = chain.request();
                    String token = tokenStore.getToken();
                    if (token == null || token.isEmpty()) {
                        return chain.proceed(original);
                    }
                    return chain.proceed(
                            original.newBuilder()
                                    .header("Authorization", "Bearer " + token)
                                    .build()
                    );
                })
                .addInterceptor(new HttpLoggingInterceptor().setLevel(
                        BuildConfig.DEBUG
                                ? HttpLoggingInterceptor.Level.BASIC
                                : HttpLoggingInterceptor.Level.NONE))
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BuildConfig.BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        return retrofit.create(ApiService.class);
    }
}
