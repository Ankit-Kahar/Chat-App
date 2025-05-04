package com.av.avmessenger;

public class msgModelclass {
    private String messageId; // Unique ID for each message
    private String message;    // Content of the message
    private String senderid;   // ID of the user who sent the message
    private String receiverid; // ID of the user who receives the message
    private long timestamp;    // Optional: timestamp of when the message was sent

    // Constructor
    public msgModelclass() {
        // Default constructor required for calls to DataSnapshot.getValue(msgModelclass.class)
    }

    public msgModelclass(String messageId, String message, String senderid, String receiverid, long timestamp) {
        this.messageId = messageId;
        this.message = message;
        this.senderid = senderid;
        this.receiverid = receiverid;
        this.timestamp = timestamp;
    }

    // Getter methods
    public String getMessageId() {
        return messageId;
    }

    public String getMessage() {
        return message;
    }

    public String getSenderid() {
        return senderid;
    }

    public String getReceiverid() { // Getter for receiver ID
        return receiverid;
    }

    public long getTimestamp() {
        return timestamp;
    }

    // Optionally, you can add setter methods if you need to modify the fields after object creation
    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setSenderid(String senderid) {
        this.senderid = senderid;
    }

    public void setReceiverid(String receiverid) {
        this.receiverid = receiverid;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
