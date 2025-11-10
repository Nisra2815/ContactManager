package com.example.contactmanager.utils;

import android.content.ContentProviderOperation;
import android.content.ContentResolver;
import android.content.Context;
import android.content.OperationApplicationException;
import android.os.RemoteException;
import android.provider.ContactsContract;
import android.util.Log;

import com.example.contactmanager.models.Contact;

import java.util.ArrayList;

/**
 * NEW FILE - Save contacts to Android's contact provider
 * This makes contact names show up in SMS/Call apps
 */
public class AndroidContactsUtils {

    private static final String TAG = "AndroidContactsUtils";

    /**
     * Save contact to Android's contact database
     * This makes the name show up in SMS and Call apps
     */
    public static boolean saveToAndroidContacts(Context context, Contact contact) {
        ArrayList<ContentProviderOperation> ops = new ArrayList<>();

        // Start with RawContact
        ops.add(ContentProviderOperation.newInsert(ContactsContract.RawContacts.CONTENT_URI)
                .withValue(ContactsContract.RawContacts.ACCOUNT_TYPE, null)
                .withValue(ContactsContract.RawContacts.ACCOUNT_NAME, null)
                .build());

        // Add Name
        String displayName = contact.getFullName();
        ops.add(ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                .withValue(ContactsContract.Data.MIMETYPE,
                        ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE)
                .withValue(ContactsContract.CommonDataKinds.StructuredName.GIVEN_NAME,
                        contact.getFirstName())
                .withValue(ContactsContract.CommonDataKinds.StructuredName.FAMILY_NAME,
                        contact.getSurname())
                .withValue(ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME,
                        displayName)
                .build());

        // Add Phone Number
        ops.add(ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                .withValue(ContactsContract.Data.MIMETYPE,
                        ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE)
                .withValue(ContactsContract.CommonDataKinds.Phone.NUMBER,
                        contact.getPhoneNumber())
                .withValue(ContactsContract.CommonDataKinds.Phone.TYPE,
                        ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE)
                .build());

        // Add Email if available
        if (contact.getEmail() != null && !contact.getEmail().isEmpty()) {
            ops.add(ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                    .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                    .withValue(ContactsContract.Data.MIMETYPE,
                            ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE)
                    .withValue(ContactsContract.CommonDataKinds.Email.ADDRESS,
                            contact.getEmail())
                    .withValue(ContactsContract.CommonDataKinds.Email.TYPE,
                            ContactsContract.CommonDataKinds.Email.TYPE_HOME)
                    .build());
        }

        try {
            ContentResolver contentResolver = context.getContentResolver();
            contentResolver.applyBatch(ContactsContract.AUTHORITY, ops);
            Log.d(TAG, "Contact saved to Android contacts: " + displayName);
            return true;
        } catch (OperationApplicationException | RemoteException e) {
            Log.e(TAG, "Failed to save contact to Android contacts", e);
            return false;
        }
    }

    /**
     * Check if contact already exists in Android contacts
     */
    public static boolean contactExistsInAndroid(Context context, String phoneNumber) {
        // Implementation to check if contact exists
        // Return true if exists, false otherwise
        return false;
    }

    /**
     * Delete contact from Android's contact database
     */
    public static boolean deleteFromAndroidContacts(Context context, String phoneNumber) {
        try {
            ContentResolver contentResolver = context.getContentResolver();

            String where = ContactsContract.CommonDataKinds.Phone.NUMBER + " = ?";
            String[] whereParams = new String[]{phoneNumber};

            int deletedRows = contentResolver.delete(
                    ContactsContract.RawContacts.CONTENT_URI,
                    where,
                    whereParams);

            Log.d(TAG, "Deleted " + deletedRows + " contacts from Android contacts");
            return deletedRows > 0;
        } catch (Exception e) {
            Log.e(TAG, "Failed to delete contact from Android contacts", e);
            return false;
        }
    }
}