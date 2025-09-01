package com.rahul.instagramapp;

import android.app.Application;
import android.content.SharedPreferences;
import android.support.v7.app.AppCompatDelegate;

import com.facebook.FacebookSdk;
import com.facebook.appevents.AppEventsLogger;

/**
 * Created by rahul on 8/26/25.
 */

public class MyApplication extends Application {
    @Override public void onCreate(){
        super.onCreate();
//        SharedPreferences prefs = getSharedPreferences("app_prefs",MODE_PRIVATE);
//        int mode = prefs.getInt("night_mode",AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
//        AppCompatDelegate.setDefaultNightMode(mode);

        FacebookSdk.sdkInitialize(getApplicationContext());
        AppEventsLogger.activateApp(this);
    }

}
