package com.ohmmycode.deadlinemanager.service;

import com.ohmmycode.deadlinemanager.TestSupport;
import com.ohmmycode.deadlinemanager.model.Deadline;
import com.ohmmycode.deadlinemanager.model.DeadlineCategory;
import com.ohmmycode.deadlinemanager.model.DeadlineComputedState;
import com.ohmmycode.deadlinemanager.model.DeadlinePriority;
import com.ohmmycode.deadlinemanager.model.DeadlineStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeadlineStatusServiceTest extends TestSupport {

    private LocalDate today;

    @BeforeEach
    void setUp() {
        today = LocalDate.of(2026, 6, 3);
    }

    private Deadline deadline(LocalDate dueDate, DeadlineStatus status) {
        Deadline d = new Deadline();
        d.setTitle("Test");
        d.setDueDate(dueDate);
        d.setCategory(DeadlineCategory.ASSIGNMENT);
        d.setPriority(DeadlinePriority.MEDIUM);
        d.setStatus(status);
        return d;
    }

    @Test
    void completedStaysCompleted() {
        Deadline d = deadline(today.minusDays(5), DeadlineStatus.COMPLETED);
        assertEquals(DeadlineComputedState.COMPLETED, deadlineStatusService.computeState(d, today, 3));
    }

    @Test
    void dueToday() {
        Deadline d = deadline(today, DeadlineStatus.IN_PROGRESS);
        assertEquals(DeadlineComputedState.DUE_TODAY, deadlineStatusService.computeState(d, today, 3));
        assertTrue(deadlineStatusService.isDueToday(d, today));
    }

    @Test
    void dueSoonWithinThreshold() {
        Deadline d = deadline(today.plusDays(2), DeadlineStatus.NOT_STARTED);
        assertEquals(DeadlineComputedState.DUE_SOON, deadlineStatusService.computeState(d, today, 3));
        assertTrue(deadlineStatusService.isDueSoon(d, today, 3));
    }

    @Test
    void upcomingBeyondThreshold() {
        Deadline d = deadline(today.plusDays(10), DeadlineStatus.NOT_STARTED);
        assertEquals(DeadlineComputedState.UPCOMING, deadlineStatusService.computeState(d, today, 3));
    }

    @Test
    void overdueWhenPastDueAndNotCompleted() {
        Deadline d = deadline(today.minusDays(1), DeadlineStatus.IN_PROGRESS);
        assertEquals(DeadlineComputedState.OVERDUE, deadlineStatusService.computeState(d, today, 3));
        assertTrue(deadlineStatusService.isOverdue(d, today));
    }

    @Test
    void daysRemaining() {
        Deadline d = deadline(today.plusDays(5), DeadlineStatus.NOT_STARTED);
        assertEquals(5, deadlineStatusService.daysRemaining(d, today));
    }

    @Test
    void completedNotOverdue() {
        Deadline d = deadline(today.minusDays(2), DeadlineStatus.COMPLETED);
        assertFalse(deadlineStatusService.isOverdue(d, today));
    }
}
