package com.ohmmycode.deadlinemanager.ui;

import com.ohmmycode.deadlinemanager.app.ApplicationContext;
import com.ohmmycode.deadlinemanager.exception.FileStorageException;
import com.ohmmycode.deadlinemanager.model.Deadline;
import com.ohmmycode.deadlinemanager.model.DeadlineComputedState;
import com.ohmmycode.deadlinemanager.service.DeadlineService;
import com.ohmmycode.deadlinemanager.service.DeadlineStatusService;
import com.ohmmycode.deadlinemanager.service.FileStorageService;
import com.ohmmycode.deadlinemanager.service.SettingsService;
import com.ohmmycode.deadlinemanager.ui.components.StatusBadge;
import com.ohmmycode.deadlinemanager.util.DateTimeUtils;
import com.ohmmycode.deadlinemanager.util.I18n;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.function.Consumer;

public class DeadlineDetailView extends VBox {

    private final DeadlineService deadlineService;
    private final DeadlineStatusService statusService;
    private final SettingsService settingsService;
    private final FileStorageService fileStorageService;
    private final Consumer<Deadline> onEdit;
    private final Runnable onBack;
    private final Runnable onChanged;

    private Deadline deadline;
    private final Label titleLabel = new Label();
    private final Label statusBadgeHolder = new Label();
    private final GridPane detailsGrid = new GridPane();

    public DeadlineDetailView(ApplicationContext context,
                              Consumer<Deadline> onEdit,
                              Runnable onBack,
                              Runnable onChanged) {
        this.deadlineService = context.getDeadlineService();
        this.statusService = context.getDeadlineStatusService();
        this.settingsService = context.getSettingsService();
        this.fileStorageService = context.getFileStorageService();
        this.onEdit = onEdit;
        this.onBack = onBack;
        this.onChanged = onChanged;

        getStyleClass().add("content-view");
        setSpacing(16);
        setPadding(new Insets(24));

        titleLabel.getStyleClass().add("view-title");

        detailsGrid.setHgap(16);
        detailsGrid.setVgap(10);
        detailsGrid.getStyleClass().add("detail-grid");

        Button backBtn = new Button(I18n.t("btn.back"));
        backBtn.setOnAction(e -> onBack.run());

        Button editBtn = new Button(I18n.t("btn.edit"));
        editBtn.getStyleClass().add("primary-button");
        editBtn.setOnAction(e -> onEdit.accept(deadline));

        Button completeBtn = new Button(I18n.t("btn.markCompleted"));
        completeBtn.setOnAction(e -> markCompleted());

        Button deleteBtn = new Button(I18n.t("btn.delete"));
        deleteBtn.getStyleClass().add("danger-button");
        deleteBtn.setOnAction(e -> deleteDeadline());

        HBox actions = new HBox(10, backBtn, editBtn, completeBtn, deleteBtn);
        actions.setAlignment(Pos.CENTER_LEFT);

        getChildren().addAll(titleLabel, statusBadgeHolder, detailsGrid, actions);
    }

    public void setDeadline(Deadline deadline) {
        this.deadline = deadline;
        if (deadline == null) {
            return;
        }

        titleLabel.setText(deadline.getTitle());
        LocalDate today = LocalDate.now();
        int dueSoonDays = settingsService.getDueSoonDays();
        DeadlineComputedState state = statusService.computeState(deadline, today, dueSoonDays);
        statusBadgeHolder.setGraphic(StatusBadge.create(state));
        statusBadgeHolder.setText("");

        detailsGrid.getChildren().clear();
        int row = 0;
        addDetail(row++, I18n.t("field.dueDate"), DateTimeUtils.formatDate(deadline.getDueDate()));
        addDetail(row++, I18n.t("field.dueTime"), deadline.getDueTime() != null
                ? DateTimeUtils.formatTime(deadline.getDueTime()) : I18n.t("common.dash"));
        addDetail(row++, I18n.t("field.category"), I18n.category(deadline.getCategory()));
        addDetail(row++, I18n.t("field.priority"), I18n.priority(deadline.getPriority()));
        addDetail(row++, I18n.t("field.status"), I18n.status(deadline.getStatus()));
        addDetail(row++, I18n.t("field.course"), nullToDash(deadline.getCourseName()));
        addDetail(row++, I18n.t("field.tags"), nullToDash(deadline.getTags()));
        addDetail(row++, I18n.t("field.description"), nullToDash(deadline.getDescription()));
        addDetail(row++, I18n.t("field.notes"), nullToDash(deadline.getNotes()));
        addDetail(row++, I18n.t("detail.daysRemaining"), String.valueOf(statusService.daysRemaining(deadline, today)));
        addDetail(row++, I18n.t("detail.reminder"), I18n.t("detail.reminderValue", deadline.getReminderDays()));
        addAttachmentRow(row);
    }

    private void addDetail(int row, String label, String value) {
        Label lbl = new Label(label);
        lbl.getStyleClass().add("form-label");
        Label val = new Label(value);
        val.setWrapText(true);
        detailsGrid.add(lbl, 0, row);
        detailsGrid.add(val, 1, row);
    }

    private void addAttachmentRow(int row) {
        Label lbl = new Label(I18n.t("field.attachment"));
        lbl.getStyleClass().add("form-label");
        detailsGrid.add(lbl, 0, row);

        if (deadline.getAttachmentPath() == null || deadline.getAttachmentPath().isBlank()) {
            detailsGrid.add(new Label(I18n.t("common.dash")), 1, row);
            return;
        }

        String fileName = Path.of(deadline.getAttachmentPath()).getFileName().toString();
        Label fileLabel = new Label(fileName);
        Button openBtn = new Button(I18n.t("btn.open"));
        openBtn.setOnAction(e -> openAttachment());
        HBox box = new HBox(10, fileLabel, openBtn);
        box.setAlignment(Pos.CENTER_LEFT);
        detailsGrid.add(box, 1, row);
    }

    private void openAttachment() {
        try {
            fileStorageService.openAttachment(deadline.getAttachmentPath());
        } catch (FileStorageException ex) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle(I18n.t("dialog.attachmentMissing.title"));
            alert.setHeaderText(null);
            alert.setContentText(ex.getMessage());
            alert.showAndWait();
        }
    }

    private void markCompleted() {
        deadlineService.markCompleted(deadline.getId());
        onChanged.run();
    }

    private void deleteDeadline() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle(I18n.t("dialog.delete.title"));
        confirm.setHeaderText(I18n.t("dialog.delete.header", deadline.getTitle()));
        confirm.setContentText(I18n.t("dialog.delete.content"));
        confirm.showAndWait().ifPresent(result -> {
            if (result == javafx.scene.control.ButtonType.OK) {
                if (deadline.getAttachmentPath() != null) {
                    fileStorageService.deleteAttachment(deadline.getAttachmentPath());
                }
                deadlineService.delete(deadline.getId());
                onBack.run();
                onChanged.run();
            }
        });
    }

    private String nullToDash(String value) {
        return value == null || value.isBlank() ? I18n.t("common.dash") : value;
    }
}
