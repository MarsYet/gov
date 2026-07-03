package com.gov.chengdu.annotation;

import java.lang.annotation.*;

/** 限流注解 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {
    String key() default "default";    // 业务前缀
    int limit() default 10;            // 限制次数
    int window() default 60;           // 时间窗口（秒）
    boolean byUser() default true;     // true=按用户限流，false=按IP
    String message() default "操作过于频繁，请稍后再试";
}
