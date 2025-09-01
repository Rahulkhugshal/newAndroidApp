package com.rahul.instagramapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.support.v7.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class FlashActivity extends AppCompatActivity {

    private static final int SPLASH_TIME = 2000; // 2 seconds splash duration

    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flash);

        auth = FirebaseAuth.getInstance();

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                FirebaseUser currentUser = auth.getCurrentUser();

                if (currentUser != null) {
                    // User is already logged in
                    startActivity(new Intent(FlashActivity.this, MainActivity.class));
                } else {
                    // User not logged in
                    startActivity(new Intent(FlashActivity.this, LoginActivity.class));
                }

                finish(); // close FlashActivity
            }
        }, SPLASH_TIME);
    }
}
