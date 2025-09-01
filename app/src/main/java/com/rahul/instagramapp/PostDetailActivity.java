package com.rahul.instagramapp;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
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
import com.rahul.instagramapp.models.PostModel;
import com.rahul.instagramapp.models.ProfileCommentModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PostDetailActivity extends AppCompatActivity {
    private ImageView imagePost;
    private TextView textUsername,textCaption,textLikeCount,textCommentCount,editComment,btnPostComment;
    private RecyclerView recyclerComments;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private String postId;
    private PostModel postModel;
    private CommentAdapter commentAdapter;
    private List<Comment> commentList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_detail);


        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        imagePost = findViewById(R.id.imagePost);
        textUsername   = findViewById(R.id.textUsername);
        textCaption   = findViewById(R.id.textCaption);
        textLikeCount   = findViewById(R.id.textLikeCount);
        textCommentCount   = findViewById(R.id.textCommentCount);
        editComment   = findViewById(R.id.editComment);
        btnPostComment   = findViewById(R.id.btnPostComment);
        recyclerComments   = findViewById(R.id.recyclerComments);

        recyclerComments.setLayoutManager(new LinearLayoutManager(this));
        commentAdapter = new CommentAdapter(this,commentList);
        recyclerComments.setAdapter(commentAdapter);

        postId = getIntent().getStringExtra("postId");

        loadPostDetail();
        loadComments();

        btnPostComment.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v){
                String commentText = editComment.getText().toString().trim();
                if(!commentText.isEmpty()){
                    addComment(commentText);
                }
            }




        });

    }

    private void loadPostDetail(){
        db.collection("posts").document(postId).get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        if(task.isSuccessful() && task.getResult().exists()){
                            postModel = task.getResult().toObject(PostModel.class);
                            if(postModel !=null){
                                Glide.with(PostDetailActivity.this).load(postModel.imageUrl).into(imagePost);
                                textUsername.setText(postModel.getName());
                                textLikeCount.setText(postModel.getLikeCount()+" likes");
                                textCaption.setText(postModel.getCaption());
                                textCommentCount.setText(postModel.getCommentCount()+" comments");
                            }
                        }
                    }
                });

    }

    private void loadComments(){
        db.collection("posts").document(postId)
                .collection("comments")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener(PostDetailActivity.this, new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot queryDocumentSnapshots,
                                        @Nullable FirebaseFirestoreException e) {
                        if (queryDocumentSnapshots != null) {
                            commentList.clear();
                            for (DocumentSnapshot doc : queryDocumentSnapshots) {
                                Comment comment = doc.toObject(Comment.class);
                                commentList.add(comment);
                            }
                            commentAdapter.notifyDataSetChanged();
                        }
                    }
                });


    }


    private void addComment(String commentText){

        String uid = auth.getCurrentUser().getUid();
        Map<String,Object> commentMap = new HashMap<>();

        commentMap.put("uid",uid);
        commentMap.put("text",commentText);
        commentMap.put("timestamp",System.currentTimeMillis());

        db.collection("posts").document(postId)
                .collection("comments")
                .add(commentMap)
                .addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentReference> task) {
                        if (task.isSuccessful()) {
                            editComment.setText("");
                            Toast.makeText(PostDetailActivity.this, "Comment added", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

    }




}
