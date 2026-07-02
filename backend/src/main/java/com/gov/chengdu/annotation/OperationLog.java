package com.gov.chengdu.annotation;

import java.lang.annotation.*;

/**
 * 操作日志注解，标记需要自动记录操作日志的方法
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperationLog {

    /** 模块名称，如：工单管理、系统管理、用户管理 */
    String module();

    /** 操作类型，如：创建、删除、登录、分配、处理 */
    String action();

    /** 操作描述，支持 SpEL 表达式，如：'删除用户 #id' */
    String description() default "";
}
