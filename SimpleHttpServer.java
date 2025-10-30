import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.InetSocketAddress;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Pure Java 8 HTTP Server for RAG Chat Storage
 * No external dependencies - runs with just Java 8
 */
public class SimpleHttpServer {
    
    // In-memory storage (for testing purposes)
    private static final Map<Long, ChatSession> sessions = new ConcurrentHashMap<>();
    private static final Map<Long, List<ChatMessage>> messages = new ConcurrentHashMap<>();
    private static final AtomicLong sessionIdCounter = new AtomicLong(1);
    private static final AtomicLong messageIdCounter = new AtomicLong(1);
    
    public static void main(String[] args) throws IOException {
        // Create HTTP server on port 8080
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        
        // Add CORS headers to all responses
        server.createContext("/", new CorsHandler());
        
        // API endpoints
        server.createContext("/api/v1/health", new HealthHandler());
        server.createContext("/api/v1/sessions", new SessionHandler());
        server.createContext("/api/v1/sessions/", new MessageHandler());
        
        server.setExecutor(null); // Use default executor
        server.start();
        
        System.out.println("🚀 RAG Chat Storage Server started!");
        System.out.println("📡 Server running on: http://localhost:8080");
        System.out.println("\n📋 Available Endpoints:");
        System.out.println("   GET  /api/v1/health                    - Health check");
        System.out.println("   POST /api/v1/sessions                  - Create session");
        System.out.println("   GET  /api/v1/sessions?userId=<id>      - Get user sessions");
        System.out.println("   POST /api/v1/sessions/{id}/messages    - Add message");
        System.out.println("   GET  /api/v1/sessions/{id}/messages    - Get messages");
        System.out.println("\n🔧 Test with Postman: http://localhost:8080/api/v1/health");
        System.out.println("🛑 Press Ctrl+C to stop server");
    }
    
    // CORS Handler for all requests
    static class CorsHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            // Add CORS headers
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type, X-API-Key");
            
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(200, 0);
                exchange.close();
            }
        }
    }
    
    // Health Check Handler
    static class HealthHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            if ("GET".equals(exchange.getRequestMethod())) {
                String response = "{\n" +
                    "  \"status\": \"UP\",\n" +
                    "  \"service\": \"RAG Chat Storage\",\n" +
                    "  \"timestamp\": \"" + new Date() + "\",\n" +
                    "  \"sessions\": " + sessions.size() + ",\n" +
                    "  \"totalMessages\": " + messages.values().stream().mapToInt(List::size).sum() + "\n" +
                    "}";
                
                sendJsonResponse(exchange, 200, response);
            } else {
                sendJsonResponse(exchange, 405, "{\"error\": \"Method not allowed\"}");
            }
        }
    }
    
    // Session Handler
    static class SessionHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            
            if ("POST".equals(method)) {
                createSession(exchange);
            } else if ("GET".equals(method)) {
                getSessions(exchange);
            } else {
                sendJsonResponse(exchange, 405, "{\"error\": \"Method not allowed\"}");
            }
        }
        
        private void createSession(HttpExchange exchange) throws IOException {
            try {
                String body = readRequestBody(exchange);
                
                // Simple JSON parsing (basic implementation)
                String userId = extractJsonValue(body, "userId");
                String topic = extractJsonValue(body, "topic");
                
                if (userId == null || userId.isEmpty()) {
                    sendJsonResponse(exchange, 400, "{\"error\": \"userId is required\"}");
                    return;
                }
                
                Long sessionId = sessionIdCounter.getAndIncrement();
                ChatSession session = new ChatSession(sessionId, userId, topic != null ? topic : "General Chat");
                sessions.put(sessionId, session);
                messages.put(sessionId, new ArrayList<>());
                
                String response = "{\n" +
                    "  \"sessionId\": " + sessionId + ",\n" +
                    "  \"userId\": \"" + userId + "\",\n" +
                    "  \"topic\": \"" + session.topic + "\",\n" +
                    "  \"createdAt\": \"" + session.createdAt + "\",\n" +
                    "  \"status\": \"ACTIVE\"\n" +
                    "}";
                
                sendJsonResponse(exchange, 201, response);
                
            } catch (Exception e) {
                sendJsonResponse(exchange, 400, "{\"error\": \"Invalid request: " + e.getMessage() + "\"}");
            }
        }
        
        private void getSessions(HttpExchange exchange) throws IOException {
            String query = exchange.getRequestURI().getQuery();
            String userId = extractQueryParam(query, "userId");
            
            if (userId == null) {
                sendJsonResponse(exchange, 400, "{\"error\": \"userId parameter is required\"}");
                return;
            }
            
            StringBuilder response = new StringBuilder("[\n");
            boolean first = true;
            
            for (ChatSession session : sessions.values()) {
                if (session.userId.equals(userId)) {
                    if (!first) response.append(",\n");
                    response.append("  {\n")
                        .append("    \"sessionId\": ").append(session.id).append(",\n")
                        .append("    \"userId\": \"").append(session.userId).append("\",\n")
                        .append("    \"topic\": \"").append(session.topic).append("\",\n")
                        .append("    \"createdAt\": \"").append(session.createdAt).append("\",\n")
                        .append("    \"messageCount\": ").append(messages.get(session.id).size()).append("\n")
                        .append("  }");
                    first = false;
                }
            }
            
            response.append("\n]");
            sendJsonResponse(exchange, 200, response.toString());
        }
    }
    
    // Message Handler
    static class MessageHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();
            
            // Extract session ID from path like /api/v1/sessions/123/messages
            String[] parts = path.split("/");
            if (parts.length < 5) {
                sendJsonResponse(exchange, 400, "{\"error\": \"Invalid path\"}");
                return;
            }
            
            try {
                Long sessionId = Long.parseLong(parts[4]);
                
                if ("POST".equals(method)) {
                    addMessage(exchange, sessionId);
                } else if ("GET".equals(method)) {
                    getMessages(exchange, sessionId);
                } else {
                    sendJsonResponse(exchange, 405, "{\"error\": \"Method not allowed\"}");
                }
            } catch (NumberFormatException e) {
                sendJsonResponse(exchange, 400, "{\"error\": \"Invalid session ID\"}");
            }
        }
        
        private void addMessage(HttpExchange exchange, Long sessionId) throws IOException {
            if (!sessions.containsKey(sessionId)) {
                sendJsonResponse(exchange, 404, "{\"error\": \"Session not found\"}");
                return;
            }
            
            try {
                String body = readRequestBody(exchange);
                String content = extractJsonValue(body, "content");
                String role = extractJsonValue(body, "role");
                
                if (content == null || content.isEmpty()) {
                    sendJsonResponse(exchange, 400, "{\"error\": \"content is required\"}");
                    return;
                }
                
                Long messageId = messageIdCounter.getAndIncrement();
                ChatMessage message = new ChatMessage(messageId, sessionId, content, role != null ? role : "user");
                messages.get(sessionId).add(message);
                
                String response = "{\n" +
                    "  \"messageId\": " + messageId + ",\n" +
                    "  \"sessionId\": " + sessionId + ",\n" +
                    "  \"content\": \"" + content + "\",\n" +
                    "  \"role\": \"" + message.role + "\",\n" +
                    "  \"timestamp\": \"" + message.timestamp + "\"\n" +
                    "}";
                
                sendJsonResponse(exchange, 201, response);
                
            } catch (Exception e) {
                sendJsonResponse(exchange, 400, "{\"error\": \"Invalid request: " + e.getMessage() + "\"}");
            }
        }
        
        private void getMessages(HttpExchange exchange, Long sessionId) throws IOException {
            if (!sessions.containsKey(sessionId)) {
                sendJsonResponse(exchange, 404, "{\"error\": \"Session not found\"}");
                return;
            }
            
            List<ChatMessage> sessionMessages = messages.get(sessionId);
            StringBuilder response = new StringBuilder("[\n");
            
            for (int i = 0; i < sessionMessages.size(); i++) {
                ChatMessage msg = sessionMessages.get(i);
                if (i > 0) response.append(",\n");
                response.append("  {\n")
                    .append("    \"messageId\": ").append(msg.id).append(",\n")
                    .append("    \"sessionId\": ").append(msg.sessionId).append(",\n")
                    .append("    \"content\": \"").append(msg.content).append("\",\n")
                    .append("    \"role\": \"").append(msg.role).append("\",\n")
                    .append("    \"timestamp\": \"").append(msg.timestamp).append("\"\n")
                    .append("  }");
            }
            
            response.append("\n]");
            sendJsonResponse(exchange, 200, response.toString());
        }
    }
    
    // Helper methods
    private static void sendJsonResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(statusCode, response.length());
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }
    
    private static String readRequestBody(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        Scanner scanner = new Scanner(is).useDelimiter("\\A");
        return scanner.hasNext() ? scanner.next() : "";
    }
    
    private static String extractJsonValue(String json, String key) {
        String searchKey = "\"" + key + "\"";
        int keyIndex = json.indexOf(searchKey);
        if (keyIndex == -1) return null;
        
        int colonIndex = json.indexOf(":", keyIndex);
        if (colonIndex == -1) return null;
        
        int startQuote = json.indexOf("\"", colonIndex);
        if (startQuote == -1) return null;
        
        int endQuote = json.indexOf("\"", startQuote + 1);
        if (endQuote == -1) return null;
        
        return json.substring(startQuote + 1, endQuote);
    }
    
    private static String extractQueryParam(String query, String param) {
        if (query == null) return null;
        String[] pairs = query.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=");
            if (keyValue.length == 2 && keyValue[0].equals(param)) {
                return keyValue[1];
            }
        }
        return null;
    }
    
    // Simple data classes
    static class ChatSession {
        Long id;
        String userId;
        String topic;
        Date createdAt;
        
        ChatSession(Long id, String userId, String topic) {
            this.id = id;
            this.userId = userId;
            this.topic = topic;
            this.createdAt = new Date();
        }
    }
    
    static class ChatMessage {
        Long id;
        Long sessionId;
        String content;
        String role;
        Date timestamp;
        
        ChatMessage(Long id, Long sessionId, String content, String role) {
            this.id = id;
            this.sessionId = sessionId;
            this.content = content;
            this.role = role;
            this.timestamp = new Date();
        }
    }
}