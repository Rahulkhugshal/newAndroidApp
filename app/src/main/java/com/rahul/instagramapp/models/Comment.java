package com.rahul.instagramapp.models;

/**
 * Created by rahul on 7/27/25.
 */



public class Comment {
    private String uid;
    private String text;

    private long timestamp;

    public Comment() {
        // Empty constructor required for Firestore
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
