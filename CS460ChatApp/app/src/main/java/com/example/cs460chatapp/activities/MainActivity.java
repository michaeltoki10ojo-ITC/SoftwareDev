package com.example.cs460chatapp.activities;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cs460chatapp.R;
import com.example.cs460chatapp.utilities.Constants;
import com.example.cs460chatapp.utilities.ImageUtils;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

/** Displays the signed-in user's identity and entry point to new conversations. */
public class MainActivity extends AppCompatActivity {
    private FirebaseAuth auth;
    private FirebaseFirestore firestore;
    private ImageView imageProfile;
    private TextView textName, textEmail;

    /** Protects the main screen, loads the user profile, and wires navigation actions. */
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        auth = FirebaseAuth.getInstance();
        FirebaseUser current = auth.getCurrentUser();
        if (current == null) { openSignIn(); return; }
        setContentView(R.layout.activity_main);
        firestore = FirebaseFirestore.getInstance();
        imageProfile = findViewById(R.id.imageProfile);
        textName = findViewById(R.id.textName);
        textEmail = findViewById(R.id.textEmail);
        FloatingActionButton newChat = findViewById(R.id.buttonNewChat);
        ImageButton signOut = findViewById(R.id.buttonSignOut);
        newChat.setOnClickListener(view -> startActivity(new Intent(this, UsersActivity.class)));
        signOut.setOnClickListener(view -> { auth.signOut(); openSignIn(); });
        loadProfile(current.getUid());
    }

    /** Loads the current user's first name, last name, email, and profile image from Firestore. */
    private void loadProfile(String userId) {
        firestore.collection(Constants.COLLECTION_USERS).document(userId).get().addOnSuccessListener(document -> {
            String first = document.getString("firstName"), last = document.getString("lastName"), address = document.getString("email"), encoded = document.getString("profileImage");
            String name = ((first == null ? "" : first) + " " + (last == null ? "" : last)).trim();
            textName.setText(name.isEmpty() ? "Chat User" : name);
            textEmail.setText(address == null ? "" : address);
            Bitmap bitmap = ImageUtils.decode(encoded);
            if (bitmap != null) imageProfile.setImageBitmap(bitmap);
        }).addOnFailureListener(error -> Toast.makeText(this, "Unable to load profile.", Toast.LENGTH_SHORT).show());
    }

    /** Returns to the sign-in screen and clears protected activities from the back stack. */
    private void openSignIn() {
        Intent intent = new Intent(this, SignInActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
