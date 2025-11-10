package com.example.contactmanager.utils;

import android.content.Context;
import android.util.Log;

import com.example.contactmanager.database.ContactDatabase;
import com.example.contactmanager.models.Contact;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Type;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * UPDATED FILE - Improved error handling, removed Google Drive sync
 * Changes: Better null checks, logging, and crash prevention
 */
public class BackupManager {

    private static final String TAG = "BackupManager";
    private Context context;
    private ExecutorService executor = Executors.newSingleThreadExecutor();

    public BackupManager(Context context) {
        this.context = context;
    }

    public void backupContacts(String format, BackupCallback callback) {
        executor.execute(() -> {
            try {
                Log.d(TAG, "Starting backup process...");

                ContactDatabase database = ContactDatabase.getInstance(context);
                List<Contact> contacts = database.contactDao().getAllContactsSync();

                if (contacts == null || contacts.isEmpty()) {
                    Log.w(TAG, "No contacts to backup");
                    callback.onComplete(false);
                    return;
                }

                Log.d(TAG, "Found " + contacts.size() + " contacts to backup");

                // Create backup directory
                File backupDir = new File(context.getExternalFilesDir(null), "backups");
                if (!backupDir.exists()) {
                    boolean created = backupDir.mkdirs();
                    Log.d(TAG, "Backup directory created: " + created);
                    if (!created) {
                        Log.e(TAG, "Failed to create backup directory");
                        callback.onComplete(false);
                        return;
                    }
                }

                String fileName = "contacts_backup_" + System.currentTimeMillis();
                File backupFile;

                if ("json".equalsIgnoreCase(format)) {
                    fileName += ".json";
                    backupFile = new File(backupDir, fileName);
                    backupAsJson(contacts, backupFile);
                } else {
                    fileName += ".csv";
                    backupFile = new File(backupDir, fileName);
                    backupAsCsv(contacts, backupFile);
                }

                Log.i(TAG, "Backup created successfully: " + backupFile.getAbsolutePath());
                Log.i(TAG, "File size: " + backupFile.length() + " bytes");
                callback.onComplete(true);

            } catch (Exception e) {
                Log.e(TAG, "Backup failed with exception", e);
                callback.onComplete(false);
            }
        });
    }

    private void backupAsJson(List<Contact> contacts, File file) throws Exception {
        Log.d(TAG, "Creating JSON backup");
        Gson gson = new Gson();

        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(contacts, writer);
            writer.flush();
            Log.d(TAG, "JSON backup written successfully");
        } catch (Exception e) {
            Log.e(TAG, "Failed to write JSON backup", e);
            throw e;
        }
    }

    private void backupAsCsv(List<Contact> contacts, File file) throws Exception {
        Log.d(TAG, "Creating CSV backup");

        try (FileWriter writer = new FileWriter(file)) {
            // Write header
            writer.append("FirstName,Surname,PhoneNumber,Email,IsFavorite,IsBlocked\n");

            // Write data
            for (Contact contact : contacts) {
                writer.append(escapeCSV(contact.getFirstName())).append(",");
                writer.append(escapeCSV(contact.getSurname())).append(",");
                writer.append(escapeCSV(contact.getPhoneNumber())).append(",");
                writer.append(escapeCSV(contact.getEmail() != null ? contact.getEmail() : "")).append(",");
                writer.append(String.valueOf(contact.isFavorite())).append(",");
                writer.append(String.valueOf(contact.isBlocked())).append("\n");
            }

            writer.flush();
            Log.d(TAG, "CSV backup written successfully");
        } catch (Exception e) {
            Log.e(TAG, "Failed to write CSV backup", e);
            throw e;
        }
    }

    private String escapeCSV(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    public void restoreContacts(BackupCallback callback) {
        executor.execute(() -> {
            try {
                Log.d(TAG, "Starting restore process...");

                File backupDir = new File(context.getExternalFilesDir(null), "backups");

                if (!backupDir.exists() || !backupDir.isDirectory()) {
                    Log.e(TAG, "Backup directory does not exist");
                    callback.onComplete(false);
                    return;
                }

                // Find most recent JSON backup
                File[] files = backupDir.listFiles((dir, name) ->
                        name.startsWith("contacts_backup_") && name.endsWith(".json"));

                if (files == null || files.length == 0) {
                    Log.e(TAG, "No backup files found");
                    callback.onComplete(false);
                    return;
                }

                // Get most recent file
                File latestBackup = files[0];
                for (File file : files) {
                    if (file.lastModified() > latestBackup.lastModified()) {
                        latestBackup = file;
                    }
                }

                Log.i(TAG, "Restoring from: " + latestBackup.getAbsolutePath());
                Log.i(TAG, "File size: " + latestBackup.length() + " bytes");

                // Read JSON
                StringBuilder jsonBuilder = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(new FileReader(latestBackup))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        jsonBuilder.append(line);
                    }
                }

                String json = jsonBuilder.toString();
                Log.d(TAG, "JSON read, length: " + json.length());

                // Parse JSON
                Gson gson = new Gson();
                Type listType = new TypeToken<List<Contact>>(){}.getType();
                List<Contact> contacts = gson.fromJson(json, listType);

                if (contacts == null || contacts.isEmpty()) {
                    Log.e(TAG, "No contacts found in backup file");
                    callback.onComplete(false);
                    return;
                }

                Log.d(TAG, "Parsed " + contacts.size() + " contacts from backup");

                // Insert into database
                ContactDatabase database = ContactDatabase.getInstance(context);
                int successCount = 0;

                for (Contact contact : contacts) {
                    contact.setId(0); // Reset ID for new insertion
                    try {
                        long id = database.contactDao().insert(contact);
                        if (id > 0) {
                            successCount++;
                        }
                    } catch (Exception e) {
                        Log.w(TAG, "Failed to insert: " + contact.getFullName(), e);
                    }
                }

                Log.i(TAG, "Restored " + successCount + " out of " + contacts.size() + " contacts");
                callback.onComplete(successCount > 0);

            } catch (Exception e) {
                Log.e(TAG, "Restore failed with exception", e);
                callback.onComplete(false);
            }
        });
    }

    /**
     * ⭐ CRITICAL: Google Drive sync removed to prevent crashes
     * This method now does nothing and returns false
     */
    public void syncWithGoogleDrive(BackupCallback callback) {
        Log.w(TAG, "Google Drive sync is disabled (prevents crashes)");
        callback.onComplete(false);
    }

    public interface BackupCallback {
        void onComplete(boolean success);
    }
}