package com.gov.chengdu.mq;

import com.gov.chengdu.config.RabbitMQConfig;
import com.gov.chengdu.entity.SysNotification;
import com.gov.chengdu.entity.SysOperationLog;
import com.gov.chengdu.mapper.SysNotificationMapper;
import com.gov.chengdu.mapper.SysOperationLogMapper;
import com.gov.chengdu.service.OssService;
import com.gov.chengdu.service.SseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class MqConsumer {

    private final SysNotificationMapper notificationMapper;
    private final SysOperationLogMapper operationLogMapper;
    private final OssService ossService;
    private final SseService sseService;

    private static final Path CACHE_DIR = Paths.get("./cache/images").toAbsolutePath().normalize();

    static {
        try { Files.createDirectories(CACHE_DIR); } catch (Exception ignored) {}
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_NOTIFICATION)
    @Transactional
    public void handleNotification(NotificationMessage msg) {
        try {
            if (!"notification".equals(msg.getType())) return;

            SysNotification notification = new SysNotification();
            notification.setUserId(msg.getTargetUserId());
            notification.setTitle(msg.getTitle());
            notification.setContent(msg.getContent());
            notification.setType(msg.getType());
            notification.setCategory(msg.getBizType() != null ? msg.getBizType() : "system");
            notification.setRelatedId(msg.getBizId());
            notification.setLinkUrl(msg.getLinkUrl());
            notification.setIcon(resolveIcon(msg.getBizType()));
            notification.setIsRead(0);
            notification.setCreateTime(LocalDateTime.now());
            notificationMapper.insert(notification);

            // SSE 实时推送未读数给对应用户
            sseService.pushUnreadCount(msg.getTargetUserId());
            log.info("MQ通知已入库: userId={}, category={}, title={}", msg.getTargetUserId(), msg.getBizType(), msg.getTitle());
        } catch (Exception e) {
            log.error("MQ通知处理失败", e);
        }
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_LOG)
    @Transactional
    public void handleLog(NotificationMessage msg) {
        try {
            if ("log".equals(msg.getType())) {
                SysOperationLog logEntry = new SysOperationLog();
                logEntry.setUserId(msg.getTargetUserId());
                logEntry.setModule(msg.getBizType());
                logEntry.setAction(msg.getTitle());
                logEntry.setDescription(msg.getContent());
                logEntry.setCreateTime(LocalDateTime.now());
                operationLogMapper.insert(logEntry);
            } else if ("cache_warm".equals(msg.getType())) {
                warmupImage(msg.getContent());
            }
        } catch (Exception e) {
            log.error("MQ日志处理失败", e);
        }
    }

    private String resolveIcon(String bizType) {
        if (bizType == null) return "bell";
        return switch (bizType) {
            case "workorder" -> "document-checked";
            case "certificate" -> "ticket";
            case "complaint" -> "chat-line-round";
            case "system" -> "setting";
            default -> "bell";
        };
    }

    private void warmupImage(String imageUrl) {
        try {
            if (ossService.isOssAvailable() && imageUrl != null && imageUrl.startsWith("https://")) {
                String objectKey = ossService.extractObjectKey(imageUrl);
                Path cachedFile = CACHE_DIR.resolve(objectKey);
                if (!Files.exists(cachedFile)) {
                    Files.createDirectories(cachedFile.getParent());
                    try (InputStream stream = ossService.getFileStreamByKey(objectKey)) {
                        Files.copy(stream, cachedFile, StandardCopyOption.REPLACE_EXISTING);
                    }
                    log.info("MQ异步预热图片成功: {}", objectKey);
                }
            }
        } catch (Exception e) {
            log.warn("MQ异步预热图片失败: {}", e.getMessage());
        }
    }
}
