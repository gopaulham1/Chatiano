package com.example.chatabroad;

import android.Manifest;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.provider.MediaStore;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.Toolbar;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.mukesh.countrypicker.Country;
import com.mukesh.countrypicker.CountryPicker;
import com.mukesh.countrypicker.OnCountryPickerListener;
import com.squareup.picasso.Picasso;
import com.theartofdev.edmodo.cropper.CropImage;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;

public class SettingsActivity extends AppCompatActivity implements OnCountryPickerListener {

    private Button updateAccountSettings;
    private EditText userStatus;
    private CircleImageView userProfileImage;
    private String currentUserId, retrieveProfileImage;
    private FirebaseAuth mAuth;
    private DatabaseReference currentUserRef, userStateRef;
    private StorageReference userProfileImagesRef;
    private ProgressDialog loadingBar;
    private CountryPicker countryPicker;
    private TextView userName;
    private ArrayList<String> lvTitles, lvDescription;
    private ArrayList<Integer> lvImages;
    private String[] changedThings = new String[2];
    private ListView listView;
    private SimplifyCode simplifyCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.new_settings_layout);
        initializeFields();
        retrieveUserInfo();
        setAllOnClickListeners();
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
    public void onBackPressed() {
        super.onBackPressed();
        simplifyCode.sendUserToAnotherActivity(MainActivity.class, true);
    }

    private void setListViewAdapter(String retrieveCountry, String retrieveStatus) {

        if (!retrieveCountry.isEmpty()) {

            changedThings[0] = retrieveStatus;
            changedThings[1] = retrieveCountry;

            String[] listViewTitle = {"Country", "Account", "Chats","Notifications", "Logout"};
            String[] listViewDescription = {retrieveCountry, "Privacy etc...", "Wallpaper etc...","Message Notifications", "logout of your account"};
            Integer[] listViewImages = {R.drawable.ic_language_black_24dp, R.drawable.ic_vpn_key_black_24dp, R.drawable.ic_message_black_24dp,
                    R.drawable.ic_notifications_black_24dp,R.drawable.ic_exit_to_app_black_24dp};

            lvTitles.addAll(Arrays.asList(listViewTitle));
            lvDescription.addAll(Arrays.asList(listViewDescription));
            lvImages.addAll(Arrays.asList(listViewImages));

        }

        List<HashMap<String, String>> aList = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            HashMap<String, String> hm = new HashMap<>();
            hm.put("ListTitle", lvTitles.get(i));
            hm.put("ListDescription", lvDescription.get(i));
            hm.put("ListImages", Integer.toString(lvImages.get(i)));
            aList.add(hm);
        }
        String[] from = {"ListImages", "ListTitle", "ListDescription"};
        int[] to = {R.id.settings_listView_images, R.id.settings_title, R.id.settings_description};
        SimpleAdapter simpleAdapter = new SimpleAdapter(getBaseContext(), aList, R.layout.new_settings, from, to);
        listView.setAdapter(simpleAdapter);
    }

    private void setAllOnClickListeners() {
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    countryPicker.showDialog(getSupportFragmentManager());
                } else if (position == 4) {
                    mAuth.signOut();
                    simplifyCode.sendUserToAnotherActivity(NewPhoneLoginActivity.class, true);
                } else {
                    Intent intent = new Intent(getApplicationContext(), DetailedSettingsActivity.class);
                    intent.putExtra("heading", lvTitles.get(position));
                    intent.putExtra("id", currentUserId);
                    startActivity(intent);
                }
            }
        });

        updateAccountSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateSettings();
            }
        });
        userProfileImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                final Dialog myDialog = new Dialog(SettingsActivity.this);
                myDialog.setContentView(R.layout.view_image_dialog);
                myDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                CircleImageView dialog_contact_img = myDialog.findViewById(R.id.settings_dialog_image_id);
                Picasso.get().load(retrieveProfileImage).placeholder(R.drawable.profile_image).into(dialog_contact_img);
                myDialog.show();
                dialog_contact_img.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        myDialog.dismiss();
                        if (CropImage.hasPermissionInManifest(SettingsActivity.this, Manifest.permission.READ_EXTERNAL_STORAGE))
                            CropImage.activity().start(SettingsActivity.this);
                    }
                });
            }
        });
    }

    private void initializeFields() {
        updateAccountSettings = findViewById(R.id.saveChanges);
        userName = findViewById(R.id.new_user_profile_name);
        userStatus = findViewById(R.id.new_user_status);
        userProfileImage = findViewById(R.id.new_users_profile_image);
        loadingBar = new ProgressDialog(this);
        Toolbar settingsToolbar = findViewById(R.id.settings_toolbar);
        setSupportActionBar(settingsToolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowCustomEnabled(true);
        getSupportActionBar().setTitle("Account Settings");
        countryPicker = new CountryPicker.Builder().with(this).listener(this).build();
        mAuth = FirebaseAuth.getInstance();
        currentUserId = mAuth.getCurrentUser().getUid();
        currentUserRef = FirebaseDatabase.getInstance().getReference().child("Users").child(currentUserId);
        userStateRef = currentUserRef.child("userState");
        currentUserRef.keepSynced(true);
        userProfileImagesRef = FirebaseStorage.getInstance().getReference().child("Profile Images");
        listView = findViewById(R.id.settings_list_view);
        lvTitles = new ArrayList<>();
        lvDescription = new ArrayList<>();
        lvImages = new ArrayList<>();
        simplifyCode = new SimplifyCode(this);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == CropImage.CROP_IMAGE_ACTIVITY_REQUEST_CODE) {
            CropImage.ActivityResult result = CropImage.getActivityResult(data);

            if (resultCode == RESULT_OK) {

                loadingBar.setTitle("Set Profile Image");
                loadingBar.setMessage("Please Wait , Image Updating..");
                loadingBar.setCanceledOnTouchOutside(false);
                loadingBar.show();

                Uri resultUri = result.getUri();
                final StorageReference filePath = userProfileImagesRef.child(currentUserId + ".jpg");
                final StorageReference filePath2 = userProfileImagesRef.child(currentUserId + "786.jpg");

                Bitmap bmp = null;
                Bitmap bmp2 = null;
                try {
                    bmp = getResizedBitmap(MediaStore.Images.Media.getBitmap(SettingsActivity.this.getContentResolver(), resultUri),900);
                    bmp2 = getResizedBitmap(MediaStore.Images.Media.getBitmap(SettingsActivity.this.getContentResolver(), resultUri),450);
                } catch (IOException e) {
                    e.printStackTrace();
                }
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
                bmp.compress(Bitmap.CompressFormat.JPEG, 50, baos);
                bmp2.compress(Bitmap.CompressFormat.JPEG, 15, baos2);
                byte[] byteData = baos.toByteArray();
                byte[] byteData2 = baos2.toByteArray();
                //uploading the image
                UploadTask uploadTask = filePath.putBytes(byteData);

                UploadTask uploadTask2 = filePath2.putBytes(byteData2);
                uploadTask.addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                    @Override
                    public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                        filePath.getDownloadUrl().addOnCompleteListener(new OnCompleteListener<Uri>() {
                            @Override
                            public void onComplete(@NonNull Task<Uri> task) {
                                if (task.isSuccessful()) {
                                    currentUserRef.child("image").setValue(task.getResult().toString());
                                }
                            }
                        });
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(SettingsActivity.this, "Upload Failed -> " + e, Toast.LENGTH_LONG).show();
                    }
                });

                uploadTask2.addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                    @Override
                    public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                        filePath2.getDownloadUrl().addOnCompleteListener(new OnCompleteListener<Uri>() {
                            @Override
                            public void onComplete(@NonNull Task<Uri> task) {
                                if (task.isSuccessful()) {
                                    currentUserRef.child("image2").setValue(task.getResult().toString());
                                    Toast.makeText(SettingsActivity.this, "Upload successful", Toast.LENGTH_LONG).show();
                                }
                            }
                        });
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(SettingsActivity.this, "Upload Failed -> " + e, Toast.LENGTH_LONG).show();
                    }
                });

                loadingBar.dismiss();
            }
        }
    }

    public Bitmap getResizedBitmap(Bitmap image, int maxSize) {
        int width = image.getWidth();
        int height = image.getHeight();

        float bitmapRatio = (float)width / (float) height;
        if (bitmapRatio > 1) {
            width = maxSize;
            height = (int) (width / bitmapRatio);
        } else {
            height = maxSize;
            width = (int) (height * bitmapRatio);
        }
        return Bitmap.createScaledBitmap(image, width, height, true);
    }

    private void updateSettings() {
        if (TextUtils.isEmpty(userName.getText().toString()) || TextUtils.isEmpty(userStatus.getText().toString())) {
            Toast.makeText(this, "Please fill in the blanks..", Toast.LENGTH_SHORT).show();
        } else {
            LanguageAssign languageAssign = new LanguageAssign(lvDescription.get(0));
            HashMap<String, Object> profileMap = new HashMap<>();
            if (!changedThings[0].equals(userStatus.getText().toString()))
                profileMap.put("status", userStatus.getText().toString());
            if (!changedThings[1].equals(lvDescription.get(0))) {
                profileMap.put("country", lvDescription.get(0));
                profileMap.put("language",languageAssign.getLanguage());
                profileMap.put("locale",languageAssign.getLocale());
            }
            if (profileMap.isEmpty()) {
                Log.i("Settings","Nothing Changed");
            } else {
                profileMap.put("fixedCountry", Locale.getDefault().getDisplayCountry());
                currentUserRef.updateChildren(profileMap);
                Toast.makeText(this, "Profile Updated Successfully!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void retrieveUserInfo() {
        currentUserRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                if (dataSnapshot.exists()) {
                    String retrieveUserName = String.valueOf(dataSnapshot.child("name").getValue());
                    String retrieveCountry = String.valueOf(dataSnapshot.child("country").getValue());
                    userName.setText(retrieveUserName);
                    if ((dataSnapshot.hasChild("image"))) {
                        retrieveProfileImage = String.valueOf(dataSnapshot.child("image").getValue());
                        Picasso.get().load(retrieveProfileImage).into(userProfileImage);
                    }

                    String retrieveStatus = "";
                    if ((dataSnapshot.hasChild("status"))) {
                        retrieveStatus = String.valueOf(dataSnapshot.child("status").getValue());
                        userStatus.setText(retrieveStatus);
                        userStatus.setSelection(retrieveStatus.length());
                    }
                    setListViewAdapter(retrieveCountry, retrieveStatus);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {}
        });
    }

    @Override
    public void onSelectCountry(Country country) {
        lvDescription.set(0, country.getName());
        setListViewAdapter("", "");
        System.out.println("COUNTRY CODE IS  "+country.getCode());
    }
}


