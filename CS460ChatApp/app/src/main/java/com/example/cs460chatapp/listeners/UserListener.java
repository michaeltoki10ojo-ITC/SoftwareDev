package com.example.cs460chatapp.listeners;

import com.example.cs460chatapp.models.User;

/** Receives a callback when a registered user is selected. */
public interface UserListener {
    /** Opens a conversation with the selected user. */
    void onUserClicked(User user);
}
