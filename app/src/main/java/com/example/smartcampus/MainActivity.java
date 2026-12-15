package com.example.smartcampus;

import android.os.Bundle;

import androidx.annotation.IdRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.smartcampus.fragments.HomeFragment;
import com.example.smartcampus.fragments.InfoFragment;
import com.example.smartcampus.fragments.MapFragment;
import com.example.smartcampus.fragments.ProfileFragment;
import com.example.smartcampus.fragments.ScanFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private static final String TAG_HOME = "tab_home";
    private static final String TAG_MAP = "tab_map";
    private static final String TAG_SCAN = "tab_scan";
    private static final String TAG_INFO = "tab_info";
    private static final String TAG_PROFILE = "tab_profile";

    private static final String[] ALL_TAGS = {
            TAG_HOME, TAG_MAP, TAG_SCAN, TAG_INFO, TAG_PROFILE
    };

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottom_nav);
        bottomNav.setOnItemSelectedListener(item -> {
            showTab(item.getItemId());
            return true;
        });

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_home);
        }
    }

    public void selectTab(@IdRes int itemId) {
        bottomNav.setSelectedItemId(itemId);
    }

    private String tagFor(@IdRes int itemId) {
        if (itemId == R.id.nav_map) {
            return TAG_MAP;
        }
        if (itemId == R.id.nav_scan) {
            return TAG_SCAN;
        }
        if (itemId == R.id.nav_info) {
            return TAG_INFO;
        }
        if (itemId == R.id.nav_profile) {
            return TAG_PROFILE;
        }
        return TAG_HOME;
    }

    private Fragment createFragment(@IdRes int itemId) {
        if (itemId == R.id.nav_map) {
            return new MapFragment();
        }
        if (itemId == R.id.nav_scan) {
            return new ScanFragment();
        }
        if (itemId == R.id.nav_info) {
            return new InfoFragment();
        }
        if (itemId == R.id.nav_profile) {
            return new ProfileFragment();
        }
        return new HomeFragment();
    }

    private void showTab(@IdRes int itemId) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        String targetTag = tagFor(itemId);
        Fragment target = fragmentManager.findFragmentByTag(targetTag);

        FragmentTransaction transaction = fragmentManager.beginTransaction();

        for (String tag : ALL_TAGS) {
            Fragment existing = fragmentManager.findFragmentByTag(tag);
            if (existing != null && existing != target) {
                transaction.hide(existing);
            }
        }

        if (target == null) {
            target = createFragment(itemId);
            transaction.add(R.id.fragment_container, target, targetTag);
        } else {
            transaction.show(target);
        }

        transaction.commit();
    }
}
