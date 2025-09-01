package com.rahul.instagramapp.models;

import java.util.List;

/**
 * Created by rahul on 8/21/25.
 */

public class UserStoryModel {

    private String userId;
    private String userName;
    private List<StoryModel> stories;

    public UserStoryModel(){

    }

    public UserStoryModel(String userId,String userName,List<StoryModel>stories){
        this.userId = userId;
        this.userName = userName;
        this.stories = stories;
    }


    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public List<StoryModel> getStories() {
        return stories;
    }

    public void setStories(List<StoryModel> stories) {
        this.stories = stories;
    }
}
