package com.rahul.instagramapp.fragments;

import android.app.Activity;
import android.app.Fragment;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.support.annotation.NonNull;
import android.support.v7.util.SortedList;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.android.gms.common.api.Response;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.common.net.MediaType;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.rahul.instagramapp.R;
import com.rahul.instagramapp.StoryActivity;
import com.rahul.instagramapp.adapter.PostAdapter;
import com.rahul.instagramapp.adapter.StoryAdapter;
import com.rahul.instagramapp.api.ImgBBApiClient;
import com.rahul.instagramapp.api.ImgBBApiService;
import com.rahul.instagramapp.api.ImgBBResponse;
import com.rahul.instagramapp.models.Post;
import com.rahul.instagramapp.models.StoryModel;
import com.rahul.instagramapp.models.UserStoryModel;
import com.squareup.okhttp.RequestBody;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import okhttp3.MultipartBody;
import retrofit2.Call;


/**
 * Created by rahul on 7/11/25.
 */

public class HomeFragment extends Fragment {

    private RecyclerView recyclerView,recyclerViewStories;
    private LinearLayout layoutEmpty;
    private PostAdapter postAdapter;
    private StoryAdapter storyAdapter;
    private List<UserStoryModel> storyList;
    private List<Post> postList;

    private ImageView imageAddStory;
    private ProgressBar storyProgress;


//    user's story logic goes here
    private static final String IMGBB_API_KEY = "269e80a2e3f4d1782eb8354f26254f68"; // put your real API key

    private static final int PICK_IMAGE_REQUEST =2;
    private LinearLayout btnAddStory;
    private FirebaseFirestore db;
    private FirebaseAuth auth;


    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState){
        View view = inflater.inflate(R.layout.fragment_home,container,false);

//       creating an instance of firestore
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        btnAddStory = view.findViewById(R.id.btnAddStory);
//        set click listner on btn
        btnAddStory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Pick image from gallery

                final String userId = auth.getCurrentUser().getUid();
//                check for a story has set for 24 hrs
                long cutoff= System.currentTimeMillis()-24*60*60*1000;

//                delete expired stories for this user
                db.collection("users").document(userId).collection("stories")
                        .whereLessThan("timestamp", cutoff)
                        .get()
                        .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                            @Override
                            public void onSuccess(QuerySnapshot querySnapshot) {
                                    for(DocumentSnapshot doc :querySnapshot){
                                        doc.getReference().delete();
                                    }
                            }
                        });
//                  check if user has an active story

                db.collection("users").document(userId).collection("stories")
                        .whereGreaterThan("timestamp", cutoff)
                        .get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot querySnapshot) {
                        if(!querySnapshot.isEmpty()){
//                            user of an active story
                            openStoryOptions(userId);
                        }else{
//                            No story yet
                            openAddStory();
                        }
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.d("HomeFragment ","Error: "+e.getMessage());
//                        Toast.makeText(getActivity(),"Error: "+e.getMessage(),Toast.LENGTH_SHORT).show();
                    }
                });

            }
        });

        imageAddStory = view.findViewById(R.id.imageAddStory);
        storyProgress = view.findViewById(R.id.storyProgress);

//        Stories recycler
        recyclerViewStories = view.findViewById(R.id.recycler_view_stories);
        recyclerViewStories.setLayoutManager(new LinearLayoutManager(getContext(),LinearLayoutManager.HORIZONTAL,false));
        storyList = new ArrayList<>();
        storyAdapter = new StoryAdapter(getContext(),storyList);
        recyclerViewStories.setAdapter(storyAdapter);

//
//        post recycler
        recyclerView = view.findViewById(R.id.recyclerViewPost);
        layoutEmpty = view.findViewById(R.id.layoutEmpty);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        postList = new ArrayList<>();
        postAdapter = new PostAdapter(getContext(),postList);
        recyclerView.setAdapter(postAdapter);

        db = FirebaseFirestore.getInstance();
        auth =FirebaseAuth.getInstance();
//        loading posts
        loadFollowingAndPost();
//        loading stories
        loadFollowingStories();
        return view;
    }

    private void openStoryOptions(final String userId){
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(getActivity());
        builder.setTitle("Your Story")
                .setItems(new CharSequence[]{"View Story","Add Another Story"},new DialogInterface.OnClickListener(){

                    @Override
                    public void onClick(DialogInterface dialog,int which){
                            if(which ==0){
//                                open StoryActivity
                                Intent intent = new Intent(getActivity(),StoryActivity.class);
                                intent.putExtra("userId",userId);
                                startActivity(intent);
                            }else{
//                                Add another story
                                openAddStory();
                            }
                    }
                }).show();
    }

    private void openAddStory(){
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, 101);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 101 && resultCode == Activity.RESULT_OK && data != null) {
            Uri imageUri = data.getData();

            // Show progress
            storyProgress.setVisibility(View.VISIBLE);
            imageAddStory.setVisibility(View.INVISIBLE);

            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getActivity().getContentResolver(), imageUri);
                uploadImageToImgBB(bitmap); // Upload to ImgBB instead of Firebase
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    //    uploadStory method goes here

    private void uploadImageToImgBB(Bitmap bitmap) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
        byte[] imageBytes = baos.toByteArray();

        okhttp3.RequestBody requestFile =
                okhttp3.RequestBody.create(okhttp3.MediaType.parse("image/jpeg"), imageBytes);

        okhttp3.MultipartBody.Part body =
                okhttp3.MultipartBody.Part.createFormData("image", "story.jpg", requestFile);

        com.rahul.instagramapp.api.ImgBBApiService api =
                com.rahul.instagramapp.api.ImgBBApiClient.getInstance();

        retrofit2.Call<com.rahul.instagramapp.api.ImgBBResponse> call =
                api.uploadImage(IMGBB_API_KEY, body);

        call.enqueue(new retrofit2.Callback<com.rahul.instagramapp.api.ImgBBResponse>() {
            @Override
            public void onResponse(retrofit2.Call<com.rahul.instagramapp.api.ImgBBResponse> call,
                                   retrofit2.Response<com.rahul.instagramapp.api.ImgBBResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    String imageUrl = response.body().getData().getUrl();
                    saveStoryToFirestore(imageUrl);
                } else {
                    storyProgress.setVisibility(View.GONE);
                    imageAddStory.setVisibility(View.VISIBLE);
                    Toast.makeText(getActivity(), "Upload failed", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<com.rahul.instagramapp.api.ImgBBResponse> call, Throwable t) {
                storyProgress.setVisibility(View.GONE);
                imageAddStory.setVisibility(View.VISIBLE);
                Toast.makeText(getActivity(), "Upload error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }


    // --- Save story into user's subcollection ---
    private void saveStoryToFirestore(String imageUrl) {
        String userId = auth.getCurrentUser().getUid();
        String storyId = db.collection("users").document(userId)
                .collection("stories").document().getId();

        Map<String, Object> storyMap = new HashMap<>();
        storyMap.put("storyId", storyId);
        storyMap.put("imageUrl", imageUrl);
        storyMap.put("timestamp", System.currentTimeMillis());

        db.collection("users").document(userId)
                .collection("stories")
                .document(storyId)
                .set(storyMap)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        storyProgress.setVisibility(View.GONE);
                        imageAddStory.setVisibility(View.VISIBLE);

                        Toast.makeText(getActivity(), "Story uploaded", Toast.LENGTH_SHORT).show();
                        loadMyStoryPreview();
                        loadFollowingStories(); // refresh stories
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        storyProgress.setVisibility(View.GONE);
                        imageAddStory.setVisibility(View.VISIBLE);
                        Toast.makeText(getActivity(), "Failed to save story", Toast.LENGTH_SHORT).show();
                    }
                });

    }
    private void loadMyStoryPreview() {
        String currentUid = auth.getCurrentUser().getUid();
        long cutoff = System.currentTimeMillis() - 24*60*60*1000;

        db.collection("users").document(currentUid).collection("stories")
                .whereGreaterThan("timestamp", cutoff)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(1)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot snapshot) {
                        if (!snapshot.isEmpty()) {
                            StoryModel story = snapshot.getDocuments().get(0).toObject(StoryModel.class);
                            if (story != null) {
                                // show latest story in add story button
                                Glide.with(getActivity())
                                        .load(story.getImageUrl())
                                        .into(imageAddStory);
                            }
                        } else {
                            // no active story, show default icon
                            imageAddStory.setImageResource(R.drawable.ic_add_story);
                        }
                    }
                });

    }



    private void loadFollowingAndPost(){

      final  String currentUid = auth.getCurrentUser().getUid();

        if(currentUid == null){
            Toast.makeText(getContext(),"user not logged in ",Toast.LENGTH_SHORT).show();
            return;
        }

        final Set<String> userIds = new HashSet<>();
        userIds.add(currentUid);
        db.collection("follow")
                .document(currentUid)
                .collection("following")
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot querySnapshot) {
                        for(DocumentSnapshot doc:querySnapshot.getDocuments()){
                            userIds.add(doc.getId());
                        }
                        loadPosts(userIds);

                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(getContext(),"Failed to load following: "+e.getMessage(),Toast.LENGTH_SHORT).show();

                    }
                });
    }

    private void loadPosts(final Set<String> userIds) {
        if (userIds.isEmpty()) return;

        db.collection("posts")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot querySnapshot) {
                        postList.clear(); // clear old posts
                        for (DocumentSnapshot snapshot : querySnapshot.getDocuments()) {
                            String uid = snapshot.getString("uid");
                            if (uid != null && userIds.contains(uid)) {
                                Post post = snapshot.toObject(Post.class);
                                if (post != null) {
                                    post.setPostId(snapshot.getId());
                                    postList.add(post);
                                }
                            }
                        }
                        postAdapter.notifyDataSetChanged();

                        if (postList.isEmpty()) {
                            layoutEmpty.setVisibility(View.VISIBLE);
                            recyclerView.setVisibility(View.GONE);
                        } else {
                            layoutEmpty.setVisibility(View.GONE);
                            recyclerView.setVisibility(View.VISIBLE);
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(getContext(), "Failed to load posts: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadFollowingStories() {
        final String currentUid = auth.getCurrentUser().getUid();
        if (currentUid == null) return;

        storyList.clear();
        final long cutoff = System.currentTimeMillis() - 24 * 60 * 60 * 1000;

        db.collection("follow").document(currentUid).collection("following")
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot followSnapshot) {
                        for (DocumentSnapshot followDoc : followSnapshot.getDocuments()) {
                            final String uid = followDoc.getId();
                            if (currentUid.equals(uid)) continue;

                            db.collection("users").document(uid)
                                    .get()
                                    .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                                        @Override
                                        public void onSuccess(DocumentSnapshot userDoc) {
                                            if (!userDoc.exists()) return;

                                            final String name = userDoc.getString("name");

                                            db.collection("users").document(uid).collection("stories")
                                                    .whereGreaterThan("timestamp", cutoff)
                                                    .get()
                                                    .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                                                        @Override
                                                        public void onSuccess(QuerySnapshot storySnapshot) {
                                                            List<StoryModel> userStories = new ArrayList<>();
                                                            for (DocumentSnapshot storyDoc : storySnapshot.getDocuments()) {
                                                                StoryModel story = storyDoc.toObject(StoryModel.class);
                                                                if (story != null) {
                                                                    story.setUserId(uid);
                                                                    story.setUserName(name);
                                                                    userStories.add(story);
                                                                }
                                                            }

                                                            if (!userStories.isEmpty()) {
                                                                UserStoryModel userStoryModel = new UserStoryModel(uid, name, userStories);
                                                                storyList.add(userStoryModel);
                                                                storyAdapter.notifyDataSetChanged();
                                                            }
                                                        }
                                                    });
                                        }
                                    });
                        }
                    }
                });
    }








}
