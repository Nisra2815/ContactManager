package com.example.contactmanager.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.contactmanager.models.Contact;
import com.example.contactmanager.models.ContactGroup;

import java.util.List;

@Dao
public interface ContactDao {

    @Insert
    long insert(Contact contact);

    @Update
    void update(Contact contact);

    @Delete
    void delete(Contact contact);

    @Query("DELETE FROM contacts")
    void deleteAll();

    @Query("SELECT * FROM contacts WHERE isBlocked = 0 ORDER BY firstName ASC")
    LiveData<List<Contact>> getAllContacts();

    @Query("SELECT * FROM contacts WHERE isBlocked = 0 ORDER BY firstName ASC")
    List<Contact> getAllContactsSync();

    @Query("SELECT * FROM contacts WHERE isFavorite = 1 AND isBlocked = 0 ORDER BY firstName ASC")
    LiveData<List<Contact>> getFavoriteContacts();

    @Query("SELECT * FROM contacts WHERE isBlocked = 1 ORDER BY firstName ASC")
    LiveData<List<Contact>> getBlockedContacts();

    @Query("SELECT * FROM contacts WHERE id = :contactId")
    LiveData<Contact> getContactById(int contactId);

    @Query("SELECT * FROM contacts WHERE " +
            "(firstName LIKE '%' || :searchQuery || '%' OR " +
            "surname LIKE '%' || :searchQuery || '%' OR " +
            "phoneNumber LIKE '%' || :searchQuery || '%' OR " +
            "email LIKE '%' || :searchQuery || '%') " +
            "AND isBlocked = 0 ORDER BY firstName ASC")
    LiveData<List<Contact>> searchContacts(String searchQuery);

    // ✅ Case-insensitive duplicate check by multiple fields
    @Query("SELECT COUNT(*) FROM contacts WHERE " +
            "LOWER(TRIM(firstName)) = LOWER(TRIM(:firstName)) OR " +
            "LOWER(TRIM(surname)) = LOWER(TRIM(:surname)) OR " +
            "LOWER(TRIM(phoneNumber)) = LOWER(TRIM(:phoneNumber)) OR " +
            "LOWER(TRIM(email)) = LOWER(TRIM(:email))")
    int countDuplicateContacts(String firstName, String surname, String phoneNumber, String email);

    // ✅ New: check duplicate by phone number only (case-insensitive)
    @Query("SELECT COUNT(*) FROM contacts WHERE LOWER(TRIM(phoneNumber)) = LOWER(TRIM(:phoneNumber))")
    int countDuplicateContactsByPhone(String phoneNumber);

    @Query("UPDATE contacts SET isFavorite = :isFavorite WHERE id = :contactId")
    void updateFavoriteStatus(int contactId, boolean isFavorite);

    @Query("UPDATE contacts SET isBlocked = :isBlocked WHERE id = :contactId")
    void updateBlockedStatus(int contactId, boolean isBlocked);

    @Query("SELECT COUNT(*) FROM contacts WHERE isBlocked = 0")
    LiveData<Integer> getContactCount();

    @Query("SELECT COUNT(*) FROM contacts WHERE isFavorite = 1 AND isBlocked = 0")
    LiveData<Integer> getFavoriteCount();

    @Query("SELECT COUNT(*) FROM contacts WHERE isBlocked = 1")
    LiveData<Integer> getBlockedCount();

    // ✅ GROUP METHODS
    @Query("SELECT * FROM contact_groups ORDER BY name ASC")
    LiveData<List<ContactGroup>> getAllGroups();

    @Insert
    void insertGroup(ContactGroup group);
}
