package com.pdfchat.backend.service;

import com.pdfchat.backend.model.Exports.ChatMessage;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ChatSessionService {

    // sessionId -> list of chat messages
    private final Map<String, List<ChatMessage>> sessions = new ConcurrentHashMap<>();

    public void addMessage(String sessionId, String role, String content) {
        sessions.computeIfAbsent(sessionId, k -> new ArrayList<>())
                .add(ChatMessage.builder()
                        .role(role)
                        .content(content)
                        .timestamp(System.currentTimeMillis())
                        .build());
    }

    public List<ChatMessage> getHistory(String sessionId) {
        return sessions.getOrDefault(sessionId, Collections.emptyList());
    }

    // Get last N message pairs for context (to avoid token overflow)
    public List<OllamaService.MessagePair> getRecentPairs(String sessionId, int maxPairs) {
        List<ChatMessage> history = getHistory(sessionId);
        List<OllamaService.MessagePair> pairs = new ArrayList<>();

        // Walk through user/assistant pairs
        for (int i = 0; i < history.size() - 1; i += 2) {
            if (history.get(i).getRole().equals("user") && i + 1 < history.size()) {
                pairs.add(new OllamaService.MessagePair(
                        history.get(i).getContent(),
                        history.get(i + 1).getContent()
                ));
            }
        }

        // Return only last maxPairs
        int start = Math.max(0, pairs.size() - maxPairs);
        return pairs.subList(start, pairs.size());
    }

    public void clearSession(String sessionId) {
        sessions.remove(sessionId);
    }

    public boolean sessionExists(String sessionId) {
        return sessions.containsKey(sessionId);
    }
}
