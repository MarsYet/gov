package com.gov.chengdu.mq;

import com.gov.chengdu.config.RabbitMQConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 死信队列消费者 —— 处理失败的通知/日志消息，记录并告警
 */
@Slf4j
@Component
public class DlxConsumer {

    @RabbitListener(queues = RabbitMQConfig.QUEUE_NOTIFICATION_DLX)
    public void handleNotificationDlx(NotificationMessage msg) {
        log.error("通知死信消息（可能处理失败或超时）: userId={}, title={}, category={}",
                msg.getTargetUserId(), msg.getTitle(), msg.getBizType());
        // 可在此处发钉钉/邮件告警
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_LOG_DLX)
    public void handleLogDlx(NotificationMessage msg) {
        log.error("日志死信消息: userId={}, action={}, content={}",
                msg.getTargetUserId(), msg.getTitle(), msg.getContent());
    }
}
