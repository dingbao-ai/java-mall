package com.javamall.common.auth;

import com.javamall.common.exception.BizException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenService {
    private static final String PREFIX_TOKEN = "mall:auth:token:";
    private static final String PREFIX_CONFIRM = "mall:order:confirm:";
    private static final Duration TOKEN_TTL = Duration.ofDays(7);
    private static final Duration CONFIRM_TTL = Duration.ofMinutes(15);

    private final StringRedisTemplate redisTemplate;
    private final Map<String, String> localFallback = new ConcurrentHashMap<>();

    public TokenService(@Autowired(required = false) StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public record AuthUser(Long memberId, String username, String role) {}

    public String createToken(Long memberId, String username, String role) {
        String token = UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "");
        String value = memberId + "|" + username + "|" + role;
        set(PREFIX_TOKEN + token, value, TOKEN_TTL);
        return token;
    }

    public AuthUser resolveToken(String authHeader) {
        if (authHeader == null || authHeader.isBlank()) {
            return null;
        }
        String token = authHeader.startsWith("Bearer ") ? authHeader.substring(7).trim() : authHeader.trim();
        if (token.isEmpty()) {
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
        return new AuthUser(Long.parseLong(parts[0]), parts[1], parts[2]);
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
        delete(PREFIX_TOKEN + token);
    }

    public String issueConfirmToken(Long memberId) {
        String token = UUID.randomUUID().toString().replace("-", "");
        set(PREFIX_CONFIRM + memberId + ":" + token, "1", CONFIRM_TTL);
        return token;
    }

    /**
     * Atomically consume a one-time order idempotency token.
     */
    public boolean consumeConfirmToken(Long memberId, String token) {
        if (token == null || token.isBlank()) {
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
        return localFallback.remove(key) != null;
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
        localFallback.put(key, value);
    }

    private String get(String key) {
        if (redisTemplate != null) {
            try {
                return redisTemplate.opsForValue().get(key);
            } catch (Exception ignored) {
                // fallback below
            }
        }
        return localFallback.get(key);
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
