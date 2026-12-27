package com.sharekari.room.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record CreateRoomRequest(
        @Min(value = 1, message = "TTL must be at least 1 hour")
        @Max(value = 168, message = "TTL cannot exceed 168 hours (7 days)")
        Integer ttlHours
) {}
