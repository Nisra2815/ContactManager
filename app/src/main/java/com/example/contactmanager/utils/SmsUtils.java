package com.example.contactmanager.utils;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;

import com.example.contactmanager.models.SmsEntry;

import java.util.ArrayList;
import java.util.List;

/**
 * NEW FILE - Utility class for reading SMS messages
 */
public class SmsUtils {

    private static final String TAG = "SmsUtils";
    private static final Uri SMS_URI = Uri.parse("content://sms");

    /**
     * Get recent SMS messages for a specific phone number
     */
    public static List<SmsEntry> getSmsForNumber(Context context, String phoneNumber, int limit) {
        List<SmsEntry> smsList = new ArrayList<>();

        if (phoneNumber == null || phoneNumber.isEmpty()) {
            return smsList;
        }

        String cleanNumber = phoneNumber.replaceAll("[^0-9+]", "");

        String[] projection = new String[]{
                "_id",
                "address",
                "body",
                "type",
                "date"
        };

        String selection = "address = ?";
        String[] selectionArgs = new String[]{cleanNumber};
        String sortOrder = "date DESC";

        try (Cursor cursor = context.getContentResolver().query(
                SMS_URI,
                projection,
                selection,
                selectionArgs,
                sortOrder)) {

            if (cursor != null) {
                int count = 0;
                while (cursor.moveToNext() && count < limit) {
                    String address = cursor.getString(cursor.getColumnIndexOrThrow("address"));
                    String body = cursor.getString(cursor.getColumnIndexOrThrow("body"));
                    int type = cursor.getInt(cursor.getColumnIndexOrThrow("type"));
                    long date = cursor.getLong(cursor.getColumnIndexOrThrow("date"));

                    SmsEntry entry = new SmsEntry(address, null, body, type, date);
                    smsList.add(entry);
                    count++;
                }
            }
        } catch (SecurityException e) {
            Log.e(TAG, "Permission denied to read SMS", e);
        } catch (Exception e) {
            Log.e(TAG, "Error reading SMS", e);
        }

        return smsList;
    }

    /**
     * Get last SMS message for a phone number
     */
    public static SmsEntry getLastSms(Context context, String phoneNumber) {
        List<SmsEntry> smsList = getSmsForNumber(context, phoneNumber, 1);
        return smsList.isEmpty() ? null : smsList.get(0);
    }

    /**
     * Get SMS count for a phone number
     */
    public static int getSmsCount(Context context, String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            return 0;
        }

        String cleanNumber = phoneNumber.replaceAll("[^0-9+]", "");
        String selection = "address = ?";
        String[] selectionArgs = new String[]{cleanNumber};

        try (Cursor cursor = context.getContentResolver().query(
                SMS_URI,
                new String[]{"_id"},
                selection,
                selectionArgs,
                null)) {

            return cursor != null ? cursor.getCount() : 0;
        } catch (Exception e) {
            Log.e(TAG, "Error getting SMS count", e);
            return 0;
        }
    }
}