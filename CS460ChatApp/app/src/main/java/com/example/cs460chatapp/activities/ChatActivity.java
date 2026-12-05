package com.example.cs460chatapp.activities;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cs460chatapp.R;
import com.example.cs460chatapp.adapters.ChatAdapter;
import com.example.cs460chatapp.models.ChatMessage;
import com.example.cs460chatapp.models.User;
import com.example.cs460chatapp.utilities.Constants;
import com.example.cs460chatapp.utilities.ImageUtils;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Handles a one-to-one chat using Firestore conversation metadata and Realtime Database messages. */
public class ChatActivity extends AppCompatActivity {
    private final List<ChatMessage> messages = new ArrayList<>();
    private ChatAdapter adapter;
    private RecyclerView recyclerView;
    private EditText inputMessage;
    private FirebaseFirestore firestore;
    private DatabaseReference messagesReference;
    private ValueEventListener messagesListener;
    private User receiver;
    private String senderId;
    private String conversationId;

    /** Initializes the selected conversation and begins listening for real-time messages. */
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        senderId = FirebaseAuth.getInstance().getUid();
        receiver = (User) getIntent().getSerializableExtra(Constants.EXTRA_USER);
        if (senderId == null || receiver == null || receiver.getUserId() == null) { finish(); return; }
        conversationId = createConversationId(senderId, receiver.getUserId());
        firestore = FirebaseFirestore.getInstance();
        messagesReference = FirebaseDatabase.getInstance().getReference(Constants.NODE_MESSAGES).child(conversationId);
        recyclerView = findViewById(R.id.recyclerMessages);
        inputMessage = findViewById(R.id.inputMessage);
        adapter = new ChatAdapter(messages, senderId);
        LinearLayoutManager manager = new LinearLayoutManager(this);
        manager.setStackFromEnd(true);
        recyclerView.setLayoutManager(manager);
        recyclerView.setAdapter(adapter);
        bindReceiver();
        findViewById(R.id.buttonBack).setOnClickListener(view -> finish());
        findViewById(R.id.buttonSend).setOnClickListener(view -> sendMessage());
        listenForMessages();
    }

    /** Displays the selected chat partner's name and profile image. */
    private void bindReceiver() {
        TextView textName = findViewById(R.id.textReceiverName);
        ImageView imageReceiver = findViewById(R.id.imageReceiver);
        textName.setText(receiver.getDisplayName().isEmpty() ? receiver.getEmail() : receiver.getDisplayName());
        Bitmap bitmap = ImageUtils.decode(receiver.getProfileImage());
        if (bitmap != null) imageReceiver.setImageBitmap(bitmap);
    }

    /** Sends a real-time message and updates the required Firestore conversation document. */
    private void sendMessage() {
        String body = inputMessage.getText().toString().trim();
        if (body.isEmpty()) return;
        String messageId = messagesReference.push().getKey();
        if (messageId == null) { toast("Unable to create message ID."); return; }
        long timestamp = System.currentTimeMillis();
        ChatMessage chatMessage = new ChatMessage(messageId, conversationId, senderId, receiver.getUserId(), body, timestamp);
        messagesReference.child(messageId).setValue(chatMessage).addOnSuccessListener(unused -> {
            inputMessage.setText("");
            saveConversationDocument(body, timestamp);
        }).addOnFailureListener(error -> toast("Message failed: " + error.getMessage()));
    }

    /** Creates or updates the separate Firestore document representing this conversation. */
    private void saveConversationDocument(String lastMessage, long timestamp) {
        Map<String, Object> conversation = new HashMap<>();
        String first = senderId.compareTo(receiver.getUserId()) < 0 ? senderId : receiver.getUserId();
        String second = senderId.compareTo(receiver.getUserId()) < 0 ? receiver.getUserId() : senderId;
        conversation.put("conversationId", conversationId);
        conversation.put("participant1", first);
        conversation.put("participant2", second);
        conversation.put("lastMessage", lastMessage);
        conversation.put("lastMessageTime", timestamp);
        conversation.put("updatedAt", FieldValue.serverTimestamp());
        firestore.collection(Constants.COLLECTION_CONVERSATIONS).document(conversationId).set(conversation)
                .addOnFailureListener(error -> toast("Conversation metadata could not be saved."));
    }

    /** Listens to the Realtime Database so new messages appear immediately for both users. */
    private void listenForMessages() {
        messagesListener = messagesReference.orderByChild("timestamp").addValueEventListener(new ValueEventListener() {
            /** Rebuilds and scrolls the message list whenever Firebase changes. */
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                messages.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    ChatMessage message = child.getValue(ChatMessage.class);
                    if (message != null) messages.add(message);
                }
                adapter.notifyDataSetChanged();
                if (!messages.isEmpty()) recyclerView.scrollToPosition(messages.size() - 1);
            }
            /** Reports a Firebase read failure to the user. */
            @Override public void onCancelled(@NonNull DatabaseError error) { toast("Unable to load messages: " + error.getMessage()); }
        });
    }

    /** Creates the same deterministic conversation ID regardless of which user is the sender. */
    private String createConversationId(String userA, String userB) {
        return userA.compareTo(userB) < 0 ? userA + "_" + userB : userB + "_" + userA;
    }

    /** Removes the active Firebase listener when the chat screen is destroyed. */
    @Override protected void onDestroy() {
        super.onDestroy();
        if (messagesListener != null) messagesReference.removeEventListener(messagesListener);
    }

    /** Shows a short chat status message. */
    private void toast(String message) { Toast.makeText(this, message, Toast.LENGTH_SHORT).show(); }
}
