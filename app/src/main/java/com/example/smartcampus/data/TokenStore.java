package com.example.smartcampus.data;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import com.example.smartcampus.data.model.User;

import java.io.IOException;
import java.security.GeneralSecurityException;

public class TokenStore {

    private static final String PREFS_NAME = "smartcampus_session";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_NAME = "user_name";
    private static final String KEY_EMAIL = "user_email";
    private static final String KEY_NIM = "user_nim";
    private static final String KEY_MAJOR = "user_major";
    private static final String KEY_FACULTY = "user_faculty";

    private final SharedPreferences prefs;

    public TokenStore(Context context) {
        SharedPreferences preferences;
        try {
            MasterKey masterKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();
            preferences = EncryptedSharedPreferences.create(
                    context,
                    PREFS_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (GeneralSecurityException | IOException e) {
            preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }
        this.prefs = preferences;
    }

    public void saveSession(String token, User user) {
        SharedPreferences.Editor editor = prefs.edit().putString(KEY_TOKEN, token);
        if (user != null) {
            editor.putString(KEY_NAME, user.name)
                    .putString(KEY_EMAIL, user.email)
                    .putString(KEY_NIM, user.nim)
                    .putString(KEY_MAJOR, user.major)
                    .putString(KEY_FACULTY, user.faculty);
        }
        editor.apply();
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public boolean isLoggedIn() {
        String token = getToken();
        return token != null && !token.isEmpty();
    }

    public String getName() {
        return prefs.getString(KEY_NAME, "");
    }

    public String getEmail() {
        return prefs.getString(KEY_EMAIL, "");
    }

    public String getNim() {
        return prefs.getString(KEY_NIM, "");
    }

    public String getMajor() {
        return prefs.getString(KEY_MAJOR, "");
    }

    public String getFaculty() {
        return prefs.getString(KEY_FACULTY, "");
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}
