package com.ragchat.storage.controllers;

import com.ragchat.storage.dtos.*;
import com.ragchat.storage.services.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/sessions")
@Tag(name = "Chat Sessions", description = "Manage chat sessions")
public class ChatSessionController {
    
    @Autowired
    private ChatService chatService;
    
    @PostMapping
    @Operation(summary = "Create a new chat session")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Session created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<SessionResponseDto> createSession(
            @Valid @RequestBody CreateSessionRequestDto request) {
        
        SessionResponseDto response = chatService.createSession(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    
    @GetMapping
    @Operation(summary = "Get all sessions for a user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Sessions retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<List<SessionResponseDto>> getUserSessions(
            @Parameter(description = "User ID") @RequestParam String userId) {
        
        List<SessionResponseDto> sessions = chatService.getUserSessions(userId);
        return ResponseEntity.ok(sessions);
    }
    
    @GetMapping("/{sessionId}")
    @Operation(summary = "Get a specific session")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Session retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Session not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<SessionResponseDto> getSession(
            @Parameter(description = "Session ID") @PathVariable Long sessionId,
            @Parameter(description = "User ID") @RequestParam String userId) {
        
        Optional<SessionResponseDto> session = chatService.getSession(sessionId, userId);
        return session.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }
    
    @PutMapping("/{sessionId}")
    @Operation(summary = "Update a session (rename or mark/unmark as favorite)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Session updated successfully"),
        @ApiResponse(responseCode = "404", description = "Session not found"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<SessionResponseDto> updateSession(
            @Parameter(description = "Session ID") @PathVariable Long sessionId,
            @Parameter(description = "User ID") @RequestParam String userId,
            @Valid @RequestBody UpdateSessionRequestDto request) {
        
        Optional<SessionResponseDto> updatedSession = chatService.updateSession(sessionId, userId, request);
        return updatedSession.map(ResponseEntity::ok)
                            .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{sessionId}")
    @Operation(summary = "Delete a session and all its messages")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Session deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Session not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<Void> deleteSession(
            @Parameter(description = "Session ID") @PathVariable Long sessionId,
            @Parameter(description = "User ID") @RequestParam String userId) {
        
        boolean deleted = chatService.deleteSession(sessionId, userId);
        return deleted ? ResponseEntity.noContent().build() 
                      : ResponseEntity.notFound().build();
    }
    
    @GetMapping("/favorites")
    @Operation(summary = "Get favorite sessions for a user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Favorite sessions retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<List<SessionResponseDto>> getFavoriteSessions(
            @Parameter(description = "User ID") @RequestParam String userId) {
        
        List<SessionResponseDto> favoriteSessions = chatService.getFavoriteSessions(userId);
        return ResponseEntity.ok(favoriteSessions);
    }
}