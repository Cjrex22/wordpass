package com.passstrength.ui.components;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

/**
 * Circular score display with animated arc gauge.
 * Shows score (0–100), strength label, and entropy info.
 */
public class ScoreDisplay extends VBox {

    private final Label scoreLabel;
    private final Label strengthLabel;
    private final Label subLabel;
    private final Arc progressArc;
    private final Timeline arcAnimation = new Timeline();

    private static final double RADIUS = 38;

    public ScoreDisplay() {
        setAlignment(Pos.CENTER);
        setSpacing(4);

        // Background circle (track)
        Circle trackCircle = new Circle(RADIUS);
        trackCircle.setFill(Color.TRANSPARENT);
        trackCircle.setStroke(Color.web("#374151"));
        trackCircle.setStrokeWidth(6);

        // Progress arc
        progressArc = new Arc(RADIUS, RADIUS, RADIUS - 3, RADIUS - 3, 90, 0);
        progressArc.setType(ArcType.OPEN);
        progressArc.setFill(Color.TRANSPARENT);
        progressArc.setStroke(Color.web("#10B981"));
        progressArc.setStrokeWidth(6);
        progressArc.setStrokeLineCap(javafx.scene.shape.StrokeLineCap.ROUND);

        scoreLabel = new Label("0");
        scoreLabel.getStyleClass().addAll("score-label", "text-primary");
        scoreLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        StackPane gauge = new StackPane(trackCircle, progressArc, scoreLabel);
        gauge.setPrefSize(RADIUS * 2, RADIUS * 2);
        gauge.setMaxSize(RADIUS * 2, RADIUS * 2);
        gauge.setAlignment(Pos.CENTER);
        // Adjust arc offset since it's positioned differently
        progressArc.setCenterX(RADIUS);
        progressArc.setCenterY(RADIUS);

        strengthLabel = new Label("—");
        strengthLabel.getStyleClass().addAll("strength-label", "text-primary");

        subLabel = new Label("Entropy: 0.0 bits");
        subLabel.getStyleClass().addAll("text-muted");
        subLabel.setStyle("-fx-font-size: 11px;");

        getChildren().addAll(gauge, strengthLabel, subLabel);
    }

    public void update(int score, String strengthText, double entropy, String arcColor) {
        scoreLabel.setText(String.valueOf(score));
        strengthLabel.setText(strengthText);
        subLabel.setText(String.format("Entropy: %.1f bits", entropy));

        // Animate arc (360° = full, counter-clockwise = negative angle)
        double targetAngle = -(score / 100.0) * 360.0;
        progressArc.setStroke(Color.web(arcColor));

        arcAnimation.stop();
        arcAnimation.getKeyFrames().clear();

        double currentAngle = progressArc.getLength();
        arcAnimation.getKeyFrames().addAll(
            new KeyFrame(Duration.ZERO,
                new KeyValue(progressArc.lengthProperty(), currentAngle)),
            new KeyFrame(Duration.millis(400),
                new KeyValue(progressArc.lengthProperty(), targetAngle,
                    javafx.animation.Interpolator.EASE_OUT))
        );
        arcAnimation.play();
    }
}
