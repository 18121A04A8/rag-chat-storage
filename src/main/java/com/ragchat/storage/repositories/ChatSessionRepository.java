package com.ragchat.storage.repositories;

import com.ragchat.storage.models.ChatSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatSessionRepository extends JpaRepository<ChatSession, Long> {
    
    List<ChatSession> findByUserIdOrderByUpdatedAtDesc(String userId);
    
    Page<ChatSession> findByUserIdOrderByUpdatedAtDesc(String userId, Pageable pageable);
    
    List<ChatSession> findByUserIdAndIsFavoriteTrueOrderByUpdatedAtDesc(String userId);
    
    Optional<ChatSession> findByIdAndUserId(Long id, String userId);
    
    @Query("SELECT cs FROM ChatSession cs WHERE cs.userId = :userId AND cs.sessionName LIKE %:searchTerm%")
    List<ChatSession> findByUserIdAndSessionNameContaining(@Param("userId") String userId, 
                                                          @Param("searchTerm") String searchTerm);
    
    boolean existsByIdAndUserId(Long id, String userId);
    
    void deleteByIdAndUserId(Long id, String userId);
}