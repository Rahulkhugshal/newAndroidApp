package com.rahul.instagramapp.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.rahul.instagramapp.R;
import com.rahul.instagramapp.models.NotificationModel;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {

    private Context context;
    private List<NotificationModel> notificationList;

    public NotificationAdapter(Context context, List<NotificationModel> notificationList) {
        this.context = context;
        this.notificationList = notificationList;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_notification, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(final ViewHolder holder, final int position) {
        final NotificationModel notification = notificationList.get(position);
        holder.txtMessage.setText(notification.getMessage());

        // Format timestamp
        String time = new SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                .format(new Date(notification.getTimestamp()));
        holder.txtTime.setText(time);

        // Handle Delete Button Click
        holder.btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String receiverId = notification.getReceiverId();  // userId (current user)
                String notificationId = notification.getNotificationId();  // Firestore doc ID

                if (receiverId != null && notificationId != null) {
                    FirebaseFirestore.getInstance()
                            .collection("users")
                            .document(receiverId)
                            .collection("notifications")
                            .document(notificationId)
                            .delete()
                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                @Override
                                public void onSuccess(Void aVoid) {
                                    int currentPosition = holder.getAdapterPosition();
                                    if (currentPosition != RecyclerView.NO_POSITION && currentPosition < notificationList.size()){

                                        notificationList.remove(currentPosition);
                                        notifyItemRemoved(currentPosition);
                                    }
                                    Toast.makeText(context, "Notification deleted", Toast.LENGTH_SHORT).show();
                                }
                            })
                            .addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(Exception e) {
                                    Toast.makeText(context, "Failed to delete", Toast.LENGTH_SHORT).show();
                                    Log.e("NotificationAdapter", "Error deleting notification", e);
                                }
                            });
                } else {
                    Toast.makeText(context, "Invalid data", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Load profile image
        if (notification.getProfileUrl() != null && !notification.getProfileUrl().isEmpty()) {
            Glide.with(context)
                    .load(notification.getProfileUrl())
                    .placeholder(R.drawable.ic_profile)
                    .into(holder.imageProfile);
            Log.e("notificationAdapter :", "profile url :" + notification.getProfileUrl());
        } else {
            Log.e("notificationAdapter :", "elseProfile url :" + notification.getProfileUrl());
        }
    }

    @Override
    public int getItemCount() {
        return notificationList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtMessage, txtTime;
        ImageView imageProfile, btnDelete;

        public ViewHolder(View itemView) {
            super(itemView);
            txtMessage = itemView.findViewById(R.id.txtMessage);
            txtTime = itemView.findViewById(R.id.txtTime);
            imageProfile = itemView.findViewById(R.id.imgProfile);
            btnDelete = itemView.findViewById(R.id.btnDelete); // Ensure this exists in layout
        }
    }
}
