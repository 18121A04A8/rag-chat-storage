package com.ragchat.storage.services;

import com.ragchat.storage.dtos.*;
import com.ragchat.storage.models.ChatMessage;
import com.ragchat.storage.models.ChatSession;
import com.ragchat.storage.repositories.ChatMessageRepository;
import com.ragchat.storage.repositories.ChatSessionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class ChatService {
    
    private static final Logger logger = LoggerFactory.getLogger(ChatService.class);
    
    @Autowired
    private ChatSessionRepository chatSessionRepository;
    
    @Autowired
    private ChatMessageRepository chatMessageRepository;
    
    // Session Management
    public SessionResponseDto createSession(CreateSessionRequestDto request) {
        logger.info("Creating new chat session for user: {}", request.getUserId());
        
        ChatSession session = new ChatSession(request.getSessionName(), request.getUserId());
        ChatSession savedSession = chatSessionRepository.save(session);
        
        logger.info("Created chat session with ID: {}", savedSession.getId());
        return convertToSessionResponseDto(savedSession, 0);
    }
    
    public List<SessionResponseDto> getUserSessions(String userId) {
        logger.info("Retrieving sessions for user: {}", userId);
        
        List<ChatSession> sessions = chatSessionRepository.findByUserIdOrderByUpdatedAtDesc(userId);
        return sessions.stream()
                .map(session -> {
                    Integer messageCount = chatMessageRepository.countBySessionId(session.getId());
                    return convertToSessionResponseDto(session, messageCount);
                })
                .collect(Collectors.toList());
    }
    
    public Optional<SessionResponseDto> getSession(Long sessionId, String userId) {
        logger.info("Retrieving session {} for user: {}", sessionId, userId);
        
        Optional<ChatSession> session = chatSessionRepository.findByIdAndUserId(sessionId, userId);
        if (session.isPresent()) {
            Integer messageCount = chatMessageRepository.countBySessionId(sessionId);
            return Optional.of(convertToSessionResponseDto(session.get(), messageCount));
        }
        return Optional.empty();
    }
    
    public Optional<SessionResponseDto> updateSession(Long sessionId, String userId, UpdateSessionRequestDto request) {
        logger.info("Updating session {} for user: {}", sessionId, userId);
        
        Optional<ChatSession> sessionOpt = chatSessionRepository.findByIdAndUserId(sessionId, userId);
        if (sessionOpt.isPresent()) {
            ChatSession session = sessionOpt.get();
            session.setSessionName(request.getSessionName());
            if (request.getIsFavorite() != null) {
                session.setIsFavorite(request.getIsFavorite());
            }
            
            ChatSession updatedSession = chatSessionRepository.save(session);
            Integer messageCount = chatMessageRepository.countBySessionId(sessionId);
            
            logger.info("Updated session {}", sessionId);
            return Optional.of(convertToSessionResponseDto(updatedSession, messageCount));
        }
        
        logger.warn("Session {} not found for user {}", sessionId, userId);
        return Optional.empty();
    }
    
    public boolean deleteSession(Long sessionId, String userId) {
        logger.info("Deleting session {} for user: {}", sessionId, userId);
        
        if (chatSessionRepository.existsByIdAndUserId(sessionId, userId)) {
            chatMessageRepository.deleteByChatSessionId(sessionId);
            chatSessionRepository.deleteByIdAndUserId(sessionId, userId);
            
            logger.info("Deleted session {}", sessionId);
            return true;
        }
        
        logger.warn("Session {} not found for user {}", sessionId, userId);
        return false;
    }
    
    public List<SessionResponseDto> getFavoriteSessions(String userId) {
        logger.info("Retrieving favorite sessions for user: {}", userId);
        
        List<ChatSession> sessions = chatSessionRepository.findByUserIdAndIsFavoriteTrueOrderByUpdatedAtDesc(userId);
        return sessions.stream()
                .map(session -> {
                    Integer messageCount = chatMessageRepository.countBySessionId(session.getId());
                    return convertToSessionResponseDto(session, messageCount);
                })
                .collect(Collectors.toList());
    }
    
    // Message Management
    public Optional<MessageResponseDto> addMessage(Long sessionId, String userId, AddMessageRequestDto request) {
        logger.info("Adding message to session {} for user: {}", sessionId, userId);
        
        Optional<ChatSession> sessionOpt = chatSessionRepository.findByIdAndUserId(sessionId, userId);
        if (sessionOpt.isPresent()) {
            ChatSession session = sessionOpt.get();
            
            Integer nextOrder = chatMessageRepository.countBySessionId(sessionId) + 1;
            
            ChatMessage message = new ChatMessage(request.getSender(), request.getContent(), 
                                                request.getContextData(), session);
            message.setMessageOrder(nextOrder);
            
            ChatMessage savedMessage = chatMessageRepository.save(message);
            
            // Update session's updated_at timestamp
            chatSessionRepository.save(session);
            
            logger.info("Added message {} to session {}", savedMessage.getId(), sessionId);
            return Optional.of(convertToMessageResponseDto(savedMessage));
        }
        
        logger.warn("Session {} not found for user {}", sessionId, userId);
        return Optional.empty();
    }
    
    public List<MessageResponseDto> getSessionMessages(Long sessionId, String userId) {
        logger.info("Retrieving messages for session {} and user: {}", sessionId, userId);
        
        List<ChatMessage> messages = chatMessageRepository.findBySessionIdAndUserIdOrderByMessageOrderAsc(sessionId, userId);
        return messages.stream()
                .map(this::convertToMessageResponseDto)
                .collect(Collectors.toList());
    }
    
    public Page<MessageResponseDto> getSessionMessages(Long sessionId, String userId, Pageable pageable) {
        logger.info("Retrieving paginated messages for session {} and user: {}", sessionId, userId);
        
        Page<ChatMessage> messages = chatMessageRepository.findBySessionIdAndUserIdOrderByMessageOrderAsc(sessionId, userId, pageable);
        return messages.map(this::convertToMessageResponseDto);
    }
    
    // Helper methods
    private SessionResponseDto convertToSessionResponseDto(ChatSession session, Integer messageCount) {
        return new SessionResponseDto(
            session.getId(),
            session.getSessionName(),
            session.getUserId(),
            session.getIsFavorite(),
            session.getCreatedAt(),
            session.getUpdatedAt(),
            messageCount
        );
    }
    
    private MessageResponseDto convertToMessageResponseDto(ChatMessage message) {
        return new MessageResponseDto(
            message.getId(),
            message.getSender(),
            message.getContent(),
            message.getContextData(),
            message.getCreatedAt(),
            message.getMessageOrder()
        );
    }
}