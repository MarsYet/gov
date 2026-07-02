package com.gov.chengdu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("biz_service_item")
public class BizServiceItem {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String itemName;
    
    private String itemCode;
    
    private Long categoryId;
    
    private String categoryCode;
    
    private String categoryName;

    private String serviceType;

    private String targetAudience;

    private String deptName;

    private String themeTag;

    private String applyConditions;

    private String applicableDistricts;
    
    private String description;
    
    private String requiredMaterials;
    
    private String processingTime;
    
    private String processingFlow;
    
    private String legalBasis;
    
    private String officeAddress;
    
    private String officeHours;
    
    private String contactPhone;
    
    private Integer sortOrder;
    
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}
