package com.example.chatabroad;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.support.annotation.NonNull;
import android.view.View;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

public class HelpRequestFragment {

    private DatabaseReference getRefRef;
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentUserId = mAuth.getCurrentUser().getUid();
    private RequestFragment.RequestViewHolder holder;
    private Context getContext;

    HelpRequestFragment(DatabaseReference getRefRef1, RequestFragment.RequestViewHolder requestViewHolder1, Context getContext1) {
        getRefRef = getRefRef1;
        holder = requestViewHolder1;
        getContext = getContext1;
    }

    void elseMethod(final DatabaseReference rootRef,final DatabaseReference usersRef, final DatabaseReference groupMembersRef) {

        getRefRef.keepSynced(true);

        getRefRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot chatRequestDataSnapshot) {

                if (chatRequestDataSnapshot.hasChild("groupName") && chatRequestDataSnapshot.hasChild("from")) {

                    final String groupName = String.valueOf(chatRequestDataSnapshot.child("groupName").getValue());
                    final String senderId = String.valueOf(chatRequestDataSnapshot.child("from").getValue());

                    usersRef.child(senderId).addValueEventListener(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot userInfoDataSnapshot) {
                            if (userInfoDataSnapshot.hasChild("image")) {
                                final String requestProfileImage = String.valueOf(userInfoDataSnapshot.child("image").getValue());
                                Picasso.get().load(requestProfileImage).into(holder.profileImage);
                            }
                            final String requestUserName = String.valueOf(userInfoDataSnapshot.child("name").getValue());
                            holder.userName.setText(requestUserName);
                            holder.userStatus.setText("invites you to his group: " + groupName);

                            holder.itemView.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    CharSequence options[] = new CharSequence[]{
                                            "Accept", "Cancel"
                                    };
                                    AlertDialog.Builder builder = new AlertDialog.Builder(getContext);
                                    builder.setTitle(requestUserName + "  Group Invitation");
                                    builder.setItems(options, new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {
                                            if (which == 0) {
                                                usersRef.child(currentUserId).child("Group").child(groupName).setValue("guest").addOnCompleteListener(new OnCompleteListener<Void>() {
                                                    @Override
                                                    public void onComplete(@NonNull Task<Void> task) {
                                                        if (task.isSuccessful()) {
                                                            groupMembersRef.child(groupName).child(currentUserId).setValue("").addOnCompleteListener(new OnCompleteListener<Void>() {
                                                                @Override
                                                                public void onComplete(@NonNull Task<Void> task) {
                                                                    if (task.isSuccessful()) {
                                                                        Toast.makeText(getContext, "Added to the group Successfully", Toast.LENGTH_SHORT).show();
                                                                    }
                                                                }
                                                            });

                                                            getRefRef.removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
                                                                @Override
                                                                public void onComplete(@NonNull Task<Void> task) {
                                                                    if (task.isSuccessful()) {
                                                                        Toast.makeText(getContext, "Chat Request Removed", Toast.LENGTH_LONG).show();
                                                                    }
                                                                }
                                                            });
                                                        }
                                                    }
                                                });
                                            } else if (which == 1) {
                                                getRefRef.removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
                                                    @Override
                                                    public void onComplete(@NonNull Task<Void> task) {
                                                        if (task.isSuccessful()) {
                                                            Toast.makeText(getContext, "Request Ignored Successfully", Toast.LENGTH_LONG).show();
                                                        }
                                                    }
                                                });
                                            }
                                            rootRef.child("Potential Group Members").child(groupName).child(currentUserId).removeValue();
                                        }
                                    });
                                    builder.show();
                                }
                            });
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError databaseError) {

                        }
                    });
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                System.out.println("Step 22 complete");
            }
        });
    }
}

