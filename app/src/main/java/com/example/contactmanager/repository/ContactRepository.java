package com.example.contactmanager.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.contactmanager.database.ContactDao;
import com.example.contactmanager.database.ContactDatabase;
import com.example.contactmanager.models.Contact;
import com.example.contactmanager.models.ContactGroup;

import java.util.List;
import java.util.concurrent.Future;

public class ContactRepository {

    private final ContactDao contactDao;
    private final LiveData<List<Contact>> allContacts;
    private final LiveData<List<Contact>> favoriteContacts;
    private final LiveData<List<Contact>> blockedContacts;

    public ContactRepository(Application application) {
        ContactDatabase database = ContactDatabase.getInstance(application);
        contactDao = database.contactDao();
        allContacts = contactDao.getAllContacts();
        favoriteContacts = contactDao.getFavoriteContacts();
        blockedContacts = contactDao.getBlockedContacts();
    }

    // --- INSERT CONTACT ---
    public void insert(Contact contact, OnContactInsertedListener listener) {
        ContactDatabase.databaseWriteExecutor.execute(() -> {
            try {
                long id = contactDao.insert(contact);
                if (listener != null) listener.onContactInserted(id);
            } catch (Exception e) {
                if (listener != null) listener.onError(e.getMessage());
            }
        });
    }

    // --- DUPLICATE CHECKS ---
    public void checkDuplicate(String firstName, String surname, String phoneNumber, String email,
                               DuplicateCheckListener listener) {
        ContactDatabase.databaseWriteExecutor.execute(() -> {
            try {
                int duplicateCount = contactDao.countDuplicateContacts(firstName, surname, phoneNumber, email);
                boolean isDuplicate = duplicateCount > 0;
                if (listener != null) listener.onDuplicateCheck(isDuplicate);
            } catch (Exception e) {
                e.printStackTrace();
                if (listener != null) listener.onDuplicateCheck(false);
            }
        });
    }

    public void checkDuplicateByPhone(String phoneNumber, DuplicateCheckListener listener) {
        ContactDatabase.databaseWriteExecutor.execute(() -> {
            try {
                int duplicateCount = contactDao.countDuplicateContactsByPhone(phoneNumber);
                boolean isDuplicate = duplicateCount > 0;
                if (listener != null) listener.onDuplicateCheck(isDuplicate);
            } catch (Exception e) {
                e.printStackTrace();
                if (listener != null) listener.onDuplicateCheck(false);
            }
        });
    }

    // --- BASIC CONTACT OPERATIONS ---
    public void update(Contact contact) {
        ContactDatabase.databaseWriteExecutor.execute(() -> contactDao.update(contact));
    }

    public void delete(Contact contact) {
        ContactDatabase.databaseWriteExecutor.execute(() -> contactDao.delete(contact));
    }

    public void deleteAll() {
        ContactDatabase.databaseWriteExecutor.execute(contactDao::deleteAll);
    }

    // --- LIVEDATA GETTERS ---
    public LiveData<List<Contact>> getAllContacts() {
        return allContacts;
    }

    public Future<List<Contact>> getAllContactsSync() {
        return ContactDatabase.databaseWriteExecutor.submit(contactDao::getAllContactsSync);
    }

    public LiveData<List<Contact>> getFavoriteContacts() {
        return favoriteContacts;
    }

    public LiveData<List<Contact>> getBlockedContacts() {
        return blockedContacts;
    }

    public LiveData<Contact> getContactById(int contactId) {
        return contactDao.getContactById(contactId);
    }

    public LiveData<List<Contact>> searchContacts(String searchQuery) {
        return contactDao.searchContacts(searchQuery);
    }

    // --- STATUS UPDATERS ---
    public void updateFavoriteStatus(int contactId, boolean isFavorite) {
        ContactDatabase.databaseWriteExecutor.execute(() ->
                contactDao.updateFavoriteStatus(contactId, isFavorite));
    }

    public void updateBlockedStatus(int contactId, boolean isBlocked) {
        ContactDatabase.databaseWriteExecutor.execute(() ->
                contactDao.updateBlockedStatus(contactId, isBlocked));
    }

    // --- COUNTS ---
    public LiveData<Integer> getContactCount() {
        return contactDao.getContactCount();
    }

    public LiveData<Integer> getFavoriteCount() {
        return contactDao.getFavoriteCount();
    }

    public LiveData<Integer> getBlockedCount() {
        return contactDao.getBlockedCount();
    }

    // --- GROUP METHODS ---
    public LiveData<List<ContactGroup>> getAllGroups() {
        return contactDao.getAllGroups();
    }

    public void insertGroup(ContactGroup group) {
        ContactDatabase.databaseWriteExecutor.execute(() -> contactDao.insertGroup(group));
    }

    // --- CALLBACKS ---
    public interface OnContactInsertedListener {
        void onContactInserted(long id);
        void onError(String error);
    }

    public interface DuplicateCheckListener {
        void onDuplicateCheck(boolean isDuplicate);
    }
}
