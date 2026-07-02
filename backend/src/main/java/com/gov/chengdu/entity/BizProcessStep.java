package com.gov.chengdu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("biz_process_step")
public class BizProcessStep {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private String orderNo;
    private Integer stepOrder;
    private String stepName;
    private String action;
    private String opinion;
    private Long operatorId;
    private String operatorName;
    private Long deptId;
    private String deptName;
    private String status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
