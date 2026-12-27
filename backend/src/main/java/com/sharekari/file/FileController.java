package com.sharekari.file;

import com.sharekari.file.dto.DownloadUrlResponse;
import com.sharekari.file.dto.FileResponse;
import com.sharekari.file.dto.UploadUrlRequest;
import com.sharekari.file.dto.UploadUrlResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rooms/{roomId}/files")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping("/upload-url")
    public ResponseEntity<UploadUrlResponse> createUploadUrl(@PathVariable String roomId,
                                                             @Valid @RequestBody UploadUrlRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fileService.createUploadUrl(roomId, request));
    }

    @PostMapping("/{fileId}/complete")
    public FileResponse completeUpload(@PathVariable String roomId, @PathVariable String fileId) {
        return fileService.completeUpload(roomId, fileId);
    }

    @GetMapping("/{fileId}/download-url")
    public DownloadUrlResponse createDownloadUrl(@PathVariable String roomId, @PathVariable String fileId) {
        return fileService.createDownloadUrl(roomId, fileId);
    }

    @DeleteMapping("/{fileId}")
    public ResponseEntity<Void> deleteFile(
            @PathVariable String roomId,
            @PathVariable String fileId,
            @RequestHeader(value = "X-Room-Owner-Token", required = false) String ownerToken) {
        fileService.deleteFile(roomId, fileId, ownerToken);
        return ResponseEntity.noContent().build();
    }
}
