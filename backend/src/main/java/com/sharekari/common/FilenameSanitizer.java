package com.sharekari.common;

public final class FilenameSanitizer {

    private static final int MAX_LENGTH = 180;

    private FilenameSanitizer() {}

    public static String sanitize(String raw) {
        if (raw == null || raw.isBlank()) {
            return "file";
        }
        // Strip any directory paths from either POSIX or Windows clients
        String name = raw.replace('\\', '/');
        int slash = name.lastIndexOf('/');
        if (slash >= 0) {
            name = name.substring(slash + 1);
        }
        // Remove control characters, quotes, and header-breaking chars
        name = name.replaceAll("[\\p{Cntrl}\"<>|:*?]", "_").trim();
        if (name.isBlank() || name.equals(".") || name.equals("..")) {
            return "file";
        }
        if (name.length() > MAX_LENGTH) {
            int dot = name.lastIndexOf('.');
            if (dot > 0 && name.length() - dot <= 12) {
                String ext = name.substring(dot);
                name = name.substring(0, MAX_LENGTH - ext.length()) + ext;
            } else {
                name = name.substring(0, MAX_LENGTH);
            }
        }
        return name;
    }

    public static String sanitizeContentType(String raw) {
        if (raw == null || raw.isBlank() || raw.contains("\r") || raw.contains("\n")) {
            return "application/octet-stream";
        }
        String trimmed = raw.trim();
        return trimmed.length() > 140 ? "application/octet-stream" : trimmed;
    }
}
