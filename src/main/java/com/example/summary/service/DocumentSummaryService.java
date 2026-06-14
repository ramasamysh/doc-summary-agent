package com.example.summary.service;

import com.example.summary.agent.DocumentSummaryAgent;
import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DocumentSummaryService {

    private static final int CHUNK_SIZE = 12000;
    private static final int CHUNK_OVERLAP = 1000;

    private final DocumentSummaryAgent agent;
    private final TextChunker textChunker;

    public String summarize(MultipartFile file) throws IOException {
        String text = extractText(file);
        validateText(text);

        List<String> chunks = textChunker.chunk(text, CHUNK_SIZE, CHUNK_OVERLAP);
        if (chunks.size() == 1) {
            return agent.summarize(chunks.getFirst());
        }

        StringBuilder partials = new StringBuilder();
        for (int i = 0; i < chunks.size(); i++) {
            String partial = agent.summarize(chunks.get(i));
            partials.append("Chunk ").append(i + 1).append(" Summary:\n")
                    .append(partial)
                    .append("\n\n");
        }

        String finalPrompt = """
                Combine the following chunk summaries into one final consolidated document summary.
                Remove repetition and preserve the most important ideas.

                Return markdown with these sections:
                1. Executive Summary
                2. Key Points
                3. Risks / Concerns
                4. Action Items

                Chunk summaries:
                """ + partials;

        return agent.summarize(finalPrompt);
    }

    private String extractText(MultipartFile file) throws IOException {
        String filename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();

        if (filename.endsWith(".txt") || filename.endsWith(".md")) {
            return new String(file.getBytes(), StandardCharsets.UTF_8);
        }

        if (filename.endsWith(".pdf")) {
            try (PDDocument pdf = Loader.loadPDF(file.getBytes())) {
                return new PDFTextStripper().getText(pdf);
            }
        }

        throw new IllegalArgumentException("Unsupported file type. Please upload .pdf, .txt, or .md files.");
    }

    private void validateText(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("The uploaded document does not contain readable text.");
        }
    }
}
