package com.passstrength.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EntropyCalculatorTest {

    private EntropyCalculator calc;

    @BeforeEach
    void setUp() { calc = new EntropyCalculator(); }

    @Test
    void emptyPassword_zeroEntropy() {
        assertEquals(0.0, calc.calculate(""), 0.001);
    }

    @Test
    void nullPassword_zeroEntropy() {
        assertEquals(0.0, calc.calculate(null), 0.001);
    }

    @Test
    void lowercaseOnly_charsetIs26() {
        assertEquals(26, calc.calculateCharsetSize("abc"));
    }

    @Test
    void allCharTypes_charsetIs94() {
        assertEquals(94, calc.calculateCharsetSize("Abc1!"));
    }

    @Test
    void entropy_increasesWithLength() {
        double e8  = calc.calculate("abcdefgh");       // 8 lowercase
        double e16 = calc.calculate("abcdefghijklmnop"); // 16 lowercase
        assertTrue(e16 > e8, "Longer password should have higher entropy");
        assertEquals(e8 * 2, e16, 0.001);
    }

    @Test
    void entropy_increasesWithCharset() {
        double lower  = calc.calculate("aaaa");  // lowercase only
        double mixed  = calc.calculate("aA1!");  // all types, same length
        assertTrue(mixed > lower, "Wider charset should produce higher entropy");
    }

    @Test
    void describeEntropy_veryLow() {
        assertEquals("very low unpredictability", calc.describeEntropy(10));
    }

    @Test
    void describeEntropy_veryHigh() {
        assertEquals("very high unpredictability", calc.describeEntropy(200));
    }
}
