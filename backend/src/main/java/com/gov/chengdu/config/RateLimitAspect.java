package com.gov.chengdu.config;

import com.gov.chengdu.annotation.RateLimit;
import com.gov.chengdu.common.Result;
import com.gov.chengdu.security.RateLimiter;
import com.gov.chengdu.security.SecurityUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class RateLimitAspect {

    private final RateLimiter rateLimiter;
    private final SecurityUtil securityUtil;

    @Around("@annotation(rateLimit)")
    public Object around(ProceedingJoinPoint pjp, RateLimit rateLimit) throws Throwable {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) return pjp.proceed();

        HttpServletRequest request = attrs.getRequest();
        Long userId = rateLimit.byUser() ? securityUtil.currentUserIdOrNull() : null;

        if (!rateLimiter.tryAcquire(rateLimit.key(), userId, request, rateLimit.limit(), rateLimit.window())) {
            return Result.fail(rateLimit.message());
        }

        return pjp.proceed();
    }
}
