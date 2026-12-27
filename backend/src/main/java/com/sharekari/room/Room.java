package com.sharekari.room;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "rooms")
public class Room {

    @Id
    @Column(length = 32, nullable = false)
    private String id;

    @Column(name = "owner_token_hash", length = 64, nullable = false)
    private String ownerTokenHash;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "max_bytes", nullable = false)
    private long maxBytes;

    @Column(name = "used_bytes", nullable = false)
    private long usedBytes;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Room() {}

    public Room(String id, String ownerTokenHash, Instant expiresAt, long maxBytes, Instant createdAt) {
        this.id = id;
        this.ownerTokenHash = ownerTokenHash;
        this.expiresAt = expiresAt;
        this.maxBytes = maxBytes;
        this.usedBytes = 0L;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public String getOwnerTokenHash() { return ownerTokenHash; }
    public Instant getExpiresAt() { return expiresAt; }
    public long getMaxBytes() { return maxBytes; }
    public long getUsedBytes() { return usedBytes; }
    public Instant getCreatedAt() { return createdAt; }

    public void setUsedBytes(long usedBytes) { this.usedBytes = usedBytes; }

    public boolean isExpired(Instant now) {
        return !expiresAt.isAfter(now);
    }
}
