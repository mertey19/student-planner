package com.ohmmycode.deadlinemanager.util;

import com.ohmmycode.deadlinemanager.exception.ValidationException;
import com.ohmmycode.deadlinemanager.model.Deadline;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class ValidationUtils {

    private static final int MAX_TITLE_LENGTH = 200;
    private static final int MAX_DESCRIPTION_LENGTH = 2000;
    private static final int MAX_COURSE_LENGTH = 100;
    private static final int MAX_TAGS_LENGTH = 500;
    private static final int MAX_NOTES_LENGTH = 2000;

    private ValidationUtils() {
    }

    public static void validateDeadline(Deadline deadline) {
        List<String> errors = collectDeadlineErrors(deadline);
        if (!errors.isEmpty()) {
            throw new ValidationException(String.join("; ", errors));
        }
    }

    public static List<String> collectDeadlineErrors(Deadline deadline) {
        List<String> errors = new ArrayList<>();

        if (deadline == null) {
            errors.add(I18n.t("validation.deadlineNull"));
            return errors;
        }

        if (deadline.getTitle() == null || deadline.getTitle().isBlank()) {
            errors.add(I18n.t("validation.titleRequired"));
        } else if (deadline.getTitle().length() > MAX_TITLE_LENGTH) {
            errors.add(I18n.t("validation.titleTooLong", MAX_TITLE_LENGTH));
        }

        if (deadline.getDueDate() == null) {
            errors.add(I18n.t("validation.dueDateRequired"));
        }

        if (deadline.getDescription() != null && deadline.getDescription().length() > MAX_DESCRIPTION_LENGTH) {
            errors.add(I18n.t("validation.descTooLong", MAX_DESCRIPTION_LENGTH));
        }

        if (deadline.getCourseName() != null && deadline.getCourseName().length() > MAX_COURSE_LENGTH) {
            errors.add(I18n.t("validation.courseTooLong", MAX_COURSE_LENGTH));
        }

        if (deadline.getTags() != null && deadline.getTags().length() > MAX_TAGS_LENGTH) {
            errors.add(I18n.t("validation.tagsTooLong", MAX_TAGS_LENGTH));
        }

        if (deadline.getNotes() != null && deadline.getNotes().length() > MAX_NOTES_LENGTH) {
            errors.add(I18n.t("validation.notesTooLong", MAX_NOTES_LENGTH));
        }

        if (deadline.getReminderDays() < 0 || deadline.getReminderDays() > 365) {
            errors.add(I18n.t("validation.reminderRange"));
        }

        return errors;
    }

    public static void validateDueSoonDays(int days) {
        if (days < 1 || days > 30) {
            throw new ValidationException(I18n.t("validation.dueSoonRange"));
        }
    }

    public static void validateStudentName(String name) {
        if (name != null && name.length() > 100) {
            throw new ValidationException(I18n.t("validation.studentNameTooLong"));
        }
    }

    public static boolean isNotBlank(String value) {
        return value != null && !value.isBlank();
    }
}
