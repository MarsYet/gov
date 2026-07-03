package com.gov.chengdu.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class SecurityUtil {

    public UserPrincipal currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal) {
            return (UserPrincipal) auth.getPrincipal();
        }
        return null;
    }

    public Long currentUserId() {
        UserPrincipal user = currentUser();
        return user != null ? user.getUserId() : null;
    }

    public String currentRoleCode() {
        UserPrincipal user = currentUser();
        return user != null ? user.getRoleCode() : null;
    }

    /** 获取当前用户ID，未登录返回null */
    public Long currentUserIdOrNull() {
        try {
            return currentUserId();
        } catch (Exception e) {
            return null;
        }
    }
}
