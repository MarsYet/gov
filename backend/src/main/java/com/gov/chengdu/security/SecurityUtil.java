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
}
