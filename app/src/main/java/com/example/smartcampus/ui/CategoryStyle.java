package com.example.smartcampus.ui;

import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.smartcampus.R;

import java.util.Locale;

public final class CategoryStyle {

    private CategoryStyle() {
    }

    public static void apply(TextView view, String category) {
        String value = category == null ? "" : category.toLowerCase(Locale.getDefault());

        int background;
        int textColor;
        if (value.contains("fasilitas")) {
            background = R.drawable.bg_category_fasilitas;
            textColor = R.color.white;
        } else if (value.contains("berita")) {
            background = R.drawable.bg_category_berita;
            textColor = R.color.white;
        } else if (value.contains("info") || value.contains("pengumuman")) {
            background = R.drawable.bg_category_info;
            textColor = R.color.text_primary;
        } else {
            background = R.drawable.bg_category_akademik;
            textColor = R.color.white;
        }

        view.setBackgroundResource(background);
        view.setTextColor(ContextCompat.getColor(view.getContext(), textColor));
    }
}
