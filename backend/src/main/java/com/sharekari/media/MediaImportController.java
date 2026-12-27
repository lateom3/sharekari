package com.sharekari.media;

import com.sharekari.config.AppProperties;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Extension point for future async MP3/MP4 media import jobs.
 * Disabled by default (sharekari.media.enabled=false).
 */
@RestController
@RequestMapping("/api/rooms/{roomId}/media-jobs")
public class MediaImportController {

    private final AppProperties properties;

    public MediaImportController(AppProperties properties) {
        this.properties = properties;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> submitJob(@PathVariable String roomId) {
        if (!properties.getMedia().isEnabled()) {
            return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).body(Map.of(
                    "error", "Media import (MP3/MP4) is planned for a future update and is currently disabled.",
                    "enabled", false
            ));
        }
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).body(Map.of(
                "error", "Media import worker is not implemented yet.",
                "enabled", true
        ));
    }
}
