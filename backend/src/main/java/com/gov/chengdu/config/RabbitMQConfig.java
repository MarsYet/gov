package com.gov.chengdu.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * RabbitMQ 配置 —— 含死信队列实现失败重试
 */
@Configuration
public class RabbitMQConfig {

    // ============ 交换机 ============
    public static final String EXCHANGE_GOV = "gov.exchange";
    public static final String EXCHANGE_DLX = "gov.dlx.exchange";

    // ============ 业务队列 ============
    public static final String QUEUE_NOTIFICATION = "gov.notification.queue";
    public static final String QUEUE_LOG = "gov.log.queue";

    // ============ 死信队列 ============
    public static final String QUEUE_NOTIFICATION_DLX = "gov.notification.dlx.queue";
    public static final String QUEUE_LOG_DLX = "gov.log.dlx.queue";

    // ============ 路由键 ============
    public static final String ROUTING_NOTIFICATION = "gov.notification";
    public static final String ROUTING_LOG = "gov.log";
    public static final String ROUTING_NOTIFICATION_DLX = "gov.notification.dlx";
    public static final String ROUTING_LOG_DLX = "gov.log.dlx";

    // ============ 交换机定义 ============
    @Bean
    public TopicExchange govExchange() {
        return new TopicExchange(EXCHANGE_GOV, true, false);
    }

    @Bean
    public TopicExchange dlxExchange() {
        return new TopicExchange(EXCHANGE_DLX, true, false);
    }

    // ============ 业务队列（绑定死信交换机） ============
    @Bean
    public Queue notificationQueue() {
        Map<String, Object> args = new HashMap<>();
        args.put("x-dead-letter-exchange", EXCHANGE_DLX);
        args.put("x-dead-letter-routing-key", ROUTING_NOTIFICATION_DLX);
        args.put("x-message-ttl", 30000); // 30秒未消费则转入死信
        return new Queue(QUEUE_NOTIFICATION, true, false, false, args);
    }

    @Bean
    public Queue logQueue() {
        Map<String, Object> args = new HashMap<>();
        args.put("x-dead-letter-exchange", EXCHANGE_DLX);
        args.put("x-dead-letter-routing-key", ROUTING_LOG_DLX);
        args.put("x-message-ttl", 30000);
        return new Queue(QUEUE_LOG, true, false, false, args);
    }

    // ============ 死信队列 ============
    @Bean
    public Queue notificationDlxQueue() {
        return new Queue(QUEUE_NOTIFICATION_DLX, true);
    }

    @Bean
    public Queue logDlxQueue() {
        return new Queue(QUEUE_LOG_DLX, true);
    }

    // ============ 绑定 ============
    @Bean
    public Binding notificationBinding() {
        return BindingBuilder.bind(notificationQueue()).to(govExchange()).with(ROUTING_NOTIFICATION);
    }

    @Bean
    public Binding logBinding() {
        return BindingBuilder.bind(logQueue()).to(govExchange()).with(ROUTING_LOG);
    }

    @Bean
    public Binding notificationDlxBinding() {
        return BindingBuilder.bind(notificationDlxQueue()).to(dlxExchange()).with(ROUTING_NOTIFICATION_DLX);
    }

    @Bean
    public Binding logDlxBinding() {
        return BindingBuilder.bind(logDlxQueue()).to(dlxExchange()).with(ROUTING_LOG_DLX);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
