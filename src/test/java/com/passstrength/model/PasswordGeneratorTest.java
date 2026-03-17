package com.passstrength.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordGeneratorTest {

    private PasswordGenerator gen;

    @BeforeEach
    void setUp() { gen = new PasswordGenerator(); }

    @Test
    void generateDefaultLength() {
        String pw = gen.generateDefault();
        assertEquals(16, pw.length());
    }

    @Test
    void generateCustomLength() {
        String pw = gen.generate(24, true, true, true, true);
        assertEquals(24, pw.length());
    }

    @Test
    void generateContainsUppercase() {
        String pw = gen.generate(20, false, true, false, false);
        assertTrue(pw.chars().anyMatch(Character::isUpperCase));
    }

    @Test
    void generateContainsDigit() {
        String pw = gen.generate(20, false, false, true, false);
        assertTrue(pw.chars().anyMatch(Character::isDigit));
    }

    @Test
    void generateAllTypes_hasAllTypes() {
        String pw = gen.generate(20, true, true, true, true);
        assertTrue(pw.chars().anyMatch(Character::isLowerCase), "Must have lowercase");
        assertTrue(pw.chars().anyMatch(Character::isUpperCase), "Must have uppercase");
        assertTrue(pw.chars().anyMatch(Character::isDigit),     "Must have digit");
        assertTrue(pw.chars().anyMatch(c -> "!@#$%^&*()-_=+[]{}|;:,.<>?".indexOf(c) >= 0),
                   "Must have special char");
    }

    @Test
    void generateNoCharset_returnsEmpty() {
        String pw = gen.generate(12, false, false, false, false);
        assertEquals("", pw);
    }

    @Test
    void generateIsDeterministicallyRandom() {
        // Two calls should almost certainly produce different passwords
        String pw1 = gen.generateDefault();
        String pw2 = gen.generateDefault();
        // This could theoretically fail but probability is astronomically low
        assertNotEquals(pw1, pw2, "Two generated passwords should differ (SecureRandom)");
    }
}
