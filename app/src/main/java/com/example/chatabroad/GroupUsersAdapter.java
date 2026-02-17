package com.example.chatabroad;

import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.squareup.picasso.Picasso;

import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;

public class GroupUsersAdapter extends RecyclerView.Adapter<GroupUsersAdapter.ViewHolder> {

    private final ArrayList<Contacts> contacts;
    private final OnNoteListener mOnNoteListener;

    GroupUsersAdapter(ArrayList<Contacts> contacts,OnNoteListener onNoteListener) {
        this.contacts = contacts;
        this.mOnNoteListener = onNoteListener;
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder viewHolder, int i) {
        final Contacts contactsInfo = contacts.get(i);
        Picasso.get().load(contactsInfo.getImage()).placeholder(R.drawable.profile_image).into(viewHolder.profileImage);
        viewHolder.userName.setText(contactsInfo.getName());
        viewHolder.userPhone.setText(contactsInfo.getPhone());
    }

    @Override
    public int getItemCount() {
        return contacts.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        final TextView userName, userPhone;
        final CircleImageView profileImage;
        final ImageView checkerTick;
        final OnNoteListener onNoteListener;

        private ViewHolder(@NonNull View itemView, OnNoteListener onNoteListener ) {
            super(itemView);

            userName = itemView.findViewById(R.id.user_profile_name);
            userPhone = itemView.findViewById(R.id.user_status);
            profileImage = itemView.findViewById(R.id.users_profile_image);
            checkerTick = itemView.findViewById(R.id.checker);

            this.onNoteListener = onNoteListener;
            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View v) {
            final Contacts contactsInfo = contacts.get(getAdapterPosition());
            onNoteListener.onNoteClick(getAdapterPosition());

            if (contactsInfo.getCommand() != 3) {
                if (checkerTick.getVisibility() == View.VISIBLE) {
                    checkerTick.setVisibility(View.GONE);
                    Picasso.get().load(contactsInfo.getImage()).placeholder(R.drawable.profile_image).into(profileImage);
                } else {
                    if (contactsInfo.getCommand() == 2) {
                        profileImage.setImageResource(R.drawable.ic_close_black_24dp);
                    } else {
                        profileImage.setImageResource(R.drawable.ic_done_black_24dp);
                    }
                    checkerTick.setVisibility(View.VISIBLE);
                }
            }
        }
    }

    public interface OnNoteListener {
        void onNoteClick(int position);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.users_dipslay_layout,viewGroup,false);
        return new ViewHolder(view,mOnNoteListener);
    }
}
