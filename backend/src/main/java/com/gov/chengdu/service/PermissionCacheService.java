package com.gov.chengdu.service;

import com.gov.chengdu.entity.SysRole;
import com.gov.chengdu.entity.SysUser;
import com.gov.chengdu.mapper.SysRoleMapper;
import com.gov.chengdu.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * RBAC 权限缓存 —— 角色权限存 Redis，变更时主动清除
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PermissionCacheService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final SysRoleMapper roleMapper;
    private final SysUserMapper userMapper;

    private static final String PREFIX = "perm:";
    private static final long TTL_HOURS = 12;

    /** 获取用户角色code（缓存） */
    public String getUserRoleCode(Long userId) {
        String key = PREFIX + "role:" + userId;
        String cached = (String) redisTemplate.opsForValue().get(key);
        if (cached != null) return cached;

        SysUser user = userMapper.selectById(userId);
        if (user == null || user.getRoleCode() == null) return "citizen";

        redisTemplate.opsForValue().set(key, user.getRoleCode(), TTL_HOURS, TimeUnit.HOURS);
        return user.getRoleCode();
    }

    /** 检查用户是否有某角色 */
    public boolean hasRole(Long userId, String... roleCodes) {
        String userRole = getUserRoleCode(userId);
        for (String rc : roleCodes) {
            if (rc.equals(userRole)) return true;
        }
        return false;
    }

    /** 权限变更时清除缓存 */
    public void evictUser(Long userId) {
        redisTemplate.delete(PREFIX + "role:" + userId);
        log.debug("权限缓存已清除: userId={}", userId);
    }

    /** 获取角色信息（缓存） */
    public SysRole getRole(String roleCode) {
        String key = PREFIX + "roleInfo:" + roleCode;
        SysRole cached = (SysRole) redisTemplate.opsForValue().get(key);
        if (cached != null) return cached;

        SysRole role = roleMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getRoleCode, roleCode));
        if (role != null) {
            redisTemplate.opsForValue().set(key, role, TTL_HOURS, TimeUnit.HOURS);
        }
        return role;
    }
}
