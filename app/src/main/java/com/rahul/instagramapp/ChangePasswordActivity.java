package com.rahul.instagramapp;

import android.support.annotation.NonNull;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.Toolbar;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.EmailAuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ChangePasswordActivity extends AppCompatActivity {

    private EditText editOldPassword,editNewPassword,editConfirmPassword;
    private Button btnUpdatePassword;
    private FirebaseAuth auth;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);

        editOldPassword = findViewById(R.id.editOldPassowrd);
        editNewPassword =  findViewById(R.id.editNewPassword);
        editConfirmPassword= findViewById(R.id.editConfirmPassword);
        btnUpdatePassword = findViewById(R.id.btnUpdatePassword);

        auth = FirebaseAuth.getInstance();

//        onclickListner on button
        btnUpdatePassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                updatePassword();
            }
        });

    }

    public void updatePassword(){
        final String oldPassword = editOldPassword.getText().toString().trim();
        final String newPassword = editNewPassword.getText().toString().trim();
        String confirmPassword =  editConfirmPassword.getText().toString().trim();

        if(TextUtils.isEmpty(oldPassword) || TextUtils.isEmpty(newPassword) || TextUtils.isEmpty(confirmPassword)){
            Toast.makeText(this,"All fields are required ",Toast.LENGTH_SHORT).show();
            return;
        }

        if(!newPassword.equals(confirmPassword)){
            Toast.makeText(this,"Password do not match",Toast.LENGTH_SHORT).show();
            return;
        }

        final FirebaseUser user = auth.getCurrentUser();
        if(user !=null && user.getEmail() !=null){
//            reauthenticate with old password
            user.reauthenticate(EmailAuthProvider.getCredential(user.getEmail(),oldPassword))
                    .addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if (task.isSuccessful()) {
                                // Update password
                                user.updatePassword(newPassword)
                                        .addOnCompleteListener(new OnCompleteListener<Void>() {
                                            @Override
                                            public void onComplete(@NonNull Task<Void> updateTask) {
                                                if (updateTask.isSuccessful()) {
                                                    Toast.makeText(ChangePasswordActivity.this, "Password updated successfully", Toast.LENGTH_SHORT).show();
                                                    finish();
                                                } else {
                                                    Toast.makeText(ChangePasswordActivity.this, "Failed: " + updateTask.getException().getMessage(), Toast.LENGTH_SHORT).show();
                                                }
                                            }
                                        });
                            } else {
                                Toast.makeText(ChangePasswordActivity.this, "Old password is incorrect", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });

        }



    }


//    back pressed
    @Override public boolean onSupportNavigateUp(){
        onBackPressed();
        return true;
    }





}
