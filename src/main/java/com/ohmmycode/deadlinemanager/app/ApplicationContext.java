package com.ohmmycode.deadlinemanager.app;

import com.ohmmycode.deadlinemanager.repository.ActivityLogRepository;
import com.ohmmycode.deadlinemanager.repository.DatabaseManager;
import com.ohmmycode.deadlinemanager.repository.DeadlineRepository;
import com.ohmmycode.deadlinemanager.repository.SettingsRepository;
import com.ohmmycode.deadlinemanager.service.ActivityLogService;
import com.ohmmycode.deadlinemanager.service.DashboardService;
import com.ohmmycode.deadlinemanager.service.DeadlineService;
import com.ohmmycode.deadlinemanager.service.DeadlineStatusService;
import com.ohmmycode.deadlinemanager.service.ExportService;
import com.ohmmycode.deadlinemanager.service.FileStorageService;
import com.ohmmycode.deadlinemanager.service.SettingsService;
import com.ohmmycode.deadlinemanager.util.SampleDataSeeder;

public final class ApplicationContext {

    private static ApplicationContext instance;

    private final DatabaseManager databaseManager;
    private final DeadlineRepository deadlineRepository;
    private final ActivityLogRepository activityLogRepository;
    private final SettingsRepository settingsRepository;
    private final ActivityLogService activityLogService;
    private final SettingsService settingsService;
    private final DeadlineStatusService deadlineStatusService;
    private final DeadlineService deadlineService;
    private final DashboardService dashboardService;
    private final FileStorageService fileStorageService;
    private final ExportService exportService;

    private ApplicationContext() {
        databaseManager = DatabaseManager.getInstance();
        databaseManager.initialize();

        deadlineRepository = new DeadlineRepository(databaseManager);
        activityLogRepository = new ActivityLogRepository(databaseManager);
        settingsRepository = new SettingsRepository(databaseManager);

        activityLogService = new ActivityLogService(activityLogRepository);
        settingsService = new SettingsService(settingsRepository, activityLogService);
        com.ohmmycode.deadlinemanager.util.I18n.setLanguage(settingsService.getSettings().getLanguage());
        deadlineStatusService = new DeadlineStatusService();
        deadlineService = new DeadlineService(deadlineRepository, activityLogService, settingsService);
        dashboardService = new DashboardService(deadlineRepository, deadlineStatusService, settingsService);
        fileStorageService = new FileStorageService();
        exportService = new ExportService(activityLogService);

        new SampleDataSeeder(deadlineRepository, deadlineService, activityLogService).seedIfEmpty();
    }

    public static synchronized ApplicationContext getInstance() {
        if (instance == null) {
            instance = new ApplicationContext();
        }
        return instance;
    }

    public DeadlineService getDeadlineService() {
        return deadlineService;
    }

    public DeadlineStatusService getDeadlineStatusService() {
        return deadlineStatusService;
    }

    public DashboardService getDashboardService() {
        return dashboardService;
    }

    public FileStorageService getFileStorageService() {
        return fileStorageService;
    }

    public ExportService getExportService() {
        return exportService;
    }

    public ActivityLogService getActivityLogService() {
        return activityLogService;
    }

    public SettingsService getSettingsService() {
        return settingsService;
    }

    public void shutdown() {
        databaseManager.close();
    }
}
