package com.ohmmycode.deadlinemanager.ui;

import com.ohmmycode.deadlinemanager.app.ApplicationContext;
import com.ohmmycode.deadlinemanager.model.Deadline;
import com.ohmmycode.deadlinemanager.model.DeadlineComputedState;
import com.ohmmycode.deadlinemanager.service.DeadlineService;
import com.ohmmycode.deadlinemanager.service.DeadlineStatusService;
import com.ohmmycode.deadlinemanager.service.SettingsService;
import com.ohmmycode.deadlinemanager.ui.components.DeadlineCard;
import com.ohmmycode.deadlinemanager.util.DateTimeUtils;
import com.ohmmycode.deadlinemanager.util.I18n;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class WeeklyPlannerView extends VBox {

    private final DeadlineService deadlineService;
    private final DeadlineStatusService statusService;
    private final SettingsService settingsService;
    private final Consumer<Deadline> onDeadlineSelected;

    private LocalDate weekStart = DateTimeUtils.startOfWeek(LocalDate.now());
    private final Label weekLabel = new Label();
    private final HBox weekColumns = new HBox(10);

    public WeeklyPlannerView(ApplicationContext context, Consumer<Deadline> onDeadlineSelected) {
        this.deadlineService = context.getDeadlineService();
        this.statusService = context.getDeadlineStatusService();
        this.settingsService = context.getSettingsService();
        this.onDeadlineSelected = onDeadlineSelected;

        getStyleClass().add("content-view");
        setSpacing(16);
        setPadding(new Insets(24));

        Label title = new Label(I18n.t("weekly.title"));
        title.getStyleClass().add("view-title");

        Button prev = new Button("◀ " + I18n.t("weekly.prevWeek"));
        Button next = new Button(I18n.t("weekly.nextWeek") + " ▶");
        Button today = new Button(I18n.t("weekly.thisWeek"));
        prev.setOnAction(e -> { weekStart = weekStart.minusWeeks(1); refresh(); });
        next.setOnAction(e -> { weekStart = weekStart.plusWeeks(1); refresh(); });
        today.setOnAction(e -> { weekStart = DateTimeUtils.startOfWeek(LocalDate.now()); refresh(); });

        weekLabel.getStyleClass().add("view-subtitle");
        HBox nav = new HBox(12, prev, weekLabel, next, today);
        nav.setAlignment(Pos.CENTER_LEFT);

        weekColumns.setFillHeight(true);
        HBox.setHgrow(weekColumns, Priority.ALWAYS);

        ScrollPane scroll = new ScrollPane(weekColumns);
        scroll.setFitToHeight(true);
        scroll.setFitToWidth(true);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        getChildren().addAll(title, nav, scroll);
    }

    public void refresh() {
        LocalDate weekEnd = weekStart.plusDays(6);
        weekLabel.setText(DateTimeUtils.formatDate(weekStart) + " — " + DateTimeUtils.formatDate(weekEnd));

        List<Deadline> deadlines = deadlineService.findByDateRange(weekStart, weekEnd);
        Map<LocalDate, List<Deadline>> byDay = deadlines.stream()
                .collect(Collectors.groupingBy(Deadline::getDueDate));

        weekColumns.getChildren().clear();
        LocalDate today = LocalDate.now();
        int dueSoonDays = settingsService.getDueSoonDays();

        for (int i = 0; i < 7; i++) {
            LocalDate day = weekStart.plusDays(i);
            VBox column = new VBox(8);
            column.getStyleClass().add("week-column");
            column.setPadding(new Insets(10));
            HBox.setHgrow(column, Priority.ALWAYS);
            if (day.equals(today)) {
                column.getStyleClass().add("week-column-today");
            }

            Label dayHeader = new Label(day.getDayOfWeek().getDisplayName(TextStyle.SHORT, I18n.locale())
                    + " " + day.getDayOfMonth());
            dayHeader.getStyleClass().add("week-day-header");
            column.getChildren().add(dayHeader);

            List<Deadline> dayDeadlines = byDay.getOrDefault(day, List.of()).stream()
                    .sorted(Comparator.comparing(Deadline::getPriority).reversed())
                    .toList();

            if (dayDeadlines.isEmpty()) {
                Label empty = new Label(I18n.t("weekly.noDeadlines"));
                empty.getStyleClass().add("empty-label");
                column.getChildren().add(empty);
            } else {
                for (Deadline d : dayDeadlines) {
                    DeadlineComputedState state = statusService.computeState(d, today, dueSoonDays);
                    DeadlineCard card = new DeadlineCard(d, state, statusService.daysRemaining(d, today));
                    card.setOnMouseClicked(e -> onDeadlineSelected.accept(d));
                    column.getChildren().add(card);
                }
            }
            weekColumns.getChildren().add(column);
        }
    }
}
