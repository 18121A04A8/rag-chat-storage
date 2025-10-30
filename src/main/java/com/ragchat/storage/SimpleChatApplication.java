package com.ragchat.storage;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class SimpleChatApplication {

    public static void main(String[] args) {
        SpringApplication.run(SimpleChatApplication.class, args);
    }
}

@RestController
@RequestMapping("/api/v1")
class SimpleController {
    
    @GetMapping("/health")
    public Map<String, String> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("message", "RAG Chat Storage Service is running");
        return response;
    }
    
    @PostMapping("/sessions")
    public Map<String, Object> createSession(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        response.put("id", 1);
        response.put("sessionName", request.get("sessionName"));
        response.put("userId", request.get("userId"));
        response.put("message", "Session created successfully");
        return response;
    }
    
    @GetMapping("/sessions")
    public Map<String, Object> getSessions(@RequestParam String userId) {
        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);
        response.put("sessions", "List of sessions for " + userId);
        response.put("message", "Sessions retrieved successfully");
        return response;
    }
    
    @PostMapping("/sessions/{sessionId}/messages")
    public Map<String, Object> addMessage(
            @PathVariable Long sessionId,
            @RequestParam String userId,
            @RequestBody Map<String, String> request) {
        
        Map<String, Object> response = new HashMap<>();
        response.put("messageId", 1);
        response.put("sessionId", sessionId);
        response.put("userId", userId);
        response.put("sender", request.get("sender"));
        response.put("content", request.get("content"));
        response.put("message", "Message added successfully");
        return response;
    }
}