package com.ragchat.storage.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateSessionRequestDto {
    
    @NotBlank(message = "Session name is required")
    @Size(min = 1, max = 255, message = "Session name must be between 1 and 255 characters")
    private String sessionName;
    
    @NotBlank(message = "User ID is required")
    @Size(min = 1, max = 100, message = "User ID must be between 1 and 100 characters")
    private String userId;
    
    // Constructors
    public CreateSessionRequestDto() {}
    
    public CreateSessionRequestDto(String sessionName, String userId) {
        this.sessionName = sessionName;
        this.userId = userId;
    }
    
    // Getters and Setters
    public String getSessionName() {
        return sessionName;
    }
    
    public void setSessionName(String sessionName) {
        this.sessionName = sessionName;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
}