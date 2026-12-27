package com.sharekari.room;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "abuse_reports")
public class AbuseReport {

    @Id
    @Column(length = 32, nullable = false)
    private String id;

    @Column(name = "room_id", length = 32, nullable = false)
    private String roomId;

    @Column(length = 500, nullable = false)
    private String reason;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected AbuseReport() {}

    public AbuseReport(String id, String roomId, String reason, Instant createdAt) {
        this.id = id;
        this.roomId = roomId;
        this.reason = reason;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public String getRoomId() { return roomId; }
    public String getReason() { return reason; }
    public Instant getCreatedAt() { return createdAt; }
}
