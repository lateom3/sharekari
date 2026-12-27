package com.sharekari.storage;

import com.sharekari.config.AppProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

@Service
@ConditionalOnProperty(prefix = "sharekari.storage", name = "type", havingValue = "local", matchIfMissing = true)
public class LocalStorageService implements StorageService {

    private final Path rootDir;
    private final byte[] secretBytes;

    public LocalStorageService(AppProperties properties) {
        this.rootDir = Paths.get(properties.getStorage().getLocalDir()).toAbsolutePath().normalize();
        this.secretBytes = properties.getStorage().getSigningSecret().getBytes(StandardCharsets.UTF_8);
        try {
            Files.createDirectories(this.rootDir);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not initialize local storage directory: " + this.rootDir, ex);
        }
    }

    @Override
    public PresignedRequest createUploadUrl(String storageKey, String contentType, long contentLength, Duration ttl) {
        long expires = Instant.now().plus(ttl).getEpochSecond();
        String sig = sign("PUT", storageKey, expires);
        String url = UriComponentsBuilder.fromPath("/api/local-storage")
                .queryParam("key", storageKey)
                .queryParam("exp", expires)
                .queryParam("sig", sig)
                .encode(StandardCharsets.UTF_8)
                .toUriString();
        return new PresignedRequest(url, "PUT", Map.of("Content-Type", contentType));
    }

    @Override
    public PresignedRequest createDownloadUrl(String storageKey, String downloadFilename, Duration ttl) {
        long expires = Instant.now().plus(ttl).getEpochSecond();
        String sig = sign("GET", storageKey, expires);
        String url = UriComponentsBuilder.fromPath("/api/local-storage")
                .queryParam("key", storageKey)
                .queryParam("name", downloadFilename)
                .queryParam("exp", expires)
                .queryParam("sig", sig)
                .encode(StandardCharsets.UTF_8)
                .toUriString();
        return new PresignedRequest(url, "GET", Map.of());
    }

    @Override
    public long getObjectSize(String storageKey) {
        Path target = resolveSafe(storageKey);
        try {
            return Files.isRegularFile(target) ? Files.size(target) : -1L;
        } catch (IOException ex) {
            return -1L;
        }
    }

    @Override
    public void deleteObject(String storageKey) {
        Path target = resolveSafe(storageKey);
        try {
            Files.deleteIfExists(target);
        } catch (IOException ignored) {
            // Cleanup job can retry later if file was busy.
        }
    }

    public Path resolveSafe(String storageKey) {
        Path resolved = rootDir.resolve(storageKey).normalize();
        if (!resolved.startsWith(rootDir)) {
            throw new SecurityException("Invalid storage key path");
        }
        return resolved;
    }

    public boolean verify(String method, String storageKey, long expires, String signature) {
        if (Instant.now().getEpochSecond() > expires || signature == null || signature.isBlank()) {
            return false;
        }
        String expected = sign(method, storageKey, expires);
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                signature.getBytes(StandardCharsets.UTF_8)
        );
    }

    private String sign(String method, String storageKey, long expires) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secretBytes, "HmacSHA256"));
            String payload = method + ":" + storageKey + ":" + expires;
            byte[] raw = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to sign local storage URL", ex);
        }
    }
}
