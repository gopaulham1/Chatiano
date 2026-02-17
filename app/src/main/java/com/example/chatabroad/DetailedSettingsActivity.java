package com.example.chatabroad;

import android.content.DialogInterface;
import android.content.Intent;
import android.support.annotation.NonNull;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.Toolbar;
import android.text.InputType;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class DetailedSettingsActivity extends AppCompatActivity  {

    private Switch accountSeen;
    private TextView passwordTextView;
    private boolean[] changedThings = new boolean[5];
    private DatabaseReference anyoneRef, usersRef, userStateRef;
    private String currentUserId;
    private String[] strings = new String[4];


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detailed_settings);
        initStuff();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (currentUserId!=null) userStateRef.setValue("online");
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        sendToSettingsActivity();
    }

    private void sendToSettingsActivity() {
        Intent intent = new Intent(getApplicationContext(),SettingsActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onPause() {
        super.onPause();
        userStateRef.setValue("offline");
    }

    @Override
    protected void onStop() {
        super.onStop();

        if (changedThings[0] != accountSeen.isChecked()) {
            if (accountSeen.isChecked()) {
                anyoneRef.child("Gender").child(strings[3]).child(currentUserId).setValue("");
                anyoneRef.child(strings[2]).child(strings[3]).child(currentUserId).setValue("");
                usersRef.child(currentUserId).child("Settings").child("anyone").setValue("y");
            } else {
                anyoneRef.child("Gender").child(strings[3]).child(currentUserId).removeValue();
                anyoneRef.child(strings[2]).child(strings[3]).child(currentUserId).removeValue();
                usersRef.child(currentUserId).child("Settings").child("anyone").setValue("n");
            }
        }
    }

    public void buttonIsClicked(View v) {
        switch (v.getId()) {
            case R.id.sub_heading_1_seen:
                if (accountSeen.isChecked()) {
                    accountSeen.setText(R.string.scope_anyone);
                } else {
                    accountSeen.setText(R.string.scope_contact_only);
                }
                break;

            case R.id.sub_heading_2_password:
                if (strings[0].isEmpty()) {
                    setPassword();
                } else {
                    changePassword(strings[0]);
                }
                break;

            case R.id.sub_heading_5_private_message:
                startActivity(new Intent(getApplicationContext(),PrivateNotification.class));
                break;

            case R.id.sub_heading_5_group_message:
                Toast.makeText(getApplicationContext(), "Control in Group Chat!", Toast.LENGTH_SHORT).show();
                break;

            case R.id.sub_heading_2_block:
                Intent intent = new Intent(getApplicationContext(),BlockedActivity.class);
                intent.putExtra("id",currentUserId);
                startActivity(intent);
                break;
            default:
                break;
        }
    }

    void changePassword(final String s) {
        View view = LayoutInflater.from(DetailedSettingsActivity.this).inflate(R.layout.password_dialog, null);
        final EditText oldPassword = view.findViewById(R.id.old_username);
        final EditText newPassword = view.findViewById(R.id.new_password);

        AlertDialog.Builder builder = new AlertDialog.Builder(DetailedSettingsActivity.this,R.style.AlertDialog);
        builder.setMessage("Change Password").setView(view).setPositiveButton("Change", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String oldTempPassword = oldPassword.getText().toString();
                String newTempPassword = newPassword.getText().toString();

                if(TextUtils.isEmpty(oldTempPassword) || TextUtils.isEmpty(newTempPassword)) {
                    Toast.makeText(getApplicationContext(), "Please enter Password", Toast.LENGTH_SHORT).show();
                } else {
                    if (oldTempPassword.equals(s)) {
                        Toast.makeText(getApplicationContext(), "Password Changed Successfully", Toast.LENGTH_SHORT).show();
                        strings[0] = newTempPassword;
                        usersRef.child(currentUserId).child("password").setValue(newTempPassword);
                    } else {
                        Toast.makeText(getApplicationContext(), "Invalid Password", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        }).setNegativeButton("Cancel",null).setCancelable(false);
        builder.show();
    }

    private void setPassword() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.AlertDialog);
        builder.setTitle("Set Login Password?");

        final EditText passwordEditText = new EditText(this);
        passwordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        passwordEditText.setHint("Enter Password");
        builder.setView(passwordEditText);

        builder.setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String password = passwordEditText.getText().toString();
                if (TextUtils.isEmpty(password)) {
                    Toast.makeText(getApplicationContext(), "Please enter Password", Toast.LENGTH_SHORT).show();
                } else {
                    strings[0] = password;
                    usersRef.child(currentUserId).child("password").setValue(password);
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

    private void initStuff() {
        Toolbar settingsToolbar = findViewById(R.id.detailed_settings_toolbar);
        setSupportActionBar(settingsToolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowCustomEnabled(true);
        getSupportActionBar().setTitle("Settings");
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        currentUserId = getIntent().hasExtra("id")?getIntent().getStringExtra("id"):mAuth.getCurrentUser().getUid();

        TextView account = findViewById(R.id.main_heading_1_account);
        TextView chats = findViewById(R.id.main_heading_2_chats);
        TextView notifications = findViewById(R.id.main_heading_3_notifications);
        accountSeen = findViewById(R.id.sub_heading_1_seen);
        DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference();
        anyoneRef = rootRef.child("Anyone");
        usersRef = rootRef.child("Users");
        userStateRef = usersRef.child(currentUserId).child("userState");
        usersRef.keepSynced(true);
        anyoneRef.keepSynced(true);
        passwordTextView = findViewById(R.id.sub_heading_2_password);

        usersRef.child(currentUserId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.hasChild("Settings") && "y".equals(String.valueOf(dataSnapshot.child("Settings").child("anyone").getValue()))) {
                    accountSeen.setChecked(true);
                    accountSeen.setText(R.string.scope_anyone);
                    changedThings[0] = true;
                } else {
                    changedThings[0] = false;
                }
                if (dataSnapshot.hasChild("password")) {
                    strings[0] = String.valueOf(dataSnapshot.child("password").getValue());
                    passwordTextView.setText("Change Password");
                }
                strings[2] = String.valueOf(dataSnapshot.child("fixedCountry").getValue());
                strings[3] = String.valueOf(dataSnapshot.child("gender").getValue());
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {}
        });

        if ("Account".equals(getIntent().getStringExtra("heading"))) {
            account.setTextColor(getColor(R.color.blueTextColor));
        } else if ("Chats".equals(getIntent().getStringExtra("heading"))) {
            chats.setTextColor(getColor(R.color.blueTextColor));
        } else {
            notifications.setTextColor(getColor(R.color.blueTextColor));
        }
    }
}
