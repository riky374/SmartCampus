package com.example.smartcampus;

import android.app.Application;
import android.preference.PreferenceManager;

import org.osmdroid.config.Configuration;
import org.osmdroid.config.IConfigurationProvider;

import java.io.File;

public class SmartCampusApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        Configuration.getInstance().load(this, PreferenceManager.getDefaultSharedPreferences(this));

        IConfigurationProvider osmdroidConfig = Configuration.getInstance();
        osmdroidConfig.setUserAgentValue(
                "SmartCampus/1.0 (Android; contact: admin@smartcampus.ac.id)");

        File basePath = new File(getFilesDir(), "osmdroid");
        osmdroidConfig.setOsmdroidBasePath(basePath);
        osmdroidConfig.setOsmdroidTileCache(new File(basePath, "tiles"));
    }
}
