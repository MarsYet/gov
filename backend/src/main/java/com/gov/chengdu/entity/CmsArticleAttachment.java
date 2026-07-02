package com.gov.chengdu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("cms_article_attachment")
public class CmsArticleAttachment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long articleId;
    private String fileName;
    private String fileUrl;
    private Long fileSize;
    private String fileType;
    private Integer downloadCount;
    private Integer sortOrder;
    private LocalDateTime createTime;
}
