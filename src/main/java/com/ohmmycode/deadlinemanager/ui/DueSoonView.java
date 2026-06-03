package com.ohmmycode.deadlinemanager.ui;

import com.ohmmycode.deadlinemanager.app.ApplicationContext;
import com.ohmmycode.deadlinemanager.model.Deadline;
import com.ohmmycode.deadlinemanager.model.DeadlineComputedState;
import com.ohmmycode.deadlinemanager.service.DashboardService;
import com.ohmmycode.deadlinemanager.service.DeadlineStatusService;
import com.ohmmycode.deadlinemanager.service.SettingsService;
import com.ohmmycode.deadlinemanager.ui.components.DeadlineCard;
import com.ohmmycode.deadlinemanager.util.I18n;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;

public class DueSoonView extends VBox {

    private final DashboardService dashboardService;
    private final DeadlineStatusService statusService;
    private final SettingsService settingsService;
    private final Consumer<Deadline> onDeadlineSelected;

    private final VBox listBox = new VBox(10);
    private final Label subtitle = new Label();

    public DueSoonView(ApplicationContext context, Consumer<Deadline> onDeadlineSelected) {
        this.dashboardService = context.getDashboardService();
        this.statusService = context.getDeadlineStatusService();
        this.settingsService = context.getSettingsService();
        this.onDeadlineSelected = onDeadlineSelected;

        getStyleClass().add("content-view");
        setSpacing(16);
        setPadding(new Insets(24));

        Label title = new Label(I18n.t("dueSoon.title"));
        title.getStyleClass().add("view-title");

        subtitle.getStyleClass().add("view-subtitle");
        subtitle.setText(I18n.t("dueSoon.subtitle", settingsService.getDueSoonDays()));

        listBox.setPadding(new Insets(8, 0, 0, 0));
        ScrollPane scroll = new ScrollPane(listBox);
        scroll.setFitToWidth(true);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        getChildren().addAll(title, subtitle, scroll);
    }

    public void refresh() {
        LocalDate today = LocalDate.now();
        int dueSoonDays = settingsService.getDueSoonDays();
        subtitle.setText(I18n.t("dueSoon.subtitle", dueSoonDays));
        List<Deadline> dueSoon = dashboardService.getDueSoonDeadlines(today);
        List<Deadline> overdue = dashboardService.getOverdueDeadlines(today);

        listBox.getChildren().clear();

        if (!overdue.isEmpty()) {
            Label overdueHeader = new Label(I18n.t("dueSoon.overdue"));
            overdueHeader.getStyleClass().add("section-title");
            listBox.getChildren().add(overdueHeader);
            for (Deadline d : overdue) {
                addCard(d, today, dueSoonDays, DeadlineComputedState.OVERDUE);
            }
        }

        Label dueSoonHeader = new Label(I18n.t("dueSoon.section"));
        dueSoonHeader.getStyleClass().add("section-title");
        listBox.getChildren().add(dueSoonHeader);

        if (dueSoon.isEmpty()) {
            Label empty = new Label(I18n.t("dueSoon.empty"));
            empty.getStyleClass().add("empty-label");
            listBox.getChildren().add(empty);
        } else {
            for (Deadline d : dueSoon) {
                DeadlineComputedState state = statusService.computeState(d, today, dueSoonDays);
                addCard(d, today, dueSoonDays, state);
            }
        }
    }

    private void addCard(Deadline d, LocalDate today, int dueSoonDays, DeadlineComputedState state) {
        DeadlineCard card = new DeadlineCard(d, state, statusService.daysRemaining(d, today));
        card.setOnMouseClicked(e -> onDeadlineSelected.accept(d));
        listBox.getChildren().add(card);
    }
}
