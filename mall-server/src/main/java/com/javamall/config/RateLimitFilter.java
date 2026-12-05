package com.javamall.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class RateLimitFilter extends OncePerRequestFilter {
    private record Rule(String bucket, int maxRequests, long windowSeconds) {}
    private record LocalWindow(AtomicInteger count, long resetAtMillis) {}

    private final StringRedisTemplate redisTemplate;
    private final Map<String, LocalWindow> localWindows = new ConcurrentHashMap<>();

    public RateLimitFilter(@Autowired(required = false) StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        Rule rule = matchRule(request.getMethod(), request.getRequestURI());
        if (rule == null) {
            filterChain.doFilter(request, response);
            return;
        }
        String ip = resolveClientIp(request);
        if (!allow(rule.bucket() + ":" + ip, rule.maxRequests(), rule.windowSeconds())) {
            response.setStatus(429);
            response.setHeader("Retry-After", String.valueOf(rule.windowSeconds()));
            response.setContentType("application/json;charset=UTF-8");
            String body = "{\"code\":429,\"message\":\"请求过于频繁，请稍后再试\",\"data\":null,\"timestamp\":"
                    + System.currentTimeMillis() + "}";
            response.getOutputStream().write(body.getBytes(StandardCharsets.UTF_8));
            return;
        }
        filterChain.doFilter(request, response);
    }

    private Rule matchRule(String method, String uri) {
        if (!"POST".equalsIgnoreCase(method)) {
            return null;
        }
        if ("/api/v1/auth/login".equals(uri)) {
            return new Rule("login", 15, 60);
        }
        if ("/api/v1/auth/register".equals(uri)) {
            return new Rule("register", 5, 3600);
        }
        if ("/api/v1/orders".equals(uri)) {
            return new Rule("order", 20, 60);
        }
        if (uri.startsWith("/api/v1/coupons/claim/")) {
            return new Rule("coupon", 20, 60);
        }
        if ("/api/v1/member/addresses".equals(uri)) {
            return new Rule("address", 20, 3600);
        }
        return null;
    }

    private boolean allow(String key, int limit, long windowSeconds) {
        String redisKey = "mall:rl:" + key;
        if (redisTemplate != null) {
            try {
                Long count = redisTemplate.opsForValue().increment(redisKey);
                if (count != null && count == 1L) {
                    redisTemplate.expire(redisKey, Duration.ofSeconds(windowSeconds));
                }
                return count == null || count <= limit;
            } catch (Exception ignored) {
                // fallback to local memory
            }
        }
        long now = System.currentTimeMillis();
        if (localWindows.size() > 10_000) {
            localWindows.entrySet().removeIf(e -> e.getValue().resetAtMillis() <= now);
        }
        LocalWindow w = localWindows.compute(key, (k, existing) -> {
            if (existing == null || existing.resetAtMillis() <= now) {
                return new LocalWindow(new AtomicInteger(1), now + windowSeconds * 1000L);
            }
            existing.count().incrementAndGet();
            return existing;
        });
        return w.count().get() <= limit;
    }

    private String resolveClientIp(HttpServletRequest request) {
        String cfIp = request.getHeader("CF-Connecting-IP");
        if (cfIp != null && !cfIp.isBlank()) {
            return cfIp.trim();
        }
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
