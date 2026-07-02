package com.gov.chengdu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("biz_workorder_log")
public class BizWorkorderLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private String orderNo;
    private String action;
    private String actionDesc;
    private String content;
    private String attachUrls;
    private Long operatorId;
    private String operatorName;
    private String operatorRole;
    private String fromStatus;
    private String toStatus;
    private LocalDateTime createTime;
}
