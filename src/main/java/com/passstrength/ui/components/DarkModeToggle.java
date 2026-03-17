package com.passstrength.ui.components;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Animated dark/light mode toggle switch (56×28px sliding knob).
 */
public class DarkModeToggle extends StackPane {

    private static final double TRACK_W = 56;
    private static final double TRACK_H = 28;
    private static final double KNOB_SIZE = 22;
    private static final double KNOB_OFF_X = -13; // left position
    private static final double KNOB_ON_X  =  13; // right position

    private final Rectangle track;
    private final Rectangle knob;
    private final Label iconLabel;
    private boolean darkMode;
    private Runnable onToggle;

    public DarkModeToggle(boolean initialDarkMode) {
        this.darkMode = initialDarkMode;

        track = new Rectangle(TRACK_W, TRACK_H);
        track.setArcWidth(TRACK_H);
        track.setArcHeight(TRACK_H);

        knob = new Rectangle(KNOB_SIZE, KNOB_SIZE);
        knob.setArcWidth(KNOB_SIZE);
        knob.setArcHeight(KNOB_SIZE);
        knob.setStyle("-fx-fill: white; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 4, 0, 0, 1);");

        iconLabel = new Label(darkMode ? "🌙" : "☀️");
        iconLabel.setStyle("-fx-font-size: 12px;");
        iconLabel.setTranslateX(darkMode ? KNOB_ON_X + 1 : KNOB_OFF_X - 1);

        setAlignment(Pos.CENTER);
        getChildren().addAll(track, knob, iconLabel);

        applyState(false);

        setCursor(javafx.scene.Cursor.HAND);
        setOnMouseClicked(e -> toggle());

        Tooltip tooltip = new Tooltip("Toggle Dark/Light Mode (T)");
        Tooltip.install(this, tooltip);
    }

    private void applyState(boolean animate) {
        String trackColor = darkMode ? "#0066CC" : "#D1D5DB";
        track.setStyle("-fx-fill: " + trackColor + ";");

        double targetX = darkMode ? KNOB_ON_X : KNOB_OFF_X;
        iconLabel.setText(darkMode ? "🌙" : "☀️");

        if (animate) {
            Timeline tl = new Timeline(
                new KeyFrame(Duration.ZERO,
                    new KeyValue(knob.translateXProperty(), knob.getTranslateX())),
                new KeyFrame(Duration.millis(300),
                    new KeyValue(knob.translateXProperty(), targetX,
                        javafx.animation.Interpolator.EASE_BOTH))
            );
            Timeline iconTl = new Timeline(
                new KeyFrame(Duration.ZERO,
                    new KeyValue(iconLabel.translateXProperty(), iconLabel.getTranslateX())),
                new KeyFrame(Duration.millis(300),
                    new KeyValue(iconLabel.translateXProperty(), darkMode ? KNOB_ON_X + 1 : KNOB_OFF_X - 1,
                        javafx.animation.Interpolator.EASE_BOTH))
            );
            tl.play();
            iconTl.play();
        } else {
            knob.setTranslateX(targetX);
            iconLabel.setTranslateX(darkMode ? KNOB_ON_X + 1 : KNOB_OFF_X - 1);
        }
    }

    private void toggle() {
        darkMode = !darkMode;
        applyState(true);
        if (onToggle != null) onToggle.run();
    }

    public void setOnToggle(Runnable handler) {
        this.onToggle = handler;
    }

    public boolean isDarkMode() {
        return darkMode;
    }
}
