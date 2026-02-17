package com.example.chatabroad;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.Toolbar;
import android.text.TextUtils;
import android.util.Log;
import android.view.ContextMenu;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.theartofdev.edmodo.cropper.CropImage;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class NewGroupChatActivity extends AppCompatActivity implements ChatInterface {

    private String currentUserName, messageSenderId, currentGroupName,checker = "";
    private ImageButton sendMessageButton, sendFilesButton;
    private EditText messageInputText;
    private DatabaseReference usersRef,userStateRef, groupNameRef, groupMembersRef, notificationRef, membersInGroupRef;
    private final List<NewMessages> newMessagesList = new ArrayList<>();
    private final ArrayList<String> list_of_groups = new ArrayList<>();
    private NewMessageAdapter newMessageAdapter;
    private ChildEventListener childEventListener;
    private int y;
    private Query temp;
    private RecyclerView userMessagesList;
    private ProgressDialog loadingBar;
    private LanguageAssign languageAssign;
    private static boolean ifOnActivityResultCalled;
    private static final int add_users = 100, delete_users = 101, view_users = 102, message_limit = 103, mute_notification = 104, unmute_notification = 105;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_group_chat);
        initializeControllers();
        getUserInfo();
        setTheOnClickListeners();
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (ifOnActivityResultCalled) {
            Log.i("NewGroupActivity", "We've just started activity");
        } else {
            System.out.println("WHY IS THIS HAPPENING TO ME MAN");
            initChildEvent();
            updateDataInList(y);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        userStateRef.setValue("online");
    }

    @Override
    protected void onPause() {
        super.onPause();
        userStateRef.setValue("offline");
    }

    @Override
    public boolean onCreateOptionsMenu(final Menu menu) {
        super.onCreateOptionsMenu(menu);

        groupMembersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                if (dataSnapshot.exists()) {
                    if (("admin").equals(String.valueOf(dataSnapshot.getValue()))) {
                        if (menu.findItem(add_users) == null && menu.findItem(delete_users)==null && menu.findItem(view_users)==null) {
                            menu.add(0, add_users, 5, "Add Users").setShowAsActionFlags(MenuItem.SHOW_AS_ACTION_NEVER);
                            menu.add(0, delete_users, 5, "Remove Users").setShowAsActionFlags(MenuItem.SHOW_AS_ACTION_NEVER);
                            menu.add(0, view_users, 5, "View Users").setShowAsActionFlags(MenuItem.SHOW_AS_ACTION_NEVER);
                        }
                    } else {
                        if (menu.findItem(view_users) == null) {
                            menu.add(0, view_users, 5, "View Users").setShowAsActionFlags(MenuItem.SHOW_AS_ACTION_NEVER);
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        super.onOptionsItemSelected(item);
        Intent addUsersToGroupIntent = new Intent(NewGroupChatActivity.this, NewAddUsersToGroupActivity.class);
        addUsersToGroupIntent.putExtra("groupName",currentGroupName);
        if (item.getItemId() == add_users) {
            addUsersToGroupIntent.putExtra("command",1);
        } else if (item.getItemId() == delete_users) {
            addUsersToGroupIntent.putExtra("command",2);
        } else if (item.getItemId() == view_users) {
            addUsersToGroupIntent.putExtra("command",3);
        }
        startActivity(addUsersToGroupIntent);
        return true;
    }

    public void setTheOnClickListeners() {

        sendMessageButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendMessage();
            }
        });


        sendFilesButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                CharSequence options[] = new CharSequence[]{
                        "Images", "PDF Files", "Ms Word Files"
                };
                AlertDialog.Builder builder = new AlertDialog.Builder(NewGroupChatActivity.this);
                builder.setTitle("Select the File");
                builder.setItems(options, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int i) {
                        Intent intent = new Intent();
                        intent.setAction(Intent.ACTION_GET_CONTENT);
                        if (i == 0) {
                            checker = "image";
                            if (CropImage.hasPermissionInManifest(NewGroupChatActivity.this, Manifest.permission.READ_EXTERNAL_STORAGE))
                                CropImage.activity().start(NewGroupChatActivity.this);
                        } else if (i == 1) {
                            checker = "pdf";
                            intent.setType("application/pdf");
                            startActivityForResult(Intent.createChooser(intent, "Select PDF file"), 438);
                        } else if (i == 2) {
                            checker = "docx";
                            intent.setType("application/msword");
                            startActivityForResult(Intent.createChooser(intent, "Select Ms Word File"), 438);
                        }
                    }
                });
                builder.show();
            }
        });
    }

    public void sendMessage() {
        String messageText = messageInputText.getText().toString();

        if (TextUtils.isEmpty(messageText)) {
            Toast.makeText(this, "Please write message first", Toast.LENGTH_LONG).show();
        } else {
            HelpChats helpChats = new HelpChats(messageSenderId,"text","",this,null,null,false);
            helpChats.shortenedMapStuff("",messageText,"","text",null,null,currentUserName,currentGroupName);
            messageInputText.setText("");
            sendNotification("groupMessage");
            loadingBar.dismiss();
        }
    }

    public void initializeControllers() {
        Toolbar chatToolbar = findViewById(R.id.new_chat_toolbar);
        setSupportActionBar(chatToolbar);
        getSupportActionBar().setTitle("");
        ActionBar actionBar = getSupportActionBar();
        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setDisplayShowCustomEnabled(true);
        LayoutInflater layoutInflater = (LayoutInflater) this.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View actionBarView = layoutInflater.inflate(R.layout.custom_chat_bar, null);
        actionBar.setCustomView(actionBarView);

        CircleImageView userImage = findViewById(R.id.custom_profile_image);
        TextView userName = findViewById(R.id.custom_profile_name);
        TextView userLastSeen = findViewById(R.id.custom_user_last_seen);

        userImage.setVisibility(View.GONE);
        userLastSeen.setVisibility(View.GONE);
        y = 7;
        sendMessageButton = findViewById(R.id.new_send_message_btn);
        sendFilesButton = findViewById(R.id.new_send_files_btn);
        messageInputText = findViewById(R.id.new_input_message);

        newMessageAdapter = new NewMessageAdapter(newMessagesList);
        userMessagesList = findViewById(R.id.new_private_messages_list_of_users);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);
        userMessagesList.setLayoutManager(linearLayoutManager);
        userMessagesList.setAdapter(newMessageAdapter);

        loadingBar = new ProgressDialog(this);
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        messageSenderId = mAuth.getCurrentUser()!=null?mAuth.getCurrentUser().getUid():null;
        DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference();
        currentGroupName = getIntent().getStringExtra("groupName");
        userName.setText(currentGroupName);

        usersRef = rootRef.child("Users");
        userStateRef = usersRef.child(messageSenderId).child("userState");
        notificationRef = rootRef.child("Notifications");
        membersInGroupRef = rootRef.child("GroupMembers");
        groupNameRef = rootRef.child("Groups").child(currentGroupName);
        groupMembersRef = usersRef.child(messageSenderId).child("Group").child(currentGroupName);
        usersRef.keepSynced(true);
        membersInGroupRef.keepSynced(true);
        groupNameRef.keepSynced(true);
        registerForContextMenu(userName);
        groupMembersRef.keepSynced(true);
        ifOnActivityResultCalled = false;
        temp = groupNameRef.limitToLast(y);
        temp.keepSynced(true);
        InputStream is = getResources().openRawResource(R.raw.credentials);
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        languageAssign = new LanguageAssign(is,cm);

        MicAudio micAudio = new MicAudio(this, messageInputText, (ImageButton) findViewById(R.id.new_micky));
        messageInputText.setText(micAudio.initStuff(languageAssign, getIntent().getStringExtra("language"),getIntent().getStringExtra("locale"),getColor(R.color.colorPrimary)));
    }

    private void initChildEvent() {
        childEventListener = new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {
                NewMessages newMessages = dataSnapshot.getValue(NewMessages.class);
                if (newMessagesList.isEmpty() || !(newMessagesList.get(newMessagesList.size() - 1).getDate().equals(newMessages.getDate()))) {
                    NewMessages dateMessage = new NewMessages("x", "x", "x", newMessages.getDate(), "x", "date", "x", "x", "x");
                    newMessagesList.add(dateMessage);
                    if (languageAssign.checkInternetConnection() && !newMessages.getFrom().equals(messageSenderId)) {
                        languageAssign.getTranslateService();
                        newMessages.setMessage(languageAssign.translate(newMessages.getMessage(), getIntent().getStringExtra("language")));
                    }
                } else {
                    System.out.println("language "+getIntent().getStringExtra("language"));
                    if (newMessages.getType().equals("text")) {
                        if (languageAssign.checkInternetConnection() && !newMessages.getFrom().equals(messageSenderId)) {
                            languageAssign.getTranslateService();
                            newMessages.setMessage(languageAssign.translate(newMessages.getMessage(), getIntent().getStringExtra("language")));
                        }
                    }
                }
                newMessagesList.add(newMessages);
                newMessageAdapter.notifyDataSetChanged();
                userMessagesList.smoothScrollToPosition(userMessagesList.getAdapter().getItemCount());
            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {}
            @Override
            public void onChildRemoved(@NonNull DataSnapshot dataSnapshot) {}
            @Override
            public void onChildMoved(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {}
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {}
        };
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        CropImage.ActivityResult result = null;

        if (requestCode == CropImage.CROP_IMAGE_ACTIVITY_REQUEST_CODE) {
            result = CropImage.getActivityResult(data);
            checker = "image";
        }

            if (resultCode == RESULT_OK) {
                System.out.println("resultCode == RESULT_OK");
                HelpChats helpChats = new HelpChats(messageSenderId, checker, "", NewGroupChatActivity.this, loadingBar, data, false);
                final String messageKey = groupNameRef.push().getKey();
                String input = helpChats.thingy(messageKey, "group", currentUserName,result, currentGroupName);
                sendNotification(input);
                ifOnActivityResultCalled = true;
            }
    }

    public void updateDataInList(int isLastMessageChanged) {
        if (isLastMessageChanged!=y)  {
            newMessagesList.clear();
            newMessageAdapter.notifyDataSetChanged();
            y = isLastMessageChanged;
        }
        temp = groupNameRef.limitToLast(y);
        temp.addChildEventListener(childEventListener);
    }

    public void sendNotification(final String input) {
        membersInGroupRef.child(currentGroupName).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                LinkedHashSet<String> set = new LinkedHashSet<>();

                for (DataSnapshot s:dataSnapshot.getChildren()) set.add(s.getKey());

                final HashMap<String, String> chatNotificationMap = new HashMap<>();
                chatNotificationMap.put("from", messageSenderId);
                chatNotificationMap.put("type", input);
                list_of_groups.clear();
                list_of_groups.addAll(set);

                for (final String s : list_of_groups) {
                    notificationRef.child("Group").child(s).addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                            if (!dataSnapshot.hasChild(currentGroupName)) {
                                notificationRef.child(s).push().setValue(chatNotificationMap);
                            }
                        }
                        @Override
                        public void onCancelled(@NonNull DatabaseError databaseError) {}
                    });
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {}
        });
    }

    private void getUserInfo() {
        usersRef.child(messageSenderId).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    currentUserName = String.valueOf(dataSnapshot.child("name").getValue());
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {}
        });
    }

    @Override
    public void onCreateContextMenu(final ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
//        getMenuInflater().inflate(R.menu.group_fragment_menu,menu);
        menu.add(0, message_limit, 5, "Message Limit").setShowAsActionFlags(MenuItem.SHOW_AS_ACTION_NEVER);
        notificationRef.child("Group").child(messageSenderId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.hasChild(currentGroupName)) {
                    menu.add(0, unmute_notification, 5, "Unmute Notification").setShowAsActionFlags(MenuItem.SHOW_AS_ACTION_NEVER);
                } else {
                    menu.add(0, mute_notification, 5, "Mute Notification").setShowAsActionFlags(MenuItem.SHOW_AS_ACTION_NEVER);
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {}
        });
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case message_limit:
                Toast.makeText(this, "Mutey", Toast.LENGTH_SHORT).show();
                AlertDialog.Builder builder = new AlertDialog.Builder(NewGroupChatActivity.this, R.style.AlertDialog);
                builder.setTitle("Past Messages").setCancelable(true);

                final TextView number = new TextView(NewGroupChatActivity.this);
                number.setTextColor(Color.BLACK);
                number.setText("5");
                number.setGravity(Gravity.CENTER_HORIZONTAL);
                number.setTextSize(24);
                builder.setView(number);

                number.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        int x = Integer.parseInt(number.getText().toString());
                        String s;
                        if (x<50) {
                            s = String.valueOf(x + 5);
                        } else {
                            s = String.valueOf(x + 10);
                        }
                        number.setText(s);
                    }
                });

                builder.setPositiveButton("Show", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        int x = Integer.parseInt(number.getText().toString());
                        if (x!=y) {
                            String s = String.valueOf(x);
                            number.setText(s);
                            temp.removeEventListener(childEventListener);
                            updateDataInList(x);
                        }
                    }
                }).setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                });
                builder.show();
                return true;
            case mute_notification:
                Toast.makeText(this, "Showey", Toast.LENGTH_SHORT).show();
                notificationRef.child("Group").child(messageSenderId).child(currentGroupName).setValue("");
                return true;
            case unmute_notification:
                Toast.makeText(this, "Showey", Toast.LENGTH_SHORT).show();
                notificationRef.child("Group").child(messageSenderId).child(currentGroupName).removeValue();
                return true;
            default: return super.onContextItemSelected(item);
        }
    }
}