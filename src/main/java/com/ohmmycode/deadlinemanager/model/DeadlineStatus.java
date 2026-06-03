package com.ohmmycode.deadlinemanager.model;

public enum DeadlineStatus {
    NOT_STARTED("Not Started"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed"),
    MISSED("Missed"),
    CANCELLED("Cancelled");

    private final String displayName;

    DeadlineStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static DeadlineStatus fromString(String value) {
        if (value == null || value.isBlank()) {
            return NOT_STARTED;
        }
        for (DeadlineStatus status : values()) {
            if (status.name().equalsIgnoreCase(value) || status.displayName.equalsIgnoreCase(value)) {
                return status;
            }
        }
        return NOT_STARTED;
    }
}
