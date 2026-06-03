package com.ohmmycode.deadlinemanager.app;

import com.ohmmycode.deadlinemanager.model.DashboardStats;
import com.ohmmycode.deadlinemanager.ui.MainWindow;
import com.ohmmycode.deadlinemanager.util.AppIcon;
import com.ohmmycode.deadlinemanager.util.I18n;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * JavaFX entry point. Kept separate from {@link Main} so jpackage can launch JavaFX from the
 * classpath without requiring {@code --module-path} (see JDK-8256362).
 */
public class FxApplication extends Application {

    private static final Logger logger = LoggerFactory.getLogger(FxApplication.class);

    @Override
    public void start(Stage primaryStage) {
        ApplicationContext context = ApplicationContext.getInstance();
        MainWindow mainWindow = new MainWindow(context, primaryStage);

        Scene scene = new Scene(mainWindow.getRoot(), 1280, 800);
        scene.getStylesheets().add(getClass().getResource("/styles/app.css").toExternalForm());

        primaryStage.setTitle(I18n.t("window.title"));
        AppIcon.applyTo(primaryStage);
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1024);
        primaryStage.setMinHeight(700);
        primaryStage.setOnCloseRequest(event -> {
            context.shutdown();
            logger.info("Application closed");
        });
        primaryStage.show();

        mainWindow.showDashboard();

        Platform.runLater(() -> showStartupReminders(context, primaryStage));
    }

    /** On launch, surface a short summary of deadlines that need attention. */
    private void showStartupReminders(ApplicationContext context, Stage owner) {
        DashboardStats stats = context.getDashboardService().computeStats(LocalDate.now());
        int dueSoonDays = context.getSettingsService().getDueSoonDays();

        List<String> lines = new ArrayList<>();
        if (stats.getOverdueCount() > 0) {
            lines.add(I18n.t("reminder.line.overdue", stats.getOverdueCount()));
        }
        if (stats.getDueTodayCount() > 0) {
            lines.add(I18n.t("reminder.line.dueToday", stats.getDueTodayCount()));
        }
        if (stats.getDueSoonCount() > 0) {
            lines.add(I18n.t("reminder.line.dueSoon", stats.getDueSoonCount(), dueSoonDays));
        }
        if (lines.isEmpty()) {
            return;
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initOwner(owner);
        alert.setTitle(I18n.t("reminder.title"));
        alert.setHeaderText(I18n.t("reminder.header"));
        alert.setContentText(String.join("\n", lines));
        alert.show();
    }
}
