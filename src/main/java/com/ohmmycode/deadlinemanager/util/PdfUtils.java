package com.ohmmycode.deadlinemanager.util;

import com.ohmmycode.deadlinemanager.exception.ExportException;
import com.ohmmycode.deadlinemanager.model.Deadline;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public final class PdfUtils {

    private static final float MARGIN = 50;
    private static final float LINE_HEIGHT = 16;
    private static final float TITLE_SIZE = 18;
    private static final float BODY_SIZE = 11;

    private PdfUtils() {
    }

    public static void writeDeadlinesToPdf(List<Deadline> deadlines, Path target, String title) {
        FileUtils.ensureDirectoryExists(target.getParent());
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            PDType1Font titleFont = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            PDType1Font bodyFont = new PDType1Font(Standard14Fonts.FontName.HELVETICA);

            float y = page.getMediaBox().getHeight() - MARGIN;
            try (PDPageContentStream stream = new PDPageContentStream(document, page)) {
                stream.beginText();
                stream.setFont(titleFont, TITLE_SIZE);
                stream.newLineAtOffset(MARGIN, y);
                stream.showText(title == null ? "Deadline Export" : title);
                stream.endText();

                y -= LINE_HEIGHT * 2;

                for (Deadline deadline : deadlines) {
                    if (y < MARGIN + LINE_HEIGHT * 4) {
                        stream.close();
                        page = new PDPage(PDRectangle.A4);
                        document.addPage(page);
                        y = page.getMediaBox().getHeight() - MARGIN;
                        try (PDPageContentStream newStream = new PDPageContentStream(document, page)) {
                            y = writeDeadlineEntry(newStream, bodyFont, deadline, y);
                        }
                        continue;
                    }
                    y = writeDeadlineEntry(stream, bodyFont, deadline, y);
                }
            }

            document.save(target.toFile());
        } catch (IOException e) {
            throw new ExportException("Failed to write PDF export", e);
        }
    }

    private static float writeDeadlineEntry(PDPageContentStream stream, PDType1Font font,
                                            Deadline deadline, float y) throws IOException {
        String line1 = sanitize(deadline.getTitle()) + " | Due: " + DateTimeUtils.formatDate(deadline.getDueDate());
        String line2 = "Category: " + deadline.getCategory().getDisplayName()
                + " | Priority: " + deadline.getPriority().getDisplayName()
                + " | Status: " + deadline.getStatus().getDisplayName();
        String line3 = "Course: " + sanitize(nullToEmpty(deadline.getCourseName()));

        stream.beginText();
        stream.setFont(font, BODY_SIZE);
        stream.newLineAtOffset(MARGIN, y);
        stream.showText(truncate(line1, 90));
        stream.endText();
        y -= LINE_HEIGHT;

        stream.beginText();
        stream.setFont(font, BODY_SIZE);
        stream.newLineAtOffset(MARGIN, y);
        stream.showText(truncate(line2, 90));
        stream.endText();
        y -= LINE_HEIGHT;

        stream.beginText();
        stream.setFont(font, BODY_SIZE);
        stream.newLineAtOffset(MARGIN, y);
        stream.showText(truncate(line3, 90));
        stream.endText();
        y -= LINE_HEIGHT * 1.5f;

        return y;
    }

    private static String sanitize(String text) {
        if (text == null) {
            return "";
        }
        return text.replaceAll("[^\\x20-\\x7E]", "?");
    }

    private static String nullToEmpty(String text) {
        return text == null ? "" : text;
    }

    private static String truncate(String text, int max) {
        if (text.length() <= max) {
            return text;
        }
        return text.substring(0, max - 3) + "...";
    }
}
