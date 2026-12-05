package com.example.cs460chatapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cs460chatapp.R;
import com.example.cs460chatapp.models.ChatMessage;

import java.text.DateFormat;
import java.util.Date;
import java.util.List;

/** Displays sent and received messages with distinct layouts. */
public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.MessageViewHolder> {
    private static final int TYPE_SENT = 1;
    private static final int TYPE_RECEIVED = 2;
    private final List<ChatMessage> messages;
    private final String currentUserId;

    /** Creates the adapter for one conversation. */
    public ChatAdapter(List<ChatMessage> messages, String currentUserId) {
        this.messages = messages;
        this.currentUserId = currentUserId;
    }

    /** Returns whether a message was sent or received by the current user. */
    @Override
    public int getItemViewType(int position) {
        return currentUserId.equals(messages.get(position).getSenderId()) ? TYPE_SENT : TYPE_RECEIVED;
    }

    /** Creates a sent or received message row. */
    @NonNull @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = viewType == TYPE_SENT ? R.layout.item_message_sent : R.layout.item_message_received;
        View view = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
        return new MessageViewHolder(view);
    }

    /** Binds message text and timestamp to the row. */
    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        ChatMessage message = messages.get(position);
        holder.textMessage.setText(message.getMessage());
        holder.textTime.setText(DateFormat.getTimeInstance(DateFormat.SHORT).format(new Date(message.getTimestamp())));
    }

    /** Returns the total number of messages in the conversation. */
    @Override
    public int getItemCount() { return messages.size(); }

    /** Holds the two views shared by both message layouts. */
    static class MessageViewHolder extends RecyclerView.ViewHolder {
        private final TextView textMessage;
        private final TextView textTime;

        /** Finds the message and timestamp TextViews. */
        MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            textMessage = itemView.findViewById(R.id.textMessage);
            textTime = itemView.findViewById(R.id.textTime);
        }
    }
}
