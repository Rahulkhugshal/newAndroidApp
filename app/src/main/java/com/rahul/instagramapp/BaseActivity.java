package com.rahul.instagramapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.design.widget.FloatingActionButton;
import android.support.design.widget.Snackbar;
import android.support.v4.content.ContextCompat;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.view.View;

public class BaseActivity extends AppCompatActivity {

    protected SharedPreferences prefs;

    @Override protected void onResume(){
        super.onResume();
        prefs = getSharedPreferences("settings",MODE_PRIVATE);
        boolean isDark = prefs.getBoolean("dark_toolbar",false);
        applyToolbarTheme(isDark);
    }

    protected void applyToolbarTheme(boolean isDark){
        Toolbar toolbar = findViewById(R.id.toolbar);
        if(toolbar !=null){
            if(isDark){
                toolbar.setBackgroundColor(ContextCompat.getColor(this,R.color.darkToolbar));
                toolbar.setTitleTextColor(ContextCompat.getColor(this,R.color.toolbarTextDark));
            }else{
                toolbar.setBackgroundColor(ContextCompat.getColor(this, R.color.lightToolbar));
                toolbar.setTitleTextColor(ContextCompat.getColor(this, R.color.toolbarTextLight));
            }
        }
    }

}
