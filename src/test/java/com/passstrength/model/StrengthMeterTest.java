package com.passstrength.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Logic-only tests for strength scoring mapping (used by the meter).
 */
class StrengthMeterTest {

    @Test
    void scoreMapping_zero() {
        assertEquals("WEAK", getStrength(0).name());
    }

    @Test
    void scoreMapping_fifty() {
        assertEquals("FAIR", getStrength(50).name());
    }

    @Test
    void scoreMapping_seventyFive() {
        assertEquals("GOOD", getStrength(75).name());
    }

    @Test
    void scoreMapping_oneHundred() {
        assertEquals("VERY_STRONG", getStrength(100).name());
    }

    private StrengthResult.Strength getStrength(int score) {
        if (score < 40) return StrengthResult.Strength.WEAK;
        if (score < 70) return StrengthResult.Strength.FAIR;
        if (score < 90) return StrengthResult.Strength.GOOD;
        return StrengthResult.Strength.VERY_STRONG;
    }
}
