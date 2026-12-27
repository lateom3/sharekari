package com.sharekari.room;

import com.sharekari.common.ApiException;
import com.sharekari.common.IdGenerator;
import com.sharekari.config.AppProperties;
import com.sharekari.file.FileRecord;
import com.sharekari.file.FileRepository;
import com.sharekari.file.FileStatus;
import com.sharekari.file.dto.FileResponse;
import com.sharekari.room.dto.CreateRoomRequest;
import com.sharekari.room.dto.RoomResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class RoomService {

    private static final Logger log = LoggerFactory.getLogger(RoomService.class);

    private final RoomRepository roomRepository;
    private final FileRepository fileRepository;
    private final AbuseReportRepository reportRepository;
    private final AppProperties properties;

    public RoomService(RoomRepository roomRepository,
                       FileRepository fileRepository,
                       AbuseReportRepository reportRepository,
                       AppProperties properties) {
        this.roomRepository = roomRepository;
        this.fileRepository = fileRepository;
        this.reportRepository = reportRepository;
        this.properties = properties;
    }

    @Transactional
    public RoomResponse createRoom(CreateRoomRequest request) {
        int ttlHours = request != null && request.ttlHours() != null
                ? Math.min(Math.max(request.ttlHours(), 1), properties.getMaxTtlHours())
                : properties.getDefaultTtlHours();

        Instant now = Instant.now();
        Instant expiresAt = now.plus(Duration.ofHours(ttlHours));
        String id = IdGenerator.randomId(16);          // 128-bit unguessable slug
        String ownerToken = IdGenerator.randomId(24);  // secret token for creator deletion
        String ownerTokenHash = IdGenerator.sha256Hex(ownerToken);

        Room room = new Room(id, ownerTokenHash, expiresAt, properties.getMaxRoomSizeBytes(), now);
        roomRepository.save(room);

        return toResponse(room, ownerToken, List.of());
    }

    @Transactional(readOnly = true)
    public RoomResponse getRoom(String roomId) {
        Room room = requireActiveRoom(roomId);
        List<FileResponse> files = fileRepository
                .findByRoomIdAndStatusOrderByCreatedAtDesc(roomId, FileStatus.READY)
                .stream()
                .map(this::toFileResponse)
                .toList();
        return toResponse(room, null, files);
    }

    @Transactional(readOnly = true)
    public Room requireActiveRoom(String roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Share link not found or expired."));
        if (room.isExpired(Instant.now())) {
            throw new ApiException(HttpStatus.GONE, "This share link has expired.");
        }
        return room;
    }

    public boolean isOwner(Room room, String ownerToken) {
        if (ownerToken == null || ownerToken.isBlank()) {
            return false;
        }
        String candidateHash = IdGenerator.sha256Hex(ownerToken);
        return room.getOwnerTokenHash().equals(candidateHash);
    }

    @Transactional
    public void reportRoom(String roomId, String reason) {
        requireActiveRoom(roomId);
        AbuseReport report = new AbuseReport(IdGenerator.randomId(16), roomId, reason.trim(), Instant.now());
        reportRepository.save(report);
        log.warn("Abuse report filed for room {} (reportId={})", roomId, report.getId());
    }

    private RoomResponse toResponse(Room room, String ownerToken, List<FileResponse> files) {
        String baseUrl = properties.getPublicAppUrl().replaceAll("/+$", "");
        String shareUrl = baseUrl + "/r/" + room.getId();
        return new RoomResponse(
                room.getId(),
                shareUrl,
                ownerToken,
                room.getCreatedAt(),
                room.getExpiresAt(),
                room.getMaxBytes(),
                room.getUsedBytes(),
                properties.getMaxFileSizeBytes(),
                properties.getMaxFilesPerRoom(),
                properties.getMedia().isEnabled(),
                files
        );
    }

    public FileResponse toFileResponse(FileRecord file) {
        return new FileResponse(
                file.getId(),
                file.getOriginalName(),
                file.getContentType(),
                file.getSizeBytes(),
                file.getDownloadCount(),
                file.getCreatedAt()
        );
    }
}
