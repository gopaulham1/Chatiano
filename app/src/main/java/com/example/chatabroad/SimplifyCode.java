package com.example.chatabroad;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.support.annotation.NonNull;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

class SimplifyCode {
    private Context mContext;
    private MessageAdapter.MessageViewHolder messageViewHolder;
    private List<Messages> userMessageList;
    private Intent objectIntent;
    private DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference();


    SimplifyCode(Context context) {
        mContext = context;
    }

    void sendUserToAnotherActivity(Class destinationContext, boolean backAble) {
        objectIntent = new Intent(mContext,destinationContext);
        if (backAble)
        objectIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        mContext.startActivity(objectIntent);
    }

    void sendUserToAnotherActivity(Class destinationContext,String key1,String value1,String key2,int value2) {
        objectIntent = new Intent(mContext,destinationContext);
        objectIntent.putExtra(key1,value1);
        objectIntent.putExtra(key2,value2);
        mContext.startActivity(objectIntent);
    }

    SimplifyCode(MessageAdapter.MessageViewHolder messageViewHolder1, List<Messages> userMessageList1) {
        messageViewHolder = messageViewHolder1;
        userMessageList = userMessageList1;
        rootRef.keepSynced(true);
    }

    void alertDialogMethod(final String[] optionNames, final int i, final String whoRU) {
        AlertDialog.Builder builder = new AlertDialog.Builder(messageViewHolder.itemView.getContext());
        builder.setTitle("Delete Message?");
        builder.setItems(optionNames, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (which == 0) {
                    if (whoRU.equals("sender")) {
                        rootRef.child("Messages").child(userMessageList.get(i).getFrom()).child(userMessageList.get(i).getTo()).child(userMessageList.get(i).getMessageId()).removeValue();
                    } else {
                        rootRef.child("Messages").child(userMessageList.get(i).getTo()).child(userMessageList.get(i).getFrom()).child(userMessageList.get(i).getMessageId()).removeValue();
                    }
                } else if (which == 1 && !optionNames[1].equals("Cancel")) {
                    if (optionNames[1].equals("View this Image")) {
                        objectIntent = new Intent(messageViewHolder.itemView.getContext(), ImageViewerActivity.class);
                        objectIntent.putExtra("url", userMessageList.get(i).getMessage());
                    } else {
                        objectIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(userMessageList.get(i).getMessage()));
                    }
                    messageViewHolder.itemView.getContext().startActivity(objectIntent);
                }
                if ((which>1) && !optionNames[which].equals("Cancel")) {
                    if (which == 2)
                        deleteMessageForEveryone(i, messageViewHolder);
                    if (optionNames.length == 4 && which == 3)
                        deleteMessageForEveryone(i, messageViewHolder);
                }
            }
        });
        builder.show();
    }

    private void deleteMessageForEveryone(final int position, final MessageAdapter.MessageViewHolder holder) {
        rootRef.child("Messages").child(userMessageList.get(position).getTo()).child(userMessageList.get(position).getFrom()).child(userMessageList
                .get(position).getMessageId()).removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()) {
                    rootRef.child("Messages").child(userMessageList.get(position).getFrom()).child(userMessageList.get(position).getTo()).child(userMessageList
                            .get(position).getMessageId()).removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if (task.isSuccessful()) {
                                Toast.makeText(holder.itemView.getContext(), "Deleted For Everyone Successfully", Toast.LENGTH_LONG).show();
                            }
                        }
                    });
                } else {
                    Toast.makeText(holder.itemView.getContext(), "Error For Everyone Occurred", Toast.LENGTH_LONG).show();
                }
            }
        });
    }
}
