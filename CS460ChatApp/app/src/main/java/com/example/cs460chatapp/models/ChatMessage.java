package com.example.cs460chatapp.models;

/** Represents one real-time chat message. */
public class ChatMessage {
    private String messageId;
    private String conversationId;
    private String senderId;
    private String receiverId;
    private String message;
    private long timestamp;

    /** Required empty constructor for Firebase Realtime Database. */
    public ChatMessage() { }

    /** Creates a complete chat message object. */
    public ChatMessage(String messageId, String conversationId, String senderId, String receiverId, String message, long timestamp) {
        this.messageId = messageId;
        this.conversationId = conversationId;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.message = message;
        this.timestamp = timestamp;
    }

    /** Returns the message ID. */
    public String getMessageId() { return messageId; }
    /** Sets the message ID. */
    public void setMessageId(String messageId) { this.messageId = messageId; }
    /** Returns the conversation ID. */
    public String getConversationId() { return conversationId; }
    /** Sets the conversation ID. */
    public void setConversationId(String conversationId) { this.conversationId = conversationId; }
    /** Returns the sender UID. */
    public String getSenderId() { return senderId; }
    /** Sets the sender UID. */
    public void setSenderId(String senderId) { this.senderId = senderId; }
    /** Returns the receiver UID. */
    public String getReceiverId() { return receiverId; }
    /** Sets the receiver UID. */
    public void setReceiverId(String receiverId) { this.receiverId = receiverId; }
    /** Returns the message body. */
    public String getMessage() { return message; }
    /** Sets the message body. */
    public void setMessage(String message) { this.message = message; }
    /** Returns the Unix timestamp in milliseconds. */
    public long getTimestamp() { return timestamp; }
    /** Sets the Unix timestamp in milliseconds. */
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
