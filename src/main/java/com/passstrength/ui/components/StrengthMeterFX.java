package com.passstrength.ui.components;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

/**
 * Animated strength meter bar.
 * A colored fill slides to match the current score percentage.
 */
public class StrengthMeterFX extends StackPane {

    private final Region track;
    private final Region fill;
    private final HBox segmentContainer;
    private final Timeline animation = new Timeline();

    public StrengthMeterFX() {
        track = new Region();
        track.getStyleClass().add("strength-meter-track");
        track.setMaxWidth(Double.MAX_VALUE);
        track.setPrefHeight(10);

        fill = new Region();
        fill.setPrefHeight(10);
        fill.setMinWidth(0);
        fill.setMaxWidth(0);

        // Segment markers (4 lines at 25%, 50%, 75%)
        segmentContainer = new HBox();
        segmentContainer.setPickOnBounds(false);

        StackPane trackStack = new StackPane(track, fill);
        trackStack.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        getChildren().add(trackStack);
        setMaxWidth(Double.MAX_VALUE);
        setPadding(new Insets(4, 0, 4, 0));
    }

    /**
     * Animates the meter to the new score (0–100).
     */
    public void setScore(int score, String strengthClass) {
        double targetFraction = Math.min(1.0, Math.max(0.0, score / 100.0));

        // Remove old style classes
        fill.getStyleClass().removeAll(
            "strength-fill-weak", "strength-fill-fair",
            "strength-fill-good", "strength-fill-strong"
        );
        fill.getStyleClass().add(strengthClass);

        // Animate width fraction using widthProperty of parent
        track.layoutBoundsProperty().addListener((obs, oldV, newV) -> {
            animateTo(newV.getWidth() * targetFraction);
        });

        // Force immediate if track already has size
        if (track.getWidth() > 0) {
            animateTo(track.getWidth() * targetFraction);
        }
    }

    private void animateTo(double targetWidth) {
        animation.stop();
        animation.getKeyFrames().clear();

        double start = fill.getMaxWidth();
        if (start < 0) start = 0;

        double end = targetWidth;
        final double startW = start;

        animation.getKeyFrames().addAll(
            new KeyFrame(Duration.ZERO,
                new KeyValue(fill.maxWidthProperty(), startW)),
            new KeyFrame(Duration.millis(500),
                new KeyValue(fill.maxWidthProperty(), end,
                    javafx.animation.Interpolator.EASE_OUT))
        );
        animation.play();
    }
}
