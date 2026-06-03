package com.ohmmycode.deadlinemanager.repository;

import com.ohmmycode.deadlinemanager.exception.RepositoryException;
import com.ohmmycode.deadlinemanager.model.AppSettings;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class SettingsRepository {

    private final DatabaseManager databaseManager;

    public SettingsRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public AppSettings loadSettings() {
        Map<String, String> values = findAll();
        AppSettings settings = new AppSettings();

        settings.setDueSoonDays(parseInt(values.get(AppSettings.KEY_DUE_SOON_DAYS), AppSettings.DEFAULT_DUE_SOON_DAYS));
        settings.setDefaultReminderDays(parseInt(values.get(AppSettings.KEY_DEFAULT_REMINDER_DAYS), AppSettings.DEFAULT_REMINDER_DAYS));
        settings.setTheme(values.getOrDefault(AppSettings.KEY_THEME, "dark"));
        settings.setStudentName(values.getOrDefault(AppSettings.KEY_STUDENT_NAME, ""));
        settings.setLanguage(values.getOrDefault(AppSettings.KEY_LANGUAGE, AppSettings.DEFAULT_LANGUAGE));

        return settings;
    }

    public void saveSettings(AppSettings settings) {
        save(AppSettings.KEY_DUE_SOON_DAYS, String.valueOf(settings.getDueSoonDays()));
        save(AppSettings.KEY_DEFAULT_REMINDER_DAYS, String.valueOf(settings.getDefaultReminderDays()));
        save(AppSettings.KEY_THEME, settings.getTheme());
        save(AppSettings.KEY_STUDENT_NAME, settings.getStudentName() == null ? "" : settings.getStudentName());
        save(AppSettings.KEY_LANGUAGE, settings.getLanguage() == null ? AppSettings.DEFAULT_LANGUAGE : settings.getLanguage());
    }

    public void save(String key, String value) {
        String sql = """
                INSERT INTO settings (key, value) VALUES (?, ?)
                ON CONFLICT(key) DO UPDATE SET value = excluded.value
                """;
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, key);
            ps.setString(2, value);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Failed to save setting: " + key, e);
        }
    }

    public Optional<String> findByKey(String key) {
        String sql = "SELECT value FROM settings WHERE key = ?";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(rs.getString("value"));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RepositoryException("Failed to load setting: " + key, e);
        }
    }

    private Map<String, String> findAll() {
        Map<String, String> map = new HashMap<>();
        String sql = "SELECT key, value FROM settings";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("key"), rs.getString("value"));
            }
            return map;
        } catch (SQLException e) {
            throw new RepositoryException("Failed to load settings", e);
        }
    }

    private int parseInt(String value, int defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
