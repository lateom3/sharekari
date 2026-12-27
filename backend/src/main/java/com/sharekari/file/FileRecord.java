package com.sharekari.file;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "files")
public class FileRecord {

    @Id
    @Column(length = 32, nullable = false)
    private String id;

    @Column(name = "room_id", length = 32, nullable = false)
    private String roomId;

    @Column(name = "storage_key", length = 255, nullable = false, unique = true)
    private String storageKey;

    @Column(name = "original_name", length = 255, nullable = false)
    private String originalName;

    @Column(name = "content_type", length = 150, nullable = false)
    private String contentType;

    @Column(name = "size_bytes", nullable = false)
    private long sizeBytes;

    @Enumerated(EnumType.STRING)
    @Column(length = 16, nullable = false)
    private FileStatus status;

    @Column(name = "download_count", nullable = false)
    private int downloadCount;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected FileRecord() {}

    public FileRecord(String id,
                      String roomId,
                      String storageKey,
                      String originalName,
                      String contentType,
                      long sizeBytes,
                      FileStatus status,
                      Instant createdAt) {
        this.id = id;
        this.roomId = roomId;
        this.storageKey = storageKey;
        this.originalName = originalName;
        this.contentType = contentType;
        this.sizeBytes = sizeBytes;
        this.status = status;
        this.downloadCount = 0;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public String getRoomId() { return roomId; }
    public String getStorageKey() { return storageKey; }
    public String getOriginalName() { return originalName; }
    public String getContentType() { return contentType; }
    public long getSizeBytes() { return sizeBytes; }
    public FileStatus getStatus() { return status; }
    public int getDownloadCount() { return downloadCount; }
    public Instant getCreatedAt() { return createdAt; }

    public void setSizeBytes(long sizeBytes) { this.sizeBytes = sizeBytes; }
    public void setStatus(FileStatus status) { this.status = status; }
    public void incrementDownloadCount() { this.downloadCount++; }
}
