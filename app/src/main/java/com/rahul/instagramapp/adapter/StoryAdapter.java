package com.rahul.instagramapp.adapter;

import android.content.Context;
import android.content.Intent;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.rahul.instagramapp.R;
import com.rahul.instagramapp.StoryActivity;
import com.rahul.instagramapp.models.StoryModel;
import com.rahul.instagramapp.models.UserStoryModel;
import com.rahul.instagramapp.widgets.CircleImageView;

import java.util.List;

/**
 * Created by rahul on 8/17/25.
 */

public class StoryAdapter extends RecyclerView.Adapter<StoryAdapter.ViewHolder> {

    private Context context;
    private List<UserStoryModel> storyList;

    public StoryAdapter(Context context, List<UserStoryModel> storyList){
        this.context = context;
        this.storyList = storyList;
    }

    @Override public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType){

        View view = LayoutInflater.from(context).inflate(R.layout.story_item,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(final ViewHolder holder, int position) {
        final UserStoryModel userStory = storyList.get(position);

        // Take the latest story for preview (circle image)
        StoryModel latestStory = null;
        if (userStory.getStories() != null && !userStory.getStories().isEmpty()) {
            latestStory = userStory.getStories().get(userStory.getStories().size() - 1);
        }

        if (latestStory != null) {
            Glide.with(context)
                    .load(latestStory.getImageUrl())
                    .placeholder(R.drawable.ic_add_photo)
                    .into(holder.storyImage);
        }

        holder.userName.setText(userStory.getUserName());

        // Tap to open StoryActivity
        holder.storyImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(holder.itemView.getContext(), StoryActivity.class);
                intent.putExtra("userId", userStory.getUserId());
                holder.itemView.getContext().startActivity(intent);
            }
        });
    }

    @Override public int getItemCount(){return storyList.size();}

    public class ViewHolder extends RecyclerView.ViewHolder{
        CircleImageView storyImage;
        TextView userName;
        public ViewHolder(View itemView){
            super(itemView);
            storyImage = itemView.findViewById(R.id.story_image);
            userName = itemView.findViewById(R.id.storyUserName);
        }
    }








}
