package com.sharekari.file.dto;

import java.util.Map;

public record UploadUrlResponse(
        String fileId,
        String uploadUrl,
        String method,
        Map<String, String> headers
) {}
