package com.example.chatabroad;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

import java.util.HashMap;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class ChatsFragmentAdapter extends RecyclerView.Adapter<ChatsFragmentAdapter.MyViewHolder> {

    private final Context mContext;
    private final List<Contacts> mData;
    private HashMap<String, String> locked = new HashMap<>();
    private String currentUserId;
    private boolean canSetPassword;


    ChatsFragmentAdapter(Context mContext, List<Contacts> mData) {
        this.mContext = mContext;
        this.mData = mData;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(mContext).inflate(R.layout.users_dipslay_layout, viewGroup, false);
        return new MyViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull final MyViewHolder holder, int position) {
        final Contacts contacts = mData.get(position);
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        currentUserId = mAuth.getCurrentUser().getUid();
        final DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference().child("Users");
        final String retName = String.valueOf(contacts.getName());
        final String usersIds = contacts.getUid();
        final String[] retImage = {contacts.getImage()};
        final String state = String.valueOf(contacts.getPhone());
        final PrivateLock privateLock = new PrivateLock(mContext, currentUserId);
        holder.userName.setText(retName);
        holder.userStatus.setText(state);

        if (contacts.getImage() != null) Picasso.get().load(contacts.getImage()).placeholder(R.drawable.profile_image).into(holder.profileImage);
        usersRef.keepSynced(true);

        if (contacts.getPassword().length()>4 && contacts.getPassword()!=null) {
            locked.put(contacts.getUid(), contacts.getPassword());
            holder.lock.setVisibility(View.VISIBLE);
            canSetPassword = false;
        }

        holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                if (canSetPassword || holder.lock.getVisibility()==View.VISIBLE) {
                    System.out.println(locked.get(usersIds));
                } else {
                    privateLock.requestNewPassword(usersIds, retName, holder);
                }
                return true;
            }
        });


        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                usersRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot myDataSnapshot) {
                        if (holder.lock.getVisibility() != View.VISIBLE) {
                            DataSnapshot currentUserRef = myDataSnapshot.child(currentUserId);
                            Intent chatIntent = new Intent(mContext, ChatActivity.class);
                            boolean isBlocked = false;
                            if (myDataSnapshot.child(usersIds).child("Blocked").hasChild(currentUserId)) isBlocked = true;
                            String[] strings = {String.valueOf(currentUserRef.child("language").getValue()), String.valueOf(currentUserRef.child("locale").getValue()),
                                    usersIds, retImage[0], retName, state};
                            chatIntent.putExtra("strings", strings);
                            chatIntent.putExtra("isBlocked", isBlocked);
                            mContext.startActivity(chatIntent);
                        } else {
                            privateLock.validatePassword(locked.get(usersIds), holder);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {}
                });
            }
        });
    }

    @Override
    public int getItemCount() {
        return mData.size();
    }

    static class MyViewHolder extends RecyclerView.ViewHolder {

        final CircleImageView profileImage;
        final TextView userStatus, userName;
        final ImageView lock;

        MyViewHolder(@NonNull View itemView) {
            super(itemView);

            profileImage = itemView.findViewById(R.id.users_profile_image);
            userStatus = itemView.findViewById(R.id.user_status);
            userStatus.setTextColor(Color.WHITE);
            userName = itemView.findViewById(R.id.user_profile_name);
            userName.setTextColor(Color.WHITE);
            lock = itemView.findViewById(R.id.user_online_status);
        }
    }
}

