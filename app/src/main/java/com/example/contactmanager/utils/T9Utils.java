package com.example.contactmanager.utils;

import com.example.contactmanager.models.Contact;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * NEW FILE - T9 (Text on 9 keys) search utility
 */
public class T9Utils {

    // T9 keypad mapping
    private static final Map<Character, String> CHAR_TO_DIGIT = new HashMap<>();
    private static final Map<Character, Character> DIGIT_MAP = new HashMap<>();

    static {
        // Initialize T9 mapping
        String[] t9Keys = {"", "", "ABC", "DEF", "GHI", "JKL", "MNO", "PQRS", "TUV", "WXYZ"};

        for (int i = 0; i < t9Keys.length; i++) {
            String chars = t9Keys[i];
            for (char c : chars.toCharArray()) {
                CHAR_TO_DIGIT.put(c, String.valueOf(i));
                CHAR_TO_DIGIT.put(Character.toLowerCase(c), String.valueOf(i));
                DIGIT_MAP.put(c, (char) ('0' + i));
                DIGIT_MAP.put(Character.toLowerCase(c), (char) ('0' + i));
            }
        }
    }

    /**
     * Convert text to T9 digits
     * Example: "John" -> "5646"
     */
    public static String textToT9(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }

        StringBuilder t9 = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (DIGIT_MAP.containsKey(c)) {
                t9.append(DIGIT_MAP.get(c));
            } else if (Character.isDigit(c)) {
                t9.append(c);
            }
        }
        return t9.toString();
    }

    /**
     * Check if a contact matches T9 search query
     */
    public static boolean matchesT9(Contact contact, String t9Query) {
        if (t9Query == null || t9Query.isEmpty()) {
            return true;
        }

        // Check name match
        String nameT9 = textToT9(contact.getFullName());
        if (nameT9.contains(t9Query)) {
            return true;
        }

        // Check phone number match
        String phone = contact.getPhoneNumber().replaceAll("[^0-9]", "");
        if (phone.contains(t9Query)) {
            return true;
        }

        return false;
    }

    /**
     * Filter contacts by T9 query
     */
    public static List<Contact> filterByT9(List<Contact> contacts, String t9Query) {
        List<Contact> filtered = new ArrayList<>();

        if (t9Query == null || t9Query.isEmpty()) {
            return contacts;
        }

        for (Contact contact : contacts) {
            if (matchesT9(contact, t9Query)) {
                filtered.add(contact);
            }
        }

        return filtered;
    }

    /**
     * Get T9 digits for a character
     */
    public static String getT9Digit(char c) {
        return CHAR_TO_DIGIT.getOrDefault(Character.toUpperCase(c), "");
    }

    /**
     * Get possible letters for a T9 digit
     */
    public static String getLettersForDigit(char digit) {
        String[] t9Keys = {"", "", "ABC", "DEF", "GHI", "JKL", "MNO", "PQRS", "TUV", "WXYZ"};

        if (digit >= '0' && digit <= '9') {
            int index = digit - '0';
            if (index >= 0 && index < t9Keys.length) {
                return t9Keys[index];
            }
        }
        return "";
    }

    /**
     * Highlight matched portion in contact name
     */
    public static String getMatchHighlight(Contact contact, String t9Query) {
        if (t9Query == null || t9Query.isEmpty()) {
            return contact.getFullName();
        }

        String name = contact.getFullName();
        String nameT9 = textToT9(name);

        int index = nameT9.indexOf(t9Query);
        if (index >= 0) {
            int endIndex = Math.min(index + t9Query.length(), name.length());
            return name.substring(0, index) +
                    "[" + name.substring(index, endIndex) + "]" +
                    name.substring(endIndex);
        }

        return name;
    }
}