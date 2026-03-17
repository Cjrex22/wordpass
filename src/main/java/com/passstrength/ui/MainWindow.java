package com.passstrength.ui;

import com.passstrength.model.*;
import com.passstrength.theme.ColorPalette;
import com.passstrength.theme.ThemeManager;
import com.passstrength.ui.components.*;
import com.passstrength.util.L10n;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Main application window — MVC controller and layout.
 * Wires together all UI components and model classes.
 */
public class MainWindow extends BorderPane {

    private static final Logger LOGGER = Logger.getLogger(MainWindow.class.getName());

    // Model
    private final StrengthAnalyzer analyzer;
    private StrengthResult lastResult;

    // Theme
    private ThemeManager themeManager;
    private SettingsDialog.FontSize currentFontSize = SettingsDialog.FontSize.MEDIUM;

    // UI — Top Header
    private DarkModeToggle themeToggle;

    // UI — Input Area
    private TextField visibleField;
    private PasswordField hiddenField;
    private boolean passwordVisible = false;
    private Button eyeButton;

    // UI — Strength
    private StrengthMeterFX strengthMeter;
    private ScoreDisplay scoreDisplay;
    private Label strengthTextLabel;

    // UI — Details
    private CriteriaChecklist criteriaChecklist;
    private Label entropyLabel;
    private VBox crackOnlineLabel;
    private VBox crackOfflineLabel;
    private VBox crackGpuLabel;
    private PatternWarningBanner warningBanner;
    private ImprovementTips improvementTips;

    // UI — Actions
    private Button copyButton;
    private Button generateButton;
    private Button settingsButton;
    private PasswordGeneratorPanel generatorPanel;
    private VBox generatorPanelContainer;

    // Stage ref for dialogs
    private Stage ownerStage;

    public MainWindow(Stage stage, StrengthAnalyzer analyzer, PasswordPolicy policy,
                      ThemeManager themeManager) {
        this.ownerStage = stage;
        this.analyzer = analyzer;
        this.themeManager = themeManager;

        build();
        setupKeyboardShortcuts();
        // Initial render with empty password
        updateUI(analyzer.analyze(""));
    }

    // =========================================================================
    // Layout Builder
    // =========================================================================

    private void build() {
        setTop(buildHeader());
        ScrollPane scroll = new ScrollPane(buildBody());
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().clear();
        scroll.getStyleClass().add("scroll-pane");
        setCenter(scroll);
    }

    private HBox buildHeader() {
        Label appTitle = new Label(L10n.get("app.title"));
        appTitle.getStyleClass().addAll("app-title", "text-primary");

        themeToggle = new DarkModeToggle(themeManager.isDarkMode());
        themeToggle.setOnToggle(() -> themeManager.toggleTheme());

        Label version = new Label(L10n.get("app.version"));
        version.getStyleClass().add("text-muted");
        version.setStyle("-fx-font-size: 11px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(12, appTitle, version, spacer, themeToggle);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("header-bar");
        return header;
    }

    private VBox buildBody() {
        VBox body = new VBox(16);
        body.setPadding(new Insets(20));
        body.getStyleClass().add("main-container");

        // 1. Password Input Card
        body.getChildren().add(buildInputCard());

        // 2. Strength Meter + Score
        body.getChildren().add(buildStrengthCard());

        // 3. Criteria Checklist
        body.getChildren().add(buildCriteriaCard());

        // 4. Entropy + Crack Time Metrics
        body.getChildren().add(buildMetricsCard());

        // 5. Warnings
        warningBanner = new PatternWarningBanner();
        body.getChildren().add(warningBanner);

        // 6. Tips
        body.getChildren().add(buildTipsCard());

        // 7. Action Buttons
        body.getChildren().add(buildActionBar());

        // 8. Generator Panel (collapsible)
        generatorPanelContainer = new VBox();
        generatorPanel = new PasswordGeneratorPanel();
        generatorPanel.setOnGenerate(pw -> {
            setPasswordText(pw);
            analyze(pw);
        });
        body.getChildren().add(generatorPanelContainer);

        return body;
    }

    // -------------------------------------------------------------------------
    // Input Card
    // -------------------------------------------------------------------------

    private VBox buildInputCard() {
        Label label = new Label(L10n.get("password.label"));
        label.getStyleClass().addAll("section-label", "text-muted");

        // Visible & hidden fields overlay
        visibleField = new TextField();
        visibleField.setPromptText(L10n.get("password.prompt"));
        visibleField.getStyleClass().addAll("password-field-styled", "text-primary");
        visibleField.setMaxWidth(Double.MAX_VALUE);
        visibleField.setVisible(false);
        visibleField.setManaged(false);

        hiddenField = new PasswordField();
        hiddenField.setPromptText(L10n.get("password.prompt"));
        hiddenField.getStyleClass().addAll("password-field-styled", "text-primary");
        hiddenField.setMaxWidth(Double.MAX_VALUE);

        // Sync fields
        hiddenField.textProperty().addListener((obs, o, nv) -> {
            if (!visibleField.getText().equals(nv)) visibleField.setText(nv);
            analyze(nv);
        });
        visibleField.textProperty().addListener((obs, o, nv) -> {
            if (!hiddenField.getText().equals(nv)) hiddenField.setText(nv);
        });

        // Eye button
        eyeButton = new Button("👁");
        eyeButton.getStyleClass().add("eye-button");
        eyeButton.setAccessibleText("Show password");
        eyeButton.setOnAction(e -> toggleVisibility());
        Tooltip.install(eyeButton, new Tooltip("Show/Hide Password (Alt+V)"));

        StackPane fieldStack = new StackPane(hiddenField, visibleField, eyeButton);
        StackPane.setAlignment(eyeButton, Pos.CENTER_RIGHT);
        StackPane.setMargin(eyeButton, new Insets(0, 8, 0, 0));

        VBox card = new VBox(8, label, fieldStack);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(16));
        return card;
    }

    // -------------------------------------------------------------------------
    // Strength Meter + Score Card
    // -------------------------------------------------------------------------

    private HBox buildStrengthCard() {
        // Left: meter + label
        strengthMeter = new StrengthMeterFX();
        strengthTextLabel = new Label("—");
        strengthTextLabel.getStyleClass().addAll("strength-label", "text-primary");

        VBox meterBox = new VBox(8);
        Label meterTitle = new Label(L10n.get("strength.label"));
        meterTitle.getStyleClass().addAll("section-label", "text-muted");
        meterBox.getChildren().addAll(meterTitle, strengthMeter, strengthTextLabel);
        HBox.setHgrow(meterBox, Priority.ALWAYS);
        meterBox.setAlignment(Pos.CENTER_LEFT);

        // Right: circular score
        scoreDisplay = new ScoreDisplay();

        HBox card = new HBox(16, meterBox, scoreDisplay);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(16));
        card.setAlignment(Pos.CENTER);
        return card;
    }

    // -------------------------------------------------------------------------
    // Criteria Card
    // -------------------------------------------------------------------------

    private VBox buildCriteriaCard() {
        Label title = new Label(L10n.get("criteria.title"));
        title.getStyleClass().addAll("section-label", "text-muted");

        criteriaChecklist = new CriteriaChecklist();

        VBox card = new VBox(10, title, criteriaChecklist);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(16));
        return card;
    }

    // -------------------------------------------------------------------------
    // Metrics Card (Entropy + Crack Time)
    // -------------------------------------------------------------------------

    private VBox buildMetricsCard() {
        Label title = new Label(L10n.get("metrics.title"));
        title.getStyleClass().addAll("section-label", "text-muted");

        // Entropy
        entropyLabel = new Label(L10n.get("metrics.entropy", "0.0", "—"));
        entropyLabel.getStyleClass().addAll("text-secondary");
        entropyLabel.setStyle("-fx-font-size: 12px;");

        Tooltip entropyTip = new Tooltip(L10n.get("metrics.tooltip"));
        Tooltip.install(entropyLabel, entropyTip);

        // Crack time cards
        String crackTooltipText = L10n.get("metrics.tooltip");
        crackOnlineLabel   = metricLabel(L10n.get("metrics.crack.online"), "—", crackTooltipText);
        crackOfflineLabel  = metricLabel(L10n.get("metrics.crack.offline"), "—", crackTooltipText);
        crackGpuLabel      = metricLabel(L10n.get("metrics.crack.gpu"), "—", crackTooltipText);


        HBox crackRow = new HBox(8, crackOnlineLabel, crackOfflineLabel, crackGpuLabel);

        VBox card = new VBox(10, title, entropyLabel, crackRow);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(16));
        return card;
    }

    private VBox metricLabel(String title, String value, String tooltipText) {
        Label t = new Label(title);
        t.getStyleClass().add("text-muted");
        t.setStyle("-fx-font-size: 10px;");

        Label v = new Label(value);
        v.getStyleClass().addAll("text-primary");
        v.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        v.setWrapText(true);

        VBox box = new VBox(2, t, v);
        box.getStyleClass().add("metric-card");
        HBox.setHgrow(box, Priority.ALWAYS);
        if (tooltipText != null) {
            Tooltip.install(box, new Tooltip(tooltipText));
        }
        return box;
    }

    // -------------------------------------------------------------------------
    // Tips Card
    // -------------------------------------------------------------------------

    private VBox buildTipsCard() {
        Label title = new Label(L10n.get("tips.title"));
        title.getStyleClass().addAll("section-label", "text-muted");

        improvementTips = new ImprovementTips();

        VBox card = new VBox(10, title, improvementTips);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(16));
        return card;
    }

    // -------------------------------------------------------------------------
    // Action Bar
    // -------------------------------------------------------------------------

    private HBox buildActionBar() {
        generateButton = new Button(L10n.get("btn.generate"));
        generateButton.getStyleClass().add("btn-primary");
        generateButton.setOnAction(e -> toggleGeneratorPanel());
        generateButton.setTooltip(new Tooltip(L10n.get("btn.generate"))); // use same key or add specifically

        copyButton = new Button(L10n.get("btn.copy"));
        copyButton.getStyleClass().add("btn-secondary");
        copyButton.setOnAction(e -> copyToClipboard());
        copyButton.setTooltip(new Tooltip(L10n.get("btn.copy")));

        settingsButton = new Button("⚙️");
        settingsButton.getStyleClass().add("btn-icon");
        settingsButton.setTooltip(new Tooltip(L10n.get("btn.settings")));
        settingsButton.setOnAction(e -> openSettings());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bar = new HBox(10, generateButton, copyButton, spacer, settingsButton);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    // =========================================================================
    // Core Logic
    // =========================================================================

    private void analyze(String password) {
        lastResult = analyzer.analyze(password);
        updateUI(lastResult);
    }

    private void updateUI(StrengthResult result) {
        int score = result.getScore();
        String strengthText = result.getStrength().getLabel();
        String arcColor = ColorPalette.strengthColor(score);

        // Strength meter
        String meterClass = switch (result.getStrength()) {
            case WEAK      -> "strength-fill-weak";
            case FAIR      -> "strength-fill-fair";
            case GOOD      -> "strength-fill-good";
            case VERY_STRONG -> "strength-fill-strong";
        };
        strengthMeter.setScore(score, meterClass);
        strengthTextLabel.setText(strengthText + "  |  " + L10n.get("strength.score.label", score));
        strengthTextLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + arcColor + ";");

        // Score display
        scoreDisplay.update(score, strengthText, result.getEntropyBits(), arcColor);

        // Criteria checklist
        criteriaChecklist.update(result.getCriteria());

        // Entropy
        double entropy = result.getEntropyBits();
        String entropyDesc = new com.passstrength.model.EntropyCalculator().describeEntropy(entropy);
        entropyLabel.setText(L10n.get("metrics.entropy", String.format("%.1f", entropy), entropyDesc));

        // Crack times
        Map<String, String> ct = result.getCrackTimes();
        updateMetricLabel(crackOnlineLabel, ct.getOrDefault("Online", "—"));
        updateMetricLabel(crackOfflineLabel, ct.getOrDefault("Offline (bcrypt)", "—"));
        updateMetricLabel(crackGpuLabel, ct.getOrDefault("GPU (MD5)", "—"));

        // Input border
        updateInputBorder(result.getStrength());

        // Warnings
        warningBanner.update(result.getWarnings(), result.isCommonPassword());

        // Tips
        improvementTips.update(result.getTips());
    }

    private void updateMetricLabel(VBox container, String value) {
        if (container.getChildren().size() >= 2) {
            Label valueLabel = (Label) container.getChildren().get(1);
            valueLabel.setText(value);
        }
    }

    private void updateInputBorder(StrengthResult.Strength strength) {
        String cls = switch (strength) {
            case WEAK       -> "input-weak";
            case FAIR       -> "input-fair";
            case GOOD       -> "input-good";
            case VERY_STRONG-> "input-strong";
        };
        hiddenField.getStyleClass().removeAll("input-weak","input-fair","input-good","input-strong");
        visibleField.getStyleClass().removeAll("input-weak","input-fair","input-good","input-strong");
        hiddenField.getStyleClass().add(cls);
        visibleField.getStyleClass().add(cls);
    }

    // =========================================================================
    // UI Actions
    // =========================================================================

    private void toggleVisibility() {
        passwordVisible = !passwordVisible;
        visibleField.setVisible(passwordVisible);
        visibleField.setManaged(passwordVisible);
        hiddenField.setVisible(!passwordVisible);
        hiddenField.setManaged(!passwordVisible);
        eyeButton.setText(passwordVisible ? "👁\uFE0F" : "👁");
        eyeButton.setAccessibleText(passwordVisible ? "Password visible" : "Password hidden");
        if (passwordVisible) visibleField.requestFocus();
        else hiddenField.requestFocus();
    }

    private void copyToClipboard() {
        String pw = getPasswordText();
        if (pw.isEmpty()) return;
        try {
            StringSelection selection = new StringSelection(pw);
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, selection);
            copyButton.setText(L10n.get("btn.copied"));
            copyButton.getStyleClass().add("copied");
            PauseTransition pause = new PauseTransition(Duration.seconds(2));
            pause.setOnFinished(e -> {
                copyButton.setText(L10n.get("btn.copy"));
                copyButton.getStyleClass().remove("copied");
            });
            pause.play();
        } catch (Exception e) {
            LOGGER.warning("Clipboard copy failed: " + e.getMessage());
        }
    }

    private void toggleGeneratorPanel() {
        boolean showing = generatorPanelContainer.getChildren().contains(generatorPanel);
        if (showing) {
            generatorPanelContainer.getChildren().clear();
        } else {
            generatorPanelContainer.getChildren().add(generatorPanel);
            // Slide-in animation
            generatorPanel.setTranslateY(-20);
            generatorPanel.setOpacity(0);
            TranslateTransition slide = new TranslateTransition(Duration.millis(250), generatorPanel);
            slide.setToY(0);
            slide.play();
            FadeTransition fade = new FadeTransition(Duration.millis(250), generatorPanel);
            fade.setFromValue(0);
            fade.setToValue(1);
            fade.play();
        }
    }

    private void openSettings() {
        SettingsDialog dialog = new SettingsDialog(ownerStage, currentFontSize, fontSize -> {
            currentFontSize = fontSize;
            applyFontSize(fontSize);
        });
        dialog.show();
    }

    private void applyFontSize(SettingsDialog.FontSize size) {
        double px = switch (size) {
            case SMALL  -> 12;
            case MEDIUM -> 13;
            case LARGE  -> 16;
        };
        ownerStage.getScene().getRoot().setStyle("-fx-font-size: " + px + "px;");
    }

    // =========================================================================
    // Keyboard Shortcuts
    // =========================================================================

    private void setupKeyboardShortcuts() {
        // Alt+V — toggle visibility
        // Ctrl+C — copy
        // Ctrl+G — generate
        // T      — toggle theme
        setOnKeyPressed(event -> {
            if (event.isAltDown() && event.getCode() == KeyCode.V) {
                toggleVisibility();
                event.consume();
            } else if (event.isControlDown() && event.getCode() == KeyCode.G) {
                toggleGeneratorPanel();
                event.consume();
            } else if (event.getCode() == KeyCode.T && !event.isControlDown() && !event.isAltDown()) {
                // Only if not typing in a text field
                if (getScene().getFocusOwner() instanceof TextField ||
                    getScene().getFocusOwner() instanceof PasswordField) return;
                themeManager.toggleTheme();
                themeToggle.setOnToggle(null); // avoid double-toggle
                themeToggle.setOnToggle(() -> themeManager.toggleTheme());
                event.consume();
            }
        });
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    private String getPasswordText() {
        return hiddenField.getText();
    }

    private void setPasswordText(String text) {
        hiddenField.setText(text);
        if (passwordVisible) visibleField.setText(text);
    }
}
