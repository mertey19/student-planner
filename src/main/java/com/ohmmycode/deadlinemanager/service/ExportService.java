package com.ohmmycode.deadlinemanager.service;

import com.ohmmycode.deadlinemanager.model.DashboardStats;
import com.ohmmycode.deadlinemanager.model.Deadline;
import com.ohmmycode.deadlinemanager.util.CsvUtils;
import com.ohmmycode.deadlinemanager.util.FileUtils;
import com.ohmmycode.deadlinemanager.util.PdfUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ExportService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ExportService.class);
    private static final DateTimeFormatter EXPORT_TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private final Path exportsDir;
    private final ActivityLogService activityLogService;

    public ExportService(Path exportsDir, ActivityLogService activityLogService) {
        this.exportsDir = exportsDir;
        this.activityLogService = activityLogService;
        FileUtils.ensureDirectoryExists(exportsDir);
    }

    public ExportService(ActivityLogService activityLogService) {
        this(Path.of("data", "exports"), activityLogService);
    }

    public Path exportToCsv(List<Deadline> deadlines) {
        String filename = "deadlines_" + LocalDateTime.now().format(EXPORT_TIMESTAMP) + ".csv";
        Path target = exportsDir.resolve(filename);
        try {
            CsvUtils.writeDeadlinesToCsv(deadlines, target);
            activityLogService.logExport("Exported " + deadlines.size() + " deadlines to CSV: " + filename);
            LOGGER.info("CSV export saved to {}", target.toAbsolutePath());
            return target;
        } catch (RuntimeException e) {
            LOGGER.error("CSV export failed", e);
            throw e;
        }
    }

    public Path exportReportToPdf(DashboardStats stats, LocalDate exportDate) {
        String filename = "deadline_report_" + LocalDateTime.now().format(EXPORT_TIMESTAMP) + ".pdf";
        Path target = exportsDir.resolve(filename);
        try {
            PdfUtils.writeReportToPdf(stats, target, exportDate);
            activityLogService.logExport("Exported deadline report to PDF: " + filename);
            LOGGER.info("PDF report saved to {}", target.toAbsolutePath());
            return target;
        } catch (RuntimeException e) {
            LOGGER.error("PDF export failed", e);
            throw e;
        }
    }

    public Path getExportsDir() {
        return exportsDir;
    }
}
