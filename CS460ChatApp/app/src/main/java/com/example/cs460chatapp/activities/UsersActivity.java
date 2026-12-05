package com.example.cs460chatapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cs460chatapp.R;
import com.example.cs460chatapp.adapters.UsersAdapter;
import com.example.cs460chatapp.listeners.UserListener;
import com.example.cs460chatapp.models.User;
import com.example.cs460chatapp.utilities.Constants;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Lists other registered users and supports finding chat partners by name or email. */
public class UsersActivity extends AppCompatActivity implements UserListener {
    private final List<User> allUsers = new ArrayList<>();
    private final List<User> visibleUsers = new ArrayList<>();
    private UsersAdapter adapter;
    private ProgressBar progressBar;
    private TextView textEmpty;
    private FirebaseFirestore firestore;
    private String currentUserId;

    /** Initializes the user RecyclerView and loads registered users from Firestore. */
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_users);
        currentUserId = FirebaseAuth.getInstance().getUid();
        if (currentUserId == null) { finish(); return; }
        firestore = FirebaseFirestore.getInstance();
        RecyclerView recyclerView = findViewById(R.id.recyclerUsers);
        progressBar = findViewById(R.id.progressUsers);
        textEmpty = findViewById(R.id.textEmpty);
        adapter = new UsersAdapter(visibleUsers, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
        findViewById(R.id.buttonBack).setOnClickListener(view -> finish());
        TextInputEditText search = findViewById(R.id.inputSearch);
        search.addTextChangedListener(new TextWatcher() {
            /** No action is needed before the query text changes. */
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            /** Filters the loaded user list after each query change. */
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filter(s.toString()); }
            /** No action is needed after the query text changes. */
            @Override public void afterTextChanged(Editable s) { }
        });
        loadUsers();
    }

    /** Loads all Firestore users except the currently signed-in user. */
    private void loadUsers() {
        progressBar.setVisibility(View.VISIBLE);
        firestore.collection(Constants.COLLECTION_USERS).get().addOnCompleteListener(task -> {
            progressBar.setVisibility(View.GONE);
            allUsers.clear();
            if (task.isSuccessful() && task.getResult() != null) {
                task.getResult().getDocuments().forEach(document -> {
                    if (!document.getId().equals(currentUserId)) {
                        User user = document.toObject(User.class);
                        if (user != null) { if (user.getUserId() == null) user.setUserId(document.getId()); allUsers.add(user); }
                    }
                });
            }
            filter("");
        });
    }

    /** Filters chat partners using either their full name or email address. */
    private void filter(String query) {
        String normalized = query == null ? "" : query.trim().toLowerCase(Locale.US);
        visibleUsers.clear();
        for (User user : allUsers) {
            String name = user.getDisplayName().toLowerCase(Locale.US);
            String address = user.getEmail() == null ? "" : user.getEmail().toLowerCase(Locale.US);
            if (normalized.isEmpty() || name.contains(normalized) || address.contains(normalized)) visibleUsers.add(user);
        }
        adapter.notifyDataSetChanged();
        textEmpty.setVisibility(visibleUsers.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /** Opens ChatActivity for the user selected from the RecyclerView. */
    @Override public void onUserClicked(User user) {
        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra(Constants.EXTRA_USER, user);
        startActivity(intent);
    }
}
