package com.example.chatabroad;

import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.support.annotation.NonNull;
import android.support.v7.app.AlertDialog;
import android.text.InputType;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

class PrivateLock {
    private Context context;
    private DatabaseReference lockedRef = FirebaseDatabase.getInstance().getReference().child("Locked Chats");
    private String currentUserId;

    PrivateLock(Context context, String currentUserId) {
        this.context = context;
        this.currentUserId = currentUserId;
        lockedRef.keepSynced(true);
    }

    void validatePassword(final String realPassword, @NonNull final ChatsFragmentAdapter.MyViewHolder holder) {
        final AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.AlertDialog);
        builder.setTitle("Password Required");

        final EditText passwordEditText = new EditText(context);
        passwordEditText.setTextColor(Color.BLACK);
        passwordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        passwordEditText.setHint("Enter Password");
        builder.setView(passwordEditText);

        builder.setPositiveButton("Unlock", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String password = passwordEditText.getText().toString();
                if (TextUtils.isEmpty(password)) {
                    Toast.makeText(context, "Please enter Password", Toast.LENGTH_SHORT).show();
                } else {
                    System.out.println("The Comparison is " + password + " and compared to " + realPassword);
                    if (password.equals(realPassword)) {
                        holder.lock.setVisibility(View.INVISIBLE);
                        dialog.cancel();
                    } else {
                        Toast.makeText(context, "Invalid Password", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        builder.show();
    }

    void requestNewPassword(final String id, String name, @NonNull final ChatsFragmentAdapter.MyViewHolder holder) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.AlertDialog);
        builder.setTitle("Lock Chat With " + name + "?");

        final EditText passwordEditText = new EditText(context);
        passwordEditText.setTextColor(Color.BLACK);
        passwordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        passwordEditText.setHint("Enter Password");
        builder.setView(passwordEditText);

        builder.setPositiveButton("Lock", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String password = passwordEditText.getText().toString();
                if (TextUtils.isEmpty(password)) {
                    Toast.makeText(context, "Please enter Password", Toast.LENGTH_SHORT).show();
                } else {
                    lockedRef.child(currentUserId).child(id).setValue(password).addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if (task.isSuccessful())
                                Toast.makeText(context, "Password Created Successfully", Toast.LENGTH_SHORT).show();
                            holder.lock.setVisibility(View.INVISIBLE);
                        }
                    });
                    dialog.cancel();
                }
            }
        });
        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        builder.show();
    }
}
