package com.example.chatabroad;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class ContactsFragmentAdapter extends RecyclerView.Adapter<ContactsFragmentAdapter.MyViewHolder> {

    private final Context mContext;
    private final List<Contacts> mData;
    private Dialog myDialog;
    private DatabaseReference phoneRef;

    ContactsFragmentAdapter(Context mContext, List<Contacts> mData) {
        this.mContext = mContext;
        this.mData = mData;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {

        View v;
        v = LayoutInflater.from(mContext).inflate(R.layout.users_dipslay_layout, viewGroup, false);
        final MyViewHolder viewHolder = new MyViewHolder(v);

        viewHolder.item_contact.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                myDialog = new Dialog(mContext);
                myDialog.setContentView(R.layout.dialog_contact);
                myDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                final Button sendMessageRequestButton = myDialog.findViewById(R.id.dialog_send_request_btn);
                final Button declineMessageRequestButton = myDialog.findViewById(R.id.dialog_decline_request_btn);
                final TextView removeContactTextView = myDialog.findViewById(R.id.dialog_remove_contact);

                phoneRef = FirebaseDatabase.getInstance().getReference().child("Phone");
                phoneRef.keepSynced(true);
                TextView dialog_name_tv = myDialog.findViewById(R.id.dialog_name_id);
                TextView dialog_phone_tv = myDialog.findViewById(R.id.dialog_phone_id);
                ImageView dialog_contact_img = myDialog.findViewById(R.id.dialog_image_id);
                dialog_name_tv.setText(mData.get(viewHolder.getAdapterPosition()).getName());
                final String getNumberForSenderId = mData.get(viewHolder.getAdapterPosition()).getStatus();
                dialog_phone_tv.setText(getNumberForSenderId);

                Picasso.get().load(mData.get(viewHolder.getAdapterPosition()).getImage()).placeholder(R.drawable.profile_image).into(dialog_contact_img);
                myDialog.show();

                ContactDialog contactDialog = new ContactDialog(sendMessageRequestButton, declineMessageRequestButton, removeContactTextView);
                contactDialog.manageChatRequest(mData.get(viewHolder.getAdapterPosition()).getUid(),mContext);

            }
        });
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        holder.userName.setText(mData.get(position).getName());
        holder.userStatus.setText(mData.get(position).getStatus());
        if (mData.get(position).getCountry()!=null) holder.userCountry.setText(mData.get(position).getCountry());
        Picasso.get().load(mData.get(position).getImage()).placeholder(R.drawable.profile_image).into(holder.profileImage);
        holder.userName.setTextColor(Color.WHITE);
        holder.userStatus.setTextColor(Color.WHITE);
    }

    @Override
    public int getItemCount() {
        return mData.size();
    }

    static class MyViewHolder extends RecyclerView.ViewHolder {

        final TextView userName, userStatus,userCountry;
        final CircleImageView profileImage;
        final LinearLayout item_contact;

        MyViewHolder(@NonNull View itemView) {
            super(itemView);

            userName = itemView.findViewById(R.id.user_profile_name);
            userStatus = itemView.findViewById(R.id.user_status);
            userCountry = itemView.findViewById(R.id.user_country);
            profileImage = itemView.findViewById(R.id.users_profile_image);
            item_contact = itemView.findViewById(R.id.contact_item_id);
        }
    }
}

