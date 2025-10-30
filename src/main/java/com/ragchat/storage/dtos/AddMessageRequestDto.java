package com.ragchat.storage.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AddMessageRequestDto {
    
    @NotBlank(message = "Sender is required")
    @Size(min = 1, max = 50, message = "Sender must be between 1 and 50 characters")
    private String sender; // "user" or "assistant"
    
    @NotBlank(message = "Content is required")
    private String content;
    
    private String contextData; // Optional
    
    // Constructors
    public AddMessageRequestDto() {}
    
    public AddMessageRequestDto(String sender, String content) {
        this.sender = sender;
        this.content = content;
    }
    
    public AddMessageRequestDto(String sender, String content, String contextData) {
        this.sender = sender;
        this.content = content;
        this.contextData = contextData;
    }
    
    // Getters and Setters
    public String getSender() {
        return sender;
    }
    
    public void setSender(String sender) {
        this.sender = sender;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public String getContextData() {
        return contextData;
    }
    
    public void setContextData(String contextData) {
        this.contextData = contextData;
    }
}