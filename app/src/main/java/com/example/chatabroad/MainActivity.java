package com.example.chatabroad;

import android.content.DialogInterface;
import android.graphics.Color;
import android.support.annotation.NonNull;
import android.support.design.widget.TabLayout;
import android.support.v4.view.ViewPager;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.Toolbar;
import android.text.TextUtils;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.iid.FirebaseInstanceId;

import java.util.HashMap;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private DatabaseReference rootRef, currentUsersRef, userStateRef;
    private String currentUserId;
    private FirebaseUser currentUser;
    private SimplifyCode simplifyCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
//        simplifyCode = new SimplifyCode(this);

//        if (!FirebaseAuth.getInstance().getCurrentUser().getUid().equals("gKRLCbv8xIWZj5QgXKeKbpZhzD73")) {
//            simplifyCode.sendUserToAnotherActivity(NewPhoneLoginActivity.class,true);
//            finish();
//        }

        initializeStuff();
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (currentUser == null) {
            simplifyCode.sendUserToAnotherActivity(NewPhoneLoginActivity.class,true);
            System.out.println("MainActivity user is null");
        } else {
            System.out.println("MainActivity user is NOOOT null" + currentUserId);
            verifyUserExistence();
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

    private void initializeStuff() {
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        rootRef = FirebaseDatabase.getInstance().getReference();
        simplifyCode = new SimplifyCode(this);
        currentUser = mAuth.getCurrentUser();
        if (currentUser==null) {
            simplifyCode.sendUserToAnotherActivity(NewPhoneLoginActivity.class,true);
            finish();
        } else {
            currentUserId = mAuth.getCurrentUser().getUid();
            currentUsersRef = rootRef.child("Users").child(currentUserId);
            currentUsersRef.keepSynced(true);
            userStateRef = currentUsersRef.child("userState");
        }
        Toolbar mToolbar = findViewById(R.id.main_page_toolbar);
        setSupportActionBar(mToolbar);
        getSupportActionBar().setTitle(R.string.app_name);
        TabLayout tabLayout = findViewById(R.id.main_tabs);
        ViewPager viewPager = findViewById(R.id.main_tabs_pager);
        TabsAccessorAdapter adapter = new TabsAccessorAdapter(getSupportFragmentManager());

        adapter.AddFragment(new ChatsFragment(),"");
        adapter.AddFragment(new GroupsFragment(),"");
        adapter.AddFragment(new ContactsFragment(),"");
        adapter.AddFragment(new RequestFragment(),"");

        viewPager.setAdapter(adapter);
        tabLayout.setupWithViewPager(viewPager);

        tabLayout.getTabAt(0).setIcon(R.drawable.ic_chat_black_24dp);
        tabLayout.getTabAt(1).setIcon(R.drawable.ic_group_black_24dp);
        tabLayout.getTabAt(2).setIcon(R.drawable.ic_import_contacts_black_24dp);
        tabLayout.getTabAt(3).setIcon(R.drawable.ic_person_add_black_24dp);

        viewPager.setOffscreenPageLimit(4);
    }

    private void verifyUserExistence() {
        currentUsersRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                if ((dataSnapshot.child("status").exists())) {
                    Log.i("Info", "User Logged in Successfully");
                } else {
                    updateSignUpSettings();
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
            }
        });
    }

    private void updateSignUpSettings() {
        LanguageAssign languageAssign = new LanguageAssign(getIntent().getStringExtra("country"));
        String phoneIntent = (getIntent().getStringExtra("phone")).replace(" ", "");
        rootRef.child("Phone").child(phoneIntent).setValue(currentUserId);
        HashMap<String, Object> profileMap = new HashMap<>();
        profileMap.put("uid",currentUserId);
        profileMap.put("name",getIntent().getStringExtra("name"));
        profileMap.put("email",getIntent().getStringExtra("email"));
        profileMap.put("locale", languageAssign.getLocale());
        profileMap.put("phone",phoneIntent);
        profileMap.put("gender",getIntent().getStringExtra("gender"));
        profileMap.put("status","I am the great "+getIntent().getStringExtra("name"));
        profileMap.put("country",getIntent().getStringExtra("country"));
        profileMap.put("fixedCountry", Locale.getDefault().getDisplayCountry());
        profileMap.put("language", languageAssign.getLanguage());
        profileMap.put("device_token", FirebaseInstanceId.getInstance().getToken());
        currentUsersRef.updateChildren(profileMap);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        super.onCreateOptionsMenu(menu);
        getMenuInflater().inflate(R.menu.options_menu,menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        super.onOptionsItemSelected(item);
        if (item.getItemId() == R.id.main_settings_option) {
            simplifyCode.sendUserToAnotherActivity(SettingsActivity.class,false);
        } else if (item.getItemId() == R.id.main_create_group_option) {
            requestNewGroup();
        } else {
            Toast.makeText(this, "Error", Toast.LENGTH_SHORT).show();
        }
        return true;
    }

    private void requestNewGroup() {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this, R.style.AlertDialog);
        builder.setTitle("Enter Group Name");

        final EditText groupNameField = new EditText(MainActivity.this);
        groupNameField.setTextColor(Color.BLACK);
        groupNameField.setHint("   e.g University Biomed   ");
        builder.setView(groupNameField);

        builder.setPositiveButton("Create", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String groupName = groupNameField.getText().toString();

                if (TextUtils.isEmpty(groupName)) {
                    Toast.makeText(MainActivity.this, "Please enter a group name", Toast.LENGTH_SHORT).show();
                } else {
                    createNewGroup(groupName);
                    simplifyCode.sendUserToAnotherActivity(NewAddUsersToGroupActivity.class,"groupName",groupName,"command",0);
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

    private void createNewGroup(final String groupName) {

        currentUsersRef.child("Group").child(groupName).setValue("admin").addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()) {
                    rootRef.child("GroupMembers").child(groupName).child(currentUserId).setValue("").addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if (task.isSuccessful()) {
                                Toast.makeText(MainActivity.this, "GroupName Is Created Successfully!", Toast.LENGTH_SHORT).show();
                                rootRef.child("Groups").child(groupName).setValue("").addOnCompleteListener(new OnCompleteListener<Void>() {
                                    @Override
                                    public void onComplete(@NonNull Task<Void> task) {
                                        if (task.isSuccessful()) {
                                            Toast.makeText(MainActivity.this, groupName+" Is Created Successfully!", Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                });
                            }
                        }
                    });
                }
            }
        });
    }
}
