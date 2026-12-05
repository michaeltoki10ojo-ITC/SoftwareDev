package com.example.signinsignupapp;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.util.Patterns;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Handles registration, profile photo selection,
 * Firebase Authentication, and Firestore profile storage.
 */
public class SignUpActivity extends AppCompatActivity {

    private TextInputEditText inputFirstName;
    private TextInputEditText inputLastName;
    private TextInputEditText inputEmail;
    private TextInputEditText inputPassword;
    private TextInputEditText inputConfirmPassword;

    private ImageView imageProfile;

    private MaterialButton buttonChoosePhoto;
    private MaterialButton buttonCreateAccount;

    private ProgressBar progressCreateAccount;

    private Bitmap selectedImage;

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore database;

    private ActivityResultLauncher<String> imagePickerLauncher;

    /**
     * Creates the sign-up screen.
     *
     * @param savedInstanceState saved activity state
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(
                R.layout.activity_sign_up
        );

        firebaseAuth =
                FirebaseAuth.getInstance();

        database =
                FirebaseFirestore.getInstance();

        inputFirstName =
                findViewById(
                        R.id.inputFirstName
                );

        inputLastName =
                findViewById(
                        R.id.inputLastName
                );

        inputEmail =
                findViewById(
                        R.id.inputEmail
                );

        inputPassword =
                findViewById(
                        R.id.inputPassword
                );

        inputConfirmPassword =
                findViewById(
                        R.id.inputConfirmPassword
                );

        imageProfile =
                findViewById(
                        R.id.imageProfile
                );

        buttonChoosePhoto =
                findViewById(
                        R.id.buttonChoosePhoto
                );

        buttonCreateAccount =
                findViewById(
                        R.id.buttonCreateAccount
                );

        progressCreateAccount =
                findViewById(
                        R.id.progressCreateAccount
                );

        imagePickerLauncher =
                registerForActivityResult(
                        new ActivityResultContracts.GetContent(),
                        this::loadImage
                );

        buttonChoosePhoto
                .setOnClickListener(
                        view -> choosePhoto()
                );

        imageProfile
                .setOnClickListener(
                        view -> choosePhoto()
                );

        buttonCreateAccount
                .setOnClickListener(
                        view -> createAccount()
                );

        findViewById(
                R.id.textBackToSignIn
        ).setOnClickListener(
                view -> finish()
        );
    }

    /**
     * Opens the Android image picker.
     */
    private void choosePhoto() {

        imagePickerLauncher.launch(
                "image/*"
        );
    }

    /**
     * Loads and previews the selected profile image.
     *
     * @param uri selected image URI
     */
    private void loadImage(Uri uri) {

        if (uri == null) {
            return;
        }

        try (
                InputStream inputStream =
                        getContentResolver()
                                .openInputStream(uri)
        ) {

            selectedImage =
                    BitmapFactory.decodeStream(
                            inputStream
                    );

            if (selectedImage != null) {

                imageProfile.setPadding(
                        0,
                        0,
                        0,
                        0
                );

                imageProfile.setImageBitmap(
                        selectedImage
                );
            }

        } catch (IOException exception) {

            Toast.makeText(
                    this,
                    "Unable to load image.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    /**
     * Validates the form and creates the Firebase account.
     */
    private void createAccount() {

        String firstName =
                getText(inputFirstName);

        String lastName =
                getText(inputLastName);

        String email =
                getText(inputEmail);

        String password =
                getText(inputPassword);

        String confirmPassword =
                getText(inputConfirmPassword);

        if (!validateForm(
                firstName,
                lastName,
                email,
                password,
                confirmPassword)) {

            return;
        }

        setLoading(true);

        firebaseAuth
                .createUserWithEmailAndPassword(
                        email,
                        password
                )
                .addOnCompleteListener(task -> {

                    if (!task.isSuccessful()) {

                        setLoading(false);

                        String message =
                                task.getException() != null
                                        ? task.getException()
                                        .getMessage()
                                        : "Unable to create account.";

                        showToast(message);

                        return;
                    }

                    FirebaseUser user =
                            firebaseAuth
                                    .getCurrentUser();

                    if (user == null) {

                        setLoading(false);

                        showToast(
                                "Unable to create account."
                        );

                        return;
                    }

                    saveProfile(
                            user.getUid(),
                            firstName,
                            lastName,
                            email
                    );
                });
    }

    /**
     * Validates all required fields.
     *
     * @param firstName first name
     * @param lastName last name
     * @param email email
     * @param password password
     * @param confirmPassword repeated password
     * @return true when valid
     */
    private boolean validateForm(
            String firstName,
            String lastName,
            String email,
            String password,
            String confirmPassword) {

        if (firstName.isEmpty()
                || lastName.isEmpty()
                || email.isEmpty()
                || password.isEmpty()
                || confirmPassword.isEmpty()) {

            showToast(
                    "Please fill in all fields."
            );

            return false;
        }

        /*
         * Profile image is required.
         */
        if (selectedImage == null) {

            showToast(
                    "Please select a profile photo."
            );

            return false;
        }

        if (!Patterns.EMAIL_ADDRESS
                .matcher(email)
                .matches()) {

            showToast(
                    "Please enter a valid email."
            );

            return false;
        }

        if (password.length() < 6) {

            showToast(
                    "Password must be at least 6 characters."
            );

            return false;
        }

        if (!password.equals(
                confirmPassword)) {

            showToast(
                    "Passwords do not match."
            );

            return false;
        }

        return true;
    }

    /**
     * Converts the profile image and saves all profile
     * information into Firestore.
     *
     * @param userId Firebase Authentication UID
     * @param firstName first name
     * @param lastName last name
     * @param email email
     */
    private void saveProfile(
            String userId,
            String firstName,
            String lastName,
            String email) {

        /*
         * Image processing is performed in a background
         * thread so it does not block the UI.
         */
        new Thread(() -> {

            String encodedImage =
                    encodeImage(
                            selectedImage
                    );

            runOnUiThread(() -> {

                Map<String, Object> profile =
                        new HashMap<>();

                profile.put(
                        "userId",
                        userId
                );

                profile.put(
                        "firstName",
                        firstName
                );

                profile.put(
                        "lastName",
                        lastName
                );

                profile.put(
                        "email",
                        email
                );

                /*
                 * Profile image is stored directly
                 * in Firestore as a Base64 string.
                 */
                profile.put(
                        "profileImage",
                        encodedImage
                );

                profile.put(
                        "createdAt",
                        FieldValue.serverTimestamp()
                );

                database
                        .collection("users")
                        .document(userId)
                        .set(profile)
                        .addOnSuccessListener(
                                unused -> {

                                    setLoading(false);

                                    /*
                                     * Account and profile have
                                     * both been successfully saved.
                                     */
                                    Toast.makeText(
                                            SignUpActivity.this,
                                            "Account and profile saved successfully!",
                                            Toast.LENGTH_LONG
                                    ).show();

                                    /*
                                     * Require the user to sign in
                                     * after registering.
                                     */
                                    firebaseAuth.signOut();

                                    Intent intent =
                                            new Intent(
                                                    SignUpActivity.this,
                                                    SignInActivity.class
                                            );

                                    intent.putExtra(
                                            "registered_email",
                                            email
                                    );

                                    intent.addFlags(
                                            Intent.FLAG_ACTIVITY_CLEAR_TOP
                                                    | Intent.FLAG_ACTIVITY_NEW_TASK
                                                    | Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    );

                                    startActivity(
                                            intent
                                    );

                                    finish();
                                }
                        )
                        .addOnFailureListener(
                                error -> {

                                    setLoading(false);

                                    showToast(
                                            "Firestore error: "
                                                    + error.getMessage()
                                    );
                                }
                        );
            });

        }).start();
    }

    /**
     * Resizes, compresses, and converts a Bitmap
     * into a Base64 string for Firestore.
     *
     * @param bitmap selected profile photo
     * @return Base64 encoded image
     */
    private String encodeImage(
            Bitmap bitmap) {

        int width = 200;

        int height =
                bitmap.getHeight()
                        * width
                        / bitmap.getWidth();

        Bitmap resized =
                Bitmap.createScaledBitmap(
                        bitmap,
                        width,
                        height,
                        true
                );

        ByteArrayOutputStream outputStream =
                new ByteArrayOutputStream();

        resized.compress(
                Bitmap.CompressFormat.JPEG,
                65,
                outputStream
        );

        return Base64.encodeToString(
                outputStream.toByteArray(),
                Base64.NO_WRAP
        );
    }

    /**
     * Enables and disables controls while registration
     * is processing.
     *
     * @param loading true while loading
     */
    private void setLoading(
            boolean loading) {

        buttonCreateAccount
                .setEnabled(
                        !loading
                );

        buttonChoosePhoto
                .setEnabled(
                        !loading
                );

        progressCreateAccount
                .setVisibility(
                        loading
                                ? View.VISIBLE
                                : View.GONE
                );
    }

    /**
     * Gets trimmed text from an input field.
     *
     * @param input input field
     * @return input text
     */
    private String getText(
            TextInputEditText input) {

        if (input.getText() == null) {
            return "";
        }

        return input
                .getText()
                .toString()
                .trim();
    }

    /**
     * Shows a Toast message.
     *
     * @param message message to display
     */
    private void showToast(
            String message) {

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }
}