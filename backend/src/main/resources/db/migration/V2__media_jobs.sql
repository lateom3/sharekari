-- Reserved schema for future async MP3/MP4 media import jobs (disabled by default).
CREATE TABLE media_jobs (
    id             VARCHAR(32) PRIMARY KEY,
    room_id        VARCHAR(32) NOT NULL,
    source_url     VARCHAR(500) NOT NULL,
    format         VARCHAR(8) NOT NULL,
    status         VARCHAR(16) NOT NULL,
    file_id        VARCHAR(32),
    error_message  VARCHAR(500),
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at     TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_media_jobs_room FOREIGN KEY (room_id) REFERENCES rooms (id) ON DELETE CASCADE,
    CONSTRAINT fk_media_jobs_file FOREIGN KEY (file_id) REFERENCES files (id) ON DELETE SET NULL
);

CREATE INDEX idx_media_jobs_room_status ON media_jobs (room_id, status);
