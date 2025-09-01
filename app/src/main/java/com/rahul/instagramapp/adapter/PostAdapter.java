package com.rahul.instagramapp.adapter;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v7.widget.RecyclerView;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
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
import com.google.firebase.firestore.QuerySnapshot;
import com.rahul.instagramapp.CommentActivity;
import com.rahul.instagramapp.R;
import com.rahul.instagramapp.models.Post;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// ... (imports stay the same)

public class PostAdapter extends RecyclerView.Adapter<PostAdapter.ViewHolder> {

    private Context context;
    private List<Post> postList;
    private FirebaseAuth auth = FirebaseAuth.getInstance();
    private FirebaseFirestore db = FirebaseFirestore.getInstance();

    public PostAdapter(Context context, List<Post> postList) {
        this.context = context;
        this.postList = postList;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageProfile, imagePost, btnLike, btnComment, btnDelete, bigHeart;
        TextView textDescription, textUsername, textLikeCount, textCommentCount;

        public ViewHolder(View view) {
            super(view);
            imageProfile = view.findViewById(R.id.image_profile);
            imagePost = view.findViewById(R.id.image_post);
            textUsername = view.findViewById(R.id.text_username);
            textDescription = view.findViewById(R.id.text_description);
            btnLike = view.findViewById(R.id.btn_like);
            btnComment = view.findViewById(R.id.btn_comment);
            btnDelete = view.findViewById(R.id.btn_delete);
            textLikeCount = view.findViewById(R.id.text_like_count);
            textCommentCount = view.findViewById(R.id.textCommentCount);
            bigHeart = view.findViewById(R.id.image_heart_big);
        }
    }

    @Override
    public PostAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_post, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(final PostAdapter.ViewHolder holder, final int position) {
        final Post post = postList.get(position);
        final String currentUid = auth.getCurrentUser().getUid();
        final String postOwnerId = post.getUid() != null ? post.getUid() : post.getUserId();
        final String postId = post.getPostId();

        holder.textUsername.setText(post.getUsername());
        holder.textDescription.setText(post.getCaption());

        Glide.with(context)
                .load(post.getImageUrl())
                .placeholder(R.drawable.ic_placeholder_post)
                .into(holder.imagePost);

        if (post.getProfileUrl() != null && !post.getProfileUrl().isEmpty()) {
            Glide.with(context)
                    .load(post.getProfileUrl())
                    .placeholder(R.drawable.ic_profile_placeholder)
                    .into(holder.imageProfile);
        } else {
            Glide.with(context)
                    .load(R.drawable.ic_profile_placeholder)
                    .into(holder.imageProfile);
        }

        holder.imagePost.setOnTouchListener(new View.OnTouchListener() {
            GestureDetector gestureDetector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
                @Override
                public boolean onDoubleTap(MotionEvent e) {
                    showBigHeart(holder);
                    likePost(postId, currentUid, postOwnerId);
                    return true;
                }
            });

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                gestureDetector.onTouchEvent(event);
                return true;
            }
        });

        if (postOwnerId != null && postOwnerId.equals(currentUid)) {
            holder.btnDelete.setVisibility(View.VISIBLE);
            holder.btnDelete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    db.collection("posts").document(postId).delete()
                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                @Override
                                public void onSuccess(Void aVoid) {
                                    db.collection("users").document(postOwnerId)
                                            .get()
                                            .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                                                @Override
                                                public void onSuccess(DocumentSnapshot documentSnapshot) {
                                                    String profileUrl = documentSnapshot.getString("profileUrl");

                                                    Map<String, Object> notification = new HashMap<>();
                                                    notification.put("type", "post_deleted");
                                                    notification.put("postId", postId);
                                                    notification.put("timestamp", System.currentTimeMillis());
                                                    notification.put("message", "Your post has been deleted.");
                                                    notification.put("fromUserId", postOwnerId);
                                                    notification.put("profileUrl", profileUrl);

                                                    db.collection("users")
                                                            .document(postOwnerId)
                                                            .collection("notifications")
                                                            .add(notification)
                                                            .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                                                                @Override
                                                                public void onSuccess(DocumentReference documentReference) {
                                                                    postList.remove(position);
                                                                    notifyItemRemoved(position);
                                                                    Toast.makeText(context, "Post Deleted and notification sent", Toast.LENGTH_SHORT).show();
                                                                }
                                                            })
                                                            .addOnFailureListener(new OnFailureListener() {
                                                                @Override
                                                                public void onFailure(@NonNull Exception e) {
                                                                    Toast.makeText(context, "Post deleted but failed to notify: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                                                }
                                                            });
                                                }
                                            })
                                            .addOnFailureListener(new OnFailureListener() {
                                                @Override
                                                public void onFailure(@NonNull Exception e) {
                                                    Toast.makeText(context, "Failed to fetch profile for notification: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                                }
                                            });
                                }
                            });
                }
            });
        } else {
            holder.btnDelete.setVisibility(View.GONE);
        }

        db.collection("posts").document(postId)
                .collection("likes").document(currentUid)
                .get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot snapshot) {
                if (snapshot.exists()) {
                    holder.btnLike.setImageResource(R.drawable.ic_heart);
                } else {
                    holder.btnLike.setImageResource(R.drawable.ic_heart_outline);
                }
            }
        });

        holder.btnLike.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                db.collection("posts").document(postId)
                        .collection("likes").document(currentUid)
                        .get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot snapshot) {
                        if (snapshot.exists()) {
                            db.collection("posts").document(postId)
                                    .collection("likes").document(currentUid)
                                    .delete();
                            holder.btnLike.setImageResource(R.drawable.ic_heart_outline);
                        } else {
                            db.collection("posts").document(postId)
                                    .collection("likes").document(currentUid)
                                    .set(new HashMap<String, Object>());
                            holder.btnLike.setImageResource(R.drawable.ic_heart);

                            if (!currentUid.equals(postOwnerId)) {
                                db.collection("users")
                                        .document(postOwnerId)
                                        .collection("notifications")
                                        .whereEqualTo("type", "like")
                                        .whereEqualTo("fromUserId", currentUid)
                                        .whereEqualTo("postId", postId)
                                        .get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                                    @Override
                                    public void onSuccess(QuerySnapshot querySnapshot) {
                                        if (querySnapshot.isEmpty()) {
                                            db.collection("users").document(currentUid)
                                                    .get()
                                                    .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                                                        @Override
                                                        public void onSuccess(DocumentSnapshot userSnapshot) {
                                                            String profileUrl = userSnapshot.getString("profileUrl");
                                                            Map<String, Object> notification = new HashMap<>();
                                                            notification.put("type", "like");
                                                            notification.put("postId", postId);
                                                            notification.put("fromUserId", currentUid);
                                                            notification.put("timestamp", System.currentTimeMillis());
                                                            notification.put("message", "Someone liked your post.");
                                                            notification.put("profileUrl", profileUrl);

                                                            db.collection("users")
                                                                    .document(postOwnerId)
                                                                    .collection("notifications")
                                                                    .add(notification);
                                                        }
                                                    });
                                        }
                                    }
                                });
                            }
                        }
                    }
                });
            }
        });

        db.collection("posts").document(postId)
                .collection("likes")
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                        if (error != null) {
                            holder.textLikeCount.setText("0 likes");
                            return;
                        }
                        int likeCount = value != null ? value.size() : 0;
                        holder.textLikeCount.setText(likeCount + " likes");
                    }
                });

        db.collection("posts").document(postId)
                .collection("comments")
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                        if (error != null || value == null) {
                            holder.textCommentCount.setText("0 comments");
                            return;
                        }
                        int commentCount = value.size();
                        holder.textCommentCount.setText(commentCount + " comments");
                    }
                });

        holder.btnComment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, CommentActivity.class);
                intent.putExtra("postId", postId);
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return postList.size();
    }

    private void likePost(final String postId, final String userId, final String postOwnerId) {
        db.collection("posts").document(postId)
                .collection("likes").document(userId)
                .set(new HashMap<String, Object>());

        if (!userId.equals(postOwnerId)) {
            db.collection("users")
                    .document(postOwnerId)
                    .collection("notifications")
                    .whereEqualTo("type", "like")
                    .whereEqualTo("fromUserId", userId)
                    .whereEqualTo("postId", postId)
                    .get()
                    .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                        @Override
                        public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                            if (queryDocumentSnapshots.isEmpty()) {
                                db.collection("users").document(userId)
                                        .get()
                                        .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                                            @Override
                                            public void onSuccess(DocumentSnapshot documentSnapshot) {
                                                String profileUrl = documentSnapshot.getString("profileUrl");
                                                Map<String, Object> notification = new HashMap<>();
                                                notification.put("type", "like");
                                                notification.put("postId", postId);
                                                notification.put("fromUserId", userId);
                                                notification.put("timestamp", System.currentTimeMillis());
                                                notification.put("message", "Someone liked your post.");
                                                notification.put("profileUrl", profileUrl);

                                                db.collection("users")
                                                        .document(postOwnerId)
                                                        .collection("notifications")
                                                        .add(notification);
                                            }
                                        });
                            }
                        }
                    });
        }
    }

    private void showBigHeart(final ViewHolder holder) {
        holder.bigHeart.setVisibility(View.VISIBLE);
        holder.bigHeart.setAlpha(1f);
        holder.bigHeart.animate()
                .scaleX(1.5f).scaleY(1.5f).alpha(0f)
                .setDuration(800)
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        holder.bigHeart.setVisibility(View.GONE);
                        holder.bigHeart.setScaleX(1f);
                        holder.bigHeart.setScaleY(1f);
                    }
                }).start();
    }
}
