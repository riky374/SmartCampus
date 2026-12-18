package com.example.smartcampus.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.smartcampus.R;
import com.example.smartcampus.data.ApiClient;
import com.example.smartcampus.data.ApiError;
import com.example.smartcampus.data.ApiService;
import com.example.smartcampus.data.model.Facility;
import com.example.smartcampus.data.model.FacilityResponse;
import com.google.android.material.button.MaterialButton;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ScanFragment extends Fragment {

    private ApiService api;
    private ActivityResultLauncher<ScanOptions> scanLauncher;
    private ProgressBar progressBar;
    private View resultCard;
    private TextView resultName;
    private TextView resultBuilding;
    private TextView resultMeta;
    private TextView resultDescription;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_scan, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        api = ApiClient.get(requireContext());
        progressBar = view.findViewById(R.id.scan_progress);
        resultCard = view.findViewById(R.id.scan_result_card);
        resultName = view.findViewById(R.id.scan_result_name);
        resultBuilding = view.findViewById(R.id.scan_result_building);
        resultMeta = view.findViewById(R.id.scan_result_meta);
        resultDescription = view.findViewById(R.id.scan_result_description);

        scanLauncher = registerForActivityResult(new ScanContract(), result -> {
            String contents = result.getContents();
            if (contents == null || contents.trim().isEmpty()) {
                Toast.makeText(requireContext(), R.string.scan_failed, Toast.LENGTH_SHORT).show();
                return;
            }
            lookupFacility(contents.trim());
        });

        MaterialButton scanButton = view.findViewById(R.id.button_scan_qr);
        scanButton.setOnClickListener(v -> {
            ScanOptions options = new ScanOptions();
            options.setDesiredBarcodeFormats(ScanOptions.QR_CODE);
            options.setPrompt(getString(R.string.scan_instruction));
            options.setBeepEnabled(false);
            options.setOrientationLocked(false);
            scanLauncher.launch(options);
        });
    }

    private void lookupFacility(String qrCode) {
        progressBar.setVisibility(View.VISIBLE);
        resultCard.setVisibility(View.GONE);

        api.facility(qrCode).enqueue(new Callback<FacilityResponse>() {
            @Override
            public void onResponse(@NonNull Call<FacilityResponse> call,
                                   @NonNull Response<FacilityResponse> response) {
                if (!isAdded()) {
                    return;
                }

                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null && response.body().item != null) {
                    bindFacility(response.body().item);
                } else {
                    Toast.makeText(requireContext(),
                            R.string.facility_not_found, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<FacilityResponse> call, @NonNull Throwable t) {
                if (!isAdded()) {
                    return;
                }
                progressBar.setVisibility(View.GONE);
                Toast.makeText(requireContext(),
                        ApiError.message(requireContext(), t), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void bindFacility(Facility facility) {
        String floor = facility.floor == null ? "" : facility.floor;
        String status = facility.status == null ? "" : facility.status;
        boolean isTest = "Data Uji".equalsIgnoreCase(status);

        resultCard.setBackgroundResource(isTest
                ? R.drawable.bg_scan_warning
                : R.drawable.bg_scan_valid);
        resultBuilding.setTextColor(ContextCompat.getColor(requireContext(),
                isTest ? R.color.accent_red : R.color.secondary_dark));

        resultName.setText(facility.name);
        if (facility.building != null) {
            resultBuilding.setText(facility.building.name + " (" + facility.building.code + ")");
        } else {
            resultBuilding.setText("");
        }

        resultMeta.setText(floor.isEmpty() ? status : floor + " • " + status);
        resultDescription.setText(facility.description);

        resultCard.setVisibility(View.VISIBLE);
    }
}
