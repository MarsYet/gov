package com.gov.chengdu.aspect;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.gov.chengdu.annotation.OperationLog;
import com.gov.chengdu.entity.SysOperationLog;
import com.gov.chengdu.mapper.SysOperationLogMapper;
import com.gov.chengdu.security.SecurityUtil;
import com.gov.chengdu.security.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final SysOperationLogMapper operationLogMapper;
    private final SecurityUtil securityUtil;

    @Around("@annotation(opLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperationLog opLog) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = null;
        try {
            result = joinPoint.proceed();
            return result;
        } finally {
            long costTime = System.currentTimeMillis() - start;
            try {
                saveLog(joinPoint, opLog, costTime);
            } catch (Exception e) {
                log.error("记录操作日志失败", e);
            }
        }
    }
    private void saveLog(ProceedingJoinPoint joinPoint, OperationLog opLog, long costTime) {
        SysOperationLog logEntry = new SysOperationLog();

        // 操作用户
        UserPrincipal user = securityUtil.currentUser();
        if (user != null) {
            logEntry.setUserId(user.getUserId());
            logEntry.setUsername(user.getUsername());
            logEntry.setRealName(user.getRealName() != null ? user.getRealName() : user.getUsername());
        }

        // 模块/操作/描述
        logEntry.setModule(opLog.module());
        logEntry.setAction(opLog.action());
        logEntry.setDescription(opLog.description());

        // 请求信息
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            logEntry.setIp(getClientIp(request));
            logEntry.setUserAgent(request.getHeader("User-Agent"));
        }

        // 请求参数
        logEntry.setRequestParams(getRequestParams(joinPoint));

        logEntry.setCostTime(costTime);
        logEntry.setCreateTime(LocalDateTime.now());

        operationLogMapper.insert(logEntry);
    }

    private String getRequestParams(ProceedingJoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String[] paramNames = signature.getParameterNames();
        Object[] args = joinPoint.getArgs();
        if (paramNames == null || args == null || args.length == 0) {
            return "{}";
        }
        List<String> params = new ArrayList<>();
        for (int i = 0; i < args.length; i++) {
            if (args[i] instanceof HttpServletRequest
                    || args[i] instanceof jakarta.servlet.http.HttpServletResponse) {
                continue;
            }
            String name = i < paramNames.length ? paramNames[i] : ("arg" + i);
            Object value = args[i];
            if (value == null) {
                params.add("\"" + name + "\":null");
            } else if (value instanceof String || value instanceof Number || value instanceof Boolean) {
                params.add("\"" + name + "\":\"" + value + "\"");
            } else {
                // 对象类型序列化为 JSON，截断防止过长
                String json = JSONUtil.toJsonStr(value);
                if (json != null && json.length() > 2000) {
                    json = json.substring(0, 2000) + "...";
                }
                params.add("\"" + name + "\":" + (json != null ? json : "null"));
            }
        }
        return "{" + String.join(",", params) + "}";
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多级代理取第一个 IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
