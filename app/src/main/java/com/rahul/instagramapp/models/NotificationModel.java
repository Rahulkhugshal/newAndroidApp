package com.rahul.instagramapp.models;

public class NotificationModel {

    private String notificationId;
    private String receiverId;
    private String type;         // e.g., post_deleted, liked, comment
    private String postId;       // ID of the post (if relevant)
    private String message;      // The actual message to show
    private String fromUserId;   // Who triggered the notification
    private String profileUrl;
    private long timestamp;      // When the notification was created

    // Required empty constructor for Firestore
    public NotificationModel() {
    }

    public NotificationModel(String notificationId,String receiverId,String type, String postId, String message, String fromUserId,String profileUrl, long timestamp) {
        this.notificationId = notificationId;
        this.receiverId = receiverId;
        this.type = type;
        this.postId = postId;
        this.message = message;
        this.fromUserId = fromUserId;
        this.profileUrl =profileUrl;
        this.timestamp = timestamp;
    }

    // Getters and Setters
    public  String getNotificationId(){
        return notificationId;
    }
    public String getReceiverId(){
        return receiverId;
    }
    public void setNotificationId(String notificationId){
        this.notificationId = notificationId;
    }
    public void setReceiverId(String receiverId){
        this.receiverId = receiverId;
    }
    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getPostId() {
        return postId;
    }

    public void setPostId(String postId) {
        this.postId = postId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getFromUserId() {
        return fromUserId;
    }

    public void setFromUserId(String fromUserId) {
        this.fromUserId = fromUserId;
    }

    public String getProfileUrl(){
        return profileUrl;
    }
    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
