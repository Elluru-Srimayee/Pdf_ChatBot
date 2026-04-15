package com.pdfchat.backend.service;

import com.pdfchat.backend.model.Exports.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RagService {

    private final PdfParserService pdfParserService;
    private final OllamaService ollamaService;
    private final VectorStoreService vectorStoreService;
    private final ChatSessionService chatSessionService;

    // Threshold below which we consider "not found in document"
    private static final double RELEVANCE_THRESHOLD = 0.3;

    // ── STEP 1: Ingest PDF ─────────────────────────────────────────
    public UploadResponse ingestPdf(MultipartFile file) throws IOException {
        String sessionId = UUID.randomUUID().toString();
        log.info("Starting ingestion for session: {}", sessionId);

        // Parse PDF
        PdfParserService.ParseResult parsed = pdfParserService.parsePdf(file);
        List<DocumentChunk> chunks = parsed.chunks();

        log.info("Generating embeddings for {} chunks...", chunks.size());

        // Generate embeddings for every chunk
        for (int i = 0; i < chunks.size(); i++) {
            DocumentChunk chunk = chunks.get(i);
            try {
                List<Double> embedding = ollamaService.generateEmbedding(chunk.getContent());
                chunk.setEmbedding(embedding);
                if (i % 10 == 0) {
                    log.info("Embedded chunk {}/{}", i + 1, chunks.size());
                }
            } catch (Exception e) {
                log.error("Failed to embed chunk {}: {}", i, e.getMessage());
            }
        }

        // Store in vector store
        vectorStoreService.storeChunks(sessionId, chunks,
                file.getOriginalFilename(), parsed.pageCount());

        log.info("Ingestion complete for session: {}", sessionId);

        return UploadResponse.builder()
                .sessionId(sessionId)
                .fileName(file.getOriginalFilename())
                .totalChunks(chunks.size())
                .totalPages(parsed.pageCount())
                .message("Document analyzed successfully! You can now ask questions about it.")
                .build();
    }

    // ── STEP 2: Answer Question via RAG ───────────────────────────
    public ChatResponse answer(String sessionId, String question) {
        if (!vectorStoreService.sessionExists(sessionId)) {
            return ChatResponse.builder()
                    .answer("Session not found. Please upload a document first.")
                    .foundInDocument(false)
                    .build();
        }

        log.info("Processing question for session {}: {}", sessionId, question);

        // Embed the question
        List<Double> questionEmbedding = ollamaService.generateEmbedding(question);

        // Retrieve relevant chunks
        List<DocumentChunk> relevantChunks = vectorStoreService.search(sessionId, questionEmbedding);

        if (relevantChunks.isEmpty()) {
            String noAnswer = "I couldn't find any relevant information in the document to answer your question.";
            chatSessionService.addMessage(sessionId, "user", question);
            chatSessionService.addMessage(sessionId, "assistant", noAnswer);
            return ChatResponse.builder()
                    .answer(noAnswer)
                    .foundInDocument(false)
                    .build();
        }

        // Build context from top chunks
        String context = relevantChunks.stream()
                .map(DocumentChunk::getContent)
                .collect(Collectors.joining("\n\n---\n\n"));

        // Build system prompt with strict grounding
        String systemPrompt = """
                You are a precise document assistant. Your ONLY job is to answer questions based on the document context provided below.
                
                STRICT RULES:
                1. ONLY use information present in the provided context to answer.
                2. If the answer is not present in the context, respond with: "I couldn't find information about this in the document."
                3. Do NOT use any outside knowledge or make assumptions beyond the context.
                4. Be concise, clear, and accurate.
                5. If quoting from the document, do so accurately.
                6. If the question is partially answerable, answer what you can from the context and state what is not covered.
                
                DOCUMENT CONTEXT:
                %s
                """.formatted(context);

        // Get conversation history
        List<OllamaService.MessagePair> history = chatSessionService.getRecentPairs(sessionId, 5);

        // Call LLM
        String answer = ollamaService.chat(systemPrompt, history, question);

        // Store in session history
        chatSessionService.addMessage(sessionId, "user", question);
        chatSessionService.addMessage(sessionId, "assistant", answer);

        List<String> chunkPreviews = relevantChunks.stream()
                .map(c -> c.getContent().substring(0, Math.min(100, c.getContent().length())) + "...")
                .collect(Collectors.toList());

        boolean foundInDoc = !answer.toLowerCase().contains("couldn't find") &&
                !answer.toLowerCase().contains("not in the document") &&
                !answer.toLowerCase().contains("no information");

        return ChatResponse.builder()
                .answer(answer)
                .relevantChunks(chunkPreviews)
                .foundInDocument(foundInDoc)
                .build();
    }

    // ── Get session chat history ───────────────────────────────────
    public List<ChatMessage> getHistory(String sessionId) {
        return chatSessionService.getHistory(sessionId);
    }
}
