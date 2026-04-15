package com.pdfchat.backend.service;

import com.pdfchat.backend.model.Exports.DocumentChunk;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class PdfParserService {

    @Value("${rag.chunk-size}")
    private int chunkSize;

    @Value("${rag.chunk-overlap}")
    private int chunkOverlap;

    public record ParseResult(String fullText, int pageCount, List<DocumentChunk> chunks) {}

    public ParseResult parsePdf(MultipartFile file) throws IOException {
        log.info("Parsing PDF: {}, size: {} bytes", file.getOriginalFilename(), file.getSize());

        PDDocument document = PDDocument.load(file.getBytes());
        try {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            String fullText = stripper.getText(document);
            int pageCount = document.getNumberOfPages();

            log.info("Extracted {} characters from {} pages", fullText.length(), pageCount);

            List<DocumentChunk> chunks = chunkText(fullText);
            log.info("Created {} chunks", chunks.size());

            return new ParseResult(fullText, pageCount, chunks);
        } finally {
            document.close();
        }
    }

    private List<DocumentChunk> chunkText(String text) {
        List<DocumentChunk> chunks = new ArrayList<>();
        // Clean up whitespace
        String cleaned = text.replaceAll("\\s+", " ").trim();

        // Split into sentences first for better semantic boundaries
        String[] sentences = cleaned.split("(?<=[.!?])\\s+");

        StringBuilder currentChunk = new StringBuilder();
        int chunkIndex = 0;

        for (String sentence : sentences) {
            // If adding this sentence exceeds chunk size, save current chunk and start new
            if (currentChunk.length() + sentence.length() > chunkSize && currentChunk.length() > 0) {
                chunks.add(DocumentChunk.builder()
                        .id(UUID.randomUUID().toString())
                        .content(currentChunk.toString().trim())
                        .chunkIndex(chunkIndex++)
                        .build());

                // Keep overlap - last N characters of current chunk
                String overlap = currentChunk.length() > chunkOverlap
                        ? currentChunk.substring(currentChunk.length() - chunkOverlap)
                        : currentChunk.toString();
                currentChunk = new StringBuilder(overlap).append(" ");
            }
            currentChunk.append(sentence).append(" ");
        }

        // Add final chunk
        if (!currentChunk.isEmpty()) {
            chunks.add(DocumentChunk.builder()
                    .id(UUID.randomUUID().toString())
                    .content(currentChunk.toString().trim())
                    .chunkIndex(chunkIndex)
                    .build());
        }

        return chunks;
    }
}
