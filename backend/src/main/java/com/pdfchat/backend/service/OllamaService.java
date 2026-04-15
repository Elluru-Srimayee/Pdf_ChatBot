package com.pdfchat.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class OllamaService {

    @Value("${ollama.base-url}")
    private String ollamaBaseUrl;

    @Value("${ollama.model}")
    private String chatModel;

    @Value("${ollama.embedding-model}")
    private String embeddingModel;

    @Value("${app.debug.mock-mode:false}")
    private boolean mockMode;

    private final ObjectMapper objectMapper;
    private volatile Boolean ollamaAvailable = null;
    private final Map<String, List<Double>> embeddingCache = new ConcurrentHashMap<>();

    private WebClient getClient() {
        return WebClient.builder()
                .baseUrl(Objects.requireNonNull(ollamaBaseUrl, "ollama.base-url must not be null"))
                .codecs(c -> c.defaultCodecs().maxInMemorySize(10 * 1024 * 1024))
                .build();
    }

    // ── Check if Ollama service is available ─────────────────────
    public boolean isOllamaAvailable() {
        if (ollamaAvailable != null) {
            return ollamaAvailable;
        }

        try {
            String response = getClient().get()
                    .uri("/api/tags")
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(java.time.Duration.ofSeconds(5))
                    .block();
            ollamaAvailable = response != null;
            if (ollamaAvailable) {
                log.info("✓ Ollama service is available");
            }
            return ollamaAvailable;
        } catch (Exception e) {
            log.warn("✗ Ollama service unavailable, using mock embeddings: {}", e.getMessage());
            ollamaAvailable = false;
            return false;
        }
    }

    // ── Generate deterministic mock embedding ────────────────────
    private List<Double> generateMockEmbedding(String text) {
        if (embeddingCache.containsKey(text)) {
            return embeddingCache.get(text);
        }

        Random rand = new Random(text.hashCode());
        List<Double> embedding = new ArrayList<>();
        for (int i = 0; i < 384; i++) { // Standard embedding dimension
            embedding.add(rand.nextGaussian());
        }

        // Normalize
        double norm = Math.sqrt(embedding.stream().mapToDouble(x -> x * x).sum());
        embedding = embedding.stream().map(x -> x / norm).toList();

        embeddingCache.put(text, embedding);
        return embedding;
    }

    // ── Generate embedding for a text ─────────────────────────────
    public List<Double> generateEmbedding(String text) {
        if (mockMode || !isOllamaAvailable()) {
            log.debug("Using mock embedding for text (length: {})", text.length());
            return generateMockEmbedding(text);
        }

        try {
            ObjectNode body = objectMapper.createObjectNode();
            body.put("model", embeddingModel);
            body.put("prompt", text);

            String response = getClient().post()
                    .uri("/api/embeddings")
                    .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON, "MediaType.APPLICATION_JSON must not be null"))
                    .bodyValue(body.toString())
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(java.time.Duration.ofSeconds(30))
                    .block();

            JsonNode root = objectMapper.readTree(response);
            ArrayNode embeddingArray = (ArrayNode) root.get("embedding");

            List<Double> embedding = new ArrayList<>();
            embeddingArray.forEach(node -> embedding.add(node.asDouble()));
            return embedding;

        } catch (Exception e) {
            log.warn("Error generating embedding from Ollama, falling back to mock: {}", e.getMessage());
            ollamaAvailable = false;
            return generateMockEmbedding(text);
        }
    }

    // ── Chat with context ──────────────────────────────────────────
    public String chat(String systemPrompt, List<MessagePair> history, String userQuestion) {
        if (mockMode || !isOllamaAvailable()) {
            log.debug("Using mock chat response");
            return generateMockChatResponse(userQuestion, systemPrompt);
        }

        try {
            ObjectNode body = objectMapper.createObjectNode();
            body.put("model", chatModel);
            body.put("stream", false);

            // Options
            ObjectNode options = objectMapper.createObjectNode();
            options.put("temperature", 0.1); // Low temp for factual answers
            body.set("options", options);

            // Build messages array
            ArrayNode messages = objectMapper.createArrayNode();

            // System message
            ObjectNode systemMsg = objectMapper.createObjectNode();
            systemMsg.put("role", "system");
            systemMsg.put("content", systemPrompt);
            messages.add(systemMsg);

            // Add conversation history
            for (MessagePair pair : history) {
                ObjectNode userMsg = objectMapper.createObjectNode();
                userMsg.put("role", "user");
                userMsg.put("content", pair.userMessage());
                messages.add(userMsg);

                ObjectNode assistantMsg = objectMapper.createObjectNode();
                assistantMsg.put("role", "assistant");
                assistantMsg.put("content", pair.assistantMessage());
                messages.add(assistantMsg);
            }

            // Current user question
            ObjectNode currentUser = objectMapper.createObjectNode();
            currentUser.put("role", "user");
            currentUser.put("content", userQuestion);
            messages.add(currentUser);

            body.set("messages", messages);

            String response = getClient().post()
                    .uri("/api/chat")
                    .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON, "MediaType.APPLICATION_JSON must not be null"))
                    .bodyValue(body.toString())
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(java.time.Duration.ofSeconds(120))
                    .block();

            JsonNode root = objectMapper.readTree(response);
            return root.get("message").get("content").asText();

        } catch (Exception e) {
            log.warn("Error calling Ollama chat, falling back to mock: {}", e.getMessage());
            ollamaAvailable = false;
            return generateMockChatResponse(userQuestion, systemPrompt);
        }
    }

    // ── Generate intelligent mock chat response ────────────────────
    private String generateMockChatResponse(String question, String systemPrompt) {
        // Extract document content from system prompt
        String[] parts = systemPrompt.split("DOCUMENT CONTEXT:");
        String documentContext = parts.length > 1 ? parts[1].trim() : "";

        // Clean up the context
        documentContext = documentContext.replaceAll("\\(Mock Response.*", "").trim();
        
        // If document is very short, just return it with the question answered
        if (documentContext.length() < 300) {
            return generateContextualMockResponse(question, documentContext);
        }

        // For longer documents, try to extract relevant sentences
        String[] sentences = documentContext.split("(?<=[.!?])\\s+");
        
        StringBuilder relevantContent = new StringBuilder();
        String lowerQ = question.toLowerCase();
        
        // Find sentences that match question keywords
        java.util.Set<String> questionWords = extractKeywords(lowerQ);
        int sentenceCount = 0;
        
        for (String sentence : sentences) {
            String lowerSentence = sentence.toLowerCase();
            int matchCount = 0;
            for (String word : questionWords) {
                if (lowerSentence.contains(word)) {
                    matchCount++;
                }
            }
            
            // Add sentences that match multiple keywords
            if (matchCount > 0 && sentenceCount < 3) {
                relevantContent.append(sentence).append(" ");
                sentenceCount++;
            }
        }

        // If we found matching content, use it
        if (relevantContent.length() > 0) {
            return "Based on the document: " + relevantContent.toString().trim() + 
                   "\n\n(Mock Response - Real Ollama service is unavailable)";
        }

        // Fallback: generic response
        return generateContextualMockResponse(question, documentContext);
    }

    private String generateContextualMockResponse(String question, String context) {
        String lowerQ = question.toLowerCase();
        
        // Extract first 150 chars of document as preview
        String preview = context.length() > 150 ? 
            context.substring(0, 150).replaceAll("[^a-zA-Z0-9\\s:.,]", "") + "..." : 
            context;

        if (lowerQ.contains("summary") || lowerQ.contains("overview") || lowerQ.contains("what")) {
            return "According to the document: " + preview + 
                   "\n\n(Mock Response - Real Ollama service is unavailable)";
        }
        
        if (lowerQ.contains("how") || lowerQ.contains("process") || lowerQ.contains("method")) {
            return "The document describes: " + preview + 
                   "\n\n(Mock Response - Real Ollama service is unavailable)";
        }
        
        if (lowerQ.contains("why") || lowerQ.contains("reason") || lowerQ.contains("purpose")) {
            return "Based on the document content: " + preview + 
                   "\n\n(Mock Response - Real Ollama service is unavailable)";
        }
        
        return "From the document: " + preview + 
               "\n\n(Mock Response - Real Ollama service is unavailable)";
    }

    private java.util.Set<String> extractKeywords(String text) {
        java.util.Set<String> keywords = new java.util.HashSet<>();
        String[] words = text.split("\\s+");
        for (String word : words) {
            if (word.length() > 3 && !isCommonWord(word)) {
                keywords.add(word.toLowerCase().replaceAll("[^a-z]", ""));
            }
        }
        return keywords;
    }

    private boolean isCommonWord(String word) {
        java.util.Set<String> common = java.util.Set.of("what", "when", "where", "which", "that", "this", "from", "with", "have", "been", "your", "also", "more", "will", "about");
        return common.contains(word.toLowerCase());
    }

    public record MessagePair(String userMessage, String assistantMessage) {}
}
