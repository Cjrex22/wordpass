package com.passstrength.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CriteriaCheckerTest {

    private StrengthAnalyzer analyzer;

    @BeforeEach
    void setUp() {
        PasswordPolicy policy = new PasswordPolicy();
        CommonPasswordChecker checker = new CommonPasswordChecker();
        analyzer = new StrengthAnalyzer(policy, checker);
    }

    @Test
    void emptyPassword_zeroScore() {
        StrengthResult result = analyzer.analyze("");
        assertEquals(0, result.getScore());
        assertEquals(StrengthResult.Strength.WEAK, result.getStrength());
    }

    @Test
    void commonPassword_penalized() {
        StrengthResult result = analyzer.analyze("123456");
        assertTrue(result.isCommonPassword());
        assertTrue(result.getScore() <= 25, "Common password should score 25 or less");
    }

    @Test
    void strongPassword_highScore() {
        StrengthResult result = analyzer.analyze("X7!mKp#2nQrL9@vT");
        assertTrue(result.getScore() >= 75, "Strong password should score 75+");
        assertEquals(StrengthResult.Strength.VERY_STRONG, result.getStrength());
    }

    @Test
    void allCriteriaMetForComplexPassword() {
        StrengthResult result = analyzer.analyze("Hello1!World");
        assertTrue(result.getCriteria().get("Uppercase Letter"));
        assertTrue(result.getCriteria().get("Lowercase Letter"));
        assertTrue(result.getCriteria().get("Digit"));
        assertTrue(result.getCriteria().get("Special Character"));
        assertTrue(result.getCriteria().get("8+ Characters"));
    }

    @Test
    void deterministic_sameInputSameScore() {
        StrengthResult r1 = analyzer.analyze("Hello1!World");
        StrengthResult r2 = analyzer.analyze("Hello1!World");
        assertEquals(r1.getScore(), r2.getScore());
    }

    @Test
    void keyboardWalk_reducesScore() {
        StrengthResult withWalk    = analyzer.analyze("qwertyPassw0rd!");
        StrengthResult withoutWalk = analyzer.analyze("tMzKp8!nQrL9@vT");
        assertTrue(withoutWalk.getScore() >= withWalk.getScore(),
            "Password without keyboard walk should score >= password with walk");
    }

    @Test
    void tipsNotEmpty_forWeakPassword() {
        StrengthResult result = analyzer.analyze("hello");
        assertFalse(result.getTips().isEmpty(), "Weak password should have improvement tips");
    }
}
