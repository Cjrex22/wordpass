package com.passstrength.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PatternDetectorTest {

    private PatternDetector detector;

    @BeforeEach
    void setUp() { detector = new PatternDetector(); }

    @Test
    void detectsKeyboardWalkQwerty() {
        assertTrue(detector.hasKeyboardWalk("qwerty123"));
    }

    @Test
    void detectsKeyboardWalkAsdf() {
        assertTrue(detector.hasKeyboardWalk("mypassasdf!"));
    }

    @Test
    void noKeyboardWalkInStrongPassword() {
        assertFalse(detector.hasKeyboardWalk("X7!mKp#2nQ"));
    }

    @Test
    void detectsRepetition_tripleChar() {
        assertTrue(detector.hasRepetition("aaabc"));
    }

    @Test
    void noRepetitionForTwoIdentical() {
        assertFalse(detector.hasRepetition("aabcd"));
    }

    @Test
    void detectsSequentialNumbers() {
        assertTrue(detector.hasSequentialNumbers("pass123!"));
    }

    @Test
    void detectsReverseSequential() {
        assertTrue(detector.hasSequentialNumbers("pass987!"));
    }

    @Test
    void noSequentialForSingleDigit() {
        assertFalse(detector.hasSequentialNumbers("pass5word"));
    }

    @Test
    void detectReturnsMultipleWarnings() {
        var warnings = detector.detect("aaaqwerty123");
        assertFalse(warnings.isEmpty());
    }

    @Test
    void detectReturnsEmptyForCleanPassword() {
        var warnings = detector.detect("X7!mKp#2nQ");
        assertTrue(warnings.isEmpty());
    }
}
