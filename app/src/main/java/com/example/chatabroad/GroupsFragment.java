package com.example.chatabroad;


import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.LinkedHashSet;


/**
 * A simple {@link Fragment} subclass.
 */
public class GroupsFragment extends Fragment {

    private View groupFragmentView;
    private ListView list_view;
    private ArrayAdapter<String> arrayAdapter;
    private final ArrayList<String> list_of_groups = new ArrayList<>();
    private DatabaseReference currentUserRef;
    private FirebaseUser currentUser;

    public GroupsFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        groupFragmentView =  inflater.inflate(R.layout.fragment_groups, container, false);
        System.out.println("------THIS IS THE GROUPS FRAGMENT-------");
        initializeFields();

        if (currentUser==null) {
            Intent intent = new Intent(getContext(),NewPhoneLoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        } else {
            retrieveAndDisplayGroups();

            list_view.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {

                    return false;
                }
            });

            list_view.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    final String currentGroupName = parent.getItemAtPosition(position).toString();
                    currentUserRef.addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                            sendUserToGroupChatActivity(currentGroupName, String.valueOf(dataSnapshot.child("language").getValue()),String.valueOf(dataSnapshot.child("locale").getValue()));
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError databaseError) {
                        }
                    });
                }
            });
        }
        return groupFragmentView;
    }



    private void initializeFields() {
        list_view = groupFragmentView.findViewById(R.id.list_view);
        arrayAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_list_item_1, list_of_groups);
        list_view.setAdapter(arrayAdapter);
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        String currentUserId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : null;
        currentUserRef = FirebaseDatabase.getInstance().getReference().child("Users").child(currentUserId);
        currentUser = mAuth.getCurrentUser();
    }

    private void retrieveAndDisplayGroups() {
        currentUserRef.child("Group").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                LinkedHashSet<String> set = new LinkedHashSet<>();
                for (DataSnapshot s:dataSnapshot.getChildren()) set.add(s.getKey());
                list_of_groups.clear();
                list_of_groups.addAll(set);
                arrayAdapter.notifyDataSetChanged();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {}
        });
    }

    private void sendUserToGroupChatActivity(String groupName, String language, String locale) {
        Intent groupChatIntent = new Intent(getContext(), NewGroupChatActivity.class);
        groupChatIntent.putExtra("groupName", groupName);
        groupChatIntent.putExtra("language", language);
        groupChatIntent.putExtra("locale", locale);
        startActivity(groupChatIntent);
    }
}
