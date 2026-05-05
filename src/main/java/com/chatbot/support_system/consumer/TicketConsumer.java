package com.chatbot.support_system.consumer;

import com.chatbot.support_system.repository.TicketRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class TicketConsumer {

    private final TicketRepository repository;

    public TicketConsumer(TicketRepository repository) {
        this.repository = repository;
    }

    @RabbitListener(queues = "${support.queue.name}")
    public void processTicket(String message) {
        System.out.println(">>> WORKER: Received data from LavinMQ: " + message);

        try {
            // Expected format: userId,subject,message,category,priority
            String[] p = message.split(",");

            if (p.length < 5) {
                System.err.println(">>> WORKER ERROR: Invalid message format. Expected 5 parts.");
                return;
            }

            repository.saveTicketProcedure(p[0], p[1], p[2], p[3], p[4]);

            System.out.println(">>> WORKER: Success! Ticket and Message saved to DB.");
        } catch (Exception e) {
            System.err.println(">>> WORKER ERROR: Processing failed: " + e.getMessage());
        }
    }
}