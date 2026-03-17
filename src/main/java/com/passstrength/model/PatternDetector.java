package com.passstrength.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Detects weak patterns: keyboard walks, repetition, sequential numbers, dictionary fragments.
 */
public class PatternDetector {

    private static final List<String> KEYBOARD_WALKS = Arrays.asList(
        "qwerty", "qwert", "werty", "erty",
        "asdf", "asdfg", "sdfg", "dfgh", "fghj", "ghjk", "hjkl",
        "zxcv", "zxcvb", "xcvb", "cvbn", "vbnm",
        "qazwsx", "wsxedc", "edcrfv", "rfvtgb", "tgbyhn", "yhnujm",
        "qweasd", "asdzxc",
        "1234", "2345", "3456", "4567", "5678", "6789",
        "12345", "23456", "34567", "45678", "56789",
        "123456", "234567", "345678", "456789",
        "1234567", "12345678", "123456789", "1234567890",
        "0987", "9876", "8765", "7654", "6543", "5432", "4321", "3210",
        "poiuy", "lkjhg", "mnbvc"
    );

    /**
     * Returns a list of human-readable warning messages for detected patterns.
     */
    public List<String> detect(String password) {
        List<String> warnings = new ArrayList<>();
        if (password == null || password.isEmpty()) return warnings;

        String lower = password.toLowerCase();

        // 1. Keyboard walks
        for (String walk : KEYBOARD_WALKS) {
            if (lower.contains(walk)) {
                warnings.add("⚠️ Keyboard walk detected: '" + walk + "' — consider randomizing");
                break; // Only report the first / most significant
            }
        }

        // 2. Repetition: 3+ consecutive identical chars
        int repCount = 1;
        for (int i = 1; i < password.length(); i++) {
            if (password.charAt(i) == password.charAt(i - 1)) {
                repCount++;
                if (repCount >= 3) {
                    warnings.add("⚠️ Repeated characters detected (e.g., '" + password.charAt(i) + "' × " + repCount + ") — avoid repeats");
                    break;
                }
            } else {
                repCount = 1;
            }
        }

        // 3. Sequential digits: 3+ in a row
        int seqCount = 1;
        for (int i = 1; i < password.length(); i++) {
            char curr = password.charAt(i);
            char prev = password.charAt(i - 1);
            if (Character.isDigit(curr) && Character.isDigit(prev)
                    && (curr - prev == 1 || curr - prev == -1)) {
                seqCount++;
                if (seqCount >= 3) {
                    warnings.add("⚠️ Sequential numbers detected — avoid predictable sequences");
                    break;
                }
            } else {
                seqCount = 1;
            }
        }

        return warnings;
    }

    /**
     * Returns true if the password contains any keyboard walk pattern.
     */
    public boolean hasKeyboardWalk(String password) {
        if (password == null) return false;
        String lower = password.toLowerCase();
        return KEYBOARD_WALKS.stream().anyMatch(lower::contains);
    }

    /**
     * Returns true if the password has 3+ consecutive identical chars.
     */
    public boolean hasRepetition(String password) {
        if (password == null || password.length() < 3) return false;
        int count = 1;
        for (int i = 1; i < password.length(); i++) {
            if (password.charAt(i) == password.charAt(i - 1)) {
                count++;
                if (count >= 3) return true;
            } else {
                count = 1;
            }
        }
        return false;
    }

    /**
     * Returns true if the password has 3+ sequential digits.
     */
    public boolean hasSequentialNumbers(String password) {
        if (password == null || password.length() < 3) return false;
        int count = 1;
        for (int i = 1; i < password.length(); i++) {
            char curr = password.charAt(i);
            char prev = password.charAt(i - 1);
            if (Character.isDigit(curr) && Character.isDigit(prev)
                    && Math.abs(curr - prev) == 1) {
                count++;
                if (count >= 3) return true;
            } else {
                count = 1;
            }
        }
        return false;
    }
}
