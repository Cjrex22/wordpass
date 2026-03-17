package com.passstrength.ui.components;

import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.List;

/**
 * Warning banners for pattern detections and breach alerts.
 */
public class PatternWarningBanner extends VBox {

    public PatternWarningBanner() {
        setSpacing(4);
    }

    public void update(List<String> warnings, boolean isCommon) {
        getChildren().clear();

        if (isCommon) {
            addBanner("⛔ This password appears on known breach lists — do not use!", "danger-banner", true);
        }

        for (String warning : warnings) {
            if (!warning.contains("breach lists")) { // avoid duplicate for common password
                addBanner(warning, "warning-banner", false);
            }
        }
    }

    private void addBanner(String message, String styleClass, boolean shake) {
        Label icon = new Label(styleClass.contains("danger") ? "⛔" : "⚠️");
        icon.setStyle("-fx-font-size: 14px;");

        Label text = new Label(message.replaceAll("^[⚠️⛔]\\s*", ""));
        text.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        text.getStyleClass().add(styleClass.contains("danger") ? "text-danger" : "text-warning");
        text.setWrapText(true);
        HBox.setHgrow(text, Priority.ALWAYS);

        Button dismiss = new Button("✕");
        dismiss.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; " +
                         "-fx-font-size: 11px; -fx-cursor: hand; -fx-padding: 0 4 0 4;");
        dismiss.setOpacity(0.6);

        HBox banner = new HBox(8, icon, text, dismiss);
        banner.getStyleClass().add(styleClass);
        banner.setAlignment(Pos.CENTER_LEFT);

        dismiss.setOnAction(e -> {
            FadeTransition ft = new FadeTransition(Duration.millis(200), banner);
            ft.setFromValue(1); ft.setToValue(0);
            ft.setOnFinished(ev -> getChildren().remove(banner));
            ft.play();
        });

        // Fade in
        banner.setOpacity(0);
        FadeTransition ft = new FadeTransition(Duration.millis(200), banner);
        ft.setFromValue(0); ft.setToValue(1);

        getChildren().add(banner);
        ft.play();

        // Shake on appear if danger
        if (shake) {
            Timeline shakeTimeline = new Timeline(
                new KeyFrame(Duration.millis(0),   new KeyValue(banner.translateXProperty(), 0)),
                new KeyFrame(Duration.millis(50),  new KeyValue(banner.translateXProperty(), -6)),
                new KeyFrame(Duration.millis(100), new KeyValue(banner.translateXProperty(), 6)),
                new KeyFrame(Duration.millis(150), new KeyValue(banner.translateXProperty(), -4)),
                new KeyFrame(Duration.millis(200), new KeyValue(banner.translateXProperty(), 4)),
                new KeyFrame(Duration.millis(250), new KeyValue(banner.translateXProperty(), 0))
            );
            shakeTimeline.play();
        }
    }
}
