package com.ohmmycode.deadlinemanager.ui;

import com.ohmmycode.deadlinemanager.app.ApplicationContext;
import com.ohmmycode.deadlinemanager.exception.ValidationException;
import com.ohmmycode.deadlinemanager.model.AppSettings;
import com.ohmmycode.deadlinemanager.service.SettingsService;
import com.ohmmycode.deadlinemanager.util.I18n;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

public class SettingsView extends VBox {

    private final SettingsService settingsService;
    private final Runnable onSettingsSaved;
    private final Runnable onLanguageChanged;

    private final TextField studentNameField = new TextField();
    private final Spinner<Integer> dueSoonSpinner = new Spinner<>();
    private final Spinner<Integer> reminderSpinner = new Spinner<>();
    private final ComboBox<String> languageBox = new ComboBox<>();
    private final Label messageLabel = new Label();

    public SettingsView(ApplicationContext context, Runnable onSettingsSaved, Runnable onLanguageChanged) {
        this.settingsService = context.getSettingsService();
        this.onSettingsSaved = onSettingsSaved;
        this.onLanguageChanged = onLanguageChanged;

        getStyleClass().add("content-view");
        setSpacing(16);
        setPadding(new Insets(24));

        Label title = new Label(I18n.t("settings.title"));
        title.getStyleClass().add("view-title");

        AppSettings settings = settingsService.getSettings();
        dueSoonSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 30, settings.getDueSoonDays()));
        reminderSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 365, settings.getDefaultReminderDays()));
        studentNameField.setText(settings.getStudentName());

        languageBox.getItems().addAll(I18n.TR, I18n.EN);
        languageBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(String code) {
                return I18n.TR.equals(code) ? "Türkçe" : "English";
            }

            @Override
            public String fromString(String s) {
                return "Türkçe".equals(s) ? I18n.TR : I18n.EN;
            }
        });
        languageBox.setValue(I18n.TR.equalsIgnoreCase(settings.getLanguage()) ? I18n.TR : I18n.EN);

        messageLabel.getStyleClass().add("success-label");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(14);
        grid.getStyleClass().add("form-grid");

        addRow(grid, 0, I18n.t("settings.studentName"), studentNameField);
        addRow(grid, 1, I18n.t("settings.dueSoonThreshold"), dueSoonSpinner);
        addRow(grid, 2, I18n.t("settings.defaultReminder"), reminderSpinner);
        addRow(grid, 3, I18n.t("settings.language"), languageBox);

        Button saveBtn = new Button(I18n.t("settings.saveBtn"));
        saveBtn.getStyleClass().add("primary-button");
        saveBtn.setOnAction(e -> save());

        HBox actions = new HBox(saveBtn);
        actions.setAlignment(Pos.CENTER_LEFT);

        getChildren().addAll(title, grid, actions, messageLabel);
    }

    private void addRow(GridPane grid, int row, String label, javafx.scene.Node field) {
        Label lbl = new Label(label);
        lbl.getStyleClass().add("form-label");
        grid.add(lbl, 0, row);
        grid.add(field, 1, row);
        GridPane.setHgrow(field, Priority.ALWAYS);
    }

    private void save() {
        messageLabel.setText("");
        try {
            AppSettings settings = settingsService.getSettings();
            String previousLanguage = settings.getLanguage();
            String chosenLanguage = languageBox.getValue() == null ? I18n.TR : languageBox.getValue();

            settings.setStudentName(studentNameField.getText().trim());
            settings.setDueSoonDays(dueSoonSpinner.getValue());
            settings.setDefaultReminderDays(reminderSpinner.getValue());
            settings.setLanguage(chosenLanguage);
            settingsService.saveSettings(settings);

            if (!chosenLanguage.equalsIgnoreCase(previousLanguage)) {
                I18n.setLanguage(chosenLanguage);
                onLanguageChanged.run();
            } else {
                messageLabel.setText(I18n.t("settings.saved"));
                onSettingsSaved.run();
            }
        } catch (ValidationException ex) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle(I18n.t("settings.validationTitle"));
            alert.setContentText(ex.getMessage());
            alert.showAndWait();
        }
    }

    public void refresh() {
        AppSettings settings = settingsService.getSettings();
        studentNameField.setText(settings.getStudentName());
        dueSoonSpinner.getValueFactory().setValue(settings.getDueSoonDays());
        reminderSpinner.getValueFactory().setValue(settings.getDefaultReminderDays());
        languageBox.setValue(I18n.TR.equalsIgnoreCase(settings.getLanguage()) ? I18n.TR : I18n.EN);
    }
}
