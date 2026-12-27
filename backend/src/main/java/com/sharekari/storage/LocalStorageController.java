package com.sharekari.storage;

import com.sharekari.common.ApiException;
import com.sharekari.common.FilenameSanitizer;
import com.sharekari.config.AppProperties;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Dev-only signed local object endpoint mirroring S3/R2 presigned PUT/GET behavior.
 */
@RestController
@RequestMapping("/api/local-storage")
@ConditionalOnProperty(prefix = "sharekari.storage", name = "type", havingValue = "local", matchIfMissing = true)
public class LocalStorageController {

    private final LocalStorageService storageService;
    private final AppProperties properties;

    public LocalStorageController(LocalStorageService storageService, AppProperties properties) {
        this.storageService = storageService;
        this.properties = properties;
    }

    @PutMapping
    public ResponseEntity<Void> upload(
            @RequestParam("key") String key,
            @RequestParam("exp") long exp,
            @RequestParam("sig") String sig,
            HttpServletRequest request) throws IOException {

        if (!storageService.verify("PUT", key, exp, sig)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Invalid or expired upload link.");
        }

        long maxBytes = properties.getMaxFileSizeBytes();
        long declaredLength = request.getContentLengthLong();
        if (declaredLength > maxBytes) {
            throw new ApiException(HttpStatus.PAYLOAD_TOO_LARGE, "File exceeds maximum allowed size.");
        }

        Path target = storageService.resolveSafe(key);
        Files.createDirectories(target.getParent());
        Path temp = Files.createTempFile(target.getParent(), ".upload-", ".tmp");

        long total = 0L;
        try (InputStream in = request.getInputStream();
             OutputStream out = Files.newOutputStream(temp)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                total += read;
                if (total > maxBytes) {
                    Files.deleteIfExists(temp);
                    throw new ApiException(HttpStatus.PAYLOAD_TOO_LARGE, "File exceeds maximum allowed size.");
                }
                out.write(buffer, 0, read);
            }
        } catch (Exception ex) {
            Files.deleteIfExists(temp);
            throw ex;
        }

        Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<InputStreamResource> download(
            @RequestParam("key") String key,
            @RequestParam(value = "name", defaultValue = "file") String name,
            @RequestParam("exp") long exp,
            @RequestParam("sig") String sig) throws IOException {

        if (!storageService.verify("GET", key, exp, sig)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Invalid or expired download link.");
        }

        Path target = storageService.resolveSafe(key);
        if (!Files.isRegularFile(target)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "File not found.");
        }

        String decoded = URLDecoder.decode(name, StandardCharsets.UTF_8);
        String safeName = FilenameSanitizer.sanitize(decoded);
        long size = Files.size(target);

        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(safeName, StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .header("X-Content-Type-Options", "nosniff")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(size)
                .body(new InputStreamResource(Files.newInputStream(target)));
    }
}
