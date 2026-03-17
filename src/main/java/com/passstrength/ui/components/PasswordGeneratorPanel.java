package com.passstrength.ui.components;

import com.passstrength.model.PasswordGenerator;
import com.passstrength.util.L10n;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

/**
 * Collapsible password generator panel with length slider and character type options.
 */
public class PasswordGeneratorPanel extends VBox {

    private final Slider lengthSlider;
    private final Label lengthLabel;
    private final CheckBox useLower;
    private final CheckBox useUpper;
    private final CheckBox useDigits;
    private final CheckBox useSpecial;
    private final Button generateBtn;
    private final PasswordGenerator generator = new PasswordGenerator();
    private Consumer<String> onGenerate;

    public PasswordGeneratorPanel() {
        setSpacing(12);
        setPadding(new Insets(16));
        getStyleClass().add("generator-panel");

        // Length row
        Label lengthTitleLabel = new Label(L10n.get("generator.length"));
        lengthTitleLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        lengthTitleLabel.getStyleClass().add("text-secondary");

        lengthLabel = new Label("16");
        lengthLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-min-width: 28;");
        lengthLabel.getStyleClass().add("text-info");

        lengthSlider = new Slider(8, 64, 16);
        lengthSlider.setShowTickMarks(false);
        lengthSlider.setMajorTickUnit(8);
        lengthSlider.setMaxWidth(Double.MAX_VALUE);
        lengthSlider.setBlockIncrement(1);
        lengthSlider.valueProperty().addListener((obs, o, n) -> {
            lengthLabel.setText(String.valueOf((int) Math.round(n.doubleValue())));
        });

        HBox lengthRow = new HBox(10, lengthTitleLabel, lengthSlider, lengthLabel);
        lengthRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(lengthSlider, javafx.scene.layout.Priority.ALWAYS);

        // Checkboxes
        useLower   = styled(new CheckBox(L10n.get("generator.lowercase")), true);
        useUpper   = styled(new CheckBox(L10n.get("generator.uppercase")), true);
        useDigits  = styled(new CheckBox(L10n.get("generator.digits")), true);
        useSpecial = styled(new CheckBox(L10n.get("generator.symbols")), true);

        GridPane checkGrid = new GridPane();
        checkGrid.setHgap(16);
        checkGrid.setVgap(6);
        checkGrid.add(useLower, 0, 0);
        checkGrid.add(useUpper, 1, 0);
        checkGrid.add(useDigits, 0, 1);
        checkGrid.add(useSpecial, 1, 1);

        // Generate button
        generateBtn = new Button(L10n.get("generator.btn"));
        generateBtn.getStyleClass().add("btn-primary");
        generateBtn.setMaxWidth(Double.MAX_VALUE);
        generateBtn.setOnAction(e -> handleGenerate());

        // Disable button if no charset selected
        useLower.selectedProperty().addListener((o, ov, nv) -> updateButtonState());
        useUpper.selectedProperty().addListener((o, ov, nv) -> updateButtonState());
        useDigits.selectedProperty().addListener((o, ov, nv) -> updateButtonState());
        useSpecial.selectedProperty().addListener((o, ov, nv) -> updateButtonState());

        Label title = new Label(L10n.get("generator.title"));
        title.setStyle("-fx-font-size: 13px; -fx-font-weight: bold;");
        title.getStyleClass().add("text-primary");

        getChildren().addAll(title, lengthRow, checkGrid, generateBtn);
    }

    private CheckBox styled(CheckBox cb, boolean selected) {
        cb.setSelected(selected);
        return cb;
    }

    private void updateButtonState() {
        generateBtn.setDisable(
            !useLower.isSelected() && !useUpper.isSelected() &&
            !useDigits.isSelected() && !useSpecial.isSelected()
        );
    }

    private void handleGenerate() {
        int length = (int) Math.round(lengthSlider.getValue());
        String password = generator.generate(length,
            useLower.isSelected(), useUpper.isSelected(),
            useDigits.isSelected(), useSpecial.isSelected());
        if (onGenerate != null && !password.isEmpty()) {
            onGenerate.accept(password);
        }
    }

    public void setOnGenerate(Consumer<String> handler) {
        this.onGenerate = handler;
    }
}
