package com.sharekari.storage;

import java.time.Duration;
import java.util.Map;

public interface StorageService {

    PresignedRequest createUploadUrl(String storageKey, String contentType, long contentLength, Duration ttl);

    PresignedRequest createDownloadUrl(String storageKey, String downloadFilename, Duration ttl);

    /** Returns the stored object size in bytes, or -1 if the object does not exist. */
    long getObjectSize(String storageKey);

    void deleteObject(String storageKey);

    record PresignedRequest(String url, String method, Map<String, String> headers) {}
}
