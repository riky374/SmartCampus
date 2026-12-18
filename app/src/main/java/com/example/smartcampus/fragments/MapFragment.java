package com.example.smartcampus.fragments;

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
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;

import com.example.smartcampus.R;
import com.example.smartcampus.data.ApiClient;
import com.example.smartcampus.data.ApiError;
import com.example.smartcampus.data.ApiService;
import com.example.smartcampus.data.model.Building;
import com.example.smartcampus.data.model.BuildingListResponse;

import org.osmdroid.tileprovider.tilesource.ITileSource;
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.util.MapTileIndex;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MapFragment extends Fragment {

    private static final GeoPoint DEFAULT_CENTER = new GeoPoint(-7.8015464, 110.3924073);
    private static final double DEFAULT_ZOOM = 16.5;

    private static final ITileSource ESRI_IMAGERY = new OnlineTileSourceBase(
            "Esri World Imagery", 0, 19, 256, "",
            new String[]{"https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/"}) {
        @Override
        public String getTileURLString(long mapTileIndex) {
            return getBaseUrl()
                    + MapTileIndex.getZoom(mapTileIndex) + "/"
                    + MapTileIndex.getY(mapTileIndex) + "/"
                    + MapTileIndex.getX(mapTileIndex);
        }
    };

    private MapView mapView;
    private ProgressBar progressBar;
    private TextView emptyView;
    private ApiService api;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_map, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        api = ApiClient.get(requireContext());
        progressBar = view.findViewById(R.id.map_progress);
        emptyView = view.findViewById(R.id.map_empty);
        mapView = view.findViewById(R.id.map_view);

        mapView.setTileSource(ESRI_IMAGERY);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(DEFAULT_ZOOM);
        mapView.getController().setCenter(DEFAULT_CENTER);

        loadBuildings();
    }

    private void loadBuildings() {
        progressBar.setVisibility(View.VISIBLE);
        emptyView.setVisibility(View.GONE);

        api.buildings().enqueue(new Callback<BuildingListResponse>() {
            @Override
            public void onResponse(@NonNull Call<BuildingListResponse> call,
                                   @NonNull Response<BuildingListResponse> response) {
                if (!isAdded()) {
                    return;
                }

                progressBar.setVisibility(View.GONE);

                List<Building> buildings = response.body() == null ? null : response.body().items;

                if (!response.isSuccessful() || buildings == null || buildings.isEmpty()) {
                    emptyView.setVisibility(View.VISIBLE);
                    return;
                }

                renderMarkers(buildings);
            }

            @Override
            public void onFailure(@NonNull Call<BuildingListResponse> call, @NonNull Throwable t) {
                if (!isAdded()) {
                    return;
                }
                progressBar.setVisibility(View.GONE);
                emptyView.setVisibility(View.VISIBLE);
                Toast.makeText(requireContext(),
                        ApiError.message(requireContext(), t), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void renderMarkers(List<Building> buildings) {
        mapView.getOverlays().clear();

        for (Building building : buildings) {
            Marker marker = new Marker(mapView);
            marker.setPosition(new GeoPoint(building.latitude, building.longitude));
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            marker.setIcon(ResourcesCompat.getDrawable(
                    getResources(), R.drawable.ic_map_marker, null));
            marker.setTitle(building.name);
            marker.setSnippet(building.description);
            marker.setOnMarkerClickListener((m, map) -> {
                showBuildingDialog(building);
                return true;
            });
            mapView.getOverlays().add(marker);
        }

        Building first = buildings.get(0);
        mapView.getController().setCenter(new GeoPoint(first.latitude, first.longitude));
        mapView.invalidate();
    }

    private void showBuildingDialog(Building building) {
        String category = building.category == null ? "" : building.category;
        String description = building.description == null ? "" : building.description;

        new AlertDialog.Builder(requireContext())
                .setTitle(building.name)
                .setMessage(category + " • " + building.code + "\n\n" + description)
                .setPositiveButton("Tutup", null)
                .show();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mapView != null) {
            mapView.onResume();
        }
    }

    @Override
    public void onPause() {
        if (mapView != null) {
            mapView.onPause();
        }
        super.onPause();
    }

    @Override
    public void onDestroyView() {
        if (mapView != null) {
            mapView.onDetach();
            mapView = null;
        }
        super.onDestroyView();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (mapView == null) {
            return;
        }
        if (hidden) {
            mapView.onPause();
        } else {
            mapView.onResume();
        }
    }
}
