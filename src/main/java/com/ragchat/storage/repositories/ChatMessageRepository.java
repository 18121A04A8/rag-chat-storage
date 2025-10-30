package com.ragchat.storage.repositories;

import com.ragchat.storage.models.ChatMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    
    List<ChatMessage> findByChatSessionIdOrderByMessageOrderAsc(Long sessionId);
    
    Page<ChatMessage> findByChatSessionIdOrderByMessageOrderAsc(Long sessionId, Pageable pageable);
    
    @Query("SELECT cm FROM ChatMessage cm WHERE cm.chatSession.id = :sessionId AND cm.chatSession.userId = :userId ORDER BY cm.messageOrder ASC")
    List<ChatMessage> findBySessionIdAndUserIdOrderByMessageOrderAsc(@Param("sessionId") Long sessionId, 
                                                                     @Param("userId") String userId);
    
    @Query("SELECT cm FROM ChatMessage cm WHERE cm.chatSession.id = :sessionId AND cm.chatSession.userId = :userId ORDER BY cm.messageOrder ASC")
    Page<ChatMessage> findBySessionIdAndUserIdOrderByMessageOrderAsc(@Param("sessionId") Long sessionId, 
                                                                     @Param("userId") String userId, 
                                                                     Pageable pageable);
    
    @Query("SELECT COUNT(cm) FROM ChatMessage cm WHERE cm.chatSession.id = :sessionId")
    Integer countBySessionId(@Param("sessionId") Long sessionId);
    
    void deleteByChatSessionId(Long sessionId);
}