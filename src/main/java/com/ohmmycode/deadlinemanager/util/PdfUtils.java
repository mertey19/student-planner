package com.ohmmycode.deadlinemanager.util;

import com.ohmmycode.deadlinemanager.exception.ExportException;
import com.ohmmycode.deadlinemanager.model.DashboardStats;
import com.ohmmycode.deadlinemanager.model.Deadline;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class PdfUtils {

    public static final String REPORT_TITLE = "Student Deadline Report";

    private static final float MARGIN = 50;
    private static final float LINE_HEIGHT = 14;
    private static final float TITLE_SIZE = 18;
    private static final float SECTION_SIZE = 13;
    private static final float BODY_SIZE = 10;
    private static final float TABLE_HEADER_SIZE = 9;
    private static final float MIN_Y = MARGIN + LINE_HEIGHT * 2;
    private static final DateTimeFormatter EXPORT_DATE = DateTimeFormatter.ofPattern("MMMM d, yyyy");
    private static final DateTimeFormatter TABLE_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final float[] TABLE_COL_WIDTHS = {130, 70, 65, 55, 70, 75};

    private PdfUtils() {
    }

    public static void writeReportToPdf(DashboardStats stats, Path target, LocalDate exportDate) {
        FileUtils.ensureDirectoryExists(target.getParent());
        try (PDDocument document = new PDDocument()) {
            PageWriter writer = new PageWriter(document);
            writer.writeTitle(REPORT_TITLE);
            writer.writeLine("Generated: " + formatExportDate(exportDate), BODY_SIZE);
            writer.blankLine();

            writeSummarySection(writer, stats);
            writer.blankLine();

            writeCompletionRate(writer, stats);
            writer.blankLine();

            List<Deadline> upcoming = collectUpcoming(stats);
            writeDeadlineTable(writer, "Upcoming Deadlines", upcoming);
            writer.blankLine();

            writeDeadlineTable(writer, "Overdue Deadlines", stats.getOverdueDeadlines());

            writer.close();
            document.save(target.toFile());
        } catch (IOException e) {
            throw new ExportException("Failed to write PDF export", e);
        }
    }

    private static void writeSummarySection(PageWriter writer, DashboardStats stats) throws IOException {
        writer.writeSection("Summary Statistics");
        writer.writeLine("Total deadlines: " + stats.getTotalDeadlines(), BODY_SIZE);
        writer.writeLine("Completed: " + stats.getCompletedCount(), BODY_SIZE);
        writer.writeLine("Overdue: " + stats.getOverdueCount(), BODY_SIZE);
        writer.writeLine("Due today: " + stats.getDueTodayCount(), BODY_SIZE);
        writer.writeLine("Due soon: " + stats.getDueSoonCount(), BODY_SIZE);
        writer.writeLine("Upcoming: " + stats.getUpcomingCount(), BODY_SIZE);
        writer.writeLine("In progress: " + stats.getInProgressCount(), BODY_SIZE);
        writer.writeLine("Not started: " + stats.getNotStartedCount(), BODY_SIZE);
    }

    private static void writeCompletionRate(PageWriter writer, DashboardStats stats) throws IOException {
        writer.writeSection("Completion Rate");
        if (stats.getTotalDeadlines() == 0) {
            writer.writeLine("No deadlines recorded.", BODY_SIZE);
            return;
        }
        double rate = (stats.getCompletedCount() * 100.0) / stats.getTotalDeadlines();
        writer.writeLine(String.format("%.1f%% (%d of %d completed)",
                rate, stats.getCompletedCount(), stats.getTotalDeadlines()), BODY_SIZE);
    }

    private static List<Deadline> collectUpcoming(DashboardStats stats) {
        List<Deadline> upcoming = new ArrayList<>();
        upcoming.addAll(stats.getDueTodayDeadlines());
        upcoming.addAll(stats.getDueSoonDeadlines());
        upcoming.addAll(stats.getUpcomingDeadlines());
        upcoming.sort(Comparator.comparing(Deadline::getDueDate, Comparator.nullsLast(Comparator.naturalOrder())));
        return upcoming;
    }

    private static void writeDeadlineTable(PageWriter writer, String sectionTitle, List<Deadline> deadlines)
            throws IOException {
        writer.writeSection(sectionTitle);
        if (deadlines == null || deadlines.isEmpty()) {
            writer.writeLine("None.", BODY_SIZE);
            return;
        }

        writer.ensureSpace(LINE_HEIGHT * 2);
        writer.writeTableHeader(new String[]{"Title", "Due Date", "Category", "Priority", "Status", "Course"});

        for (Deadline deadline : deadlines) {
            writer.ensureSpace(LINE_HEIGHT * 1.5f);
            writer.writeTableRow(new String[]{
                    nullToEmpty(deadline.getTitle()),
                    formatTableDate(deadline.getDueDate()),
                    deadline.getCategory() != null ? deadline.getCategory().getDisplayName() : "",
                    deadline.getPriority() != null ? deadline.getPriority().getDisplayName() : "",
                    deadline.getStatus() != null ? deadline.getStatus().getDisplayName() : "",
                    nullToEmpty(deadline.getCourseName())
            });
        }
    }

    private static String formatExportDate(LocalDate exportDate) {
        LocalDate date = exportDate != null ? exportDate : LocalDate.now();
        return date.format(EXPORT_DATE);
    }

    private static String formatTableDate(LocalDate dueDate) {
        return dueDate == null ? "" : dueDate.format(TABLE_DATE);
    }

    private static String nullToEmpty(String text) {
        return text == null ? "" : text;
    }

    static String sanitize(String text) {
        if (text == null) {
            return "";
        }
        return text.replaceAll("[^\\x20-\\x7E]", "?");
    }

    private static String truncate(String text, int max) {
        if (text == null) {
            return "";
        }
        if (text.length() <= max) {
            return text;
        }
        return text.substring(0, Math.max(0, max - 3)) + "...";
    }

    private static final class PageWriter {
        private final PDDocument document;
        private final PDType1Font titleFont;
        private final PDType1Font sectionFont;
        private final PDType1Font bodyFont;
        private PDPage page;
        private PDPageContentStream stream;
        private float y;

        PageWriter(PDDocument document) throws IOException {
            this.document = document;
            this.titleFont = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            this.sectionFont = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            this.bodyFont = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            newPage();
        }

        void writeTitle(String title) throws IOException {
            writeText(titleFont, TITLE_SIZE, sanitize(title));
            blankLine();
        }

        void writeSection(String title) throws IOException {
            ensureSpace(LINE_HEIGHT * 2);
            writeText(sectionFont, SECTION_SIZE, sanitize(title));
        }

        void writeLine(String text, float fontSize) throws IOException {
            ensureSpace(LINE_HEIGHT);
            writeText(bodyFont, fontSize, sanitize(text));
        }

        void writeTableHeader(String[] headers) throws IOException {
            float x = MARGIN;
            for (int i = 0; i < headers.length; i++) {
                writeTextAt(bodyFont, TABLE_HEADER_SIZE, x, y, sanitize(headers[i]));
                x += TABLE_COL_WIDTHS[i];
            }
            y -= LINE_HEIGHT;
        }

        void writeTableRow(String[] cells) throws IOException {
            float x = MARGIN;
            for (int i = 0; i < cells.length; i++) {
                int maxChars = (int) (TABLE_COL_WIDTHS[i] / (BODY_SIZE * 0.5f));
                writeTextAt(bodyFont, BODY_SIZE, x, y, sanitize(truncate(cells[i], maxChars)));
                x += TABLE_COL_WIDTHS[i];
            }
            y -= LINE_HEIGHT;
        }

        void blankLine() {
            y -= LINE_HEIGHT;
        }

        void ensureSpace(float required) throws IOException {
            if (y - required < MIN_Y) {
                newPage();
            }
        }

        void close() throws IOException {
            if (stream != null) {
                stream.close();
                stream = null;
            }
        }

        private void newPage() throws IOException {
            if (stream != null) {
                stream.close();
            }
            page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            stream = new PDPageContentStream(document, page);
            y = page.getMediaBox().getHeight() - MARGIN;
        }

        private void writeText(PDType1Font font, float size, String text) throws IOException {
            writeTextAt(font, size, MARGIN, y, text);
            y -= LINE_HEIGHT;
        }

        private void writeTextAt(PDType1Font font, float size, float x, float textY, String text)
                throws IOException {
            stream.beginText();
            stream.setFont(font, size);
            stream.newLineAtOffset(x, textY);
            stream.showText(text == null ? "" : text);
            stream.endText();
        }
    }
}
