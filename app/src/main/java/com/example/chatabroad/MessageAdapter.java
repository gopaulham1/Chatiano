package com.example.chatabroad;

import android.graphics.Color;
import android.media.ExifInterface;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import com.google.firebase.auth.FirebaseAuth;
import com.squareup.picasso.Picasso;

import java.io.IOException;
import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {

    private final List<Messages> userMessageList;
    private FirebaseAuth mAuth;

    MessageAdapter(List<Messages> userMessageList) {
        this.userMessageList = userMessageList;
    }

    class MessageViewHolder extends RecyclerView.ViewHolder {
        private final TextView senderMessageText, receiverMessageText, dayChangeTextView;
        private final ImageView messageSenderPicture, messageReceiverPicture;

        MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            senderMessageText = itemView.findViewById(R.id.sender_message_text);
            receiverMessageText = itemView.findViewById(R.id.receiver_message_text);
            dayChangeTextView = itemView.findViewById(R.id.day_change_text_view);
            messageReceiverPicture = itemView.findViewById(R.id.message_receiver_image_view);
            messageSenderPicture = itemView.findViewById(R.id.message_sender_image_view);
        }
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.custom_messages_layout, viewGroup, false);
        mAuth = FirebaseAuth.getInstance();
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull final MessageViewHolder messageViewHolder, int position) {
        final int i = messageViewHolder.getAdapterPosition();
        final String messageSenderId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : null;
        Messages messages = userMessageList.get(i);

        final String fromUserId = messages.getFrom();
        String fromMessageType = messages.getType();

        messageViewHolder.receiverMessageText.setVisibility(View.GONE);
        messageViewHolder.senderMessageText.setVisibility(View.GONE);
        messageViewHolder.messageSenderPicture.setVisibility(View.GONE);
        messageViewHolder.messageReceiverPicture.setVisibility(View.GONE);
        messageViewHolder.dayChangeTextView.setVisibility(View.GONE);

        if (fromMessageType.equals("date")) {
            messageViewHolder.dayChangeTextView.setVisibility(View.VISIBLE);
            messageViewHolder.dayChangeTextView.setBackgroundResource(R.drawable.change_day_layout);
            messageViewHolder.dayChangeTextView.setTextColor(Color.BLACK);
            messageViewHolder.dayChangeTextView.setText(messages.getDate());

        } else if (fromMessageType.equals("text")) {
            if (fromUserId.equals(messageSenderId)) {
                messageViewHolder.senderMessageText.setVisibility(View.VISIBLE);
                messageViewHolder.senderMessageText.setBackgroundResource(R.drawable.sender_messages_layout);
                messageViewHolder.senderMessageText.setTextColor(Color.BLACK);
                messageViewHolder.senderMessageText.setText(messages.getMessage() + "\n" + messages.getTime());
            } else {
                messageViewHolder.receiverMessageText.setVisibility(View.VISIBLE);
                messageViewHolder.receiverMessageText.setBackgroundResource(R.drawable.receiver_message_layout);
                messageViewHolder.receiverMessageText.setTextColor(Color.BLACK);
                messageViewHolder.receiverMessageText.setText(messages.getMessage() + "\n" + messages.getTime());
            }
        } else  if (fromMessageType.equals("image")) {
            if (fromUserId.equals(messageSenderId)) {
                messageViewHolder.messageSenderPicture.setVisibility(View.VISIBLE);
                Picasso.get().load(messages.getMessage()).into(messageViewHolder.messageSenderPicture);
            } else {
                messageViewHolder.messageReceiverPicture.setVisibility(View.VISIBLE);
                Picasso.get().load(messages.getMessage()).into(messageViewHolder.messageReceiverPicture);
            }
        } else if (fromMessageType.equals("pdf") || fromMessageType.equals("docx")) {
            if (fromUserId.equals(messageSenderId)) {
                messageViewHolder.messageSenderPicture.setVisibility(View.VISIBLE);
                Picasso.get()
                        .load("https://firebasestorage.googleapis.com/v0/b/chatabroad-4d2b5.appspot.com/o/Image%20Files%2Ffile.png?alt=media&token=27dda045-4462-46e1-8019-294d1613cb60")
                        .into(messageViewHolder.messageSenderPicture);
            } else {
                messageViewHolder.messageReceiverPicture.setVisibility(View.VISIBLE);
                Picasso.get()
                        .load("https://firebasestorage.googleapis.com/v0/b/chatabroad-4d2b5.appspot.com/o/Image%20Files%2Ffile.png?alt=media&token=27dda045-4462-46e1-8019-294d1613cb60")
                        .into(messageViewHolder.messageReceiverPicture);
            }
        }

        final SimplifyCode simplifyCode = new SimplifyCode(messageViewHolder, userMessageList);

            messageViewHolder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    if (fromUserId.equals(messageSenderId)) {
                        if (userMessageList.get(i).getType().equals("pdf") || userMessageList.get(i).getType().equals("docx")) {
                            String[] strings = {"Delete for me", "Download and View This Document", "Cancel", "Delete for Everyone"};
                            simplifyCode.alertDialogMethod(strings, i, "sender");
                        } else if (userMessageList.get(i).getType().equals("text")) {
                            String[] strings = {"Delete for me", "Cancel", "Delete for Everyone"};
                            simplifyCode.alertDialogMethod(strings, i, "sender");
                        } else if (userMessageList.get(i).getType().equals("image")) {
                            String[] strings = {"Delete for me", "View this Image", "Cancel", "Delete for Everyone"};
                            simplifyCode.alertDialogMethod(strings, i, "sender");
                        }
                    } else {
                        if (userMessageList.get(i).getType().equals("pdf") || userMessageList.get(i).getType().equals("docx")) {
                            String[] strings = {"Delete for me", "Download and View This Document", "Cancel"};
                            simplifyCode.alertDialogMethod(strings, i, "receiver");
                        } else if (userMessageList.get(i).getType().equals("text")) {
                            String[] strings = {"Delete for me", "Cancel"};
                            simplifyCode.alertDialogMethod(strings, i, "receiver");

                        } else if (userMessageList.get(i).getType().equals("image")) {
                            String[] strings = {"Delete for me", "View this Image", "Cancel"};
                            simplifyCode.alertDialogMethod(strings, i, "receiver");
                        }
                    }
                    return true;
                }
            });
    }

    @Override
    public int getItemCount() {
        return userMessageList.size();
    }
}

