package com.ohmmycode.deadlinemanager.ui;

import com.ohmmycode.deadlinemanager.app.ApplicationContext;
import com.ohmmycode.deadlinemanager.model.Deadline;
import com.ohmmycode.deadlinemanager.util.I18n;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class MainWindow {

    private final ApplicationContext context;
    private final Stage stage;
    private final BorderPane root = new BorderPane();
    private final VBox sidebar = new VBox(6);
    private final BorderPane contentArea = new BorderPane();
    private final List<Button> navButtons = new ArrayList<>();

    private DashboardView dashboardView;
    private DeadlineListView deadlineListView;
    private DeadlineFormView deadlineFormView;
    private DeadlineDetailView deadlineDetailView;
    private CalendarView calendarView;
    private WeeklyPlannerView weeklyPlannerView;
    private DueSoonView dueSoonView;
    private ReportsView reportsView;
    private SettingsView settingsView;

    private Button dueSoonNavButton;

    public MainWindow(ApplicationContext context, Stage stage) {
        this.context = context;
        this.stage = stage;
        root.getStyleClass().add("main-window");
        root.setLeft(sidebar);
        root.setCenter(contentArea);
        build();
    }

    private void build() {
        buildSidebar();
        initViews();
    }

    /** Recreates the whole UI; used after a language change so every view re-reads I18n. */
    public void rebuild() {
        build();
        stage.setTitle(I18n.t("window.title"));
        showDashboard();
    }

    private void initViews() {
        dashboardView = new DashboardView(context, this::showDetail);
        deadlineListView = new DeadlineListView(context, this::showEditForm, this::showDetail, this::showAddForm);
        deadlineFormView = new DeadlineFormView(context, this::onFormSaved, d -> showDeadlineList());
        deadlineDetailView = new DeadlineDetailView(context, this::showEditForm, this::showDeadlineList, this::refreshAll);
        calendarView = new CalendarView(context, this::showDetail);
        weeklyPlannerView = new WeeklyPlannerView(context, this::showDetail);
        dueSoonView = new DueSoonView(context, this::showDetail);
        reportsView = new ReportsView(context);
        settingsView = new SettingsView(context, this::refreshAll, this::rebuild);
    }

    private void buildSidebar() {
        sidebar.getChildren().clear();
        navButtons.clear();

        sidebar.getStyleClass().add("sidebar");
        sidebar.setPadding(new Insets(22, 14, 18, 14));
        sidebar.setPrefWidth(232);

        Label appTitle = new Label(I18n.t("app.title"));
        appTitle.getStyleClass().add("app-title");
        Label appSubtitle = new Label(I18n.t("app.subtitle"));
        appSubtitle.getStyleClass().add("app-subtitle");

        VBox header = new VBox(2, appTitle, appSubtitle);
        header.getStyleClass().add("sidebar-header");
        header.setPadding(new Insets(0, 0, 18, 6));

        sidebar.getChildren().add(header);
        sidebar.getChildren().addAll(
                navButton("icon-dashboard", I18n.t("nav.dashboard"), this::showDashboard),
                navButton("icon-list", I18n.t("nav.allDeadlines"), this::showDeadlineList),
                navButton("icon-add", I18n.t("nav.addDeadline"), this::showAddForm),
                navButton("icon-calendar", I18n.t("nav.calendar"), this::showCalendar),
                navButton("icon-week", I18n.t("nav.weeklyPlanner"), this::showWeeklyPlanner)
        );
        dueSoonNavButton = navButton("icon-bell", I18n.t("nav.dueSoon"), this::showDueSoon);
        sidebar.getChildren().addAll(
                dueSoonNavButton,
                navButton("icon-report", I18n.t("nav.reports"), this::showReports),
                navButton("icon-settings", I18n.t("nav.settings"), this::showSettings)
        );

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        sidebar.getChildren().add(spacer);
    }

    private Button navButton(String iconClass, String text, Runnable action) {
        Region icon = new Region();
        icon.getStyleClass().addAll("nav-icon", iconClass);

        Label textLabel = new Label(text);
        textLabel.getStyleClass().add("nav-text");
        HBox.setHgrow(textLabel, Priority.ALWAYS);
        textLabel.setMaxWidth(Double.MAX_VALUE);

        HBox box = new HBox(12, icon, textLabel);
        box.setAlignment(Pos.CENTER_LEFT);

        Button btn = new Button();
        btn.setGraphic(box);
        btn.getStyleClass().add("nav-button");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setOnAction(e -> {
            setActiveNav(btn);
            action.run();
        });
        navButtons.add(btn);
        return btn;
    }

    private void setActiveNav(Button active) {
        for (Button b : navButtons) {
            b.getStyleClass().remove("nav-button-active");
        }
        if (active != null && !active.getStyleClass().contains("nav-button-active")) {
            active.getStyleClass().add("nav-button-active");
        }
    }

    public BorderPane getRoot() {
        return root;
    }

    public void showDashboard() {
        if (!navButtons.isEmpty()) {
            setActiveNav(navButtons.get(0));
        }
        updateDueSoonBadge();
        dashboardView.refresh();
        contentArea.setCenter(dashboardView);
    }

    public void showDeadlineList() {
        deadlineListView.refresh();
        contentArea.setCenter(deadlineListView);
    }

    public void showAddForm() {
        deadlineFormView.setDeadline(null);
        contentArea.setCenter(deadlineFormView);
    }

    public void showEditForm(Deadline deadline) {
        Deadline fresh = deadline;
        if (deadline != null && deadline.getId() != null) {
            fresh = context.getDeadlineService().findById(deadline.getId()).orElse(deadline);
        }
        deadlineFormView.setDeadline(fresh);
        contentArea.setCenter(deadlineFormView);
    }

    public void showDetail(Deadline deadline) {
        if (deadline != null && deadline.getId() != null) {
            context.getDeadlineService().findById(deadline.getId()).ifPresent(d -> {
                deadlineDetailView.setDeadline(d);
                contentArea.setCenter(deadlineDetailView);
            });
        }
    }

    public void showCalendar() {
        calendarView.refresh();
        contentArea.setCenter(calendarView);
    }

    public void showWeeklyPlanner() {
        weeklyPlannerView.refresh();
        contentArea.setCenter(weeklyPlannerView);
    }

    public void showDueSoon() {
        dueSoonView.refresh();
        contentArea.setCenter(dueSoonView);
    }

    public void showReports() {
        reportsView.refresh();
        contentArea.setCenter(reportsView);
    }

    public void showSettings() {
        settingsView.refresh();
        contentArea.setCenter(settingsView);
    }

    private void onFormSaved() {
        refreshAll();
        showDeadlineList();
    }

    private void refreshAll() {
        updateDueSoonBadge();
        dashboardView.refresh();
        deadlineListView.refresh();
        calendarView.refresh();
        weeklyPlannerView.refresh();
        dueSoonView.refresh();
        reportsView.refresh();
    }

    /** Shows the count of overdue + due-soon items on the "Due Soon" nav item. */
    private void updateDueSoonBadge() {
        if (dueSoonNavButton == null || !(dueSoonNavButton.getGraphic() instanceof HBox box)) {
            return;
        }
        var today = java.time.LocalDate.now();
        int attention = context.getDashboardService().getOverdueDeadlines(today).size()
                + context.getDashboardService().getDueSoonDeadlines(today).size();

        box.getChildren().removeIf(n -> n instanceof StackPane && n.getStyleClass().contains("nav-badge"));
        if (attention > 0) {
            Label count = new Label(String.valueOf(attention));
            count.getStyleClass().add("nav-badge-text");
            StackPane badge = new StackPane(count);
            badge.getStyleClass().add("nav-badge");
            box.getChildren().add(badge);
        }
    }
}
