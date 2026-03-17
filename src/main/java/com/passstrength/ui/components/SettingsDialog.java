package com.passstrength.ui.components;

import com.passstrength.util.L10n;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.Scene;

import java.util.function.Consumer;

/**
 * Settings dialog for font size and accessibility options.
 */
public class SettingsDialog extends Stage {

    public enum FontSize { SMALL, MEDIUM, LARGE }

    public SettingsDialog(Stage owner, FontSize current, Consumer<FontSize> onFontSizeChange) {
        initModality(Modality.WINDOW_MODAL);
        initOwner(owner);
        setTitle(L10n.get("settings.title"));
        setResizable(false);

        Label title = new Label(L10n.get("settings.title_full"));
        title.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        title.getStyleClass().add("text-primary");

        Label fontLabel = new Label(L10n.get("settings.font_size"));
        fontLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        fontLabel.getStyleClass().add("text-secondary");

        ToggleGroup fontGroup = new ToggleGroup();
        RadioButton small  = radioBtn(L10n.get("settings.font_small"),  FontSize.SMALL,  fontGroup, current);
        RadioButton medium = radioBtn(L10n.get("settings.font_medium"), FontSize.MEDIUM, fontGroup, current);
        RadioButton large  = radioBtn(L10n.get("settings.font_large"),  FontSize.LARGE,  fontGroup, current);

        HBox fontRow = new HBox(12, small, medium, large);
        fontRow.setAlignment(Pos.CENTER_LEFT);

        Label note = new Label(L10n.get("settings.note"));
        note.getStyleClass().add("text-muted");
        note.setStyle("-fx-font-size: 11px;");

        Button apply = new Button(L10n.get("settings.apply"));
        apply.getStyleClass().add("btn-primary");
        apply.setOnAction(e -> {
            RadioButton selected = (RadioButton) fontGroup.getSelectedToggle();
            if (selected != null) {
                FontSize fs = (FontSize) selected.getUserData();
                if (onFontSizeChange != null) onFontSizeChange.accept(fs);
            }
            close();
        });

        Button cancel = new Button(L10n.get("settings.cancel"));
        cancel.getStyleClass().add("btn-secondary");
        cancel.setOnAction(e -> close());

        HBox buttons = new HBox(8, apply, cancel);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox root = new VBox(16, title, fontLabel, fontRow, note, buttons);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color: -fx-background;");
        root.setPrefWidth(350);

        Scene scene = new Scene(root);
        // Apply same stylesheets as owner
        if (owner.getScene() != null) {
            scene.getStylesheets().addAll(owner.getScene().getStylesheets());
        }
        setScene(scene);
    }

    private RadioButton radioBtn(String text, FontSize value, ToggleGroup group, FontSize current) {
        RadioButton rb = new RadioButton(text);
        rb.setToggleGroup(group);
        rb.setUserData(value);
        rb.setStyle("-fx-font-size: 12px;");
        rb.getStyleClass().add("text-secondary");
        if (value == current) rb.setSelected(true);
        return rb;
    }
}
