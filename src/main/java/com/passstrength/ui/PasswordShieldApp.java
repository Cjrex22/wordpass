package com.passstrength.ui;

import com.passstrength.model.*;
import com.passstrength.theme.ThemeManager;
import com.passstrength.util.L10n;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Locale;
import java.util.logging.Logger;

/**
 * JavaFX Application entry point for Password Shield.
 */
public class PasswordShieldApp extends Application {

    private static final Logger LOGGER = Logger.getLogger(PasswordShieldApp.class.getName());

    @Override
    public void start(Stage primaryStage) {
        // Initialize localization
        L10n.setLocale(Locale.getDefault());
        LOGGER.info("Localization initialized with locale: " + L10n.getLocale());

        // Load policy and common passwords
        PasswordPolicy policy       = new PasswordPolicy();
        CommonPasswordChecker checker = new CommonPasswordChecker();
        StrengthAnalyzer analyzer   = new StrengthAnalyzer(policy, checker);

        LOGGER.info("Password Shield starting. Common passwords loaded: " + checker.getLoadedCount());

        // Build scene and theme manager
        MainWindow mainWindow = null; // built below after ThemeManager

        // Build scene with a temporary placeholder to get a Scene reference
        Scene scene = new Scene(new javafx.scene.layout.StackPane(), 520, 780);
        ThemeManager themeManager = new ThemeManager(scene);
        themeManager.applyTheme();

        // Now build the main window with theme reference
        mainWindow = new MainWindow(primaryStage, analyzer, policy, themeManager);

        // Replace scene root
        scene.setRoot(mainWindow);

        primaryStage.setTitle(L10n.get("app.title"));
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(480);
        primaryStage.setMinHeight(600);
        primaryStage.setWidth(520);
        primaryStage.setHeight(800);
        primaryStage.show();

        // Focus on the password field
        mainWindow.requestFocus();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
