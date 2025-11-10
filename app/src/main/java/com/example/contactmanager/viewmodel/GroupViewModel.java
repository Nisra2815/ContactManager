package com.example.contactmanager.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.contactmanager.models.ContactGroup;
import com.example.contactmanager.repository.ContactRepository;

import java.util.List;

public class GroupViewModel extends AndroidViewModel {

    private final ContactRepository repository;
    private final LiveData<List<ContactGroup>> allGroups;

    public GroupViewModel(@NonNull Application application) {
        super(application);
        repository = new ContactRepository(application);
        allGroups = repository.getAllGroups();
    }

    public LiveData<List<ContactGroup>> getAllGroups() {
        return allGroups;
    }

    public void insert(ContactGroup group) {
        repository.insertGroup(group);
    }
}
