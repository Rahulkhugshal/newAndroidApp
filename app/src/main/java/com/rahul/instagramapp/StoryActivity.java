package com.rahul.instagramapp;

import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.widget.ImageView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.rahul.instagramapp.models.StoryModel;

import java.util.ArrayList;
import java.util.List;

import jp.shts.android.storiesprogressview.StoriesProgressView;

public class StoryActivity extends AppCompatActivity implements StoriesProgressView.StoriesListener{

    private StoriesProgressView storiesProgressView;
    private ImageView storyImage;

    FirebaseFirestore db;
    private List<String> storyUrls = new ArrayList<>();
    private int counter =0; //current story index
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_story);

        storyImage =findViewById(R.id.storyImage);
        storiesProgressView = findViewById(R.id.storiesProgressView);

        db = FirebaseFirestore.getInstance();

//        fetch the stories from firestore

//     getting the userId from the previous screen
        String userId = getIntent().getStringExtra("userId");

        db.collection("users").document(userId).collection("stories").get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot querySnapshot) {
                        for(DocumentSnapshot doc : querySnapshot){
                            StoryModel story = doc.toObject(StoryModel.class);
                            if(story !=null){
                                storyUrls.add(story.getImageUrl());
                            }
                        }

                        if(!storyUrls.isEmpty()){
                            storiesProgressView.setStoriesCount(storyUrls.size());
                            storiesProgressView.setStoryDuration(5000L);
                            storiesProgressView.setStoriesListener(StoryActivity.this);

                            storiesProgressView.startStories();
                            loadStory(counter);
                        }else{
                            Toast.makeText(StoryActivity.this,"No Story Fount",Toast.LENGTH_SHORT).show();
                            finish();

                        }
                    }
                });


    }
    private void loadStory(int index){
        if(index>=0 && index<storyUrls.size()){
            Glide.with(this).load(storyUrls.get(index)).into(storyImage);
        }

    }

    @Override public void onNext(){
        counter++;
        if(counter<storyUrls.size()){
            loadStory(counter);
        }
    }
    @Override public void onPrev(){
        if((counter-1)<0)return;
        counter--;
        loadStory(counter);
    }
    @Override public void onComplete(){
        finish();
    }
    @Override protected void onDestroy(){
        storiesProgressView.destroy();
        super.onDestroy();
    }


}
