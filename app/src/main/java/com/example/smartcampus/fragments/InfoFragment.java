package com.example.smartcampus.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.smartcampus.R;
import com.example.smartcampus.data.ApiClient;
import com.example.smartcampus.data.ApiError;
import com.example.smartcampus.data.ApiService;
import com.example.smartcampus.data.model.Announcement;
import com.example.smartcampus.data.model.AnnouncementListResponse;
import com.example.smartcampus.ui.adapters.AnnouncementAdapter;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InfoFragment extends Fragment {

    private ApiService api;
    private AnnouncementAdapter adapter;
    private SwipeRefreshLayout refreshLayout;
    private ProgressBar progressBar;
    private TextView emptyView;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_info, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        api = ApiClient.get(requireContext());
        refreshLayout = view.findViewById(R.id.info_refresh);
        progressBar = view.findViewById(R.id.info_progress);
        emptyView = view.findViewById(R.id.info_empty);

        RecyclerView recyclerView = view.findViewById(R.id.info_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new AnnouncementAdapter(this::showDetail);
        recyclerView.setAdapter(adapter);

        refreshLayout.setOnRefreshListener(this::loadAnnouncements);

        loadAnnouncements();
    }

    private void loadAnnouncements() {
        if (adapter.getItemCount() == 0) {
            progressBar.setVisibility(View.VISIBLE);
        }
        emptyView.setVisibility(View.GONE);

        api.announcements().enqueue(new Callback<AnnouncementListResponse>() {
            @Override
            public void onResponse(@NonNull Call<AnnouncementListResponse> call,
                                   @NonNull Response<AnnouncementListResponse> response) {
                if (!isAdded()) {
                    return;
                }

                progressBar.setVisibility(View.GONE);
                refreshLayout.setRefreshing(false);

                List<Announcement> items = response.body() == null ? null : response.body().items;

                if (!response.isSuccessful()) {
                    adapter.submit(null);
                    showEmpty(ApiError.message(requireContext(), response), true);
                    return;
                }

                if (items == null || items.isEmpty()) {
                    adapter.submit(null);
                    showEmpty(getString(R.string.empty_announcements), false);
                    return;
                }

                adapter.submit(items);
                emptyView.setVisibility(View.GONE);
            }

            @Override
            public void onFailure(@NonNull Call<AnnouncementListResponse> call,
                                  @NonNull Throwable t) {
                if (!isAdded()) {
                    return;
                }

                progressBar.setVisibility(View.GONE);
                refreshLayout.setRefreshing(false);
                adapter.submit(null);
                showEmpty(ApiError.message(requireContext(), t), true);
            }
        });
    }

    private void showEmpty(String message, boolean isError) {
        emptyView.setVisibility(View.VISIBLE);
        emptyView.setText(message);
        emptyView.setTextColor(ContextCompat.getColor(
                requireContext(), isError ? R.color.accent_red : R.color.text_muted));
    }

    private void showDetail(Announcement announcement) {
        new AlertDialog.Builder(requireContext())
                .setTitle(announcement.title)
                .setMessage(announcement.category + "\n\n" + announcement.body)
                .setPositiveButton("Tutup", null)
                .show();
    }
}
