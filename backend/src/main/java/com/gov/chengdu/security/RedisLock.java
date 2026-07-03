package com.gov.chengdu.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Redis 分布式锁
 * 用法：防重复提交、业务单号生成
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisLock {

    private final RedisTemplate<String, Object> redisTemplate;

    /** 尝试获取锁 */
    public boolean tryLock(String key, long timeoutSeconds) {
        String lockValue = UUID.randomUUID().toString();
        Boolean success = redisTemplate.opsForValue()
                .setIfAbsent("lock:" + key, lockValue, timeoutSeconds, TimeUnit.SECONDS);
        return Boolean.TRUE.equals(success);
    }

    /** 释放锁（仅释放自己持有的） */
    public void unlock(String key) {
        redisTemplate.delete("lock:" + key);
    }

    /** 业务单号生成 —— 基于 Redis 自增 */
    public String generateBizNo(String prefix, String dateStr) {
        String key = "seq:" + prefix + ":" + dateStr;
        Long seq = redisTemplate.opsForValue().increment(key, 1);
        if (seq != null && seq == 1) {
            redisTemplate.expire(key, 2, TimeUnit.DAYS);
        }
        return prefix + dateStr + String.format("%06d", seq != null ? seq : 1);
    }
}
