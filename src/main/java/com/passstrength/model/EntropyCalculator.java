package com.passstrength.model;

/**
 * Calculates Shannon entropy for a given password.
 * Formula: Entropy = log₂(charsetSize) × passwordLength
 */
public class EntropyCalculator {

    private static final int LOWERCASE_SIZE = 26;
    private static final int UPPERCASE_SIZE = 26;
    private static final int DIGITS_SIZE    = 10;
    private static final int SPECIAL_SIZE   = 32;

    /**
     * Returns the effective character set size for the given password.
     */
    public int calculateCharsetSize(String password) {
        if (password == null || password.isEmpty()) return 0;
        int size = 0;
        boolean hasLower   = false;
        boolean hasUpper   = false;
        boolean hasDigit   = false;
        boolean hasSpecial = false;

        for (char c : password.toCharArray()) {
            if (Character.isLowerCase(c))      hasLower   = true;
            else if (Character.isUpperCase(c)) hasUpper   = true;
            else if (Character.isDigit(c))     hasDigit   = true;
            else                               hasSpecial = true;
        }

        if (hasLower)   size += LOWERCASE_SIZE;
        if (hasUpper)   size += UPPERCASE_SIZE;
        if (hasDigit)   size += DIGITS_SIZE;
        if (hasSpecial) size += SPECIAL_SIZE;
        return size;
    }

    /**
     * Calculates entropy in bits.
     * @param password the password to evaluate
     * @return bits of entropy (0.0 if empty)
     */
    public double calculate(String password) {
        if (password == null || password.isEmpty()) return 0.0;
        int charsetSize = calculateCharsetSize(password);
        if (charsetSize == 0) return 0.0;
        return (Math.log(charsetSize) / Math.log(2)) * password.length();
    }

    /**
     * Returns a human-readable entropy description.
     */
    public String describeEntropy(double bits) {
        if (bits < 28)  return "very low unpredictability";
        if (bits < 36)  return "low unpredictability";
        if (bits < 60)  return "moderate unpredictability";
        if (bits < 128) return "high unpredictability";
        return "very high unpredictability";
    }
}
