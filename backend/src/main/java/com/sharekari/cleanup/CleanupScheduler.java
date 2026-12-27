package com.sharekari.cleanup;

import com.sharekari.file.FileRecord;
import com.sharekari.file.FileRepository;
import com.sharekari.file.FileStatus;
import com.sharekari.room.Room;
import com.sharekari.room.RoomRepository;
import com.sharekari.storage.StorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Component
public class CleanupScheduler {

    private static final Logger log = LoggerFactory.getLogger(CleanupScheduler.class);

    private final RoomRepository roomRepository;
    private final FileRepository fileRepository;
    private final StorageService storageService;

    public CleanupScheduler(RoomRepository roomRepository,
                            FileRepository fileRepository,
                            StorageService storageService) {
        this.roomRepository = roomRepository;
        this.fileRepository = fileRepository;
        this.storageService = storageService;
    }

    @Scheduled(cron = "${sharekari.cleanup-cron:0 */15 * * * *}")
    @Transactional
    public void purgeExpiredData() {
        Instant now = Instant.now();

        List<Room> expiredRooms = roomRepository.findByExpiresAtBefore(now);
        for (Room room : expiredRooms) {
            List<FileRecord> roomFiles = fileRepository.findByRoomId(room.getId());
            for (FileRecord file : roomFiles) {
                safeDelete(file.getStorageKey());
            }
            roomRepository.delete(room);
        }

        List<FileRecord> stalePending = fileRepository.findByStatusAndCreatedAtBefore(
                FileStatus.PENDING,
                now.minus(Duration.ofHours(1))
        );
        for (FileRecord pending : stalePending) {
            safeDelete(pending.getStorageKey());
            fileRepository.delete(pending);
        }

        if (!expiredRooms.isEmpty() || !stalePending.isEmpty()) {
            log.info("Cleanup removed {} expired room(s) and {} stale upload(s)",
                    expiredRooms.size(), stalePending.size());
        }
    }

    private void safeDelete(String storageKey) {
        try {
            storageService.deleteObject(storageKey);
        } catch (Exception ex) {
            log.warn("Failed to delete object {} during cleanup: {}", storageKey, ex.getMessage());
        }
    }
}
