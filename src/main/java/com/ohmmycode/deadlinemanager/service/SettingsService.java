package com.ohmmycode.deadlinemanager.service;

import com.ohmmycode.deadlinemanager.model.AppSettings;
import com.ohmmycode.deadlinemanager.repository.SettingsRepository;
import com.ohmmycode.deadlinemanager.util.ValidationUtils;

public class SettingsService {

    private final SettingsRepository settingsRepository;
    private final ActivityLogService activityLogService;
    private AppSettings cachedSettings;

    public SettingsService(SettingsRepository settingsRepository, ActivityLogService activityLogService) {
        this.settingsRepository = settingsRepository;
        this.activityLogService = activityLogService;
    }

    public AppSettings getSettings() {
        if (cachedSettings == null) {
            cachedSettings = settingsRepository.loadSettings();
        }
        return cachedSettings;
    }

    public void saveSettings(AppSettings settings) {
        ValidationUtils.validateDueSoonDays(settings.getDueSoonDays());
        ValidationUtils.validateStudentName(settings.getStudentName());
        settingsRepository.saveSettings(settings);
        cachedSettings = settings;
        activityLogService.logSettingsChange("Settings updated");
    }

    public int getDueSoonDays() {
        return getSettings().getDueSoonDays();
    }

    public void reload() {
        cachedSettings = settingsRepository.loadSettings();
    }
}
