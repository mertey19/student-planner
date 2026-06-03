package com.ohmmycode.deadlinemanager.service;

import com.ohmmycode.deadlinemanager.model.Deadline;
import com.ohmmycode.deadlinemanager.model.DeadlineComputedState;
import com.ohmmycode.deadlinemanager.model.DeadlineStatus;
import com.ohmmycode.deadlinemanager.util.DateTimeUtils;

import java.time.LocalDate;

public class DeadlineStatusService {

    public DeadlineComputedState computeState(Deadline deadline, LocalDate today, int dueSoonThresholdDays) {
        if (deadline == null || deadline.getDueDate() == null) {
            return DeadlineComputedState.UPCOMING;
        }

        if (deadline.getStatus() == DeadlineStatus.COMPLETED) {
            return DeadlineComputedState.COMPLETED;
        }

        if (DateTimeUtils.isToday(deadline.getDueDate(), today)) {
            return DeadlineComputedState.DUE_TODAY;
        }

        if (DateTimeUtils.isOverdue(deadline.getDueDate(), today)) {
            return DeadlineComputedState.OVERDUE;
        }

        if (DateTimeUtils.isDueSoon(deadline.getDueDate(), today, dueSoonThresholdDays)) {
            return DeadlineComputedState.DUE_SOON;
        }

        return DeadlineComputedState.UPCOMING;
    }

    public long daysRemaining(Deadline deadline, LocalDate today) {
        if (deadline == null || deadline.getDueDate() == null) {
            return 0;
        }
        return DateTimeUtils.daysRemaining(deadline.getDueDate(), today);
    }

    public boolean isOverdue(Deadline deadline, LocalDate today) {
        if (deadline == null || deadline.getStatus() == DeadlineStatus.COMPLETED) {
            return false;
        }
        return DateTimeUtils.isOverdue(deadline.getDueDate(), today);
    }

    public boolean isDueSoon(Deadline deadline, LocalDate today, int dueSoonThresholdDays) {
        if (deadline == null || deadline.getStatus() == DeadlineStatus.COMPLETED) {
            return false;
        }
        return DateTimeUtils.isDueSoon(deadline.getDueDate(), today, dueSoonThresholdDays);
    }

    public boolean isDueToday(Deadline deadline, LocalDate today) {
        if (deadline == null || deadline.getStatus() == DeadlineStatus.COMPLETED) {
            return false;
        }
        return DateTimeUtils.isToday(deadline.getDueDate(), today);
    }
}
