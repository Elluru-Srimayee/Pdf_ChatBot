package com.pdfchat.backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

public class Exports {

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class DocumentChunk {
        private String id;
        private String content;
        private int chunkIndex;
        private List<Double> embedding;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class UploadResponse {
        private String sessionId;
        private String fileName;
        private int totalChunks;
        private int totalPages;
        private String message;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ChatMessage {
        private String role;
        private String content;
        private long timestamp;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ChatRequest {
        private String sessionId;
        private String question;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ChatResponse {
        private String answer;
        private List<String> relevantChunks;
        private boolean foundInDocument;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class OllamaEmbedRequest {
        private String model;
        private String prompt;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class OllamaEmbedResponse {
        private List<Double> embedding;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class OllamaChatMessage {
        private String role;
        private String content;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class OllamaOptions {
        private double temperature;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class OllamaChatRequest {
        private String model;
        private List<OllamaChatMessage> messages;
        private boolean stream;
        private OllamaOptions options;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class OllamaChatResponse {
        private OllamaChatMessage message;
        private boolean done;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class SessionInfo {
        private String sessionId;
        private String fileName;
        private int totalChunks;
        private List<ChatMessage> history;
    }
}
