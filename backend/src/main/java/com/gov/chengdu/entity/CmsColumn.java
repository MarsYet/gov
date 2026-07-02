package com.gov.chengdu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("cms_column")
public class CmsColumn {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String columnName;
    private String columnCode;
    private String description;
    private String icon;
    private Integer sortOrder;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;

    /** 文章数量（非持久化，仅供前端展示） */
    @TableField(exist = false)
    private Long articleCount;
}
