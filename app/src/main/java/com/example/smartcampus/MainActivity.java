
package com.example.smartcampus;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.smartcampus.fragments.HomeFragment;
import com.example.smartcampus.fragments.MapFragment;
import com.example.smartcampus.fragments.ScanFragment;
import com.example.smartcampus.fragments.InfoFragment;
import com.example.smartcampus.fragments.ProfileFragment;

public class MainActivity extends AppCompatActivity {

    private TextView navHome, navMap, navScan,
            navInfo, navProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        navHome = findViewById(R.id.nav_home);
        navMap = findViewById(R.id.nav_map);
        navScan = findViewById(R.id.nav_scan);
        navInfo = findViewById(R.id.nav_info);
        navProfile = findViewById(R.id.nav_profile);

        navHome.setOnClickListener(v ->
                openFragment(new HomeFragment(), navHome));

        navMap.setOnClickListener(v ->
                openFragment(new MapFragment(), navMap));

        navScan.setOnClickListener(v ->
                openFragment(new ScanFragment(), navScan));

        navInfo.setOnClickListener(v ->
                openFragment(new InfoFragment(), navInfo));

        navProfile.setOnClickListener(v ->
                openFragment(new ProfileFragment(), navProfile));

        if (savedInstanceState == null) {
            openFragment(new HomeFragment(), navHome);
        }
    }

    private void openFragment(Fragment fragment, TextView selected) {

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();

        TextView[] menus = {
                navHome, navMap, navScan,
                navInfo, navProfile
        };

        for (TextView menu : menus) {
            menu.setTextColor(0xFF777777);
        }

        selected.setTextColor(0xFF176B45);
    }
}
