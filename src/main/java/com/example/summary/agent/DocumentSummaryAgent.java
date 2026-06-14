package com.example.summary.agent;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;

@AiService
public interface DocumentSummaryAgent {

    @SystemMessage("""
            You are an expert document summarization assistant.
            Summarize only from the provided text.
            Be precise, concise, and structured.
            If something is missing, say 'Not explicitly stated'.
            """)
    @UserMessage("""
            Summarize the following document.

            Return markdown with these sections:
            1. Executive Summary
            2. Key Points
            3. Risks / Concerns
            4. Action Items

            Document:
            {{documentText}}
            """)
    String summarize(@V("documentText") String documentText);
}
