package com.example.chatabroad;

import android.app.Application;

import com.google.firebase.database.FirebaseDatabase;

public class ChatAbroad extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        FirebaseDatabase.getInstance().setPersistenceEnabled(true);
    }
}
