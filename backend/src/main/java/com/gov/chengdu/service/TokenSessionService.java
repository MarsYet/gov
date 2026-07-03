package com.gov.chengdu.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 多设备Token管理 —— 在线设备列表、强制下线
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TokenSessionService {

    private final RedisTemplate<String, Object> redisTemplate;

    private static final String PREFIX = "token:";
    private static final String DEVICES_PREFIX = "devices:";

    /** 存储token（登录时调用） */
    public void storeToken(Long userId, String token, int hours) {
        String key = PREFIX + userId;
        redisTemplate.opsForValue().set(key, token, hours, TimeUnit.HOURS);

        // 记录设备列表
        redisTemplate.opsForSet().add(DEVICES_PREFIX + userId, token);
        redisTemplate.expire(DEVICES_PREFIX + userId, hours, TimeUnit.HOURS);
    }

    /** 验证token */
    public boolean validateToken(Long userId, String token) {
        String stored = (String) redisTemplate.opsForValue().get(PREFIX + userId);
        return token.equals(stored);
    }

    /** 获取在线设备数 */
    public long getDeviceCount(Long userId) {
        Long size = redisTemplate.opsForSet().size(DEVICES_PREFIX + userId);
        return size != null ? size : 0;
    }

    /** 强制下线（清除所有token） */
    public void forceLogout(Long userId) {
        redisTemplate.delete(PREFIX + userId);
        redisTemplate.delete(DEVICES_PREFIX + userId);
        log.info("强制下线: userId={}", userId);
    }

    /** 主动登出（移除单个token） */
    public void logout(Long userId, String token) {
        redisTemplate.opsForSet().remove(DEVICES_PREFIX + userId, token);
        String currentToken = (String) redisTemplate.opsForValue().get(PREFIX + userId);
        if (token.equals(currentToken)) {
            redisTemplate.delete(PREFIX + userId);
        }
    }
}
