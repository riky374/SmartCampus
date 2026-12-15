package com.example.smartcampus.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smartcampus.MainActivity;
import com.example.smartcampus.R;
import com.example.smartcampus.data.TokenStore;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        TokenStore tokenStore = new TokenStore(this);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Class<?> destination = tokenStore.isLoggedIn()
                    ? MainActivity.class
                    : LoginActivity.class;
            startActivity(new Intent(this, destination));
            finish();
        }, 500);
    }
}
