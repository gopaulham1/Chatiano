package com.example.chatabroad;

import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.ImageView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.squareup.picasso.Picasso;

    public class ImageViewerActivity extends AppCompatActivity {

    private DatabaseReference userStateRef;

        @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_viewer);
        initStuff();

    }

    private void initStuff() {
        ImageView imageView = findViewById(R.id.image_viewer);
        String imageUrl = getIntent().getStringExtra("url");
        Picasso.get().load(imageUrl).into(imageView);
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        String currentUserId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : null;
        userStateRef = FirebaseDatabase.getInstance().getReference().child("Users").child(currentUserId).child("userState");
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
}
