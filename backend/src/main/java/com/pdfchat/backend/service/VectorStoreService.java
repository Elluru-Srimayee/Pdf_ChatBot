package com.pdfchat.backend.service;

import com.pdfchat.backend.model.Exports.DocumentChunk;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@Service
public class VectorStoreService {

    @Value("${rag.top-k}")
    private int topK;

    // sessionId -> list of embedded chunks
    private final Map<String, List<DocumentChunk>> store = new ConcurrentHashMap<>();

    // sessionId -> document metadata
    private final Map<String, SessionMeta> metaStore = new ConcurrentHashMap<>();

    public record SessionMeta(String fileName, int totalChunks, int pageCount) {}

    // ── Store chunks for a session ────────────────────────────────
    public void storeChunks(String sessionId, List<DocumentChunk> chunks, String fileName, int pageCount) {
        store.put(sessionId, new ArrayList<>(chunks));
        metaStore.put(sessionId, new SessionMeta(fileName, chunks.size(), pageCount));
        log.info("Stored {} chunks for session {}", chunks.size(), sessionId);
    }

    // ── Retrieve top-k similar chunks ─────────────────────────────
    public List<DocumentChunk> search(String sessionId, List<Double> queryEmbedding) {
        List<DocumentChunk> chunks = store.get(sessionId);
        if (chunks == null || chunks.isEmpty()) {
            return Collections.emptyList();
        }

        // Score each chunk by cosine similarity
        return chunks.stream()
                .filter(c -> c.getEmbedding() != null && !c.getEmbedding().isEmpty())
                .map(chunk -> new AbstractMap.SimpleEntry<>(chunk, cosineSimilarity(queryEmbedding, chunk.getEmbedding())))
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .limit(topK)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    // ── Check if session exists ───────────────────────────────────
    public boolean sessionExists(String sessionId) {
        return store.containsKey(sessionId);
    }

    // ── Get session metadata ──────────────────────────────────────
    public Optional<SessionMeta> getSessionMeta(String sessionId) {
        return Optional.ofNullable(metaStore.get(sessionId));
    }

    // ── Remove session ────────────────────────────────────────────
    public void removeSession(String sessionId) {
        store.remove(sessionId);
        metaStore.remove(sessionId);
        log.info("Removed session {}", sessionId);
    }

    // ── Cosine similarity ──────────────────────────────────────────
    private double cosineSimilarity(List<Double> a, List<Double> b) {
        if (a.size() != b.size()) return 0.0;

        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (int i = 0; i < a.size(); i++) {
            dotProduct += a.get(i) * b.get(i);
            normA += a.get(i) * a.get(i);
            normB += b.get(i) * b.get(i);
        }

        if (normA == 0 || normB == 0) return 0.0;
        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}
