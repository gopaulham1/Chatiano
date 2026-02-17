package com.example.chatabroad;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.squareup.picasso.Picasso;

import java.util.List;

public class NewMessageAdapter extends RecyclerView.Adapter<NewMessageAdapter.NewMessageViewHolder> {

    private final List<NewMessages> userMessageList;
    private FirebaseAuth mAuth;

    NewMessageAdapter(List<NewMessages> userMessageList) {
        this.userMessageList = userMessageList;
    }

    class NewMessageViewHolder extends RecyclerView.ViewHolder {
        private final TextView senderMessageText, receiverMessageText, dayChangeTextView;
        private final ImageView messageSenderPicture, messageReceiverPicture;

        NewMessageViewHolder(@NonNull View itemView) {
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
    public NewMessageViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.custom_messages_layout, viewGroup, false);
        mAuth = FirebaseAuth.getInstance();
        return new NewMessageViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull final NewMessageViewHolder messageViewHolder, int position) {
        final int i = messageViewHolder.getAdapterPosition();

        String messageSenderId = mAuth.getCurrentUser().getUid();
        NewMessages messages = userMessageList.get(i);

        String fromUserId = messages.getFrom();
        String fromMessageType = messages.getType();

        messageViewHolder.receiverMessageText.setTextColor(Color.BLACK);
        messageViewHolder.senderMessageText.setTextColor(Color.BLACK);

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
            TextView textView;
            if (fromUserId.equals(messageSenderId)) {
                textView = messageViewHolder.senderMessageText;
            } else {
                textView = messageViewHolder.receiverMessageText;
            }
            textView.setVisibility(View.VISIBLE);
            textView.setBackgroundResource(R.drawable.receiver_message_layout);
            textView.setTextColor(Color.BLACK);
            textView.setText(messages.getMessage() + "\n" +messages.getName()+" - "+ messages.getTime());
        } else if (fromMessageType.equals("image")) {
            ImageView imageView;
            if (fromUserId.equals(messageSenderId)) {
                imageView = messageViewHolder.messageSenderPicture;
            } else {
                imageView = messageViewHolder.messageReceiverPicture;
            }
            imageView.setVisibility(View.VISIBLE);
            Picasso.get().load(messages.getFilename()).into(imageView);
        } else if (fromMessageType.equals("pdf") || fromMessageType.equals("docx")) {
            ImageView imageView;
            if (fromUserId.equals(messageSenderId)) {
                imageView = messageViewHolder.messageSenderPicture;
            } else {
                imageView = messageViewHolder.messageReceiverPicture;
            }
            imageView.setVisibility(View.VISIBLE);
            Picasso.get()
                    .load("https://firebasestorage.googleapis.com/v0/b/chatabroad-4d2b5.appspot.com/o/Image%20Files%2Ffile.png?alt=media&token=27dda045-4462-46e1-8019-294d1613cb60")
                    .into(imageView);
        }

            messageViewHolder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    if (userMessageList.get(i).getType().equals("pdf") || userMessageList.get(i).getType().equals("docx")) {
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(userMessageList.get(i).getMessage()));
                        messageViewHolder.itemView.getContext().startActivity(intent);
                    } else if (userMessageList.get(i).getType().equals("image")) {
                        Intent intent = new Intent(messageViewHolder.itemView.getContext(), ImageViewerActivity.class);
                        intent.putExtra("url", userMessageList.get(i).getMessage());
                        messageViewHolder.itemView.getContext().startActivity(intent);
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

