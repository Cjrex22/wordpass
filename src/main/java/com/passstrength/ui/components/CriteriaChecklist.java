package com.passstrength.ui.components;

import com.passstrength.util.L10n;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.util.Duration;

import java.util.Map;

/**
 * 2-column grid showing password rule compliance with ✅/❌/⚠️ indicators.
 */
public class CriteriaChecklist extends GridPane {

    private static final String[] CRITERIA_ORDER = {
        "8+ Characters", "Uppercase Letter", "Lowercase Letter",
        "Digit", "Special Character", "No 3+ Repeats"
    };
    private static final String[] CRITERIA_TOOLTIPS = {
        "Password must be at least 8 characters long",
        "Include at least one uppercase letter (A-Z)",
        "Include at least one lowercase letter (a-z)",
        "Include at least one digit (0-9)",
        "Include at least one special character (!@#$%^&*)",
        "Avoid 3 or more consecutive identical characters (e.g., 'aaa')"
    };

    public CriteriaChecklist() {
        setHgap(8);
        setVgap(6);
        setPadding(new Insets(4, 0, 4, 0));
    }

    public void update(Map<String, Boolean> criteria) {
        getChildren().clear();

        int col = 0, row = 0;
        for (int i = 0; i < CRITERIA_ORDER.length; i++) {
            String rawTitle = CRITERIA_ORDER[i];
            Boolean met = criteria.getOrDefault(rawTitle, false);
            String icon = met ? "✅" : "❌";
            String styleClass = met ? "criteria-item-met" : "criteria-item-unmet";

            // Map rawTitle to i18n key: "8+ Characters" -> "criteria.8+_Characters"
            String l10nKey = "criteria." + rawTitle.replace(" ", "_");
            String displayTitle = L10n.get(l10nKey);

            HBox item = buildItem(icon, displayTitle, styleClass, CRITERIA_TOOLTIPS[i]);
            GridPane.setConstraints(item, col, row);
            getChildren().add(item);

            col++;
            if (col > 1) { col = 0; row++; }
        }
    }

    private HBox buildItem(String icon, String text, String styleClass, String tooltip) {
        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 14px;");

        Label textLabel = new Label(text);
        textLabel.getStyleClass().addAll("criteria-label", "text-secondary");
        textLabel.setStyle("-fx-font-size: 12px;");

        HBox box = new HBox(6, iconLabel, textLabel);
        box.setAlignment(Pos.CENTER_LEFT);
        box.getStyleClass().addAll("criteria-item", styleClass);
        box.setMaxWidth(Double.MAX_VALUE);

        if (tooltip != null) {
            Tooltip tip = new Tooltip(tooltip);
            tip.setShowDelay(Duration.millis(400));
            Tooltip.install(box, tip);
        }

        return box;
    }
}
