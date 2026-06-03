package com.ohmmycode.deadlinemanager.util;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Pattern;

public final class SafeFileNameGenerator {

    private static final Pattern UNSAFE_CHARS = Pattern.compile("[^a-zA-Z0-9._-]");
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private SafeFileNameGenerator() {
    }

    public static String generate(String originalName) {
        if (originalName == null || originalName.isBlank()) {
            return "attachment_" + LocalDateTime.now().format(TIMESTAMP);
        }

        String name = Path.of(originalName).getFileName().toString();
        int dotIndex = name.lastIndexOf('.');
        String base = dotIndex > 0 ? name.substring(0, dotIndex) : name;
        String extension = dotIndex > 0 ? name.substring(dotIndex) : "";

        base = UNSAFE_CHARS.matcher(base).replaceAll("_");
        if (base.isBlank()) {
            base = "file";
        }

        String timestamp = LocalDateTime.now().format(TIMESTAMP);
        return base + "_" + timestamp + extension.toLowerCase();
    }
}
