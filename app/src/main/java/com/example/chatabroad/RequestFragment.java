package com.example.chatabroad;


import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v4.app.Fragment;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

import de.hdodenhof.circleimageview.CircleImageView;

public class RequestFragment extends Fragment {

    private RecyclerView myRequestsList;
    private DatabaseReference rootRef, chatRequestRef, usersRef, groupMembersRef, acceptedChatsRef;
    private String currentUserId;


    public RequestFragment() {
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View requestsFragmentView = inflater.inflate(R.layout.fragment_request, container, false);

        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        if (mAuth.getCurrentUser() == null) {
            System.out.println("OMG ITS NULL");
            Intent intent = new Intent(getContext(), NewPhoneLoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            System.out.println("THIS IS THE CULPRIT 2");
            startActivity(intent);
        } else {
            currentUserId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : null;
            rootRef = FirebaseDatabase.getInstance().getReference();
            usersRef = rootRef.child("Users");
            acceptedChatsRef = rootRef.child("Accepted Chats");
            groupMembersRef = rootRef.child("GroupMembers");
            chatRequestRef = rootRef.child("Chat Requests");

            usersRef.keepSynced(true);
            groupMembersRef.keepSynced(true);
            chatRequestRef.keepSynced(true);
            acceptedChatsRef.keepSynced(true);

            myRequestsList = requestsFragmentView.findViewById(R.id.chat_requests_list);
            myRequestsList.setLayoutManager(new LinearLayoutManager(getContext()));
        }

        return requestsFragmentView;
    }

    @Override
    public void onStart() {
        super.onStart();
        FirebaseAuth mAuth = FirebaseAuth.getInstance();

        if (mAuth.getCurrentUser() == null) {
            Intent intent = new Intent(getContext(), NewPhoneLoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        } else {

            FirebaseRecyclerOptions<Contacts> options = new FirebaseRecyclerOptions.Builder<Contacts>().setQuery(chatRequestRef.child(currentUserId), Contacts.class).build();
            FirebaseRecyclerAdapter<Contacts, RequestViewHolder> adapter = new FirebaseRecyclerAdapter<Contacts, RequestViewHolder>(options) {
                @Override
                protected void onBindViewHolder(@NonNull final RequestViewHolder holder, int position, @NonNull Contacts model) {

                    final String list_user_id = getRef(position).getKey();

                    if (list_user_id.length() == 28) {

                        DatabaseReference getTypeRef = getRef(position).child("request_type").getRef();
                        getTypeRef.addValueEventListener(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                                if (dataSnapshot.exists()) {
                                    final String type = String.valueOf(dataSnapshot.getValue());
                                    if (type.equals("received")) {
                                        usersRef.child(list_user_id).addValueEventListener(new ValueEventListener() {
                                            @Override
                                            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                                                if (dataSnapshot.hasChild("image")) {
                                                    final String requestProfileImage = String.valueOf(dataSnapshot.child("image").getValue());
                                                    Picasso.get().load(requestProfileImage).placeholder(R.drawable.profile_image).into(holder.profileImage);
                                                }
                                                final String requestUserName = String.valueOf(dataSnapshot.child("name").getValue());

                                                holder.userName.setText(requestUserName);
                                                holder.userStatus.setText("Pleads Your Friendship");

                                                holder.itemView.setOnClickListener(new View.OnClickListener() {
                                                    @Override
                                                    public void onClick(View v) {
                                                        CharSequence options[] = new CharSequence[]{
                                                                "Accept", "Cancel"
                                                        };
                                                        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
                                                        builder.setTitle(requestUserName + "  Chat Request");
                                                        builder.setItems(options, new DialogInterface.OnClickListener() {
                                                            @Override
                                                            public void onClick(DialogInterface dialog, int which) {
                                                                if (which == 0) {
                                                                    Toast.makeText(getContext(), "Phase 1", Toast.LENGTH_SHORT).show();
                                                                    acceptedChatsRef.child(currentUserId).child(list_user_id).setValue("");
                                                                    acceptedChatsRef.child(list_user_id).child(currentUserId).setValue("");
                                                                    chatRequestRef.child(currentUserId).child(list_user_id).removeValue();
                                                                    chatRequestRef.child(list_user_id).child(currentUserId).removeValue();
                                                                } else if (which == 1) {
                                                                    Toast.makeText(getContext(), "Phase 2", Toast.LENGTH_SHORT).show();
                                                                    chatRequestRef.child(currentUserId).child(list_user_id).removeValue();
                                                                    chatRequestRef.child(list_user_id).child(currentUserId).removeValue();
                                                                }
                                                            }
                                                        });
                                                        builder.show();
                                                    }
                                                });
                                            }

                                            @Override
                                            public void onCancelled(@NonNull DatabaseError databaseError) {
                                                System.out.println("Step 22 complete");
                                            }
                                        });
                                    } else if (type.equals("sent")) {
                                        usersRef.child(list_user_id).addValueEventListener(new ValueEventListener() {
                                            @Override
                                            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                                                if (dataSnapshot.hasChild("image")) {
                                                    final String requestProfileImage = String.valueOf(dataSnapshot.child("name").getValue());
                                                    Picasso.get().load(requestProfileImage).into(holder.profileImage);
                                                }
                                                final String requestUserName = String.valueOf(dataSnapshot.child("name").getValue());
                                                holder.userName.setText(requestUserName);
                                                holder.userStatus.setText("you have sent a request to " + requestUserName);

                                                holder.itemView.setOnClickListener(new View.OnClickListener() {
                                                    @Override
                                                    public void onClick(View v) {
                                                        CharSequence options[] = new CharSequence[]{
                                                                "Cancel Chat Request"
                                                        };
                                                        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
                                                        builder.setTitle("Already Sent Request");
                                                        builder.setItems(options, new DialogInterface.OnClickListener() {
                                                            @Override
                                                            public void onClick(DialogInterface dialog, int which) {
                                                                if (which == 0) {
                                                                    chatRequestRef.child(currentUserId).child(list_user_id).removeValue();
                                                                    chatRequestRef.child(list_user_id).child(currentUserId).removeValue();
                                                                }
                                                            }
                                                        });
                                                        builder.show();
                                                    }
                                                });
                                            }

                                            @Override
                                            public void onCancelled(@NonNull DatabaseError databaseError) {
                                                System.out.println("Step 22 complete");
                                            }
                                        });
                                    } else {
                                        Log.i("Info", "Else");
                                    }
                                }
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError databaseError) {
                                System.out.println("Step 23 complete");
                            }
                        });
                    } else {
                        HelpRequestFragment helpRequestFragment = new HelpRequestFragment(getRef(holder.getAdapterPosition()), holder, getContext());
                        helpRequestFragment.elseMethod(rootRef, usersRef, groupMembersRef);
                    }
                }

                @NonNull
                @Override
                public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
                    View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.users_dipslay_layout, viewGroup, false);
                    return new RequestViewHolder(view);
                }
            };

            myRequestsList.setAdapter(adapter);
            adapter.startListening();
        }
    }

    public static class RequestViewHolder extends RecyclerView.ViewHolder {

        final TextView userName, userStatus;
        final CircleImageView profileImage;

        RequestViewHolder(@NonNull View itemView) {
            super(itemView);

            userName = itemView.findViewById(R.id.user_profile_name);
            userStatus = itemView.findViewById(R.id.user_status);
            profileImage = itemView.findViewById(R.id.users_profile_image);
        }
    }
}
