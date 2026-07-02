package com.gov.chengdu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("cms_article")
public class CmsArticle {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String subTitle;
    private String summary;
    private String content;
    private String coverUrl;
    private Long columnId;
    private String columnName;
    private Long authorId;
    private String authorName;
    private Long deptId;
    private String deptName;
    private Long districtId;
    private String districtName;
    private String tags;
    private String source;
    /** draft草稿/pending待审核/published已发布/rejected驳回/archived归档 */
    private String status;
    private String auditRemark;
    private Integer isTop;
    private Integer isRecommend;
    private Integer isHot;
    private Integer isHomeShow;
    private Integer isCarousel;
    private Integer priority;
    private Integer viewCount;
    private LocalDateTime publishTime;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;

    /** 附件列表（非持久化） */
    @TableField(exist = false)
    private List<CmsArticleAttachment> attachments;
    /** 上一篇（非持久化） */
    @TableField(exist = false)
    private CmsArticle prev;
    /** 下一篇（非持久化） */
    @TableField(exist = false)
    private CmsArticle next;
}
