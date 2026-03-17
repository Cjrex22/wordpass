package com.passstrength.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Main scoring engine. Produces a {@link StrengthResult} for any password.
 * Score formula: (entropyScore + criteriaScore + lengthBonus) / maxPossible * 100
 */
public class StrengthAnalyzer {

    private final PasswordPolicy policy;
    private final EntropyCalculator entropyCalc = new EntropyCalculator();
    private final CrackTimeEstimator crackEstimator = new CrackTimeEstimator();
    private final PatternDetector patternDetector = new PatternDetector();
    private final CommonPasswordChecker commonChecker;

    public StrengthAnalyzer(PasswordPolicy policy, CommonPasswordChecker commonChecker) {
        this.policy = policy;
        this.commonChecker = commonChecker;
    }

    /**
     * Analyzes the given password and returns a full {@link StrengthResult}.
     */
    public StrengthResult analyze(String password) {
        if (password == null) password = "";

        // --- Entropy ---
        double entropy = entropyCalc.calculate(password);
        int charsetSize = entropyCalc.calculateCharsetSize(password);

        // --- Crack Time ---
        Map<String, String> crackTimes = crackEstimator.estimate(password, charsetSize);

        // --- Criteria ---
        Map<String, Boolean> criteria = evaluateCriteria(password);

        // --- Score ---
        int score = computeScore(password, entropy, criteria);

        // --- Common Password ---
        boolean isCommon = commonChecker.isCommon(password);
        if (isCommon && score > 20) score = Math.min(score, 25);

        // --- Pattern Warnings ---
        List<String> warnings = patternDetector.detect(password);
        if (isCommon) warnings.add(0, "⚠️ This password appears on known breach lists");
        if (patternDetector.hasKeyboardWalk(password)) {
            // Penalty for keyboard walks
            score = Math.max(0, score - 15);
        }
        if (patternDetector.hasRepetition(password)) score = Math.max(0, score - 10);

        score = Math.min(100, Math.max(0, score));

        // --- Tips ---
        List<String> tips = generateTips(password, criteria, score);

        // --- Strength Label ---
        StrengthResult.Strength strength = classifyStrength(score);

        return new StrengthResult(password, score, strength, entropy,
                charsetSize, crackTimes, criteria, tips, warnings, isCommon);
    }

    private Map<String, Boolean> evaluateCriteria(String password) {
        Map<String, Boolean> map = new LinkedHashMap<>();
        map.put("8+ Characters",     password.length() >= policy.getMinLength());
        map.put("Uppercase Letter",   password.chars().anyMatch(Character::isUpperCase));
        map.put("Lowercase Letter",   password.chars().anyMatch(Character::isLowerCase));
        map.put("Digit",              password.chars().anyMatch(Character::isDigit));
        map.put("Special Character",  password.chars().anyMatch(c -> "!@#$%^&*()-_=+[]{}|;:,.<>?".indexOf(c) >= 0));
        map.put("No 3+ Repeats",      !patternDetector.hasRepetition(password));
        return map;
    }

    private int computeScore(String password, double entropy, Map<String, Boolean> criteria) {
        if (password.isEmpty()) return 0;

        // Entropy component (max ~50 pts at 100 bits)
        double entropyScore = Math.min(50.0, entropy / 2.0);

        // Criteria component (max 30 pts)
        long metCount = criteria.values().stream().filter(Boolean::booleanValue).count();
        double criteriaScore = (metCount / (double) criteria.size()) * 30.0;

        // Length bonus (max 20 pts)
        int len = password.length();
        double lengthBonus = 0;
        if (len >= 8)  lengthBonus = 8;
        if (len >= 12) lengthBonus = 12;
        if (len >= 16) lengthBonus = 16;
        if (len >= 20) lengthBonus = 20;

        return (int) Math.round(entropyScore + criteriaScore + lengthBonus);
    }

    private StrengthResult.Strength classifyStrength(int score) {
        if (score <= 25) return StrengthResult.Strength.WEAK;
        if (score <= 50) return StrengthResult.Strength.FAIR;
        if (score <= 75) return StrengthResult.Strength.GOOD;
        return StrengthResult.Strength.VERY_STRONG;
    }

    private List<String> generateTips(String password, Map<String, Boolean> criteria, int score) {
        List<String> tips = new ArrayList<>();

        if (Boolean.FALSE.equals(criteria.get("Special Character")))
            tips.add("Add a special character (e.g., !@#$%) — massively increases entropy");
        if (Boolean.FALSE.equals(criteria.get("Uppercase Letter")))
            tips.add("Add at least one uppercase letter (A–Z)");
        if (Boolean.FALSE.equals(criteria.get("Digit")))
            tips.add("Include at least one digit (0–9)");
        if (password.length() < 12)
            tips.add("Increase length to 12+ characters — longer passwords are exponentially stronger");
        if (patternDetector.hasKeyboardWalk(password))
            tips.add("Avoid keyboard patterns like 'qwerty' or 'asdf'");
        if (Boolean.FALSE.equals(criteria.get("No 3+ Repeats")))
            tips.add("Remove consecutive repeated characters (e.g., 'aaa')");
        if (password.length() >= 12 && score < 60)
            tips.add("Mix character types to maximize entropy across all categories");

        // Return at most 3, highest-priority first
        return tips.subList(0, Math.min(3, tips.size()));
    }
}
