package com.pdfchat.backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

// ── Document Chunk (used internally for RAG) ──────────────────────
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class DocumentChunk {
    private String id;
    private String content;
    private int chunkIndex;
    private List<Double> embedding;
}

// ── Upload Response ───────────────────────────────────────────────
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class UploadResponse {
    private String sessionId;
    private String fileName;
    private int totalChunks;
    private int totalPages;
    private String message;
}

// ── Chat Message ──────────────────────────────────────────────────
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class ChatMessage {
    private String role; // "user" or "assistant"
    private String content;
    private long timestamp;
}

// ── Chat Request ──────────────────────────────────────────────────
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class ChatRequest {
    private String sessionId;
    private String question;
}

// ── Chat Response ─────────────────────────────────────────────────
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class ChatResponse {
    private String answer;
    private List<String> relevantChunks;
    private boolean foundInDocument;
}

// ── Ollama Embed Request ──────────────────────────────────────────
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class OllamaEmbedRequest {
    private String model;
    private String prompt;
}

// ── Ollama Embed Response ─────────────────────────────────────────
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class OllamaEmbedResponse {
    private List<Double> embedding;
}

// ── Ollama Chat Request ───────────────────────────────────────────
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class OllamaChatRequest {
    private String model;
    private List<OllamaChatMessage> messages;
    private boolean stream;
    private OllamaOptions options;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class OllamaChatMessage {
    private String role;
    private String content;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class OllamaOptions {
    private double temperature;
}

// ── Ollama Chat Response ──────────────────────────────────────────
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class OllamaChatResponse {
    private OllamaChatMessage message;
    private boolean done;
}

// ── Session Info ──────────────────────────────────────────────────
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class SessionInfo {
    private String sessionId;
    private String fileName;
    private int totalChunks;
    private List<ChatMessage> history;
}
