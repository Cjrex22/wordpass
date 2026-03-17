package com.passstrength.ui.components;

import com.passstrength.util.L10n;
import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.List;

/**
 * Displays up to 3 improvement tips, sliding in from the left when updated.
 */
public class ImprovementTips extends VBox {

    private static final String[] WHY_TIPS = {
        "Special characters dramatically increase keyspace and entropy.",
        "Uppercase letters add to character variety, increasing entropy.",
        "Digits are common requirements and increase entropy.",
        "Longer passwords are exponentially harder to brute-force.",
        "Keyboard patterns are among the first checked in dictionary attacks.",
        "Repetition reduces effective entropy significantly.",
        "Using all character types maximizes your password's keyspace."
    };

    private String mapTipToKey(String tip) {
        String lower = tip.toLowerCase();
        if (lower.contains("uppercase")) return "tip.uppercase";
        if (lower.contains("special"))   return "tip.special";
        if (lower.contains("digit"))     return "tip.digits";
        if (lower.contains("length"))    return "tip.length";
        if (lower.contains("keyboard"))  return "tip.pattern";
        if (lower.contains("common"))    return "tip.common";
        if (lower.contains("repeating")) return "tip.repeats";
        return null;
    }

    public ImprovementTips() {
        setSpacing(6);
        setPadding(new Insets(0));
    }

    public void update(List<String> tips) {
        getChildren().clear();
        if (tips == null || tips.isEmpty()) return;

        for (int i = 0; i < Math.min(3, tips.size()); i++) {
            String rawTip = tips.get(i);
            String l10nKey = mapTipToKey(rawTip);
            String displayTip = l10nKey != null ? L10n.get(l10nKey) : rawTip;
            
            HBox card = buildTipCard(displayTip, i < WHY_TIPS.length ? WHY_TIPS[i] : "");

            // Slide-in from left
            card.setTranslateX(-60);
            card.setOpacity(0);
            TranslateTransition slide = new TranslateTransition(Duration.millis(300), card);
            slide.setDelay(Duration.millis(i * 80L));
            slide.setToX(0);
            slide.play();

            FadeTransition fade = new FadeTransition(Duration.millis(300), card);
            fade.setDelay(Duration.millis(i * 80L));
            fade.setFromValue(0);
            fade.setToValue(1);
            fade.play();

            getChildren().add(card);
        }
    }

    private HBox buildTipCard(String tip, String whyText) {
        Label icon = new Label("💡");
        icon.setStyle("-fx-font-size: 14px;");

        Label text = new Label(tip);
        text.getStyleClass().add("text-secondary");
        text.setStyle("-fx-font-size: 12px;");
        text.setWrapText(true);

        HBox card = new HBox(8, icon, text);
        card.getStyleClass().add("tip-card");
        card.setAlignment(Pos.CENTER_LEFT);

        if (!whyText.isEmpty()) {
            Tooltip why = new Tooltip("ℹ️ Why? " + whyText);
            why.setShowDelay(Duration.millis(300));
            Tooltip.install(card, why);
        }
        return card;
    }
}
