package com.passstrength.model;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Generates cryptographically secure random passwords using {@link SecureRandom}.
 */
public class PasswordGenerator {

    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String DIGITS    = "0123456789";
    private static final String SPECIAL   = "!@#$%^&*()-_=+[]{}|;:,.<>?";

    private final SecureRandom random = new SecureRandom();

    /**
     * Generates a password with the given options.
     *
     * @param length       desired length (8–64)
     * @param useLowercase include lowercase letters
     * @param useUppercase include uppercase letters
     * @param useDigits    include digits
     * @param useSpecial   include special characters
     * @return the generated password, or empty string if no charset selected
     */
    public String generate(int length, boolean useLowercase, boolean useUppercase,
                           boolean useDigits, boolean useSpecial) {
        StringBuilder charset = new StringBuilder();
        List<Character> guaranteedChars = new ArrayList<>();

        if (useLowercase) {
            charset.append(LOWERCASE);
            guaranteedChars.add(LOWERCASE.charAt(random.nextInt(LOWERCASE.length())));
        }
        if (useUppercase) {
            charset.append(UPPERCASE);
            guaranteedChars.add(UPPERCASE.charAt(random.nextInt(UPPERCASE.length())));
        }
        if (useDigits) {
            charset.append(DIGITS);
            guaranteedChars.add(DIGITS.charAt(random.nextInt(DIGITS.length())));
        }
        if (useSpecial) {
            charset.append(SPECIAL);
            guaranteedChars.add(SPECIAL.charAt(random.nextInt(SPECIAL.length())));
        }

        if (charset.isEmpty()) return "";

        int effectiveLength = Math.max(length, guaranteedChars.size());
        List<Character> password = new ArrayList<>();

        // Fill guaranteed chars first
        password.addAll(guaranteedChars);

        // Fill remaining with random chars from combined charset
        String cs = charset.toString();
        while (password.size() < effectiveLength) {
            password.add(cs.charAt(random.nextInt(cs.length())));
        }

        // Shuffle to avoid predictable ordering of guaranteed chars
        Collections.shuffle(password, random);

        StringBuilder sb = new StringBuilder();
        for (char c : password) sb.append(c);
        return sb.toString();
    }

    /**
     * Generates a default strong password (16 chars, all charsets).
     */
    public String generateDefault() {
        return generate(16, true, true, true, true);
    }
}
