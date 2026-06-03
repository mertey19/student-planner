package com.ohmmycode.deadlinemanager.service;

import com.ohmmycode.deadlinemanager.TestSupport;
import com.ohmmycode.deadlinemanager.exception.ValidationException;
import com.ohmmycode.deadlinemanager.model.Deadline;
import com.ohmmycode.deadlinemanager.model.DeadlineCategory;
import com.ohmmycode.deadlinemanager.model.DeadlinePriority;
import com.ohmmycode.deadlinemanager.model.DeadlineStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeadlineServiceTest extends TestSupport {

    private Deadline sampleDeadline(String title, LocalDate dueDate) {
        Deadline d = new Deadline();
        d.setTitle(title);
        d.setDueDate(dueDate);
        d.setCategory(DeadlineCategory.EXAM);
        d.setPriority(DeadlinePriority.HIGH);
        d.setStatus(DeadlineStatus.NOT_STARTED);
        d.setCourseName("CS101");
        return d;
    }

    @Test
    void createAndFindDeadline() {
        Deadline created = deadlineService.create(sampleDeadline("Midterm", LocalDate.now().plusDays(7)));
        assertNotNull(created.getId());
        assertTrue(deadlineService.findById(created.getId()).isPresent());
    }

    @Test
    void validationRejectsBlankTitle() {
        Deadline d = sampleDeadline("", LocalDate.now().plusDays(1));
        assertThrows(ValidationException.class, () -> deadlineService.create(d));
    }

    @Test
    void validationRejectsMissingDueDate() {
        Deadline d = sampleDeadline("No date", null);
        assertThrows(ValidationException.class, () -> deadlineService.create(d));
    }

    @Test
    void updateDeadline() {
        Deadline created = deadlineService.create(sampleDeadline("Essay", LocalDate.now().plusDays(3)));
        created.setTitle("Essay Updated");
        created.setStatus(DeadlineStatus.IN_PROGRESS);
        Deadline updated = deadlineService.update(created);
        assertEquals("Essay Updated", updated.getTitle());
        assertEquals(DeadlineStatus.IN_PROGRESS, updated.getStatus());
    }

    @Test
    void deleteDeadline() {
        Deadline created = deadlineService.create(sampleDeadline("Lab", LocalDate.now().plusDays(2)));
        long id = created.getId();
        deadlineService.delete(id);
        assertTrue(deadlineService.findById(id).isEmpty());
    }

    @Test
    void searchByTitle() {
        deadlineService.create(sampleDeadline("Physics Homework", LocalDate.now().plusDays(4)));
        deadlineService.create(sampleDeadline("Math Quiz", LocalDate.now().plusDays(5)));
        List<Deadline> results = deadlineService.search("physics", true);
        assertEquals(1, results.size());
        assertEquals("Physics Homework", results.get(0).getTitle());
    }

    @Test
    void excludeCompletedByDefault() {
        Deadline d = sampleDeadline("Done task", LocalDate.now().plusDays(1));
        d.setStatus(DeadlineStatus.COMPLETED);
        deadlineService.create(d);
        deadlineService.create(sampleDeadline("Open task", LocalDate.now().plusDays(2)));

        List<Deadline> withoutCompleted = deadlineService.findAll(false);
        assertEquals(1, withoutCompleted.size());
        List<Deadline> withCompleted = deadlineService.findAll(true);
        assertEquals(2, withCompleted.size());
    }

    @Test
    void markCompleted() {
        Deadline created = deadlineService.create(sampleDeadline("Project", LocalDate.now().plusDays(10)));
        Deadline completed = deadlineService.markCompleted(created.getId());
        assertEquals(DeadlineStatus.COMPLETED, completed.getStatus());
    }

    @Test
    void sortByDueDate() {
        Deadline a = deadlineService.create(sampleDeadline("A", LocalDate.now().plusDays(5)));
        Deadline b = deadlineService.create(sampleDeadline("B", LocalDate.now().plusDays(1)));
        List<Deadline> sorted = deadlineService.sortByDueDate(List.of(a, b), true);
        assertEquals("B", sorted.get(0).getTitle());
        assertEquals("A", sorted.get(1).getTitle());
    }
}
