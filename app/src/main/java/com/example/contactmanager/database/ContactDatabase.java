package com.example.contactmanager.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.contactmanager.models.Contact;
import com.example.contactmanager.models.ContactGroup;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * UPDATED FILE - Added ContactGroup entity and migration
 */
@Database(entities = {Contact.class, ContactGroup.class}, version = 2, exportSchema = false)
public abstract class ContactDatabase extends RoomDatabase {

    public abstract ContactDao contactDao();

    public abstract ContactGroupDao contactGroupDao(); // NEW

    private static volatile ContactDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    // Migration from version 1 to 2
    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            // Add groupId column to contacts table
            database.execSQL("ALTER TABLE contacts ADD COLUMN groupId INTEGER NOT NULL DEFAULT 0");

            // Create contact_groups table
            database.execSQL("CREATE TABLE IF NOT EXISTS contact_groups (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "name TEXT, " +
                    "description TEXT, " +
                    "color INTEGER NOT NULL, " +
                    "createdAt INTEGER NOT NULL, " +
                    "contactCount INTEGER NOT NULL)");
        }
    };

    // C:\Users\Yunus Malik\AndroidStudioProjects\ContactManager\app\src\main\java\com\example\contactmanager\database\ContactDatabase.java

    public static ContactDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (ContactDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    ContactDatabase.class,
                                    "contact_database"
                            )
                            .addMigrations(MIGRATION_1_2) // FIX: Changed to addMigrations
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
