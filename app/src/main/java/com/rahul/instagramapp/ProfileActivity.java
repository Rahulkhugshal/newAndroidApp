package com.rahul.instagramapp;

import android.content.DialogInterface;
import android.support.annotation.NonNull;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.PopupMenu;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseException;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.rahul.instagramapp.adapter.PostGridAdapter;
import com.rahul.instagramapp.models.Post;

import java.util.ArrayList;
import java.util.List;

public class ProfileActivity extends AppCompatActivity {

    private ImageView imageProfile;
    private TextView textName ,textEmail,textPostCount,textFollowerCount,textFollowingCount,textBio;
    private FirebaseFirestore db;
    private RecyclerView recyclerUserPosts;
    private List<Post> postList;
    private PostGridAdapter postGridAdapter;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        recyclerUserPosts = findViewById(R.id.recyclerUserPosts);
        postList = new ArrayList<>();
        postGridAdapter = new PostGridAdapter(this,postList);

        recyclerUserPosts.setLayoutManager(new GridLayoutManager(this,3));
        recyclerUserPosts.setAdapter(postGridAdapter);


        imageProfile = findViewById(R.id.imageProfile);
        textName    =  findViewById(R.id.textName);
        textEmail   =  findViewById(R.id.textEmail);
        textBio     =   findViewById(R.id.textBio);
        textPostCount = findViewById(R.id.textPostCount);
        textFollowerCount = findViewById(R.id.textFollowerCount);
        textFollowingCount = findViewById(R.id.textFollowingCount);
        db = FirebaseFirestore.getInstance();


        // load bio dynamically


        final String userId = getIntent().getStringExtra("uid");
        final DocumentReference userRef = FirebaseFirestore.getInstance().collection("users").document(userId);
        userRef.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot documentSnapshot) {
                    if(documentSnapshot.exists()){
                        String bio = documentSnapshot.getString("bio");
                        if(bio !=null && !bio.trim().isEmpty()){
                            textBio.setText(bio);
                        }else{
                            textBio.setText("No bio set");
                        }
                    }
            }
        });

        if(userId !=null){
            loadUserInfo(userId);
        }

        loadUserPosts(userId);

        loadPostCount(userId);
        loadFollowerCount(userId);
        loadFollowingCount(userId);



    }



    private void loadUserPosts(String userId) {
        db.collection("posts")
                .whereEqualTo("uid", userId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        postList.clear();
                        if (task.isSuccessful() && task.getResult() != null) {
                            List<DocumentSnapshot> documents = task.getResult().getDocuments();
                            if (documents.isEmpty()) {

                                recyclerUserPosts.setVisibility(RecyclerView.GONE);
                                Log.d("ProfileActivity", "No posts found for this user");
                                postGridAdapter.notifyDataSetChanged();
                                return;
                            }

                            for (DocumentSnapshot snapshot : documents) {
                                final Post post = snapshot.toObject(Post.class);
                                if (post != null) {
                                    final String postId = snapshot.getId();
                                    db.collection("posts").document(postId)
                                            .collection("comments").get()
                                            .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                                                @Override
                                                public void onSuccess(QuerySnapshot commentSnap) {
                                                    int commentCount = commentSnap.size();
                                                    post.setCommentCount(commentCount);
                                                    postList.add(post);

                                                    // Once a post is added, ensure UI updates properly
                                                    if (!postList.isEmpty()) {

                                                        recyclerUserPosts.setVisibility(RecyclerView.VISIBLE);
                                                    }

                                                    postGridAdapter.notifyDataSetChanged();
                                                }
                                            });
                                }
                            }
                        } else {
                            Log.e("ProfileActivity", "Error fetching posts: " + task.getException());

                            recyclerUserPosts.setVisibility(RecyclerView.GONE);
                        }
                    }
                });
    }

    private void loadUserInfo(String userId) {
        db.collection("users")
                .document(userId).get()
                .addOnSuccessListener(new com.google.android.gms.tasks.OnSuccessListener<DocumentSnapshot>(){
                    @Override
                    public void onSuccess(DocumentSnapshot documentSnapshot){
                        if(documentSnapshot.exists()){
                            String name = documentSnapshot.getString("name");
                            String email = documentSnapshot.getString("email");
                            String profileUrl = documentSnapshot.getString("profileUrl");

                            textName.setText(name);
                            textEmail.setText(email);
                            if(profileUrl !=null && !profileUrl.isEmpty()){
                                Glide.with(ProfileActivity.this).load(profileUrl).into(imageProfile);
                            }
                        }
                    }

                });


    }

    private void loadPostCount(String userId) {
        db.collection("posts")
                .whereEqualTo("uid", userId)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        int count = queryDocumentSnapshots.size();
                        textPostCount.setText(String.valueOf(count));
                    }
                });
    }

    private void loadFollowerCount(String userId) {
        db.collection("follow")
                .document(userId)
                .collection("followers")
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        int count = queryDocumentSnapshots.size();
                        textFollowerCount.setText(String.valueOf(count));
                    }
                });
    }

    private void loadFollowingCount(String userId) {
        db.collection("follow")
                .document(userId)
                .collection("following")
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        int count = queryDocumentSnapshots.size();
                        textFollowingCount.setText(String.valueOf(count));
                    }
                });
    }

}
