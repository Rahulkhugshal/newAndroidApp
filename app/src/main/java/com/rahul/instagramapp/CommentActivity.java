package com.rahul.instagramapp;

import android.support.annotation.NonNull;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.rahul.instagramapp.adapter.CommentAdapter;
import com.rahul.instagramapp.models.Comment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CommentActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private EditText editComment;
    private ImageView btnSend, imageProfile, btnBack;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private CommentAdapter commentAdapter;
    private List<Comment> commentList;
    private String postId;
    private String currentUid;
    private String postOwnerId; // Owner of the post (to send notifications)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_comment);

        recyclerView = findViewById(R.id.recyclerViewComments);
        editComment = findViewById(R.id.editComment);
        btnSend = findViewById(R.id.btnSend);
        imageProfile = findViewById(R.id.imageProfile);
        btnBack = findViewById(R.id.btnBack);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        commentList = new ArrayList<Comment>();
        commentAdapter = new CommentAdapter(this, commentList);
        recyclerView.setAdapter(commentAdapter);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        if (auth.getCurrentUser() != null) {
            currentUid = auth.getCurrentUser().getUid();
        }

        postId = getIntent().getStringExtra("postId");

        loadUserProfile();
        loadPostOwner();
        loadComments();

        btnSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendComment();
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
    }

    private void sendComment() {
        String commentText = editComment.getText().toString().trim();
        if (TextUtils.isEmpty(commentText)) {
            return;
        }

        Map<String, Object> comment = new HashMap<String, Object>();
        comment.put("text", commentText);
        comment.put("uid", currentUid);
        comment.put("timestamp", System.currentTimeMillis());

        db.collection("posts")
                .document(postId)
                .collection("comments")
                .add(comment)
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference documentReference) {
                        Toast.makeText(getApplicationContext(), "Commented", Toast.LENGTH_SHORT).show();
                        editComment.setText("");

                        if (!postOwnerId.equals(currentUid)) {
                            sendCommentNotification();
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(getApplicationContext(), "Failed to comment: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void sendCommentNotification() {
        if (TextUtils.isEmpty(currentUid) || TextUtils.isEmpty(postOwnerId)) {
            return;
        }
        db.collection("users")
                .document(currentUid)
                .get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot snapshot) {
                        if (snapshot == null || !snapshot.exists()) return;

                        String userPhoto = snapshot.getString("profileUrl");
                        String username = snapshot.getString("name");

                        Map<String, Object> notification = new HashMap<String, Object>();
                        notification.put("type", "comment");
                        notification.put("postId", postId);
                        notification.put("fromUserId", currentUid);
                        notification.put("timestamp", System.currentTimeMillis());
                        notification.put("message", username + " commented on your post.");
                        notification.put("userPhoto", userPhoto);

                        db.collection("users")
                                .document(postOwnerId)
                                .collection("notifications")
                                .add(notification);
                    }
                });
    }

    private void loadUserProfile() {
        if (TextUtils.isEmpty(currentUid)) return;

        db.collection("users").document(currentUid)
                .get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot documentSnapshot) {
                        String profileUrl = documentSnapshot.getString("profileUrl");
                        if (profileUrl != null) {
                            Glide.with(CommentActivity.this)
                                    .load(profileUrl)
                                    .placeholder(R.drawable.ic_profile_placeholder)
                                    .into(imageProfile);
                        }
                    }
                });
    }

    private void loadPostOwner() {
        db.collection("posts")
                .document(postId)
                .get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot doc) {
                        if (doc != null && doc.exists()) {
                            String uid = doc.getString("uid");
                            String userId = doc.getString("userId");
                            postOwnerId = !TextUtils.isEmpty(uid) ? uid : userId;
                        }
                    }
                });
    }

    private void loadComments() {
        db.collection("posts")
                .document(postId)
                .collection("comments")
                .orderBy("timestamp", Query.Direction.ASCENDING) // ✅ Correct field name
                .addSnapshotListener(CommentActivity.this, new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(QuerySnapshot querySnapshot, FirebaseFirestoreException error) {
                        if (error != null) {
                            Toast.makeText(CommentActivity.this, "Error loading comments: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                            return;
                        }
                        commentList.clear();
                        if (querySnapshot != null) {
                            for (DocumentSnapshot snapshot : querySnapshot) {
                                Comment comment = snapshot.toObject(Comment.class);
                                if (comment != null) {

                                    commentList.add(comment);
                                }
                            }
                        }
                        commentAdapter.notifyDataSetChanged();
                    }
                });
    }

}
