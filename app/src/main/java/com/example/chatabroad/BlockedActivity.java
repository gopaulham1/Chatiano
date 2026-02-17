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

public class BlockedActivity extends AppCompatActivity {

    private RecyclerView blockRecycler;
    private DatabaseReference contactsRef, blockedUsersRef, usersRef, userStateRef;
    private ArrayList<String> changedId;
    private ArrayList<Boolean> changedBoolean;
    private HashMap<String,Boolean> defaultPosition;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blocked);
        initStuff();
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

    private void initStuff() {
        DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference();
        currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        contactsRef = rootRef.child("Contacts").child(currentUserId);
        usersRef = rootRef.child("Users");
        userStateRef = usersRef.child(currentUserId).child("userState");
        blockedUsersRef = rootRef.child("Users").child(currentUserId).child("Blocked");
        changedId = new ArrayList<>();
        changedBoolean = new ArrayList<>();
        defaultPosition = new HashMap<>();
        blockRecycler = findViewById(R.id.block_recycler_list);
        blockRecycler.setLayoutManager(new LinearLayoutManager(this));

        Toolbar mToolbar = findViewById(R.id.block_toolbar);
        setSupportActionBar(mToolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        getSupportActionBar().setTitle("Block Users");
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        for (int i = 0; i < changedId.size(); i++) {
            System.out.println(changedId.get(i) + " --> " + changedBoolean.get(i));
            if (changedBoolean.get(i)) {
                blockedUsersRef.child(changedId.get(i)).setValue("");
            } else {
                blockedUsersRef.child(changedId.get(i)).removeValue();
            }
        }
    }

    @Override
    protected void onStart() {
        super.onStart();

        FirebaseRecyclerOptions<Contacts> options = new FirebaseRecyclerOptions.Builder<Contacts>().setQuery(contactsRef, Contacts.class).build();
        FirebaseRecyclerAdapter<Contacts, BlockViewHolder> adapter = new FirebaseRecyclerAdapter<Contacts, BlockViewHolder>(options) {
            @Override
            protected void onBindViewHolder(@NonNull final BlockViewHolder holder, int position, @NonNull Contacts model) {
                final int i = holder.getAdapterPosition();
                final String visit_user_id = getRef(i).getKey();
                defaultPosition.put(visit_user_id,false);

                usersRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        DataSnapshot visitDs = dataSnapshot.child(visit_user_id);
                        holder.userName.setText(visitDs.child("name").getValue().toString());
                        holder.userStatus.setText(visitDs.child("phone").getValue().toString());
                        Picasso.get().load(visitDs.child("image2").getValue().toString()).placeholder(R.drawable.profile_image).into(holder.profileImage);

                        if (dataSnapshot.child(currentUserId).child("Blocked").hasChild(visit_user_id)) {
                            holder.switchCompat.setChecked(true);
                            defaultPosition.put(visit_user_id,true);
                        }
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {}
                });

                holder.switchCompat.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        if (defaultPosition.get(visit_user_id) == holder.switchCompat.isChecked()) {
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
            public BlockViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
                View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.users_dipslay_layout, viewGroup, false);
                BlockViewHolder viewHolder = new BlockViewHolder(view);
                return viewHolder;
            }
        };
        blockRecycler.setAdapter(adapter);
        adapter.startListening();
    }

    public static class BlockViewHolder extends RecyclerView.ViewHolder {

        SwitchCompat switchCompat;
        TextView userName, userStatus;
        CircleImageView profileImage;

            BlockViewHolder(@NonNull View itemView) {
            super(itemView);
            userName = itemView.findViewById(R.id.user_profile_name);
            userStatus = itemView.findViewById(R.id.user_status);
            profileImage = itemView.findViewById(R.id.users_profile_image);
            switchCompat = itemView.findViewById(R.id.switchNotification);
            userName.setTextColor(Color.WHITE);
            userStatus.setTextColor(Color.WHITE);
            switchCompat.setVisibility(View.VISIBLE);
            switchCompat.setChecked(false);
        }
    }
}


