package com.passstrength.model;

import java.util.List;
import java.util.Map;

/**
 * Immutable data object holding all analysis results for a given password.
 */
public class StrengthResult {

    public enum Strength {
        WEAK("strength.level.weak"),
        FAIR("strength.level.fair"),
        GOOD("strength.level.good"),
        VERY_STRONG("strength.level.strong");

        private final String l10nKey;

        Strength(String l10nKey) {
            this.l10nKey = l10nKey;
        }

        public String getLabel() {
            return com.passstrength.util.L10n.get(l10nKey);
        }
    }

    private final String password;
    private final int score;                    // 0–100
    private final Strength strength;
    private final double entropyBits;
    private final int charsetSize;
    private final Map<String, String> crackTimes;   // scenario → human-readable time
    private final Map<String, Boolean> criteria;    // criterion name → met?
    private final List<String> tips;               // improvement suggestions
    private final List<String> warnings;           // pattern warnings
    private final boolean isCommonPassword;

    public StrengthResult(String password, int score, Strength strength, double entropyBits,
                          int charsetSize, Map<String, String> crackTimes,
                          Map<String, Boolean> criteria, List<String> tips,
                          List<String> warnings, boolean isCommonPassword) {
        this.password = password;
        this.score = score;
        this.strength = strength;
        this.entropyBits = entropyBits;
        this.charsetSize = charsetSize;
        this.crackTimes = crackTimes;
        this.criteria = criteria;
        this.tips = tips;
        this.warnings = warnings;
        this.isCommonPassword = isCommonPassword;
    }

    public String getPassword() { return password; }
    public int getScore() { return score; }
    public Strength getStrength() { return strength; }
    public double getEntropyBits() { return entropyBits; }
    public int getCharsetSize() { return charsetSize; }
    public Map<String, String> getCrackTimes() { return crackTimes; }
    public Map<String, Boolean> getCriteria() { return criteria; }
    public List<String> getTips() { return tips; }
    public List<String> getWarnings() { return warnings; }
    public boolean isCommonPassword() { return isCommonPassword; }
}
