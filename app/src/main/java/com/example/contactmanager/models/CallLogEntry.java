package com.example.contactmanager.models;

/**
 * NEW FILE - Call Log Entry Model
 */
public class CallLogEntry {

    public static final int TYPE_INCOMING = 1;
    public static final int TYPE_OUTGOING = 2;
    public static final int TYPE_MISSED = 3;

    private String phoneNumber;
    private String contactName;
    private int callType;
    private long date;
    private long duration; // in seconds

    public CallLogEntry() {}

    public CallLogEntry(String phoneNumber, String contactName, int callType, long date, long duration) {
        this.phoneNumber = phoneNumber;
        this.contactName = contactName;
        this.callType = callType;
        this.date = date;
        this.duration = duration;
    }

    // Getters and Setters
    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getContactName() {
        return contactName;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    public int getCallType() {
        return callType;
    }

    public void setCallType(int callType) {
        this.callType = callType;
    }

    public long getDate() {
        return date;
    }

    public void setDate(long date) {
        this.date = date;
    }

    public long getDuration() {
        return duration;
    }

    public void setDuration(long duration) {
        this.duration = duration;
    }

    public String getCallTypeString() {
        switch (callType) {
            case TYPE_INCOMING:
                return "Incoming";
            case TYPE_OUTGOING:
                return "Outgoing";
            case TYPE_MISSED:
                return "Missed";
            default:
                return "Unknown";
        }
    }

    public String getDurationString() {
        if (duration < 60) {
            return duration + "s";
        } else {
            long minutes = duration / 60;
            long seconds = duration % 60;
            return minutes + "m " + seconds + "s";
        }
    }
}