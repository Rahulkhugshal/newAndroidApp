package com.rahul.instagramapp.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.rahul.instagramapp.R;
import com.rahul.instagramapp.models.Post;

import java.util.List;

/**
 * Created by rahul on 8/1/25.
 */

public class PostGridAdapter extends RecyclerView.Adapter<PostGridAdapter.ViewHolder> {
    private Context context;
    private List<Post> postList;

    public PostGridAdapter(Context context,List<Post> postList){
        this.context =context;
        this.postList = postList;
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup parent,int viewType){

        View view = LayoutInflater.from(context).inflate(R.layout.item_post_grid,parent,false);

        int imageSize = parent.getMeasuredWidth()/2;
        view.getLayoutParams().width = imageSize;
        view.getLayoutParams().height=imageSize;
                return new ViewHolder(view);
    }
    @Override
    public void onBindViewHolder(ViewHolder holder,int position){
        Post post = postList.get(position);
        if(post.getImageUrl() !=null && !post.getImageUrl().isEmpty()){

            Glide.with(context).load(post.getImageUrl()).into(holder.imagePost);
            Log.d("PostGridAdapter","Image Post url :"+ post.getImageUrl());
        }else {
            holder.imagePost.setImageResource(R.drawable.ic_placeholder_post);
        }
        holder.textLikes.setText(post.getLikeCount()+" Likes");
        holder.textComments.setText(post.getCommentCount()+" Comments");

    }
    @Override
    public int getItemCount(){
        return postList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{
        ImageView imagePost;
        TextView textLikes,textComments;

        public ViewHolder(View itemView){
            super(itemView);
            imagePost = itemView.findViewById(R.id.imagePost);
            textLikes = itemView.findViewById(R.id.textLikes);
            textComments = itemView.findViewById(R.id.textComments);


        }
    }
}
