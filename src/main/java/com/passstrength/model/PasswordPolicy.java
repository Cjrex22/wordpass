package com.passstrength.model;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Loads password policy from config/policy.yaml.
 * Falls back to sensible defaults if the file is not found.
 */
public class PasswordPolicy {

    private static final Logger LOGGER = Logger.getLogger(PasswordPolicy.class.getName());

    private int minLength = 8;
    private boolean requireUppercase = true;
    private boolean requireLowercase = true;
    private boolean requireDigits = true;
    private boolean requireSpecial = true;
    private int maxConsecutiveIdentical = 3;
    private List<String> forbiddenPatterns = new ArrayList<>();
    private List<String> customRules = new ArrayList<>();

    public PasswordPolicy() {
        loadFromFile();
    }

    private void loadFromFile() {
        Path policyPath = Paths.get("config", "policy.yaml");
        if (!Files.exists(policyPath)) {
            LOGGER.info("policy.yaml not found; using defaults.");
            applyDefaults();
            return;
        }
        try {
            String content = Files.readString(policyPath);
            parseYaml(content);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to parse policy.yaml; using defaults.", e);
            applyDefaults();
        }
    }

    private void parseYaml(String content) {
        // Minimal YAML parser — no external dependencies
        String[] lines = content.split("\n");
        boolean inForbidden = false;
        boolean inCustom = false;

        for (String raw : lines) {
            String line = raw.trim();
            if (line.startsWith("#") || line.isEmpty()) continue;

            if (line.startsWith("minLength:")) {
                minLength = parseInt(line, minLength);
                inForbidden = false; inCustom = false;
            } else if (line.startsWith("requireUppercase:")) {
                requireUppercase = parseBool(line, requireUppercase);
                inForbidden = false; inCustom = false;
            } else if (line.startsWith("requireLowercase:")) {
                requireLowercase = parseBool(line, requireLowercase);
                inForbidden = false; inCustom = false;
            } else if (line.startsWith("requireDigits:")) {
                requireDigits = parseBool(line, requireDigits);
                inForbidden = false; inCustom = false;
            } else if (line.startsWith("requireSpecial:")) {
                requireSpecial = parseBool(line, requireSpecial);
                inForbidden = false; inCustom = false;
            } else if (line.startsWith("maxConsecutiveIdentical:")) {
                maxConsecutiveIdentical = parseInt(line, maxConsecutiveIdentical);
                inForbidden = false; inCustom = false;
            } else if (line.startsWith("forbiddenPatterns:")) {
                inForbidden = true; inCustom = false;
            } else if (line.startsWith("customRules:")) {
                inCustom = true; inForbidden = false;
            } else if (line.startsWith("- ") && inForbidden) {
                forbiddenPatterns.add(line.substring(2).replace("\"", ""));
            } else if (line.startsWith("- ") && inCustom) {
                customRules.add(line.substring(2));
            }
        }

        if (forbiddenPatterns.isEmpty()) applyDefaultForbidden();
        if (customRules.isEmpty()) applyDefaultRules();
    }

    private void applyDefaults() {
        applyDefaultForbidden();
        applyDefaultRules();
    }

    private void applyDefaultForbidden() {
        forbiddenPatterns = new ArrayList<>(Arrays.asList(
            "password", "admin", "qwerty", "letmein", "welcome", "monkey", "dragon", "master"
        ));
    }

    private void applyDefaultRules() {
        customRules = new ArrayList<>(Arrays.asList(
            "noRepeatingChars", "noSequentialNumbers", "noKeyboardWalks"
        ));
    }

    private int parseInt(String line, int defaultVal) {
        try {
            return Integer.parseInt(line.split(":")[1].trim());
        } catch (Exception e) { return defaultVal; }
    }

    private boolean parseBool(String line, boolean defaultVal) {
        try {
            return Boolean.parseBoolean(line.split(":")[1].trim());
        } catch (Exception e) { return defaultVal; }
    }

    // --- Getters ---
    public int getMinLength() { return minLength; }
    public boolean isRequireUppercase() { return requireUppercase; }
    public boolean isRequireLowercase() { return requireLowercase; }
    public boolean isRequireDigits() { return requireDigits; }
    public boolean isRequireSpecial() { return requireSpecial; }
    public int getMaxConsecutiveIdentical() { return maxConsecutiveIdentical; }
    public List<String> getForbiddenPatterns() { return forbiddenPatterns; }
    public List<String> getCustomRules() { return customRules; }
}
