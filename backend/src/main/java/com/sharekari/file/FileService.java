package com.sharekari.file;

import com.sharekari.common.ApiException;
import com.sharekari.common.FilenameSanitizer;
import com.sharekari.common.IdGenerator;
import com.sharekari.config.AppProperties;
import com.sharekari.file.dto.DownloadUrlResponse;
import com.sharekari.file.dto.FileResponse;
import com.sharekari.file.dto.UploadUrlRequest;
import com.sharekari.file.dto.UploadUrlResponse;
import com.sharekari.room.Room;
import com.sharekari.room.RoomRepository;
import com.sharekari.room.RoomService;
import com.sharekari.storage.StorageService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

@Service
public class FileService {

    private final RoomService roomService;
    private final RoomRepository roomRepository;
    private final FileRepository fileRepository;
    private final StorageService storageService;
    private final AppProperties properties;

    public FileService(RoomService roomService,
                       RoomRepository roomRepository,
                       FileRepository fileRepository,
                       StorageService storageService,
                       AppProperties properties) {
        this.roomService = roomService;
        this.roomRepository = roomRepository;
        this.fileRepository = fileRepository;
        this.storageService = storageService;
        this.properties = properties;
    }

    @Transactional
    public UploadUrlResponse createUploadUrl(String roomId, UploadUrlRequest request) {
        Room room = roomService.requireActiveRoom(roomId);

        if (request.sizeBytes() > properties.getMaxFileSizeBytes()) {
            throw new ApiException(HttpStatus.PAYLOAD_TOO_LARGE, "File exceeds the maximum allowed size.");
        }
        if (fileRepository.countByRoomId(roomId) >= properties.getMaxFilesPerRoom()) {
            throw new ApiException(HttpStatus.CONFLICT, "This room has reached its maximum number of files.");
        }
        if (room.getUsedBytes() + request.sizeBytes() > room.getMaxBytes()) {
            throw new ApiException(HttpStatus.PAYLOAD_TOO_LARGE, "This room does not have enough remaining space.");
        }

        String fileId = IdGenerator.randomId(16);
        String safeName = FilenameSanitizer.sanitize(request.name());
        String contentType = FilenameSanitizer.sanitizeContentType(request.contentType());
        String storageKey = "rooms/" + roomId + "/" + fileId;

        FileRecord record = new FileRecord(
                fileId,
                roomId,
                storageKey,
                safeName,
                contentType,
                request.sizeBytes(),
                FileStatus.PENDING,
                Instant.now()
        );
        fileRepository.save(record);

        StorageService.PresignedRequest presigned = storageService.createUploadUrl(
                storageKey,
                contentType,
                request.sizeBytes(),
                Duration.ofMinutes(properties.getPresignExpireMinutes())
        );

        return new UploadUrlResponse(fileId, presigned.url(), presigned.method(), presigned.headers());
    }

    @Transactional
    public FileResponse completeUpload(String roomId, String fileId) {
        Room room = roomService.requireActiveRoom(roomId);
        FileRecord record = fileRepository.findByIdAndRoomId(fileId, roomId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Upload record not found."));

        if (record.getStatus() == FileStatus.READY) {
            return roomService.toFileResponse(record);
        }

        long actualSize = storageService.getObjectSize(record.getStorageKey());
        if (actualSize < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Uploaded file not found in storage yet.");
        }
        if (actualSize == 0 || actualSize > properties.getMaxFileSizeBytes()) {
            storageService.deleteObject(record.getStorageKey());
            fileRepository.delete(record);
            throw new ApiException(HttpStatus.PAYLOAD_TOO_LARGE, "Uploaded file size is outside allowed limits.");
        }
        if (room.getUsedBytes() + actualSize > room.getMaxBytes()) {
            storageService.deleteObject(record.getStorageKey());
            fileRepository.delete(record);
            throw new ApiException(HttpStatus.PAYLOAD_TOO_LARGE, "Room storage limit exceeded.");
        }

        record.setSizeBytes(actualSize);
        record.setStatus(FileStatus.READY);
        fileRepository.save(record);

        room.setUsedBytes(room.getUsedBytes() + actualSize);
        roomRepository.save(room);

        return roomService.toFileResponse(record);
    }

    @Transactional
    public DownloadUrlResponse createDownloadUrl(String roomId, String fileId) {
        roomService.requireActiveRoom(roomId);
        FileRecord record = fileRepository.findByIdAndRoomId(fileId, roomId)
                .filter(f -> f.getStatus() == FileStatus.READY)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "File not found."));

        record.incrementDownloadCount();
        fileRepository.save(record);

        StorageService.PresignedRequest presigned = storageService.createDownloadUrl(
                record.getStorageKey(),
                record.getOriginalName(),
                Duration.ofMinutes(properties.getPresignExpireMinutes())
        );

        return new DownloadUrlResponse(presigned.url(), record.getOriginalName());
    }

    @Transactional
    public void deleteFile(String roomId, String fileId, String ownerToken) {
        Room room = roomService.requireActiveRoom(roomId);
        if (!roomService.isOwner(room, ownerToken)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only the link creator can delete files.");
        }

        FileRecord record = fileRepository.findByIdAndRoomId(fileId, roomId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "File not found."));

        storageService.deleteObject(record.getStorageKey());
        if (record.getStatus() == FileStatus.READY) {
            room.setUsedBytes(Math.max(0L, room.getUsedBytes() - record.getSizeBytes()));
            roomRepository.save(room);
        }
        fileRepository.delete(record);
    }
}
