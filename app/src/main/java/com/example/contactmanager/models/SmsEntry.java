package com.example.contactmanager.models;

/**
 * NEW FILE - SMS Entry Model
 */
public class SmsEntry {

    public static final int TYPE_INBOX = 1;
    public static final int TYPE_SENT = 2;

    private String address; // Phone number
    private String contactName;
    private String body;
    private int type;
    private long date;

    public SmsEntry() {}

    public SmsEntry(String address, String contactName, String body, int type, long date) {
        this.address = address;
        this.contactName = contactName;
        this.body = body;
        this.type = type;
        this.date = date;
    }

    // Getters and Setters
    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getContactName() {
        return contactName;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public long getDate() {
        return date;
    }

    public void setDate(long date) {
        this.date = date;
    }

    public String getTypeString() {
        return type == TYPE_INBOX ? "Received" : "Sent";
    }
}