package com.chatbot.support_system.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class TicketRepository {

    private final JdbcTemplate jdbcTemplate;

    public TicketRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean userExists(String userId) {
        String sql = "SELECT COUNT(*) FROM Users WHERE UserId = ?";
        try {
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, userId);
            return count != null && count > 0;
        } catch (Exception e) {
            return false;
        }
    }

    public void saveTicketProcedure(String userId, String subject, String message, String category, String priority) {
        // Named parameters must match the @ variables in the SQL script exactly
        String sql = "EXEC sp_CreateTicket @UserId = ?, @Subject = ?, @InitialMessage = ?, @Category = ?, @Priority = ?";

        try {
            jdbcTemplate.update(sql, userId, subject, message, category, priority);
            System.out.println(">>> REPO: Stored Procedure sp_CreateTicket executed successfully.");
        } catch (Exception e) {
            System.err.println(">>> REPO ERROR: Failed to execute SP: " + e.getMessage());
            throw e;
        }
    }
}