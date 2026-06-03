package com.ohmmycode.deadlinemanager.ui;

import com.ohmmycode.deadlinemanager.app.ApplicationContext;
import com.ohmmycode.deadlinemanager.model.ActivityLog;
import com.ohmmycode.deadlinemanager.model.Deadline;
import com.ohmmycode.deadlinemanager.model.DeadlineCategory;
import com.ohmmycode.deadlinemanager.model.DeadlineStatus;
import com.ohmmycode.deadlinemanager.model.DashboardStats;
import com.ohmmycode.deadlinemanager.service.ActivityLogService;
import com.ohmmycode.deadlinemanager.service.DashboardService;
import com.ohmmycode.deadlinemanager.service.DeadlineService;
import com.ohmmycode.deadlinemanager.service.ExportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ohmmycode.deadlinemanager.util.DateTimeUtils;
import com.ohmmycode.deadlinemanager.util.I18n;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.awt.Desktop;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public class ReportsView extends VBox {

    private static final Logger LOGGER = LoggerFactory.getLogger(ReportsView.class);

    private final DeadlineService deadlineService;
    private final DashboardService dashboardService;
    private final ExportService exportService;
    private final ActivityLogService activityLogService;

    private final ListView<String> activityList = new ListView<>();
    private final HBox chartsRow = new HBox(16);

    public ReportsView(ApplicationContext context) {
        this.deadlineService = context.getDeadlineService();
        this.dashboardService = context.getDashboardService();
        this.exportService = context.getExportService();
        this.activityLogService = context.getActivityLogService();

        getStyleClass().add("content-view");
        setSpacing(16);
        setPadding(new Insets(24));

        Label title = new Label(I18n.t("reports.title"));
        title.getStyleClass().add("view-title");

        Label exportLabel = new Label(I18n.t("reports.exportAll"));
        exportLabel.getStyleClass().add("section-title");

        Button csvBtn = new Button(I18n.t("reports.exportCsv"));
        csvBtn.getStyleClass().add("primary-button");
        csvBtn.setOnAction(e -> exportCsv());

        Button pdfBtn = new Button(I18n.t("reports.exportPdf"));
        pdfBtn.setOnAction(e -> exportPdf());

        Button openExportsBtn = new Button(I18n.t("reports.openFolder"));
        openExportsBtn.setOnAction(e -> openFolder(exportService.getExportsDir()));

        HBox exportButtons = new HBox(10, csvBtn, pdfBtn, openExportsBtn);
        exportButtons.setAlignment(Pos.CENTER_LEFT);

        chartsRow.setAlignment(Pos.CENTER_LEFT);

        Label activityLabel = new Label(I18n.t("reports.recentActivity"));
        activityLabel.getStyleClass().add("section-title");

        activityList.getStyleClass().add("activity-list");
        activityList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item);
            }
        });
        VBox.setVgrow(activityList, Priority.ALWAYS);

        getChildren().addAll(title, exportLabel, exportButtons, chartsRow, activityLabel, activityList);
    }

    public void refresh() {
        rebuildCharts();

        List<ActivityLog> logs = activityLogService.findRecent(50);
        activityList.getItems().clear();
        for (ActivityLog log : logs) {
            activityList.getItems().add(String.format("[%s] %s - %s",
                    DateTimeUtils.formatDateTime(log.getCreatedAt()),
                    log.getActionType(),
                    log.getDescription()));
        }
    }

    private void rebuildCharts() {
        List<Deadline> all = deadlineService.findAll(true);

        PieChart categoryChart = new PieChart();
        categoryChart.setTitle(I18n.t("reports.byCategory"));
        for (DeadlineCategory category : DeadlineCategory.values()) {
            long count = all.stream().filter(d -> d.getCategory() == category).count();
            if (count > 0) {
                categoryChart.getData().add(new PieChart.Data(I18n.category(category), count));
            }
        }

        PieChart statusChart = new PieChart();
        statusChart.setTitle(I18n.t("reports.byStatus"));
        for (DeadlineStatus status : DeadlineStatus.values()) {
            long count = all.stream().filter(d -> d.getStatus() == status).count();
            if (count > 0) {
                statusChart.getData().add(new PieChart.Data(I18n.status(status), count));
            }
        }

        for (PieChart chart : new PieChart[]{categoryChart, statusChart}) {
            chart.setPrefSize(380, 290);
            chart.setLabelsVisible(true);
            HBox.setHgrow(chart, Priority.ALWAYS);
        }
        chartsRow.getChildren().setAll(categoryChart, statusChart);
    }

    private void exportCsv() {
        try {
            List<Deadline> deadlines = deadlineService.findAll(true);
            Path path = exportService.exportToCsv(deadlines);
            showExportSuccess("CSV", path);
            refresh();
        } catch (RuntimeException ex) {
            LOGGER.error("CSV export failed from Reports view", ex);
            showExportError("CSV", ex);
        }
    }

    private void exportPdf() {
        try {
            DashboardStats stats = dashboardService.computeStats(LocalDate.now());
            Path path = exportService.exportReportToPdf(stats, LocalDate.now());
            showExportSuccess("PDF", path);
            refresh();
        } catch (RuntimeException ex) {
            LOGGER.error("PDF export failed from Reports view", ex);
            showExportError("PDF", ex);
        }
    }

    private void showExportSuccess(String type, Path path) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(I18n.t("export.complete.title"));
        alert.setHeaderText(I18n.t("export.complete.header", type));
        alert.setContentText(path.toAbsolutePath().toString());
        alert.showAndWait();
    }

    private void showExportError(String type, Throwable ex) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(I18n.t("export.error.title"));
        alert.setHeaderText(I18n.t("export.error.header", type));
        alert.setContentText(I18n.t("export.error.content", ex.getMessage()));
        alert.showAndWait();
    }

    private void openFolder(Path folder) {
        try {
            Desktop.getDesktop().open(folder.toFile());
        } catch (Exception ex) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle(I18n.t("export.openFolder.errorTitle"));
            alert.setContentText(I18n.t("export.openFolder.errorContent", folder.toString()));
            alert.showAndWait();
        }
    }
}
