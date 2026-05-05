package com.chatbot.support_system.config;

import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Value("${support.queue.name}")
    private String queueName;

    @Bean
    public Queue ticketQueue() {
        // This tells LavinMQ to create 'ticket_queue' if it doesn't exist
        return new Queue(queueName, true);
    }
}