package com.example.cs460chatapp.models;

import java.io.Serializable;

/** Represents one registered chat user stored in Firestore. */
public class User implements Serializable {
    private String userId;
    private String firstName;
    private String lastName;
    private String email;
    private String profileImage;

    /** Required empty constructor for Firebase deserialization. */
    public User() { }

    /** Returns the Firebase Authentication UID. */
    public String getUserId() { return userId; }
    /** Sets the Firebase Authentication UID. */
    public void setUserId(String userId) { this.userId = userId; }
    /** Returns the user's first name. */
    public String getFirstName() { return firstName; }
    /** Sets the user's first name. */
    public void setFirstName(String firstName) { this.firstName = firstName; }
    /** Returns the user's last name. */
    public String getLastName() { return lastName; }
    /** Sets the user's last name. */
    public void setLastName(String lastName) { this.lastName = lastName; }
    /** Returns the user's email. */
    public String getEmail() { return email; }
    /** Sets the user's email. */
    public void setEmail(String email) { this.email = email; }
    /** Returns the Base64 profile image. */
    public String getProfileImage() { return profileImage; }
    /** Sets the Base64 profile image. */
    public void setProfileImage(String profileImage) { this.profileImage = profileImage; }

    /** Returns a display name assembled from the first and last name. */
    public String getDisplayName() {
        return ((firstName == null ? "" : firstName) + " " + (lastName == null ? "" : lastName)).trim();
    }
}
