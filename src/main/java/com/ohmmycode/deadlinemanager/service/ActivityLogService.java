package com.ohmmycode.deadlinemanager.service;

import com.ohmmycode.deadlinemanager.model.ActivityLog;
import com.ohmmycode.deadlinemanager.repository.ActivityLogRepository;

import java.util.List;

public class ActivityLogService {

    private final ActivityLogRepository activityLogRepository;

    public ActivityLogService(ActivityLogRepository activityLogRepository) {
        this.activityLogRepository = activityLogRepository;
    }

    public void logCreate(String entityType, Long entityId, String description) {
        activityLogRepository.save(new ActivityLog("CREATE", entityType, entityId, description));
    }

    public void logUpdate(String entityType, Long entityId, String description) {
        activityLogRepository.save(new ActivityLog("UPDATE", entityType, entityId, description));
    }

    public void logDelete(String entityType, Long entityId, String description) {
        activityLogRepository.save(new ActivityLog("DELETE", entityType, entityId, description));
    }

    public void logExport(String description) {
        activityLogRepository.save(new ActivityLog("EXPORT", "Report", null, description));
    }

    public void logSettingsChange(String description) {
        activityLogRepository.save(new ActivityLog("SETTINGS", "Settings", null, description));
    }

    public List<ActivityLog> findRecent(int limit) {
        return activityLogRepository.findRecent(limit);
    }

    public List<ActivityLog> findAll() {
        return activityLogRepository.findAll();
    }
}
