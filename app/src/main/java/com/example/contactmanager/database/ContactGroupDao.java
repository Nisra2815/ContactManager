package com.example.contactmanager.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.contactmanager.models.ContactGroup;

import java.util.List;

/**
 * NEW FILE - DAO for Contact Groups
 */
@Dao
public interface ContactGroupDao {

    @Insert
    long insert(ContactGroup group);

    @Update
    void update(ContactGroup group);

    @Delete
    void delete(ContactGroup group);

    @Query("SELECT * FROM contact_groups ORDER BY name ASC")
    LiveData<List<ContactGroup>> getAllGroups();

    @Query("SELECT * FROM contact_groups ORDER BY name ASC")
    List<ContactGroup> getAllGroupsSync();

    @Query("SELECT * FROM contact_groups WHERE id = :groupId")
    LiveData<ContactGroup> getGroupById(int groupId);

    @Query("SELECT * FROM contact_groups WHERE id = :groupId")
    ContactGroup getGroupByIdSync(int groupId);

    @Query("DELETE FROM contact_groups")
    void deleteAll();

    @Query("SELECT COUNT(*) FROM contact_groups")
    LiveData<Integer> getGroupCount();

    // Update contact count for a group
    @Query("UPDATE contact_groups SET contactCount = (SELECT COUNT(*) FROM contacts WHERE groupId = :groupId) WHERE id = :groupId")
    void updateGroupContactCount(int groupId);
}