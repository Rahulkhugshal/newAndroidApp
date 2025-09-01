package com.rahul.instagramapp.utils;

import android.support.annotation.NonNull;
import android.text.TextUtils;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by rahul on 8/5/25.
 */

public final class NotificationHelper {

        private NotificationHelper(){}

        private static FirebaseFirestore db(){ return FirebaseFirestore.getInstance();}

        private static String uid(){
            FirebaseAuth auth = FirebaseAuth.getInstance();

              return (auth.getCurrentUser() !=null ? auth.getCurrentUser().getUid():null);

        }

        private static boolean shouldNotify(String receiverId){
            String me = uid();
            return !TextUtils.isEmpty(receiverId) && !TextUtils.equals(receiverId,me) && !TextUtils.isEmpty(me);
        }

        private static Map<String ,Object> base(String type){
            Map<String,Object> map = new HashMap<String,Object>();
            map.put("type",type);
            map.put("senderId",uid());
            map.put("timestamp", FieldValue.serverTimestamp());
            return map;
        }

        public static void add(String receiverId,Map<String,Object> data){
            if(!shouldNotify(receiverId)) return;
            db().collection("users")
                    .document(receiverId)
                    .collection("notifications")
                    .add(data);
        }

        // Public Apis

        public static void sendLikeNotification(String postOwnerId,String postId){
            Map<String,Object> map = base("like");
            map.put("postId",postId);
            add(postOwnerId,map);

        }


        public static void sendCommentNotification(String postOwnerId,String postId){
            Map<String,Object> map = base("comment");
            map.put("postId",postId);
            add(postOwnerId,map);
        }

        public static void sendFollowNotification(String followedUserId){
            Map<String,Object> map = base("follow");
            add(followedUserId,map);
        }




    public static void deleteNotificationsByPost(@NonNull String postOwnerId, @NonNull String postId) {
        db().collection("users")
                .document(postOwnerId)
                .collection("notifications")
                .whereEqualTo("postId", postId)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override public void onSuccess(QuerySnapshot snapshots) {
                        if (snapshots == null) return;
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            doc.getReference().delete();
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override public void onFailure(@NonNull Exception e) {
                        // Optional: log error
                    }
                });
    }

    /**
     * (Optional) Clear all notifications for the current user (e.g., on logout or "Clear all").
     */
    public static void clearAllMyNotifications() {
        final String me = uid();
        if (TextUtils.isEmpty(me)) return;

        db().collection("users")
                .document(me)
                .collection("notifications")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override public void onSuccess(QuerySnapshot snapshots) {
                        if (snapshots == null) return;
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            doc.getReference().delete();
                        }
                    }
                });
    }




}
