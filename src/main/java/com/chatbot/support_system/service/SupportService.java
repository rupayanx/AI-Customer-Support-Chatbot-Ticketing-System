package com.chatbot.support_system.service;

import com.chatbot.support_system.repository.TicketRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
public class SupportService {

    private final TicketRepository repository;
    private final StringRedisTemplate redisTemplate;
    private final RabbitTemplate rabbitTemplate;
    private final RestClient restClient;

    @Value("${mistral.api.key}")
    private String apiKey;

    @Value("${support.queue.name}")
    private String queueName;

    public SupportService(TicketRepository repository,
                          StringRedisTemplate redisTemplate,
                          RabbitTemplate rabbitTemplate) {
        this.repository = repository;
        this.redisTemplate = redisTemplate;
        this.rabbitTemplate = rabbitTemplate;
        // The Base URL for Mistral API
        this.restClient = RestClient.builder().baseUrl("https://api.mistral.ai/v1").build();
    }

    public String classifyAndQueue(String userId, String subject, String message) {
        // 1. Validate User
        if (!repository.userExists(userId)) return "Error: User not found.";

        // 2. Check Redis Cache to save API costs
        String cacheKey = "analysis:" + Math.abs((subject + message).hashCode());
        String cached = redisTemplate.opsForValue().get(cacheKey);

        String category, priority;
        if (cached != null) {
            String[] parts = cached.split("\\|");
            category = parts[0];
            priority = parts[1];
        } else {
            // 3. ACTUAL AI CALL
            String aiResult = callMistralAI(subject, message);
            String[] parts = aiResult.split(",");
            category = parts[0].trim().toUpperCase();
            priority = parts[1].trim().toUpperCase();

            // Cache for 1 hour
            redisTemplate.opsForValue().set(cacheKey, category + "|" + priority, 1, TimeUnit.HOURS);
        }

        // 4. Push to LavinMQ
        String payload = String.join(",", userId, subject, message, category, priority);
        rabbitTemplate.convertAndSend(queueName, payload);

        return "AI Analysis: Category=" + category + ", Priority=" + priority + ". Ticket Queued!";
    }

    private String callMistralAI(String subject, String message) {
        try {
            // This prompt forces the AI to give us a machine-readable format
            String prompt = String.format(
                    "Classify this support ticket. Subject: %s. Message: %s. " +
                            "Return only 'CATEGORY,PRIORITY'. " +
                            "Categories: TECHNICAL, BILLING, OTHER. " +
                            "Priorities: HIGH, MEDIUM, LOW. " +
                            "Example response: TECHNICAL,LOW", subject, message);

            Map<String, Object> body = Map.of(
                    "model", "mistral-tiny",
                    "messages", List.of(
                            Map.of("role", "user", "content", prompt)
                    )
            );

            Map response = restClient.post()
                    .uri("/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            // Extract the text from the JSON response
            List choices = (List) response.get("choices");
            Map choice = (Map) choices.get(0);
            Map msg = (Map) choice.get("message");
            return (String) msg.get("content");

        } catch (Exception e) {
            System.err.println("AI Error: " + e.getMessage());
            return "OTHER,MEDIUM"; // Fallback if AI fails
        }
    }
}