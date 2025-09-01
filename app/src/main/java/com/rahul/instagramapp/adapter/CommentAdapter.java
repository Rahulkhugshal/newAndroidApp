package com.rahul.instagramapp.adapter;
import com.rahul.instagramapp.R;

/**
 * Created by rahul on 7/27/25.
 */

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.*;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.*;
import com.rahul.instagramapp.models.Comment;

import java.util.List;

public class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.ViewHolder> {

    private Context context;
    private List<Comment> commentList;
    private FirebaseFirestore db = FirebaseFirestore.getInstance();

    public CommentAdapter(Context context, List<Comment> commentList) {
        this.context = context;
        this.commentList = commentList;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageProfile;
        TextView textComment, textUsername;

        public ViewHolder(View itemView) {
            super(itemView);
            imageProfile = itemView.findViewById(R.id.commentProfile);
            textComment = itemView.findViewById(R.id.commentText);
            textUsername = itemView.findViewById(R.id.commentUsername);
        }
    }

    @Override
    public CommentAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_comment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(final CommentAdapter.ViewHolder holder, int position) {
        Comment comment = commentList.get(position);
        holder.textComment.setText(comment.getText());

        db.collection("users").document(comment.getUid())
                .get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot snapshot) {
                if (snapshot.exists()) {
                    String username = snapshot.getString("name");
                    String profileUrl = snapshot.getString("profileUrl");

                    holder.textUsername.setText(username);
                    Glide.with(context)
                            .load(profileUrl)
                            .placeholder(R.drawable.ic_profile_placeholder)
                            .into(holder.imageProfile);
                }
            }
        });

    }

    @Override
    public int getItemCount() {
        return commentList.size();
    }
}