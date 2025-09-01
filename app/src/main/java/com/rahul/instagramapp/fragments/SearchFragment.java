package com.rahul.instagramapp.fragments;

import android.app.Fragment;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.rahul.instagramapp.R;
import com.rahul.instagramapp.adapter.UserAdapter;
import com.rahul.instagramapp.models.User;

import java.util.ArrayList;
import java.util.List;


/**
 * Created by rahul on 7/11/25.
 */

public class SearchFragment extends Fragment{

    private EditText editSearch;
    private RecyclerView recyclerUsers;
    public TextView textNoUserFound;

    private List<User> userList = new ArrayList<>();
    private UserAdapter userAdapter;
    private FirebaseFirestore db;
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_search, container, false);

        db = FirebaseFirestore.getInstance();
        editSearch = view.findViewById(R.id.edit_search);
        recyclerUsers = view.findViewById(R.id.recycler_users);
        recyclerUsers.setLayoutManager(new LinearLayoutManager(getActivity()));
        textNoUserFound = view.findViewById(R.id.textNoUserFound);
        userAdapter = new UserAdapter(userList, getActivity());
        recyclerUsers.setAdapter(userAdapter);



        editSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                String keyword = s.toString().trim();
                if(keyword.isEmpty()){
//                  Hide list and message when nothing is typed
                    userList.clear();
                    userAdapter.notifyDataSetChanged();
                    recyclerUsers.setVisibility(View.GONE);
                    textNoUserFound.setVisibility(View.GONE);
                }else{

                    searchUsers(keyword);
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        return view;
    }


    private void searchUsers(final String keyword) {
        final String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        db.collection("users")
                .orderBy("name")
                .startAt(keyword)
                .endAt(keyword + "\uf8ff")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        userList.clear();
//                      if search box was cleared before firestore returned do nothing
                        if(editSearch.getText().toString().trim().isEmpty()){
                            return;
                        }

                        userList.clear();
                        if (task.isSuccessful()) {
                            for (DocumentSnapshot snapshot : task.getResult()) {
                                User user = snapshot.toObject(User.class);

                                // Sanity check
                                if (user != null) {
                                    // Set UID from document ID
                                    user.setUid(snapshot.getId());

                                    // Debug log for each user
                                    Log.d("SearchDebug", "Found UID: " + user.getUid());

                                    // Exclude current user
                                    if (!user.getUid().equals(currentUserId)) {
                                        userList.add(user);
                                    }
                                }
                            }

                            // Log current user UID
                            Log.d("SearchDebug", "Current UID: " + currentUserId);

                            userAdapter.notifyDataSetChanged();

                            if (!keyword.isEmpty()) { // ✅ Only check when user typed something
                                if (userList.isEmpty()) {
                                    recyclerUsers.setVisibility(View.GONE);
                                    textNoUserFound.setVisibility(View.VISIBLE);
                                } else {
                                    recyclerUsers.setVisibility(View.VISIBLE);
                                    textNoUserFound.setVisibility(View.GONE);
                                }
                            }

                        } else {
                            Toast.makeText(getContext(), "Search failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

}
