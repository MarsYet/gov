package com.gov.chengdu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("biz_user_favorite")
public class BizUserFavorite {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long itemId;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
