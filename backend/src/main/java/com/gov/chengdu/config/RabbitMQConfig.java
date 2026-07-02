package com.gov.chengdu.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_GOV = "gov.exchange";
    public static final String QUEUE_NOTIFICATION = "gov.notification.queue";
    public static final String QUEUE_LOG = "gov.log.queue";
    public static final String ROUTING_NOTIFICATION = "gov.notification";
    public static final String ROUTING_LOG = "gov.log";

    @Bean
    public TopicExchange govExchange() {
        return new TopicExchange(EXCHANGE_GOV, true, false);
    }

    @Bean
    public Queue notificationQueue() {
        return new Queue(QUEUE_NOTIFICATION, true);
    }

    @Bean
    public Queue logQueue() {
        return new Queue(QUEUE_LOG, true);
    }

    @Bean
    public Binding notificationBinding() {
        return BindingBuilder.bind(notificationQueue()).to(govExchange()).with(ROUTING_NOTIFICATION);
    }

    @Bean
    public Binding logBinding() {
        return BindingBuilder.bind(logQueue()).to(govExchange()).with(ROUTING_LOG);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
