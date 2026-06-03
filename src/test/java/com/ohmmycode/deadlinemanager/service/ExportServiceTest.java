package com.ohmmycode.deadlinemanager.service;

import com.ohmmycode.deadlinemanager.TestSupport;
import com.ohmmycode.deadlinemanager.model.Deadline;
import com.ohmmycode.deadlinemanager.model.DeadlineCategory;
import com.ohmmycode.deadlinemanager.model.DeadlinePriority;
import com.ohmmycode.deadlinemanager.model.DeadlineStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ExportServiceTest extends TestSupport {

    private Deadline sample() {
        Deadline d = new Deadline();
        d.setTitle("Export Test");
        d.setDueDate(LocalDate.of(2026, 6, 10));
        d.setCategory(DeadlineCategory.PROJECT);
        d.setPriority(DeadlinePriority.HIGH);
        d.setStatus(DeadlineStatus.IN_PROGRESS);
        d.setCourseName("CS200");
        return deadlineService.create(d);
    }

    @Test
    void exportCsvCreatesFileWithHeaders() throws Exception {
        Deadline d = sample();
        Path csv = exportService.exportToCsv(List.of(d));
        assertTrue(Files.exists(csv));
        String content = Files.readString(csv);
        assertTrue(content.contains("Title"));
        assertTrue(content.contains("Export Test"));
    }

    @Test
    void exportPdfCreatesFile() throws Exception {
        Deadline d = sample();
        Path pdf = exportService.exportToPdf(List.of(d), "Test Report");
        assertTrue(Files.exists(pdf));
        assertTrue(Files.size(pdf) > 0);
    }
}
