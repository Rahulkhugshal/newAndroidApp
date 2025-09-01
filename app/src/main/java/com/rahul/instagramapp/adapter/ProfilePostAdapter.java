package com.rahul.instagramapp.adapter;

import android.content.Context;
import android.content.Intent;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.rahul.instagramapp.PostDetailActivity;
import com.rahul.instagramapp.R;
import com.rahul.instagramapp.models.PostModel;

import java.util.List;

/**
 * Created by rahul on 8/14/25.
 */

public class ProfilePostAdapter extends RecyclerView.Adapter<ProfilePostAdapter.ViewHolder> {
    private Context context;
    private List<PostModel> postList;

    public ProfilePostAdapter(Context context,List<PostModel>postList){
        this.context = context;
        this.postList = postList;
    }
    @Override public ViewHolder onCreateViewHolder(ViewGroup parent,int viewType){
        View v = LayoutInflater.from(context).inflate(R.layout.grid_item_post,parent,false);
        return new ViewHolder(v);
    }
    @Override public void onBindViewHolder(ViewHolder holder,int position){
       final PostModel post = postList.get(position);
        Glide.with(context)
                .load(post.getImageUrl())
                .into(holder.imageView);
        holder.imageView.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View view){
                Intent intent = new Intent(context, PostDetailActivity.class);
                intent.putExtra("postId",post.getPostId());
                context.startActivity(intent);
            }
        });

    }
    @Override
    public int getItemCount() {
        return postList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        public ImageView imageView;

        public ViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.grid_image);
        }
    }
}
