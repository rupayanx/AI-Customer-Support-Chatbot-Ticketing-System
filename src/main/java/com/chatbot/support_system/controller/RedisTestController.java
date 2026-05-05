package com.chatbot.support_system.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RedisTestController {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @GetMapping("/test-redis")
    public String testRedis(@RequestParam String key, @RequestParam String value) {
        // Save to Upstash
        redisTemplate.opsForValue().set(key, value);

        // Retrieve from Upstash
        Object result = redisTemplate.opsForValue().get(key);

        return "Saved to Redis! Retrieved value: " + result;
    }
}