package com.passstrength.theme;

import javafx.scene.Scene;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Manages application theme switching and persistence.
 */
public class ThemeManager {

    private static final Logger LOGGER = Logger.getLogger(ThemeManager.class.getName());
    private static final String PREFS_FILE = "user.properties";
    private static final String THEME_KEY  = "theme";
    private static final String DARK       = "dark";
    private static final String LIGHT      = "light";

    private boolean darkMode = false;
    private Scene scene;

    public ThemeManager(Scene scene) {
        this.scene = scene;
        this.darkMode = loadPreference();
    }

    public void applyTheme() {
        scene.getStylesheets().clear();
        String base = ThemeManager.class.getResource("/styles/components.css").toExternalForm();
        String theme = darkMode
                ? ThemeManager.class.getResource("/styles/dark-theme.css").toExternalForm()
                : ThemeManager.class.getResource("/styles/light-theme.css").toExternalForm();
        scene.getStylesheets().addAll(base, theme);
    }

    public void toggleTheme() {
        darkMode = !darkMode;
        applyTheme();
        savePreference();
    }

    public boolean isDarkMode() {
        return darkMode;
    }

    private boolean loadPreference() {
        Path path = Paths.get(PREFS_FILE);
        if (!Files.exists(path)) return false;
        try (FileInputStream fis = new FileInputStream(path.toFile())) {
            Properties props = new Properties();
            props.load(fis);
            return DARK.equals(props.getProperty(THEME_KEY, LIGHT));
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Could not load theme preference.", e);
            return false;
        }
    }

    private void savePreference() {
        try (FileOutputStream fos = new FileOutputStream(PREFS_FILE)) {
            Properties props = new Properties();
            props.setProperty(THEME_KEY, darkMode ? DARK : LIGHT);
            props.store(fos, "Password Shield User Preferences");
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Could not save theme preference.", e);
        }
    }
}
