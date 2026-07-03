package com.gov.chengdu.mq;

import com.gov.chengdu.config.RabbitMQConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class MqProducer {

    private final RabbitTemplate rabbitTemplate;

    /** 异步发送通知 */
    public void sendNotification(Long targetUserId, String title, String content,
                                  String bizType, Long bizId, String linkUrl) {
        NotificationMessage msg = new NotificationMessage(
                "notification", targetUserId, title, content, bizType, bizId, linkUrl, LocalDateTime.now());
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_GOV,
                RabbitMQConfig.ROUTING_NOTIFICATION, msg);
    }

    /** 异步记录操作日志 */
    public void sendLog(Long userId, String action, String target, String detail) {
        NotificationMessage msg = new NotificationMessage(
                "log", userId, action, target, detail, null, null, LocalDateTime.now());
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_GOV,
                RabbitMQConfig.ROUTING_LOG, msg);
    }

    /** 图片缓存异步预热 */
    public void sendCacheWarm(String imageUrl) {
        NotificationMessage msg = new NotificationMessage(
                "cache_warm", null, "image_cache", imageUrl, null, null, null, LocalDateTime.now());
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_GOV,
                RabbitMQConfig.ROUTING_LOG, msg);
    }
}
