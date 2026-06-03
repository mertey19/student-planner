package com.ohmmycode.deadlinemanager.model;

public class AppSettings {

    public static final String KEY_DUE_SOON_DAYS = "due_soon_days";
    public static final String KEY_DEFAULT_REMINDER_DAYS = "default_reminder_days";
    public static final String KEY_THEME = "theme";
    public static final String KEY_STUDENT_NAME = "student_name";
    public static final String KEY_LANGUAGE = "language";

    public static final int DEFAULT_DUE_SOON_DAYS = 3;
    public static final int DEFAULT_REMINDER_DAYS = 3;
    public static final String DEFAULT_LANGUAGE = "tr";

    private int dueSoonDays = DEFAULT_DUE_SOON_DAYS;
    private int defaultReminderDays = DEFAULT_REMINDER_DAYS;
    private String theme = "dark";
    private String studentName = "";
    private String language = DEFAULT_LANGUAGE;

    public int getDueSoonDays() {
        return dueSoonDays;
    }

    public void setDueSoonDays(int dueSoonDays) {
        this.dueSoonDays = dueSoonDays;
    }

    public int getDefaultReminderDays() {
        return defaultReminderDays;
    }

    public void setDefaultReminderDays(int defaultReminderDays) {
        this.defaultReminderDays = defaultReminderDays;
    }

    public String getTheme() {
        return theme;
    }

    public void setTheme(String theme) {
        this.theme = theme;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }
}
