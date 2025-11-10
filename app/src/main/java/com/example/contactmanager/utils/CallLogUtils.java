package com.example.contactmanager.utils;

import android.content.Context;
import android.database.Cursor;
import android.provider.CallLog;
import android.util.Log;

import com.example.contactmanager.models.CallLogEntry;

import java.util.ArrayList;
import java.util.List;

/**
 * NEW FILE - Utility class for reading call logs
 */
public class CallLogUtils {

    private static final String TAG = "CallLogUtils";

    /**
     * Get recent call logs for a specific phone number
     */
    public static List<CallLogEntry> getCallLogsForNumber(Context context, String phoneNumber, int limit) {
        List<CallLogEntry> callLogs = new ArrayList<>();

        if (phoneNumber == null || phoneNumber.isEmpty()) {
            return callLogs;
        }

        // Clean phone number (remove spaces, dashes, etc.)
        String cleanNumber = phoneNumber.replaceAll("[^0-9+]", "");

        String[] projection = new String[]{
                CallLog.Calls.NUMBER,
                CallLog.Calls.TYPE,
                CallLog.Calls.DATE,
                CallLog.Calls.DURATION
        };

        String selection = CallLog.Calls.NUMBER + " = ?";
        String[] selectionArgs = new String[]{cleanNumber};
        String sortOrder = CallLog.Calls.DATE + " DESC";

        try (Cursor cursor = context.getContentResolver().query(
                CallLog.Calls.CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                sortOrder)) {

            if (cursor != null) {
                int count = 0;
                while (cursor.moveToNext() && count < limit) {
                    String number = cursor.getString(cursor.getColumnIndexOrThrow(CallLog.Calls.NUMBER));
                    int type = cursor.getInt(cursor.getColumnIndexOrThrow(CallLog.Calls.TYPE));
                    long date = cursor.getLong(cursor.getColumnIndexOrThrow(CallLog.Calls.DATE));
                    long duration = cursor.getLong(cursor.getColumnIndexOrThrow(CallLog.Calls.DURATION));

                    CallLogEntry entry = new CallLogEntry(number, null, type, date, duration);
                    callLogs.add(entry);
                    count++;
                }
            }
        } catch (SecurityException e) {
            Log.e(TAG, "Permission denied to read call logs", e);
        } catch (Exception e) {
            Log.e(TAG, "Error reading call logs", e);
        }

        return callLogs;
    }

    /**
     * Get all recent call logs
     */
    public static List<CallLogEntry> getAllRecentCallLogs(Context context, int limit) {
        List<CallLogEntry> callLogs = new ArrayList<>();

        String[] projection = new String[]{
                CallLog.Calls.NUMBER,
                CallLog.Calls.TYPE,
                CallLog.Calls.DATE,
                CallLog.Calls.DURATION
        };

        String sortOrder = CallLog.Calls.DATE + " DESC";

        try (Cursor cursor = context.getContentResolver().query(
                CallLog.Calls.CONTENT_URI,
                projection,
                null,
                null,
                sortOrder)) {

            if (cursor != null) {
                int count = 0;
                while (cursor.moveToNext() && count < limit) {
                    String number = cursor.getString(cursor.getColumnIndexOrThrow(CallLog.Calls.NUMBER));
                    int type = cursor.getInt(cursor.getColumnIndexOrThrow(CallLog.Calls.TYPE));
                    long date = cursor.getLong(cursor.getColumnIndexOrThrow(CallLog.Calls.DATE));
                    long duration = cursor.getLong(cursor.getColumnIndexOrThrow(CallLog.Calls.DURATION));

                    CallLogEntry entry = new CallLogEntry(number, null, type, date, duration);
                    callLogs.add(entry);
                    count++;
                }
            }
        } catch (SecurityException e) {
            Log.e(TAG, "Permission denied to read call logs", e);
        } catch (Exception e) {
            Log.e(TAG, "Error reading call logs", e);
        }

        return callLogs;
    }

    /**
     * Get last call date for a phone number
     */
    public static long getLastCallDate(Context context, String phoneNumber) {
        List<CallLogEntry> logs = getCallLogsForNumber(context, phoneNumber, 1);
        return logs.isEmpty() ? 0 : logs.get(0).getDate();
    }

    /**
     * Get call count for a phone number
     */
    public static int getCallCount(Context context, String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            return 0;
        }

        String cleanNumber = phoneNumber.replaceAll("[^0-9+]", "");
        String selection = CallLog.Calls.NUMBER + " = ?";
        String[] selectionArgs = new String[]{cleanNumber};

        try (Cursor cursor = context.getContentResolver().query(
                CallLog.Calls.CONTENT_URI,
                new String[]{CallLog.Calls._ID},
                selection,
                selectionArgs,
                null)) {

            return cursor != null ? cursor.getCount() : 0;
        } catch (Exception e) {
            Log.e(TAG, "Error getting call count", e);
            return 0;
        }
    }
}