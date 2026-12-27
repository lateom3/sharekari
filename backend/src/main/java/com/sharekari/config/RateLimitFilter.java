package com.sharekari.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private final AppProperties properties;
    private final Map<String, WindowCounter> generalCounters = new ConcurrentHashMap<>();
    private final Map<String, WindowCounter> roomCreateCounters = new ConcurrentHashMap<>();

    public RateLimitFilter(AppProperties properties) {
        this.properties = properties;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (!properties.getRateLimit().isEnabled()
                || "OPTIONS".equalsIgnoreCase(request.getMethod())
                || !request.getRequestURI().startsWith("/api/")) {
            filterChain.doFilter(request, response);
            return;
        }

        String clientIp = extractClientIp(request);
        long now = Instant.now().getEpochSecond();

        if (!allow(generalCounters, clientIp, 60L, properties.getRateLimit().getRequestsPerMinute(), now)) {
            reject(response, "Too many requests. Please slow down.");
            return;
        }

        if ("POST".equalsIgnoreCase(request.getMethod()) && "/api/rooms".equals(request.getRequestURI())) {
            if (!allow(roomCreateCounters, clientIp, 3600L, properties.getRateLimit().getRoomCreatesPerHour(), now)) {
                reject(response, "Room creation limit reached. Try again later.");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private boolean allow(Map<String, WindowCounter> map, String key, long windowSeconds, int limit, long now) {
        if (map.size() > 10_000) {
            map.entrySet().removeIf(entry -> now - entry.getValue().windowStart >= windowSeconds * 2);
        }
        WindowCounter counter = map.compute(key, (k, existing) -> {
            if (existing == null || now - existing.windowStart >= windowSeconds) {
                return new WindowCounter(now, 1);
            }
            existing.count++;
            return existing;
        });
        return counter.count <= limit;
    }

    private String extractClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private void reject(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write("{\"error\":\"" + message + "\"}");
    }

    private static final class WindowCounter {
        final long windowStart;
        int count;

        WindowCounter(long windowStart, int count) {
            this.windowStart = windowStart;
            this.count = count;
        }
    }
}
