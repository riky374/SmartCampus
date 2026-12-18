package com.example.smartcampus.ui.report;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.example.smartcampus.R;
import com.example.smartcampus.data.ApiClient;
import com.example.smartcampus.data.ApiError;
import com.example.smartcampus.data.ApiService;
import com.example.smartcampus.data.model.Building;
import com.example.smartcampus.data.model.BuildingListResponse;
import com.example.smartcampus.data.model.MessageResponse;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReportActivity extends AppCompatActivity {

    private static final String[] LOCATION_PERMISSIONS = new String[] {
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
    };

    private ApiService api;
    private Spinner categorySpinner;
    private Spinner severitySpinner;
    private Spinner buildingSpinner;
    private TextInputEditText noteInput;
    private TextView locationStatus;
    private TextView photoStatus;
    private ImageView photoPreview;
    private ProgressBar progress;
    private MaterialButton submitButton;

    private final List<Building> buildings = new ArrayList<>();
    private Double latitude;
    private Double longitude;
    private Uri photoUri;
    private File photoFile;
    private Long savedBuildingId;

    private final ActivityResultLauncher<Uri> takePictureLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (Boolean.TRUE.equals(success) && photoFile != null && photoFile.exists()) {
                    photoPreview.setImageURI(photoUri);
                    photoStatus.setText(R.string.report_photo_ready);
                } else {
                    photoFile = null;
                    photoUri = null;
                    photoPreview.setImageResource(R.drawable.ic_report);
                    photoStatus.setText(R.string.report_photo_failed);
                }
            });

    private final ActivityResultLauncher<String> cameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    launchCamera();
                } else {
                    Toast.makeText(this, R.string.report_camera_denied, Toast.LENGTH_LONG).show();
                }
            });

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fine = result.get(Manifest.permission.ACCESS_FINE_LOCATION);
                Boolean coarse = result.get(Manifest.permission.ACCESS_COARSE_LOCATION);
                if (Boolean.TRUE.equals(fine) || Boolean.TRUE.equals(coarse)) {
                    captureLocation();
                } else {
                    locationStatus.setText(R.string.report_location_denied);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        api = ApiClient.get(this);
        categorySpinner = findViewById(R.id.report_category);
        severitySpinner = findViewById(R.id.report_severity);
        buildingSpinner = findViewById(R.id.report_building);
        noteInput = findViewById(R.id.report_note);
        locationStatus = findViewById(R.id.report_location_status);
        photoStatus = findViewById(R.id.report_photo_status);
        photoPreview = findViewById(R.id.report_photo_preview);
        progress = findViewById(R.id.report_progress);
        submitButton = findViewById(R.id.button_submit_report);

        bindSpinner(categorySpinner, R.array.report_categories);
        bindSpinner(severitySpinner, R.array.report_severities);

        if (savedInstanceState != null) {
            categorySpinner.setSelection(savedInstanceState.getInt("categoryPos", 0));
            severitySpinner.setSelection(savedInstanceState.getInt("severityPos", 1));
            if (savedInstanceState.containsKey("lat")) {
                latitude = savedInstanceState.getDouble("lat");
                longitude = savedInstanceState.getDouble("lon");
                locationStatus.setText(R.string.report_location_ready);
            }
            if (savedInstanceState.containsKey("buildingId")) {
                savedBuildingId = savedInstanceState.getLong("buildingId");
            }
            String savedNote = savedInstanceState.getString("note");
            if (savedNote != null && !savedNote.isEmpty()) {
                noteInput.setText(savedNote);
            }
            String savedPath = savedInstanceState.getString("photoPath");
            String savedUri = savedInstanceState.getString("photoUri");
            if (savedPath != null && savedUri != null) {
                photoFile = new File(savedPath);
                photoUri = Uri.parse(savedUri);
                if (photoFile.exists()) {
                    photoPreview.setImageURI(photoUri);
                    photoStatus.setText(R.string.report_photo_ready);
                }
            }
        }

        findViewById(R.id.button_take_photo).setOnClickListener(v -> requestCamera());
        submitButton.setOnClickListener(v -> submit());

        loadBuildings();
        if (savedInstanceState == null || !savedInstanceState.containsKey("lat")) {
            requestLocation();
        }
    }

    private void bindSpinner(Spinner spinner, int arrayRes) {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, arrayRes, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private void loadBuildings() {
        api.buildings().enqueue(new Callback<BuildingListResponse>() {
            @Override
            public void onResponse(@NonNull Call<BuildingListResponse> call,
                                   @NonNull Response<BuildingListResponse> response) {
                buildings.clear();
                List<String> labels = new ArrayList<>();
                labels.add("- Pilih gedung -");
                if (response.isSuccessful() && response.body() != null && response.body().items != null) {
                    buildings.addAll(response.body().items);
                    for (Building b : buildings) {
                        labels.add(b.name + " (" + b.code + ")");
                    }
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        ReportActivity.this, android.R.layout.simple_spinner_item, labels);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                buildingSpinner.setAdapter(adapter);
                if (savedBuildingId != null) {
                    for (int i = 0; i < buildings.size(); i++) {
                        if (buildings.get(i).id == savedBuildingId) {
                            buildingSpinner.setSelection(i + 1);
                            break;
                        }
                    }
                    savedBuildingId = null;
                }
            }

            @Override
            public void onFailure(@NonNull Call<BuildingListResponse> call, @NonNull Throwable t) {
                List<String> labels = new ArrayList<>();
                labels.add("- Pilih gedung -");
                buildingSpinner.setAdapter(new ArrayAdapter<>(
                        ReportActivity.this, android.R.layout.simple_spinner_item, labels));
            }
        });
    }

    private void requestLocation() {
        if (hasLocationPermission()) {
            captureLocation();
        } else {
            locationPermissionLauncher.launch(LOCATION_PERMISSIONS);
        }
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void captureLocation() {
        try {
            LocationManager manager = (LocationManager) getSystemService(LOCATION_SERVICE);
            if (manager == null) {
                locationStatus.setText(R.string.report_location_fallback);
                return;
            }
            Location best = null;
            for (String provider : manager.getProviders(true)) {
                Location l = manager.getLastKnownLocation(provider);
                if (l != null && (best == null || l.getAccuracy() < best.getAccuracy())) {
                    best = l;
                }
            }
            if (best != null) {
                latitude = best.getLatitude();
                longitude = best.getLongitude();
                locationStatus.setText(R.string.report_location_ready);
                return;
            }

            locationStatus.setText(R.string.report_location_pending);
            LocationListener listener = new LocationListener() {
                @Override
                public void onLocationChanged(@NonNull Location location) {
                    latitude = location.getLatitude();
                    longitude = location.getLongitude();
                    locationStatus.setText(R.string.report_location_ready);
                    manager.removeUpdates(this);
                }
            };
            if (manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                manager.requestSingleUpdate(LocationManager.NETWORK_PROVIDER, listener, getMainLooper());
            } else if (manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                manager.requestSingleUpdate(LocationManager.GPS_PROVIDER, listener, getMainLooper());
            } else {
                locationStatus.setText(R.string.report_location_fallback);
            }
        } catch (SecurityException | IllegalArgumentException e) {
            locationStatus.setText(R.string.report_location_fallback);
        }
    }

    private void requestCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            launchCamera();
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void launchCamera() {
        try {
            photoFile = File.createTempFile("report_", ".jpg", getCacheDir());
            photoUri = FileProvider.getUriForFile(this,
                    getPackageName() + ".fileprovider", photoFile);
            takePictureLauncher.launch(photoUri);
        } catch (IOException e) {
            Toast.makeText(this, R.string.report_photo_failed, Toast.LENGTH_LONG).show();
        }
    }

    private void submit() {
        int buildingIndex = buildingSpinner.getSelectedItemPosition() - 1;
        if (buildingIndex < 0 || buildingIndex >= buildings.size()) {
            Toast.makeText(this, R.string.report_validation, Toast.LENGTH_LONG).show();
            return;
        }

        Building building = buildings.get(buildingIndex);
        double lat = latitude != null ? latitude : building.latitude;
        double lon = longitude != null ? longitude : building.longitude;

        setLoading(true);
        MultipartBody.Part photoPart = buildPhotoPart();

        api.createReport(
                text(String.valueOf(categorySpinner.getSelectedItem())),
                text(String.valueOf(severitySpinner.getSelectedItem())),
                text(noteInput.getText() == null ? "" : noteInput.getText().toString().trim()),
                text(String.valueOf(building.id)),
                text(String.valueOf(lat)),
                text(String.valueOf(lon)),
                photoPart
        ).enqueue(new Callback<MessageResponse>() {
            @Override
            public void onResponse(@NonNull Call<MessageResponse> call,
                                   @NonNull Response<MessageResponse> response) {
                setLoading(false);
                if (response.isSuccessful()) {
                    Toast.makeText(ReportActivity.this, R.string.report_success, Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }
                Toast.makeText(ReportActivity.this, R.string.error_generic, Toast.LENGTH_LONG).show();
            }

            @Override
            public void onFailure(@NonNull Call<MessageResponse> call, @NonNull Throwable t) {
                setLoading(false);
                Toast.makeText(ReportActivity.this,
                        ApiError.message(ReportActivity.this, t), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("categoryPos", categorySpinner.getSelectedItemPosition());
        outState.putInt("severityPos", severitySpinner.getSelectedItemPosition());
        int pos = buildingSpinner.getSelectedItemPosition();
        if (pos > 0 && pos - 1 < buildings.size()) {
            outState.putLong("buildingId", buildings.get(pos - 1).id);
        }
        if (noteInput.getText() != null) {
            outState.putString("note", noteInput.getText().toString());
        }
        if (latitude != null && longitude != null) {
            outState.putDouble("lat", latitude);
            outState.putDouble("lon", longitude);
        }
        if (photoFile != null && photoUri != null) {
            outState.putString("photoPath", photoFile.getAbsolutePath());
            outState.putString("photoUri", photoUri.toString());
        }
    }

    private MultipartBody.Part buildPhotoPart() {
        if (photoFile == null || !photoFile.exists()) {
            return null;
        }
        try {
            File compressed = compress(photoFile);
            RequestBody body = RequestBody.create(compressed, MediaType.parse("image/jpeg"));
            return MultipartBody.Part.createFormData("photo", compressed.getName(), body);
        } catch (Exception e) {
            RequestBody body = RequestBody.create(photoFile, MediaType.parse("image/jpeg"));
            return MultipartBody.Part.createFormData("photo", photoFile.getName(), body);
        }
    }

    private File compress(File source) throws IOException {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(source.getAbsolutePath(), bounds);

        int sample = 1;
        while (bounds.outWidth / sample > 1280 || bounds.outHeight / sample > 1280) {
            sample *= 2;
        }

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sample;
        Bitmap bitmap = BitmapFactory.decodeFile(source.getAbsolutePath(), options);
        if (bitmap == null) {
            return source;
        }

        File out = new File(getCacheDir(), "upload_" + source.getName());
        try (FileOutputStream fos = new FileOutputStream(out)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, fos);
        }
        bitmap.recycle();
        return out;
    }

    private RequestBody text(String value) {
        return RequestBody.create(value == null ? "" : value, MediaType.parse("text/plain"));
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        submitButton.setEnabled(!loading);
        findViewById(R.id.button_take_photo).setEnabled(!loading);
    }
}
