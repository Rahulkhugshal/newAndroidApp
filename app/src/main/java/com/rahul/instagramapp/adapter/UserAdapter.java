package com.rahul.instagramapp.adapter;

import android.content.Context;
import android.content.Intent;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.rahul.instagramapp.R;
import com.rahul.instagramapp.models.User;

import com.rahul.instagramapp.ProfileActivity;
import com.rahul.instagramapp.utils.NotificationHelper;

import java.util.HashMap;
import java.util.List;
import java.util.Objects;

/**
 * Created by rahul on 7/31/25.
 */

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {
    private List<User> userList;
    private  Context context;
    private FirebaseFirestore db;
    private String currentUserId;

    public UserAdapter(List<User> userList,Context context){
        this.userList =userList;
        this.context =context;
        this.db = FirebaseFirestore.getInstance();
        this.currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder{
        public TextView textUsername;
        public Button btnFollow;
        public ImageView imageProfile;

        public ViewHolder(View itemView){
            super(itemView);
            textUsername = itemView.findViewById(R.id.text_username);
            imageProfile = itemView.findViewById(R.id.image_profile);
            btnFollow = itemView.findViewById(R.id.btnFollow);
        }
    }

    @Override

    public UserAdapter.ViewHolder onCreateViewHolder(ViewGroup parent,int ViewType){
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user,parent,false);
        return new ViewHolder(view);

    }

    @Override

    public void onBindViewHolder(final UserAdapter.ViewHolder holder,final int position){
        final User user = userList.get(position);


        if(user.getUid().equals(currentUserId)){
            holder.btnFollow.setVisibility(View.GONE);

        }else{
            holder.btnFollow.setVisibility(View.VISIBLE);
            checkIfFollowing(user.getUid(),holder.btnFollow);
            holder.btnFollow.setOnClickListener(new View.OnClickListener(){
               @Override
                public void onClick(View view){
                   toggleFollow(user.getUid(),holder.btnFollow);
               }
            });
        }

        holder.textUsername.setText(user.getName());

        Glide.with(context)
                .load(user.getProfileUrl())
                .placeholder(R.drawable.ic_profile_placeholder)
                .into(holder.imageProfile);

        holder.itemView.setOnClickListener(new View.OnClickListener(){
           @Override
            public void onClick(View view){
               Intent intent = new Intent(context,ProfileActivity.class);
               intent.putExtra("uid",user.getUid());
               context.startActivity(intent);
           }
        });
    }

    private void checkIfFollowing(String userId,final Button button){
        FirebaseFirestore.getInstance()
                .collection("follow")
                .document(currentUserId)
                .collection("following")
                .document(userId)
                .get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot documentSnapshot) {
                        if(documentSnapshot.exists()){
                            button.setText("Following");
                        }else{
                            button.setText("Follow");
                        }
                    }
                });
    }

    private void toggleFollow(final String userId, final Button button){
        final DocumentReference followRef = FirebaseFirestore.getInstance()
                .collection("follow")
                .document(currentUserId)
                .collection("following")
                .document(userId);
        followRef.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot documentSnapshot) {
                if(documentSnapshot.exists()){
                    //unfollow
                    followRef.delete();
                    FirebaseFirestore.getInstance()
                            .collection("follow")
                            .document(userId)
                            .collection("followers")
                            .document(currentUserId)
                            .delete();
                    button.setText("Follow");
                }else {
                    //follow
                    followRef.set(new HashMap<String,Object>());
                    FirebaseFirestore.getInstance()
                            .collection("follow")
                            .document(userId)
                            .collection("followers")
                            .document(currentUserId)
                            .set(new HashMap<String,Object>());
                            button.setText("Following");
                    // ✅ Send follow notification manually
                   final String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
                    if (!userId.equals(currentUserId)) { // don't notify yourself

                        FirebaseFirestore.getInstance()
                                .collection("users")
                                .document(currentUserId)
                                .get()
                                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                                    @Override
                                    public void onSuccess(DocumentSnapshot documentSnapshot) {
                                        String name = documentSnapshot.getString("name");
                                        String profileUrl = documentSnapshot.getString("profileUrl");

                                        HashMap<String, Object> map = new HashMap<>();
                                        map.put("fromUserId", currentUserId);
                                        map.put("toUserId", userId);
                                        map.put("type", "follow");
                                        map.put("timestamp", System.currentTimeMillis());
                                        map.put("name",name);
                                        map.put("profileUrl",profileUrl);

                                        db.collection("users")
                                                .document(currentUserId)
                                                .collection("notifications")
                                                .add(map);
                                    }
                                });


                    }
                }
            }
        });
    }

    @Override

    public int getItemCount(){
        return userList.size();

    }


}
