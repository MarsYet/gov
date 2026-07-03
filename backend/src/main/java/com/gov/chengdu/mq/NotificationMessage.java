package com.gov.chengdu.mq;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationMessage implements Serializable {
    private String type;
    private Long targetUserId;
    private String title;
    private String content;
    private String bizType;
    private Long bizId;
    private String linkUrl;
    private LocalDateTime timestamp;
}
