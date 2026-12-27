package com.sharekari.file.dto;

import java.time.Instant;

public record FileResponse(
        String id,
        String name,
        String contentType,
        long sizeBytes,
        int downloadCount,
        Instant createdAt
) {}
