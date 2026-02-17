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
import android.view.ContextMenu;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;
import com.theartofdev.edmodo.cropper.CropImage;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class ChatActivity extends AppCompatActivity implements ChatInterface {

    private String messageReceiverId,messagePushId, messageSenderId,checker = "";
    private static boolean ifOnActivityResultCalled;
    private ImageButton sendMessageButton, sendFilesButton;
    private EditText messageInputText;
    private DatabaseReference rootRef,userStateRef, userMessageKeyRef, receiverUserStateRef;
    private boolean isBlocked;
    private int y;
    private RecyclerView recyclerView;
    private MessageAdapter messageAdapter;
    private List<Messages> messagesList;
    private CircleImageView userImage;
//    private ExampleAsyncTask task;
    private String[] strings;
    private ProgressDialog loadingBar;
    private LanguageAssign languageAssign;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        initializeControllers();
        setTheOnClickListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        userStateRef.setValue("online");
    }

//    @Override
//    protected void onStop() {
//        super.onStop();
//        task.cancel(true);
//    }

    @Override
    protected void onPause() {
        super.onPause();
        userStateRef.setValue("offline");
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
                AlertDialog.Builder builder = new AlertDialog.Builder(ChatActivity.this);
                builder.setTitle("Select the File");
                builder.setItems(options, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int i) {
                        Intent intent = new Intent();
                        intent.setAction(Intent.ACTION_GET_CONTENT);
                        if (i == 0) {
                            checker = "image";
                            if (CropImage.hasPermissionInManifest(ChatActivity.this, Manifest.permission.READ_EXTERNAL_STORAGE))
                            CropImage.activity().start(ChatActivity.this);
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
            Toast.makeText(ChatActivity.this, "First write your message...", Toast.LENGTH_LONG).show();
        } else {
            HelpChats helpChats = new HelpChats(messageSenderId,"",messageReceiverId,this,null,null,isBlocked);
            helpChats.shortenedMapStuff("",messageText,"","text",null,null,"","");
            messageInputText.setText("");
            sendNotification("message");
            loadingBar.dismiss();
        }
    }

    public void initializeControllers() {
        InputStream is = getResources().openRawResource(R.raw.credentials);
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        languageAssign = new LanguageAssign(is, cm);
        strings = getIntent().getStringArrayExtra("strings");
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        messageSenderId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : "";
        messageReceiverId = strings[2];

//        task = new ExampleAsyncTask(this);
//        task.execute((RecyclerView) findViewById(R.id.private_messages_list_of_users));
        messagesList = new ArrayList<>();
        messageAdapter = new MessageAdapter(messagesList);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);
        Toolbar chatToolbar = findViewById(R.id.chat_toolbar);
        setSupportActionBar(chatToolbar);
        recyclerView = findViewById(R.id.private_messages_list_of_users);
        recyclerView.setLayoutManager(linearLayoutManager);
        recyclerView.setAdapter(messageAdapter);
        for (String s : strings) System.out.println(s);
        ActionBar actionBar = getSupportActionBar();
        actionBar.setDisplayHomeAsUpEnabled(true);
        y = 5;
        updateDataInList(y);
        actionBar.setDisplayShowCustomEnabled(true);
        LayoutInflater layoutInflater = (LayoutInflater) this.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View actionBarView = layoutInflater.inflate(R.layout.custom_chat_bar, null);
        actionBar.setCustomView(actionBarView);
        userImage = findViewById(R.id.custom_profile_image);
        registerForContextMenu(userImage);
        TextView userName = findViewById(R.id.custom_profile_name);
        TextView userLastSeen = findViewById(R.id.custom_user_last_seen);
        userLastSeen.setText(strings[5]);
        sendMessageButton = findViewById(R.id.send_message_btn);
        sendFilesButton = findViewById(R.id.send_files_btn);
        messageInputText = findViewById(R.id.input_message);
        loadingBar = new ProgressDialog(this);

        rootRef = FirebaseDatabase.getInstance().getReference();
        userStateRef = rootRef.child("Users").child(messageSenderId).child("userState");
        receiverUserStateRef = rootRef.child("Users").child(messageReceiverId).child("userState");
        receiverUserStateRef.keepSynced(true);
        rootRef.keepSynced(true);
        userStateRef.keepSynced(true);
        String messageReceiverName = strings[4];
        String messageReceiverImage = strings[3];
        userName.setText(messageReceiverName);
        Picasso.get().load(messageReceiverImage).placeholder(R.drawable.profile_image).into(userImage);
        ifOnActivityResultCalled = false;
        isBlocked = getIntent().getBooleanExtra("isBlocked",false);
        MicAudio micAudio = new MicAudio(this, messageInputText, (ImageButton) findViewById(R.id.micky));
        messageInputText.setText(micAudio.initStuff(languageAssign, strings[0],strings[1],getColor(R.color.colorPrimary)));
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
                HelpChats helpChats = new HelpChats(messageSenderId, checker, messageReceiverId, ChatActivity.this, loadingBar, data,isBlocked);
                userMessageKeyRef = rootRef.child("Messages").child(messageSenderId).child(messageReceiverId).push();
                userMessageKeyRef.keepSynced(true);
                messagePushId = userMessageKeyRef.getKey() != null ? userMessageKeyRef.getKey() : "";
                String input = helpChats.thingy(messagePushId, "private", "",result ,"");
                sendNotification(input);
            }
            ifOnActivityResultCalled = true;
    }


//    private static class ExampleAsyncTask extends AsyncTask<RecyclerView,Integer, Void> {
//        private WeakReference<ChatActivity> activityWeakReference;
//
//        ExampleAsyncTask(ChatActivity activity) {
//            activityWeakReference = new WeakReference<>(activity);
//        }
//
//        @Override
//        protected Void  doInBackground(final RecyclerView... recyclerViews) {
//            final ChatActivity activity = activityWeakReference.get();
//            final List<Messages> messagesList = new ArrayList<>();
//            final MessageAdapter messageAdapter = new MessageAdapter(messagesList);
//            LinearLayoutManager linearLayoutManager = new LinearLayoutManager(activity);
//            recyclerViews[0].setLayoutManager(linearLayoutManager);
//            recyclerViews[0].setAdapter(messageAdapter);
//            Query temp = FirebaseDatabase.getInstance().getReference().child("Messages").child(activity.messageSenderId).child(activity.messageReceiverId).limitToLast(15);
//            temp.keepSynced(true);
//            temp.addChildEventListener(new ChildEventListener() {
//                @Override
//                public void onChildAdded(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {
//                    Messages messages = dataSnapshot.getValue(Messages.class);
//                    if (messagesList.isEmpty() || !(messagesList.get(messagesList.size() - 1).getDate().equals(messages.getDate()))) {
//                        Messages dateMessage = new Messages(messages.getFrom(), "x", "date", messages.getTo(), "x", "x", messages.getDate(), "x");
//                        messagesList.add(dateMessage);
//                    } else {
//                        if (messages.getType().equals("text")) {
//                            if (activity.languageAssign.isConnected() && !messages.getFrom().equals(activity.messageSenderId)) {
//                                activity.languageAssign.getTranslateService();
//                                messages.setMessage(activity.languageAssign.translate(messages.getMessage(), activity.strings[0]));
//                            } else {
//                                messages.setMessage(messages.getMessage());
//                            }
//                        }
//                    }
//                    messagesList.add(messages);
//                    messageAdapter.notifyDataSetChanged();
//                    if (recyclerViews[0].getAdapter() != null) recyclerViews[0].scrollToPosition(recyclerViews[0].getAdapter().getItemCount());
//                }
//
//                @Override
//                public void onChildChanged(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {}
//                @Override
//                public void onChildRemoved(@NonNull DataSnapshot dataSnapshot) {}
//                @Override
//                public void onChildMoved(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {}
//                @Override
//                public void onCancelled(@NonNull DatabaseError databaseError) {}
//            });
//            return null;
//        }
//    }


    public void updateDataInList(int isLastMessageChanged) {
        if (isLastMessageChanged!=y){
            messagesList.clear();
            messageAdapter.notifyDataSetChanged();
            y = isLastMessageChanged;
        }
        final List<String> keyList = new ArrayList<String>();
        Query temp = FirebaseDatabase.getInstance().getReference().child("Messages").child(messageSenderId).child(messageReceiverId).limitToLast(y);
        temp.keepSynced(true);
        temp.addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {
                Messages messages = dataSnapshot.getValue(Messages.class);
                if (messagesList.isEmpty() || !(messagesList.get(messagesList.size() - 1).getDate().equals(messages.getDate()))) {
                    Messages dateMessage = new Messages(messages.getFrom(), "x", "date", messages.getTo(), "x", "x", messages.getDate(), "x");
                    keyList.add(dateMessage.getMessageId());
                    messagesList.add(dateMessage);

                    if (languageAssign.isConnected() && !messages.getFrom().equals(messageSenderId)) {
                        languageAssign.getTranslateService();
                        messages.setMessage(languageAssign.translate(messages.getMessage(), strings[0]));
                    } else {
                        messages.setMessage(messages.getMessage());
                    }
                } else {
                    if (messages.getType().equals("text")) {
                        if (languageAssign.isConnected() && !messages.getFrom().equals(messageSenderId)) {
                            languageAssign.getTranslateService();
                            messages.setMessage(languageAssign.translate(messages.getMessage(), strings[0]));
                        } else {
                            messages.setMessage(messages.getMessage());
                        }
                    }
                }
                keyList.add(messages.getMessageId());
                messagesList.add(messages);
                messageAdapter.notifyDataSetChanged();
                recyclerView.smoothScrollToPosition(recyclerView.getAdapter().getItemCount());
            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {}
            @Override
            public void onChildRemoved(@NonNull DataSnapshot dataSnapshot) {
                int index = keyList.indexOf(dataSnapshot.getKey());
                if (messagesList.get(index-1).getMessageId().equals("x") ) {
                    if (index+1 == keyList.size()) {
                        keyList.remove(index-1);
                        messagesList.remove(index-1);
                        keyList.remove(index-1);
                        messagesList.remove(index-1);
                    } else if (messagesList.get(index+1).getMessageId().equals("x")) {
                        keyList.remove(index-1);
                        messagesList.remove(index-1);
                        keyList.remove(index-1);
                        messagesList.remove(index-1);
                    } else {
                        messagesList.remove(index);
                        keyList.remove(index);
                    }
                } else {
                    messagesList.remove(index);
                    keyList.remove(index);
                }
                messageAdapter.notifyDataSetChanged();
                System.out.println(keyList);
                System.out.println(messagesList);
            }
            @Override
            public void onChildMoved(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {}
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {}
        });
    }

    public void sendNotification(String input) {
        if (!isBlocked) {
            final HashMap<String, String> chatNotificationMap = new HashMap<>();
            chatNotificationMap.put("from", messageSenderId);
            chatNotificationMap.put("type", input);
            final DatabaseReference receiveNotifications = rootRef.child("Notifications");
            receiveNotifications.keepSynced(true);
            receiveNotifications.child("Private").child(messageReceiverId).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot notificationDataSnapshot) {
                    if (!notificationDataSnapshot.hasChild(messageSenderId)) {
                        receiverUserStateRef.addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot offlineDataSnapshot) {
                                if (String.valueOf(offlineDataSnapshot.getValue()).equals("offline"))
                                    receiveNotifications.child(messageReceiverId).push().setValue(chatNotificationMap);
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
    }
    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        getMenuInflater().inflate(R.menu.chat_fragment_menu,menu);
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case R.id.message_show_limit:
                AlertDialog.Builder builder = new AlertDialog.Builder(ChatActivity.this, R.style.AlertDialog);
                builder.setTitle("Past Messages");

                final TextView number = new TextView(ChatActivity.this);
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
                            updateDataInList(x);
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
                return true;
            case R.id.clear_chat:
                AlertDialog.Builder alertBuilder = new AlertDialog.Builder(this);
                alertBuilder.setMessage("Are you sure?").setCancelable(false).setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        rootRef.child("Messages").child(messageSenderId).child(messageReceiverId).removeValue();
                        Intent i = new Intent(getApplicationContext(),MainActivity.class);
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(i);
                    }
                }).setNegativeButton("No", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                });
                AlertDialog alertDialog = alertBuilder.create();
                alertDialog.show();
                return true;
            default: return super.onContextItemSelected(item);
        }
    }
}
