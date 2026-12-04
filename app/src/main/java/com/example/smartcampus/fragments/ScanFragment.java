package com.example.smartcampus.fragments;

import android.os.Bundle;
import android.view.*;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class ScanFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        TextView text = new TextView(requireContext());
        text.setText("Halaman Scan Fasilitas");
        text.setTextSize(22);
        text.setGravity(Gravity.CENTER);

        return text;
    }
}
