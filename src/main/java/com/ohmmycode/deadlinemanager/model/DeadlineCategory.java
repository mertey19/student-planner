package com.ohmmycode.deadlinemanager.model;

public enum DeadlineCategory {
    EXAM("Exam"),
    ASSIGNMENT("Assignment"),
    PROJECT("Project"),
    LAB("Lab"),
    INTERNSHIP("Internship"),
    SCHOLARSHIP("Scholarship"),
    PERSONAL("Personal"),
    OTHER("Other");

    private final String displayName;

    DeadlineCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static DeadlineCategory fromString(String value) {
        if (value == null || value.isBlank()) {
            return OTHER;
        }
        for (DeadlineCategory category : values()) {
            if (category.name().equalsIgnoreCase(value) || category.displayName.equalsIgnoreCase(value)) {
                return category;
            }
        }
        return OTHER;
    }
}
