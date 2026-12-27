package com.sharekari.room.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReportRoomRequest(
        @NotBlank(message = "Please provide a brief reason")
        @Size(max = 500, message = "Reason must be 500 characters or less")
        String reason
) {}
