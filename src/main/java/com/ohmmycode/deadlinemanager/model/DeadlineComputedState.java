package com.ohmmycode.deadlinemanager.model;

public enum DeadlineComputedState {
    UPCOMING("Upcoming"),
    DUE_SOON("Due Soon"),
    DUE_TODAY("Due Today"),
    OVERDUE("Overdue"),
    COMPLETED("Completed");

    private final String displayName;

    DeadlineComputedState(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
