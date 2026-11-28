package com.architectai.ai.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Minimal, dependency-free rate limiter for the AI endpoints (/ai/**), which proxy to the
 * Anthropic API and cost real money per call. Applies a fixed-window counter per client IP.
 */
@Component
public class AiRateLimitingFilter extends OncePerRequestFilter {

    private static final int MAX_REQUESTS_PER_WINDOW = 10;
    private static final long WINDOW_MILLIS = 60_000L;
    private static final long STALE_ENTRY_MILLIS = WINDOW_MILLIS * 10;

    private final ConcurrentHashMap<String, Window> buckets = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                     @NonNull HttpServletResponse response,
                                     @NonNull FilterChain filterChain) throws ServletException, IOException {
        String path = request.getServletPath();
        if (path == null || !path.startsWith("/ai/")) {
            filterChain.doFilter(request, response);
            return;
        }

        long now = System.currentTimeMillis();
        maybePurgeExpired(now);

        String clientKey = resolveClientKey(request);
        if (!allow(clientKey, now)) {
            response.setStatus(429);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Rate limit exceeded. Please slow down.\"}");
            return;
        }
        filterChain.doFilter(request, response);
    }

    private boolean allow(String key, long now) {
        Window window = buckets.compute(key, (k, existing) ->
                (existing == null || now - existing.windowStart > WINDOW_MILLIS) ? new Window(now) : existing);
        return window.count.incrementAndGet() <= MAX_REQUESTS_PER_WINDOW;
    }

    private void maybePurgeExpired(long now) {
        if (ThreadLocalRandom.current().nextInt(100) == 0) {
            buckets.entrySet().removeIf(e -> now - e.getValue().windowStart > STALE_ENTRY_MILLIS);
        }
    }

    private String resolveClientKey(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private static final class Window {
        private final long windowStart;
        private final AtomicInteger count = new AtomicInteger(0);

        private Window(long windowStart) {
            this.windowStart = windowStart;
        }
    }
}
