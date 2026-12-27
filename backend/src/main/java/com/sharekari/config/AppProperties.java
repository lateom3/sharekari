package com.sharekari.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "sharekari")
public class AppProperties {

    private String publicAppUrl = "http://localhost:5173";
    private List<String> corsAllowedOrigins = List.of("http://localhost:5173");
    private int defaultTtlHours = 24;
    private int maxTtlHours = 168;
    private long maxFileSizeBytes = 104_857_600L;
    private long maxRoomSizeBytes = 524_288_000L;
    private int maxFilesPerRoom = 25;
    private int presignExpireMinutes = 10;
    private RateLimit rateLimit = new RateLimit();
    private Storage storage = new Storage();
    private Media media = new Media();

    public String getPublicAppUrl() { return publicAppUrl; }
    public void setPublicAppUrl(String publicAppUrl) { this.publicAppUrl = publicAppUrl; }

    public List<String> getCorsAllowedOrigins() { return corsAllowedOrigins; }
    public void setCorsAllowedOrigins(List<String> corsAllowedOrigins) { this.corsAllowedOrigins = corsAllowedOrigins; }

    public int getDefaultTtlHours() { return defaultTtlHours; }
    public void setDefaultTtlHours(int defaultTtlHours) { this.defaultTtlHours = defaultTtlHours; }

    public int getMaxTtlHours() { return maxTtlHours; }
    public void setMaxTtlHours(int maxTtlHours) { this.maxTtlHours = maxTtlHours; }

    public long getMaxFileSizeBytes() { return maxFileSizeBytes; }
    public void setMaxFileSizeBytes(long maxFileSizeBytes) { this.maxFileSizeBytes = maxFileSizeBytes; }

    public long getMaxRoomSizeBytes() { return maxRoomSizeBytes; }
    public void setMaxRoomSizeBytes(long maxRoomSizeBytes) { this.maxRoomSizeBytes = maxRoomSizeBytes; }

    public int getMaxFilesPerRoom() { return maxFilesPerRoom; }
    public void setMaxFilesPerRoom(int maxFilesPerRoom) { this.maxFilesPerRoom = maxFilesPerRoom; }

    public int getPresignExpireMinutes() { return presignExpireMinutes; }
    public void setPresignExpireMinutes(int presignExpireMinutes) { this.presignExpireMinutes = presignExpireMinutes; }

    public RateLimit getRateLimit() { return rateLimit; }
    public void setRateLimit(RateLimit rateLimit) { this.rateLimit = rateLimit; }

    public Storage getStorage() { return storage; }
    public void setStorage(Storage storage) { this.storage = storage; }

    public Media getMedia() { return media; }
    public void setMedia(Media media) { this.media = media; }

    public static class RateLimit {
        private boolean enabled = true;
        private int requestsPerMinute = 120;
        private int roomCreatesPerHour = 30;

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }

        public int getRequestsPerMinute() { return requestsPerMinute; }
        public void setRequestsPerMinute(int requestsPerMinute) { this.requestsPerMinute = requestsPerMinute; }

        public int getRoomCreatesPerHour() { return roomCreatesPerHour; }
        public void setRoomCreatesPerHour(int roomCreatesPerHour) { this.roomCreatesPerHour = roomCreatesPerHour; }
    }

    public static class Storage {
        private String type = "local";
        private String localDir = "./data/uploads";
        private String signingSecret = "dev-only-change-in-production";
        private S3 s3 = new S3();

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }

        public String getLocalDir() { return localDir; }
        public void setLocalDir(String localDir) { this.localDir = localDir; }

        public String getSigningSecret() { return signingSecret; }
        public void setSigningSecret(String signingSecret) { this.signingSecret = signingSecret; }

        public S3 getS3() { return s3; }
        public void setS3(S3 s3) { this.s3 = s3; }
    }

    public static class S3 {
        private String endpoint = "";
        private String region = "auto";
        private String bucket = "";
        private String accessKey = "";
        private String secretKey = "";
        private boolean pathStyleAccess = false;

        public String getEndpoint() { return endpoint; }
        public void setEndpoint(String endpoint) { this.endpoint = endpoint; }

        public String getRegion() { return region; }
        public void setRegion(String region) { this.region = region; }

        public String getBucket() { return bucket; }
        public void setBucket(String bucket) { this.bucket = bucket; }

        public String getAccessKey() { return accessKey; }
        public void setAccessKey(String accessKey) { this.accessKey = accessKey; }

        public String getSecretKey() { return secretKey; }
        public void setSecretKey(String secretKey) { this.secretKey = secretKey; }

        public boolean isPathStyleAccess() { return pathStyleAccess; }
        public void setPathStyleAccess(boolean pathStyleAccess) { this.pathStyleAccess = pathStyleAccess; }
    }

    public static class Media {
        private boolean enabled = false;

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
    }
}
