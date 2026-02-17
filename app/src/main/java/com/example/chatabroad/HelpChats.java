package com.example.chatabroad;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.provider.MediaStore;
import android.support.annotation.NonNull;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.OnProgressListener;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.theartofdev.edmodo.cropper.CropImage;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

    class HelpChats {

    private DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference();
    private String messageSenderId, checker, messageReceiverId;
    private ProgressDialog loadingBar;
    private StorageReference filePath;
    private Context context;
    private Intent data;
    private String saveCurrentTime, saveCurrentDate, input;
    private boolean isBlocked;

    HelpChats(String messageSenderId, String checker, String messageReceiverId, Context context, ProgressDialog loadingBar,Intent data, boolean isBlocked) {
        this.messageSenderId = messageSenderId;
        this.checker = checker;
        this.messageReceiverId = messageReceiverId;
        this.context = context;
        this.loadingBar = loadingBar;
        this.data = data;
        this.isBlocked = isBlocked;

        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat currentDate = new SimpleDateFormat("MMM dd, yyyy");
        saveCurrentDate = currentDate.format(calendar.getTime());
        SimpleDateFormat currentTime = new SimpleDateFormat("kk:mm");
        saveCurrentTime = currentTime.format(calendar.getTime());
    }

    public String thingy(final String messageKey, final String type, final String currentUserName, CropImage.ActivityResult  croppedImage, final String currentGroupName) {


        System.out.println("STEP 1 HELP CHAT ");
        System.out.println(messageSenderId + "zzz" + messageReceiverId + "zzz" + checker + "zzz" + saveCurrentTime + "zzz" + saveCurrentDate);
        System.out.println(messageKey + "zzz" + type + "zzz" + currentUserName + "zzz" + currentGroupName + "zzz");

        loadingBar.setTitle("Sending");
        loadingBar.setMessage("Please Wait , sending...");
        loadingBar.setCanceledOnTouchOutside(false);
        loadingBar.show();

        StorageReference storageReference;

        System.out.println("THE PRE CHECKER IS THIS "+checker);


        if (!checker.equals("image") && data != null) {
            System.out.println("THE PRE CHECKER IS THIS "+checker);
            final Uri fileUri = data.getData();
            storageReference = FirebaseStorage.getInstance().getReference().child("Document Files");
            filePath = storageReference.child(messageKey + "." + checker);
            filePath.putFile(fileUri).addOnCompleteListener(new OnCompleteListener<UploadTask.TaskSnapshot>() {
                @Override
                public void onComplete(@NonNull Task<UploadTask.TaskSnapshot> task) {
                    if (task.isSuccessful()) {
                        filePath.getDownloadUrl().addOnCompleteListener(new OnCompleteListener<Uri>() {
                            @Override
                            public void onComplete(@NonNull Task<Uri> task) {
                                if (type.equals("group")) {
                                    shortenedMapStuff(messageKey, task.getResult().toString(), null, checker, null, fileUri.getLastPathSegment(), currentUserName, currentGroupName);
                                    input = "groupAttachment";
                                } else {
                                    shortenedMapStuff(messageKey, task.getResult().toString(), fileUri.getLastPathSegment(), checker, fileUri, null, "", "");
                                    input = "attachment";

                                }
                            }
                        });
                    }
                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {
                    loadingBar.dismiss();
                    Toast.makeText(context.getApplicationContext(), e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }).addOnProgressListener(new OnProgressListener<UploadTask.TaskSnapshot>() {
                @Override
                public void onProgress(UploadTask.TaskSnapshot taskSnapshot) {
                    double p = (100.0 * taskSnapshot.getBytesTransferred()) / taskSnapshot.getTotalByteCount();
                    loadingBar.setMessage((int) p + " % Uploading...");
                }
            });
        } else if (checker.equals("image")) {
            System.out.println("ITS AN IMAGE");
            final Uri fileUri = croppedImage.getUri();
            StorageReference storageReference1 = FirebaseStorage.getInstance().getReference().child("Image Files");
            filePath = storageReference1.child(messageKey + ".jpg");
            Bitmap bmp = null;
            try {
                bmp = MediaStore.Images.Media.getBitmap(context.getContentResolver(), fileUri);
//                bmp = getRotateImage(filePath.getDownloadUrl().toString(),MediaStore.Images.Media.getBitmap(context.getContentResolver(), fileUri));
            } catch (IOException e) {
                e.printStackTrace();
            }


            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bmp.compress(Bitmap.CompressFormat.JPEG, 15, baos);
            byte[] byteData = baos.toByteArray();
            //uploading the image
            UploadTask uploadTask2 = filePath.putBytes(byteData);
            uploadTask2.addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                @Override
                public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                    Toast.makeText(context, "Upload successful", Toast.LENGTH_LONG).show();
                    filePath.getDownloadUrl().addOnCompleteListener(new OnCompleteListener<Uri>() {
                        @Override
                        public void onComplete(@NonNull Task<Uri> task) {
                            if (task.isSuccessful())
                                if (type.equals("group")) {
                                    shortenedMapStuff(messageKey, fileUri.getLastPathSegment(), null, checker, null, task.getResult().toString(), currentUserName, currentGroupName);
                                    input = "groupImage";
                                } else {
                                    shortenedMapStuff(messageKey, task.getResult().toString(), fileUri.getLastPathSegment(), checker, fileUri, null, "", "");
                                    input = "image";
                                    System.out.println(" FIle URI is " +fileUri.getLastPathSegment()+" and the filepath is "+task.getResult().toString()+" and fileuri is "+fileUri);
                                }
                        }
                    });
                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {
                    Toast.makeText(context, "Upload Failed -> " + e, Toast.LENGTH_LONG).show();
                }
            });
        } else {
            loadingBar.dismiss();
            Toast.makeText(context.getApplicationContext(), "Nothing Selected, Error.", Toast.LENGTH_LONG).show();
        }
        return input;
    }


    void shortenedMapStuff(String messageKey, Object message, Object name, String checker, Uri fileUri, Object filename, String currentUserName, String currentGroupName) {

        DatabaseReference groupNameRef = rootRef.child("Groups").child(currentGroupName);
        groupNameRef.keepSynced(true);
        rootRef.keepSynced(true);

        if (currentGroupName.isEmpty()) {
            DatabaseReference userMessageKeyRef = rootRef.child("Messages").child(messageSenderId).child(messageReceiverId).push();
            userMessageKeyRef.keepSynced(true);
            String messagePushId = userMessageKeyRef.getKey();
            System.out.println("Message Push ID in Chat Activity is "+messagePushId);
            Map<String, Object> messageTextBody = new HashMap<>();
            messageTextBody.put("message", message);
            if (fileUri != null && fileUri.getLastPathSegment() != null)
                messageTextBody.put("name", name);
            messageTextBody.put("type", checker);
            messageTextBody.put("from", messageSenderId);
            messageTextBody.put("to", messageReceiverId);
            messageTextBody.put("messageId", messagePushId);
            messageTextBody.put("time", saveCurrentTime);
            messageTextBody.put("date", saveCurrentDate);

            String messageSenderRef = "Messages/" + messageSenderId + "/" + messageReceiverId;
            String messageReceiverRef = "Messages/" + messageReceiverId + "/" + messageSenderId;
            Map<String, Object> messageBodyDetails = new HashMap<>();
            messageBodyDetails.put(messageSenderRef + "/" + messagePushId, messageTextBody);
            System.out.println("Added to the sender text");
            if (!isBlocked)
                messageBodyDetails.put(messageReceiverRef + "/" + messagePushId, messageTextBody);
            System.out.println("Added to the sender text");
            rootRef.updateChildren(messageBodyDetails);
        } else {
            String messagePushId = groupNameRef.push().getKey();
            HashMap<String, Object> groupMessageKey = new HashMap<>();
            groupNameRef.updateChildren(groupMessageKey);
            DatabaseReference groupMessageKeyRef = groupNameRef.child(messagePushId);
            HashMap<String, Object> messageInfoMap = new HashMap<>();
            messageInfoMap.put("from", messageSenderId);
            messageInfoMap.put("name", currentUserName);
            messageInfoMap.put("message", message);
            messageInfoMap.put("date", saveCurrentDate);
            messageInfoMap.put("time", saveCurrentTime);
            messageInfoMap.put("type", checker);
            messageInfoMap.put("group", currentGroupName);
            messageInfoMap.put("messageId", messagePushId);
            messageInfoMap.put("filename", filename);
            groupMessageKeyRef.updateChildren(messageInfoMap);
        }
        if (loadingBar != null) {
            loadingBar.dismiss();
        }
    }
}


