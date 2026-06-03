package com.ohmmycode.deadlinemanager.service;

import com.ohmmycode.deadlinemanager.TestSupport;
import com.ohmmycode.deadlinemanager.model.DashboardStats;
import com.ohmmycode.deadlinemanager.model.Deadline;
import com.ohmmycode.deadlinemanager.model.DeadlineCategory;
import com.ohmmycode.deadlinemanager.model.DeadlinePriority;
import com.ohmmycode.deadlinemanager.model.DeadlineStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class DashboardServiceTest extends TestSupport {

    private LocalDate today;

    @BeforeEach
    void setUp() {
        today = LocalDate.of(2026, 6, 3);
    }

    private Deadline create(String title, LocalDate dueDate, DeadlineStatus status) {
        Deadline d = new Deadline();
        d.setTitle(title);
        d.setDueDate(dueDate);
        d.setCategory(DeadlineCategory.ASSIGNMENT);
        d.setPriority(DeadlinePriority.MEDIUM);
        d.setStatus(status);
        return deadlineService.create(d);
    }

    @Test
    void computeStatsCountsAllCategories() {
        create("Overdue", today.minusDays(2), DeadlineStatus.IN_PROGRESS);
        create("Today", today, DeadlineStatus.NOT_STARTED);
        create("Soon", today.plusDays(2), DeadlineStatus.NOT_STARTED);
        create("Future", today.plusDays(10), DeadlineStatus.NOT_STARTED);
        create("Done", today.plusDays(1), DeadlineStatus.COMPLETED);

        DashboardStats stats = dashboardService.computeStats(today);

        assertEquals(5, stats.getTotalDeadlines());
        assertEquals(1, stats.getCompletedCount());
        assertEquals(1, stats.getOverdueCount());
        assertEquals(1, stats.getDueTodayCount());
        assertEquals(1, stats.getDueSoonCount());
        assertEquals(1, stats.getUpcomingCount());
        assertFalse(stats.getOverdueDeadlines().isEmpty());
        assertFalse(stats.getRecentDeadlines().isEmpty());
    }

    @Test
    void getDueSoonDeadlines() {
        create("Soon 1", today.plusDays(1), DeadlineStatus.NOT_STARTED);
        create("Soon 2", today.plusDays(3), DeadlineStatus.IN_PROGRESS);
        create("Later", today.plusDays(8), DeadlineStatus.NOT_STARTED);

        assertEquals(2, dashboardService.getDueSoonDeadlines(today).size());
    }

    @Test
    void getOverdueDeadlines() {
        create("Late", today.minusDays(3), DeadlineStatus.IN_PROGRESS);
        create("OK", today.plusDays(2), DeadlineStatus.NOT_STARTED);

        assertEquals(1, dashboardService.getOverdueDeadlines(today).size());
    }
}
