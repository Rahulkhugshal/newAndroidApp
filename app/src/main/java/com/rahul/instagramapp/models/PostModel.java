package com.rahul.instagramapp.models;

import java.util.Date;

/**
 * Created by rahul on 8/14/25.
 * Model class for storing post details in Firestore.
 */

public class PostModel {

    private String postId;
    private String uid;
    private String name;
    public String imageUrl;
    private String caption;
    private Date timestamp;
    private long likeCount;
    private long commentCount;

    // Empty constructor required for Firestore deserialization
    public PostModel() {}

    // Parameterized constructor
    public PostModel(String postId, String uid, String name, String imageUrl, String caption,
                     Date timestamp, long likeCount, long commentCount) {
        this.postId = postId;
        this.uid = uid;
        this.name = name;
        this.imageUrl = imageUrl;
        this.caption = caption;
        this.timestamp = timestamp;
        this.likeCount = likeCount;
        this.commentCount = commentCount;
    }

    // Getters
    public String getPostId() {
        return postId;
    }

    public String getUid() {
        return uid;
    }

    public String getName(){return name;}
    public String getImageUrl() {
        return imageUrl;
    }

    public String getCaption() {
        return caption;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public long getLikeCount() {
        return likeCount;
    }

    public long getCommentCount() {
        return commentCount;
    }

    // Setters
    public void setPostId(String postId) {
        this.postId = postId;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public void setCaption(String caption) {
        this.caption = caption;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }

    public void setLikeCount(long likeCount) {
        this.likeCount = likeCount;
    }

    public void setCommentCount(long commentCount) {
        this.commentCount = commentCount;
    }
}
