package com.example.contactmanager.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * UPDATED FILE - Added groupId field for contact groups
 */
@Entity(tableName = "contacts")
public class Contact {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private String firstName;
    private String surname;
    private String phoneNumber;
    private String email;
    private String imagePath;
    private boolean isFavorite;
    private boolean isBlocked;
    private long createdAt;
    private long updatedAt;

    // NEW FIELD - Group ID
    private int groupId; // Foreign key to ContactGroup

    // Constructors
    public Contact() {
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.isFavorite = false;
        this.isBlocked = false;
        this.groupId = 0; // 0 means no group
    }

    public Contact(String firstName, String surname, String phoneNumber, String email, String imagePath) {
        this.firstName = firstName;
        this.surname = surname;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.imagePath = imagePath;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.isFavorite = false;
        this.isBlocked = false;
        this.groupId = 0;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
        this.updatedAt = System.currentTimeMillis();
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
        this.updatedAt = System.currentTimeMillis();
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.updatedAt = System.currentTimeMillis();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.updatedAt = System.currentTimeMillis();
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
        this.updatedAt = System.currentTimeMillis();
    }

    public boolean isFavorite() {
        return isFavorite;
    }

    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
        this.updatedAt = System.currentTimeMillis();
    }

    public boolean isBlocked() {
        return isBlocked;
    }

    public void setBlocked(boolean blocked) {
        isBlocked = blocked;
        this.updatedAt = System.currentTimeMillis();
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    // NEW GETTER/SETTER
    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
        this.updatedAt = System.currentTimeMillis();
    }

    // Helper methods
    public String getFullName() {
        if (surname == null || surname.isEmpty()) {
            return firstName;
        }
        return firstName + " " + surname;
    }

    public String getInitials() {
        String initials = "";
        if (firstName != null && !firstName.isEmpty()) {
            initials += firstName.charAt(0);
        }
        if (surname != null && !surname.isEmpty()) {
            initials += surname.charAt(0);
        }
        return initials.toUpperCase();
    }

    @Override
    public String toString() {
        return "Contact{" +
                "id=" + id +
                ", firstName='" + firstName + '\'' +
                ", surname='" + surname + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", email='" + email + '\'' +
                ", groupId=" + groupId +
                ", isFavorite=" + isFavorite +
                ", isBlocked=" + isBlocked +
                '}';
    }
}