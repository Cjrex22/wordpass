package com.passstrength.util;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Localization helper (i18n).
 */
public class L10n {
    private static ResourceBundle bundle;
    private static Locale currentLocale;

    static {
        // Default to English
        setLocale(Locale.ENGLISH);
    }

    public static void setLocale(Locale locale) {
        currentLocale = locale;
        bundle = ResourceBundle.getBundle("i18n.messages", locale);
    }

    public static String get(String key) {
        try {
            return bundle.getString(key);
        } catch (Exception e) {
            return "!" + key + "!";
        }
    }

    public static String get(String key, Object... args) {
        return MessageFormat.format(get(key), args);
    }

    public static Locale getLocale() {
        return currentLocale;
    }
}
