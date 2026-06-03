package com.ohmmycode.deadlinemanager.util;

import com.ohmmycode.deadlinemanager.exception.FileStorageException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class FileUtils {

    private FileUtils() {
    }

    public static void ensureDirectoryExists(Path directory) {
        try {
            if (!Files.exists(directory)) {
                Files.createDirectories(directory);
            }
        } catch (IOException e) {
            throw new FileStorageException("Unable to create directory: " + directory, e);
        }
    }

    public static Path copyFile(Path source, Path target) {
        try {
            ensureDirectoryExists(target.getParent());
            return Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new FileStorageException("Unable to copy file to " + target, e);
        }
    }

    public static boolean fileExists(Path path) {
        return path != null && Files.isRegularFile(path);
    }

    public static void deleteIfExists(Path path) {
        if (path == null) {
            return;
        }
        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            throw new FileStorageException("Unable to delete file: " + path, e);
        }
    }
}
