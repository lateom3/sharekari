package com.sharekari.room.dto;

import com.sharekari.file.dto.FileResponse;

import java.time.Instant;
import java.util.List;

public record RoomResponse(
        String id,
        String shareUrl,
        String ownerToken,
        Instant createdAt,
        Instant expiresAt,
        long maxBytes,
        long usedBytes,
        long maxFileSizeBytes,
        int maxFilesPerRoom,
        boolean mediaImportEnabled,
        List<FileResponse> files
) {}
