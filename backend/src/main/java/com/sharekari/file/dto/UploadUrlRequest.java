package com.sharekari.file.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UploadUrlRequest(
        @NotBlank(message = "Filename is required")
        @Size(max = 255, message = "Filename is too long")
        String name,

        @Min(value = 1, message = "File cannot be empty")
        long sizeBytes,

        @Size(max = 150, message = "Content type is too long")
        String contentType
) {}
