package com.gov.chengdu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("biz_workorder")
public class BizWorkorder {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private String applyNo;
    private String title;
    private Long categoryId;
    private String categoryName;
    private String targetAudience;
    private String companyName;
    private String legalPerson;
    private String businessLicense;
    private Long itemId;
    private String content;
    private Long submitterId;
    private String submitterName;
    private String applicantIdCard;
    private String contactName;
    private String contactPhone;
    private Long districtId;
    private String districtName;
    private String address;
    private String urgency;
    private String materialsJson;
    private String attachUrls;
    private Long deptId;
    private String deptName;
    private Long assigneeId;
    private String assigneeName;
    private String status;
    private Integer processStep;
    private String rejectReason;
    private String result;
    private String resultAttach;
    private Integer rating;
    private String ratingComment;
    private String userRemark;
    private LocalDateTime ratingTime;
    private LocalDateTime acceptTime;
    private LocalDateTime completeTime;
    private LocalDateTime deadline;
    private Integer isOverdue;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
