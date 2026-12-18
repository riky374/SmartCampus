package com.example.smartcampus.fragments;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.ListView;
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
import com.google.android.material.textfield.TextInputEditText;

import org.osmdroid.tileprovider.tilesource.ITileSource;
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.util.MapTileIndex;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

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
    private TextInputEditText mapSearchInput;
    private ListView mapSearchResults;
    private TextView mapSearchNoResult;
    private ApiService api;
    private final List<Building> cachedBuildings = new ArrayList<>();
    private final List<Building> filteredBuildings = new ArrayList<>();
    private ArrayAdapter<Building> searchAdapter;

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
        mapSearchInput = view.findViewById(R.id.map_search_input);
        mapSearchResults = view.findViewById(R.id.map_search_results);
        mapSearchNoResult = view.findViewById(R.id.map_search_no_result);

        mapView.setTileSource(ESRI_IMAGERY);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(DEFAULT_ZOOM);
        mapView.getController().setCenter(DEFAULT_CENTER);

        setupSearch();
        if (savedInstanceState != null) {
            String savedQuery = savedInstanceState.getString("map_search_query");
            if (savedQuery != null) {
                mapSearchInput.setText(savedQuery);
            }
        }

        loadBuildings();
    }

    private void setupSearch() {
        searchAdapter = new ArrayAdapter<Building>(
                requireContext(), android.R.layout.simple_list_item_1, filteredBuildings) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View item = super.getView(position, convertView, parent);
                Building building = getItem(position);
                if (item instanceof TextView && building != null) {
                    ((TextView) item).setText(building.name + " (" + building.code + ")");
                }
                return item;
            }
        };
        mapSearchResults.setAdapter(searchAdapter);

        mapSearchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                applyFilter(s == null ? "" : s.toString());
            }
        });

        mapSearchResults.setOnItemClickListener((parent, view, position, id) -> {
            if (position < 0 || position >= filteredBuildings.size()) {
                return;
            }
            selectBuilding(filteredBuildings.get(position));
        });

        mapSearchInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH && !filteredBuildings.isEmpty()) {
                selectBuilding(filteredBuildings.get(0));
                return true;
            }
            return false;
        });
    }

    private void selectBuilding(Building building) {
        mapSearchInput.setText(building.name);
        mapSearchResults.setVisibility(View.GONE);
        mapSearchNoResult.setVisibility(View.GONE);

        InputMethodManager imm = (InputMethodManager) requireContext()
                .getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(mapSearchInput.getWindowToken(), 0);
        }

        focusBuilding(building);
    }

    private void applyFilter(String query) {
        filteredBuildings.clear();
        String keyword = query == null ? "" : query.trim().toLowerCase(Locale.US);

        if (keyword.isEmpty()) {
            mapSearchResults.setVisibility(View.GONE);
            mapSearchNoResult.setVisibility(View.GONE);
            searchAdapter.notifyDataSetChanged();
            return;
        }

        for (Building building : cachedBuildings) {
            if (contains(building.name, keyword)
                    || contains(building.code, keyword)
                    || contains(building.category, keyword)) {
                filteredBuildings.add(building);
            }
        }

        boolean hasResult = !filteredBuildings.isEmpty();
        searchAdapter.notifyDataSetChanged();
        mapSearchResults.setVisibility(hasResult ? View.VISIBLE : View.GONE);
        mapSearchNoResult.setVisibility(hasResult ? View.GONE : View.VISIBLE);
    }

    private boolean contains(String value, String keyword) {
        return value != null && value.toLowerCase(Locale.US).contains(keyword);
    }

    private void focusBuilding(Building building) {
        mapView.getController().setZoom(Math.max(DEFAULT_ZOOM, 18.0));
        mapView.getController().setCenter(new GeoPoint(building.latitude, building.longitude));
        mapView.invalidate();
        showBuildingDialog(building);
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
                cachedBuildings.clear();
                if (buildings != null) {
                    cachedBuildings.addAll(buildings);
                }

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
                cachedBuildings.clear();
                applyFilter(mapSearchInput.getText() == null
                        ? "" : mapSearchInput.getText().toString());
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

        applyFilter(mapSearchInput.getText() == null
                ? "" : mapSearchInput.getText().toString());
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
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (mapSearchInput != null) {
            Editable query = mapSearchInput.getText();
            outState.putString("map_search_query", query == null ? "" : query.toString());
        }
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
