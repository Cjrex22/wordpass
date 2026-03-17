package com.passstrength.theme;

import javafx.scene.paint.Color;

/**
 * Single source of truth for all application colors.
 */
public final class ColorPalette {
    private ColorPalette() {}

    // Brand Colors
    public static final String PRIMARY_BLUE   = "#0066CC";
    public static final String SECONDARY_BLUE = "#0EA5E9";
    public static final String SUCCESS_GREEN  = "#10B981";
    public static final String WARNING_AMBER  = "#F59E0B";
    public static final String DANGER_RED     = "#EF4444";
    public static final String NEUTRAL_GRAY   = "#6B7280";

    // Strength Level Colors
    public static final String WEAK_RED       = "#EF4444";
    public static final String FAIR_ORANGE    = "#F97316";
    public static final String GOOD_LIME      = "#84CC16";
    public static final String STRONG_GREEN   = "#10B981";

    // Light Theme
    public static final String LIGHT_BG            = "#F8FAFC";
    public static final String LIGHT_CARD_BG        = "#FFFFFF";
    public static final String LIGHT_TEXT_PRIMARY   = "#0F172A";
    public static final String LIGHT_TEXT_SECONDARY = "#374151";
    public static final String LIGHT_TEXT_MUTED     = "#6B7280";
    public static final String LIGHT_BORDER         = "#E5E7EB";

    // Dark Theme
    public static final String DARK_BG             = "#0F172A";
    public static final String DARK_CARD_BG        = "#1E293B";
    public static final String DARK_TEXT_PRIMARY   = "#F1F5F9";
    public static final String DARK_TEXT_SECONDARY = "#CBD5E1";
    public static final String DARK_TEXT_MUTED     = "#D1D5DB";
    public static final String DARK_BORDER         = "#475569";

    /** Converts a hex color string to a JavaFX Color. */
    public static Color toFX(String hex) {
        return Color.web(hex);
    }

    /** Get strength color based on score 0–100. */
    public static String strengthColor(int score) {
        if (score <= 25) return WEAK_RED;
        if (score <= 50) return FAIR_ORANGE;
        if (score <= 75) return GOOD_LIME;
        return STRONG_GREEN;
    }
}
