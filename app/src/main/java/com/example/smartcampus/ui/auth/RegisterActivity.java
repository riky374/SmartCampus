package com.example.smartcampus.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.smartcampus.MainActivity;
import com.example.smartcampus.R;
import com.example.smartcampus.data.ApiClient;
import com.example.smartcampus.data.ApiError;
import com.example.smartcampus.data.ApiService;
import com.example.smartcampus.data.TokenStore;
import com.example.smartcampus.data.model.AuthResponse;
import com.example.smartcampus.data.model.RegisterRequest;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText nameInput;
    private TextInputEditText nimInput;
    private TextInputEditText emailInput;
    private TextInputEditText passwordInput;
    private TextInputEditText majorInput;
    private TextInputEditText facultyInput;
    private TextInputEditText phoneInput;
    private MaterialButton registerButton;
    private ProgressBar progressBar;
    private ApiService api;
    private TokenStore tokenStore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        api = ApiClient.get(this);
        tokenStore = new TokenStore(this);

        nameInput = findViewById(R.id.input_name);
        nimInput = findViewById(R.id.input_nim);
        emailInput = findViewById(R.id.input_email);
        passwordInput = findViewById(R.id.input_password);
        majorInput = findViewById(R.id.input_major);
        facultyInput = findViewById(R.id.input_faculty);
        phoneInput = findViewById(R.id.input_phone);
        registerButton = findViewById(R.id.button_register);
        progressBar = findViewById(R.id.progress_register);
        TextView linkLogin = findViewById(R.id.link_login);

        registerButton.setOnClickListener(v -> attemptRegister());
        linkLogin.setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        String name = textOf(nameInput);
        String nim = textOf(nimInput);
        String email = textOf(emailInput);
        String password = textOf(passwordInput);
        String major = textOf(majorInput);
        String faculty = textOf(facultyInput);
        String phone = textOf(phoneInput);

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(nim)
                || TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Nama, NIM, email, dan password wajib diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "Password minimal 6 karakter", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);

        api.register(new RegisterRequest(name, email, password, nim, major, faculty, phone))
                .enqueue(new Callback<AuthResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<AuthResponse> call,
                                           @NonNull Response<AuthResponse> response) {
                        setLoading(false);

                        if (response.isSuccessful() && response.body() != null) {
                            tokenStore.saveSession(response.body().token, response.body().user);
                            startActivity(new Intent(RegisterActivity.this, MainActivity.class));
                            finishAffinity();
                        } else {
                            Toast.makeText(RegisterActivity.this,
                                    ApiError.message(RegisterActivity.this, response),
                                    Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<AuthResponse> call, @NonNull Throwable t) {
                        setLoading(false);
                        Toast.makeText(RegisterActivity.this,
                                ApiError.message(RegisterActivity.this, t),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        registerButton.setEnabled(!loading);
    }

    private String textOf(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }
}
