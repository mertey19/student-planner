package com.ohmmycode.deadlinemanager.repository;

import com.ohmmycode.deadlinemanager.TestSupport;
import com.ohmmycode.deadlinemanager.model.ActivityLog;
import com.ohmmycode.deadlinemanager.model.AppSettings;
import com.ohmmycode.deadlinemanager.model.Deadline;
import com.ohmmycode.deadlinemanager.model.DeadlineCategory;
import com.ohmmycode.deadlinemanager.model.DeadlinePriority;
import com.ohmmycode.deadlinemanager.model.DeadlineStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepositoryTest extends TestSupport {

    @Test
    void deadlineRepositoryCrud() {
        Deadline d = new Deadline();
        d.setTitle("Repo Test");
        d.setDueDate(LocalDate.now().plusDays(5));
        d.setCategory(DeadlineCategory.LAB);
        d.setPriority(DeadlinePriority.LOW);
        d.setStatus(DeadlineStatus.NOT_STARTED);

        Deadline saved = deadlineRepository.save(d);
        assertNotNull(saved.getId());

        Deadline fetched = deadlineRepository.findById(saved.getId()).orElseThrow();
        assertEquals("Repo Test", fetched.getTitle());

        fetched.setTitle("Updated");
        deadlineRepository.save(fetched);
        assertEquals("Updated", deadlineRepository.findById(saved.getId()).orElseThrow().getTitle());

        deadlineRepository.deleteById(saved.getId());
        assertTrue(deadlineRepository.findById(saved.getId()).isEmpty());
    }

    @Test
    void deadlineRepositoryFindByDateRange() {
        Deadline d1 = new Deadline();
        d1.setTitle("In range");
        d1.setDueDate(LocalDate.of(2026, 6, 5));
        d1.setCategory(DeadlineCategory.EXAM);
        d1.setPriority(DeadlinePriority.MEDIUM);
        d1.setStatus(DeadlineStatus.NOT_STARTED);
        deadlineRepository.save(d1);

        Deadline d2 = new Deadline();
        d2.setTitle("Out of range");
        d2.setDueDate(LocalDate.of(2026, 7, 1));
        d2.setCategory(DeadlineCategory.EXAM);
        d2.setPriority(DeadlinePriority.MEDIUM);
        d2.setStatus(DeadlineStatus.NOT_STARTED);
        deadlineRepository.save(d2);

        List<Deadline> inRange = deadlineRepository.findByDateRange(
                LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 15));
        assertEquals(1, inRange.size());
    }

    @Test
    void activityLogRepositorySaveAndFind() {
        ActivityLog log = new ActivityLog("CREATE", "Deadline", 1L, "Created test");
        activityLogRepository.save(log);
        assertFalse(activityLogRepository.findAll().isEmpty());
        assertFalse(activityLogRepository.findRecent(5).isEmpty());
    }

    @Test
    void settingsRepositorySaveAndLoad() {
        AppSettings settings = new AppSettings();
        settings.setDueSoonDays(5);
        settings.setDefaultReminderDays(7);
        settings.setStudentName("Alex");
        settingsRepository.saveSettings(settings);

        AppSettings loaded = settingsRepository.loadSettings();
        assertEquals(5, loaded.getDueSoonDays());
        assertEquals(7, loaded.getDefaultReminderDays());
        assertEquals("Alex", loaded.getStudentName());
    }
}
