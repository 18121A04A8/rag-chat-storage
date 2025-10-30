package com.ragchat.storage.configs;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Order(1)
public class ApiKeyAuthenticationFilter implements Filter {
    
    @Value("${app.api-key}")
    private String validApiKey;
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // Skip authentication for health check and Swagger endpoints
        String requestURI = httpRequest.getRequestURI();
        if (requestURI.startsWith("/api/v1/health") || 
            requestURI.startsWith("/swagger") || 
            requestURI.startsWith("/v3/api-docs") ||
            requestURI.startsWith("/actuator")) {
            chain.doFilter(request, response);
            return;
        }
        
        String apiKey = httpRequest.getHeader("X-API-Key");
        
        if (apiKey == null || !apiKey.equals(validApiKey)) {
            httpResponse.setStatus(401);
            httpResponse.setContentType("application/json");
            httpResponse.getWriter().write("{\"error\":\"Unauthorized\",\"message\":\"Invalid or missing API key\"}");
            return;
        }
        
        chain.doFilter(request, response);
    }
}