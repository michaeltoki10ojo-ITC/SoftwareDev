package com.example.cs460chatapp.activities;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cs460chatapp.R;
import com.example.cs460chatapp.utilities.Constants;
import com.example.cs460chatapp.utilities.ImageUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/** Registers new users and stores their chat profile in Firestore. */
public class SignUpActivity extends AppCompatActivity {
    private TextInputEditText firstName, lastName, email, password, confirmPassword;
    private ImageView imageProfile;
    private MaterialButton buttonChoosePhoto, buttonCreateAccount;
    private ProgressBar progressBar;
    private Bitmap selectedImage;
    private FirebaseAuth auth;
    private FirebaseFirestore firestore;
    private ActivityResultLauncher<String> imagePicker;

    /** Initializes the registration form and image picker. */
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);
        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        firstName = findViewById(R.id.inputFirstName);
        lastName = findViewById(R.id.inputLastName);
        email = findViewById(R.id.inputEmail);
        password = findViewById(R.id.inputPassword);
        confirmPassword = findViewById(R.id.inputConfirmPassword);
        imageProfile = findViewById(R.id.imageProfile);
        buttonChoosePhoto = findViewById(R.id.buttonChoosePhoto);
        buttonCreateAccount = findViewById(R.id.buttonCreateAccount);
        progressBar = findViewById(R.id.progressSignUp);
        imagePicker = registerForActivityResult(new ActivityResultContracts.GetContent(), this::loadImage);
        buttonChoosePhoto.setOnClickListener(view -> imagePicker.launch("image/*"));
        imageProfile.setOnClickListener(view -> imagePicker.launch("image/*"));
        buttonCreateAccount.setOnClickListener(view -> createAccount());
        findViewById(R.id.textBackToSignIn).setOnClickListener(view -> finish());
    }

    /** Loads the selected profile photo into memory and previews it. */
    private void loadImage(Uri uri) {
        if (uri == null) return;
        try (InputStream input = getContentResolver().openInputStream(uri)) {
            Bitmap bitmap = BitmapFactory.decodeStream(input);
            if (bitmap != null) {
                selectedImage = bitmap;
                imageProfile.setPadding(0, 0, 0, 0);
                imageProfile.setImageBitmap(bitmap);
            }
        } catch (Exception error) {
            toast("Unable to load that image.");
        }
    }

    /** Validates all required registration fields and creates the Firebase Auth user. */
    private void createAccount() {
        String first = text(firstName), last = text(lastName), address = text(email), pass = text(password), confirm = text(confirmPassword);
        if (first.isEmpty() || last.isEmpty() || address.isEmpty() || pass.isEmpty() || confirm.isEmpty()) { toast("Fill in every field."); return; }
        if (selectedImage == null) { toast("Choose a profile photo."); return; }
        if (!Patterns.EMAIL_ADDRESS.matcher(address).matches()) { toast("Enter a valid email address."); return; }
        if (pass.length() < 6) { toast("Password must be at least 6 characters."); return; }
        if (!pass.equals(confirm)) { toast("Passwords do not match."); return; }
        setLoading(true);
        auth.createUserWithEmailAndPassword(address, pass).addOnCompleteListener(task -> {
            if (!task.isSuccessful()) { setLoading(false); toast(task.getException() == null ? "Unable to create account." : task.getException().getMessage()); return; }
            FirebaseUser firebaseUser = auth.getCurrentUser();
            if (firebaseUser == null) { setLoading(false); toast("Account creation failed."); return; }
            saveProfile(firebaseUser.getUid(), first, last, address);
        });
    }

    /** Stores the required profile fields and Base64 image in the Firestore users collection. */
    private void saveProfile(String userId, String first, String last, String address) {
        Map<String, Object> profile = new HashMap<>();
        profile.put("userId", userId);
        profile.put("firstName", first);
        profile.put("lastName", last);
        profile.put("email", address);
        profile.put("profileImage", ImageUtils.encode(selectedImage));
        profile.put("createdAt", FieldValue.serverTimestamp());
        firestore.collection(Constants.COLLECTION_USERS).document(userId).set(profile).addOnSuccessListener(unused -> {
            setLoading(false);
            auth.signOut();
            toast("Account created. Sign in to continue.");
            finish();
        }).addOnFailureListener(error -> { setLoading(false); toast("Profile save failed: " + error.getMessage()); });
    }

    /** Enables or disables the registration controls during network work. */
    private void setLoading(boolean loading) {
        buttonChoosePhoto.setEnabled(!loading);
        buttonCreateAccount.setEnabled(!loading);
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    /** Returns trimmed text from a Material input field. */
    private String text(TextInputEditText input) { return input.getText() == null ? "" : input.getText().toString().trim(); }

    /** Displays a short registration status message. */
    private void toast(String message) { Toast.makeText(this, message, Toast.LENGTH_SHORT).show(); }
}
