package com.ohmmycode.deadlinemanager.service;

import com.ohmmycode.deadlinemanager.model.Deadline;
import com.ohmmycode.deadlinemanager.util.CsvUtils;
import com.ohmmycode.deadlinemanager.util.FileUtils;
import com.ohmmycode.deadlinemanager.util.PdfUtils;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ExportService {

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
        CsvUtils.writeDeadlinesToCsv(deadlines, target);
        activityLogService.logExport("Exported " + deadlines.size() + " deadlines to CSV: " + filename);
        return target;
    }

    public Path exportToPdf(List<Deadline> deadlines, String title) {
        String filename = "deadlines_" + LocalDateTime.now().format(EXPORT_TIMESTAMP) + ".pdf";
        Path target = exportsDir.resolve(filename);
        PdfUtils.writeDeadlinesToPdf(deadlines, target, title);
        activityLogService.logExport("Exported " + deadlines.size() + " deadlines to PDF: " + filename);
        return target;
    }

    public Path getExportsDir() {
        return exportsDir;
    }
}
