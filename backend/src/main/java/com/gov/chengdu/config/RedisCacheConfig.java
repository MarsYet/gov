package com.gov.chengdu.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Redis 多级缓存配置 —— 不同业务数据不同 TTL
 */
@Configuration
@EnableCaching
public class RedisCacheConfig {

    // 缓存区域名称
    public static final String CACHE_CMS = "cms";           // CMS文章 30分钟
    public static final String CACHE_SERVICE = "service";   // 服务事项 1小时
    public static final String CACHE_DEPT = "dept";         // 部门 1小时
    public static final String CACHE_DISTRICT = "district"; // 地区 1小时
    public static final String CACHE_STATS = "stats";       // 统计 10分钟
    public static final String CACHE_HOT = "hot";           // 热点数据 5分钟

    @Bean
    public CacheManager cacheManager(RedisConnectionFactory factory) {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.activateDefaultTyping(
                BasicPolymorphicTypeValidator.builder().allowIfBaseType(Object.class).build(),
                ObjectMapper.DefaultTyping.NON_FINAL);
        GenericJackson2JsonRedisSerializer serializer = new GenericJackson2JsonRedisSerializer(mapper);
        RedisSerializationContext.SerializationPair<Object> pair =
                RedisSerializationContext.SerializationPair.fromSerializer(serializer);

        // 默认配置：30分钟
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(30))
                .serializeValuesWith(pair)
                .disableCachingNullValues();

        // 各区域独立TTL
        Map<String, RedisCacheConfiguration> configs = new HashMap<>();
        configs.put(CACHE_CMS, defaultConfig);                                                // 30min
        configs.put(CACHE_SERVICE, defaultConfig.entryTtl(Duration.ofHours(1)));             // 1h
        configs.put(CACHE_DEPT, defaultConfig.entryTtl(Duration.ofHours(1)));                // 1h
        configs.put(CACHE_DISTRICT, defaultConfig.entryTtl(Duration.ofHours(1)));            // 1h
        configs.put(CACHE_STATS, defaultConfig.entryTtl(Duration.ofMinutes(10)));            // 10min
        configs.put(CACHE_HOT, defaultConfig.entryTtl(Duration.ofMinutes(5)));               // 5min

        return RedisCacheManager.builder(factory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(configs)
                .transactionAware()
                .build();
    }
}
