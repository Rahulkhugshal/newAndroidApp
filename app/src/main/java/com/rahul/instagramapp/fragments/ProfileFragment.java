package com.rahul.instagramapp.fragments;

import android.app.Fragment;
import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.widget.SwipeRefreshLayout;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.rahul.instagramapp.EditProfileActivity;
import com.rahul.instagramapp.R;
import com.rahul.instagramapp.adapter.ProfilePostAdapter;
import com.rahul.instagramapp.models.PostModel;
import com.rahul.instagramapp.widgets.CircleImageView;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by rahul on 7/12/25.
 */

public class ProfileFragment extends Fragment {

    private CircleImageView imageProfile;
    private TextView tvPosts, tvFollowers, tvFollowing, tvUsername;
    private Button btnEditProfile;
    private RecyclerView recyclerPosts;
    private SwipeRefreshLayout swipeRefreshLayout;

    private ProfilePostAdapter postAdapter;
    private List<PostModel> postList;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private String currentUserId;

    private boolean isMyProfile = true;
    private String visitedUserId;

    public ProfileFragment() {}

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        imageProfile = view.findViewById(R.id.image_profile);
        tvPosts = view.findViewById(R.id.tv_posts);
        tvFollowers = view.findViewById(R.id.tv_followers);
        tvFollowing = view.findViewById(R.id.tv_following);
        tvUsername = view.findViewById(R.id.tv_username);
        btnEditProfile = view.findViewById(R.id.btn_edit_profile);
        recyclerPosts = view.findViewById(R.id.recycler_posts);
        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        currentUserId = auth.getCurrentUser().getUid();

        // For now, show logged-in user's profile
        visitedUserId = currentUserId;

        postList = new ArrayList<>();
        postAdapter = new ProfilePostAdapter(getActivity(), postList);

        recyclerPosts.setLayoutManager(new GridLayoutManager(getActivity(), 3));
        recyclerPosts.setAdapter(postAdapter);

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                loadUserProfile();
                loadUserPosts();
            }
        });

//        Edit profile
        btnEditProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Open Edit Profile Activity
                startActivity(new Intent(getContext(), EditProfileActivity.class));
            }
        });
        loadUserProfile();
        loadUserPosts();

        return view;
    }

    private void loadUserProfile() {
        if (visitedUserId == null) return;

        db.collection("users").document(visitedUserId)
                .get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot documentSnapshot) {
                        if (documentSnapshot.exists()) {
                            String username = documentSnapshot.getString("name");
                            String profileImage = documentSnapshot.getString("profileUrl");

                            tvUsername.setText(username != null ? username : "");
                            if (getActivity() != null && !getActivity().isFinishing()) {
                                Glide.with(getActivity())
                                        .load(profileImage)
                                        .placeholder(R.drawable.ic_profile_placeholder)
                                        .into(imageProfile);
                            }

                            // Load stats
                            loadProfileStats(visitedUserId);
                        }
                    }
                });
    }

    private void loadProfileStats(String userId) {
        // Count posts
        db.collection("posts")
                .whereEqualTo("uid", userId)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot snapshots) {
                        tvPosts.setText(String.valueOf(snapshots.size()));
                    }
                });

        // Count followers
        db.collection("follow")
                .document(userId)
                .collection("followers")
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot snapshots) {
                        tvFollowers.setText(String.valueOf(snapshots.size()));
                    }
                });

        // Count following
        db.collection("follow")
                .document(userId)
                .collection("following")
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot snapshots) {
                        tvFollowing.setText(String.valueOf(snapshots.size()));
                    }
                });
    }

    private void loadUserPosts() {
        postList.clear();

        db.collection("posts")
                .whereEqualTo("uid", visitedUserId)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                            PostModel post = doc.toObject(PostModel.class);
                            postList.add(post);
                        }
                        postAdapter.notifyDataSetChanged();
                        swipeRefreshLayout.setRefreshing(false);
                    }
                });
    }
}
