package com.example.chatabroad;

import android.content.Context;
import android.content.DialogInterface;
import android.support.annotation.NonNull;
import android.support.v7.app.AlertDialog;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;

    class ContactDialog {
    private static byte state;
    private final Button sendMessageRequestButton1;
    private final Button declineMessageRequestButton1;
    private final TextView removeContactTextView1;
    private final DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference(), chatRequestRef = rootRef.child("Chat Requests"),
            notificationRef = rootRef.child("Notifications"), acceptedContactsRef = rootRef.child("Accepted Chats");
    private String receiverUserId,senderUserId;

    ContactDialog(Button sendMessageRequestButton, Button declineMessageRequestButton, TextView removeContactTextView) {
        sendMessageRequestButton1 = sendMessageRequestButton;
        declineMessageRequestButton1 = declineMessageRequestButton;
        removeContactTextView1 = removeContactTextView;
    }

    void manageChatRequest(String getSenderUid, final Context mContext) {

        chatRequestRef.keepSynced(true);
        notificationRef.keepSynced(true);
        acceptedContactsRef.keepSynced(true);
        final FirebaseAuth mAuth = FirebaseAuth.getInstance();
        senderUserId = mAuth.getCurrentUser()!=null?mAuth.getCurrentUser().getUid():null;
        receiverUserId = getSenderUid;
        state = 0;

        chatRequestRef.child(senderUserId).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.hasChild(receiverUserId)) {
                    String request_type = String.valueOf(dataSnapshot.child(receiverUserId).child("request_type").getValue());

                    if (request_type.equals("sent")) {
                        state=1;
                        sendMessageRequestButton1.setText("Cancel Chat Request");
                    } else if (request_type.equals("received")) {
                        state=2;
                        sendMessageRequestButton1.setText("Accept Chat Request");
                        declineMessageRequestButton1.setVisibility(View.VISIBLE);
                        declineMessageRequestButton1.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                cancelChatRequest(sendMessageRequestButton1,declineMessageRequestButton1);
                                state=0;
                            }
                        });
                    } else {
                        state=3;
                    }
                } else {
                    acceptedContactsRef.child(senderUserId).addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                            if (dataSnapshot.hasChild(receiverUserId)) {
                                sendMessageRequestButton1.setVisibility(View.GONE);
                                removeContactTextView1.setVisibility(View.VISIBLE);
                            }
                        }
                        @Override
                        public void onCancelled(@NonNull DatabaseError databaseError) {}
                    });
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

        if (!senderUserId.equals(receiverUserId)) {
            sendMessageRequestButton1.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (state==0) {
                        // SEND CHAT REQUEST METHOD HERE!
                        chatRequestRef.child(senderUserId).child(receiverUserId).child("request_type").setValue("sent");
                        chatRequestRef.child(receiverUserId).child(senderUserId).child("request_type").setValue("received");
                        HashMap<String, String> chatNotificationMap = new HashMap<>();
                        chatNotificationMap.put("from", senderUserId);
                        chatNotificationMap.put("type", "request");
                        notificationRef.child(receiverUserId).push().setValue(chatNotificationMap);
                        state=1;
                        sendMessageRequestButton1.setText("Cancel Chat Request");

                    } else if (state==1) {
                        // CANCEL CHAT REQUEST METHOD HERE!
                        cancelChatRequest(sendMessageRequestButton1,declineMessageRequestButton1);
                        state=0;
                    } else if (state==2) {
                        // ACCEPT CHAT REQUEST METHOD HERE!
                        acceptedContactsRef.child(senderUserId).child(receiverUserId).setValue("");
                        acceptedContactsRef.child(receiverUserId).child(senderUserId).setValue("");
                        chatRequestRef.child(senderUserId).child(receiverUserId).removeValue();
                        chatRequestRef.child(receiverUserId).child(senderUserId).removeValue();
                        sendMessageRequestButton1.setVisibility(View.GONE);
                        state=3;
                        removeContactTextView1.setVisibility(View.VISIBLE);
                        declineMessageRequestButton1.setVisibility(View.GONE);
                    }
                }
            });
        } else {
            sendMessageRequestButton1.setVisibility(View.INVISIBLE);
        }

        removeContactTextView1.setEnabled(true);
        removeContactTextView1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder builder = new AlertDialog.Builder(mContext, R.style.AlertDialog);
                builder.setTitle("Are you Sure?").setMessage("Note: your chat will be deleted!");

                builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (!senderUserId.equals(receiverUserId)) {
                            acceptedContactsRef.child(receiverUserId).child(senderUserId).removeValue();
                            state=0;
                            sendMessageRequestButton1.setVisibility(View.VISIBLE);
                            sendMessageRequestButton1.setText("Send Request");
                            removeContactTextView1.setVisibility(View.GONE);
                        }
                    }
                });
                builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.cancel();
                    }
                });
                builder.show();
            }
        });
    }

    private void cancelChatRequest(final Button sendMessageRequestButton, final Button declineMessageRequestButton) {
        chatRequestRef.child(senderUserId).child(receiverUserId).removeValue();
        chatRequestRef.child(receiverUserId).child(senderUserId).removeValue();
        state=0;
        sendMessageRequestButton.setText("Send Request");
        declineMessageRequestButton.setVisibility(View.GONE);
    }
}
