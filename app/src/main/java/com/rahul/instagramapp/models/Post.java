package com.rahul.instagramapp.models;

import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;
import java.util.Map;

public class Post {
    private String uid;
    private String userId;
    private String postId;
    private String username;
    private String caption;
    public String imageUrl;
    private String profileUrl;

    private Map<String,Boolean> likes;
    private int commentCount;

    @ServerTimestamp
    private Date timestamp;  // ✅ Automatically handled by Firestore

    public Post() {}

    public Post(String uid,String userId, String postId, String username, String caption, String imageUrl, String profileUrl) {
        this.uid = uid;
        this.userId= userId;
        this.postId = postId;
        this.username = username;
        this.caption = caption;
        this.imageUrl = imageUrl;
        this.profileUrl = profileUrl;


        // No need to set timestamp manually
    }

    // Getters
    public String getUid() {
        return uid;
    }
    public String getUserId() {
        return userId;
    }

    public String getPostId() {
        return postId;
    }

    public String getUsername() {
        return username;
    }

    public String getCaption() {
        return caption;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getProfileUrl() {
        return profileUrl;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public Map<String,Boolean>getLikes(){
        return likes;
    }
    public  int getLikeCount(){

        return likes !=null ? likes.size() :0;
    }

    public int getCommentCount(){ return  commentCount;}

    // Setters (optional, if needed)
    public void setUid(String uid) {
        this.uid = uid;
    }
    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setPostId(String postId) {
        this.postId = postId;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setCaption(String caption) {
        this.caption = caption;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public void setProfileUrl(String profileUrl) {
        this.profileUrl = profileUrl;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }
    public void setCommentCount(int commentCount){this.commentCount=commentCount;}
}
