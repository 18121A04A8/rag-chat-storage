package com.ragchat.storage.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UpdateSessionRequestDto {
    
    @NotBlank(message = "Session name is required")
    @Size(min = 1, max = 255, message = "Session name must be between 1 and 255 characters")
    private String sessionName;
    
    private Boolean isFavorite;
    
    // Constructors
    public UpdateSessionRequestDto() {}
    
    public UpdateSessionRequestDto(String sessionName, Boolean isFavorite) {
        this.sessionName = sessionName;
        this.isFavorite = isFavorite;
    }
    
    // Getters and Setters
    public String getSessionName() {
        return sessionName;
    }
    
    public void setSessionName(String sessionName) {
        this.sessionName = sessionName;
    }
    
    public Boolean getIsFavorite() {
        return isFavorite;
    }
    
    public void setIsFavorite(Boolean isFavorite) {
        this.isFavorite = isFavorite;
    }
}