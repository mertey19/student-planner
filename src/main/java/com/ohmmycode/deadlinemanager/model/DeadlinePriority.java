package com.ohmmycode.deadlinemanager.model;

public enum DeadlinePriority {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
    CRITICAL("Critical");

    private final String displayName;

    DeadlinePriority(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static DeadlinePriority fromString(String value) {
        if (value == null || value.isBlank()) {
            return MEDIUM;
        }
        for (DeadlinePriority priority : values()) {
            if (priority.name().equalsIgnoreCase(value) || priority.displayName.equalsIgnoreCase(value)) {
                return priority;
            }
        }
        return MEDIUM;
    }
}
