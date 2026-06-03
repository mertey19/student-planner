package com.ohmmycode.deadlinemanager.ui;

import com.ohmmycode.deadlinemanager.app.ApplicationContext;
import com.ohmmycode.deadlinemanager.exception.ValidationException;
import com.ohmmycode.deadlinemanager.model.Deadline;
import com.ohmmycode.deadlinemanager.model.DeadlineCategory;
import com.ohmmycode.deadlinemanager.model.DeadlinePriority;
import com.ohmmycode.deadlinemanager.model.DeadlineStatus;
import com.ohmmycode.deadlinemanager.service.DeadlineService;
import com.ohmmycode.deadlinemanager.service.FileStorageService;
import com.ohmmycode.deadlinemanager.service.SettingsService;
import com.ohmmycode.deadlinemanager.util.I18n;
import com.ohmmycode.deadlinemanager.util.ValidationUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.function.Consumer;
import java.util.function.Function;

public class DeadlineFormView extends VBox {

    private final DeadlineService deadlineService;
    private final FileStorageService fileStorageService;
    private final SettingsService settingsService;
    private final Runnable onSaved;
    private final Consumer<Deadline> onCancel;

    private Deadline editing;
    private Path pendingAttachment;

    private final Label formTitle = new Label();
    private final TextField titleField = new TextField();
    private final TextArea descriptionArea = new TextArea();
    private final DatePicker dueDatePicker = new DatePicker();
    private final TextField dueTimeField = new TextField();
    private final ComboBox<DeadlineCategory> categoryBox = new ComboBox<>();
    private final ComboBox<DeadlinePriority> priorityBox = new ComboBox<>();
    private final ComboBox<DeadlineStatus> statusBox = new ComboBox<>();
    private final TextField courseField = new TextField();
    private final TextField tagsField = new TextField();
    private final TextArea notesArea = new TextArea();
    private final Spinner<Integer> reminderSpinner = new Spinner<>();
    private final Label attachmentLabel = new Label(I18n.t("form.noAttachment"));
    private final Label errorLabel = new Label();

    public DeadlineFormView(ApplicationContext context, Runnable onSaved, Consumer<Deadline> onCancel) {
        this.deadlineService = context.getDeadlineService();
        this.fileStorageService = context.getFileStorageService();
        this.settingsService = context.getSettingsService();
        this.onSaved = onSaved;
        this.onCancel = onCancel;

        getStyleClass().add("content-view");
        setSpacing(16);
        setPadding(new Insets(24));

        formTitle.setText(I18n.t("form.title.new"));
        formTitle.getStyleClass().add("view-title");

        errorLabel.getStyleClass().add("error-label");
        errorLabel.setWrapText(true);

        GridPane form = buildForm();
        HBox buttons = buildButtons();

        getChildren().addAll(formTitle, errorLabel, form, buttons);
    }

    private GridPane buildForm() {
        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(14);
        grid.getStyleClass().add("form-grid");
        grid.setMaxWidth(660);

        ColumnConstraints labelCol = new ColumnConstraints();
        labelCol.setMinWidth(135);
        labelCol.setPrefWidth(150);
        ColumnConstraints fieldCol = new ColumnConstraints();
        fieldCol.setHgrow(Priority.ALWAYS);
        fieldCol.setFillWidth(true);
        grid.getColumnConstraints().addAll(labelCol, fieldCol);

        categoryBox.getItems().addAll(DeadlineCategory.values());
        categoryBox.setConverter(enumConverter(I18n::category, DeadlineCategory.OTHER));
        priorityBox.getItems().addAll(DeadlinePriority.values());
        priorityBox.setConverter(enumConverter(I18n::priority, DeadlinePriority.MEDIUM));
        statusBox.getItems().addAll(DeadlineStatus.values());
        statusBox.setConverter(enumConverter(I18n::status, DeadlineStatus.NOT_STARTED));
        reminderSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 365,
                settingsService.getSettings().getDefaultReminderDays()));

        categoryBox.setMaxWidth(Double.MAX_VALUE);
        priorityBox.setMaxWidth(Double.MAX_VALUE);
        statusBox.setMaxWidth(Double.MAX_VALUE);
        reminderSpinner.setMaxWidth(Double.MAX_VALUE);
        dueDatePicker.setMaxWidth(Double.MAX_VALUE);

        dueTimeField.setPromptText(I18n.t("form.timePrompt"));
        tagsField.setPromptText(I18n.t("form.tagsPrompt"));
        descriptionArea.setPrefRowCount(3);
        notesArea.setPrefRowCount(3);

        int row = 0;
        addRow(grid, row++, I18n.t("field.title") + " *", titleField);
        addRow(grid, row++, I18n.t("field.description"), descriptionArea);
        addRow(grid, row++, I18n.t("field.dueDate") + " *", dueDatePicker);
        addRow(grid, row++, I18n.t("field.dueTime"), dueTimeField);
        addRow(grid, row++, I18n.t("field.category"), categoryBox);
        addRow(grid, row++, I18n.t("field.priority"), priorityBox);
        addRow(grid, row++, I18n.t("field.status"), statusBox);
        addRow(grid, row++, I18n.t("field.course"), courseField);
        addRow(grid, row++, I18n.t("field.tags"), tagsField);
        addRow(grid, row++, I18n.t("field.reminderDays"), reminderSpinner);
        addRow(grid, row++, I18n.t("field.notes"), notesArea);

        Button attachBtn = new Button(I18n.t("form.chooseAttachment"));
        attachBtn.setOnAction(e -> chooseAttachment());
        HBox attachBox = new HBox(10, attachBtn, attachmentLabel);
        attachBox.setAlignment(Pos.CENTER_LEFT);
        addRow(grid, row, I18n.t("field.attachment"), attachBox);

        return grid;
    }

    private <T> StringConverter<T> enumConverter(Function<T, String> labeller, T fallback) {
        return new StringConverter<>() {
            @Override
            public String toString(T value) {
                return value == null ? "" : labeller.apply(value);
            }

            @Override
            public T fromString(String s) {
                return fallback;
            }
        };
    }

    private void addRow(GridPane grid, int row, String label, javafx.scene.Node field) {
        Label lbl = new Label(label);
        lbl.getStyleClass().add("form-label");
        grid.add(lbl, 0, row);
        grid.add(field, 1, row);
        GridPane.setHgrow(field, Priority.ALWAYS);
    }

    private HBox buildButtons() {
        Button saveBtn = new Button(I18n.t("btn.save"));
        saveBtn.getStyleClass().add("primary-button");
        saveBtn.setOnAction(e -> save());

        Button cancelBtn = new Button(I18n.t("btn.cancel"));
        cancelBtn.setOnAction(e -> onCancel.accept(editing));

        HBox box = new HBox(10, saveBtn, cancelBtn);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    public void setDeadline(Deadline deadline) {
        this.editing = deadline;
        this.pendingAttachment = null;
        errorLabel.setText("");

        if (deadline == null) {
            formTitle.setText(I18n.t("form.title.new"));
            titleField.clear();
            descriptionArea.clear();
            dueDatePicker.setValue(LocalDate.now().plusDays(7));
            dueTimeField.clear();
            categoryBox.setValue(DeadlineCategory.ASSIGNMENT);
            priorityBox.setValue(DeadlinePriority.MEDIUM);
            statusBox.setValue(DeadlineStatus.NOT_STARTED);
            courseField.clear();
            tagsField.clear();
            notesArea.clear();
            reminderSpinner.getValueFactory().setValue(settingsService.getSettings().getDefaultReminderDays());
            attachmentLabel.setText(I18n.t("form.noAttachment"));
            return;
        }

        formTitle.setText(I18n.t("form.title.edit"));
        titleField.setText(deadline.getTitle());
        descriptionArea.setText(deadline.getDescription());
        dueDatePicker.setValue(deadline.getDueDate());
        dueTimeField.setText(deadline.getDueTime() != null ? deadline.getDueTime().toString() : "");
        categoryBox.setValue(deadline.getCategory());
        priorityBox.setValue(deadline.getPriority());
        statusBox.setValue(deadline.getStatus());
        courseField.setText(deadline.getCourseName());
        tagsField.setText(deadline.getTags());
        notesArea.setText(deadline.getNotes());
        reminderSpinner.getValueFactory().setValue(deadline.getReminderDays());
        attachmentLabel.setText(deadline.getAttachmentPath() != null
                ? Path.of(deadline.getAttachmentPath()).getFileName().toString()
                : I18n.t("form.noAttachment"));
    }

    private void chooseAttachment() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(I18n.t("form.chooserTitle"));
        var file = chooser.showOpenDialog(getScene().getWindow());
        if (file != null) {
            pendingAttachment = file.toPath();
            attachmentLabel.setText(file.getName());
        }
    }

    private void save() {
        errorLabel.setText("");
        try {
            Deadline deadline = editing != null ? editing : new Deadline();
            deadline.setTitle(titleField.getText().trim());
            deadline.setDescription(descriptionArea.getText());
            deadline.setDueDate(dueDatePicker.getValue());
            deadline.setDueTime(parseTime(dueTimeField.getText()));
            deadline.setCategory(categoryBox.getValue() != null ? categoryBox.getValue() : DeadlineCategory.OTHER);
            deadline.setPriority(priorityBox.getValue() != null ? priorityBox.getValue() : DeadlinePriority.MEDIUM);
            deadline.setStatus(statusBox.getValue() != null ? statusBox.getValue() : DeadlineStatus.NOT_STARTED);
            deadline.setCourseName(courseField.getText());
            deadline.setTags(tagsField.getText());
            deadline.setNotes(notesArea.getText());
            deadline.setReminderDays(reminderSpinner.getValue());

            var errors = ValidationUtils.collectDeadlineErrors(deadline);
            if (!errors.isEmpty()) {
                errorLabel.setText(String.join("\n", errors));
                return;
            }

            if (pendingAttachment != null) {
                if (deadline.getAttachmentPath() != null) {
                    fileStorageService.deleteAttachment(deadline.getAttachmentPath());
                }
                deadline.setAttachmentPath(fileStorageService.storeAttachment(pendingAttachment));
            }

            if (deadline.getId() == null) {
                deadlineService.create(deadline);
            } else {
                deadlineService.update(deadline);
            }
            onSaved.run();
        } catch (ValidationException ex) {
            errorLabel.setText(ex.getMessage());
        } catch (Exception ex) {
            errorLabel.setText(I18n.t("form.saveError", ex.getMessage()));
        }
    }

    private LocalTime parseTime(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        return LocalTime.parse(text.trim());
    }
}
