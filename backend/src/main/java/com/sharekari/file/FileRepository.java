package com.sharekari.file;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface FileRepository extends JpaRepository<FileRecord, String> {

    List<FileRecord> findByRoomIdAndStatusOrderByCreatedAtDesc(String roomId, FileStatus status);

    List<FileRecord> findByRoomId(String roomId);

    Optional<FileRecord> findByIdAndRoomId(String id, String roomId);

    long countByRoomId(String roomId);

    List<FileRecord> findByStatusAndCreatedAtBefore(FileStatus status, Instant cutoff);
}
