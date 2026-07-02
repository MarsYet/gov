package com.gov.chengdu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_operation_log")
public class SysOperationLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String username;
    private String realName;
    private String module;
    private String action;
    private String description;
    private String ip;
    private String userAgent;
    private String requestParams;
    private Long costTime;
    private LocalDateTime createTime;
}
