package com.ohmmycode.deadlinemanager.ui;

import com.ohmmycode.deadlinemanager.app.ApplicationContext;
import com.ohmmycode.deadlinemanager.model.DashboardStats;
import com.ohmmycode.deadlinemanager.model.Deadline;
import com.ohmmycode.deadlinemanager.model.DeadlineComputedState;
import com.ohmmycode.deadlinemanager.service.DashboardService;
import com.ohmmycode.deadlinemanager.service.DeadlineStatusService;
import com.ohmmycode.deadlinemanager.service.SettingsService;
import com.ohmmycode.deadlinemanager.ui.components.DeadlineCard;
import com.ohmmycode.deadlinemanager.ui.components.StatCard;
import com.ohmmycode.deadlinemanager.util.I18n;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.function.Consumer;

public class DashboardView extends VBox {

    private final DashboardService dashboardService;
    private final DeadlineStatusService statusService;
    private final SettingsService settingsService;
    private final Consumer<Deadline> onDeadlineSelected;

    private final FlowPane statsPane = new FlowPane(12, 12);
    private final VBox progressHolder = new VBox();
    private final VBox overdueSection = new VBox(8);
    private final VBox dueTodaySection = new VBox(8);
    private final VBox dueSoonSection = new VBox(8);
    private final VBox recentSection = new VBox(8);

    public DashboardView(ApplicationContext context, Consumer<Deadline> onDeadlineSelected) {
        this.dashboardService = context.getDashboardService();
        this.statusService = context.getDeadlineStatusService();
        this.settingsService = context.getSettingsService();
        this.onDeadlineSelected = onDeadlineSelected;

        getStyleClass().add("content-view");
        setSpacing(20);
        setPadding(new Insets(24));

        Label title = new Label(I18n.t("dashboard.title"));
        title.getStyleClass().add("view-title");

        String studentName = settingsService.getSettings().getStudentName();
        Label subtitle = new Label(studentName.isBlank()
                ? I18n.t("dashboard.overview")
                : I18n.t("dashboard.welcome", studentName));
        subtitle.getStyleClass().add("view-subtitle");

        statsPane.setPadding(new Insets(8, 0, 8, 0));
        HBox.setHgrow(statsPane, Priority.ALWAYS);

        overdueSection.getStyleClass().add("section-box");
        dueTodaySection.getStyleClass().add("section-box");
        dueSoonSection.getStyleClass().add("section-box");
        recentSection.getStyleClass().add("section-box");

        ScrollPane scroll = new ScrollPane(buildContent());
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("scroll-pane");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        getChildren().addAll(title, subtitle, scroll);
    }

    private VBox buildContent() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(0, 0, 20, 0));
        content.getChildren().addAll(
                progressHolder,
                statsPane,
                section(I18n.t("dashboard.section.overdue"), overdueSection),
                section(I18n.t("dashboard.section.dueToday"), dueTodaySection),
                section(I18n.t("dashboard.section.dueSoon"), dueSoonSection),
                section(I18n.t("dashboard.section.recent"), recentSection)
        );
        return content;
    }

    private VBox buildProgressCard(DashboardStats stats) {
        int total = stats.getTotalDeadlines();
        int completed = stats.getCompletedCount();
        double ratio = total == 0 ? 0 : (double) completed / total;
        int percent = (int) Math.round(ratio * 100);

        Label heading = new Label(I18n.t("dashboard.progress"));
        heading.getStyleClass().add("progress-title");
        Label percentLabel = new Label(percent + "%");
        percentLabel.getStyleClass().add("progress-percent");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox top = new HBox(8, heading, spacer, percentLabel);
        top.setAlignment(Pos.CENTER_LEFT);

        ProgressBar bar = new ProgressBar(ratio);
        bar.setMaxWidth(Double.MAX_VALUE);

        Label detail = new Label(I18n.t("dashboard.progressDetail", completed, total));
        detail.getStyleClass().add("progress-detail");

        VBox card = new VBox(10, top, bar, detail);
        card.getStyleClass().add("progress-card");
        return card;
    }

    private VBox section(String heading, VBox body) {
        Label label = new Label(heading);
        label.getStyleClass().add("section-title");
        body.setPadding(new Insets(12));
        body.setSpacing(8);
        VBox box = new VBox(8, label, body);
        return box;
    }

    public void refresh() {
        LocalDate today = LocalDate.now();
        int dueSoonDays = settingsService.getDueSoonDays();
        DashboardStats stats = dashboardService.computeStats(today);

        progressHolder.getChildren().setAll(buildProgressCard(stats));

        statsPane.getChildren().clear();
        statsPane.getChildren().addAll(
                new StatCard(I18n.t("stat.total"), String.valueOf(stats.getTotalDeadlines()), "stat-total"),
                new StatCard(I18n.t("stat.completed"), String.valueOf(stats.getCompletedCount()), "stat-completed"),
                new StatCard(I18n.t("stat.overdue"), String.valueOf(stats.getOverdueCount()), "stat-overdue"),
                new StatCard(I18n.t("stat.dueToday"), String.valueOf(stats.getDueTodayCount()), "stat-due-today"),
                new StatCard(I18n.t("stat.dueSoon"), String.valueOf(stats.getDueSoonCount()), "stat-due-soon"),
                new StatCard(I18n.t("stat.upcoming"), String.valueOf(stats.getUpcomingCount()), "stat-upcoming"),
                new StatCard(I18n.t("stat.inProgress"), String.valueOf(stats.getInProgressCount()), "stat-progress"),
                new StatCard(I18n.t("stat.notStarted"), String.valueOf(stats.getNotStartedCount()), "stat-not-started")
        );

        populateSection(overdueSection, stats.getOverdueDeadlines(), today, dueSoonDays);
        populateSection(dueTodaySection, stats.getDueTodayDeadlines(), today, dueSoonDays);
        populateSection(dueSoonSection, stats.getDueSoonDeadlines(), today, dueSoonDays);
        populateSection(recentSection, stats.getRecentDeadlines(), today, dueSoonDays);
    }

    private void populateSection(VBox section, java.util.List<Deadline> deadlines, LocalDate today, int dueSoonDays) {
        section.getChildren().clear();
        if (deadlines.isEmpty()) {
            Label empty = new Label(I18n.t("dashboard.empty"));
            empty.getStyleClass().add("empty-label");
            section.getChildren().add(empty);
            return;
        }
        for (Deadline deadline : deadlines) {
            DeadlineComputedState state = statusService.computeState(deadline, today, dueSoonDays);
            long days = statusService.daysRemaining(deadline, today);
            DeadlineCard card = new DeadlineCard(deadline, state, days);
            card.setOnMouseClicked(e -> onDeadlineSelected.accept(deadline));
            card.setAlignment(Pos.CENTER_LEFT);
            section.getChildren().add(card);
        }
    }
}
