package com.ohmmycode.deadlinemanager.ui;

import com.ohmmycode.deadlinemanager.app.ApplicationContext;
import com.ohmmycode.deadlinemanager.model.Deadline;
import com.ohmmycode.deadlinemanager.model.DeadlineCategory;
import com.ohmmycode.deadlinemanager.model.DeadlineComputedState;
import com.ohmmycode.deadlinemanager.model.DeadlineStatus;
import com.ohmmycode.deadlinemanager.service.DeadlineService;
import com.ohmmycode.deadlinemanager.service.DeadlineStatusService;
import com.ohmmycode.deadlinemanager.service.SettingsService;
import com.ohmmycode.deadlinemanager.ui.components.StatusBadge;
import com.ohmmycode.deadlinemanager.util.DateTimeUtils;
import com.ohmmycode.deadlinemanager.util.I18n;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;

public class DeadlineListView extends VBox {

    private final DeadlineService deadlineService;
    private final DeadlineStatusService statusService;
    private final SettingsService settingsService;
    private final Consumer<Deadline> onEdit;
    private final Consumer<Deadline> onView;
    private final Runnable onAdd;

    private final TextField searchField = new TextField();
    private final ComboBox<DeadlineCategory> categoryFilter = new ComboBox<>();
    private final ComboBox<DeadlineStatus> statusFilter = new ComboBox<>();
    private final CheckBox showCompleted = new CheckBox(I18n.t("list.showCompleted"));
    private final TableView<DeadlineRow> table = new TableView<>();

    public DeadlineListView(ApplicationContext context,
                            Consumer<Deadline> onEdit,
                            Consumer<Deadline> onView,
                            Runnable onAdd) {
        this.deadlineService = context.getDeadlineService();
        this.statusService = context.getDeadlineStatusService();
        this.settingsService = context.getSettingsService();
        this.onEdit = onEdit;
        this.onView = onView;
        this.onAdd = onAdd;

        getStyleClass().add("content-view");
        setSpacing(16);
        setPadding(new Insets(24));

        Label title = new Label(I18n.t("list.title"));
        title.getStyleClass().add("view-title");

        HBox toolbar = buildToolbar();
        setupTable();

        VBox.setVgrow(table, Priority.ALWAYS);
        getChildren().addAll(title, toolbar, table);
    }

    private HBox buildToolbar() {
        searchField.setPromptText(I18n.t("list.search"));
        searchField.getStyleClass().add("search-field");
        searchField.textProperty().addListener((obs, o, n) -> refresh());

        categoryFilter.getItems().add(null);
        categoryFilter.getItems().addAll(DeadlineCategory.values());
        categoryFilter.setConverter(new StringConverter<>() {
            @Override
            public String toString(DeadlineCategory cat) {
                return cat == null ? I18n.t("filter.allCategories") : I18n.category(cat);
            }

            @Override
            public DeadlineCategory fromString(String s) {
                return null;
            }
        });
        categoryFilter.getSelectionModel().selectFirst();
        categoryFilter.setOnAction(e -> refresh());

        statusFilter.getItems().add(null);
        statusFilter.getItems().addAll(DeadlineStatus.values());
        statusFilter.setConverter(new StringConverter<>() {
            @Override
            public String toString(DeadlineStatus status) {
                return status == null ? I18n.t("filter.allStatuses") : I18n.status(status);
            }

            @Override
            public DeadlineStatus fromString(String s) {
                return null;
            }
        });
        statusFilter.getSelectionModel().selectFirst();
        statusFilter.setOnAction(e -> refresh());

        showCompleted.setSelected(false);
        showCompleted.setOnAction(e -> refresh());

        Button addBtn = new Button(I18n.t("btn.add"));
        addBtn.getStyleClass().add("primary-button");
        addBtn.setOnAction(e -> onAdd.run());

        Button editBtn = new Button(I18n.t("btn.edit"));
        editBtn.setOnAction(e -> {
            DeadlineRow selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                onEdit.accept(selected.getDeadline());
            }
        });

        Button viewBtn = new Button(I18n.t("btn.view"));
        viewBtn.setOnAction(e -> {
            DeadlineRow selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                onView.accept(selected.getDeadline());
            }
        });

        HBox filters = new HBox(10, searchField, categoryFilter, statusFilter, showCompleted);
        filters.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        HBox actions = new HBox(8, addBtn, editBtn, viewBtn);
        actions.setAlignment(Pos.CENTER_RIGHT);

        HBox toolbar = new HBox(12, filters, actions);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(filters, Priority.ALWAYS);
        return toolbar;
    }

    private void setupTable() {
        table.getStyleClass().add("data-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label(I18n.t("list.empty")));

        TableColumn<DeadlineRow, String> titleCol = new TableColumn<>(I18n.t("col.title"));
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));

        TableColumn<DeadlineRow, String> dueCol = new TableColumn<>(I18n.t("col.dueDate"));
        dueCol.setCellValueFactory(new PropertyValueFactory<>("dueDate"));

        TableColumn<DeadlineRow, String> categoryCol = new TableColumn<>(I18n.t("col.category"));
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));

        TableColumn<DeadlineRow, String> priorityCol = new TableColumn<>(I18n.t("col.priority"));
        priorityCol.setCellValueFactory(new PropertyValueFactory<>("priority"));

        TableColumn<DeadlineRow, String> statusCol = new TableColumn<>(I18n.t("col.status"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        TableColumn<DeadlineRow, DeadlineRow> badgeCol = new TableColumn<>(I18n.t("col.computed"));
        badgeCol.setCellValueFactory(param -> new javafx.beans.property.ReadOnlyObjectWrapper<>(param.getValue()));
        badgeCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(DeadlineRow item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    setGraphic(StatusBadge.create(item.getComputedState()));
                }
            }
        });

        table.getColumns().addAll(titleCol, dueCol, categoryCol, priorityCol, statusCol, badgeCol);
        table.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                DeadlineRow selected = table.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    onView.accept(selected.getDeadline());
                }
            }
        });
    }

    public void refresh() {
        boolean includeCompleted = showCompleted.isSelected();
        List<Deadline> deadlines = deadlineService.search(searchField.getText(), includeCompleted);

        DeadlineCategory category = categoryFilter.getValue();
        if (category != null) {
            deadlines = deadlines.stream().filter(d -> d.getCategory() == category).toList();
        }

        DeadlineStatus status = statusFilter.getValue();
        if (status != null) {
            deadlines = deadlines.stream().filter(d -> d.getStatus() == status).toList();
        }

        deadlines = deadlineService.sortByDueDate(deadlines, true);

        LocalDate today = LocalDate.now();
        int dueSoonDays = settingsService.getDueSoonDays();
        ObservableList<DeadlineRow> rows = FXCollections.observableArrayList();
        for (Deadline d : deadlines) {
            rows.add(new DeadlineRow(d, today, dueSoonDays, statusService));
        }
        table.setItems(rows);
    }

    public static class DeadlineRow {
        private final Deadline deadline;
        private final SimpleStringProperty title = new SimpleStringProperty();
        private final SimpleStringProperty dueDate = new SimpleStringProperty();
        private final SimpleStringProperty category = new SimpleStringProperty();
        private final SimpleStringProperty priority = new SimpleStringProperty();
        private final SimpleStringProperty status = new SimpleStringProperty();
        private final DeadlineComputedState computedState;

        public DeadlineRow(Deadline deadline, LocalDate today, int dueSoonDays, DeadlineStatusService statusService) {
            this.deadline = deadline;
            this.title.set(deadline.getTitle());
            this.dueDate.set(DateTimeUtils.formatDate(deadline.getDueDate()));
            this.category.set(I18n.category(deadline.getCategory()));
            this.priority.set(I18n.priority(deadline.getPriority()));
            this.status.set(I18n.status(deadline.getStatus()));
            this.computedState = statusService.computeState(deadline, today, dueSoonDays);
        }

        public Deadline getDeadline() {
            return deadline;
        }

        public String getTitle() {
            return title.get();
        }

        public String getDueDate() {
            return dueDate.get();
        }

        public String getCategory() {
            return category.get();
        }

        public String getPriority() {
            return priority.get();
        }

        public String getStatus() {
            return status.get();
        }

        public DeadlineComputedState getComputedState() {
            return computedState;
        }
    }
}
