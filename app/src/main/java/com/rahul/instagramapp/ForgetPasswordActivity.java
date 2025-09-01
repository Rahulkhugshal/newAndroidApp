package com.rahul.instagramapp;

import android.support.annotation.NonNull;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.ProviderQueryResult;

public class ForgetPasswordActivity extends AppCompatActivity {

    private EditText emailField;
    private Button resetButton;
    private FirebaseAuth auth;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forget_password);

        emailField = findViewById(R.id.emailField);
        resetButton = findViewById(R.id.resetButton);
        auth        = FirebaseAuth.getInstance();
        progressBar = findViewById(R.id.progressBar);

        resetButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                final String email = emailField.getText().toString().trim();

                if (TextUtils.isEmpty(email)) {
                    Toast.makeText(ForgetPasswordActivity.this,
                            "Enter your registered email", Toast.LENGTH_SHORT).show();
                    return;
                }

                progressBar.setVisibility(View.VISIBLE);

                // ✅ Check if email is registered
                auth.fetchProvidersForEmail(email)
                        .addOnCompleteListener(new OnCompleteListener<ProviderQueryResult>() {
                            @Override
                            public void onComplete(@NonNull Task<ProviderQueryResult> task) {
                                progressBar.setVisibility(View.GONE);

                                if (task.isSuccessful()) {
                                    ProviderQueryResult result = task.getResult();
                                    if (result != null && result.getProviders() != null && !result.getProviders().isEmpty()) {
                                        // Email exists → send reset link
                                        auth.sendPasswordResetEmail(email)
                                                .addOnCompleteListener(new OnCompleteListener<Void>() {
                                                    @Override
                                                    public void onComplete(@NonNull Task<Void> task) {
                                                        if (task.isSuccessful()) {
                                                            Toast.makeText(ForgetPasswordActivity.this,
                                                                    "Password reset instructions sent to your email!",
                                                                    Toast.LENGTH_LONG).show();
                                                        } else {
                                                            Toast.makeText(ForgetPasswordActivity.this,
                                                                    "Failed to send reset email!",
                                                                    Toast.LENGTH_LONG).show();
                                                        }
                                                    }
                                                });
                                    } else {
                                        Toast.makeText(ForgetPasswordActivity.this,
                                                "This email is not registered!",
                                                Toast.LENGTH_LONG).show();
                                    }
                                } else {
                                    Toast.makeText(ForgetPasswordActivity.this,
                                            "Error: " + task.getException().getMessage(),
                                            Toast.LENGTH_LONG).show();
                                }
                            }
                        });

            }
        });
    }
}
