package com.example.smartcampus.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartcampus.R;
import com.example.smartcampus.data.model.Announcement;
import com.example.smartcampus.ui.CategoryStyle;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AnnouncementAdapter extends RecyclerView.Adapter<AnnouncementAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Announcement announcement);
    }

    private final List<Announcement> items = new ArrayList<>();
    private final OnItemClickListener listener;

    public AnnouncementAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void submit(List<Announcement> announcements) {
        items.clear();
        if (announcements != null) {
            items.addAll(announcements);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_announcement, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Announcement item = items.get(position);
        holder.category.setText(item.category);
        CategoryStyle.apply(holder.category, item.category);
        holder.title.setText(item.title);
        holder.preview.setText(item.body);
        holder.date.setText(formatDate(item.publishedAt));
        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    private String formatDate(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        SimpleDateFormat input = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        SimpleDateFormat output = new SimpleDateFormat("dd MMM yyyy", new Locale("id", "ID"));
        try {
            Date date = input.parse(raw);
            return date == null ? raw : output.format(date);
        } catch (ParseException e) {
            return raw;
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView category;
        final TextView title;
        final TextView preview;
        final TextView date;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            category = itemView.findViewById(R.id.announcement_category);
            title = itemView.findViewById(R.id.announcement_title);
            preview = itemView.findViewById(R.id.announcement_preview);
            date = itemView.findViewById(R.id.announcement_date);
        }
    }
}
