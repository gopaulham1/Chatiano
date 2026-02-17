package com.example.chatabroad;

import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ChatsFragment extends Fragment {

    private RecyclerView chatsList;
    private List<Contacts> lstContact;
    private boolean isReEntered;

    public ChatsFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_chats, container, false);
        chatsList = v.findViewById(R.id.chats_list);
        lstContact = new ArrayList<>();
        isReEntered = false;
        setUserVisibleHint(true);
        return v;
    }

    @Override
    public void onStart() {
        super.onStart();
        displayStuffNeeded();
        isReEntered = true;
    }

    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        if (this.isVisible() && isVisibleToUser) {
            if (isReEntered) sortOutStuff(lstContact);
        }
    }

    private void displayStuffNeeded() {
        lstContact = new ArrayList<>();
        final DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference();
        final FirebaseAuth mAuth = FirebaseAuth.getInstance();
        final String currentUserId = mAuth.getCurrentUser().getUid();
        final DatabaseReference lockedRef = rootRef.child("Locked Chats");
        rootRef.keepSynced(true);
        lockedRef.keepSynced(true);

        rootRef.child("Users").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull final DataSnapshot userInfoDataSnapshot) {
                lockedRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(final @NonNull DataSnapshot lockedDataSnapshot) {
                        rootRef.child("Accepted Chats").child(currentUserId).addChildEventListener(new ChildEventListener() {
                            @Override
                            public void onChildAdded(@NonNull final DataSnapshot contactsIdDataSnapshot, @Nullable String s) {
                                final Contacts contacts = userInfoDataSnapshot.child(contactsIdDataSnapshot.getKey()).getValue(Contacts.class);
                                DataSnapshot tempDataSnapshot = userInfoDataSnapshot.child(contactsIdDataSnapshot.getKey());
                                if (tempDataSnapshot.hasChild("phone")) contacts.setStatus(String.valueOf(tempDataSnapshot.child("phone").getValue()));
                                if (tempDataSnapshot.hasChild("image2")) contacts.setImage(String.valueOf(tempDataSnapshot.child("image2").getValue()));

                                if (lockedDataSnapshot.hasChild(currentUserId)) {
                                    if (lockedDataSnapshot.child(currentUserId).hasChild(contactsIdDataSnapshot.getKey())) {
                                        contacts.setPassword(String.valueOf(lockedDataSnapshot.child(currentUserId).child(contactsIdDataSnapshot.getKey()).getValue()));
                                    }
                                }
                                lstContact.add(contacts);
                                sortOutStuff(lstContact);
                            }
                            @Override
                            public void onChildChanged(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {}
                            @Override
                            public void onChildRemoved(@NonNull DataSnapshot dataSnapshot) {}
                            @Override
                            public void onChildMoved(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {}
                            @Override
                            public void onCancelled(@NonNull DatabaseError databaseError) {}
                        });
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {}
                });
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {}
        });
    }
    private void sortOutStuff(List<Contacts> contact) {
        ChatsFragmentAdapter chatsFragmentAdapter = new ChatsFragmentAdapter(getContext(), contact);
        chatsList.setLayoutManager(new LinearLayoutManager(getActivity()));
        chatsList.setAdapter(chatsFragmentAdapter);
    }
}
