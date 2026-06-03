package com.ohmmycode.deadlinemanager.service;

import com.ohmmycode.deadlinemanager.TestSupport;
import com.ohmmycode.deadlinemanager.model.DashboardStats;
import com.ohmmycode.deadlinemanager.model.Deadline;
import com.ohmmycode.deadlinemanager.model.DeadlineCategory;
import com.ohmmycode.deadlinemanager.model.DeadlinePriority;
import com.ohmmycode.deadlinemanager.model.DeadlineStatus;
import com.ohmmycode.deadlinemanager.util.I18n;
import com.ohmmycode.deadlinemanager.util.PdfUtils;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExportServiceTest extends TestSupport {

    private Deadline sample(String title, LocalDate dueDate, DeadlineStatus status) {
        Deadline d = new Deadline();
        d.setTitle(title);
        d.setDueDate(dueDate);
        d.setCategory(DeadlineCategory.PROJECT);
        d.setPriority(DeadlinePriority.HIGH);
        d.setStatus(status);
        d.setCourseName("CS200");
        return deadlineService.create(d);
    }

    @Test
    void exportCsvCreatesFileWithHeaders() throws Exception {
        Deadline d = sample("Export Test", LocalDate.of(2026, 6, 10), DeadlineStatus.IN_PROGRESS);
        Path csv = exportService.exportToCsv(List.of(d));
        assertTrue(Files.exists(csv));
        String content = Files.readString(csv);
        assertTrue(content.contains("Title"));
        assertTrue(content.contains("Export Test"));
    }

    @Test
    void exportPdfCreatesValidReport() throws Exception {
        LocalDate today = LocalDate.of(2026, 6, 3);
        sample("Upcoming Task", today.plusDays(10), DeadlineStatus.IN_PROGRESS);
        sample("Overdue Task", today.minusDays(2), DeadlineStatus.NOT_STARTED);
        sample("Done Task", today.minusDays(5), DeadlineStatus.COMPLETED);

        DashboardStats stats = dashboardService.computeStats(today);
        Path pdf = exportService.exportReportToPdf(stats, today);

        assertTrue(Files.exists(pdf));
        assertTrue(Files.size(pdf) > 100);

        try (PDDocument document = Loader.loadPDF(pdf.toFile())) {
            assertTrue(document.getNumberOfPages() >= 1);
            String text = new PDFTextStripper().getText(document);
            assertTrue(text.contains(PdfUtils.REPORT_TITLE));
            assertTrue(text.contains("Summary Statistics"));
            assertTrue(text.contains("Completion Rate"));
            assertTrue(text.contains("Upcoming Deadlines"));
            assertTrue(text.contains("Overdue Deadlines"));
            assertTrue(text.contains("Upcoming Task"));
            assertTrue(text.contains("Overdue Task"));
        }
    }

    @Test
    void exportPdfWorksWithTurkishLocaleAndNonAsciiTitles() throws Exception {
        I18n.setLanguage("tr");
        LocalDate today = LocalDate.of(2026, 6, 3);
        sample("Ödev: Veri Yapıları", today.plusDays(4), DeadlineStatus.IN_PROGRESS);

        DashboardStats stats = dashboardService.computeStats(today);
        Path pdf = exportService.exportReportToPdf(stats, today);

        assertTrue(Files.exists(pdf));
        try (PDDocument document = Loader.loadPDF(pdf.toFile())) {
            String text = new PDFTextStripper().getText(document);
            assertTrue(text.contains(PdfUtils.REPORT_TITLE));
            assertFalse(text.isBlank());
        } finally {
            I18n.setLanguage("en");
        }
    }

    @Test
    void exportPdfHandlesPaginationForManyDeadlines() throws Exception {
        LocalDate today = LocalDate.of(2026, 6, 3);
        List<Deadline> created = new ArrayList<>();
        for (int i = 0; i < 40; i++) {
            created.add(sample("Task " + i, today.plusDays(i + 1), DeadlineStatus.NOT_STARTED));
        }

        DashboardStats stats = dashboardService.computeStats(today);
        Path pdf = exportService.exportReportToPdf(stats, today);

        assertTrue(Files.exists(pdf));
        try (PDDocument document = Loader.loadPDF(pdf.toFile())) {
            assertTrue(document.getNumberOfPages() > 1);
            String text = new PDFTextStripper().getText(document);
            assertTrue(text.contains("Task 0"));
            assertTrue(text.contains("Task 39"));
        }
    }
}
