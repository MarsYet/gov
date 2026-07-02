package com.gov.chengdu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("biz_complaint_log")
public class BizComplaintLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long complaintId;
    private String action; // submit提交/accept受理/assign转办/handle处理/complete办结/reject退回
    private Long operatorId;
    private String operatorName;
    private String content;
    private LocalDateTime createTime;
}
