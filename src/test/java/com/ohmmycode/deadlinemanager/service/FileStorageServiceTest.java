package com.ohmmycode.deadlinemanager.service;

import com.ohmmycode.deadlinemanager.TestSupport;
import com.ohmmycode.deadlinemanager.exception.FileStorageException;
import com.ohmmycode.deadlinemanager.util.SafeFileNameGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileStorageServiceTest extends TestSupport {

    @Test
    void safeFileNameSanitizesCharacters() {
        String safe = SafeFileNameGenerator.generate("my report (final).pdf");
        assertFalse(safe.contains(" "));
        assertFalse(safe.contains("("));
        assertTrue(safe.endsWith(".pdf"));
    }

    @Test
    void storeAndResolveAttachment() throws Exception {
        Path source = tempDir.resolve("source.txt");
        Files.writeString(source, "attachment content");

        String stored = fileStorageService.storeAttachment(source);
        assertTrue(fileStorageService.attachmentExists(stored));
        assertTrue(Files.exists(fileStorageService.resolveAttachment(stored)));
    }

    @Test
    void missingAttachmentThrowsOnOpen() {
        assertThrows(FileStorageException.class,
                () -> fileStorageService.openAttachment(tempDir.resolve("missing.txt").toString()));
    }

    @Test
    void deleteAttachment() throws Exception {
        Path source = tempDir.resolve("delete-me.txt");
        Files.writeString(source, "temp");
        String stored = fileStorageService.storeAttachment(source);
        fileStorageService.deleteAttachment(stored);
        assertFalse(fileStorageService.attachmentExists(stored));
    }
}
