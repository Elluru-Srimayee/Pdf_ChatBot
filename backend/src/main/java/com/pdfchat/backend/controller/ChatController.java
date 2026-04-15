package com.pdfchat.backend.controller;

import com.pdfchat.backend.model.Exports.*;
import com.pdfchat.backend.service.RagService;
import com.pdfchat.backend.service.VectorStoreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ChatController {

    private final RagService ragService;
    private final VectorStoreService vectorStoreService;

    // ── Health Check ───────────────────────────────────────────────
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "ok", "service", "PDF Chatbot"));
    }

    // ── Upload & Analyze PDF ───────────────────────────────────────
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadPdf(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "File is empty"));
        }

        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".pdf")) {
            return ResponseEntity.badRequest().body(Map.of("error", "Only PDF files are supported"));
        }

        try {
            log.info("Received PDF upload: {}", filename);
            UploadResponse response = ragService.ingestPdf(file);
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            log.error("Error processing PDF: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to process PDF: " + e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "An unexpected error occurred: " + e.getMessage()));
        }
    }

    // ── Ask a Question ─────────────────────────────────────────────
    @PostMapping("/chat")
    public ResponseEntity<?> chat(@RequestBody ChatRequest request) {
        if (request.getSessionId() == null || request.getSessionId().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "sessionId is required"));
        }
        if (request.getQuestion() == null || request.getQuestion().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "question is required"));
        }

        try {
            ChatResponse response = ragService.answer(request.getSessionId(), request.getQuestion());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error answering question: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to process question: " + e.getMessage()));
        }
    }

    // ── Get Chat History ───────────────────────────────────────────
    @GetMapping("/history/{sessionId}")
    public ResponseEntity<?> getHistory(@PathVariable String sessionId) {
        if (!vectorStoreService.sessionExists(sessionId)) {
            return ResponseEntity.notFound().build();
        }
        List<ChatMessage> history = ragService.getHistory(sessionId);
        return ResponseEntity.ok(history);
    }

    // ── Session Info ───────────────────────────────────────────────
    @GetMapping("/session/{sessionId}")
    public ResponseEntity<?> getSession(@PathVariable String sessionId) {
        return vectorStoreService.getSessionMeta(sessionId)
                .map(meta -> ResponseEntity.ok(Map.of(
                        "sessionId", sessionId,
                        "fileName", meta.fileName(),
                        "totalChunks", meta.totalChunks(),
                        "pageCount", meta.pageCount()
                )))
                .orElse(ResponseEntity.notFound().build());
    }

    // ── Clear Session ──────────────────────────────────────────────
    @DeleteMapping("/session/{sessionId}")
    public ResponseEntity<?> clearSession(@PathVariable String sessionId) {
        vectorStoreService.removeSession(sessionId);
        return ResponseEntity.ok(Map.of("message", "Session cleared"));
    }
}
