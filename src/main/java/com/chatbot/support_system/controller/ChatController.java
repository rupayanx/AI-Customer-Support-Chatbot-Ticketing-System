package com.chatbot.support_system.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@RestController
public class ChatController {

    private final RestClient restClient;

    // Constructor creates the client once with the Base URL and Auth header
    public ChatController(@Value("${mistral.api.key}") String apiKey) {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.mistral.ai/v1")
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    @GetMapping("/ai/chat")
    public String chat(@RequestParam(defaultValue = "Tell me a 5 word story about a robot.") String message) {

        // Prepare the payload for Mistral
        Map<String, Object> requestBody = Map.of(
                "model", "mistral-small-latest",
                "messages", List.of(Map.of("role", "user", "content", message))
        );

        // Send request and map response to a Map for easy traversal
        Map<String, Object> response = restClient.post()
                .uri("/chat/completions")
                .body(requestBody)
                .retrieve()
                .body(Map.class);

        // Extracting: choices[0] -> message -> content
        if (response != null && response.containsKey("choices")) {
            List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
            Map<String, Object> firstChoice = choices.get(0);
            Map<String, Object> messageObj = (Map<String, Object>) firstChoice.get("message");
            return messageObj.get("content").toString();
        }

        return "Error: Could not retrieve response from AI.";
    }
}