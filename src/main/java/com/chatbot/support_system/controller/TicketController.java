package com.chatbot.support_system.controller;

import com.chatbot.support_system.service.SupportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    @Autowired
    private SupportService supportService;

    // This replaces all your "Test" controllers
    @PostMapping("/create")
    public String createTicket(@RequestParam String userId,
                               @RequestParam String subject,
                               @RequestParam String message) {

        // This one call triggers: SQL Check -> Redis Check -> Mistral AI -> LavinMQ
        return supportService.classifyAndQueue(userId, subject, message);
    }
}