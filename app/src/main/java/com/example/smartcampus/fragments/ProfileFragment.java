package com.example.smartcampus.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.smartcampus.R;
import com.example.smartcampus.data.ApiClient;
import com.example.smartcampus.data.ApiError;
import com.example.smartcampus.data.ApiService;
import com.example.smartcampus.data.TokenStore;
import com.example.smartcampus.data.model.ProfileResponse;
import com.example.smartcampus.data.model.UpdateProfileRequest;
import com.example.smartcampus.data.model.User;
import com.example.smartcampus.ui.auth.LoginActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {

    private ApiService api;
    private TokenStore tokenStore;

    private TextInputEditText nameInput;
    private TextInputEditText nimInput;
    private TextInputEditText majorInput;
    private TextInputEditText facultyInput;
    private TextInputEditText phoneInput;
    private TextView emailText;
    private MaterialButton saveButton;
    private ProgressBar progressBar;

    private String avatarUrl;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        api = ApiClient.get(requireContext());
        tokenStore = new TokenStore(requireContext());

        emailText = view.findViewById(R.id.profile_email);
        nameInput = view.findViewById(R.id.profile_name);
        nimInput = view.findViewById(R.id.profile_nim);
        majorInput = view.findViewById(R.id.profile_major);
        facultyInput = view.findViewById(R.id.profile_faculty);
        phoneInput = view.findViewById(R.id.profile_phone);
        saveButton = view.findViewById(R.id.profile_save);
        progressBar = view.findViewById(R.id.profile_progress);

        saveButton.setOnClickListener(v -> saveProfile());
        view.findViewById(R.id.profile_logout).setOnClickListener(v -> confirmLogout());

        loadProfile();
    }

    private void loadProfile() {
        progressBar.setVisibility(View.VISIBLE);
        saveButton.setEnabled(false);

        api.profile().enqueue(new Callback<ProfileResponse>() {
            @Override
            public void onResponse(@NonNull Call<ProfileResponse> call,
                                   @NonNull Response<ProfileResponse> response) {
                if (!isAdded()) {
                    return;
                }

                progressBar.setVisibility(View.GONE);
                saveButton.setEnabled(true);

                if (response.isSuccessful() && response.body() != null && response.body().item != null) {
                    bindProfile(response.body().item);
                } else {
                    Toast.makeText(requireContext(),
                            ApiError.message(requireContext(), response), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ProfileResponse> call, @NonNull Throwable t) {
                if (!isAdded()) {
                    return;
                }
                progressBar.setVisibility(View.GONE);
                saveButton.setEnabled(true);
                Toast.makeText(requireContext(),
                        ApiError.message(requireContext(), t), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void bindProfile(User user) {
        avatarUrl = user.avatarUrl;
        emailText.setText(user.email);
        nameInput.setText(user.name);
        nimInput.setText(user.nim);
        majorInput.setText(user.major);
        facultyInput.setText(user.faculty);
        phoneInput.setText(user.phone);
    }

    private void saveProfile() {
        String name = textOf(nameInput);
        String major = textOf(majorInput);
        String faculty = textOf(facultyInput);
        String phone = textOf(phoneInput);

        if (name.isEmpty()) {
            Toast.makeText(requireContext(), "Nama tidak boleh kosong", Toast.LENGTH_SHORT).show();
            return;
        }

        setSaving(true);

        api.updateProfile(new UpdateProfileRequest(name, major, faculty, phone, avatarUrl))
                .enqueue(new Callback<ProfileResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<ProfileResponse> call,
                                           @NonNull Response<ProfileResponse> response) {
                        if (!isAdded()) {
                            return;
                        }

                        setSaving(false);

                        if (response.isSuccessful() && response.body() != null && response.body().item != null) {
                            User updated = response.body().item;
                            bindProfile(updated);
                            tokenStore.saveSession(tokenStore.getToken(), updated);
                            Toast.makeText(requireContext(),
                                    R.string.profile_saved, Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(requireContext(),
                                    ApiError.message(requireContext(), response), Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<ProfileResponse> call, @NonNull Throwable t) {
                        if (!isAdded()) {
                            return;
                        }
                        setSaving(false);
                        Toast.makeText(requireContext(),
                                ApiError.message(requireContext(), t), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void setSaving(boolean saving) {
        progressBar.setVisibility(saving ? View.VISIBLE : View.GONE);
        saveButton.setEnabled(!saving);
    }

    private void confirmLogout() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.logout_confirm_title)
                .setMessage(R.string.logout_confirm_message)
                .setNegativeButton("Batal", null)
                .setPositiveButton(R.string.profile_logout, (dialog, which) -> {
                    tokenStore.clear();
                    Intent intent = new Intent(requireContext(), LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    requireActivity().finish();
                })
                .show();
    }

    private String textOf(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }
}
