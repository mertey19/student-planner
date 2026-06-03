package com.ohmmycode.deadlinemanager;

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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

public abstract class TestSupport {

    protected Path tempDir;

    protected DatabaseManager databaseManager;
    protected DeadlineRepository deadlineRepository;
    protected ActivityLogRepository activityLogRepository;
    protected SettingsRepository settingsRepository;
    protected ActivityLogService activityLogService;
    protected SettingsService settingsService;
    protected DeadlineStatusService deadlineStatusService;
    protected DeadlineService deadlineService;
    protected DashboardService dashboardService;
    protected FileStorageService fileStorageService;
    protected ExportService exportService;

    @BeforeEach
    void initTempDir(@TempDir Path dir) throws Exception {
        this.tempDir = dir;
        initServices();
    }

    protected void initServices() throws Exception {
        DatabaseManager.resetInstance();
        Path dbPath = tempDir.resolve("test.db");
        databaseManager = DatabaseManager.createForTesting(dbPath);

        deadlineRepository = new DeadlineRepository(databaseManager);
        activityLogRepository = new ActivityLogRepository(databaseManager);
        settingsRepository = new SettingsRepository(databaseManager);

        activityLogService = new ActivityLogService(activityLogRepository);
        settingsService = new SettingsService(settingsRepository, activityLogService);
        deadlineStatusService = new DeadlineStatusService();
        deadlineService = new DeadlineService(deadlineRepository, activityLogService, settingsService);
        dashboardService = new DashboardService(deadlineRepository, deadlineStatusService, settingsService);

        Path attachments = tempDir.resolve("attachments");
        Path exports = tempDir.resolve("exports");
        Files.createDirectories(attachments);
        Files.createDirectories(exports);
        fileStorageService = new FileStorageService(attachments);
        exportService = new ExportService(exports, activityLogService);
    }

    @AfterEach
    void tearDown() {
        if (databaseManager != null) {
            databaseManager.close();
        }
        DatabaseManager.resetInstance();
    }
}
