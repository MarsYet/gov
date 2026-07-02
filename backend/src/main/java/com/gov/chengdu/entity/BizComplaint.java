package com.gov.chengdu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("biz_complaint")
public class BizComplaint {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String complaintNo;
    private String type; // complaint投诉/suggestion建议/report举报/reflection反映
    private String title;
    private String content;
    private Long submitterId;
    private String submitterName;
    private Long districtId;
    private String districtName;
    private Long deptId;
    private String deptName;
    private String status; // pending待受理/processing处理中/completed已办结/rejected已退回
    private String priority; // normal普通/urgent紧急
    private String attachUrls;
    private String handleResult;
    private Long handlerId;
    private String handlerName;
    private LocalDateTime handleTime;
    private Integer rating;
    private String ratingComment;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
