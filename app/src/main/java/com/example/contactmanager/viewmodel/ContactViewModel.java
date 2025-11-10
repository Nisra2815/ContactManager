package com.example.contactmanager.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.contactmanager.models.Contact;
import com.example.contactmanager.repository.ContactRepository;

import java.util.List;
import java.util.concurrent.Future;

/**
 * ContactViewModel
 * Handles data between UI and repository for contacts.
 */
public class ContactViewModel extends AndroidViewModel {

    private final ContactRepository repository;
    private final LiveData<List<Contact>> allContacts;
    private final LiveData<List<Contact>> favoriteContacts;
    private final LiveData<List<Contact>> blockedContacts;

    public ContactViewModel(@NonNull Application application) {
        super(application);
        repository = new ContactRepository(application);
        allContacts = repository.getAllContacts();
        favoriteContacts = repository.getFavoriteContacts();
        blockedContacts = repository.getBlockedContacts();
    }

    public void insert(Contact contact, ContactRepository.OnContactInsertedListener listener) {
        repository.insert(contact, listener);
    }

    public void update(Contact contact) {
        repository.update(contact);
    }

    public void delete(Contact contact) {
        repository.delete(contact);
    }

    public void deleteAll() {
        repository.deleteAll();
    }

    public LiveData<List<Contact>> getAllContacts() {
        return allContacts;
    }

    public LiveData<List<Contact>> getFavoriteContacts() {
        return favoriteContacts;
    }

    public LiveData<List<Contact>> getBlockedContacts() {
        return blockedContacts;
    }

    public LiveData<Contact> getContactById(int contactId) {
        return repository.getContactById(contactId);
    }

    public LiveData<List<Contact>> searchContacts(String searchQuery) {
        return repository.searchContacts(searchQuery);
    }

    public void checkDuplicate(String firstName, String surname, String phoneNumber,
                               String email, ContactRepository.DuplicateCheckListener listener) {
        repository.checkDuplicate(firstName, surname, phoneNumber, email, listener);
    }

    public void checkDuplicateByPhone(String phoneNumber, ContactRepository.DuplicateCheckListener listener) {
        repository.checkDuplicateByPhone(phoneNumber, listener);
    }

    public void updateFavoriteStatus(int contactId, boolean isFavorite) {
        repository.updateFavoriteStatus(contactId, isFavorite);
    }

    public void updateBlockedStatus(int contactId, boolean isBlocked) {
        repository.updateBlockedStatus(contactId, isBlocked);
    }

    public LiveData<Integer> getContactCount() {
        return repository.getContactCount();
    }

    public LiveData<Integer> getFavoriteCount() {
        return repository.getFavoriteCount();
    }

    public LiveData<Integer> getBlockedCount() {
        return repository.getBlockedCount();
    }

    public Future<List<Contact>> getAllContactsSync() {
        return repository.getAllContactsSync();
    }
}
