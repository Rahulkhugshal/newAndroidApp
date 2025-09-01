package com.rahul.instagramapp;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.provider.MediaStore;
import android.support.annotation.NonNull;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.Toolbar;
import android.text.TextUtils;
import android.util.Base64;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.rahul.instagramapp.api.ApiClient;
import com.rahul.instagramapp.api.ImgBBApi;
import com.rahul.instagramapp.api.ImgBBResponse;
import com.rahul.instagramapp.api.ImgBBService;
import com.rahul.instagramapp.api.RetrofitClient;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditProfileActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST= 1;
    public ImageView imageProfile;
    private Button btnSave;
    private EditText editName;

    private Uri imageUri;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private ProgressDialog progressDialog;
    private String currentImageUrl;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);
//      setup Toolbar with back arrow

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if(getSupportActionBar() != null){
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowCustomEnabled(true);

        }
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        imageProfile = findViewById(R.id.imageProfile);
        editName =findViewById(R.id.editName);

        btnSave = findViewById(R.id.btnSave);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Updating profile....");
        loadUserInfo();

        imageProfile.setOnClickListener(new View.OnClickListener(){

            @Override
            public void onClick(View v){
                pickImageFromGalley();
            }

        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                updateProfile();
            }
        });
    }

    @Override public boolean onOptionsItemSelected(MenuItem item){
        if(item.getItemId()==android.R.id.home){
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    private void loadUserInfo(){

        String uid = auth.getCurrentUser().getUid();
        db.collection("users").document(uid).get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot documentSnapshot) {
                        if (documentSnapshot.exists()) {
                            String name = documentSnapshot.getString("name");
                            currentImageUrl = documentSnapshot.getString("profileUrl");

                            editName.setText(name);
                            Glide.with(EditProfileActivity.this).load(currentImageUrl).into(imageProfile);
                        }
                    }
                });

    }

    private void pickImageFromGalley(){
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent,PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();

            // Load selected image directly into ImageView with Glide
            Glide.with(this)
                    .load(imageUri)
                    .centerCrop()
                    .into(imageProfile);
        }
    }


    private void updateProfile(){
        final String name = editName.getText().toString().trim();


        if(TextUtils.isEmpty(name)){
            editName.setError("Name is required");
            return;
        }


        progressDialog.show();

        if (imageUri != null) {
            progressDialog.show();

            // Convert Uri to Base64 string for ImgBB
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(),imageUri);
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                bitmap = Bitmap.createScaledBitmap(bitmap, 800, 800, true);
                bitmap.compress(Bitmap.CompressFormat.JPEG,100,baos);
                byte [] imageBytes= baos.toByteArray();
                String base64Image = Base64.encodeToString(imageBytes,Base64.DEFAULT);

                //imageBB api key
                String apiKey = "269e80a2e3f4d1782eb8354f26254f68";

                ImgBBService service = RetrofitClient.getClient().create(ImgBBService.class);
                service.uploadImage(apiKey,base64Image)
                        .enqueue(new retrofit2.Callback<ImgBBResponse>(){
                            @Override
                            public void onResponse(retrofit2.Call<ImgBBResponse> call, retrofit2.Response<ImgBBResponse> response) {
                                if (response.isSuccessful() && response.body() != null && response.body().success) {
                                    String imageUrl = response.body().data.url;
                                     String name = editName.getText().toString().trim();
                            // Save to Firestore
                           saveProfile(imageUrl,name);
                        } else {
                            progressDialog.dismiss();
                            Toast.makeText(EditProfileActivity.this, "Upload failed", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ImgBBResponse> call, Throwable t) {
                        progressDialog.dismiss();
                        Toast.makeText(EditProfileActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (IOException e) {
                progressDialog.dismiss();
                e.printStackTrace();
            }
        }



    }
    private void saveProfile(final String imageUrl, final String name) {
        String uid = auth.getCurrentUser().getUid();

        Map<String, Object> updates = new HashMap<>();
        updates.put("name", name);

        // If new image uploaded, use it; otherwise keep old image
        if (imageUrl != null) {
            updates.put("profileUrl", imageUrl);
        } else if (currentImageUrl != null) {
            updates.put("profileUrl", currentImageUrl);
        }

        db.collection("users").document(uid)
                .update(updates)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        progressDialog.dismiss();
                        if (task.isSuccessful()) {
                            Toast.makeText(EditProfileActivity.this, "Profile updated", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(EditProfileActivity.this, "Update failed", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }





}





