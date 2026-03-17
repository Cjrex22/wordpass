package com.passstrength.model;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Checks whether a password appears in the list of known common/breached passwords.
 * Loads from config/commonPasswords.txt on startup.
 */
public class CommonPasswordChecker {

    private static final Logger LOGGER = Logger.getLogger(CommonPasswordChecker.class.getName());
    private final Set<String> commonPasswords = new HashSet<>();

    public CommonPasswordChecker() {
        loadPasswords();
    }

    private void loadPasswords() {
        // Try external config first
        Path externalPath = Paths.get("config", "commonPasswords.txt");
        if (Files.exists(externalPath)) {
            try {
                Files.lines(externalPath)
                     .map(String::trim)
                     .filter(l -> !l.isEmpty() && !l.startsWith("#"))
                     .forEach(commonPasswords::add);
                LOGGER.info("Loaded " + commonPasswords.size() + " common passwords from config.");
                return;
            } catch (IOException e) {
                LOGGER.log(Level.WARNING, "Failed to load external commonPasswords.txt", e);
            }
        }

        // Fallback: embedded resource
        try (InputStream is = getClass().getResourceAsStream("/config/commonPasswords.txt")) {
            if (is != null) {
                new BufferedReader(new InputStreamReader(is)).lines()
                    .map(String::trim)
                    .filter(l -> !l.isEmpty() && !l.startsWith("#"))
                    .forEach(commonPasswords::add);
                LOGGER.info("Loaded " + commonPasswords.size() + " common passwords from classpath.");
            }
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Could not load embedded commonPasswords.txt", e);
        }
    }

    /**
     * Returns true if the password matches any known common password (case-insensitive).
     */
    public boolean isCommon(String password) {
        if (password == null || password.isEmpty()) return false;
        return commonPasswords.contains(password.toLowerCase());
    }

    public int getLoadedCount() {
        return commonPasswords.size();
    }
}
