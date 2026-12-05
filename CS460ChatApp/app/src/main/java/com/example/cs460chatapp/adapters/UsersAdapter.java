package com.example.cs460chatapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cs460chatapp.R;
import com.example.cs460chatapp.listeners.UserListener;
import com.example.cs460chatapp.models.User;
import com.example.cs460chatapp.utilities.ImageUtils;

import java.util.List;

/** Displays registered users who can be selected as chat partners. */
public class UsersAdapter extends RecyclerView.Adapter<UsersAdapter.UserViewHolder> {
    private final List<User> users;
    private final UserListener listener;

    /** Creates an adapter for the provided list of registered users. */
    public UsersAdapter(List<User> users, UserListener listener) {
        this.users = users;
        this.listener = listener;
    }

    /** Creates one user-row view holder. */
    @NonNull @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    /** Binds one registered user to a RecyclerView row. */
    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        holder.bind(users.get(position));
    }

    /** Returns the number of visible registered users. */
    @Override
    public int getItemCount() { return users.size(); }

    /** Holds and binds the views for one chat-partner row. */
    class UserViewHolder extends RecyclerView.ViewHolder {
        private final ImageView imageUser;
        private final TextView textName;
        private final TextView textEmail;

        /** Finds the views used by one user row. */
        UserViewHolder(@NonNull View itemView) {
            super(itemView);
            imageUser = itemView.findViewById(R.id.imageUser);
            textName = itemView.findViewById(R.id.textUserName);
            textEmail = itemView.findViewById(R.id.textUserEmail);
        }

        /** Displays user details and handles selection. */
        void bind(User user) {
            String name = user.getDisplayName();
            textName.setText(name.isEmpty() ? "Registered User" : name);
            textEmail.setText(user.getEmail());
            android.graphics.Bitmap bitmap = ImageUtils.decode(user.getProfileImage());
            if (bitmap != null) imageUser.setImageBitmap(bitmap);
            else imageUser.setImageResource(R.drawable.ic_chat_logo);
            itemView.setOnClickListener(view -> listener.onUserClicked(user));
        }
    }
}
