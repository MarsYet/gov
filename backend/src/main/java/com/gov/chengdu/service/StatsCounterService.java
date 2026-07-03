package com.gov.chengdu.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Redis 统计计数器 —— 实时办件量替代 count(*) DB 查询
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StatsCounterService {

    private final RedisTemplate<String, Object> redisTemplate;

    private static final String PREFIX = "stats:";

    /** 今日受理 +1 */
    public void incrTodayAccepted() {
        String key = PREFIX + "today:accepted:" + today();
        redisTemplate.opsForValue().increment(key, 1);
        redisTemplate.expire(key, 3, TimeUnit.DAYS);
    }

    /** 今日办结 +1 */
    public void incrTodayCompleted() {
        String key = PREFIX + "today:completed:" + today();
        redisTemplate.opsForValue().increment(key, 1);
    }

    /** 某区县受理 +1 */
    public void incrDistrictAccepted(Long districtId) {
        redisTemplate.opsForValue().increment(PREFIX + "district:" + districtId + ":accepted", 1);
    }

    /** 获取今日受理数 */
    public long getTodayAccepted() {
        Long v = (Long) redisTemplate.opsForValue().get(PREFIX + "today:accepted:" + today());
        // 如果 Redis 没有，降级到 null（调用方查 DB）
        return v != null ? v : -1;
    }

    /** 获取今日办结数 */
    public long getTodayCompleted() {
        Long v = (Long) redisTemplate.opsForValue().get(PREFIX + "today:completed:" + today());
        return v != null ? v : -1;
    }

    /** 获取某区县受理数 */
    public long getDistrictAccepted(Long districtId) {
        Long v = (Long) redisTemplate.opsForValue().get(PREFIX + "district:" + districtId + ":accepted");
        return v != null ? v : 0;
    }

    /** 初始化计数器（启动时从DB同步） */
    public void initCounters(Map<String, Long> counts) {
        counts.forEach((k, v) -> {
            redisTemplate.opsForValue().setIfAbsent(PREFIX + k, v, 3, TimeUnit.DAYS);
        });
    }

    private String today() {
        return java.time.LocalDate.now().toString();
    }
}
