package com.example.smartcampus.data;

import android.content.Context;

import com.example.smartcampus.R;
import com.example.smartcampus.data.model.MessageResponse;
import com.google.gson.Gson;

import java.io.IOException;

import retrofit2.Response;

public final class ApiError {

    private ApiError() {
    }

    public static String message(Context context, Response<?> response) {
        if (response != null && response.errorBody() != null) {
            try {
                MessageResponse parsed = new Gson()
                        .fromJson(response.errorBody().string(), MessageResponse.class);
                if (parsed != null && parsed.message != null && !parsed.message.isEmpty()) {
                    return parsed.message;
                }
            } catch (IOException | RuntimeException ignored) {
                // fall through to generic message
            }
        }
        return context.getString(R.string.error_generic);
    }

    public static String message(Context context, Throwable throwable) {
        if (throwable instanceof IOException) {
            return context.getString(R.string.error_network);
        }
        return context.getString(R.string.error_generic);
    }
}
