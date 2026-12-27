CREATE TABLE rooms (
    id                VARCHAR(32) PRIMARY KEY,
    owner_token_hash  VARCHAR(64) NOT NULL,
    expires_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    max_bytes         BIGINT NOT NULL,
    used_bytes        BIGINT NOT NULL DEFAULT 0,
    created_at        TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_rooms_expires_at ON rooms (expires_at);

CREATE TABLE files (
    id              VARCHAR(32) PRIMARY KEY,
    room_id         VARCHAR(32) NOT NULL,
    storage_key     VARCHAR(255) NOT NULL UNIQUE,
    original_name   VARCHAR(255) NOT NULL,
    content_type    VARCHAR(150) NOT NULL,
    size_bytes      BIGINT NOT NULL,
    status          VARCHAR(16) NOT NULL,
    download_count  INT NOT NULL DEFAULT 0,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_files_room FOREIGN KEY (room_id) REFERENCES rooms (id) ON DELETE CASCADE
);

CREATE INDEX idx_files_room_status ON files (room_id, status);
CREATE INDEX idx_files_created_at ON files (created_at);

CREATE TABLE abuse_reports (
    id          VARCHAR(32) PRIMARY KEY,
    room_id     VARCHAR(32) NOT NULL,
    reason      VARCHAR(500) NOT NULL,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_reports_room FOREIGN KEY (room_id) REFERENCES rooms (id) ON DELETE CASCADE
);
