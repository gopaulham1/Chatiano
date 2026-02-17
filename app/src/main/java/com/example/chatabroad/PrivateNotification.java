package com.example.chatabroad;

import android.graphics.Color;
import android.support.annotation.NonNull;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.SwitchCompat;
import android.support.v7.widget.Toolbar;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.TextView;
import android.widget.Toast;

import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.HashMap;

import de.hdodenhof.circleimageview.CircleImageView;

public class PrivateNotification extends AppCompatActivity {

    private RecyclerView privateNotificationsRecycler;
    private DatabaseReference contactsRef, noNotificationRef, usersRef, userStateRef;
    private ArrayList<String> changedId;
    private ArrayList<Boolean> changedBoolean;
    private HashMap<String,Boolean> defaultPosition;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_private_notification);

        DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference();
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        contactsRef = rootRef.child("Contacts").child(currentUserId);
        usersRef = rootRef.child("Users");
        userStateRef = usersRef.child(currentUserId).child("userState");
        noNotificationRef = rootRef.child("Notifications").child("Private").child(currentUserId);
        changedId = new ArrayList<>();
        changedBoolean = new ArrayList<>();
        defaultPosition = new HashMap<>();
        privateNotificationsRecycler = findViewById(R.id.private_notifications_recycler_list);
        privateNotificationsRecycler.setLayoutManager(new LinearLayoutManager(this));

        Toolbar mToolbar = findViewById(R.id.find_friends_toolbar);
        setSupportActionBar(mToolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        getSupportActionBar().setTitle("Remove Notifications");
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

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        for (int i = 0; i < changedId.size(); i++) {
            System.out.println(changedId.get(i) + " --> " + changedBoolean.get(i));
            if (changedBoolean.get(i)) {
                noNotificationRef.child(changedId.get(i)).removeValue();
            } else {
                noNotificationRef.child(changedId.get(i)).setValue("");
            }
        }
    }

    @Override
    protected void onStart() {
        super.onStart();

        FirebaseRecyclerOptions<Contacts> options = new FirebaseRecyclerOptions.Builder<Contacts>().setQuery(contactsRef, Contacts.class).build();
        FirebaseRecyclerAdapter<Contacts, PrivateNotificationViewHolder> adapter = new FirebaseRecyclerAdapter<Contacts, PrivateNotificationViewHolder>(options) {
            @Override
            protected void onBindViewHolder(@NonNull final PrivateNotificationViewHolder holder, int position, @NonNull Contacts model) {
                final int i = holder.getAdapterPosition();
                final String visit_user_id = getRef(i).getKey();
                holder.switchCompat.setVisibility(View.VISIBLE);
                defaultPosition.put(visit_user_id,true);

                usersRef.child(visit_user_id).addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        holder.userName.setText(dataSnapshot.child("name").getValue().toString());
                        holder.userStatus.setText(dataSnapshot.child("phone").getValue().toString());
                        Picasso.get().load(dataSnapshot.child("image2").getValue().toString()).placeholder(R.drawable.profile_image).into(holder.profileImage);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {}
                });

                noNotificationRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        if (dataSnapshot.hasChild(visit_user_id)) {
                            holder.switchCompat.setChecked(false);
                            defaultPosition.put(visit_user_id,false);
                        }
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {}
                });

                holder.switchCompat.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                            if (defaultPosition.get(visit_user_id) == holder.switchCompat.isChecked()) {
                                Toast.makeText(PrivateNotification.this, "Nothing Changed", Toast.LENGTH_SHORT).show();
                                changedBoolean.remove(changedId.indexOf(visit_user_id));
                                changedId.remove(visit_user_id);
                            } else {
                                changedId.add(visit_user_id);
                                changedBoolean.add(holder.switchCompat.isChecked());
                            }
                    }
                });
            }

            @NonNull
            @Override
            public PrivateNotificationViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
                View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.users_dipslay_layout, viewGroup, false);
                PrivateNotificationViewHolder viewHolder = new PrivateNotificationViewHolder(view);
                return viewHolder;
            }
        };
        privateNotificationsRecycler.setAdapter(adapter);
        adapter.startListening();
    }

    public static class PrivateNotificationViewHolder extends RecyclerView.ViewHolder {

        SwitchCompat switchCompat;
        TextView userName, userStatus;
        CircleImageView profileImage;

            PrivateNotificationViewHolder(@NonNull View itemView) {
            super(itemView);
            userName = itemView.findViewById(R.id.user_profile_name);
            userStatus = itemView.findViewById(R.id.user_status);
            profileImage = itemView.findViewById(R.id.users_profile_image);
            switchCompat = itemView.findViewById(R.id.switchNotification);
            userName.setTextColor(Color.WHITE);
            userStatus.setTextColor(Color.WHITE);
            switchCompat.setChecked(true);
        }
    }
}
