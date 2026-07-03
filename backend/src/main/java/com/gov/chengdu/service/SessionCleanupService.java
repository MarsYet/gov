package com.gov.chengdu.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * 定时任务 —— 清理过期会话、初始化计数器
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SessionCleanupService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final StatsCounterService statsCounterService;

    /** 每日凌晨初始化统计计数器（从DB同步真实数据到Redis） */
    // @Scheduled(cron = "0 5 0 * * ?") — 需要 @EnableScheduling
    public void syncStatsFromDB() {
        log.info("定时任务：同步统计数据到Redis...");
        // 此处可调用statsCounterService.initCounters() 从 DB 加载真实数据
    }
}
