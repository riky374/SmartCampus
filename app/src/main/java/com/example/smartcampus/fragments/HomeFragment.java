package com.example.smartcampus.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.smartcampus.MainActivity;
import com.example.smartcampus.R;
import com.example.smartcampus.data.ApiClient;
import com.example.smartcampus.data.ApiService;
import com.example.smartcampus.data.TokenStore;
import com.example.smartcampus.data.model.Announcement;
import com.example.smartcampus.data.model.AnnouncementListResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    private ApiService api;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        api = ApiClient.get(requireContext());

        TextView greeting = view.findViewById(R.id.home_greeting);
        TokenStore tokenStore = new TokenStore(requireContext());
        String name = tokenStore.getName();
        greeting.setText(getString(R.string.home_greeting,
                name.isEmpty() ? "Mahasiswa" : name));

        view.findViewById(R.id.button_map).setOnClickListener(v -> openTab(R.id.nav_map));
        view.findViewById(R.id.button_scan).setOnClickListener(v -> openTab(R.id.nav_scan));
        view.findViewById(R.id.button_info).setOnClickListener(v -> openTab(R.id.nav_info));
        view.findViewById(R.id.button_profile).setOnClickListener(v -> openTab(R.id.nav_profile));

        view.findViewById(R.id.home_latest_card).setOnClickListener(v -> openTab(R.id.nav_info));

        loadLatestAnnouncement(view);
    }

    private void openTab(int itemId) {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).selectTab(itemId);
        }
    }

    private void loadLatestAnnouncement(View view) {
        View card = view.findViewById(R.id.home_latest_card);
        TextView empty = view.findViewById(R.id.home_latest_empty);
        TextView category = view.findViewById(R.id.home_latest_category);
        TextView title = view.findViewById(R.id.home_latest_title);
        TextView body = view.findViewById(R.id.home_latest_body);

        api.announcements().enqueue(new Callback<AnnouncementListResponse>() {
            @Override
            public void onResponse(@NonNull Call<AnnouncementListResponse> call,
                                   @NonNull Response<AnnouncementListResponse> response) {
                if (!isAdded()) {
                    return;
                }

                List<Announcement> items = response.body() == null ? null : response.body().items;

                if (!response.isSuccessful() || items == null || items.isEmpty()) {
                    card.setVisibility(View.GONE);
                    empty.setVisibility(View.VISIBLE);
                    return;
                }

                Announcement latest = items.get(0);
                category.setText(latest.category);
                title.setText(latest.title);
                body.setText(latest.body);
                card.setVisibility(View.VISIBLE);
                empty.setVisibility(View.GONE);
            }

            @Override
            public void onFailure(@NonNull Call<AnnouncementListResponse> call,
                                  @NonNull Throwable t) {
                if (!isAdded()) {
                    return;
                }
                card.setVisibility(View.GONE);
                empty.setVisibility(View.VISIBLE);
            }
        });
    }
}
