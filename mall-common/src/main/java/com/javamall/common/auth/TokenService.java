package com.javamall.common.auth;

import com.javamall.common.exception.BizException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenService {
    private static final String PREFIX_TOKEN = "mall:auth:token:";
    private static final String PREFIX_CONFIRM = "mall:order:confirm:";
    private static final Duration TOKEN_TTL = Duration.ofDays(7);
    private static final Duration CONFIRM_TTL = Duration.ofMinutes(15);
    private static final int MAX_LOCAL_ENTRIES = 10_000;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private record LocalEntry(String value, long expiresAtMillis) {
        boolean isExpired() {
            return System.currentTimeMillis() > expiresAtMillis;
        }
    }

    private final StringRedisTemplate redisTemplate;
    private final Map<String, LocalEntry> localFallback = new ConcurrentHashMap<>();

    public TokenService(@Autowired(required = false) StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public record AuthUser(Long memberId, String username, String role) {}

    public String createToken(Long memberId, String username, String role) {
        String token = generateSecureToken(32);
        String value = memberId + "|" + username + "|" + role;
        set(PREFIX_TOKEN + token, value, TOKEN_TTL);
        return token;
    }

    public AuthUser resolveToken(String authHeader) {
        if (authHeader == null || authHeader.isBlank()) {
            return null;
        }
        String token = authHeader.startsWith("Bearer ") ? authHeader.substring(7).trim() : authHeader.trim();
        if (token.isEmpty() || token.length() > 128) {
            return null;
        }
        String raw = get(PREFIX_TOKEN + token);
        if (raw == null) {
            return null;
        }
        String[] parts = raw.split("\\|", 3);
        if (parts.length < 3) {
            return null;
        }
        try {
            return new AuthUser(Long.parseLong(parts[0]), parts[1], parts[2]);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public AuthUser requireMember(String authHeader) {
        AuthUser user = resolveToken(authHeader);
        if (user == null) {
            throw new BizException(401, "请先登录后再操作");
        }
        return user;
    }

    public AuthUser requireAdmin(String authHeader) {
        AuthUser user = requireMember(authHeader);
        if (!"ADMIN".equalsIgnoreCase(user.role())) {
            throw new BizException(403, "需要管理员权限");
        }
        return user;
    }

    public void revokeToken(String authHeader) {
        if (authHeader == null) return;
        String token = authHeader.startsWith("Bearer ") ? authHeader.substring(7).trim() : authHeader.trim();
        if (!token.isEmpty()) {
            delete(PREFIX_TOKEN + token);
        }
    }

    public String issueConfirmToken(Long memberId) {
        String token = generateSecureToken(24);
        set(PREFIX_CONFIRM + memberId + ":" + token, "1", CONFIRM_TTL);
        return token;
    }

    /**
     * Atomically consume a one-time order idempotency token.
     */
    public boolean consumeConfirmToken(Long memberId, String token) {
        if (token == null || token.isBlank() || token.length() > 128) {
            return false;
        }
        String key = PREFIX_CONFIRM + memberId + ":" + token;
        if (redisTemplate != null) {
            try {
                String val = redisTemplate.opsForValue().getAndDelete(key);
                return val != null;
            } catch (Exception ignored) {
                // fallback below
            }
        }
        LocalEntry removed = localFallback.remove(key);
        return removed != null && !removed.isExpired();
    }

    private String generateSecureToken(int numBytes) {
        byte[] bytes = new byte[numBytes];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private void set(String key, String value, Duration ttl) {
        if (redisTemplate != null) {
            try {
                redisTemplate.opsForValue().set(key, value, ttl);
                return;
            } catch (Exception ignored) {
                // fallback below
            }
        }
        if (localFallback.size() >= MAX_LOCAL_ENTRIES) {
            localFallback.entrySet().removeIf(e -> e.getValue().isExpired());
        }
        localFallback.put(key, new LocalEntry(value, System.currentTimeMillis() + ttl.toMillis()));
    }

    private String get(String key) {
        if (redisTemplate != null) {
            try {
                return redisTemplate.opsForValue().get(key);
            } catch (Exception ignored) {
                // fallback below
            }
        }
        LocalEntry entry = localFallback.get(key);
        if (entry == null) return null;
        if (entry.isExpired()) {
            localFallback.remove(key);
            return null;
        }
        return entry.value();
    }

    private void delete(String key) {
        if (redisTemplate != null) {
            try {
                redisTemplate.delete(key);
                return;
            } catch (Exception ignored) {
                // fallback below
            }
        }
        localFallback.remove(key);
    }
}
