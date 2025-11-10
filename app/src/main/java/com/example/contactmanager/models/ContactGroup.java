package com.example.contactmanager.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * NEW FILE - Contact Group Model for organizing contacts
 */
@Entity(tableName = "contact_groups")
public class ContactGroup {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String name;
    private String description;
    private int color; // Color for visual distinction
    private long createdAt;
    private int contactCount; // Number of contacts in this group

    public ContactGroup() {
        this.createdAt = System.currentTimeMillis();
        this.contactCount = 0;
    }

    public ContactGroup(String name, String description, int color) {
        this.name = name;
        this.description = description;
        this.color = color;
        this.createdAt = System.currentTimeMillis();
        this.contactCount = 0;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        this.color = color;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public int getContactCount() {
        return contactCount;
    }

    public void setContactCount(int contactCount) {
        this.contactCount = contactCount;
    }

    @Override
    public String toString() {
        return name; // For Spinner display
    }
}