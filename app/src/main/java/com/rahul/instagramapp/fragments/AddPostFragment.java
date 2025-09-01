package com.rahul.instagramapp.fragments;

import android.app.Activity;
import android.app.Fragment;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.support.annotation.NonNull;
import android.text.TextUtils;
import android.util.Base64;
import android.view.View;
import android.view.ViewGroup;
import  android.view.LayoutInflater;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.rahul.instagramapp.R;
import com.rahul.instagramapp.api.ImgBBResponse;
import com.rahul.instagramapp.api.ImgBBService;
import com.rahul.instagramapp.api.RetrofitClient;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Created by rahul on 7/12/25.
 */

public class AddPostFragment extends Fragment {

    private  static final int PICK_IMAGE_REQUEST=1;
    private Uri imageUri;

    private ImageView imagePreview;
    private EditText editCaption;
    private Button buttonSelectImage,buttonUploadPost;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
            public View onCreateView(LayoutInflater inflator, ViewGroup container, Bundle savedInstanceState){
            View view = inflator.inflate(R.layout.fragment_add_post,container,false);
            imagePreview = view.findViewById(R.id.image_preview);
            editCaption = view.findViewById(R.id.edit_caption);
            buttonSelectImage = view.findViewById(R.id.button_select_image);
            buttonUploadPost    = view.findViewById(R.id.button_upload_post);

            db = FirebaseFirestore.getInstance();
            auth = FirebaseAuth.getInstance();

            buttonSelectImage.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    openImagePicker();
                }
            });
//            Handle post button
            buttonUploadPost.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                uploadPost();
                }
            });
        return view;
    }

    private void openImagePicker(){
        Intent intent= new Intent(Intent.ACTION_PICK,MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent,PICK_IMAGE_REQUEST);

    }
    @Override
    public void onActivityResult(int requestCode,int resultCode,Intent data){
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode==PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data!=null && data.getData()!=null){
            imageUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getActivity().getContentResolver(),imageUri);
                imagePreview.setImageBitmap(bitmap);
            }catch (IOException e){
                e.printStackTrace();
            }
        }
    }

    private void uploadPost(){
        final String caption = editCaption.getText().toString().trim();
        final String uid = auth.getCurrentUser().getUid();

        if(imageUri == null || TextUtils.isEmpty(caption)){
            Toast.makeText(getContext(),"Image and caption are required",Toast.LENGTH_SHORT).show();
            return;
        }
        try{
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(getActivity().getContentResolver(),imageUri);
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

                        // 👇 Now upload post data with this imageUrl to Firestore
                        savePostToFirestore(imageUrl, caption, uid);
                    } else {
                        Toast.makeText(getContext(), "Failed to upload image", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(retrofit2.Call<ImgBBResponse> call, Throwable t) {
                    Toast.makeText(getContext(), "Upload error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });

        }catch (IOException e){
            e.printStackTrace();
            Toast.makeText(getContext(),"Image processing failed",Toast.LENGTH_SHORT).show();
        }
    }

    private void savePostToFirestore(final String imageUrl, final String caption, final String uid) {
        db.collection("users").document(uid).get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot documentSnapshot) {
                        String name = documentSnapshot.getString("name");
                        String profileUrl = documentSnapshot.getString("profileUrl");

                        Map<String, Object> post = new HashMap<>();
                        post.put("imageUrl", imageUrl); // ✅ HTTP ImgBB URL
                        post.put("caption", caption);
                        post.put("timestamp", new Date());
                        post.put("uid", uid);
                        post.put("profileUrl", profileUrl);
                        post.put("name", name);

                        db.collection("posts").add(post)
                                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                                    @Override
                                    public void onSuccess(DocumentReference documentReference) {
                                        documentReference.update("postId", documentReference.getId());
                                        Toast.makeText(getContext(), "Posted Successfully", Toast.LENGTH_SHORT).show();
                                        imagePreview.setImageResource(R.drawable.ic_placeholder_post);
                                        editCaption.setText("");
                                    }
                                });
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(getContext(), "Failed to post", Toast.LENGTH_SHORT).show();
                    }
                });
    }

}
