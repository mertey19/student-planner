package com.ohmmycode.deadlinemanager.service;

import com.ohmmycode.deadlinemanager.exception.FileStorageException;
import com.ohmmycode.deadlinemanager.util.FileUtils;
import com.ohmmycode.deadlinemanager.util.SafeFileNameGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.Desktop;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileStorageService {

    private static final Logger logger = LoggerFactory.getLogger(FileStorageService.class);

    private final Path attachmentsDir;

    public FileStorageService(Path attachmentsDir) {
        this.attachmentsDir = attachmentsDir;
        FileUtils.ensureDirectoryExists(attachmentsDir);
    }

    public FileStorageService() {
        this(Paths.get("data", "attachments"));
    }

    public String storeAttachment(Path sourceFile) {
        if (sourceFile == null || !FileUtils.fileExists(sourceFile)) {
            throw new FileStorageException("Source file does not exist");
        }
        String safeName = SafeFileNameGenerator.generate(sourceFile.getFileName().toString());
        Path target = attachmentsDir.resolve(safeName);
        FileUtils.copyFile(sourceFile, target);
        logger.info("Stored attachment at {}", target);
        return target.toString();
    }

    public Path resolveAttachment(String storedPath) {
        if (storedPath == null || storedPath.isBlank()) {
            return null;
        }
        return Paths.get(storedPath);
    }

    public boolean attachmentExists(String storedPath) {
        Path path = resolveAttachment(storedPath);
        return path != null && FileUtils.fileExists(path);
    }

    public void openAttachment(String storedPath) {
        Path path = resolveAttachment(storedPath);
        if (path == null || !FileUtils.fileExists(path)) {
            throw new FileStorageException("Attachment file is missing or was moved");
        }
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(path.toFile());
            } else {
                throw new FileStorageException("Desktop is not supported on this platform");
            }
        } catch (IOException e) {
            throw new FileStorageException("Unable to open attachment: " + path.getFileName(), e);
        }
    }

    public void deleteAttachment(String storedPath) {
        Path path = resolveAttachment(storedPath);
        if (path != null) {
            FileUtils.deleteIfExists(path);
        }
    }

    public Path getAttachmentsDir() {
        return attachmentsDir;
    }
}
