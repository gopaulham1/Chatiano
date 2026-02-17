package com.example.chatabroad;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.Toolbar;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class NewAddUsersToGroupActivity extends AppCompatActivity implements GroupUsersAdapter.OnNoteListener {

    private final ArrayList<Contacts> contacts = new ArrayList<>();
    private final ArrayList<String> tryWhichToAdd = new ArrayList<>();
    private DatabaseReference rootRef, usersRef, chatRequestRef, notificationRef, userStateRef, contactsRef, potentialGroupRef, groupMemberNameRef;
    private GroupUsersAdapter adapter;
    private String currentUserId;
    private int command;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_users_to_group);
        initStuff();
        initImageBitmaps();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        super.onCreateOptionsMenu(menu);
        getMenuInflater().inflate(R.menu.add_friends_to_group,menu);
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        userStateRef.setValue("online");
    }

    @Override
    protected void onPause() {
        super.onPause();
        userStateRef.setValue("offline");
    }

    private void initImageBitmaps() {
        if (command == 0) {
            System.out.println("COMMAND IS "+command);
            showAllContacts();
        } else if (command == 1) {
            System.out.println("COMMAND IS "+command);
            showAllApartFromMembers();
        } else {
            System.out.println("COMMAND IS "+command);
            showGroupMembers();
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        super.onOptionsItemSelected(item);
        if (item.getItemId() == R.id.continue_path) {
            System.out.println("------CALLING ARRAYLIST FROM FORWARD BUTTON "+tryWhichToAdd);

            for (final String receiverUid: tryWhichToAdd) {

                if (command == 0 || command == 1) {

                    DatabaseReference chatRequestKeyRef = chatRequestRef.child(receiverUid).push();
                    String messagePushId = chatRequestKeyRef.getKey();

                    Map<String,Object> chatRequestMap = new HashMap<>();
                    chatRequestMap.put("groupName", getIntent().getStringExtra("groupName"));
                    chatRequestMap.put("from", currentUserId);

                    chatRequestRef.child(receiverUid).child(messagePushId).updateChildren(chatRequestMap).addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if (task.isSuccessful()) {
                                rootRef.child("Potential Group Members").child(getIntent().getStringExtra("groupName")).child(receiverUid).setValue("");
                                HashMap<String, String> chatNotificationMap = new HashMap<>();
                                chatNotificationMap.put("from", currentUserId);
                                chatNotificationMap.put("type", "groupRequest");

                                notificationRef.child(receiverUid).push().setValue(chatNotificationMap).addOnCompleteListener(new OnCompleteListener<Void>() {
                                    @Override
                                    public void onComplete(@NonNull Task<Void> task) {
                                        if (task.isSuccessful()) {
                                            Log.i("Notification Added", "SUCCESS");
                                        }
                                    }
                                });
                            }
                        }
                    });

                } else if (command == 2) {

                    rootRef.child("GroupMembers").child(getIntent().getStringExtra("groupName")).child(receiverUid).removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if (task.isSuccessful()) {
                                rootRef.child("Users").child(receiverUid).child("Group").child(getIntent().getStringExtra("groupName")).removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
                                    @Override
                                    public void onComplete(@NonNull Task<Void> task) {
                                        if (task.isSuccessful()) {
                                            Toast.makeText(NewAddUsersToGroupActivity.this, "Members Removed Successfully", Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                });
                            }
                        }
                    });
                }
            }
            finish();
        }
        return true;
    }

    private void showGroupMembers() {
        usersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(final @NonNull DataSnapshot usersDataSnapshot) {
                groupMemberNameRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull final DataSnapshot groupMemberDataSnapshot) {
                        contactsRef.addChildEventListener(new ChildEventListener() {
                            @Override
                            public void onChildAdded(@NonNull DataSnapshot contactsDataSnapshot, @Nullable String s) {
                                if (groupMemberDataSnapshot.hasChild(contactsDataSnapshot.getKey())) {
                                    Contacts contactsInfo = usersDataSnapshot.child(contactsDataSnapshot.getKey()).getValue(Contacts.class);
                                    contactsInfo.setCommand(command);
                                    contacts.add(contactsInfo);
                                    adapter.notifyDataSetChanged();
                                }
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

    private void showAllApartFromMembers() {
        usersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(final @NonNull DataSnapshot usersDataSnapshot) {
                potentialGroupRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(final @NonNull DataSnapshot potentialGroupDataSnapshot) {
                        groupMemberNameRef.addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(final @NonNull DataSnapshot groupMemberDataSnapshot) {
                                contactsRef.addChildEventListener(new ChildEventListener() {
                                    @Override
                                    public void onChildAdded(@NonNull DataSnapshot contactsDataSnapshot, @Nullable String s) {
                                        if (!potentialGroupDataSnapshot.hasChild(contactsDataSnapshot.getKey()) && !groupMemberDataSnapshot.hasChild(contactsDataSnapshot.getKey())) {
                                            System.out.println("FINAL OUTCOME IS  "+contactsDataSnapshot.getKey());
                                            Contacts contactsInfo = usersDataSnapshot.child(contactsDataSnapshot.getKey()).getValue(Contacts.class);
                                            contactsInfo.setCommand(command);
                                            contacts.add(contactsInfo);
                                            adapter.notifyDataSetChanged();
                                        }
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
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {}
        });
    }

    private void showAllContacts() {
        contacts.clear();
        usersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull final DataSnapshot usersDataSnapshot) {
                contactsRef.addChildEventListener(new ChildEventListener() {
                    @Override
                    public void onChildAdded(@NonNull DataSnapshot contactsDataSnapshot, @Nullable String s) {
                            Contacts contactsInfo = usersDataSnapshot.child(contactsDataSnapshot.getKey()).getValue(Contacts.class);
                            contactsInfo.setCommand(command);
                            contacts.add(contactsInfo);
                            adapter.notifyDataSetChanged();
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

    private void initStuff() {
        command = getIntent().getIntExtra("command",100);
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        currentUserId = mAuth.getCurrentUser()!=null?mAuth.getCurrentUser().getUid():null;
        rootRef = FirebaseDatabase.getInstance().getReference();
        usersRef = rootRef.child("Users");
        DatabaseReference groupMemberRef = rootRef.child("GroupMembers");
        chatRequestRef = rootRef.child("Chat Requests");
        notificationRef = rootRef.child("Notifications");
        contactsRef = rootRef.child("Contacts").child(currentUserId);
        groupMemberNameRef = groupMemberRef.child(getIntent().getStringExtra("groupName"));
        contactsRef.keepSynced(true);
        userStateRef = usersRef.child(currentUserId).child("userState");
        groupMemberRef.keepSynced(true);
        chatRequestRef.keepSynced(true);
        potentialGroupRef = rootRef.child("Potential Group Members").child(getIntent().getStringExtra("groupName"));
        RecyclerView recyclerView = findViewById(R.id.find_friends_recycler_list);
        adapter = new GroupUsersAdapter(contacts,this);
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        Toolbar usersGroupToolbar = findViewById(R.id.find_friends_toolbar);
        setSupportActionBar(usersGroupToolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowCustomEnabled(true);
        getSupportActionBar().setTitle("Users Group");
    }

    @Override
    public void onNoteClick(int position) {
        if (command != 3) {
            if (tryWhichToAdd.contains(contacts.get(position).getUid())) {
                tryWhichToAdd.remove(contacts.get(position).getUid());
                System.out.println(" THIS IS THE TRYWHICHTOADD ARRAYLIST " + tryWhichToAdd);
            } else {
                tryWhichToAdd.add(contacts.get(position).getUid());
                System.out.println(" THIS IS THE TRYWHICHTOADD ARRAYLIST " + tryWhichToAdd);
            }
        }
    }
}
