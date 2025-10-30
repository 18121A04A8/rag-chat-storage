package com.ragchat.storage.controllers;

import com.ragchat.storage.dtos.AddMessageRequestDto;
import com.ragchat.storage.dtos.MessageResponseDto;
import com.ragchat.storage.services.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/sessions/{sessionId}/messages")
@Tag(name = "Chat Messages", description = "Manage chat messages within sessions")
public class ChatMessageController {
    
    @Autowired
    private ChatService chatService;
    
    @PostMapping
    @Operation(summary = "Add a new message to a session")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Message added successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "404", description = "Session not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<MessageResponseDto> addMessage(
            @Parameter(description = "Session ID") @PathVariable Long sessionId,
            @Parameter(description = "User ID") @RequestParam String userId,
            @Valid @RequestBody AddMessageRequestDto request) {
        
        Optional<MessageResponseDto> message = chatService.addMessage(sessionId, userId, request);
        return message.map(m -> new ResponseEntity<>(m, HttpStatus.CREATED))
                     .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping
    @Operation(summary = "Get all messages for a session")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Messages retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Session not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<List<MessageResponseDto>> getSessionMessages(
            @Parameter(description = "Session ID") @PathVariable Long sessionId,
            @Parameter(description = "User ID") @RequestParam String userId) {
        
        List<MessageResponseDto> messages = chatService.getSessionMessages(sessionId, userId);
        return ResponseEntity.ok(messages);
    }
    
    @GetMapping("/paginated")
    @Operation(summary = "Get paginated messages for a session")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Paginated messages retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Session not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<Page<MessageResponseDto>> getSessionMessagesPaginated(
            @Parameter(description = "Session ID") @PathVariable Long sessionId,
            @Parameter(description = "User ID") @RequestParam String userId,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<MessageResponseDto> messages = chatService.getSessionMessages(sessionId, userId, pageable);
        return ResponseEntity.ok(messages);
    }
}