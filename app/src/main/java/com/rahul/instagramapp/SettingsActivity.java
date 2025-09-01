package com.rahul.instagramapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.v4.content.ContextCompat;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.app.AppCompatDelegate;
import android.support.v7.widget.Toolbar;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;

public class SettingsActivity extends BaseActivity {

    private TextView optionEditProfile, optionChangePassword, optionLogout;
    private Switch switchDarkMode;
    private SharedPreferences prefs;
    private Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        switchDarkMode = findViewById(R.id.switch_dark_mode);
        toolbar = findViewById(R.id.toolbar);

        prefs = getSharedPreferences("settings", MODE_PRIVATE);
        boolean isDark = prefs.getBoolean("dark_toolbar", false);
        switchDarkMode.setChecked(isDark);

        // Apply saved toolbar theme at startup
        applyToolbarTheme(isDark);

        switchDarkMode.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                SharedPreferences.Editor editor = prefs.edit();
                editor.putBoolean("dark_toolbar", isChecked);
                editor.apply();

                // Refresh toolbar in this activity
                applyToolbarTheme(isChecked);
            }
        });

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Settings");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // back arrow
        }

        optionChangePassword = findViewById(R.id.option_change_password);
        optionEditProfile = findViewById(R.id.option_edit_profile);
        optionLogout = findViewById(R.id.option_logout);

        optionEditProfile.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Intent intent = new Intent(SettingsActivity.this, EditProfileActivity.class);
                intent.putExtra("edit_mode", true);
                startActivity(intent);
            }
        });

        optionChangePassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(SettingsActivity.this, ChangePasswordActivity.class);
                startActivity(intent);
            }
        });

        optionLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                FirebaseAuth.getInstance().signOut();
                com.facebook.login.LoginManager.getInstance().logOut();

                Toast.makeText(SettingsActivity.this, "Logged Out ", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(SettingsActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
    }

    // ✅ Proper method (outside onCreate)
    public void applyToolbarTheme(boolean isDark) {
        if (toolbar != null) {
            if (isDark) {
                toolbar.setBackgroundColor(ContextCompat.getColor(this, R.color.darkToolbar));
                toolbar.setTitleTextColor(ContextCompat.getColor(this, R.color.toolbarTextDark));
                // ✅ change back arrow tint (navigation icon)
                if (toolbar.getNavigationIcon() != null) {
                    toolbar.getNavigationIcon().setTint(
                            ContextCompat.getColor(this, R.color.toolbarTextDark)
                    );
                }

                // ✅ change overflow menu (3-dot icon) tint
                if (toolbar.getOverflowIcon() != null) {
                    toolbar.getOverflowIcon().setTint(
                            ContextCompat.getColor(this, R.color.toolbarTextDark)
                    );
                }
            } else {
                toolbar.setBackgroundColor(ContextCompat.getColor(this, R.color.lightToolbar));
                toolbar.setTitleTextColor(ContextCompat.getColor(this, R.color.toolbarTextLight));

                // ✅ change back arrow tint (navigation icon)
                if (toolbar.getNavigationIcon() != null) {
                    toolbar.getNavigationIcon().setTint(
                            ContextCompat.getColor(this, R.color.toolbarTextLight)
                    );
                }

                // ✅ change overflow menu (3-dot icon) tint
                if (toolbar.getOverflowIcon() != null) {
                    toolbar.getOverflowIcon().setTint(
                            ContextCompat.getColor(this, R.color.toolbarTextLight)
                    );
                }
            }
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
