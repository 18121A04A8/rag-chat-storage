package com.ragchat.storage.dtos;

import java.time.LocalDateTime;

public class MessageResponseDto {
    
    private Long id;
    private String sender;
    private String content;
    private String contextData;
    private LocalDateTime createdAt;
    private Integer messageOrder;
    
    // Constructors
    public MessageResponseDto() {}
    
    public MessageResponseDto(Long id, String sender, String content, String contextData, 
                            LocalDateTime createdAt, Integer messageOrder) {
        this.id = id;
        this.sender = sender;
        this.content = content;
        this.contextData = contextData;
        this.createdAt = createdAt;
        this.messageOrder = messageOrder;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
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
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public Integer getMessageOrder() {
        return messageOrder;
    }
    
    public void setMessageOrder(Integer messageOrder) {
        this.messageOrder = messageOrder;
    }
}