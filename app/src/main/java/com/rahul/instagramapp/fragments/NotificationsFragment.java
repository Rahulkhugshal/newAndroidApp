package com.rahul.instagramapp.fragments;

import android.app.Fragment;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;

import com.rahul.instagramapp.R;
import com.rahul.instagramapp.adapter.NotificationAdapter;
import com.rahul.instagramapp.models.NotificationModel;

import java.util.ArrayList;
import java.util.List;

public class NotificationsFragment extends Fragment {

    private RecyclerView recyclerView;
    private List<NotificationModel> notificationList;
    private NotificationAdapter notificationAdapter;
    private FirebaseFirestore db;
    private String currentUid;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_notifications, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewNotifications);
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));

        notificationList = new ArrayList<>();
        notificationAdapter = new NotificationAdapter(getActivity(), notificationList);
        recyclerView.setAdapter(notificationAdapter);

        db = FirebaseFirestore.getInstance();
        currentUid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        loadNotifications();

        return view;
    }

    private void loadNotifications() {
        db.collection("users")
                .document(currentUid)
                .collection("notifications")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        notificationList.clear();
                        for (DocumentSnapshot doc : queryDocumentSnapshots) {
                            NotificationModel model = doc.toObject(NotificationModel.class);
                            //Assign Firestore docId as notificationId
                            model.setNotificationId(doc.getId());
                            // Assign receiverId
                            model.setReceiverId(currentUid);
                            notificationList.add(model);
                        }
                        notificationAdapter.notifyDataSetChanged();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(getActivity(), "Failed to load notifications", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
