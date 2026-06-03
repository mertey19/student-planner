package com.ohmmycode.deadlinemanager.util;

import com.ohmmycode.deadlinemanager.exception.ExportException;
import com.ohmmycode.deadlinemanager.model.Deadline;
import com.opencsv.CSVWriter;

import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class CsvUtils {

    private static final String[] HEADERS = {
            "ID", "Title", "Description", "Due Date", "Due Time", "Category",
            "Priority", "Status", "Course", "Tags", "Notes", "Created At", "Updated At"
    };

    private CsvUtils() {
    }

    public static void writeDeadlinesToCsv(List<Deadline> deadlines, Path target) {
        try {
            FileUtils.ensureDirectoryExists(target.getParent());
            try (Writer writer = Files.newBufferedWriter(target);
                 CSVWriter csvWriter = new CSVWriter(writer)) {
                csvWriter.writeNext(HEADERS);
                for (Deadline deadline : deadlines) {
                    csvWriter.writeNext(toRow(deadline));
                }
            }
        } catch (IOException e) {
            throw new ExportException("Failed to write CSV export", e);
        }
    }

    public static String[] toRow(Deadline deadline) {
        return new String[]{
                String.valueOf(deadline.getId()),
                nullSafe(deadline.getTitle()),
                nullSafe(deadline.getDescription()),
                deadline.getDueDate() != null ? deadline.getDueDate().format(DateTimeUtils.DATE_FORMAT) : "",
                deadline.getDueTime() != null ? deadline.getDueTime().format(DateTimeUtils.TIME_FORMAT) : "",
                deadline.getCategory() != null ? deadline.getCategory().getDisplayName() : "",
                deadline.getPriority() != null ? deadline.getPriority().getDisplayName() : "",
                deadline.getStatus() != null ? deadline.getStatus().getDisplayName() : "",
                nullSafe(deadline.getCourseName()),
                nullSafe(deadline.getTags()),
                nullSafe(deadline.getNotes()),
                DateTimeUtils.formatDateTime(deadline.getCreatedAt()),
                DateTimeUtils.formatDateTime(deadline.getUpdatedAt())
        };
    }

    private static String nullSafe(String value) {
        return value == null ? "" : value;
    }
}
