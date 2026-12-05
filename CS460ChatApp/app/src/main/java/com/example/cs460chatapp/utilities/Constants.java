package com.example.cs460chatapp.utilities;

/** Shared Firebase collection and intent keys used by the app. */
public final class Constants {
    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_CONVERSATIONS = "conversations";
    public static final String NODE_MESSAGES = "messages";
    public static final String EXTRA_USER = "selected_user";

    /** Prevents creation of utility-class instances. */
    private Constants() { }
}
