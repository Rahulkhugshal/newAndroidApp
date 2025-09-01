package com.rahul.instagramapp.models;

/**
 * Created by rahul on 8/17/25.
 */

public class StoryModel {

    private String userId;
    private String imageUrl;
    private long timestamp;
    private String userName;

    public StoryModel(){}

    public StoryModel(String userId,String imageUrl,long timestamp){
        this.userId = userId;
        this.imageUrl = imageUrl;
        this.timestamp = timestamp;
    }


    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getImageUrl() {
        return imageUrl;
    }


    public long getTimestamp() {
        return timestamp;
    }

    public String getUserName(){ return userName;}

    public void setUserName(String userName){this.userName = userName;}
}
