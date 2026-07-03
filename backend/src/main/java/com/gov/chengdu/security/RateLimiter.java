package com.gov.chengdu.security;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Redis 滑动窗口限流器
 * 用法: @RateLimit(key="submit", limit=5, window=60)  → 每分钟5次
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimiter {

    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 检查是否被限流
     * @param prefix  业务前缀（submit/upload/captcha）
     * @param userId  用户ID（可为null，则按IP限流）
     * @param request HTTP请求（取IP用）
     * @param limit   限制次数
     * @param window  时间窗口（秒）
     * @return true=允许通过, false=被限流
     */
    public boolean tryAcquire(String prefix, Long userId, HttpServletRequest request, int limit, int window) {
        String key;
        if (userId != null) {
            key = "rate:" + prefix + ":user:" + userId;
        } else {
            String ip = getClientIp(request);
            key = "rate:" + prefix + ":ip:" + ip;
        }

        Long current = redisTemplate.opsForValue().increment(key, 1);
        if (current == null) return false;

        // 首次请求，设置过期时间
        if (current == 1) {
            redisTemplate.expire(key, window, TimeUnit.SECONDS);
        }

        if (current > limit) {
            log.warn("限流触发: key={}, count={}, limit={}", key, current, limit);
            return false;
        }
        return true;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip != null ? ip.split(",")[0].trim() : "unknown";
    }
}
