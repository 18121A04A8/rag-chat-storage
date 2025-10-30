package com.ragchat.storage.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "chat_messages")
@EntityListeners(AuditingEntityListener.class)
public class ChatMessage {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull
    @Size(min = 1, max = 50)
    @Column(name = "sender", nullable = false)
    private String sender; // "user" or "assistant"
    
    @NotNull
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;
    
    @Column(name = "context_data", columnDefinition = "TEXT")
    private String contextData; // Optional retrieved context for RAG
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private ChatSession chatSession;
    
    @Column(name = "message_order")
    private Integer messageOrder;
    
    // Constructors
    public ChatMessage() {}
    
    public ChatMessage(String sender, String content, ChatSession chatSession) {
        this.sender = sender;
        this.content = content;
        this.chatSession = chatSession;
    }
    
    public ChatMessage(String sender, String content, String contextData, ChatSession chatSession) {
        this.sender = sender;
        this.content = content;
        this.contextData = contextData;
        this.chatSession = chatSession;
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
    
    public ChatSession getChatSession() {
        return chatSession;
    }
    
    public void setChatSession(ChatSession chatSession) {
        this.chatSession = chatSession;
    }
    
    public Integer getMessageOrder() {
        return messageOrder;
    }
    
    public void setMessageOrder(Integer messageOrder) {
        this.messageOrder = messageOrder;
    }
}