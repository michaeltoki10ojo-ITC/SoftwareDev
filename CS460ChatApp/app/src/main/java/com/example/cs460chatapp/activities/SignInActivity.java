package com.example.cs460chatapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cs460chatapp.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

/** Handles Firebase email/password sign-in. */
public class SignInActivity extends AppCompatActivity {
    private TextInputEditText inputEmail;
    private TextInputEditText inputPassword;
    private MaterialButton buttonSignIn;
    private ProgressBar progressBar;
    private FirebaseAuth auth;

    /** Initializes the sign-in screen and redirects already-authenticated users. */
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() != null) {
            openMain();
            return;
        }
        setContentView(R.layout.activity_sign_in);
        inputEmail = findViewById(R.id.inputEmail);
        inputPassword = findViewById(R.id.inputPassword);
        buttonSignIn = findViewById(R.id.buttonSignIn);
        progressBar = findViewById(R.id.progressSignIn);
        buttonSignIn.setOnClickListener(view -> signIn());
        findViewById(R.id.textCreateAccount).setOnClickListener(view -> startActivity(new Intent(this, SignUpActivity.class)));
    }

    /** Validates the form and signs the user in with Firebase Authentication. */
    private void signIn() {
        String email = text(inputEmail);
        String password = text(inputPassword);
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { toast("Enter a valid email address."); return; }
        if (password.isEmpty()) { toast("Enter your password."); return; }
        setLoading(true);
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            setLoading(false);
            if (task.isSuccessful()) openMain();
            else toast(task.getException() == null ? "Unable to sign in." : task.getException().getMessage());
        });
    }

    /** Opens the authenticated main screen and clears the login back stack. */
    private void openMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    /** Enables or disables controls while Firebase is working. */
    private void setLoading(boolean loading) {
        buttonSignIn.setEnabled(!loading);
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    /** Returns trimmed text from a Material input field. */
    private String text(TextInputEditText input) { return input.getText() == null ? "" : input.getText().toString().trim(); }

    /** Shows a short user-facing message. */
    private void toast(String message) { Toast.makeText(this, message, Toast.LENGTH_SHORT).show(); }
}
