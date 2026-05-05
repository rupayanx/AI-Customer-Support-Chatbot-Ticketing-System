package com.chatbot.support_system.dto;

import lombok.Data;

@Data
public class TicketRequest {
    private Long userId;
    private String subject;
    private String priority;
    private String initialMessage;
}